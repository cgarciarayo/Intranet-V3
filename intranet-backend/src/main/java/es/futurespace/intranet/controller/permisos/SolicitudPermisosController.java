package es.futurespace.intranet.controller.permisos;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.dto.permisos.RespuestaPermisosDTO;
import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.dto.permisos.ValidacionPermisosDTO;
import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.permisos.SolicitudPermisosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamSource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static es.futurespace.intranet.utils.constants.Constants.MINE_TYPEMSWORD_OFERTAS;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

/**
 * CONTROLADOR DE SOLICITUDES DE PERMISOS
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class SolicitudPermisosController {

    private final SolicitudPermisosService solicitudPermisosService;

    @Autowired
    public SolicitudPermisosController(SolicitudPermisosService solicitudPermisosService) {
        this.solicitudPermisosService = solicitudPermisosService;
    }

    /**
     * GET /permiso/solicitudes
     * Método para obtener todas las solicitudes de permisos de un empleado
     *
     * @param idCiaEmpleado Identificador del empleado
     * @return devuelve las solicitudes de ese empleado
     * @throws IntranetException IntranetException Excepción controlada de tipo IntranetException
     */
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesPermisosEmpleado(@RequestParam("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try {
            log.info(LogConstants.LOG_GET_SOLICITUDES_PERMISOS_EMPLEADO, userLogged, RequestMethod.PUT, idCiaEmpleado);
            List<SolicitudPermisosDTO> solicitudes = solicitudPermisosService.getSolicitudesPermisos(idCiaEmpleado);
            return ResponseEntity.ok(solicitudes);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CtTipoPermiso.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /permiso/solicitudesConsulta
     * Método para obtener todas las solicitudes de la pestaña de pendiente de validar
     *
     * @return Lista de permisos
     * @throws IntranetException IntranetException Excepción controlada de tipo IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDESCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesRRHH() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_GET_SOLICITUDES_PERMISOS, userLoggedIn, RequestMethod.GET);
            return ResponseEntity.ok(solicitudPermisosService.getSolicitudesConsulta());
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CtTipoPermiso.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /permiso/validacionPermisos
     * Método para obtener las solicitudes según el estado que se desee
     *
     * @param idEstado Identificador de estado en el que se quieren las solicitudes
     * @return Lista de solicitudes con ese estado
     * @throws IntranetException IntranetException Excepción controlada de tipo IntranetException
     */
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_OBTENERVALIDACIONPERMISOS_PATH)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesByEstado(@RequestParam("idEstado") Integer idEstado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_GET_SOLICITUDES_PERMISOS_ESTADO, userLoggedIn, RequestMethod.GET, idEstado);
            return ResponseEntity.ok().body(solicitudPermisosService.getSolicitudesByEstado(idEstado));
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CtTipoPermiso.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET /permiso/solicitudesConsultaFiltro
     * Método para obtener solicitudes de permisos según su nombre y año
     *
     * @param idEmpleado Identificador del empleado buscado
     * @param year       Año del que se quieren las solicitudes
     * @return Lista de solicitudes
     * @throws IntranetException IntranetException Excepción controlada de tipo IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDFILTRO, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudByNombreAndByYear(@RequestParam("idEmpleado") Integer idEmpleado, @RequestParam("year") Integer year) throws IntranetException {

        try {
            String userLoggedIn = SecurityUtils.getCurrentUserLogin();
            ValidationUtils.comprobarLoginUsuario(userLoggedIn);
            log.info(LogConstants.LOG_GET_SOLICITUDES_PERMISOS_NOMBRE_ANIO, userLoggedIn, RequestMethod.GET, idEmpleado, year);
            return ResponseEntity.ok().body(solicitudPermisosService.getSolicitudByNombreAndByYear(idEmpleado, year));
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CtTipoPermiso.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = ApiConstants.PERMISOSCONTROALLER_SOLICITUDES_CALENDARIO, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudPermisosDTO>> getSolicitudesCalendario(@RequestParam("idEmpleado") Integer idEmpleado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        return ResponseEntity.ok(solicitudPermisosService.getSolicitudesCalendarioInfo(idEmpleado));
    }

    /**
     * POST /permiso/solicitudes
     * Método para crear una solicitud de permiso
     *
     * @param solicitud Solicitud creada
     * @return PmSolicitudPermiso
     * @throws IntranetException IntranetException Excepción controlada de tipo IntranetException
     */
    @PostMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PmSolicitudPermiso> createSolicitud(@RequestBody SolicitudPermisosDTO solicitud) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        Integer userIdCia = SecurityUtils.getCurrentUserUidCia();
        ValidationUtils.comprobarLoginUsuario(userLogged);
        try {
            //Llamada el servicio
            log.info(LogConstants.LOG_CREATE_SOLICITUD_PERMISO, userLogged, RequestMethod.POST, userIdCia);
            PmSolicitudPermiso solicitudPermiso = solicitudPermisosService.createSolicitud(solicitud);
            return ResponseEntity.ok(solicitudPermiso);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CtTipoPermiso.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * PUT /permiso/cancelarSolicitud
     * Método para cancelar la solicitud
     *
     * @param idSolicitud Identificador de la solicitud que se quiere cancelar
     * @return String de confirmación
     * @throws IntranetException IntranetException Excepción controlada de tipo IntranetException
     */
    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_SOLICITUDCANCELADA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> cancelSolicitud(@RequestParam("idSolicitud") Integer idSolicitud) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_CANCEL_SOLICITUD_PERMISO, userLoggedIn, RequestMethod.PUT, idSolicitud);
            //Llamada el servicio
            solicitudPermisosService.cancelSolicitud(idSolicitud);
            return ResponseEntity.ok().body(Constants.OK_STRING);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CtTipoPermiso.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * PUT /permiso/updateEstadoRRHH
     * Método para modificar el estado de la solicitud según la respuesta del integrante de RRHH
     *
     * @param respuesta Respuesta del integrante de RRHH
     * @return String de confirmación
     * @throws IntranetException IntranetException Excepción controlada de tipo IntranetException
     */
    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_UPDATEESTADOPERMISORRHH_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> putRespuestaSolicitudPermisoRRHH(@RequestBody RespuestaPermisosDTO respuesta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_VALIDATION_SOLICITUD_PERMISO, userLoggedIn, RequestMethod.PUT, respuesta.getIdSolicitud());
            //Llamada el servicio
            solicitudPermisosService.checkResponseValidationPermisoRRHH(respuesta.getIdSolicitud(), respuesta.getIsValidada(), respuesta.getComentario());
            return ResponseEntity.ok().body(Constants.OK_STRING);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CtTipoPermiso.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * PUT /permiso/updateEstadoManager
     * Método para modificar el estado de la solicitud según la respuesta del integrante de Manager
     *
     * @param respuesta Respuesta del integrante del mánager
     * @return String de confirmación
     * @throws IntranetException IntranetException Excepción controlada de tipo IntranetException
     */
    @PutMapping(value = ApiConstants.PERMISOSCONTROLLER_UPDATEESTADOPERMISOMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> putRespuestaSolicitudPermisoManager(@RequestBody RespuestaPermisosDTO respuesta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_VALIDATION_SOLICITUD_PERMISO, userLoggedIn, RequestMethod.PUT, respuesta.getIdSolicitud());
            //Llamada el servicio
            solicitudPermisosService.checkResponseValidationPermisoManager(respuesta.getIdSolicitud(), respuesta.getIsValidada(), respuesta.getComentario());
            return ResponseEntity.ok().body(Constants.OK_STRING);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(CtTipoPermiso.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * POST /permiso/subirJustificante
     * Método para dar de alta el justificante
     *
     * @param multipartFile Archivo buscado
     * @param idSolicitud   Identificador de la solicitud
     * @return String de confirmación
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @PostMapping(value = ApiConstants.PERMISOSCONTROLLER_SUBIDAJUSTIFICANTE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> altaJustificante(@RequestParam("file") MultipartFile multipartFile, @RequestParam("idSolicitud") Integer idSolicitud) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            String extension = null;
            log.info(LogConstants.LOG_SUBIDA_JUSTIFICANTE, userLoggedIn, RequestMethod.POST,
                    idSolicitud);
            if (!multipartFile.isEmpty() && multipartFile.getOriginalFilename() != null) {
                // Se obtiene la extensión del archivo adjunto del justificante
                extension = multipartFile.getOriginalFilename().split("\\.")[1];
                if (!extension.equals("pdf") && !extension.equals("png") && !extension.equals("docx"))
                    return ResponseEntity.status(500).body(null);
            }
            solicitudPermisosService.subidaJustificante(multipartFile, extension, userLoggedIn, idSolicitud);
            return new ResponseEntity<>(String.format(Constants.GET,
                    multipartFile.getOriginalFilename()), HttpStatus.OK);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * GET /permiso/descargaJustificante
     * Método para descargar el justificante de una solicitud
     *
     * @param idSolicitud Identificador de la solicitud
     * @return El justificante
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @GetMapping(value = ApiConstants.PERMISOSCONTROLLER_DESCARGAJUSTIFICANTE)
    public ResponseEntity<InputStreamSource> descargaJustificante(@RequestParam Integer idSolicitud) throws IntranetException {
        Resource resource = solicitudPermisosService.descargaJustificante(idSolicitud, SecurityUtils.getCurrentUserLogin());
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        String filename = resource.getFilename();
        if (filename == null) {
            throw new IntranetException(ErroresEnum.FILE_NOT_FOUND);
        }
        //Búsqueda del tipo de archivo que es
        MediaType mediaType;
        if (filename.endsWith(".docx")) {
            mediaType = MediaType.parseMediaType(MINE_TYPEMSWORD_OFERTAS);
        } else if (filename.endsWith(".pdf")) {
            mediaType = MediaType.APPLICATION_PDF;

        } else if (filename.endsWith(".png")) {
            mediaType = MediaType.IMAGE_PNG;
        } else {
            throw new IntranetException(ErroresEnum.INVALID_FILE_EXTENSION);
        }
        log.info(LogConstants.LOG_DESCARGA_JUSTIFICANTE, userLoggedIn, RequestMethod.GET, idSolicitud);
        // Se crean las cabeceras HTTP para que el front sepa de qué tipo es el fichero que está retornando, nombre, etc...
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + resource.getFilename());
        headers.add(Constants.DOWNLOAD_FILE_NAME_OFERTAS, resource.getFilename());

        try {
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(mediaType)
                    .contentLength(resource.contentLength())
                    .body(resource);

        } catch (Exception e) {
            throw new IntranetException(ErroresEnum.FILE_SIZE_PROBLEM);
        }
    }

    /**
     * POST api/permiso/exportarPermisos
     *
     * Mëtodo que recibe una lista de permisos (cada permiso es un objeto con siete campos) para
     * poder luego exportarlos a un archivo Excel.
     *
     * @param permisos
     * @param response
     * @return modelAndView
     * @throws IntranetException
     */
    @PostMapping(value = ApiConstants.PERMISOSCONTROLLER_EXPORTAR_PERMISOS, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getExportarPermisosExcel (@RequestBody List<Object> permisos,
                                                             HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin(); //Se comprueba el usuario...
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        List<ValidacionPermisosDTO> listaPermisos = new ArrayList<ValidacionPermisosDTO>();
        ObjectMapper mapper = new ObjectMapper();//...se conforma la lista de permisos y mediante mapper se transforma cada...
                                                //..."Object" que contiene la lista en tipo "ValidacionPermisosDTO"...


        for(int i=0; i<permisos.size(); i++) //...y mediante este bucle "for" se conforma la lista de permisos del tipo DTO correspondiente.
        {
            listaPermisos.add(mapper.convertValue(permisos.get(i), ValidacionPermisosDTO.class));
        }
        try {
            ModelAndView modelAndView = solicitudPermisosService.getPermisosExcel(listaPermisos, response);
            modelAndView.setStatus(HttpStatus.OK);

            return modelAndView;

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
