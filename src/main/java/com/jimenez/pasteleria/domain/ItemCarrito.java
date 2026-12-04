package com.jimenez.pasteleria.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemCarrito implements Serializable {

    private Integer idPostre;
    private String nombre;
    private BigDecimal precioUnitario;
    private int cantidad;

    public BigDecimal getSubtotalLinea() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
