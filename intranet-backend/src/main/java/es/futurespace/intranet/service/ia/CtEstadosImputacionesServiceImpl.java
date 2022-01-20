package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.repository.ia.CtEstadosImputacionesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CtEstadosImputacionesServiceImpl implements CtEstadosImputacionesService {


    @Autowired
    CtEstadosImputacionesRepository ctEstadosImputacionesRepository;

    @Override
    public List<CtEstadosImputaciones> getAll() {

        List<CtEstadosImputaciones> estadosIAs = ctEstadosImputacionesRepository.findAll();
        return estadosIAs;

    }

}
