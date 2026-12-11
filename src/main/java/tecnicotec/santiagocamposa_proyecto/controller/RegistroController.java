package tecnicotec.santiagocamposa_proyecto.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tecnicotec.santiagocamposa_proyecto.data.Usuario;
import tecnicotec.santiagocamposa_proyecto.service.ReglaNegocioException;
import tecnicotec.santiagocamposa_proyecto.service.UsuarioService;

/**
 * Registro de nuevos usuarios que van a gestionar los pedidos.
 */
@Controller
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("nuevoUsuario", new Usuario());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute(name = "nuevoUsuario") Usuario nuevoUsuario,
                            Errors errors,
                            @RequestParam(name = "confirmacion", required = false) String confirmacion,
                            Model model) {
        if (errors.hasErrors()) {
            return "registro";
        }

        try {
            usuarioService.registrar(nuevoUsuario, confirmacion == null ? "" : confirmacion);
        } catch (ReglaNegocioException ex) {
            model.addAttribute("error", ex.getMessage());
            return "registro";
        }

        return "redirect:/?registro";
    }
}
