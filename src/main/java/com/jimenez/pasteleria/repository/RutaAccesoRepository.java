package com.jimenez.pasteleria.repository;

import com.jimenez.pasteleria.domain.RutaAcceso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RutaAccesoRepository extends JpaRepository<RutaAcceso, Integer> {

    List<RutaAcceso> findAllByOrderByRequiereRolAscIdRutaAsc();
}
