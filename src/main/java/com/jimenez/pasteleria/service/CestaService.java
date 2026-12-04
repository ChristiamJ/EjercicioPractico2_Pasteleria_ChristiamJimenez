package com.jimenez.pasteleria.service;

import com.jimenez.pasteleria.domain.ItemCarrito;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

public interface CestaService {

    List<ItemCarrito> obtener(HttpSession sesion);

    void agregar(HttpSession sesion, Integer idPostre);

    void cambiarCantidad(HttpSession sesion, Integer idPostre, int cantidad);

    void quitar(HttpSession sesion, Integer idPostre);

    void vaciar(HttpSession sesion);

    BigDecimal calcularSubtotal(List<ItemCarrito> items);

    BigDecimal calcularImpuesto(BigDecimal subtotal);

    BigDecimal calcularEnvio(List<ItemCarrito> items);

    BigDecimal getPorcentajeImpuesto();
}
