package com.jimenez.pasteleria.service.impl;

import com.jimenez.pasteleria.domain.RutaAcceso;
import com.jimenez.pasteleria.repository.RutaAccesoRepository;
import com.jimenez.pasteleria.service.RutaAccesoService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RutaAccesoServiceImpl implements RutaAccesoService {

    private final RutaAccesoRepository rutaRepository;

    public RutaAccesoServiceImpl(RutaAccesoRepository rutaRepository) {
        this.rutaRepository = rutaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RutaAcceso> listar() {
        return rutaRepository.findAllByOrderByRequiereRolAscIdRutaAsc();
    }
}
