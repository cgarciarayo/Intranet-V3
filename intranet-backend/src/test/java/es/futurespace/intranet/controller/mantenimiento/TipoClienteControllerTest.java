package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoClienteService;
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

public class TipoClienteControllerTest {

    @InjectMocks
    private TipoClienteController tipoClienteController;

    @Mock
    private TipoClienteService tipoClienteService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }


    @Test
    @Ignore
    public void testCreateTipoCliente() {

        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposCliente> response = null;

        try {
            CtTiposCliente tipoClientes = new CtTiposCliente();
            //CtTiposCliente tipoClienteMock = Mock(new CtTiposCliente());
            tipoClientes.setIdTipoCliente(0);
            Mockito.when(tipoClienteService.createTipoCliente(Mockito.any())).thenReturn(tipoClientes);
            Mockito.when(tipoClienteService.getTipoClienteByName(Mockito.any()))
                    .thenReturn(tipoClientes);

            response = tipoClienteController.createTipoCliente(new CtTiposCliente());
        } catch (IntranetException e) {
            Assert.fail();
        }  catch (Exception e) {
            Assert.fail();
        }

        Assert.assertTrue(response != null);
        Assert.assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    @Ignore
    public void testUpdateTipoCliente() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposCliente> result = null;
        CtTiposCliente ctTiposCliente = new CtTiposCliente();

        try {
            Mockito.when(tipoClienteService.updateTipoCliente(Mockito.any()))
                    .thenReturn(ctTiposCliente);

            result = tipoClienteController.updateTipoCliente(ctTiposCliente);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    public void testGetAlltipoCliente() {
    }

    public void testGetTipoCliente() {
    }

    public void testBajaTipoCliente() {
    }
}