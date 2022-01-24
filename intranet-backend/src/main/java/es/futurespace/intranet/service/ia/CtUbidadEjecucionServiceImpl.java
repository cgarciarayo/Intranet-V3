package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.CtUnidadEjecucion;
import es.futurespace.intranet.repository.ia.CtUnidadEjecucionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CtUbidadEjecucionServiceImpl implements CtUnidadEjecucionService{

    @Autowired
    private CtUnidadEjecucionRepository CtUnidadEjecucionRepository;

    @Override
    public List<CtUnidadEjecucion> getAllUnit() {
        return CtUnidadEjecucionRepository.findAll();
    }
}
