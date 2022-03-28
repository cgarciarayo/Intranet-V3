package es.futurespace.intranet.service.ia;


import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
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
import java.util.ArrayList;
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



    /**
     * Método que devolverá una lista de imputaciones del empleado
     **/

    @Override
    public List<ImputacionesEmpleadoDTO> searchIasEmployee(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion) {

        List<ImputacionesEmpleadoDTO>  listIAsEmployee = new ArrayList<>();
        try {
            List<IaImputacionesHoras> ias = imputacionesHorasRepository.getIAsEmployeeIAs(idCiaEmpleado, fechaInicio, fechaFin, idProyecto, idUnidadEjecucion);
            for(IaImputacionesHoras ia : ias){
                if(ia.getHorasImputadas() > 0){ //si tiene horas imputadas se crea el objeto
                    ImputacionesEmpleadoDTO iaEmployee = new ImputacionesEmpleadoDTO();

                    iaEmployee.setCodigo(ia.getImputacionProyecto().getIdProyecto());
                    iaEmployee.setNombre(ia.getImputacionProyecto().getProyecto().getNombre());
                    iaEmployee.setUnidad(ia.getImputacionProyecto().getProyecto().getUnidadEjecucion() != null ? ia.getImputacionProyecto().getProyecto().getUnidadEjecucion().getNombre() : "");
                    iaEmployee.setActividad(ia.getImputacionProyecto().getTipoActividad().getNombre());
                    iaEmployee.setFecha(ia.getFechaImputacion());
                    iaEmployee.setHorasImputadas(ia.getHorasImputadas());
                    iaEmployee.setEstado(ia.getImputacionProyecto().getEstadoImputacion().getNombre());

                    listIAsEmployee.add(iaEmployee);
                }
            }
            return listIAsEmployee;

        } catch (Exception e) {
            throw e;
        }

    }


}
