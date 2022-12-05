package es.futurespace.intranet.controller.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.comunicacion.ComunicacionService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

@RestController
@RequestMapping(ApiConstants.COMUNICACIONCONTROLLER_PATH)
public class ComunicacionController {

    private static final Logger log = LogManager.getLogger(ComunicacionController.class);
    private static final String DOCUMENTS = "CmDocumentos";
    private static final String VIDEOS = "CmVideos";

    private final ComunicacionService comunicacionService;

    @Autowired
    public ComunicacionController(ComunicacionService comunicacionService) {
        this.comunicacionService = comunicacionService;
    }

    /////////////////////////////////////////////// Documentos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener la lista de documentos según la vista desde la que se realiza la petición
     *
     * @param vistaOrigen vista desde la que se realiza la petición
     * @return vista "home": devuelve todos los documentos comunes entre oficinas
     * y los que son solo de la oficina del empleado logado.
     * vista "cmDocumenos": devuelve todos los documentos subidos a Comunicación/Documentos
     * @throws IntranetException salta una excepción cuando el usuario no está logado
     *                           o su sesión ha caducado.
     */
    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_OBTENERDOCUMENTOS_PATH)
    public ResponseEntity<List<CmDocumentos>> getAllDocuments(String vistaOrigen) throws IntranetException {

        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        List<CmDocumentos> cmDocumentosList;

        if (empleado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        String procedencia = empleado.getOficina().getNombre();
        try {
            cmDocumentosList = comunicacionService.getAllDocuments(procedencia, vistaOrigen);

            return new ResponseEntity<>(cmDocumentosList, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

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

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String nombre = documento.getNombre();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_INFO + " new document: {}", userLoggedIn, RequestMethod.POST, nombre);

            CmDocumentos result = comunicacionService.newDocument(documento, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI("/api/communication/documents/new" + result.getIdDocumento()))
                    .headers(HeaderUtil.createEntityCreationAlert(DOCUMENTS, result.getIdDocumento().toString()))
                    .body(result);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para actualizar los datos de un documento
     *
     * @param documento objeto que contiene los datos para actualizar un documento
     * @return devuelve el resultado de la opereación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado.
     */
    @PostMapping(value = ApiConstants.COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CmDocumentos> updateDocument(@RequestBody CmDocumentos documento) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idDocument = documento.getIdDocumento();

        if (userUidCia == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_INFO + " update document with id:{}", userLoggedIn, RequestMethod.POST, idDocument);

            CmDocumentos result = comunicacionService.updateDocument(documento, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI("/api/communication/documents/update" + result.getIdDocumento()))
                    .headers(HeaderUtil.createEntityUpdateAlert
                            (DOCUMENTS, result.getIdDocumento().toString()))
                    .body(result);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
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
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_ERROR_RESPONSE + " - delete document id:{}",
                    userLoggedIn, getClass().getSimpleName(), RequestMethod.DELETE, idDocumento);

            CmDocumentos result = comunicacionService.deleteDocument(idDocumento, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert
                    (DOCUMENTS, result.toString())).build();

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH)
    public ResponseEntity<String> getUrl(Integer idOficina, String tipoDocumento) throws IntranetException {
        String url;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            url = comunicacionService.getUrlByNameAndIdOficina(idOficina, tipoDocumento);
            return new ResponseEntity<>(url, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    ///////////////////////////////////////////////// Vídeos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener la lista de vídeos según la vista desde la petición
     *
     * @param vistaOrigen vista desde la que se hace la petición
     * @return vista "home": devuelve una lista con los últimos 3 vídeos publicados.
     * vista "cmVideos": devuelve una lista con todos los vídeos subiddos a Comunicación/Vídeos
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado.
     */
    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_OBTENERVIDEOS_PATH)
    public ResponseEntity<List<CmVideos>> getAllVideos(String vistaOrigen, Integer idTipoVideo) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<CmVideos> cmVideosList;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            cmVideosList = comunicacionService.getAllVideos(vistaOrigen, idTipoVideo);

            return new ResponseEntity<>(cmVideosList, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }


    /**
     * Método para dar de alta un video en Comunicación/Vídeos
     *
     * @param video objeto con los datos para dar de alta un video
     * @return devuelve el resultado de la operqación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PostMapping(value = ApiConstants.COMUNICACIONCONTROLLER_INCORPORARVIDEOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CmVideos> newVideo(@RequestBody CmVideos video) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String nombre = video.getNombre();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_ERROR_RESPONSE + " - new video: {}",
                    userLoggedIn, getClass().getSimpleName(), RequestMethod.POST, nombre);

            CmVideos result = comunicacionService.newVideo(video, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI("/communication/videos/new" + result.getIdVideo()))
                    .headers(HeaderUtil.createEntityCreationAlert(VIDEOS, result.getIdVideo().toString()))
                    .body(result);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Metodo para actualizar los datos de un vídeo
     *
     * @param video id del vídeo que se va actualizar
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión a caducado
     */
    @PostMapping(value = ApiConstants.COMUNICACIONCONTROLLER_ACTUALIZARVIDEOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CmVideos> updateVideo(@RequestBody CmVideos video) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idVideo = video.getIdVideo();

        if (userUidCia == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_ERROR_RESPONSE + " - update video with id:{}",
                    userLoggedIn, getClass().getSimpleName(), RequestMethod.POST, idVideo);

            CmVideos result = comunicacionService.updateVideo(video, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI("/api/communication/videos/update" + result.getIdVideo()))
                    .headers(HeaderUtil.createEntityUpdateAlert
                            (VIDEOS, result.getIdVideo().toString()))
                    .body(result);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Metódo para borrar un vídeo
     *
     * @param idVideo id del vídeo que se va a borrar
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado.
     */
    @DeleteMapping(value = ApiConstants.COMUNICACIONCONTROLLER_BORRARVIDEOS_PATH)
    public ResponseEntity<Void> deleteVideo(@RequestParam Integer idVideo) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_ERROR_RESPONSE + " - delete video id:{}",
                    userLoggedIn, getClass().getSimpleName(), RequestMethod.DELETE, idVideo);

            CmVideos result = comunicacionService.deleteVideo(idVideo, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert
                    (VIDEOS, result.toString())).build();

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH)
    public ResponseEntity<List<CtTiposVideo>> getTiposVideo() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            List<CtTiposVideo> tiposVideo = comunicacionService.getTiposVideo();
            return new ResponseEntity<>(tiposVideo, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return new ResponseEntity<>(httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
}
