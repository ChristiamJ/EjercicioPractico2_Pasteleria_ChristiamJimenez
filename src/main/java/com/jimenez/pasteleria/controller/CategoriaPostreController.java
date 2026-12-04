package com.jimenez.pasteleria.controller;

import com.jimenez.pasteleria.domain.CategoriaPostre;
import com.jimenez.pasteleria.service.CategoriaPostreService;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaPostreController {

    private final CategoriaPostreService categoriaService;

    public CategoriaPostreController(CategoriaPostreService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("categorias", categoriaService.listar(false));
        return "categoria/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid CategoriaPostre categoria, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("mensajeError", "Los datos de la categoría no son válidos.");
            return "redirect:/categorias/listado";
        }
        try {
            categoriaService.guardar(categoria);
            redirect.addFlashAttribute("mensajeOk", "La categoría se guardó correctamente.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/categorias/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idCategoria, RedirectAttributes redirect) {
        try {
            categoriaService.eliminar(idCategoria);
            redirect.addFlashAttribute("mensajeOk", "La categoría se eliminó correctamente.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/categorias/listado";
    }

    @GetMapping("/editar/{idCategoria}")
    public String editar(@PathVariable Integer idCategoria, Model model, RedirectAttributes redirect) {
        Optional<CategoriaPostre> categoria = categoriaService.buscar(idCategoria);
        if (categoria.isEmpty()) {
            redirect.addFlashAttribute("mensajeError", "La categoría no existe.");
            return "redirect:/categorias/listado";
        }
        model.addAttribute("categoria", categoria.get());
        return "categoria/editar";
    }
}
