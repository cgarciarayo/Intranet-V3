package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.dto.permisos.TipoPermisoDTO;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * SERVICIO DE TIPO DE PERMISOS
 */
public interface PermisosService {


    List<TipoPermisoDTO> getAllPermisos() throws IntranetException;


    void createPermiso(TipoPermisoDTO permiso) throws IntranetException;


    CtTipoPermiso updatePermiso(TipoPermisoDTO permiso) throws IntranetException;


    void bajaPermiso(Integer idPermiso) throws IntranetException;

    void deletePermiso(Integer idPermiso) throws IntranetException;


    CtTipoPermiso activarPermiso(Integer idPermiso) throws IntranetException;








}
