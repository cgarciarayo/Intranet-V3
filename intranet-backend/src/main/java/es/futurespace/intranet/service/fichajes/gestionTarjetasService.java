package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface gestionTarjetasService {

    List<CtTiposProyecto> getAllTipoProyectos(String userLoggedIn, boolean soloActivos);

    CtTiposProyecto getTipoProyectos(Integer idTipoProyecto, String userLoggedIn) throws IntranetException;

    CtTiposProyecto createTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException;

    CtTiposProyecto updateTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException;

    CtTiposProyecto bajaTipoProyectos(Integer idTipoProyecto, String userLoggedIn) throws IntranetException;
}
