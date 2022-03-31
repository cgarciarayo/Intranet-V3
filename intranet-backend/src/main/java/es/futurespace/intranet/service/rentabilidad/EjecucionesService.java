package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.CostePuestosDTO;
import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.exception.IntranetException;

import java.sql.Date;
import java.util.List;
import java.util.Map;

public interface EjecucionesService {

    EjecucionesProyectoDTO getEjecucionesByIdProyecto(Integer idProyecto) throws IntranetException;

    CostePuestosDTO getCostePuestos();

    void saveEjecuciones(EjecucionesProyectoDTO ejecucionesProyectoDTO) throws IntranetException;

    void updateDistribucionIngresos(Integer idProyecto) throws IntranetException;

    public void updateCostesTotales(Integer idProyecto) throws IntranetException;

    List<DistribucionRentabilidadDTO> getAllProjectsExecution(Date fechaInicio, Date fechaFin,
                                                              List<Integer> idsProjects, List<Integer> idsUnit,
                                                              List<Integer> idsCostumers);

}
