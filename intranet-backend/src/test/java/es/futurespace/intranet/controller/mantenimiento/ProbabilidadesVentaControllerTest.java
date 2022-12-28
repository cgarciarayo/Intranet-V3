package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.ProbabilidadesVentaService;
import junit.framework.TestCase;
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
import java.util.Arrays;
import java.util.List;

public class ProbabilidadesVentaControllerTest {

    @InjectMocks
    private ProbabilidadesVentaController probabilidadesVentaController;

    @Mock
    private ProbabilidadesVentaService probabilidadesVentaService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testCreateProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtProbabilidadesVenta> result = null;
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ctProbabilidadesVenta.setIdProbabilidadesVenta(0);
        try {
            Mockito.when(probabilidadesVentaService.createProbabilidadesVenta(Mockito.any(),Mockito.any()))
                    .thenReturn(ctProbabilidadesVenta);

            result = probabilidadesVentaController.createProbabilidadesVenta(ctProbabilidadesVenta);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testGetAllProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        List<CtProbabilidadesVenta> result1 = null;
        List<CtProbabilidadesVenta> result2 = null;
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        List<CtProbabilidadesVenta> ctProbabilidadesVentaList = Arrays.asList(ctProbabilidadesVenta);

        Mockito.when(probabilidadesVentaService.getAllProbabilidadesVenta(Mockito.anyString(),Mockito.anyBoolean()))
                .thenReturn(ctProbabilidadesVentaList);

        result1 = probabilidadesVentaController.getAllProbabilidadesVenta(true);
        result2 = probabilidadesVentaController.getAllProbabilidadesVenta(false);

        Assert.assertTrue(!result1.isEmpty());
        Assert.assertTrue(!result2.isEmpty());
    }

    @Test
    public void testUpdateProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtProbabilidadesVenta> result = null;

        try {
            CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
            ctProbabilidadesVenta.setIdProbabilidadesVenta(0);
            Mockito.when(probabilidadesVentaService.updateProbabilidadesVenta(Mockito.any(),Mockito.any()))
                    .thenReturn(ctProbabilidadesVenta);

            result = probabilidadesVentaController.updateProbabilidadesVenta(ctProbabilidadesVenta);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testGetProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtProbabilidadesVenta> result = null;

        try {
            Integer idProbabilidadesVenta = Integer.valueOf(0);
            CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();

            Mockito.when(probabilidadesVentaService.getProbabilidadesVenta(Mockito.any(),Mockito.any()))
                    .thenReturn(ctProbabilidadesVenta);

            result = probabilidadesVentaController.getProbabilidadesVenta(idProbabilidadesVenta);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());

    }

    @Test
    public void testBajaProbabilidadesVenta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtProbabilidadesVenta> result = null;
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();

        try {
            Integer idProbabilidadesVenta = Integer.valueOf(0);

            Mockito.when(probabilidadesVentaService.bajaProbabilidadesVenta(Mockito.any(),Mockito.any()))
                    .thenReturn(ctProbabilidadesVenta);

            result = probabilidadesVentaController.bajaProbabilidadesVenta(idProbabilidadesVenta);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }
}