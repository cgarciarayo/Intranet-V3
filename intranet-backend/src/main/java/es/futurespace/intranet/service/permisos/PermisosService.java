package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.exception.IntranetException;
import io.swagger.models.auth.In;

import java.util.List;

public interface PermisosService {

    /**
     * Método para obtener todos los permisos
     * @return Lista de permisos
     * @throws IntranetException
     */
    List<CtTipoPermiso> getAllPermisos(String userTextFilter,Boolean activos)throws IntranetException;



    /**
     * Método para crear permiso
     * @param permiso Permiso que se va a insertar en la Bade de datos
     * @return el permiso que se da de alta
     * @throws IntranetException
     */
    CtTipoPermiso createPermiso(CtTipoPermiso permiso) throws IntranetException;

    /**
     * Método para actualizar permiso
     * @param permiso
     * @return
     * @throws IntranetException
     */
    CtTipoPermiso updatePermiso(CtTipoPermiso permiso) throws  IntranetException;

    /**
     * Método que da de baja un puesto en caso de estar en uso o elimina en caso de no estar en uso
     * @param idPermiso
     * @return el puesto dado de baja o eliminado
     * @throws IntranetException
     */
    CtTipoPermiso bajaPermiso(Integer idPermiso) throws IntranetException;

    List<PmSolicitudPermiso>getSolicitudesPermisos(Integer idCiaEmpleado) throws IntranetException;

    PmSolicitudPermiso createSolicitud(PmSolicitudPermiso solicitud) throws IntranetException;

}
