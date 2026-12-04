package com.jimenez.pasteleria.controller;

import com.jimenez.pasteleria.domain.Usuario;
import com.jimenez.pasteleria.service.CuentaUsuarioService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class CuentaUsuarioController {

    private final CuentaUsuarioService cuentaService;

    public CuentaUsuarioController(CuentaUsuarioService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("usuarios", cuentaService.listar());
        return "usuario/listado";
    }

    @GetMapping("/editar/{idUsuario}")
    public String editar(@PathVariable Integer idUsuario, Model model, RedirectAttributes redirect) {
        Optional<Usuario> usuario = cuentaService.buscar(idUsuario);
        if (usuario.isEmpty()) {
            redirect.addFlashAttribute("mensajeError", "El usuario no existe.");
            return "redirect:/usuarios/listado";
        }
        model.addAttribute("usuario", usuario.get());
        model.addAttribute("roles", cuentaService.listarRoles());
        return "usuario/editar";
    }

    @PostMapping("/guardar")
    public String guardar(Usuario usuario, @RequestParam(required = false) List<Integer> idsRoles,
            RedirectAttributes redirect) {
        try {
            cuentaService.actualizar(usuario, idsRoles);
            redirect.addFlashAttribute("mensajeOk", "El usuario se guardó correctamente.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/usuarios/listado";
    }

    @PostMapping("/cambiarEstado")
    public String cambiarEstado(@RequestParam Integer idUsuario, RedirectAttributes redirect) {
        try {
            cuentaService.cambiarEstado(idUsuario);
            redirect.addFlashAttribute("mensajeOk", "El estado del usuario se actualizó.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/usuarios/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idUsuario, RedirectAttributes redirect) {
        try {
            cuentaService.eliminar(idUsuario);
            redirect.addFlashAttribute("mensajeOk", "El usuario se eliminó correctamente.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/usuarios/listado";
    }
}
