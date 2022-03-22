package es.futurespace.intranet.service.ia;


import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.ImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.Calendar;
import java.util.List;


@Service
public class IaImputacionesHorasServiceImpl implements IaImputacionesHorasService {

    private final IaImputacionesHorasRepository imputacionesHorasRepository;

    @Autowired
    public IaImputacionesHorasServiceImpl(PeriodoImputacionesRepository periodoImputacionesRepository, IaImputacionesHorasRepository imputacionesHorasRepository, ImputacionesProyectosRepository imputacionesProyectosRepository, ProyectoRepository proyectosRepository) {
        this.imputacionesHorasRepository = imputacionesHorasRepository;
    }

    /**
     * método para devolver todas las IAs, sin implementar en el controller
     **/
    @Override
    public List<IaImputacionesHoras> getAllIas() {
        return imputacionesHorasRepository.findAll();
    }

    //////////////////// CONSULTA DINÁMICA ///////////////

    /**
     * Método que devolvera una consulta u otra dependiendo de los parámetros que se le provean
     **/

    @Override
    public List<IaImputacionesHoras> searchIasEmployee(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion) {

        List<IaImputacionesHoras> ias;

        if (idUnidadEjecucion.isEmpty() && idProyecto.isEmpty()) {
            try {
                ias = imputacionesHorasRepository.getIAsEmployeeDate(idCiaEmpleado, fechaInicio, fechaFin);
                return ias;
            } catch (Exception e) {
                throw e;
            }
        } else if (idUnidadEjecucion.isEmpty()) {

            try {
                ias = imputacionesHorasRepository.getIAsEmployeeDateAndProjects(idCiaEmpleado, fechaInicio, fechaFin, idProyecto);
                return ias;
            } catch (Exception e) {
                throw e;
            }
        } else if (idProyecto.isEmpty()) {
            try {
                ias = imputacionesHorasRepository.getIAsDateAndUnit(idCiaEmpleado, fechaInicio, fechaFin, idUnidadEjecucion);
                return ias;
            } catch (Exception e) {
                throw e;
            }
        } else {
            try {
                ias = imputacionesHorasRepository.getIAsEmployeeDateProjectAndUnit(idCiaEmpleado, fechaInicio, fechaFin, idProyecto, idUnidadEjecucion);
                return ias;
            } catch (Exception e) {
                throw e;
            }
        }


    }


}
