package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoEjecucionDTO;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;

public interface EjecucionesService {

    List<ProyectoEjecucionDTO> getEjecucionesByIdProyecto(Integer idProyecto);

    List<DistribucionRentabilidadDTO> getAllProjectsExecution(Date fechaInicio, Date fechaFin,
                                                              List<Integer> idsProjects, List<Integer> idsUnit,
                                                              List<Integer> idsCostumers, Boolean filterActive, String rolEmpleado);

    Page<RtEjecucionesRent> obtenerEjecucionesCreadasOModificadasDesde(Date fecha, Pageable pageable);

}
