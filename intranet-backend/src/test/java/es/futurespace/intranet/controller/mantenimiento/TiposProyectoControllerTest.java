package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TiposActividadService;
import es.futurespace.intranet.service.mantenimiento.TiposProyectoService;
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

import java.util.ArrayList;
import java.util.List;

public class TiposProyectoControllerTest {

    @InjectMocks
    private TiposProyectoController tiposProyectoController;

    @Mock
    private TiposProyectoService tiposProyectoService;

    @Before
    public void init()  {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Mock CtTiposProyecto
     * @return CtTiposProyecto
     */
    private CtTiposProyecto mockCtTiposProyecto(){
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();
        ctTiposProyecto.setIdTipoProyecto(0);
        return ctTiposProyecto;
    }

    @Test
    public void testCreateTipoProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposProyecto> result = null;
        try {
            CtTiposProyecto proyectos = new CtTiposProyecto();
            proyectos.setIdTipoProyecto(0);
            Mockito.when(tiposProyectoService.createTipoProyectos(Mockito.any(),Mockito.anyString()))
                    .thenReturn(proyectos);

            result = tiposProyectoController.createTipoProyecto(new CtTiposProyecto());
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertTrue(result.getBody() != null);
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
    }

   @Test
    public void testGetAllTiposProyecto() {
        MockSecurityTest.mockSecurity();
        List<CtTiposProyecto> result;
        List<CtTiposProyecto> ctTiposProyectoList = new ArrayList<>();
        ctTiposProyectoList.add(mockCtTiposProyecto());

        Mockito.when(tiposProyectoService.getAllTipoProyectos(Mockito.any(),Mockito.anyBoolean()))
                .thenReturn(ctTiposProyectoList);

        result=tiposProyectoController.getAllTiposProyecto(true);
        Assert.assertTrue(!result.isEmpty());
    }

    @Test
    public void testUpdateTipoProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposProyecto> result=null;

        try{
            Mockito.when(tiposProyectoService.updateTipoProyectos(Mockito.any(),Mockito.any()))
                    .thenReturn(mockCtTiposProyecto());
            result=tiposProyectoController.updateTipoProyecto(mockCtTiposProyecto());
        }catch(Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }
    @Test
    public void testGetTipoProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposProyecto> result = null;

        try{
            Integer idTipoProyecto = Integer.valueOf(0);
            CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();

            Mockito.when(tiposProyectoService.getTipoProyectos(Mockito.any(),Mockito.any()))
                    .thenReturn(ctTiposProyecto);

            result= tiposProyectoController.getTipoProyecto(idTipoProyecto);
        }catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaTiposProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposProyecto> result = null;
        CtTiposProyecto proyectos = new CtTiposProyecto();

        try {
            Mockito.when(tiposProyectoService.bajaTipoProyectos(Mockito.anyInt(), Mockito.anyString()))
                    .thenReturn(proyectos);

            result = tiposProyectoController.BajaTiposProyecto(0);
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }
}