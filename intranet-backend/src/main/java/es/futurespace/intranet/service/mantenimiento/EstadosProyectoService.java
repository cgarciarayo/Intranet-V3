package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a EstadosProyecto
 */
public interface EstadosProyectoService {

    //Obtiene todos los EstadosProyecto
    List<CtEstadosProyecto> getAllEstadosProyecto(boolean filterActive);

    //Da de alta un ctEstadosProyecto
    CtEstadosProyecto createEstadosProyecto(CtEstadosProyecto ctEstadosProyecto) throws Exception;

    //Modifica un puesto
    CtEstadosProyecto updateEstadosProyecto(CtEstadosProyecto ctEstadosProyecto) throws Exception;

    //Da de baja un puesto
    CtEstadosProyecto bajaEstadosProyecto(Integer idEstadoProyecto) throws Exception;

    List<CtEstadosProyecto> getEstadosProyectoForActiveProjectsOrAllProjects(boolean filterActive);

    CtEstadosProyecto activarEstadosProyecto(CtEstadosProyecto estadoPoyecto) throws Exception;

}
