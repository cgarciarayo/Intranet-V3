package es.futurespace.intranet.controller.permisos;

import es.futurespace.intranet.dto.permisos.RespuestaPermisosDTO;
import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.permisos.SolicitudPermisosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class SolicitudPermisosController {

    private final SolicitudPermisosService solicitudPermisosService;

    @Autowired
    public SolicitudPermisosController(SolicitudPermisosService solicitudPermisosService){
        this.solicitudPermisosService=solicitudPermisosService;
    }

    /**
     * Método para cambiar el estado según si eres admin o RRHH
     * @param originView
     * @param respuesta
     * @return
     * @throws IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @PostMapping(value = ApiConstants.PERMISOSCONTROLLER_UPDATEESTADOPERMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> putRespuestaSolicitudPermiso(@PathVariable String originView, @RequestBody RespuestaPermisosDTO respuesta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            switch (originView) {
                case Constants.ADMINISTRACION:
                    solicitudPermisosService.checkRespondeValidationPermisoRRHH(respuesta.getIdSolicitud(), respuesta.getIsValidada(), respuesta.getComentario());
                    break;
                case Constants.MANAGER:
                    solicitudPermisosService.checkResponseValidationPermisoManager(respuesta.getIdSolicitud(), respuesta.getIsValidada(), respuesta.getComentario());
                    break;


            }
            return ResponseEntity.ok().body(Constants.OK_STRING);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(e);
        }
    }
    /**
     * /GET /api/permiso/validacionPermisos/@param originView
     * Método para obtener los permisos a justificar según si es manager o admin
     * @param originView String que de información que indica si la petición se hace desde la página del manager o desde la de RRHH
     * @return
     * @throws IntranetException
     */
    /*@PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_OBTENERVALIDACIONPERMISOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudes(@PathVariable String originView) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try {
            List<SolicitudPermisosDTO> solicitudPermisosValidacion = null;
            switch (originView) {
                case Constants.ADMINISTRACION:
                    solicitudPermisosValidacion = solicitudPermisosService.getAllSolicitudesPermisosByAdmin();
                    break;
                case Constants.MANAGER:
                    solicitudPermisosValidacion = solicitudPermisosService.getAllSolicitudesPermisosByManager();
                    break;
            }
            //Compruebo que no sea null
            if(solicitudPermisosValidacion==null){
                throw new IntranetException(ErroresEnum.PERMISSION_REQUEST_NOT_FOUND);
            }

            return ResponseEntity.ok(solicitudPermisosValidacion);
        }catch (IntranetException e){
            log.error(e);
            throw e;
        }


    }*/
    /**
     * POST /permiso/solicitudes
     * Método para crear una solicitud de permiso
     *
     * @param solicitud
     * @return
     * @throws IntranetException
     */
    @PostMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PmSolicitudPermiso> createSolicitud(@RequestBody SolicitudPermisosDTO solicitud) throws IntranetException {
        try {
            String userLogged = SecurityUtils.getCurrentUserLogin();
            ValidationUtils.comprobarLoginUsuario(userLogged);
            PmSolicitudPermiso solicitudPermiso = solicitudPermisosService.createSolicitud(solicitud);
            return ResponseEntity.ok(solicitudPermiso);
        }catch (IntranetException e){
            log.error(e);
            throw e;
        }


    }
    /**
     * GET /permiso/solicitudes
     * Método para obtener todas las solicitudes de permisos de un empleado
     *
     * @param idCiaEmpleado id que identifica al empleado
     * @return devuelve las solicitudes de ese empleado
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesPermisosEmpleado(@RequestParam("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {
        try {
            String userLogged = SecurityUtils.getCurrentUserLogin();
            ValidationUtils.comprobarLoginUsuario(userLogged);
            List<SolicitudPermisosDTO> solicitudes = solicitudPermisosService.getSolicitudesPermisos(idCiaEmpleado);
            return ResponseEntity.ok(solicitudes);
        }catch (IntranetException e){
            log.error(e);
            throw e;

        }


    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDESCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesConsulta() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            return ResponseEntity.ok(solicitudPermisosService.getSolicitudesConsulta());
        }catch (IntranetException e){
            log.error(e);
            throw e;

        }
    }

    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDCANCELADA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> cancelSolicitud(@RequestParam("idSolicitud") Integer idSolicitud)throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            solicitudPermisosService.cancelSolicitud(idSolicitud);
            return ResponseEntity.ok().body(Constants.OK_STRING);
        }catch (IntranetException e){
            log.error(e);
            throw e;

        }
    }
    @GetMapping( value = ApiConstants.PERMISOSCONTROLLER_OBTENERVALIDACIONPERMISOS_PATH)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesByEstado(@RequestParam("idEstado") Integer idEstado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
           return ResponseEntity.ok().body(solicitudPermisosService.getSolicitudesByEstado(idEstado));
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }


}
