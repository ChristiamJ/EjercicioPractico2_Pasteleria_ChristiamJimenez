package com.jimenez.pasteleria.service;

import com.jimenez.pasteleria.domain.Rol;
import com.jimenez.pasteleria.domain.Usuario;
import java.util.List;
import java.util.Optional;

public interface CuentaUsuarioService {

    List<Usuario> listar();

    List<Rol> listarRoles();

    Optional<Usuario> buscar(Integer idUsuario);

    void actualizar(Usuario datos, List<Integer> idsRoles);

    void cambiarEstado(Integer idUsuario);

    void eliminar(Integer idUsuario);
}
