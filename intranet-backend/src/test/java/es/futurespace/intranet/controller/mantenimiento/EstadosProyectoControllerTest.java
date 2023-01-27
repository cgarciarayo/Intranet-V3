package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.EstadosProyectoServiceImpl;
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
import java.util.List;

public class EstadosProyectoControllerTest {

    @InjectMocks
    private EstadosProyectoController estadosProyectoController;

    @Mock
    private EstadosProyectoServiceImpl estadosProyectoService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Mock CtEstadosProyecto
     * @return CtEstadosProyecto
     */
    private CtEstadosProyecto mockCtEstadosProyecto() {
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdCiaUsuarioAlta(0);

        return ctEstadosProyecto;
    }

    @Test
    public void testGetAllEstadosProyecto() {
        MockSecurityTest.mockSecurity();

        List<CtEstadosProyecto> result1 = null;

        try {
            List<CtEstadosProyecto> ctEstadosProyectoList = new ArrayList<>();
            ctEstadosProyectoList.add(mockCtEstadosProyecto());

            Mockito.when(estadosProyectoService.getAllEstadosProyecto(Mockito.anyString(), Mockito.anyBoolean()))
                    .thenReturn(ctEstadosProyectoList);

            result1 = estadosProyectoController.getAllEstadosProyecto(true);
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertTrue(!result1.isEmpty());
    }

    @Test
    public void testGetEstadosProyectoForActiveProjectsOrAllProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtEstadosProyecto>> result1 = null;

        List<CtEstadosProyecto> ctEstadosProyectoList = new ArrayList<>();
        ctEstadosProyectoList.add(mockCtEstadosProyecto());

        try {
            Mockito.when(estadosProyectoService.getEstadosProyectoForActiveProjectsOrAllProjects(Mockito.anyString(), Mockito.anyBoolean()))
                    .thenReturn(ctEstadosProyectoList);

            result1 = estadosProyectoController.getEstadosProyectoForActiveProjectsOrAllProjects(false);
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertTrue(!result1.getBody().isEmpty());
    }

    @Test
    public void testCreateEstadosProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosProyecto> result = null;
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdEstadoProyecto(0);
        try {
            Mockito.when(estadosProyectoService.createEstadosProyecto(Mockito.any(),Mockito.any()))
                    .thenReturn(ctEstadosProyecto);

            result = estadosProyectoController.createEstadosProyecto(ctEstadosProyecto);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdateEstadoOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosProyecto> result = null;
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdEstadoProyecto(0);
        try {
            Mockito.when(estadosProyectoService.updateEstadosProyecto(Mockito.any(),Mockito.any()))
                    .thenReturn(ctEstadosProyecto);

            result = estadosProyectoController.actualizarEstadoOferta(ctEstadosProyecto);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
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

            result =  estadosProyectoController.darDeBajaEstadoProyecto(Integer.valueOf(0));
        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result);

    }
    @Test
    public void testAltaEstadosProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosProyecto> result = null;

        try {
            CtEstadosProyecto estadosProyecto = new CtEstadosProyecto();
            estadosProyecto.setIdEstadoProyecto(0);

            Mockito.when(estadosProyectoService.altaEstadosProyecto(Mockito.any(), Mockito.anyString()))
                    .thenReturn(estadosProyecto);

            result = estadosProyectoController.altaEstadosProyecto(estadosProyecto);
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
}