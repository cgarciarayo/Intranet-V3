package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.*;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoClienteService;
import junit.framework.TestCase;
import org.apache.commons.lang3.StringUtils;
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

public class TipoClienteControllerTest {

    @InjectMocks
    private TipoClienteController tipoClienteController;

    @Mock
    private TipoClienteService tipoClienteService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    private CtTiposCliente mockCtTiposCliente() {
        CtTiposCliente ctTiposCliente = new CtTiposCliente();
        ctTiposCliente.setIdTipoCliente(0);
        return ctTiposCliente;
    }
    @Test
    public void testCreateTipoCliente() {

        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposCliente> response = null;

        try {
            Mockito.when(tipoClienteService.createTipoCliente(Mockito.any())).thenReturn(mockCtTiposCliente());
            Mockito.when(tipoClienteService.getTipoClienteByName(Mockito.any()))
                    .thenReturn(mockCtTiposCliente());

            response = tipoClienteController.createTipoCliente(new CtTiposCliente());
        } catch (IntranetException e) {
            Assert.fail();
        }  catch (Exception e) {
            Assert.fail();
        }
        Assert.assertNotNull(response);
        Assert.assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }


    @Test
    public void testUpdateTipoCliente() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposCliente> result = null;

        try {
            Mockito.when(tipoClienteService.getTipoClienteById(Mockito.any()))
                    .thenReturn(mockCtTiposCliente());

            result = tipoClienteController.updateTipoCliente(new CtTiposCliente());
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertNotNull(result.getBody());
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
    }

    @Test
    public void testGetAlltipoCliente() {
      MockSecurityTest.mockSecurity();

        ResponseEntity<List<CtTiposCliente>> result = null;

        List<CtTiposCliente> ctTiposClienteList = new ArrayList<>();
        ctTiposClienteList.add(mockCtTiposCliente());

        try {
            Mockito.when(tipoClienteService.getAllTipoCliente())
                    .thenReturn(ctTiposClienteList);

            result = tipoClienteController.getAlltipoCliente(true);
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }


    @Test
    public void testGetTipoCliente() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposCliente> result = null;

        try {
            Integer idTipoCliente = Integer.valueOf(0);

            Mockito.when(tipoClienteService.getTipoClienteById(Mockito.any()))
                    .thenReturn(mockCtTiposCliente());

            result = tipoClienteController.getTipoCliente(idTipoCliente);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaTipoCliente() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposCliente> result = null;

        try {
            Integer idTipoCliente = Integer.valueOf(0);

            Mockito.when(tipoClienteService.getTipoClienteById(Mockito.any()))
                    .thenReturn(mockCtTiposCliente());

            result = tipoClienteController.bajaTipoCliente(idTipoCliente);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testAltaTipoClientes() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposCliente> result = null;

        try {
            CtTiposCliente tiposCliente = new CtTiposCliente();
            tiposCliente.setIdTipoCliente(0);

            Mockito.when(tipoClienteService.activarTipoCliente(Mockito.any(), Mockito.anyString()))
                    .thenReturn(tiposCliente);

            result = tipoClienteController.activarTipoCliente(tiposCliente);
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
}