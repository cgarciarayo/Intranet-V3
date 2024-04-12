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

    /*@Transactional
    public void migrarHorasAlProyectoHijo(Integer idProyectoPadre, Integer idProyectoHijo) throws IntranetException {
        try {
            // Obtener todas las imputaciones asociadas al proyecto padre
            List<IaImputacionesProyectos> imputaciones = imputacionesProyectosRepository.findByProyectoId(idProyectoPadre);

            // Verificar si hay imputaciones a migrar
            if (imputaciones.isEmpty()) {
                log.info("No se encontraron imputaciones para migrar del proyecto padre con ID: {}", idProyectoPadre);
                return;
            }

            // Migrar cada imputación al proyecto hijo
            for (IaImputacionesProyectos imputacion : imputaciones) {
                imputacionesProyectosRepository.updateActividadDesarrolloProductoProyectoPadre(imputacion.getIdImputacionProyecto(), idProyectoHijo);
            }

            log.info("Se migraron todas las imputaciones del proyecto padre con ID: {} al proyecto hijo con ID: {}", idProyectoPadre, idProyectoHijo);
        } catch (Exception e) {
            log.error("Error al migrar imputaciones al proyecto hijo", e);
            throw new IntranetException("Error al migrar horas al proyecto hijo: " + e.getMessage());
        }
    }*/
}
