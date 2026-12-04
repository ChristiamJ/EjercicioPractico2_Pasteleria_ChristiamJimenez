package com.jimenez.pasteleria.controller;

import com.jimenez.pasteleria.domain.Postre;
import com.jimenez.pasteleria.service.CategoriaPostreService;
import com.jimenez.pasteleria.service.PostreService;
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
@RequestMapping("/postres")
public class PostreController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaService;

    public PostreController(PostreService postreService, CategoriaPostreService categoriaService) {
        this.postreService = postreService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/catalogo")
    public String catalogo(Model model) {
        model.addAttribute("postres", postreService.listar(true));
        return "postre/catalogo";
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("postres", postreService.listar(false));
        model.addAttribute("categorias", categoriaService.listar(true));
        return "postre/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Postre postre, BindingResult result, RedirectAttributes redirect) {
        boolean sinCategoria = postre.getCategoria() == null || postre.getCategoria().getIdCategoria() == null;
        if (result.hasErrors() || sinCategoria) {
            redirect.addFlashAttribute("mensajeError", "Los datos del postre no son válidos.");
            return "redirect:/postres/listado";
        }
        postreService.guardar(postre);
        redirect.addFlashAttribute("mensajeOk", "El postre se guardó correctamente.");
        return "redirect:/postres/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idPostre, RedirectAttributes redirect) {
        try {
            postreService.eliminar(idPostre);
            redirect.addFlashAttribute("mensajeOk", "El postre se eliminó correctamente.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/postres/listado";
    }

    @GetMapping("/editar/{idPostre}")
    public String editar(@PathVariable Integer idPostre, Model model, RedirectAttributes redirect) {
        Optional<Postre> postre = postreService.buscar(idPostre);
        if (postre.isEmpty()) {
            redirect.addFlashAttribute("mensajeError", "El postre no existe.");
            return "redirect:/postres/listado";
        }
        model.addAttribute("postre", postre.get());
        model.addAttribute("categorias", categoriaService.listar(false));
        return "postre/editar";
    }
}
