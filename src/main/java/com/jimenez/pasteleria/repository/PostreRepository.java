package com.jimenez.pasteleria.repository;

import com.jimenez.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PostreRepository extends JpaRepository<Postre, Integer> {

    List<Postre> findAllByOrderByNombreAsc();

    List<Postre> findByActivoTrueOrderByNombreAsc();

    List<Postre> findByCategoriaIdCategoriaAndActivoTrueOrderByNombreAsc(Integer idCategoria);

    @Query("SELECT p FROM Postre p WHERE p.existencias > 0 "
            + "AND p.precio BETWEEN :precioMinimo AND :precioMaximo ORDER BY p.nombre ASC")
    List<Postre> buscarDisponiblesEnRango(@Param("precioMinimo") BigDecimal precioMinimo,
            @Param("precioMaximo") BigDecimal precioMaximo);

    @Query(nativeQuery = true, value = "SELECT p.nombre AS nombre, "
            + "SUM(d.cantidad) AS unidades, "
            + "SUM(d.cantidad * d.precio_historico) AS monto "
            + "FROM detalle_pedido d "
            + "JOIN postre p ON p.id_postre = d.id_postre "
            + "GROUP BY p.id_postre, p.nombre "
            + "ORDER BY monto DESC")
    List<Object[]> reporteVentasPorPostre();
}
