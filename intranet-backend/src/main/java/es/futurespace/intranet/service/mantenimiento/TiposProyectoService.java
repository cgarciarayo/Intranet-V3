package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

/**
 * Interfaz del servicio de TipoProyecto
 */
public interface TiposProyectoService {


    List<CtTiposProyecto> getAllTipoProyectos(String userLoggedIn, boolean soloActivos);

    CtTiposProyecto getTipoProyectos(Integer idTipoProyecto, String userLoggedIn) throws IntranetException;

    List<CtTiposProyecto> getAllTipoProyectos(boolean soloActivos);

    CtTiposProyecto getTipoProyectos(Integer idTipoProyecto) throws IntranetException;

    CtTiposProyecto createTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException;

    CtTiposProyecto updateTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException;

    CtTiposProyecto bajaTipoProyectos(Integer idTipoProyecto, String userLoggedIn) throws IntranetException;


}
