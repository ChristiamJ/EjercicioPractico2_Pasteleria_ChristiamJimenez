package com.jimenez.pasteleria.service;

import com.jimenez.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PostreService {

    List<Postre> listar(boolean soloActivos);

    Optional<Postre> buscar(Integer idPostre);

    void guardar(Postre postre);

    void eliminar(Integer idPostre);

    List<Postre> consultarPorCategoria(Integer idCategoria);

    List<Postre> consultarDisponiblesEnRango(BigDecimal precioMinimo, BigDecimal precioMaximo);

    List<Object[]> reporteVentasPorPostre();
}
