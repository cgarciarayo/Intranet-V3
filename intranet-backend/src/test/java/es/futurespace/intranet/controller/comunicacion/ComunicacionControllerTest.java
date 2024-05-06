package es.futurespace.intranet.controller.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.comunicacion.ComunicacionService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
public class ComunicacionControllerTest {

    @InjectMocks
    private ComunicacionController comunicacionController;

    @Mock
    private ComunicacionService comunicacionService;

    @Test
    public void getAllDocumentsTest() {

        List<CmDocumentos> cmDocumentosList = new ArrayList<>();
        cmDocumentosList.add(new CmDocumentos());

        ResponseEntity<List<CmDocumentos>> result = null;
        try {
            Mockito.when(comunicacionService.getAllDocuments(Mockito.anyString()))
                    .thenReturn(cmDocumentosList);
            result = comunicacionController.getAllDocuments(StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
        Assertions.assertFalse(result.getBody().isEmpty());
    }

    @Test
    public void newDocumentTest() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CmDocumentos> result = null;
        try {
            CmDocumentos documento = new CmDocumentos();
            documento.setIdDocumento(0);

            Mockito.when(comunicacionService.newDocument(Mockito.any(), Mockito.any(), Mockito.anyString())).
                    thenReturn(documento);

            result = comunicacionController.newDocument(new CmDocumentos());
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }


    @Test
    public void updateDocumentTest() {

        MockSecurityTest.mockSecurity();

        ResponseEntity<CmDocumentos> result = null;

        try {
            CmDocumentos documento = new CmDocumentos();
            documento.setIdDocumento(0);

            Mockito.when(comunicacionService.updateDocument(Mockito.any(), Mockito.any(), Mockito.anyString())).thenReturn(documento);
            result = comunicacionController.updateDocument(new CmDocumentos());
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void deleteDocument() {

        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;

        try {
            CmDocumentos documento = new CmDocumentos();
            documento.setIdDocumento(0);
            Integer idDocumento = 0;
            Mockito.when(comunicacionService.deleteDocument(Mockito.anyInt(), Mockito.anyString())).thenReturn(documento);
            result = comunicacionController.deleteDocument(idDocumento);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNull(result.getBody());

    }

    @Test
    public void getUrlTest() {

        String url = StringUtils.EMPTY;
        MockSecurityTest.mockSecurity();
        Mockito.when(comunicacionService.getUrlByNameAndIdOficina(Mockito.anyInt(), Mockito.anyString())).
                thenReturn(url);

        ResponseEntity<String> result = null;

        try {
            result = comunicacionController.getUrl(0, StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void getAllVideosTest() {

        List<CmVideos> cmVideosList = new ArrayList<>();
        cmVideosList.add(new CmVideos());

        MockSecurityTest.mockSecurity();

        Mockito.when(comunicacionService.getAllVideos(Mockito.anyString(), Mockito.anyInt())).thenReturn(cmVideosList);
        ResponseEntity<List<CmVideos>> result = null;

        try {
            result = comunicacionController.getAllVideos(StringUtils.EMPTY, 0);

        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertFalse(Objects.requireNonNull(result.getBody()).isEmpty());
    }

    @Test
    public void newVideoTest() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CmVideos> result = null;

        try {
            CmVideos video = new CmVideos();
            video.setIdVideo(0);
            Mockito.when(comunicacionService.newVideo(Mockito.any(), Mockito.any(), Mockito.anyString())).thenReturn(video);
            result = comunicacionController.newVideo(new CmVideos());
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void updateVideoTest() {

        MockSecurityTest.mockSecurity();
        ResponseEntity<CmVideos> result = null;

        try {
            CmVideos video = new CmVideos();
            video.setIdVideo(0);
            Mockito.when(comunicacionService.updateVideo(Mockito.any(), Mockito.any(), Mockito.anyString())).thenReturn(video);
            result = comunicacionController.updateVideo(new CmVideos());
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void deleteVideoTest() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;

        try {
            CmVideos video = new CmVideos();
            video.setIdVideo(0);
            Integer idVideo = 0;
            Mockito.when(comunicacionService.deleteVideo(Mockito.anyInt(), Mockito.anyString())).thenReturn(video);
            result = comunicacionController.deleteVideo(idVideo);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNull(result.getBody());
    }

    @Test
    public void getTipoVideoTest() throws IntranetException {

        List<CtTiposVideo> ctTiposVideoList = new ArrayList<>();
        ctTiposVideoList.add(new CtTiposVideo());

        MockSecurityTest.mockSecurity();
        Mockito.when(comunicacionService.getTiposVideo()).thenReturn(ctTiposVideoList);


        ResponseEntity<List<CtTiposVideo>> result = null;
        try {
            result = comunicacionController.getTiposVideo();
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertFalse(Objects.requireNonNull(result.getBody()).isEmpty());

    }


}
