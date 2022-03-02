package es.futurespace.intranet.service.ia;


import es.futurespace.intranet.entity.ia.IaImputacionesHoras;

import java.sql.Date;
import java.util.List;

public interface IaImputacionesHorasService {

    List<IaImputacionesHoras> getAllIas();

/*    Boolean saveIALargoPlazo(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto,
                             List<Integer> tipoActividad, *//*List<Integer> idEstadoImputacion,*//* List<Integer> idImputacionProyecto,
                             List<Float> L, List<Float> M, List<Float> X, List<Float> J, List<Float> V);*/

    List<IaImputacionesHoras> searchIasEmployee(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion);


}
