package com.jimenez.pasteleria.controller;

import com.jimenez.pasteleria.service.PedidoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(Principal principal, Model model) {
        model.addAttribute("pedidos", pedidoService.listarDelUsuario(principal.getName()));
        return "pedido/mis-pedidos";
    }

    @GetMapping("/ver/{idPedido}")
    public String ver(@PathVariable Integer idPedido, Principal principal, Model model,
            RedirectAttributes redirect) {
        try {
            model.addAttribute("pedido", pedidoService.buscarDelUsuario(idPedido, principal.getName()));
            return "pedido/detalle";
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/pedidos/mis-pedidos";
        }
    }
}
