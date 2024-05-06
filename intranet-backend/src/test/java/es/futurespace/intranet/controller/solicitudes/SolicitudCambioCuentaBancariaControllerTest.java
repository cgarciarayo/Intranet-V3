package es.futurespace.intranet.controller.solicitudes;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.CuentaBancariaService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
public class SolicitudCambioCuentaBancariaControllerTest{

    @InjectMocks
    private SolicitudCambioCuentaBancariaController solicitudCambioCuentaBancariaController;

    @Mock
    private EmpleadosService empleadosService;

    @Mock
    private CuentaBancariaService cuentaBancariaService;

    @Test
    public void testShowCuentaBancaria() {
        MockSecurityTest.mockSecurity();

        EmEmpleados empleado = new EmEmpleados();
        String result = null;

        try {
            Mockito.when(empleadosService.obtenerEmpleadoAutenticado())
                            .thenReturn(empleado);
            Mockito.when(empleadosService.findEmpleadoByIdCia(Mockito.anyInt()))
                    .thenReturn(empleado);
            result = solicitudCambioCuentaBancariaController.showCuentaBancaria(1);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertNotNull(result);
    }

    @Test
    public void testUpdateCuentaBancaria() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<?> result  = null;

        try {
            Mockito.when(cuentaBancariaService.updateCuentaBancaria(Mockito.anyString())).thenReturn(StringUtils.EMPTY);
            result = solicitudCambioCuentaBancariaController.updateCuentaBancaria(StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}