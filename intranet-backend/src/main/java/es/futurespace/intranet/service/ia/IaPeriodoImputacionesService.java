package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.IAsPasadasDTO;
import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import es.futurespace.intranet.dto.ia.ValidacionIAsHorasDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.util.Pair;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;


public interface IaPeriodoImputacionesService {

    List<IAsPasadasDTO> getData(Integer idCiaEmpleado, Date fechaInicio,
                                Date fechaFin, List<Integer> estadosIAs) throws IntranetException;

    List<IaPeriodoImputaciones> getAll();

    List<IaPeriodoImputaciones> getDataWithOutDates(Integer idCiaEmpleado, List<Integer> estadosIAs) throws IntranetException;

    List<ImputacionesProyectoDTO> getIaAdmin(Date fechaInicio, Date fechaFin, List<Integer> idEstadoImputacion) throws IntranetException;

    List<List<Date>> getPeriodosWithImputaciones(Date fechaInicio, Date fechaFin, List<Integer> estadosImputacion, String vistaOrigen) throws IntranetException;

    Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> getImputacionesByPeriodAndState(Date fechaInicio, Date fechaFin, Integer idEstadoImputacion, String vistaOrigen) throws IntranetException;

    Map<String, Map<String, Map<String, List<List<ValidacionIAsHorasDTO>>>>> getImputacionesPendientesValidar(String vistaOrigen) throws IntranetException;

    void validateIAByIdImputacionProyecto(List<Integer> idImputacionProyecto, boolean estado, String comentario) throws IntranetException;


    Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> getImputationOtherProjectsInfo(Date fechaInicio, Date fechaFin, String vistaOrigen) throws IntranetException;

    void createIaVacia() throws IntranetException;

    Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> getImputacionesEmpleadosNoPL(Date fechaInicio, Date fechaFin, Integer userLoggedId) throws IntranetException;
}
