package es.futurespace.intranet.controller.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmNotificaciones;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.comunicacion.ComunicacionService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static es.futurespace.intranet.utils.constants.LogConstants.*;

@RestController
@RequestMapping(ApiConstants.COMUNICACIONCONTROLLER_PATH)
@Log4j2
public class ComunicacionController {
    private final ComunicacionService comunicacionService;

    public ComunicacionController(ComunicacionService comunicacionService) {
        this.comunicacionService = comunicacionService;
    }

    /**
     * Método para obtener la lista de documentos según la vista desde la que se realiza la petición
     *
     * @param vistaOrigen vista desde la que se realiza la petición
     * @return Vista "home": devuelve todos los documentos comunes entre oficinas
     * y los que son solo de la oficina del empleado loggeado.
     * Vista "cmDocumentos": devuelve todos los documentos subidos a Comunicación/Documentos
     * @throws IntranetException salta una excepción cuando el usuario no está loggeado
     *                           o su sesión ha caducado.
     */
    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_DOCUMENTOS_PATH)
    public ResponseEntity<List<CmDocumentos>> getAllDocuments(String vistaOrigen, Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(comunicacionService.getAllDocuments(vistaOrigen));
    }

    /**
     * Método para dar de alta un documento en Comunicación/Documentos
     *
     * @param documento objeto con los datos para dar de alta un documento
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado.
     */
    @PostMapping(value = ApiConstants.COMUNICACIONCONTROLLER_INCORPORARDOCUMENTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CmDocumentos> newDocument(@RequestBody CmDocumentos documento) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            String nombre = documento.getNombre();
            log.info(LOG_NEW_DOCUMENT, userLoggedIn, RequestMethod.POST, nombre);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            CmDocumentos result = comunicacionService.newDocument(documento, userUidCia, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CmDocumentos.class.getName(),
                            result.getIdDocumento().toString())).body(result);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un documento
     *
     * @param documento objeto que contiene los datos para actualizar un documento
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado.
     */
    @PostMapping(value = ApiConstants.COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CmDocumentos> updateDocument(@RequestBody CmDocumentos documento) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Integer idDocument = documento.getIdDocumento();
            log.info(LOG_UPDATE_DOCUMENT_ID, userLoggedIn, RequestMethod.POST, idDocument);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            CmDocumentos result = comunicacionService.updateDocument(documento, userUidCia, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CmDocumentos.class.getName(),
                            result.getIdDocumento().toString())).body(result);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para borrar un documento
     *
     * @param idDocumento id del documento que se va a borrar
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado.
     */
    @DeleteMapping(value = ApiConstants.COMUNICACIONCONTROLLER_BORRARDOCUMENTOS_PATH)
    public ResponseEntity<Void> deleteDocument(@RequestParam Integer idDocumento) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LOG_DELETE_DOCUMENT_ID, userLoggedIn, getClass().getSimpleName(),
                    RequestMethod.DELETE, idDocumento);

            CmDocumentos result = comunicacionService.deleteDocument(idDocumento, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CmDocumentos.class.getName(),
                    result.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH)
    public ResponseEntity<String> getUrl(Integer idOficina, String tipoDocumento) {
        if (idOficina == null) idOficina=1;
        String url = comunicacionService.getUrlByNameAndIdOficina(idOficina, tipoDocumento);
        return new ResponseEntity<>(url, HttpStatus.OK);
    }

    ///////////////////////////////////////////////// Vídeos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener la lista de vídeos según la vista desde la petición
     *
     * @param vistaOrigen vista desde la que se hace la petición
     * @return Vista "home": devuelve una lista con los últimos 3 vídeos publicados.
     * Vista "cmVideos": devuelve una lista con todos los vídeos subidos a Comunicación/Vídeos
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado.
     */
    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_VIDEOS_PATH)
    public ResponseEntity<List<CmVideos>> getAllVideos(String vistaOrigen, Integer idTipoVideo) throws IntranetException {
        List<CmVideos> cmVideosList = comunicacionService.getAllVideos(vistaOrigen, idTipoVideo);
        return new ResponseEntity<>(cmVideosList, HttpStatus.OK);
    }


    /**
     * Método para dar de alta un video en Comunicación/Vídeos
     *
     * @param video objeto con los datos para dar de alta un video
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PostMapping(value = ApiConstants.COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CmVideos> newVideo(@RequestBody CmVideos video) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            String nombre = video.getNombre();
            log.info(LOG_NEW_VIDEO, userLoggedIn, getClass().getSimpleName(), RequestMethod.POST, nombre);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            CmVideos result = comunicacionService.newVideo(video, userUidCia, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CmVideos.class.getName(),
                            result.getIdVideo().toString())).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un vídeo
     *
     * @param video id del vídeo que se va actualizar
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PostMapping(value = ApiConstants.COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CmVideos> updateVideo(@RequestBody CmVideos video) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Integer idVideo = video.getIdVideo();
            log.info(LOG_UPDATE_VIDEO_ID, userLoggedIn, getClass().getSimpleName(), RequestMethod.POST, idVideo);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            CmVideos result = comunicacionService.updateVideo(video, userUidCia, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CmVideos.class.getName(),
                            result.getIdVideo().toString())).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para borrar un vídeo
     *
     * @param idVideo id del vídeo que se va a borrar
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado.
     */
    @DeleteMapping(value = ApiConstants.COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH)
    public ResponseEntity<Void> deleteVideo(@RequestParam Integer idVideo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LOG_DELETE_VIDEO_ID, userLoggedIn, getClass().getSimpleName(), RequestMethod.DELETE, idVideo);
            CmVideos result = comunicacionService.deleteVideo(idVideo, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CmVideos.class.getName(),
                    result.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para obtener los tipos de videos
     * @return Devuelve una lista de todos los tipos de permisos
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                            o su sesión ha caducado.
     */
    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH)
    public ResponseEntity<List<CtTiposVideo>> getTiposVideo() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LOG_GET_VIDEOS,userLoggedIn,getClass().getSimpleName(),RequestMethod.GET);
            List<CtTiposVideo> tiposVideo = comunicacionService.getTiposVideo();
            log.info("TIPOS VIDEO: " +tiposVideo);
            return new ResponseEntity<>(tiposVideo, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_OBTENERMENSAJESBANNER_PATH)
    public ResponseEntity<List<CmNotificaciones>> getNotificationsActive() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
        List<CmNotificaciones>  banners = comunicacionService.getNotificationsActive();

        return new ResponseEntity<>(banners, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_TODAYBANNER_PATH)
    public ResponseEntity<CmNotificaciones> getTodayNotification() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            CmNotificaciones todayBanner = comunicacionService.getTodayNotification();

            return new ResponseEntity<>(todayBanner, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
