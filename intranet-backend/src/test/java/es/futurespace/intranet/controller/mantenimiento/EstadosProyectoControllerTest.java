package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.EstadosProyectoService;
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

public class EstadosProyectoControllerTest {

    @InjectMocks
    private EstadosProyectoController estadosProyectoController;

    @Mock
    private EstadosProyectoService estadosProyectoService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAllEstadosProyecto() {
        MockSecurityTest.mockSecurity();
        List<CtEstadosProyecto> result1 = null;
        List<CtEstadosProyecto> result2 = null;
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        List<CtEstadosProyecto> ctEstadosProyectoList = Arrays.asList(ctEstadosProyecto);


        try {
            Mockito.when(estadosProyectoService.getAllEstadosProyecto(Mockito.anyString(),Mockito.anyBoolean()))
                    .thenReturn(ctEstadosProyectoList);

            result1 = estadosProyectoController.getAllEstadosProyecto(true);
            result2 = estadosProyectoController.getAllEstadosProyecto(false);
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertTrue(!result1.isEmpty());
        Assert.assertTrue(!result2.isEmpty());
    }

    @Test
    public void testGetEstadosProyectoForActiveProjectsOrAllProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtEstadosProyecto>> result1 = null, result2 = null;
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        List<CtEstadosProyecto> ctEstadosProyectoList = Arrays.asList(ctEstadosProyecto);

        try {
            Mockito.when(estadosProyectoService.getEstadosProyectoForActiveProjectsOrAllProjects(Mockito.anyString(),Mockito.anyBoolean()))
                    .thenReturn(ctEstadosProyectoList);

            result1 = estadosProyectoController.getEstadosProyectoForActiveProjectsOrAllProjects(true);
            result2 = estadosProyectoController.getEstadosProyectoForActiveProjectsOrAllProjects(false);
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertTrue(!result1.getBody().isEmpty());

        Assert.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assert.assertTrue(!result2.getBody().isEmpty());
    }

    @Test
    public void testCreateEstadosProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosProyecto> result = null;


        try {
            CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
            ctEstadosProyecto.setIdEstadoProyecto(0);
            Mockito.when(estadosProyectoService.createEstadosProyecto(Mockito.any(),Mockito.any()))
                    .thenReturn(ctEstadosProyecto);

            result = estadosProyectoController.createEstadosProyecto(ctEstadosProyecto);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testUpdateEstadoOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosProyecto> result = null;

        try {
            CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
            ctEstadosProyecto.setIdEstadoProyecto(0);
            Mockito.when(estadosProyectoService.updateEstadosProyecto(Mockito.any(),Mockito.any()))
                    .thenReturn(new CtEstadosProyecto());

            result = estadosProyectoController.updateEstadoOferta(ctEstadosProyecto);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testBajaEstadoProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();

        try{
            Integer idEstadoProyecto = Integer.valueOf(0);
            Mockito.when(estadosProyectoService.bajaEstadosProyecto(Mockito.anyInt(), Mockito.any()))
                    .thenReturn(ctEstadosProyecto);

            result =  estadosProyectoController.BajaEstadoProyecto(Integer.valueOf(0));
        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);

    }
}