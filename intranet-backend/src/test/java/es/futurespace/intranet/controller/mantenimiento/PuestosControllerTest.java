package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

public class PuestosControllerTest{

    @InjectMocks
    private PuestosController puestosController;

    @Mock
    private PuestosService puestosService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this); }

    @Test
    public void testCreatePuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtPuestos> result = null;
        CtPuestos ctPuestos = new CtPuestos();
        ctPuestos.setIdPuesto(0);
        try {
            Mockito.when(puestosService.createPuestos(Mockito.any(),Mockito.any()))
                    .thenReturn(ctPuestos);

            result = puestosController.createPuestos(ctPuestos);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdatePuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtPuestos> result = null;
        CtPuestos ctPuestos = new CtPuestos();
        ctPuestos.setIdPuesto(0);

        try {
            Mockito.when(puestosService.updatePuestos(Mockito.any(),Mockito.any()))
                    .thenReturn(ctPuestos);

            result = puestosController.updatePuestos(ctPuestos);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetPuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtPuestos>> result1 = null, result2 = null;
        CtPuestos ctPuestos = new CtPuestos();
        ctPuestos.setIdPuesto(0);
        List<CtPuestos> ctPuestosList = Arrays.asList(ctPuestos);

        try {
            Mockito.when(puestosService.getPuestosActivosList(Mockito.any()))
                    .thenReturn(ctPuestosList);
            Mockito.when(puestosService.getAllPuestos(Mockito.any()))
                    .thenReturn(ctPuestosList);

            result1 = puestosController.getPuestos(true);
            result2 = puestosController.getPuestos(false);
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertTrue(!result1.getBody().isEmpty());

        Assert.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assert.assertTrue(!result2.getBody().isEmpty());
    }

    @Test
    public void testTestGetPuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtPuestos> result = null;

        try{
            CtPuestos ctPuestos = new CtPuestos();
            ctPuestos.setIdPuesto(0);

            Mockito.when(puestosService.getPuestos(Mockito.any(),Mockito.any()))
                    .thenReturn(ctPuestos);

            result = puestosController.getPuestos(Integer.valueOf(0));
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());

    }

    @Test
    public void testBajaPuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CtPuestos ctPuestos = new CtPuestos();
        ctPuestos.setIdPuesto(0);

        try{
            Integer id = Integer.valueOf(0);

            Mockito.when(puestosService.bajaPuestos(Mockito.any(),Mockito.any()))
                    .thenReturn(ctPuestos);

            result = puestosController.bajaPuestos(id);
        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
    @Test
    public void testAltaPuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtPuestos> result = null;

        try {
            CtPuestos puestos = new CtPuestos();
            puestos.setIdPuesto(0);

            Mockito.when(puestosService.altaPuestos(Mockito.any(), Mockito.anyString()))
                    .thenReturn(puestos);

            result = puestosController.altaPuestos(puestos);
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
}