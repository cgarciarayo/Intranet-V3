package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.CostePuestosDTO;
import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.exception.IntranetException;

import java.math.BigDecimal;
import java.sql.Date;
import java.text.ParseException;
import java.util.List;

public interface EjecucionesService {

    EjecucionesProyectoDTO getEjecucionesByIdProyecto(Integer idProyecto) throws IntranetException;

    CostePuestosDTO getCostePuestos();

    List<BigDecimal> getCostePuestosMedio(Integer idProyecto) throws IntranetException;

    void revisarGuardarEjecuciones(EjecucionesProyectoDTO ejecucionesProyectoDTO) throws IntranetException;

    List<RtEjecuciones> actualizarDistribucionIngresos(Integer idProyecto) throws IntranetException;

    void updateCostesTotales(Integer idProyecto) throws IntranetException;

    List<DistribucionRentabilidadDTO> getAllProjectsExecution(Date fechaInicio, Date fechaFin,
                                                              List<Integer> idsProjects, List<Integer> idsUnit,
                                                              List<Integer> idsCostumers);

    void integrarIAsRentabilidad(String fechaInicioRango,
                                 String fechaFinRango,
                                 List<Integer> idsProyecto) throws ParseException, IntranetException;

    void integrarIAsRentabilidadCron();

}
