package com.jimenez.pasteleria.controller;

import com.jimenez.pasteleria.domain.ItemCarrito;
import com.jimenez.pasteleria.service.CestaService;
import com.jimenez.pasteleria.service.PedidoService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
public class CestaController {

    private final CestaService cestaService;
    private final PedidoService pedidoService;

    public CestaController(CestaService cestaService, PedidoService pedidoService) {
        this.cestaService = cestaService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/ver")
    public String ver(HttpSession session, Model model) {
        List<ItemCarrito> items = cestaService.obtener(session);
        BigDecimal subtotal = cestaService.calcularSubtotal(items);
        BigDecimal impuesto = cestaService.calcularImpuesto(subtotal);
        BigDecimal envio = cestaService.calcularEnvio(items);

        model.addAttribute("items", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("porcentajeImpuesto", cestaService.getPorcentajeImpuesto());
        model.addAttribute("impuesto", impuesto);
        model.addAttribute("envio", envio);
        model.addAttribute("total", subtotal.add(impuesto).add(envio));
        return "carrito/ver";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer idPostre, HttpSession session, RedirectAttributes redirect) {
        try {
            cestaService.agregar(session, idPostre);
            redirect.addFlashAttribute("mensajeOk", "Postre agregado al carrito.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/postres/catalogo";
    }

    @PostMapping("/cambiar")
    public String cambiar(@RequestParam Integer idPostre, @RequestParam int cantidad,
            HttpSession session, RedirectAttributes redirect) {
        try {
            cestaService.cambiarCantidad(session, idPostre, cantidad);
            redirect.addFlashAttribute("mensajeOk", "Cantidad actualizada.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/carrito/ver";
    }

    @PostMapping("/quitar")
    public String quitar(@RequestParam Integer idPostre, HttpSession session, RedirectAttributes redirect) {
        cestaService.quitar(session, idPostre);
        redirect.addFlashAttribute("mensajeOk", "Postre quitado del carrito.");
        return "redirect:/carrito/ver";
    }

    @PostMapping("/confirmar")
    public String confirmar(HttpSession session, Principal principal, RedirectAttributes redirect) {
        try {
            Integer idPedido = pedidoService.crear(cestaService.obtener(session), principal.getName());
            cestaService.vaciar(session);
            redirect.addFlashAttribute("mensajeOk", "Su pedido #" + idPedido + " se creó correctamente.");
            return "redirect:/pedidos/ver/" + idPedido;
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/carrito/ver";
        }
    }
}
