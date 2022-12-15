package es.futurespace.intranet.controller;

import es.futurespace.intranet.controller.comunicacion.ComunicacionController;
import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.security.CurrentUser;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.comunicacion.ComunicacionService;
import es.futurespace.intranet.service.comunicacion.ComunicacionServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;


public class ComunicacionControllerTest {

    @InjectMocks
    private ComunicacionController comunicacionController;

    @Mock
    private ComunicacionService comunicacionService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getAllDocumentsTest() {

        List<CmDocumentos> cmDocumentosList = new ArrayList<>();
        cmDocumentosList.add(new CmDocumentos());

        MockSecurityTest.mockSecurity();

        Mockito.when(comunicacionService.getAllDocuments(Mockito.anyString(), Mockito.anyString())).
                thenReturn(cmDocumentosList);

        ResponseEntity<List<CmDocumentos>> result = null;
        try {
            result = comunicacionController.getAllDocuments(StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void getAllVideosTest(){

        List<CmVideos> cmVideosList = new ArrayList<>();
        cmVideosList.add(new CmVideos());

        MockSecurityTest.mockSecurity();

        Mockito.when(comunicacionService.getAllVideos(Mockito.anyString(),Mockito.anyInt())).thenReturn(cmVideosList);
        ResponseEntity<List<CmVideos>> result = null;

        try{
            result = comunicacionController.getAllVideos(StringUtils.EMPTY,Integer.valueOf(0));

        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void getUrlTest(){


        String url;
        MockSecurityTest.mockSecurity();
        Mockito.when(comunicacionService.getUrlByNameAndIdOficina(Mockito.anyInt(),Mockito.anyString())).thenReturn(Mockito.anyString());

        ResponseEntity<String> result = null;

        try{
            result=comunicacionController.getUrl(Integer.valueOf(0),StringUtils.EMPTY);
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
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
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());

    }





}
