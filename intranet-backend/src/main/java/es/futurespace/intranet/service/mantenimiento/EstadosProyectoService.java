package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a EstadosProyecto
 */
public interface EstadosProyectoService {

    //Obtiene todos los EstadosProyecto
    List<CtEstadosProyecto> getAllEstadosProyecto(String userLoggedIn, boolean filterActive);

    //Da de alta un ctEstadosProyecto
    CtEstadosProyecto createEstadosProyecto(CtEstadosProyecto ctEstadosProyecto, String userLoggedIn) throws Exception;

    //Modifica un puesto
    CtEstadosProyecto updateEstadosProyecto(CtEstadosProyecto ctEstadosProyecto, String userLoggedIn) throws Exception;

    //Da de baja un puesto
    CtEstadosProyecto bajaEstadosProyecto(Integer idEstadoProyecto, String userLoggedIn) throws Exception;

    List<CtEstadosProyecto> getEstadosProyectoForActiveProjectsOrAllProjects(String userLoggedIn, boolean filterActive);

    CtEstadosProyecto altaEstadosProyecto(CtEstadosProyecto estadoPoyecto, String userLoggedIn) throws Exception;

}
