package com.jimenez.pasteleria.service.impl;

import com.jimenez.pasteleria.domain.Rol;
import com.jimenez.pasteleria.domain.Usuario;
import com.jimenez.pasteleria.repository.RolRepository;
import com.jimenez.pasteleria.repository.UsuarioRepository;
import com.jimenez.pasteleria.service.InscripcionService;
import com.jimenez.pasteleria.service.NotificacionService;
import jakarta.mail.MessagingException;
import java.util.Optional;
import java.util.UUID;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InscripcionServiceImpl implements InscripcionService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final NotificacionService notificacionService;
    private final PasswordEncoder codificador;

    public InscripcionServiceImpl(UsuarioRepository usuarioRepository, RolRepository rolRepository,
            NotificacionService notificacionService, PasswordEncoder codificador) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.notificacionService = notificacionService;
        this.codificador = codificador;
    }

    @Override
    @Transactional
    public void registrar(Usuario usuario) {
        if (usuarioRepository.existsByNombreUsuario(usuario.getNombreUsuario())) {
            throw new IllegalStateException("Ya existe un usuario con ese nombre.");
        }
        if (usuarioRepository.existsByCorreoElectronico(usuario.getCorreoElectronico())) {
            throw new IllegalStateException("Ya existe un usuario con ese correo.");
        }
        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException("No existe el rol CLIENTE en la base de datos."));

        usuario.setClave(codificador.encode(usuario.getClave()));
        usuario.setHabilitado(false);
        usuario.setTokenActivacion(UUID.randomUUID().toString().replace("-", ""));
        usuario.getRolesAsignados().add(rolCliente);
        usuarioRepository.save(usuario);

        try {
            notificacionService.enviarCorreoActivacion(usuario);
        } catch (MessagingException | MailException e) {
            throw new IllegalStateException("No se pudo enviar el correo de activación. Intente de nuevo.");
        }
    }

    @Override
    @Transactional
    public boolean activar(String token) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByTokenActivacion(token);
        if (usuarioOpt.isEmpty()) {
            return false;
        }
        Usuario usuario = usuarioOpt.get();
        usuario.setHabilitado(true);
        usuario.setTokenActivacion(null);
        usuarioRepository.save(usuario);
        return true;
    }
}
