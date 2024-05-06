package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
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

import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class PuestosControllerTest {

    @InjectMocks
    private PuestosController puestosController;

    @Mock
    private PuestosService puestosService;

    @Test
    public void testCreatePuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtPuestos> result = null;
        CtPuestos ctPuestos = new CtPuestos();
        ctPuestos.setIdPuesto(0);
        try {
            Mockito.when(puestosService.createPuesto(Mockito.any()))
                    .thenReturn(ctPuestos);

            result = puestosController.createPuestos(ctPuestos);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdatePuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtPuestos> result = null;
        CtPuestos ctPuestos = new CtPuestos();
        ctPuestos.setIdPuesto(0);

        try {
            Mockito.when(puestosService.updatePuestos(Mockito.any()))
                    .thenReturn(ctPuestos);

            result = puestosController.updatePuestos(ctPuestos);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetPuestos() {
        ResponseEntity<List<CtPuestos>> result1 = null, result2 = null;
        CtPuestos ctPuestos = new CtPuestos();
        ctPuestos.setIdPuesto(0);
        List<CtPuestos> ctPuestosList = Arrays.asList(ctPuestos);

        try {
            Mockito.when(puestosService.getAllPuestosActivos())
                    .thenReturn(ctPuestosList);
            Mockito.when(puestosService.getAllPuestos())
                    .thenReturn(ctPuestosList);

            result1 = puestosController.getPuestos(true);
            result2 = puestosController.getPuestos(false);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assertions.assertTrue(!result1.getBody().isEmpty());

        Assertions.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assertions.assertTrue(!result2.getBody().isEmpty());
    }

    @Test
    public void testBajaPuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CtPuestos ctPuestos = new CtPuestos();
        ctPuestos.setIdPuesto(0);

        try {
            Integer id = Integer.valueOf(0);

            Mockito.when(puestosService.bajaPuestos(Mockito.any()))
                    .thenReturn(ctPuestos);

            result = puestosController.bajaPuestos(id);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    public void testAltaPuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtPuestos> result = null;

        try {
            CtPuestos puestos = new CtPuestos();
            puestos.setIdPuesto(0);

            Mockito.when(puestosService.activarPuestos(Mockito.any()))
                    .thenReturn(puestos);

            result = puestosController.activarPuestos(puestos);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}