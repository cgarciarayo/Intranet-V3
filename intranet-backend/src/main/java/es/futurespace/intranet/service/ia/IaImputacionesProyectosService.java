package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    /*public void deleteIAsProyectoPadre(Integer idProyectoPadre)  {
        imputacionesProyectosRepository.deleteIAsProyectoPadre(idProyectoPadre);
    }*/
}
