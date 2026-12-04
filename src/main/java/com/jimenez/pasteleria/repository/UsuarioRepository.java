package com.jimenez.pasteleria.repository;

import com.jimenez.pasteleria.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByNombreUsuarioAndHabilitadoTrue(String nombreUsuario);

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    Optional<Usuario> findByCorreoElectronico(String correoElectronico);

    Optional<Usuario> findByTokenActivacion(String tokenActivacion);

    boolean existsByNombreUsuario(String nombreUsuario);

    boolean existsByCorreoElectronico(String correoElectronico);

    @Query("SELECT DISTINCT u FROM Usuario u LEFT JOIN FETCH u.rolesAsignados ORDER BY u.apellido ASC")
    List<Usuario> listarConRoles();
}
