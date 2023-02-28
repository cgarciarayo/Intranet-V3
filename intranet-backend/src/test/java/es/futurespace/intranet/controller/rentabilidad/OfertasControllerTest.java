package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.proyectos.OfertasService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.InputStreamSource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;


public class OfertasControllerTest{


    @InjectMocks
    private OfertasController ofertasController;

    @Mock
    private OfertasService ofertasService;


    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void testGetOfertaOfId() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<PrOfertas>> response = null;
        List<PrOfertas> prOfertasList = new ArrayList<>();

        try {
            Mockito.when(ofertasService.findByProyecto(Mockito.anyInt(), Mockito.any()))
                    .thenReturn(prOfertasList);
            response = ofertasController.getOfertaOfId(1);

        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetIdsProyectosWithOfertas() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<Long>> response;
        List<Long> idsProyectos = new ArrayList<>();

        try {
            Mockito.when(ofertasService.getOfertasProyectoIdOnly(Mockito.any()))
                    .thenReturn(idsProyectos);
            response = ofertasController.getIdsProyectosWithOfertas();
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        }catch (IntranetException e){
            Assert.fail();
        }
    }

    @Test
    public void testGetOfertasByIdProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<PrOfertas>> response = null;
        List<PrOfertas> ofertas = new ArrayList<>();

        try {
            Mockito.when(ofertasService.findByProyecto(Mockito.anyInt(), Mockito.any()))
                    .thenReturn(ofertas);
            response = ofertasController.getOfertasByIdProyecto(1);

        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testSetBajaOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Integer> response = null;
        Integer ofertaDadaDeBaja = 1;
        try {
            Mockito.when(ofertasService.bajaOferta(Mockito.anyInt(), Mockito.any(), Mockito.any()))
                    .thenReturn(ofertaDadaDeBaja);
            response = ofertasController.setBajaOferta(1);

        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testAltaOfertas() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<PrOfertas>> response = null;
        List<PrOfertas> ofertas = new ArrayList<>();
        PrOfertas oferta = new PrOfertas();

        try {
            Mockito.when(ofertasService.altaOferta(Mockito.any(), Mockito.any()))
                    .thenReturn(ofertas);
            response = ofertasController.altaOfertas(oferta);

        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testUpdateOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<PrOfertas> response = null;
        PrOfertas oferta = new PrOfertas();

        try {
            Mockito.when(ofertasService.editarOferta(Mockito.any(), Mockito.any()))
                    .thenReturn(oferta);
            response = ofertasController.updateOferta(oferta);

        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetOfertaVacia() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<PrOfertas> response;

        try {
            response = ofertasController.getOfertaVacia();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testAltaOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<String> response = null;
        MultipartFile multipartFile = new MockMultipartFile("data", "test.pdf", "text/plain", "some other type".getBytes());
        String result = "test.pdf";

        try {
            Mockito.when(ofertasService.subidaNombreFicheroGuardado(
                    Mockito.any(MultipartFile.class)
                    )).thenReturn(result);
            response = ofertasController.altaOferta(
                    multipartFile);

        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }


    @Test
    public void testDescargaOferta(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<InputStreamSource> response = null;
        Resource resource=Mockito.mock(Resource.class);
        String pdfDoc = "test.docx";

        try {
            Mockito.when(ofertasService.descargaFicheroGuardadPorNombre(Mockito.anyString())).
                    thenReturn(resource);
            response = ofertasController.descargaOferta(pdfDoc);
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void activarOfertaTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<Integer> result;
        try{
            Mockito.doNothing().when(ofertasService).activarOferta(Mockito.anyInt(),Mockito.any());
            result = ofertasController.activarOferta(0);
            Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        }catch (Exception e){
            Assert.fail();
        }
    }
}