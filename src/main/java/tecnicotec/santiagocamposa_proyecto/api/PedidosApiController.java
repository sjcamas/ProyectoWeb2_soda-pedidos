package tecnicotec.santiagocamposa_proyecto.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tecnicotec.santiagocamposa_proyecto.data.Estado;
import tecnicotec.santiagocamposa_proyecto.data.Pedido;
import tecnicotec.santiagocamposa_proyecto.service.PedidoService;
import tecnicotec.santiagocamposa_proyecto.service.ReglaNegocioException;

import java.util.Map;

/**
 * Capa de API: expone los pedidos como servicio REST.
 * Segun el enunciado, estos endpoints no llevan seguridad.
 *
 *   GET   /api/v1/pedidos           consulta de pedidos (filtro opcional ?estado=)
 *   GET   /api/v1/pedidos/{id}      consulta de un pedido
 *   PATCH /api/v1/pedidos/{id}      actualizacion parcial del estado
 */
@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidosApiController {

    private final PedidoService pedidoService;

    public PedidosApiController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public Iterable<Pedido> getPedidos(
            @RequestParam(name = "estado", required = false) Estado estado) {
        if (estado == null) {
            return pedidoService.listarTodos();
        }
        return pedidoService.listarPorEstado(estado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> getPedidoById(@PathVariable Long id) {
        return pedidoService.buscarOpcional(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Actualizacion parcial: del cuerpo recibido solo se toma el estado,
     * el resto de los campos se ignoran.
     *
     * Ejemplo de cuerpo: { "estado": "EN_PREPARACION" }
     */
    @PatchMapping("/{id}")
    public Pedido actualizarPedido(@PathVariable Long id, @RequestBody Pedido cambios) {
        if (pedidoService.buscarOpcional(id).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No existe el pedido numero " + id);
        }
        return pedidoService.actualizarEstado(id, cambios.getEstado());
    }

    /** Una regla de negocio incumplida responde 400, no un error del servidor. */
    @ExceptionHandler(ReglaNegocioException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> manejarReglaDeNegocio(ReglaNegocioException ex) {
        return Map.of("mensaje", ex.getMessage());
    }
}