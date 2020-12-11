package es.futurespace.intranet.service.mantenimiento.empleado;

import es.futurespace.intranet.controller.proyectos.ProyectoResource;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@Service
public class EmpleadoServiceImpl implements EmpleadoService {

    @Autowired
    EmpleadoRepository empleadoRepository;

    private final Logger log = FsLogManager.getLogger(ProyectoResource.class);
    private final Logger logError = FsLogManager.getErrorLog();

    /**
     * Método que consulta la procedencia de un empleado en una fecha determinada
     * @param idCiaEmpleado id cia del empleado por el que se realiza la consulta
     * @param fechaActividad fecha por la que se quiere consultar
     * @return devuelve la procedencia del empleado para la fecha consultada
     */
    public String getProcedenciaEnFechaIAS (Integer idCiaEmpleado, Date fechaActividad) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getProcedenciaEnFechaIAS", trid, RequestMethod.GET);

        String procedenciaActual = empleadoRepository.findProcedencia(idCiaEmpleado);

        //Buscar en histórico cambio de sede con fecha modificación menor a la fecha de la ia
        String procedenciaHistorico = empleadoRepository.findProcedenciaHistorico(idCiaEmpleado, fechaActividad);

        if(procedenciaHistorico != null){
            return procedenciaHistorico;
        }
        else{
            return procedenciaActual;
        }
    }

    /**
     *
     * */
    public Empleado findByEmailAndActive(String email) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - findByEmailAndActive", trid, RequestMethod.GET);

        return empleadoRepository.findByEmailAndActive(email);
    }

    public Empleado findEmpleadoById(Long id){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - findEmpleadoById", trid, RequestMethod.GET);

        return empleadoRepository.findById(id).orElse(null);
    }

    public List<Empleado> empleadosPorIds(List<Long> ids){
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - empleadosPorIds", trid, RequestMethod.GET);

        return empleadoRepository.empleadosPorIds(ids);
    }


}
