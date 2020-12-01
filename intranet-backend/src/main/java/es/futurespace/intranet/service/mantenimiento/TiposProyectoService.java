package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface TiposProyectoService {

    //Obtiene todos los puestos
    List<CtTiposProyecto> getAllTipoProyectos(String userLoggedIn, boolean soloActivos);
    //Obtiene el puesto con idPuesto pasado por parámetro
    CtTiposProyecto getTipoProyectos(Integer idTipoProyecto, String userLoggedIn) throws IntranetException;
    //Da de alta un puesto
    CtTiposProyecto createTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException;
    //Modifica un puesto
    CtTiposProyecto updateTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException;
    //Da de baja un puesto
    CtTiposProyecto bajaTipoProyectos(Integer idTipoProyecto, String userLoggedIn) throws IntranetException;
    //Valida una descripción nula

}
