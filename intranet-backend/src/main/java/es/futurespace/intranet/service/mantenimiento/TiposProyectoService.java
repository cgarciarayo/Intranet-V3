package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

/**
 * Interfaz del servicio de TipoProyecto
 */
public interface TiposProyectoService {

    List<CtTiposProyecto> getAllTipoProyectos(boolean soloActivos);

    CtTiposProyecto getTipoProyectos(Integer idTipoProyecto) throws IntranetException;

    CtTiposProyecto createTipoProyectos(CtTiposProyecto ctTiposProyecto) throws IntranetException;

    CtTiposProyecto updateTipoProyectos(CtTiposProyecto ctTiposProyecto) throws IntranetException;

    CtTiposProyecto bajaTipoProyectos(Integer idTipoProyecto) throws IntranetException;
}
