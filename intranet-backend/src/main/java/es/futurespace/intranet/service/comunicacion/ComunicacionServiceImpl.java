package es.futurespace.intranet.service.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.comunicacion.DocumentosRepository;
import es.futurespace.intranet.repository.comunicacion.VideosRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class ComunicacionServiceImpl implements ComunicacionService {

    private final AuthenticationFacade principal;
    private final VideosRepository videosRepository;
    private final DocumentosRepository documentosRepository;
    private final EmpleadosRepository empleadosRepository;

    @Autowired
    public ComunicacionServiceImpl(AuthenticationFacade principal,
                                   VideosRepository videosRepository,
                                   DocumentosRepository documentosRepository,
                                   EmpleadosRepository empleadosRepository) {
        this.principal = principal;
        this.videosRepository = videosRepository;
        this.documentosRepository = documentosRepository;
        this.empleadosRepository = empleadosRepository;
    }

    /////////////////////////////////////////////// Documentos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener la lista de documentos según la vista desde la que se realiza la petición
     *
     * @param vistaOrigen vista desde la que se realiza la petición
     * @return vista "home": devuelve todos los documentos comunes entre oficinas
     * y los que son solo de la oficina del empleado logado.
     * vista "cmDocumenos": devuelve todos los documentos subidos a Comunicación/Documentos
     */
    public List<CmDocumentos> getAllDocuments(String vistaOrigen) throws IntranetException {
        EmEmpleados usuarioAutenticado = empleadosRepository.findByIdCiaEmpleado(principal.getLoggedIdCia())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        if (vistaOrigen.equals(Constants.DOCUMENTS)) {
            return documentosRepository.findAll();
        } else if (vistaOrigen.equals(Constants.HOME)) {
            return documentosRepository.getAllDocumentsHome(usuarioAutenticado.getIdOficina());
        } else {
            // TODO: Comprobar si este error es correcto o hay que crear una adicional
            throw new IntranetException(ErroresEnum.DOCUMENT_NOT_FOUND);
        }
    }

    /**
     * Método para dar de alta un documento en Comunicación/Documentos
     *
     * @param documento    Objeto que contiene los datos para dar de alta un documento
     * @param userUidCia   idCia del usuario que realiza la acción
     * @param userLoggedIn nombre de usuario persistido en sesión
     * @return devuelve el nuevo documento guardado
     * @throws IntranetException excepción lanzada en las validaciones
     */
    public CmDocumentos newDocument(CmDocumentos documento, Integer userUidCia, String userLoggedIn)
            throws IntranetException {
        try {
            validateDocument(documento, userLoggedIn);

            documento.setIdCiaUsuarioAlta(userUidCia);
            documento = documentosRepository.save(documento);

            log.info(Constants.DOCUMENTO_CREADO);
            return documento;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un documento
     *
     * @param documento    Objeto que contiene los datos para actualizar un documento
     * @param userUidCia   idCia del usuario que realiza la acción
     * @param userLoggedIn nombre de usuario persistido en sesión
     * @return devuelve el documento que se ha actualizado
     * @throws IntranetException excepción lanzada en las validaciones
     */
    public CmDocumentos updateDocument(CmDocumentos documento, Integer userUidCia, String userLoggedIn)
            throws IntranetException {
        try {
            Integer idDocumento = documento.getIdDocumento();
            CmDocumentos documentToUdpate = getDocumentToUpdateOrDelete(idDocumento);

            if (documentToUdpate != null) {

                validateDocument(documento, userLoggedIn);

                String nombre = documento.getNombre();
                Integer idOficina = documento.getIdOficina();
                Date fechaPublicacion = documento.getFechaPublicacion();
                String url = documento.getUrl();
                documentosRepository.updateDocument(idDocumento, nombre, idOficina, url, fechaPublicacion, userUidCia);

                log.info(Constants.DOCUMENTO_UPDATE);
            }
            return documento;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para borrar un documento
     *
     * @param idDocumento  id del documento que se va a borrar
     * @param userLoggedIn nombre de usuario persistido en sesión
     * @return devuelve documento que se ha borrado
     * @throws IntranetException excepción lanzada si el id del documento es nulo
     */
    public CmDocumentos deleteDocument(Integer idDocumento, String userLoggedIn) throws IntranetException {

        CmDocumentos documentToDelete;

        try {
            if (idDocumento == null) {
                log.error(Constants.DOCUMENTO_ID_NULL);
                throw new IntranetException(ErroresEnum.DOCUMENT_ID_NULL);
            } else {
                documentToDelete = getDocumentToUpdateOrDelete(idDocumento);
                if (documentToDelete != null) {
                    documentosRepository.delete(documentToDelete);
                } else {
                    throw new IntranetException(ErroresEnum.DOCUMENT_NOT_FOUND);
                }
            }

            log.info(Constants.DOCUMENTO_DELETE);
            return documentToDelete;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Obtiene el documento que se va actualizar o eliminar
     *
     * @param idDocumento Id del documento a actualizar/borrar
     * @return devuelve el documento que se va a actualizar/borrar
     * @throws IntranetException excepción que se lanza si no encuentra el documento
     */
    private CmDocumentos getDocumentToUpdateOrDelete(Integer idDocumento) throws IntranetException {
        Optional<CmDocumentos> documentAux;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        CmDocumentos documentToDelete = null;
        try {
            documentAux = documentosRepository.findById(idDocumento);
            if (documentAux.isPresent()) {
                documentToDelete = documentAux.get();
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_DOCUMENT_NOT_FOUND,idDocumento, e);
            throw new IntranetException(ErroresEnum.DOCUMENT_NOT_FOUND);
        }
        return documentToDelete;
    }

    public String getUrlByNameAndIdOficina(Integer idOficina, String tipoDocumento) {

        try {
            switch (tipoDocumento) {
                case Constants.TIPO_CHEQUE:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.CHEQUE).get(0);
                case Constants.TIPO_SOLICITUD:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.SOLICITUD).get(0);
                case Constants.TIPO_CONCILIACION:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.CONCILIACION).get(0);
                case Constants.TIPO_CALENDARIO:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.CALENDARIO).get(0);
                case Constants.TIPO_COMUNICACION:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.COMUNICACION).get(0);
                case Constants.TIPO_PERMISOS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.PERMISOS).get(0);
                case Constants.TIPO_TRAETE:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.TRAETE).get(0);
                case Constants.TIPO_GIT:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.GIT).get(0);
                case Constants.TIPO_JENKINS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.JENKINS).get(0);
                case Constants.TIPO_MANTIS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.MANTIS).get(0);
                case Constants.TIPO_NEXUS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.NEXUS).get(0);
                case Constants.TIPO_SONAR:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.SONAR).get(0);
                case Constants.TIPO_WEKAN:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.WEKAN).get(0);
                case Constants.TIPO_CORPORATE:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.CORPORATE).get(0);
                case Constants.TIPO_ASESORIA:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.ASESORIA).get(0);
                case Constants.TIPO_RECURSOS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.RECURSOS).get(0);
                case Constants.TIPO_SMAX:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.SMAX).get(0);
                case Constants.TIPO_RGPD:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.RGPD).get(0);
                case Constants.TIPO_ISO:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.ISO).get(0);
                case Constants.TIPO_LOGOTIPOS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.LOGOTIPOS).get(0);
                case Constants.TIPO_IDENTIDAD:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.IDENTIDAD).get(0);
                case Constants.TIPO_OTROSR:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.OTROSR).get(0);
                case Constants.TIPO_PLANTILLASP:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.PLANTILLASP).get(0);
                case Constants.TIPO_FUTUREBITES:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.FUTUREBITES).get(0);
                case Constants.TIPO_CURSOSO:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.CURSOSO).get(0);
                case Constants.TIPO_SOLICITUDFORMACION:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.SOLICITUDFORMACION).get(0);
                case Constants.TIPO_RRHHBLOG:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, Constants.RRHHBLOG).get(0);
                default:
                    return null;
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_URL, e);
            return null;
        }
    }
    ///////////////////////////////////////////////// Vídeos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener la lista de vídeos dependiendo de la vista desde la que se realice la petición
     *
     * @param vistaOrigen vista desde la que se reliza la petición
     * @return vista "home": devuelve una lista con los últimos 10 vídeos publicados.
     * vista "cmVideos": devuelve una lista con todos los vídeos subiddos a Comunicación/Vídeos
     */
    public List<CmVideos> getAllVideos(String vistaOrigen, Integer idTipoVideo) {

        List<CmVideos> listVideos = new ArrayList<>();

        try {
            if (vistaOrigen.equals(Constants.VIDEOS)) {
                listVideos = videosRepository.findAll();
            } else if (vistaOrigen.equals(Constants.HOME)) {
                listVideos = videosRepository.obtenerVideosHome(idTipoVideo);
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_LIST_VIDEOS, vistaOrigen, e);
            throw e;
        }
        return listVideos;
    }

    /**
     * Método para dar de alta un video en Comunicación/Vídeos
     *
     * @param video        Objeto que contiene los datos para dar de alta un vídeo
     * @param userUidCia   idCia del usuario que realiza la acción
     * @param userLoggedIn nombre de usuario persistido en sesión
     * @return devuelve el nuevo video guardado
     * @throws IntranetException Excepción lanzada en las validaciones
     */
    public CmVideos newVideo(CmVideos video, Integer userUidCia, String userLoggedIn)
            throws IntranetException {

        try {
            validateVideo(video, userLoggedIn);
            video.setIdCiaUsuarioAlta(userUidCia);
            video = videosRepository.save(video);
            log.info(Constants.VIDEO_CREATED);
            return video;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Metodo para actualizar los datos de un vídeo
     *
     * @param video        Objeto que contiene los datos para actualizar un vídeo
     * @param userLoggedIn usuario persistido en sesión
     * @param userUidCia   idCia del empleado que realiza la acción
     * @return devuelve el vídeo que se ha actualizado
     * @throws IntranetException excepción lanzada en las validaciones
     */
    public CmVideos updateVideo(CmVideos video, Integer userUidCia, String userLoggedIn) throws IntranetException {

        try {
            Integer idVideo = video.getIdVideo();
            CmVideos videoExist = getVideoByID(idVideo);
            validateVideo(video, userLoggedIn);

            if (videoExist != null) {
                Date fechaPublicacion = video.getFechaPublicacion();
                String nombre = video.getNombre();
                String descripcion = video.getDescripcion();
                String url = video.getUrl();
                Integer idTipoVideo = video.getIdTipoVideo();

                videosRepository.actualizarVideo(idVideo, nombre, descripcion, url, fechaPublicacion, idTipoVideo, userUidCia);

                log.info(Constants.VIDEO_UPDATED);
            }
            return video;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Metódo para borrar un vídeo
     *
     * @param idVideo id del vídeo que se va a borrar
     * @return devuelve el vídeo eliminado
     * @throws IntranetException excepción lanzada cuando no se el id del vídeo es nulo
     */
    public CmVideos deleteVideo(Integer idVideo, String userLoggedIn) throws IntranetException {

        CmVideos videoToDelete;

        try {
            if (idVideo == null) {
                log.error(LogConstants.LOG_ERROR_IDVIDEO_NULL);
                throw new IntranetException(ErroresEnum.VIDEO_ID_NULL);
            } else {
                videoToDelete = getVideoByID(idVideo);
                if (videoToDelete != null) {
                    videosRepository.delete(videoToDelete);
                } else {
                    throw new IntranetException(ErroresEnum.VIDEO_NOT_FOUND);
                }
            }
            log.info(Constants.VIDEO_ELIMINATED);
            return videoToDelete;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Obtiene el vídeo que se quiere actualizar o eliminar
     *
     * @param idVideo id del video a actualizar/eliminar
     * @return devuelve el vídeo a actualizar/borrar
     * @throws IntranetException excepción que se lanza si no encuentra el vídeo
     */
    private CmVideos getVideoByID(Integer idVideo) throws IntranetException {
        Optional<CmVideos> videoAux;
        CmVideos videoToDelete = null;
        try {
            videoAux = videosRepository.findById(idVideo);
            if (videoAux.isPresent()) {
                videoToDelete = videoAux.get();
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_VIDEO_NOT_FOUND, idVideo, e);
            throw new IntranetException(ErroresEnum.VIDEO_NOT_FOUND);
        }
        return videoToDelete;
    }

    public List<CtTiposVideo> getTiposVideo() throws IntranetException {
        return videosRepository.obtenerTiposVideo();
    }

    ////////////////////////////////////////////// Validaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para validar que los campos de un vídeo no sean nulos
     *
     * @param video        objeto con los campos a validar
     * @param userLoggedIn usuario persistido en sesión
     * @throws IntranetException excepción del campo que sea nulo
     */
    private void validateVideo(CmVideos video, String userLoggedIn) throws IntranetException {

        log.debug(LogConstants.LOG_VALIDATION_VIDEO, userLoggedIn, video);

        Date fechaPublicacion = video.getFechaPublicacion();
        String nombre = video.getNombre();
        String descripcion = video.getDescripcion();
        String url = video.getUrl();

        validateDocumentAndVideoCommonsCamps(fechaPublicacion, nombre, url, userLoggedIn);

        if (descripcion == null || descripcion.equals("")) {
            log.error(LogConstants.LOG_NULL_DESCRIPCION,
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.DESCRIPTION_NULL);
        }
    }

    /**
     * Método para validar que los campos de un documento no sean nulos
     *
     * @param documento    objeto con los campos a validar
     * @param userLoggedIn usuario persistido en sesión
     * @throws IntranetException excepción del campo que sea nulo
     */
    private void validateDocument(CmDocumentos documento, String userLoggedIn) throws IntranetException {

        log.debug(LogConstants.LOG_VALIDATION_DOCUMENT, userLoggedIn, documento);

        Date fechaPublicacion = documento.getFechaPublicacion();
        String nombre = documento.getNombre();
        Integer idOficina = documento.getIdOficina();
        String url = documento.getUrl();

        validateDocumentAndVideoCommonsCamps(fechaPublicacion, nombre, url, userLoggedIn);

        if (idOficina == null) {
            log.error(LogConstants.LOG_NULL_ID,
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }
    }

    /**
     * Submétodo para validar que los campos que son comunes en videos y documentos no sean nulos
     *
     * @param fechaPublicacion fecha de punblicación del documento/vídeo
     * @param nombre           nombre del documento/vídeo
     * @param url              url del documento/vídeo
     * @param userLoggedIn     usuario persistido en sesión
     * @throws IntranetException excepción del campo que sea nulo
     */
    private void validateDocumentAndVideoCommonsCamps(Date fechaPublicacion, String nombre,
                                                      String url, String userLoggedIn) throws IntranetException {

        if (fechaPublicacion == null) {
            log.error(LogConstants.LOG_NULL_FECHA,
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PUBLICATION_DATE_NULL);
        }
        if (nombre == null) {
            log.error(LogConstants.LOG_NULL_NOMBRE,
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if (url == null) {
            log.error(LogConstants.LOG_NULL_URL,
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.URL_NULL);
        }
    }
}