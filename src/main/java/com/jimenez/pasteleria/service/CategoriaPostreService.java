package com.jimenez.pasteleria.service;

import com.jimenez.pasteleria.domain.CategoriaPostre;
import java.util.List;
import java.util.Optional;

public interface CategoriaPostreService {

    List<CategoriaPostre> listar(boolean soloActivas);

    Optional<CategoriaPostre> buscar(Integer idCategoria);

    void guardar(CategoriaPostre categoria);

    void eliminar(Integer idCategoria);
}
