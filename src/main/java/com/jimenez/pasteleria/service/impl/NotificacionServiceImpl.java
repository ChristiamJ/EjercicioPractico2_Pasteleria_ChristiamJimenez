package com.jimenez.pasteleria.service.impl;

import com.jimenez.pasteleria.domain.Usuario;
import com.jimenez.pasteleria.service.NotificacionService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class NotificacionServiceImpl implements NotificacionService {

    private final JavaMailSender enviadorCorreo;
    private final MessageSource messageSource;

    @Value("${servidor.http}")
    private String servidor;

    public NotificacionServiceImpl(JavaMailSender enviadorCorreo, MessageSource messageSource) {
        this.enviadorCorreo = enviadorCorreo;
        this.messageSource = messageSource;
    }

    @Override
    public void enviarCorreoActivacion(Usuario usuario) throws MessagingException {
        String cuerpo = messageSource.getMessage("correo.activacion.cuerpo", null, Locale.getDefault());
        cuerpo = String.format(cuerpo, usuario.getNombres(), usuario.getApellido(),
                servidor, usuario.getTokenActivacion());
        String asunto = messageSource.getMessage("correo.activacion.asunto", null, Locale.getDefault());

        MimeMessage mensaje = enviadorCorreo.createMimeMessage();
        MimeMessageHelper ayudante = new MimeMessageHelper(mensaje, true, "UTF-8");
        ayudante.setTo(usuario.getCorreoElectronico());
        ayudante.setSubject(asunto);
        ayudante.setText(cuerpo, true);
        enviadorCorreo.send(mensaje);
    }
}
