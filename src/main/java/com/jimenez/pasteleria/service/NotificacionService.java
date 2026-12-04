package com.jimenez.pasteleria.service;

import com.jimenez.pasteleria.domain.Usuario;
import jakarta.mail.MessagingException;

public interface NotificacionService {

    void enviarCorreoActivacion(Usuario usuario) throws MessagingException;
}
