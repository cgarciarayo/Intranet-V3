package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoDesarrolloService;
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
public class TipoDesarrolloControllerTest {

    @InjectMocks
    private TipoDesarrolloController tipoDesarrolloController;

    @Mock
    private TipoDesarrolloService tipoDesarrolloService;

    private CtTiposDesarrollo mockCtTiposDesarrollo() {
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

            response = tipoDesarrolloController.createTipoDesarrollo(new CtTiposDesarrollo());
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(response);
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }


    @Test
    public void testGetAllTiposDesarrollo() {

        ResponseEntity<List<CtTiposDesarrollo>> result = null;

        List<CtTiposDesarrollo> ctTipoDesarrolloList = new ArrayList<>();
        ctTipoDesarrolloList.add(mockCtTiposDesarrollo());

        try {
            Mockito.when(tipoDesarrolloService.getAllTipoDesarrolloFiltereActive())
                    .thenReturn(ctTipoDesarrolloList);
            result = tipoDesarrolloController.getAllTiposDesarrollo(true);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    public void testUpdateTipoDesarrollo() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposDesarrollo> result = null;

        try {
            Mockito.when(tipoDesarrolloService.updateTipoDesarrollo(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());

            result = tipoDesarrolloController.updateTipoDesarrollo(mockCtTiposDesarrollo());
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetTipoDesarrollo() {

        ResponseEntity<CtTiposDesarrollo> result = null;

        try {

            Mockito.when(tipoDesarrolloService.getTipoDesarrolloById(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());

            result = tipoDesarrolloController.getTipoDesarrollo(0);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testDischargeTipoDesarrollo() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtTiposDesarrollo> result = null;

        try {

            Mockito.when(tipoDesarrolloService.bajaTipoDesarrollo(Mockito.any()))
                    .thenReturn(mockCtTiposDesarrollo());

            result = tipoDesarrolloController.dischargeTipoDesarrollo(0);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testAltaTiposDesarrollo() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposDesarrollo> result = null;

        try {
            CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
            tipoDesarrollo.setIdTipoDesarrollo(0);

            Mockito.when(tipoDesarrolloService.activarTipoDesarrollo(Mockito.any()))
                    .thenReturn(tipoDesarrollo);

            result = tipoDesarrolloController.activarTipoDesarrollo(tipoDesarrollo);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}