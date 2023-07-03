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
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class SolicitudPermisosController {

    private final SolicitudPermisosService solicitudPermisosService;

    @Autowired
    public SolicitudPermisosController(SolicitudPermisosService solicitudPermisosService) {
        this.solicitudPermisosService = solicitudPermisosService;
    }


    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_UPDATEESTADOPERMISORRHH_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> putRespuestaSolicitudPermisoRRHH(@RequestBody RespuestaPermisosDTO respuesta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            solicitudPermisosService.checkResponseValidationPermisoRRHH(respuesta.getIdSolicitud(), respuesta.getIsValidada(), respuesta.getComentario());
            return ResponseEntity.ok().body(Constants.OK_STRING);
    } catch(IntranetException e){
        log.error(e);
        throw e;
    }catch (Exception e){
            log.error(e);
            throw new IntranetException(RespuestaPermisosDTO.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
}
    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_UPDATEESTADOPERMISOMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> putRespuestaSolicitudPermisoManager(@RequestBody RespuestaPermisosDTO respuesta) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            solicitudPermisosService.checkResponseValidationPermisoManager(respuesta.getIdSolicitud(), respuesta.getIsValidada(), respuesta.getComentario());
            return ResponseEntity.ok().body(Constants.OK_STRING);
        } catch(IntranetException e){
            log.error(e);
            throw e;
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(RespuestaPermisosDTO.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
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
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(PmSolicitudPermiso.class,HttpStatus.INTERNAL_SERVER_ERROR);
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
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(SolicitudPermisosDTO.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDESCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesRRHH() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            return ResponseEntity.ok(solicitudPermisosService.getSolicitudesConsulta());
        }catch (IntranetException e){
            log.error(e);
            throw e;
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(SolicitudPermisosDTO.class,HttpStatus.INTERNAL_SERVER_ERROR);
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
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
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
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(SolicitudPermisosDTO.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDFILTRO, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudByNombreAndByYear(@RequestParam("idEmpleado") Integer idEmpleado,@RequestParam("year") Integer year)throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
           return ResponseEntity.ok().body(solicitudPermisosService.getSolicitudByNombreAndByYear(idEmpleado,year));

        }catch (IntranetException e){
            log.error(e);
            throw e;

        }catch (Exception e){
            log.error(e);
            throw new IntranetException(e);
        }
    }
    @PostMapping(value = ApiConstants.PERMISOSCONTROLLER_SUBIDAJUSTIFICANTE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> altaJustificante(@RequestParam("file")MultipartFile multipartFile,String nombreJustificante,String idSolicitud) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            if (!multipartFile.isEmpty()) {
                // Se obtiene la extensión del archivo adjunto del justificante
                String extension = multipartFile.getOriginalFilename().split("\\.")[1];
                //TODO: mirar el formato
                if (!extension.equals("pdf") && !extension.equals("png"))
                    return ResponseEntity.status(500).body(null);
            }
            String nombreFichero=solicitudPermisosService.subidaJustificante(multipartFile,userLoggedIn);
            return new ResponseEntity<>(String.format(Constants.FICHERO_GUARDADO_CORRECTAMENTE_OFERTAS,
                    nombreFichero), HttpStatus.OK);
        }catch (Exception e){
            log.error(e);
            throw new IntranetException(e);
        }
    }
}
