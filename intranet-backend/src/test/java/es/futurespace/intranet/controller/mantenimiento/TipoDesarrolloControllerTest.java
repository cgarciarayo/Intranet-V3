package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoDesarrolloService;
import es.futurespace.intranet.service.mantenimiento.TiposActividadService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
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
        } catch (IntranetException e) {
            Assert.fail();
        }  catch (Exception e) {
            Assert.fail();
        }
        Assert.assertTrue(response != null);
        Assert.assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }



    @Test
    public void testGetAllTiposDesarrollo() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<CtTiposDesarrollo>> result = null;

        List<CtTiposDesarrollo> ctTipoDesarrolloList = new ArrayList<>();
        ctTipoDesarrolloList.add(mockCtTiposDesarrollo());

        Mockito.when(tipoDesarrolloService.getAllTipoDesarrollo())
                .thenReturn(ctTipoDesarrolloList);

        result = tipoDesarrolloController.getAllTiposDesarrollo(true);
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
    @Test
    @Ignore
    public void testUpdateTipoDesarrollo() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposDesarrollo> result = null;

        try {
            Mockito.when(tipoDesarrolloService.getTipoDesarrolloById(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());
            Mockito.when(tipoDesarrolloService.updateTipoDesarrollo(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());

            result = tipoDesarrolloController.updateTipoDesarrollo(mockCtTiposDesarrollo());
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody() != null);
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
}