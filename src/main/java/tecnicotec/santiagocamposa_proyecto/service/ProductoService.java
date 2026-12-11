package tecnicotec.santiagocamposa_proyecto.service;

import org.springframework.stereotype.Service;
import tecnicotec.santiagocamposa_proyecto.data.Producto;
import tecnicotec.santiagocamposa_proyecto.repository.ProductoRepository;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listarTodos() {
        return productoRepository.buscarTodosOrdenados();
    }

    public List<Producto> listarDisponibles() {
        return productoRepository.buscarDisponibles();
    }

    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("No existe el producto con id " + id));
    }

    public Producto guardar(Producto producto) {
        boolean esNuevo = producto.getId() == null;

        if (esNuevo && productoRepository.contarPorNombre(producto.getNombreProducto()) > 0) {
            throw new ReglaNegocioException(
                    "Ya existe un producto llamado '" + producto.getNombreProducto() + "'");
        }

        return productoRepository.save(producto);
    }

    public Producto cambiarDisponibilidad(Long id) {
        Producto producto = buscarPorId(id);
        producto.setDisponible(!producto.isDisponible());
        return productoRepository.save(producto);
    }

    public boolean eliminar(Long id) {
        Producto producto = buscarPorId(id);
        if (productoRepository.contarUsosEnPedidos(id) > 0) {
            producto.setDisponible(false);
            productoRepository.save(producto);
            return false;
        } else {
            productoRepository.delete(producto);
            return true;
        }
    }
}