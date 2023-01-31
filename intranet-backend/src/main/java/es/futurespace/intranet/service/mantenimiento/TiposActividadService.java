package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.exception.IntranetException;

import java.sql.Date;
import java.util.List;

/**
 * Interfaz del servicio de TipoActividad
 */
public interface TiposActividadService {


    CtTiposActividad createTipoActividad(CtTiposActividad ctTiposActividad, String userLoggedIn) throws Exception;

    CtTiposActividad updateTipoActividad(CtTiposActividad ctTiposActividad, String userLoggedIn) throws Exception;

    CtTiposActividad bajaTipoActividad(Integer idTipoActividad, String userLoggedIn) throws Exception;

    List<CtTiposActividad> getAllTipoActividad(String userLoggedIn, boolean filterActive);

    List<CtTiposActividad> getAllTipoActividadIA(String userLoggedIn);

    List<CtTiposActividad> getTipoActividadActivas(String userLoggedIn, boolean filterActive);

    CtTiposActividad getTipoActividad(Integer idTipoActividad, String userLoggedIn) throws IntranetException;

    List<CtTiposActividad> getAllTipoActividadIQA(String userLoggedIn);

    List<CtTiposActividad> getAllTipoActividadIQAFuture(String userLoggedIn);

    List<CtTiposActividad> getAllTipoActividadIQAFutureLargoPlazo(String userLoggedIn);

    List<CtTiposActividad> getAllActiveActivityTypesOnDateRange(Date fechaInicio, Date fechaFin, Integer userUidCia,
                                                                String userLoggedIn);

    CtTiposActividad activarTipoActividad(CtTiposActividad tipoActividad, String userLoggedIn) throws Exception;
}
