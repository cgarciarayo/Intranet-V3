package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class IaImputacionesProyectosService {
    private static final Logger log = LoggerFactory.getLogger(IaImputacionesProyectosService.class);
    private final IaImputacionesProyectosRepository imputacionesProyectosRepository;

    @Autowired
    public IaImputacionesProyectosService(IaImputacionesProyectosRepository imputacionesProyectosRepository) {
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
    }

    public boolean existsByProyectoPadre(Integer idProyectoPadre) {
        return imputacionesProyectosRepository.countByProyectoPadre(idProyectoPadre) > 0;
    }
}
