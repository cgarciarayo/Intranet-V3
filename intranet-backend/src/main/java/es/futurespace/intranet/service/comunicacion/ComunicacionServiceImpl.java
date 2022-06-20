package es.futurespace.intranet.service.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.comunicacion.DocumentosRepository;
import es.futurespace.intranet.repository.comunicacion.VideosRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.Constants.*;

@Service
public class ComunicacionServiceImpl implements ComunicacionService {

    private static final Logger log = LogManager.getLogger(ComunicacionServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private static final String DOCUMENTS = "cmDocumentos";
    private static final String VIDEOS = "cmVideos";
    private static final String HOME = "home";
    private static final String CHEQUE = "%Cheque%";
    private static final String SOLICITUD = "%Solicitud%";
    private static final String CONCILIACION = "%Conciliación%";
    private static final String CALENDARIO = "%Calendario%";
    private static final String COMUNICACION = "%Comunicación%";
    private static final String PERMISOS = "%Permisos%";

    private final VideosRepository videosRepository;
    private final DocumentosRepository documentosRepository;

    @Autowired
    public ComunicacionServiceImpl (VideosRepository videosRepository, DocumentosRepository documentosRepository){
        this.videosRepository = videosRepository;
        this.documentosRepository = documentosRepository;
    }

    /////////////////////////////////////////////// Documentos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener la lista de documentos según la vista desde la que se realiza la petición
     * @param oficina a la que pertenece el empleado que realiza la acción
     * @param vistaOrigen vista desde la que se realiza la petición
     * @return vista "home": devuelve todos los documentos comunes entre oficinas
     *                       y los que son solo de la oficina del empleado logado.
     *         vista "cmDocumenos": devuelve todos los documentos subidos a Comunicación/Documentos
     */
    public List <CmDocumentos> getAllDocuments (String oficina, String vistaOrigen) {

        List <CmDocumentos> listDocumentos = new ArrayList<>();

        try{
            if (vistaOrigen.equals(DOCUMENTS)) {
                listDocumentos = documentosRepository.findAll();


            }

            else if (vistaOrigen.equals(HOME)) {
                Integer idOficina = documentosRepository.getIdOficina(oficina);

                listDocumentos = documentosRepository.getAllDocumentsHome(idOficina);
            }

            return listDocumentos;

        } catch (Exception e) {
            log.error ("Error getting list of documents for {}", vistaOrigen, e);
            throw e;
        }

    }

    /**
     * Método para dar de alta un documento en Comunicación/Documentos
     * @param documento Objeto que contiene los datos para dar de alta un documento
     * @param userUidCia idCia del usuario que realiza la acción
     * @param userLoggedIn nombre de usuario persistido en sesión
     * @return devuelve el nuevo documento guardado
     * @throws IntranetException excepción lanzada en las validaciones
     */
    public CmDocumentos newDocument (CmDocumentos documento, Integer userUidCia, String userLoggedIn)
            throws IntranetException {
        try {
            validateDocument(documento, userLoggedIn);

            documento.setIdCiaUsuarioAlta(userUidCia);
            documentosRepository.save(documento);

            log.info ("Document Created");
            return documento;
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un documento
     * @param documento Objeto que contiene los datos para actualizar un documento
     * @param userUidCia idCia del usuario que realiza la acción
     * @param userLoggedIn nombre de usuario persistido en sesión
     * @return devuelve el documento que se ha actualizado
     * @throws IntranetException excepción lanzada en las validaciones
     */
    public CmDocumentos updateDocument(CmDocumentos documento, Integer userUidCia, String userLoggedIn)
            throws IntranetException {
        try{
            Integer idDocumento = documento.getIdDocumento();
            CmDocumentos documentToUdpate = getDocumentToUpdateOrDelete(idDocumento);

            if(documentToUdpate != null){

                validateDocument(documento,userLoggedIn);

                String nombre = documento.getNombre();
                Integer idOficina = documento.getIdOficina();
                Date fechaPublicacion = documento.getFechaPublicacion();
                String url = documento.getUrl();
                documentosRepository.updateDocument(idDocumento,nombre,idOficina,url,fechaPublicacion,userUidCia);

                log.info("Document updated");
            }
            return documento;
        } catch (Exception e) {
        log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
        throw e;
        }
    }

    /**
     * Método para borrar un documento
     * @param idDocumento id del documento que se va a borrar
     * @param userLoggedIn nombre de usuario persistido en sesión
     * @return devuelve documento que se ha borrado
     * @throws IntranetException excepción lanzada si el id del documento es nulo
     */
    public CmDocumentos deleteDocument(Integer idDocumento, String userLoggedIn) throws IntranetException {

        CmDocumentos documentToDelete;

        try {
            if (idDocumento == null) {
                log.error("ID Document is null");
                throw new IntranetException(ErroresEnum.DOCUMENT_ID_NULL);
            }
            else {
                documentToDelete = getDocumentToUpdateOrDelete(idDocumento);
                if (documentToDelete != null){
                    documentosRepository.delete(documentToDelete);
                }
                else {
                    throw new IntranetException(ErroresEnum.DOCUMENT_NOT_FOUND);
                }
            }

            log.info("Document deleted");
        return documentToDelete;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Obtiene el documento que se va actualizar o eliminar
     * @param idDocumento Id del documento a actualizar/borrar
     * @return devuelve el documento que se va a actualizar/borrar
     * @throws IntranetException excepción que se lanza si no encuentra el documento
     */
    private CmDocumentos getDocumentToUpdateOrDelete(Integer idDocumento) throws IntranetException {
        Optional<CmDocumentos> documentAux;
        CmDocumentos documentToDelete = null;
        try {
            documentAux = documentosRepository.findById(idDocumento);
            if (documentAux.isPresent()){
                documentToDelete = documentAux.get();
            }
        } catch (Exception e){
            log.error("Document not found. Send ID:{}", idDocumento, e);
            throw new IntranetException(ErroresEnum.DOCUMENT_NOT_FOUND);
        }
        return documentToDelete;
    }

    public String getUrlByNameAndIdOficina(Integer idOficina, String tipoDocumento) {

        try{
            switch (tipoDocumento){
                case "Cheque":
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina,CHEQUE).get(0);
                case "Solicitud":
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina,SOLICITUD).get(0);
                case "Conciliación":
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina,CONCILIACION).get(0);
                case "Calendario":
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina,CALENDARIO).get(0);
                case "Comunicación":
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina,COMUNICACION).get(0);
                case "Permisos":
                    return documentosRepository.getUrlByNameAndIdOficina(idOficina,PERMISOS).get(0);
                default:
                    return null;
            }
        }catch (Exception e){
            log.error("Error getting url", e);
            return null;
        }
    }
    ///////////////////////////////////////////////// Vídeos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\


    /**
     * Método para obtener el vídeo que se mostrará en la portada de la pantalla Home
     * @return vista "home": devuelve una lista con el vídeo de portada.
     */
    public List <CmVideos> getHomeCoverVideo() {

        List <CmVideos> listVideos;

        try{
            listVideos = videosRepository.getHomeCoverVideo();

        } catch (Exception e) {
            log.error ("Error getting home cover video", e);

            throw e;
        }
        return listVideos;
    }

    /**
     * Método para obtener la lista de vídeos dependiendo de la vista desde la que se realice la petición
     * @param vistaOrigen vista desde la que se reliza la petición
     * @return vista "home": devuelve una lista con los últimos 10 vídeos publicados.
     *         vista "cmVideos": devuelve una lista con todos los vídeos subiddos a Comunicación/Vídeos
     */
    public List <CmVideos> getAllVideos(String vistaOrigen, String tipoVideo) {

        List <CmVideos> listVideos = new ArrayList<>();

        try{
            if (vistaOrigen.equals(VIDEOS)) {
                listVideos = videosRepository.findAll();
            }
            else if (vistaOrigen.equals(HOME)) {
                listVideos = videosRepository.getAllVideosHome(tipoVideo);
            }
        } catch (Exception e) {
            log.error ("Error getting list of videos for {}", vistaOrigen, e);
            throw e;
        }
        return listVideos;
    }

    /**
     * Método para dar de alta un video en Comunicación/Vídeos
     * @param video Objeto que contiene los datos para dar de alta un vídeo
     * @param userUidCia idCia del usuario que realiza la acción
     * @param userLoggedIn nombre de usuario persistido en sesión
     * @return devuelve el nuevo video guardado
     * @throws IntranetException Excepción lanzada en las validaciones
     */
    public CmVideos newVideo(CmVideos video, Integer userUidCia, String userLoggedIn)
            throws IntranetException {

        try {
            validateVideo(video,userLoggedIn);
            boolean portada = video.isPortada();
            Integer idCoverVideo = videosRepository.getIdCoverVideo();

            if ((idCoverVideo != null) && portada) {
                beforeChangeCoverVideo(userUidCia, userLoggedIn);
                log.info ("[{}] changes cover video", userLoggedIn);
            }
            else if (idCoverVideo == null && portada) {
                log.info ("[{}] sets cover video", userLoggedIn);
            }
            video.setIdCiaUsuarioAlta(userUidCia);
            videosRepository.save(video);

            log.info("Video created");
            return video;
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para actualizar los datos de un vídeo
     * @param video Objeto que contiene los datos para actualizar un vídeo
     * @param userLoggedIn usuario persistido en sesión
     * @param userUidCia idCia del empleado que realiza la acción
     * @return devuelve el vídeo que se ha actualizado
     * @throws IntranetException excepción lanzada en las validaciones
     */
    public CmVideos updateVideo (CmVideos video, Integer userUidCia, String userLoggedIn) throws IntranetException {

        try{
            Integer idVideo = video.getIdVideo();
            CmVideos videoExist = getVideoByID(idVideo);
            validateVideo(video,userLoggedIn);
            boolean portada = video.isPortada();

            if (videoExist != null) {

                Integer idCoverVideo = videosRepository.getIdCoverVideo();

                if ((idCoverVideo != null) && !idCoverVideo.equals(idVideo) && portada) {
                    log.info ("[{}] changes cover video", userLoggedIn);

                    beforeChangeCoverVideo(userUidCia, userLoggedIn);
                }
                else if (idCoverVideo == null && portada) {
                    log.info ("[{}] sets cover video", userLoggedIn);
                }
                else if ( idCoverVideo != null && idCoverVideo.equals(idVideo) && !portada) {
                    log.info ("[{}] eliminates cover video", userLoggedIn);
                }
                Date fechaPublicacion = video.getFechaPublicacion();
                String nombre = video.getNombre();
                String descripcion = video.getDescripcion();
                String url = video.getUrl();

                videosRepository.updateVideo(idVideo,nombre,descripcion,portada,url,fechaPublicacion,userUidCia);

                log.info ("video updated");
            }
            return video;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Submétodo que quita el vídeo actual de la portada antes de poner el nuevo
     * @param userUidCia idCia del usuario que realiza el cambio de vídeo
     * @param userLoggedIn nombre de usuario persistido en sesión
     */
    private void beforeChangeCoverVideo (Integer userUidCia, String userLoggedIn){

        try {
            videosRepository.updateBeforeChangeCoverVideo(userUidCia);

            log.info ("Previous cover video eliminated");
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metódo para borrar un vídeo
     * @param idVideo id del vídeo que se va a borrar
     * @return devuelve el vídeo eliminado
     * @throws IntranetException excepción lanzada cuando no se el id del vídeo es nulo
     */
    public CmVideos deleteVideo (Integer idVideo, String userLoggedIn) throws IntranetException {

        CmVideos videoToDelete;

        try {
            if (idVideo == null) {
                log.error("ID Video is null");
                throw new IntranetException(ErroresEnum.VIDEO_ID_NULL);
            }
            else {
                videoToDelete = getVideoByID(idVideo);
                if (videoToDelete != null){
                    videosRepository.delete(videoToDelete);
                }
                else{
                    throw new IntranetException(ErroresEnum.VIDEO_NOT_FOUND);
                }
            }

            log.info ("Video eliminated");
            return videoToDelete;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Obtiene el vídeo que se quiere actualizar o eliminar
     * @param idVideo id del video a actualizar/eliminar
     * @return devuelve el vídeo a actualizar/borrar
     * @throws IntranetException excepción que se lanza si no encuentra el vídeo
     */
    private CmVideos getVideoByID(Integer idVideo) throws IntranetException {
        Optional<CmVideos> videoAux;
        CmVideos videoToDelete = null;
        try {
            videoAux= videosRepository.findById(idVideo);
            if(videoAux.isPresent()){
                videoToDelete = videoAux.get();
            }
        } catch (Exception e){
            log.error("Video to delete not found. Send ID:{}", idVideo, e);
            throw new IntranetException(ErroresEnum.VIDEO_NOT_FOUND);
        }
        return videoToDelete;
    }

    ////////////////////////////////////////////// Validaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para validar que los campos de un vídeo no sean nulos
     * @param video objeto con los campos a validar
     * @param userLoggedIn usuario persistido en sesión
     * @throws IntranetException  excepción del campo que sea nulo
     */
    private void validateVideo (CmVideos video, String userLoggedIn) throws IntranetException{

        log.debug("[{}] Validating video [{}]",userLoggedIn, video);

        Date fechaPublicacion = video.getFechaPublicacion();
        String nombre = video.getNombre();
        String descripcion = video.getDescripcion();
        boolean portada = video.isPortada();
        String url = video.getUrl();

        validateDocumentAndVideoCommonsCamps(fechaPublicacion, nombre, url, userLoggedIn);

        if(portada && (descripcion == null || descripcion.equals(""))){
            log.error("[{}] descripcion is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.DESCRIPTION_NULL);
        }
    }

    /**
     * Método para validar que los campos de un documento no sean nulos
     * @param documento objeto con los campos a validar
     * @param userLoggedIn usuario persistido en sesión
     * @throws IntranetException excepción del campo que sea nulo
     */
    private void validateDocument (CmDocumentos documento, String userLoggedIn) throws IntranetException{

        log.debug("[{}] Validating document [{}]",userLoggedIn, documento);

        Date fechaPublicacion = documento.getFechaPublicacion();
        String nombre = documento.getNombre();
        Integer idOficina = documento.getIdOficina();
        String url = documento.getUrl();

        validateDocumentAndVideoCommonsCamps(fechaPublicacion, nombre, url, userLoggedIn);

        if(idOficina == null){
            log.error("[{}] idOficina is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }
    }

    /**
     * Submétodo para validar que los campos que son comunes en videos y documentos no sean nulos
     * @param fechaPublicacion fecha de punblicación del documento/vídeo
     * @param nombre nombre del documento/vídeo
     * @param url url del documento/vídeo
     * @param userLoggedIn usuario persistido en sesión
     * @throws IntranetException excepción del campo que sea nulo
     */
    private void validateDocumentAndVideoCommonsCamps (Date fechaPublicacion, String nombre,
                                                       String url, String userLoggedIn) throws IntranetException {

        if(fechaPublicacion == null){
            log.error("[{}] fechaPublicacion is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PUBLICATION_DATE_NULL);
        }
        if(nombre == null){
            log.error("[{}] nombre is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if(url == null){
            log.error("[{}] url is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.URL_NULL);
        }
    }
}