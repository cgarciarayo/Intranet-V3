package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoClienteService;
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

@ExtendWith(MockitoExtension.class)
public class TipoClienteControllerTest {

    @InjectMocks
    private TipoClienteController tipoClienteController;

    @Mock
    private TipoClienteService tipoClienteService;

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

            response = tipoClienteController.createTipoCliente(new CtTiposCliente());
        } catch (IntranetException e) {
            Assertions.fail();
        }  catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(response);
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }


    @Test
    public void testUpdateTipoCliente() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposCliente> result = null;

        try {
            Mockito.when(tipoClienteService.updateTipoCliente(Mockito.any()))
                    .thenReturn(mockCtTiposCliente());

            result = tipoClienteController.updateTipoCliente(new CtTiposCliente());
        } catch (IntranetException e){
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertNotNull(result.getBody());
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    public void testGetAlltipoCliente() {

        ResponseEntity<List<CtTiposCliente>> result = null;

        List<CtTiposCliente> ctTiposClienteList = new ArrayList<>();
        ctTiposClienteList.add(mockCtTiposCliente());

        try {
            Mockito.when(tipoClienteService.getTiposClienteActivos())
                    .thenReturn(ctTiposClienteList);

            result = tipoClienteController.getAllTipoCliente(true);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }


    @Test
    public void testGetTipoCliente() {

        ResponseEntity<CtTiposCliente> result = null;

        try {
            Integer idTipoCliente = Integer.valueOf(0);

            Mockito.when(tipoClienteService.getTipoClienteById(Mockito.any()))
                    .thenReturn(mockCtTiposCliente());

            result = tipoClienteController.getTipoCliente(idTipoCliente);
        } catch (IntranetException e){
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaTipoCliente() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposCliente> result = null;

        try {
            Integer idTipoCliente = Integer.valueOf(0);

            Mockito.when(tipoClienteService.bajaTipoCliente(Mockito.any()))
                    .thenReturn(mockCtTiposCliente());

            result = tipoClienteController.bajaTipoCliente(idTipoCliente);
        } catch (IntranetException e){
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testActivarTipoClientes() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposCliente> result = null;

        try {
            CtTiposCliente tiposCliente = new CtTiposCliente();
            tiposCliente.setIdTipoCliente(0);

            Mockito.when(tipoClienteService.activarTipoCliente(Mockito.any()))
                    .thenReturn(tiposCliente);

            result = tipoClienteController.activarTiposCliente(tiposCliente);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}