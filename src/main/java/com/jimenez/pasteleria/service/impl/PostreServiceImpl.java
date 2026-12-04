package com.jimenez.pasteleria.service.impl;

import com.jimenez.pasteleria.domain.Postre;
import com.jimenez.pasteleria.repository.PostreRepository;
import com.jimenez.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostreServiceImpl implements PostreService {

    private final PostreRepository postreRepository;

    public PostreServiceImpl(PostreRepository postreRepository) {
        this.postreRepository = postreRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> listar(boolean soloActivos) {
        if (soloActivos) {
            return postreRepository.findByActivoTrueOrderByNombreAsc();
        }
        return postreRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Postre> buscar(Integer idPostre) {
        return postreRepository.findById(idPostre);
    }

    @Override
    @Transactional
    public void guardar(Postre postre) {
        postreRepository.save(postre);
    }

    @Override
    @Transactional
    public void eliminar(Integer idPostre) {
        if (!postreRepository.existsById(idPostre)) {
            throw new IllegalArgumentException("El postre no existe.");
        }
        try {
            postreRepository.deleteById(idPostre);
            postreRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el postre porque tiene pedidos asociados.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultarPorCategoria(Integer idCategoria) {
        return postreRepository.findByCategoriaIdCategoriaAndActivoTrueOrderByNombreAsc(idCategoria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultarDisponiblesEnRango(BigDecimal precioMinimo, BigDecimal precioMaximo) {
        return postreRepository.buscarDisponiblesEnRango(precioMinimo, precioMaximo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> reporteVentasPorPostre() {
        return postreRepository.reporteVentasPorPostre();
    }
}
