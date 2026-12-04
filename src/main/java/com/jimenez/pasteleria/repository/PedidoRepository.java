package com.jimenez.pasteleria.repository;

import com.jimenez.pasteleria.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByUsuarioNombreUsuarioOrderByFechaDesc(String nombreUsuario);

    @Query("SELECT DISTINCT p FROM Pedido p "
            + "LEFT JOIN FETCH p.detalles d "
            + "LEFT JOIN FETCH d.postre "
            + "WHERE p.idPedido = :idPedido AND p.usuario.nombreUsuario = :nombreUsuario")
    Optional<Pedido> buscarDelUsuarioConDetalle(@Param("idPedido") Integer idPedido,
            @Param("nombreUsuario") String nombreUsuario);
}
