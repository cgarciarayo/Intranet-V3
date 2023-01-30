package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.repository.ia.CtEstadosImputacionesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CtEstadosImputacionesServiceImpl implements CtEstadosImputacionesService {

    private final CtEstadosImputacionesRepository ctEstadosImputacionesRepository;

    @Autowired
    public CtEstadosImputacionesServiceImpl(CtEstadosImputacionesRepository ctEstadosImputacionesRepository) {
        this.ctEstadosImputacionesRepository = ctEstadosImputacionesRepository;
    }

    @Override
    public List<CtEstadosImputaciones> getAll() {
        return ctEstadosImputacionesRepository.findAll();
    }

}
