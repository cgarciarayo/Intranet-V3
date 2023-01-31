package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoDesarrolloService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

public class TipoDesarrolloControllerTest {

    @InjectMocks
    private TipoDesarrolloController tipoDesarrolloController;

    @Mock
    private TipoDesarrolloService tipoDesarrolloService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    private CtTiposDesarrollo mockCtTiposDesarrollo(){
        CtTiposDesarrollo ctTiposDesarrollo = new CtTiposDesarrollo();
        ctTiposDesarrollo.setIdTipoDesarrollo(0);
        return ctTiposDesarrollo;
    }

    @Test
    public void testCreateTipoDesarrollo() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposDesarrollo> response = null;

        try {
            Mockito.when(tipoDesarrolloService.createTipoDesarrollo(Mockito.any())).thenReturn(mockCtTiposDesarrollo());
            Mockito.when(tipoDesarrolloService.getTipoDesarrolloByName(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());

            response = tipoDesarrolloController.createTipoDesarrollo(new CtTiposDesarrollo());
        }   catch (Exception e) {
            Assert.fail();
        }
        Assert.assertNotNull(response);
        Assert.assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }



    @Test
    public void testGetAllTiposDesarrollo() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<CtTiposDesarrollo>> result = null;

        List<CtTiposDesarrollo> ctTipoDesarrolloList = new ArrayList<>();
        ctTipoDesarrolloList.add(mockCtTiposDesarrollo());

        try {
            Mockito.when(tipoDesarrolloService.getAllTipoDesarrollo())
                    .thenReturn(ctTipoDesarrolloList);
            result = tipoDesarrolloController.getAllTiposDesarrollo(true);
        }catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
    @Test
    public void testUpdateTipoDesarrollo() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposDesarrollo> result = null;

        try {
            Mockito.when(tipoDesarrolloService.getTipoDesarrolloById(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());
            Mockito.when(tipoDesarrolloService.updateTipoDesarrollo(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());

            result = tipoDesarrolloController.updateTipoDesarrollo(mockCtTiposDesarrollo());
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetTipoDesarrollo() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposDesarrollo> result = null;

        try {

            Mockito.when(tipoDesarrolloService.getTipoDesarrolloById(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());

            result = tipoDesarrolloController.getTipoDesarrollo(0);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
    @Test
    public void testDischargeTipoDesarrollo() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposDesarrollo> result = null;



        try {

            Mockito.when(tipoDesarrolloService.getTipoDesarrolloById(Mockito.anyInt()))
                    .thenReturn(mockCtTiposDesarrollo());

            Mockito.when(tipoDesarrolloService.dischargeTipodesarrollo(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());

            result = tipoDesarrolloController.dischargeTipoDesarrollo(0);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testAltaTiposDesarrollo() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposDesarrollo> result = null;

        try {
            CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
            tipoDesarrollo.setIdTipoDesarrollo(0);

            Mockito.when(tipoDesarrolloService.activarTipoDesarrollo(Mockito.any(), Mockito.anyString()))
                    .thenReturn(tipoDesarrollo);

            result = tipoDesarrolloController.activarTipoDesarrollo(tipoDesarrollo);
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
}