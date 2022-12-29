package es.futurespace.intranet.controller.solicitudes;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.CuentaBancariaService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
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

import java.util.List;

public class SolicitudCambioCuentaBancariaControllerTest{

    @InjectMocks
    private SolicitudCambioCuentaBancariaController solicitudCambioCuentaBancariaController;

    @Mock
    private EmpleadosService empleadosService;

    @Mock
    private CuentaBancariaService cuentaBancariaService;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    @Ignore
    public void testShowCuentaBancaria() {
        MockSecurityTest.mockSecurity();

        EmEmpleados empleado = new EmEmpleados();
        String result = null;

        try {
            Mockito.when(empleadosService.findEmpleadoByIdCia(Mockito.anyInt()))
                    .thenReturn(empleado);
            Mockito.when(cuentaBancariaService.desencriptarCuentaBancariaBBDD(Mockito.anyString()))
                    .thenReturn("");
            Mockito.when(cuentaBancariaService.encriptarCuentaBancariaFront(Mockito.anyString()))
                    .thenReturn("");
            result = solicitudCambioCuentaBancariaController.showCuentaBancaria(Mockito.anyInt());
        } catch (IntranetException e) {
            Assert.fail();
        }
        //Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }

    @Test
    @Ignore
    public void testUpdateCuentaBancaria() {
        MockSecurityTest.mockSecurity();
        String cuenta = null;
        ResponseEntity<?> result  = null;

        try {
            Mockito.doNothing().when(cuentaBancariaService.updateCuentaBancaria(cuenta));
            result = solicitudCambioCuentaBancariaController.updateCuentaBancaria(cuenta);
        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
}