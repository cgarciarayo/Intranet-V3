package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.ImputacionesHorasDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;

import java.sql.Date;
import java.text.ParseException;
import java.util.List;

public interface IaImputacionesHorasService {

    List<IaImputacionesHoras> getAllIas();

    List<IaImputacionesHoras> searchIasEmployee(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion);

    //pureba del DTO
    List<ImputacionesHorasDTO> searchIAs(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion) throws ParseException;
}
