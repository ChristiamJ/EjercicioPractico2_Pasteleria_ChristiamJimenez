package com.jimenez.pasteleria.service.impl;

import com.jimenez.pasteleria.domain.Rol;
import com.jimenez.pasteleria.domain.Usuario;
import com.jimenez.pasteleria.repository.RolRepository;
import com.jimenez.pasteleria.repository.UsuarioRepository;
import com.jimenez.pasteleria.service.CuentaUsuarioService;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CuentaUsuarioServiceImpl implements CuentaUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    public CuentaUsuarioServiceImpl(UsuarioRepository usuarioRepository, RolRepository rolRepository) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.listarConRoles();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscar(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Override
    @Transactional
    public void actualizar(Usuario datos, List<Integer> idsRoles) {
        Usuario usuario = usuarioRepository.findById(datos.getIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));

        Optional<Usuario> otro = usuarioRepository.findByCorreoElectronico(datos.getCorreoElectronico());
        if (otro.isPresent() && !otro.get().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new IllegalStateException("Ya existe otro usuario con ese correo.");
        }

        usuario.setNombres(datos.getNombres());
        usuario.setApellido(datos.getApellido());
        usuario.setCorreoElectronico(datos.getCorreoElectronico());
        usuario.setHabilitado(datos.isHabilitado());

        usuario.getRolesAsignados().clear();
        if (idsRoles != null) {
            usuario.getRolesAsignados().addAll(new HashSet<>(rolRepository.findAllById(idsRoles)));
        }
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void cambiarEstado(Integer idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));
        usuario.setHabilitado(!usuario.isHabilitado());
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void eliminar(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new IllegalArgumentException("El usuario no existe.");
        }
        try {
            usuarioRepository.deleteById(idUsuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el usuario porque tiene pedidos asociados.");
        }
    }
}
