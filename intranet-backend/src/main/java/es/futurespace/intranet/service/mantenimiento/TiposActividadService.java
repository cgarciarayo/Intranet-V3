package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;

import java.util.Date;
import java.util.List;

/**
 * Interfaz del servicio de TipoActividad
 */
public interface TiposActividadService {

    CtTiposActividad createTipoActividad(CtTiposActividad ctTiposActividad) throws IntranetException;

    CtTiposActividad updateTipoActividad(CtTiposActividad ctTiposActividad) throws IntranetException;

    CtTiposActividad bajaTipoActividad(Integer idTipoActividad) throws IntranetException;

    List<CtTiposActividad> getAllTipoActividad(boolean filterActive);
    List<CtTiposActividad> getActividad(Integer idProyecto, boolean filterActive);

    CtTiposActividad getTipoActividad(Integer idTipoActividad) throws IntranetException;

    List<CtTiposActividad> getAllActiveActivityTypesOnDateRange(Date fechaInicio, Date fechaFin);

    CtTiposActividad activarTipoActividad(CtTiposActividad tipoActividad) throws IntranetException;
}
