package tecnicotec.santiagocamposa_proyecto.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tecnicotec.santiagocamposa_proyecto.data.DetallePedido;
import tecnicotec.santiagocamposa_proyecto.data.Estado;
import tecnicotec.santiagocamposa_proyecto.data.Pedido;
import tecnicotec.santiagocamposa_proyecto.data.Usuario;
import tecnicotec.santiagocamposa_proyecto.service.PedidoService;
import tecnicotec.santiagocamposa_proyecto.service.ProductoService;
import tecnicotec.santiagocamposa_proyecto.service.ReglaNegocioException;

/**
 * Registro, consulta y seguimiento de los pedidos.
 *
 * El filtrado por perfil (el cajero solo ve sus pedidos) lo resuelve el
 * servicio, no la vista.
 */
@Controller
@RequestMapping("/pedidos")
public class PedidosController {

    private final PedidoService pedidoService;
    private final ProductoService productoService;

    public PedidosController(PedidoService pedidoService, ProductoService productoService) {
        this.pedidoService = pedidoService;
        this.productoService = productoService;
    }

    @GetMapping
    public String mostrarPedidos(@RequestParam(name = "estado", required = false) Estado estado,
                                 @AuthenticationPrincipal Usuario usuario,
                                 Model model) {
        cargarListado(model, usuario, estado);
        model.addAttribute("nuevoPedido", new Pedido());
        return "pedidos";
    }

    @PostMapping
    public String crearPedido(@Valid @ModelAttribute(name = "nuevoPedido") Pedido nuevoPedido,
                              Errors errors,
                              @AuthenticationPrincipal Usuario usuario,
                              Model model) {
        if (errors.hasErrors()) {
            cargarListado(model, usuario, null);
            return "pedidos";
        }

        Pedido pedido = pedidoService.crear(nuevoPedido, usuario);
        // Se abre el detalle para agregarle los productos
        return "redirect:/pedidos/" + pedido.getId();
    }

    @GetMapping("/{id}")
    public String mostrarDetalle(@PathVariable Long id,
                                 @AuthenticationPrincipal Usuario usuario,
                                 Model model,
                                 RedirectAttributes flash) {
        try {
            DetallePedido nuevaLinea = new DetallePedido();
            nuevaLinea.setCantidad(1);

            model.addAttribute("usuario", usuario);
            model.addAttribute("pedido", pedidoService.buscarParaUsuario(id, usuario));
            model.addAttribute("productos", productoService.listarDisponibles());
            model.addAttribute("nuevaLinea", nuevaLinea);
            return "pedidodetalle";
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/pedidos";
        }
    }

    @PostMapping("/{id}/lineas")
    public String agregarLinea(@PathVariable Long id,
                               @ModelAttribute(name = "nuevaLinea") DetallePedido nuevaLinea,
                               @AuthenticationPrincipal Usuario usuario,
                               RedirectAttributes flash) {
        try {
            pedidoService.agregarLinea(id, nuevaLinea, usuario);
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/{id}/lineas/{posicion}/quitar")
    public String quitarLinea(@PathVariable Long id,
                              @PathVariable int posicion,
                              @AuthenticationPrincipal Usuario usuario,
                              RedirectAttributes flash) {
        try {
            pedidoService.quitarLinea(id, posicion, usuario);
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/{id}/avanzar")
    public String avanzarEstado(@PathVariable Long id,
                                @AuthenticationPrincipal Usuario usuario,
                                RedirectAttributes flash) {
        try {
            Pedido pedido = pedidoService.avanzarEstado(id, usuario);
            flash.addFlashAttribute("exito", "El pedido numero " + pedido.getId()
                    + " paso a estado " + pedido.getEstado().getEtiqueta());
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    /** Carga los datos comunes de la pantalla de listado. */
    private void cargarListado(Model model, Usuario usuario, Estado estado) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("pedidos", pedidoService.listarParaUsuario(usuario, estado));
        model.addAttribute("estados", Estado.values());
        model.addAttribute("estadoSeleccionado", estado);
    }
}
