package es.futurespace.intranet.service.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmNotificaciones;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.comunicacion.DocumentosRepository;
import es.futurespace.intranet.repository.comunicacion.NotificacionesRepository;
import es.futurespace.intranet.repository.comunicacion.VideosRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.constants.ComunicacionConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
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
    private final NotificacionesRepository notificacionesRepository;

    public ComunicacionServiceImpl(AuthenticationFacade principal,
                                   VideosRepository videosRepository,
                                   DocumentosRepository documentosRepository,
                                   EmpleadosRepository empleadosRepository,
                                   NotificacionesRepository notificacionesRepository) {
        this.principal = principal;
        this.videosRepository = videosRepository;
        this.documentosRepository = documentosRepository;
        this.empleadosRepository = empleadosRepository;
        this.notificacionesRepository =notificacionesRepository;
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
        } else if (vistaOrigen.equals(ComunicacionConstants.HOME)) {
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

            log.info(ComunicacionConstants.DOCUMENTO_CREADO);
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

                log.info(ComunicacionConstants.DOCUMENTO_UPDATE);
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
                log.error(ComunicacionConstants.DOCUMENTO_ID_NULL);
                throw new IntranetException(ErroresEnum.DOCUMENT_ID_NULL);
            } else {
                documentToDelete = getDocumentToUpdateOrDelete(idDocumento);
                if (documentToDelete != null) {
                    documentosRepository.delete(documentToDelete);
                } else {
                    throw new IntranetException(ErroresEnum.DOCUMENT_NOT_FOUND);
                }
            }

            log.info(ComunicacionConstants.DOCUMENTO_DELETE);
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
        CmDocumentos documentToDelete = null;
        try {
            documentAux = documentosRepository.findById(idDocumento);
            if (documentAux.isPresent()) {
                documentToDelete = documentAux.get();
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_DOCUMENT_NOT_FOUND, idDocumento, e);
            throw new IntranetException(ErroresEnum.DOCUMENT_NOT_FOUND);
        }
        return documentToDelete;
    }

    public String getUrlByNameAndIdOficina(Integer idOficina, String tipoDocumento) {
        try {

            //Solución provisional para el documento Medidas de Conciliación
            if(tipoDocumento.equals("Conciliación")){
                idOficina=0;
            }

            switch (tipoDocumento) {
                case ComunicacionConstants.TIPO_CHEQUE:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.CHEQUE).get(0);
                case ComunicacionConstants.TIPO_SOLICITUD:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.SOLICITUD).get(0);
                case ComunicacionConstants.TIPO_CONCILIACION:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.CONCILIACION).get(0);
                case ComunicacionConstants.TIPO_CALENDARIO:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.CALENDARIO).get(0);
                case ComunicacionConstants.TIPO_COMUNICACION:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.COMUNICACION).get(0);
                case ComunicacionConstants.TIPO_PERMISOS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.PERMISOS).get(0);
                case ComunicacionConstants.TIPO_TRAETE:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.TRAETE).get(0);
                case ComunicacionConstants.TIPO_GIT:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.GIT).get(0);
                case ComunicacionConstants.TIPO_JENKINS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.JENKINS).get(0);
                case ComunicacionConstants.TIPO_MANTIS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.MANTIS).get(0);
                case ComunicacionConstants.TIPO_NEXUS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.NEXUS).get(0);
                case ComunicacionConstants.TIPO_SONAR:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.SONAR).get(0);
                case ComunicacionConstants.TIPO_AZURE_BOARDS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.AZURE_BOARDS).get(0);
                case ComunicacionConstants.TIPO_CORPORATE:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.CORPORATE).get(0);
                case ComunicacionConstants.TIPO_ASESORIA:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.ASESORIA).get(0);
                case ComunicacionConstants.TIPO_RECURSOS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.RECURSOS).get(0);
                case ComunicacionConstants.TIPO_SMAX:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.SMAX).get(0);
                case ComunicacionConstants.TIPO_RGPD:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.RGPD).get(0);
                case ComunicacionConstants.TIPO_ISO:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.ISO).get(0);
                case ComunicacionConstants.TIPO_LOGOTIPOS:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.LOGOTIPOS).get(0);
                case ComunicacionConstants.TIPO_IDENTIDAD:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.IDENTIDAD).get(0);
                case ComunicacionConstants.TIPO_OTROSR:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.OTROSR).get(0);
                case ComunicacionConstants.TIPO_PLANTILLASP:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.PLANTILLASP).get(0);
                case ComunicacionConstants.TIPO_FUTUREBITES:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.FUTUREBITES).get(0);
                case ComunicacionConstants.TIPO_CURSOSO:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.CURSOSO).get(0);
                case ComunicacionConstants.TIPO_SOLICITUDFORMACION:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.SOLICITUDFORMACION).get(0);
                case ComunicacionConstants.TIPO_RRHHBLOG:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.RRHHBLOG).get(0);
                case ComunicacionConstants.TIPO_PORTAL_CONOCIMIENTO:
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina, ComunicacionConstants.PORTALCONOCIMIENTO).get(0);
                default:
                    return null;
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_URL, e.getMessage(),idOficina);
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
            if (vistaOrigen.equals(ComunicacionConstants.VIDEOS)) {
                listVideos = videosRepository.findAll();
            } else if (vistaOrigen.equals(ComunicacionConstants.HOME)) {
                listVideos = videosRepository.obtenerVideosHome(idTipoVideo);
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_LIST_VIDEOS, vistaOrigen, e);
            throw e;
        }
        log.info("LISTA DE VIDEOS: " +listVideos);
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
            log.info(ComunicacionConstants.VIDEO_CREATED);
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

                log.info(ComunicacionConstants.VIDEO_UPDATED);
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
                log.error(LogConstants.LOG_ERROR_IDVIDEO_NULL,userLoggedIn);
                throw new IntranetException(ErroresEnum.VIDEO_ID_NULL);
            } else {
                videoToDelete = getVideoByID(idVideo);
                if (videoToDelete != null) {
                    videosRepository.delete(videoToDelete);
                } else {
                    throw new IntranetException(ErroresEnum.VIDEO_NOT_FOUND);
                }
            }
            log.info(ComunicacionConstants.VIDEO_ELIMINATED);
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
        Integer id = video.getIdVideo();

        if(id != null) {
            if (videosRepository.existsByNombreNotId(nombre, id)) {
                throw new IntranetException(ErroresEnum.VIDEO_NAME_DUPLICATE);
            }

            if (videosRepository.existsByUrlNotId(url, id)) {
                throw new IntranetException(ErroresEnum.VIDEO_URL_DUPLICATE);
            }
        } else {
            if (videosRepository.existsByNombre(nombre)) {
                throw new IntranetException(ErroresEnum.VIDEO_NAME_DUPLICATE);
            }

            if (videosRepository.existsByUrl(url)) {
                throw new IntranetException(ErroresEnum.VIDEO_URL_DUPLICATE);
            }
        }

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

    /**
     * Método que devuelve todos los registros de CmNotificaciones que estén activos
     * @return Lista de los registros activos
     * @throws IntranetException
     */
    public List<CmNotificaciones> getNotificationsActive() throws IntranetException {
        return notificacionesRepository.findByActivoTrue();
    }

    /**
     * Método que obtiene el registro que corresponde con el día actual.
     * @return una lista con un objeto cuyo id se corresponda con el día del año en el que nos encontramos u otro en caso de no existir un coincidente
     * @throws IntranetException
     */
    public CmNotificaciones getTodayNotification()throws IntranetException {
        //Obtenemos todas las notificaciones activas
        List<CmNotificaciones> allNotificationsActives = notificacionesRepository.findByActivoTrue();

        if (allNotificationsActives.isEmpty()) {
            throw new IntranetException("No hay notificaciones activas disponibles.");
        }

        int dayOfYear = LocalDate.now().getDayOfYear(); // obtenemos el nº de día correpondiente al año
        int index = dayOfYear % allNotificationsActives.size(); //Con este cálculo nos aseguramos que el índice no sea mayor que la cantidad de registros activos

        CmNotificaciones notificationForToday = allNotificationsActives.get(index); //escogemos la notificación correspondiente al día

        if (notificationForToday == null) { //En caso de que no haya una notificación para ese id
            Collections.shuffle(allNotificationsActives); // Baraja la lista para obtener una aleatoria y cogemos la primera que salga
            notificationForToday = allNotificationsActives.get(0);
        }

        return notificationForToday;
    }
}