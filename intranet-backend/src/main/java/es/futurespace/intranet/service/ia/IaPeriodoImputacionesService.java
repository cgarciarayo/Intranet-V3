package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.exception.IntranetException;


import java.sql.Date;
import java.util.List;


public interface IaPeriodoImputacionesService {

    List<IaPeriodoImputaciones> getData(Integer idCiaEmpleado, Date fechaInicio,
                                        Date fechaFin, List<Integer> estadosIAs) throws IntranetException;

    List<IaPeriodoImputaciones> getAll();

    List<IaPeriodoImputaciones> getDataWithOutDates(Integer idCiaEmpleado, List<Integer> estadosIAs);

    List<ImputacionesProyectoDTO> getIaAdmin(Date fechaInicio, Date fechaFin, List<Integer> idEstadoImputacion);

}
