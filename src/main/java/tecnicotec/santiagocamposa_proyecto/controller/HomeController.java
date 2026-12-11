package tecnicotec.santiagocamposa_proyecto.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Pagina de entrada del sistema, que contiene el formulario de ingreso.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String mostrarInicio() {
        return "home";
    }
}
