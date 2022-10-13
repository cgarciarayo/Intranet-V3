package es.futurespace.intranet.service.comunicacion;


import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface ComunicacionService {

    ///////////////////////////////////////////////// Vídeos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    List<CmVideos> getAllVideos(String vistaOrigen, Integer idTipoVideo);

    CmVideos newVideo(CmVideos video, Integer userUidCia, String userLoggedIn) throws IntranetException;

    CmVideos updateVideo(CmVideos video, Integer userUidCia, String userLoggedIn) throws IntranetException;

    CmVideos deleteVideo(Integer idVideo, String userLoggedIn) throws IntranetException;

    List<CtTiposVideo> getTiposVideo() throws IntranetException;

    /////////////////////////////////////////////// Documentos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    List<CmDocumentos> getAllDocuments(String procedencia, String vistaOrigen);

    CmDocumentos newDocument(CmDocumentos documento, Integer userUidCia, String userLoggedIn) throws IntranetException;

    CmDocumentos updateDocument(CmDocumentos documento, Integer userUidCia, String userLoggedIn) throws IntranetException;

    CmDocumentos deleteDocument(Integer idDocumento, String userLoggedIn) throws IntranetException;

    String getUrlByNameAndIdOficina(Integer idOficina, String tipoDocumento);

}
