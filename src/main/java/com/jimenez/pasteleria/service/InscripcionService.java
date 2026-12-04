package com.jimenez.pasteleria.service;

import com.jimenez.pasteleria.domain.Usuario;

public interface InscripcionService {

    void registrar(Usuario usuario);

    boolean activar(String token);
}
