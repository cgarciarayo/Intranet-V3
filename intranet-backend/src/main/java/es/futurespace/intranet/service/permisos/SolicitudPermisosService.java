package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.core.io.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface SolicitudPermisosService {

    /**
     * Método para obtener las solicitudes de un empleado
     * @param idCiaEmpleado
     * @return
     * @throws IntranetException
     */
    List<SolicitudPermisosDTO> getSolicitudesPermisos(Integer idCiaEmpleado) throws IntranetException;

    /**
     * Método para crear una solicitud
     * @param solicitud
     * @return
     * @throws IntranetException
     */
    PmSolicitudPermiso createSolicitud(SolicitudPermisosDTO solicitud) throws IntranetException;


    void checkResponseValidationPermisoManager(Integer idSolicitud,Boolean isValidada,String motivo) throws IntranetException;
    void checkResponseValidationPermisoRRHH(Integer idSolicitud,Boolean isValidada,String motivo) throws IntranetException;

    List<SolicitudPermisosDTO> getSolicitudesConsulta() throws IntranetException;

    void cancelSolicitud(Integer idSolicitud) throws IntranetException;

    List<SolicitudPermisosDTO> getSolicitudesByEstado(Integer idEstado) throws IntranetException;
    List<SolicitudPermisosDTO> getSolicitudByNombreAndByYear(Integer idEmpleado, Integer year) throws IntranetException;
    String subidaJustificante(MultipartFile multipartFile, String usuario,Integer idSolicitud) throws IOException,IntranetException;
    Resource descargaJustificante(Integer idSolicitud, String usserLoggedId) throws IntranetException;

    @Transactional(rollbackFor = Exception.class)
    void imputacionesSolicitudesAprobadas(PmSolicitudPermiso solicitud) throws IntranetException;

    List<PmSolicitudPermiso> getJusitificantePendiente()throws  IntranetException;
}
