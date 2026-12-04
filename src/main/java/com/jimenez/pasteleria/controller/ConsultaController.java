package com.jimenez.pasteleria.controller;

import com.jimenez.pasteleria.service.CategoriaPostreService;
import com.jimenez.pasteleria.service.PostreService;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaService;

    public ConsultaController(PostreService postreService, CategoriaPostreService categoriaService) {
        this.postreService = postreService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/postres")
    public String postres(@RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) BigDecimal precioMinimo,
            @RequestParam(required = false) BigDecimal precioMaximo,
            Model model) {
        model.addAttribute("categorias", categoriaService.listar(true));

        if (idCategoria != null) {
            model.addAttribute("idCategoriaElegida", idCategoria);
            model.addAttribute("resultadoPorCategoria", postreService.consultarPorCategoria(idCategoria));
        }
        if (precioMinimo != null && precioMaximo != null) {
            model.addAttribute("precioMinimo", precioMinimo);
            model.addAttribute("precioMaximo", precioMaximo);
            model.addAttribute("resultadoPorRango",
                    postreService.consultarDisponiblesEnRango(precioMinimo, precioMaximo));
        }
        return "consultas/postres";
    }

    @GetMapping("/reporte")
    public String reporte(Model model) {
        model.addAttribute("filas", postreService.reporteVentasPorPostre());
        return "consultas/reporte";
    }
}
