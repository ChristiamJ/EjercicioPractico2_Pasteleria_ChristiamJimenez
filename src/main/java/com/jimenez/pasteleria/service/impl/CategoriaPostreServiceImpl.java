package com.jimenez.pasteleria.service.impl;

import com.jimenez.pasteleria.domain.CategoriaPostre;
import com.jimenez.pasteleria.repository.CategoriaPostreRepository;
import com.jimenez.pasteleria.service.CategoriaPostreService;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaPostreServiceImpl implements CategoriaPostreService {

    private final CategoriaPostreRepository categoriaRepository;

    public CategoriaPostreServiceImpl(CategoriaPostreRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaPostre> listar(boolean soloActivas) {
        if (soloActivas) {
            return categoriaRepository.findByActivoTrueOrderByNombreAsc();
        }
        return categoriaRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoriaPostre> buscar(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria);
    }

    @Override
    @Transactional
    public void guardar(CategoriaPostre categoria) {
        try {
            categoriaRepository.saveAndFlush(categoria);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("Ya existe una categoría con ese nombre.");
        }
    }

    @Override
    @Transactional
    public void eliminar(Integer idCategoria) {
        if (!categoriaRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("La categoría no existe.");
        }
        try {
            categoriaRepository.deleteById(idCategoria);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la categoría porque tiene postres asociados.");
        }
    }
}
