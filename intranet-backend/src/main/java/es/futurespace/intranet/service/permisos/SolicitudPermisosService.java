package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.dto.permisos.ValidacionPermisosDTO;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface SolicitudPermisosService {

    List<SolicitudPermisosDTO> getSolicitudesPermisos(Integer idCiaEmpleado) throws IntranetException;

    PmSolicitudPermiso createSolicitud(SolicitudPermisosDTO solicitud) throws IntranetException;

    void checkResponseValidationPermisoManager(Integer idSolicitud, Boolean isValidada, String motivo) throws IntranetException;

    void checkResponseValidationPermisoRRHH(Integer idSolicitud, Boolean isValidada, String motivo, Boolean rechazoPermiso) throws IntranetException;

    List<SolicitudPermisosDTO> getSolicitudesConsulta() throws IntranetException;

    void cancelSolicitud(Integer idSolicitud) throws IntranetException;

    List<SolicitudPermisosDTO> getSolicitudesByEstado(Integer idEstado, Integer idEstado2) throws IntranetException;

    List<SolicitudPermisosDTO> getSolicitudByNombreAndByYearAndTypePermission(Integer idEmpleado, Integer year, Integer idTipoPermiso) throws IntranetException;

    void subidaJustificante(MultipartFile multipartFile, String extension, String usuario, Integer idSolicitud) throws IOException, IntranetException;

    Resource descargaJustificante(Integer idSolicitud, String usserLoggedId) throws IntranetException;

    @Transactional(rollbackFor = Exception.class)
    void imputacionesSolicitudesAprobadas(PmSolicitudPermiso solicitud) throws IntranetException;

    List<PmSolicitudPermiso> getJusitificantePendiente() throws IntranetException;

   List<SolicitudPermisosDTO> getSolicitudesCalendarioInfo(Integer idEmpleado) throws IntranetException;
    ModelAndView getPermisosExcel(List<ValidacionPermisosDTO> listaPermisos, HttpServletResponse response) throws IntranetException;
}
