package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.ProbabilidadesVentaService;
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
public class ProbabilidadesVentaControllerTest {

    @InjectMocks
    private ProbabilidadesVentaController probabilidadesVentaController;

    @Mock
    private ProbabilidadesVentaService probabilidadesVentaService;

    /**
     * Mock CtProbabilidadesVenta
     *
     * @return CtProbabilidadesVenta
     */
    private CtProbabilidadesVenta mockCtProbabilidadesVenta() {
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ctProbabilidadesVenta.setIdProbabilidadesVenta(0);
        return ctProbabilidadesVenta;
    }

    @Test
    public void testCreateProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtProbabilidadesVenta> result = null;
        try {
            Mockito.when(probabilidadesVentaService.createProbabilidadesVenta(Mockito.anyString(), Mockito.any()))
                    .thenReturn(mockCtProbabilidadesVenta());

            result = probabilidadesVentaController.createProbabilidadesVenta(mockCtProbabilidadesVenta());
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetAllProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        List<CtProbabilidadesVenta> result;

        List<CtProbabilidadesVenta> ctProbabilidadesVentaList = new ArrayList<>();
        ctProbabilidadesVentaList.add(mockCtProbabilidadesVenta());

        Mockito.when(probabilidadesVentaService.getAllProbabilidadesVenta(Mockito.anyString(), Mockito.anyBoolean()))
                .thenReturn(ctProbabilidadesVentaList);

        try {
            result = probabilidadesVentaController.getAllProbabilidadesVenta(true);
            Assertions.assertFalse(result.isEmpty());
        } catch (IntranetException e) {
            Assertions.fail(e.getLocalizedMessage());
        }
    }

    @Test
    public void testUpdateProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtProbabilidadesVenta> result = null;

        try {
            Mockito.when(probabilidadesVentaService.updateProbabilidadesVenta(Mockito.any(), Mockito.any()))
                    .thenReturn(mockCtProbabilidadesVenta());

            result = probabilidadesVentaController.updateProbabilidadesVenta(mockCtProbabilidadesVenta());
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtProbabilidadesVenta> result = null;

        try {
            Integer idProbabilidadesVenta = 0;
            CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();

            Mockito.when(probabilidadesVentaService.getProbabilidadesVenta(Mockito.any(), Mockito.any()))
                    .thenReturn(ctProbabilidadesVenta);

            result = probabilidadesVentaController.getProbabilidadesVenta(idProbabilidadesVenta);
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

    }

    @Test
    public void testBajaProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtProbabilidadesVenta> result = null;
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();

        try {

            Mockito.when(probabilidadesVentaService.bajaProbabilidadesVenta(Mockito.any(), Mockito.any()))
                    .thenReturn(ctProbabilidadesVenta);

            result = probabilidadesVentaController.bajaProbabilidadesVenta(0);
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    public void testActivarProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtProbabilidadesVenta> result = null;

        try {
            CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
            ctProbabilidadesVenta.setIdProbabilidadesVenta(0);

            Mockito.when(probabilidadesVentaService.activarProbabilidadesVenta(Mockito.any(), Mockito.anyString()))
                    .thenReturn(ctProbabilidadesVenta);

            result = probabilidadesVentaController.activarProbabilidadesVenta(ctProbabilidadesVenta);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}