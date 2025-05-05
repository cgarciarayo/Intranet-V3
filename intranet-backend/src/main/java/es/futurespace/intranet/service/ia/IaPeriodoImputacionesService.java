package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.IAsPasadasDTO;
import es.futurespace.intranet.dto.ia.IaPeriodoImputacionesUpdateDTO;
import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import es.futurespace.intranet.dto.ia.ValidacionIAsHorasDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.util.Pair;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;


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

    /**
     * Obtiene un IaPeriodoImputaciones por su ID.
     * @param id El ID del periodo de imputación a buscar.
     * @return Un Optional conteniendo el IaPeriodoImputaciones si se encuentra, o vacío si no.
     */
    Optional<IaPeriodoImputaciones> findById(Integer id);

    /**
     * Actualiza parcialmente un IaPeriodoImputaciones existente usando datos de un DTO.
     * Solo los campos presentes (no null) en el DTO se usarán para actualizar la entidad.
     * @param id El ID del periodo a actualizar parcialmente.
     * @param periodoUpdateDTO DTO con los campos a modificar. Los campos null en el DTO se ignoran.
     * @return El IaPeriodoImputaciones actualizado.
     * @throws IntranetException Si el periodo no se encuentra o hay un error de validación/negocio.
     */
    IaPeriodoImputaciones patch(Integer id, IaPeriodoImputacionesUpdateDTO periodoUpdateDTO) throws IntranetException;

    // IaPeriodoImputaciones update(Integer id, IaPeriodoImputacionesUpdateDTO periodoUpdateDTO) throws IntranetException;
}

