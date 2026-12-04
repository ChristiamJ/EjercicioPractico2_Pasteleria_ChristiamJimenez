package com.jimenez.pasteleria.controller;

import com.jimenez.pasteleria.domain.Usuario;
import com.jimenez.pasteleria.service.InscripcionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/registro")
public class InscripcionController {

    private final InscripcionService inscripcionService;

    public InscripcionController(InscripcionService inscripcionService) {
        this.inscripcionService = inscripcionService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Usuario usuario) {
        return "registro/nuevo";
    }

    @PostMapping("/crear")
    public String crear(@Valid Usuario usuario, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "registro/nuevo";
        }
        try {
            inscripcionService.registrar(usuario);
        } catch (RuntimeException e) {
            model.addAttribute("mensajeError", e.getMessage());
            return "registro/nuevo";
        }
        model.addAttribute("exito", true);
        model.addAttribute("titulo", "Registro de cliente");
        model.addAttribute("mensaje", "Revise su correo " + usuario.getCorreoElectronico()
                + " para activar la cuenta.");
        return "registro/resultado";
    }

    @GetMapping("/activar/{token}")
    public String activar(@PathVariable String token, Model model) {
        boolean activada = inscripcionService.activar(token);
        model.addAttribute("exito", activada);
        model.addAttribute("titulo", "Activación de cuenta");
        if (activada) {
            model.addAttribute("mensaje", "Su cuenta fue activada. Ya puede iniciar sesión.");
        } else {
            model.addAttribute("mensaje", "El enlace de activación no es válido o ya fue utilizado.");
        }
        return "registro/resultado";
    }
}
