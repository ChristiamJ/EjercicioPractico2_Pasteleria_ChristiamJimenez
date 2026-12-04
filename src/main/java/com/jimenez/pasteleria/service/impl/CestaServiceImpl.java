package com.jimenez.pasteleria.service.impl;

import com.jimenez.pasteleria.domain.ItemCarrito;
import com.jimenez.pasteleria.domain.Postre;
import com.jimenez.pasteleria.repository.PostreRepository;
import com.jimenez.pasteleria.service.CestaService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CestaServiceImpl implements CestaService {

    private static final String ATRIBUTO_CESTA = "cestaCompra";

    private final PostreRepository postreRepository;
    private final BigDecimal porcentajeImpuesto;
    private final BigDecimal costoEnvio;

    public CestaServiceImpl(PostreRepository postreRepository,
            @Value("${carrito.impuesto.porcentaje}") BigDecimal porcentajeImpuesto,
            @Value("${carrito.envio.costo}") BigDecimal costoEnvio) {
        this.postreRepository = postreRepository;
        this.porcentajeImpuesto = porcentajeImpuesto;
        this.costoEnvio = costoEnvio;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ItemCarrito> obtener(HttpSession sesion) {
        List<ItemCarrito> items = (List<ItemCarrito>) sesion.getAttribute(ATRIBUTO_CESTA);
        if (items == null) {
            items = new ArrayList<>();
            sesion.setAttribute(ATRIBUTO_CESTA, items);
        }
        return items;
    }

    @Override
    @Transactional(readOnly = true)
    public void agregar(HttpSession sesion, Integer idPostre) {
        Postre postre = buscarPostre(idPostre);
        List<ItemCarrito> items = obtener(sesion);
        ItemCarrito existente = buscarItem(items, idPostre);

        int cantidad = 1;
        if (existente != null) {
            cantidad = existente.getCantidad() + 1;
        }
        validarExistencias(postre, cantidad);

        if (existente == null) {
            items.add(new ItemCarrito(postre.getIdPostre(), postre.getNombre(), postre.getPrecio(), cantidad));
        } else {
            existente.setCantidad(cantidad);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void cambiarCantidad(HttpSession sesion, Integer idPostre, int cantidad) {
        if (cantidad <= 0) {
            quitar(sesion, idPostre);
            return;
        }
        ItemCarrito item = buscarItem(obtener(sesion), idPostre);
        if (item == null) {
            throw new IllegalArgumentException("El postre no está en el carrito.");
        }
        validarExistencias(buscarPostre(idPostre), cantidad);
        item.setCantidad(cantidad);
    }

    @Override
    public void quitar(HttpSession sesion, Integer idPostre) {
        obtener(sesion).removeIf(item -> item.getIdPostre().equals(idPostre));
    }

    @Override
    public void vaciar(HttpSession sesion) {
        sesion.removeAttribute(ATRIBUTO_CESTA);
    }

    @Override
    public BigDecimal calcularSubtotal(List<ItemCarrito> items) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemCarrito item : items) {
            subtotal = subtotal.add(item.getSubtotalLinea());
        }
        return subtotal;
    }

    @Override
    public BigDecimal calcularImpuesto(BigDecimal subtotal) {
        return subtotal.multiply(porcentajeImpuesto).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calcularEnvio(List<ItemCarrito> items) {
        if (items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return costoEnvio;
    }

    @Override
    public BigDecimal getPorcentajeImpuesto() {
        return porcentajeImpuesto;
    }

    private ItemCarrito buscarItem(List<ItemCarrito> items, Integer idPostre) {
        for (ItemCarrito item : items) {
            if (item.getIdPostre().equals(idPostre)) {
                return item;
            }
        }
        return null;
    }

    private Postre buscarPostre(Integer idPostre) {
        Postre postre = postreRepository.findById(idPostre)
                .orElseThrow(() -> new IllegalArgumentException("El postre no existe."));
        if (!postre.isActivo()) {
            throw new IllegalArgumentException("El postre no está disponible.");
        }
        return postre;
    }

    private void validarExistencias(Postre postre, int cantidad) {
        if (cantidad > postre.getExistencias()) {
            throw new IllegalStateException("No hay existencias suficientes de " + postre.getNombre()
                    + ". Disponibles: " + postre.getExistencias() + ".");
        }
    }
}
