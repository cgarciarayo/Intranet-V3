package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.EstadosProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface EstadosProyectoService {

    //Obtiene todos los EstadosProyecto
    List<CtEstadosProyecto> getAllEstadosProyecto(String userLoggedIn, boolean filterActive);
    //Obtiene un EstadosProyecto con idEstadosProyecto pasado por parámetro
    //CtEstadosProyecto getEstadosProyecto(Integer idEstadosProyecto, String userLoggedIn) throws IntranetException;
    //Da de alta un ctEstadosProyecto
    CtEstadosProyecto createEstadosProyecto(CtEstadosProyecto ctEstadosProyecto, String userLoggedIn) throws Exception;
    //Modifica un puesto
    CtEstadosProyecto updateEstadosProyecto(CtEstadosProyecto ctEstadosProyecto, String userLoggedIn) throws Exception;
    //Da de baja un puesto
    CtEstadosProyecto bajaEstadosProyecto(Integer idEstadosProyecto, String userLoggedIn) throws Exception;

}
