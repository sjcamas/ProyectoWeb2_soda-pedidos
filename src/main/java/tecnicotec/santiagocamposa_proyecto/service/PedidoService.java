package tecnicotec.santiagocamposa_proyecto.service;

import org.springframework.stereotype.Service;
import tecnicotec.santiagocamposa_proyecto.data.*;
import tecnicotec.santiagocamposa_proyecto.repository.PedidoRepository;
import tecnicotec.santiagocamposa_proyecto.repository.ProductoRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("No existe el pedido con id " + id));
    }

    /** Abre un pedido vacio a nombre de un cliente. Los productos se agregan despues. */
    public Pedido crear(Pedido pedido, Usuario usuario) {
        pedido.setId(null);
        pedido.setIdUsuario(usuario.getId());
        pedido.setFechaCreacion(LocalDateTime.now());
        pedido.setEstado(Estado.NUEVO);
        pedido.setTotal(BigDecimal.ZERO);
        pedido.getDetalles().clear();

        return pedidoRepository.save(pedido);
    }

    /**
     * Agrega un producto al pedido. Copia el nombre y el precio que el producto
     * tiene ahora, para que un cambio posterior en el menu no altere el pedido.
     * Si el producto ya estaba, suma la cantidad en la misma linea.
     */
    public Pedido agregarLinea(Long pedidoId, DetallePedido linea, Usuario usuario) {
        Pedido pedido = buscarParaUsuario(pedidoId, usuario);

        if (pedido.getEstado() != Estado.NUEVO) {
            throw new ReglaNegocioException(
                    "Solo se pueden agregar productos mientras el pedido esta en estado Nuevo");
        }
        if (linea.getProductoId() == null) {
            throw new ReglaNegocioException("Debe seleccionar un producto del menu");
        }
        if (linea.getCantidad() < 1) {
            throw new ReglaNegocioException("La cantidad debe ser al menos 1");
        }

        Producto producto = productoRepository.findById(linea.getProductoId())
                .orElseThrow(() -> new ReglaNegocioException(
                        "El producto seleccionado ya no existe en el menu"));

        if (!producto.isDisponible()) {
            throw new ReglaNegocioException(
                    "El producto '" + producto.getNombreProducto() + "' no esta disponible");
        }

        // Buscar si ese producto ya estaba en el pedido
        DetallePedido existente = pedido.getDetalles().stream()
                .filter(detalle -> producto.getId().equals(detalle.getProductoId()))
                .findFirst()
                .orElse(null);

        if (existente != null) {
            existente.setCantidad(existente.getCantidad() + linea.getCantidad());
            existente.setSubtotal(existente.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(existente.getCantidad())));
        } else {
            DetallePedido detalle = new DetallePedido();
            detalle.setProductoId(producto.getId());
            detalle.setNombreProducto(producto.getNombreProducto());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCantidad(linea.getCantidad());
            detalle.setSubtotal(producto.getPrecio()
                    .multiply(BigDecimal.valueOf(linea.getCantidad())));
            pedido.getDetalles().add(detalle);
        }

        recalcularTotal(pedido);
        return pedidoRepository.save(pedido);
    }

    public Pedido quitarLinea(Long pedidoId, int posicion, Usuario usuario) {
        Pedido pedido = buscarParaUsuario(pedidoId, usuario);

        if (pedido.getEstado() != Estado.NUEVO) {
            throw new ReglaNegocioException(
                    "Solo se pueden quitar productos mientras el pedido esta en estado Nuevo");
        }
        if (posicion < 0 || posicion >= pedido.getDetalles().size()) {
            throw new ReglaNegocioException("La linea indicada no existe en el pedido");
        }

        pedido.getDetalles().remove(posicion);
        recalcularTotal(pedido);
        return pedidoRepository.save(pedido);
    }

    /** El administrador ve todos los pedidos; el cajero solo los que el registro. */
    public List<Pedido> listarParaUsuario(Usuario usuario, Estado estado) {
        List<Pedido> pedidos;

        if (usuario.getRol() == Rol.ADMIN) {
            pedidos = (estado == null)
                    ? listarTodosComoLista()
                    : pedidoRepository.findByEstado(estado);
        } else {
            pedidos = (estado == null)
                    ? pedidoRepository.findByIdUsuario(usuario.getId())
                    : pedidoRepository.findByIdUsuarioAndEstado(usuario.getId(), estado);
        }

        List<Pedido> ordenados = new ArrayList<>(pedidos);
        ordenados.sort(Comparator.comparing(Pedido::getFechaCreacion).reversed());
        return ordenados;
    }

    /** impide que un cajero abra el pedido de otro. */
    public Pedido buscarParaUsuario(Long id, Usuario usuario) {
        Pedido pedido = buscarPorId(id);

        boolean esDueno = pedido.getIdUsuario().equals(usuario.getId());
        if (usuario.getRol() != Rol.ADMIN && !esDueno) {
            throw new ReglaNegocioException("No tiene permiso para ver este pedido");
        }
        return pedido;
    }

    public Pedido avanzarEstado(Long id, Usuario usuario) {
        Pedido pedido = buscarParaUsuario(id, usuario);
        return aplicarCambioDeEstado(pedido, pedido.getEstado().siguiente());
    }

    // ---------- Metodos para la capa REST (sin filtro por usuario) ----------

    public Iterable<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public List<Pedido> listarPorEstado(Estado estado) {
        return pedidoRepository.findByEstado(estado);
    }

    public Optional<Pedido> buscarOpcional(Long id) {
        return pedidoRepository.findById(id);
    }

    public Pedido actualizarEstado(Long id, Estado nuevoEstado) {
        return aplicarCambioDeEstado(buscarPorId(id), nuevoEstado);
    }

    // ---------- Reglas internas ----------

    /**
     * Regla central de los estados: el flujo es lineal, no se puede retroceder,
     * no se pueden saltar pasos y un pedido entregado ya no cambia. Ademas un
     * pedido sin productos no puede pasar a preparacion.
     */
    private Pedido aplicarCambioDeEstado(Pedido pedido, Estado nuevoEstado) {
        Estado actual = pedido.getEstado();

        if (actual.esFinal()) {
            throw new ReglaNegocioException("El pedido numero " + pedido.getId()
                    + " ya fue entregado y no admite mas cambios de estado");
        }
        if (nuevoEstado == null || nuevoEstado != actual.siguiente()) {
            throw new ReglaNegocioException("Un pedido en estado " + actual.getEtiqueta()
                    + " solo puede pasar a " + actual.siguiente().getEtiqueta());
        }
        if (actual == Estado.NUEVO && pedido.getDetalles().isEmpty()) {
            throw new ReglaNegocioException(
                    "No se puede enviar a preparacion un pedido sin productos");
        }

        pedido.setEstado(nuevoEstado);
        return pedidoRepository.save(pedido);
    }

    private void recalcularTotal(Pedido pedido) {
        BigDecimal total = pedido.getDetalles().stream()
                .map(DetallePedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        pedido.setTotal(total);
    }

    private List<Pedido> listarTodosComoLista() {
        List<Pedido> lista = new ArrayList<>();
        pedidoRepository.findAll().forEach(lista::add);
        return lista;
    }
}