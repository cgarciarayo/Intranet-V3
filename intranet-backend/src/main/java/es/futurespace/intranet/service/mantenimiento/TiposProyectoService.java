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
    void validateNombre(String nombre, String userLoggedIn) throws IntranetException;
    //Valida un id inexistente
    void validateId(Integer idTipoProyecto, String userLoggedIn) throws IntranetException;
    //Valida que la descripción no exista en un puesto no dado de baja
    void validateNombreExists(TipoProyectoOnStartupCache tipoProyectosCache, int idNombre, String nombre,
                              String userLoggedIn) throws IntranetException;

}
