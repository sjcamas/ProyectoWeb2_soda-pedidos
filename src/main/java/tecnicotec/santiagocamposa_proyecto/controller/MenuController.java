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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tecnicotec.santiagocamposa_proyecto.data.Producto;
import tecnicotec.santiagocamposa_proyecto.data.Usuario;
import tecnicotec.santiagocamposa_proyecto.service.ProductoService;
import tecnicotec.santiagocamposa_proyecto.service.ReglaNegocioException;

/**
 * Menu de productos.
 *
 * Ver el menu lo puede hacer cualquier usuario autenticado. Crear, editar,
 * desactivar y eliminar esta restringido al perfil ADMIN desde SecurityConfig.
 */
@Controller
@RequestMapping("/menu")
public class MenuController {

    private final ProductoService productoService;

    public MenuController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public String mostrarMenu(Model model, @AuthenticationPrincipal Usuario usuario) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("productos", productoService.listarTodos());
        return "menu";
    }

    @GetMapping("/nuevo")
    public String nuevoProducto(Model model, @AuthenticationPrincipal Usuario usuario) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("producto", new Producto());
        model.addAttribute("titulo", "Nuevo producto");
        return "producto";
    }

    @GetMapping("/editar/{id}")
    public String editarProducto(@PathVariable Long id, Model model,
                                 @AuthenticationPrincipal Usuario usuario,
                                 RedirectAttributes flash) {
        try {
            model.addAttribute("usuario", usuario);
            model.addAttribute("producto", productoService.buscarPorId(id));
            model.addAttribute("titulo", "Editar producto");
            return "producto";
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/menu";
        }
    }

    @PostMapping("/guardar")
    public String guardarProducto(@Valid @ModelAttribute(name = "producto") Producto producto,
                                  Errors errors,
                                  Model model,
                                  @AuthenticationPrincipal Usuario usuario,
                                  RedirectAttributes flash) {
        String titulo = (producto.getId() == null) ? "Nuevo producto" : "Editar producto";

        if (errors.hasErrors()) {
            model.addAttribute("usuario", usuario);
            model.addAttribute("titulo", titulo);
            return "producto";
        }

        try {
            productoService.guardar(producto);
        } catch (ReglaNegocioException ex) {
            model.addAttribute("usuario", usuario);
            model.addAttribute("titulo", titulo);
            model.addAttribute("error", ex.getMessage());
            return "producto";
        }

        flash.addFlashAttribute("exito", "El producto se guardo correctamente");
        return "redirect:/menu";
    }

    @PostMapping("/disponibilidad/{id}")
    public String cambiarDisponibilidad(@PathVariable Long id, RedirectAttributes flash) {
        try {
            Producto producto = productoService.cambiarDisponibilidad(id);
            flash.addFlashAttribute("exito", "El producto '" + producto.getNombreProducto()
                    + "' quedo como " + (producto.isDisponible() ? "disponible" : "no disponible"));
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/menu";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes flash) {
        try {
            boolean eliminado = productoService.eliminar(id);
            if (eliminado) {
                flash.addFlashAttribute("exito", "El producto se elimino del menu");
            } else {
                flash.addFlashAttribute("exito", "El producto ya aparece en pedidos registrados, "
                        + "por lo que se marco como no disponible en lugar de eliminarlo");
            }
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/menu";
    }
}
