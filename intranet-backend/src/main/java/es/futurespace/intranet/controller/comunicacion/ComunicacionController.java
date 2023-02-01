package es.futurespace.intranet.controller.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.comunicacion.ComunicacionService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import lombok.extern.log4j.Log4j2;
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
@Log4j2
public class ComunicacionController {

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
    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_DOCUMENTOS_PATH)
    public ResponseEntity<List<CmDocumentos>> getAllDocuments(String vistaOrigen) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            EmEmpleados empleado = SecurityUtils.getCurrentUser();
            String procedencia = empleado.getOficina().getNombre();
            List<CmDocumentos> cmDocumentosList = comunicacionService.getAllDocuments(procedencia, vistaOrigen);
            return new ResponseEntity<>(cmDocumentosList, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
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

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            String nombre = documento.getNombre();
            log.info(LOG_NEW_DOCUMENT, userLoggedIn, RequestMethod.POST, nombre);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            CmDocumentos result = comunicacionService.newDocument(documento, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI(ApiConstants.COMUNICACIONCONTROLLER_INCORPORARDOCUMENTOS_PATH + result.getIdDocumento()))
                    .headers(HeaderUtil.createEntityCreationAlert(Constants.DOCUMENTS_COM, result.getIdDocumento().toString()))
                    .body(result);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            Integer idDocument = documento.getIdDocumento();
            log.info(LOG_UPDATE_DOCUMENT_ID, userLoggedIn, RequestMethod.POST, idDocument);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            CmDocumentos result = comunicacionService.updateDocument(documento, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI(ApiConstants.COMUNICACIONCONTROLLER_ACTUALIZARDOCUMENTOS_PATH + result.getIdDocumento()))
                    .headers(HeaderUtil.createEntityUpdateAlert
                            (Constants.DOCUMENTS_COM, result.getIdDocumento().toString()))
                    .body(result);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LOG_DELETE_DOCUMENT_ID, userLoggedIn, getClass().getSimpleName(),
                    RequestMethod.DELETE, idDocumento);

            CmDocumentos result = comunicacionService.deleteDocument(idDocumento, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert
                    (Constants.DOCUMENTS_COM, result.toString())).build();

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }

    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_OBTENERURLDOCUMENTOS_PATH)
    public ResponseEntity<String> getUrl(Integer idOficina, String tipoDocumento) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            String url = comunicacionService.getUrlByNameAndIdOficina(idOficina, tipoDocumento);
            return new ResponseEntity<>(url, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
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
    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_VIDEOS_PATH)
    public ResponseEntity<List<CmVideos>> getAllVideos(String vistaOrigen, Integer idTipoVideo) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            List<CmVideos> cmVideosList = comunicacionService.getAllVideos(vistaOrigen, idTipoVideo);
            return new ResponseEntity<>(cmVideosList, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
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

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            String nombre = video.getNombre();
            log.info(LOG_NEW_VIDEO, userLoggedIn, getClass().getSimpleName(), RequestMethod.POST, nombre);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            CmVideos result = comunicacionService.newVideo(video, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI("/communication/videos/new" + result.getIdVideo()))
                    .headers(HeaderUtil.createEntityCreationAlert(Constants.VIDEOS_COM, result.getIdVideo().toString()))
                    .body(result);

        } catch (IntranetException e) {
            log.error(e);
            throw e;

        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            Integer idVideo = video.getIdVideo();
            log.info(LOG_UPDATE_VIDEO_ID, userLoggedIn, getClass().getSimpleName(), RequestMethod.POST, idVideo);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            CmVideos result = comunicacionService.updateVideo(video, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI("/api/communication/videos/update" + result.getIdVideo()))
                    .headers(HeaderUtil.createEntityUpdateAlert
                            (Constants.VIDEOS_COM, result.getIdVideo().toString()))
                    .body(result);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LOG_DELETE_VIDEO_ID, userLoggedIn, getClass().getSimpleName(), RequestMethod.DELETE, idVideo);

            CmVideos result = comunicacionService.deleteVideo(idVideo, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert
                    (Constants.VIDEOS_COM, result.toString())).build();

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }

    @GetMapping(value = ApiConstants.COMUNICACIONCONTROLLER_OBTENERTIPOSVIDEOS_PATH)
    public ResponseEntity<List<CtTiposVideo>> getTiposVideo() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            List<CtTiposVideo> tiposVideo = comunicacionService.getTiposVideo();
            return new ResponseEntity<>(tiposVideo, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CmDocumentos.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }
}
