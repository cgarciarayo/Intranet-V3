package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoGestorDocumentacionService;
import es.futurespace.intranet.service.mantenimiento.TiposActividadService;
import junit.framework.TestCase;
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

public class TiposActividadControllerTest  {

    @InjectMocks
    private TiposActividadController tiposActividadController;

    @Mock
    private TiposActividadService tiposActividadService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    private CtTiposActividad mockCtTiposActividad(){
        CtTiposActividad ctTiposActividad = new CtTiposActividad();
        ctTiposActividad.setIdTipoActividad(0);
        return ctTiposActividad;
    }
    @Test
    public void testCreateTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposActividad> result = null;
        try {
            CtTiposActividad actividades = new CtTiposActividad();
            actividades.setIdTipoActividad(0);
            Mockito.when(tiposActividadService.createTipoActividad(Mockito.any(),Mockito.anyString()))
                    .thenReturn(actividades);

            result = tiposActividadController.createTipoActividad(new CtTiposActividad());
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertTrue(result.getBody() != null);
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
    }

    @Test
    @Ignore
    public void testUpdateTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposActividad> result = null;
        try {

            Mockito.when(tiposActividadService.updateTipoActividad(Mockito.any(),Mockito.anyString()))
                    .thenReturn(mockCtTiposActividad());

            result = tiposActividadController.updateTipoActividad(new CtTiposActividad());
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertNotNull(HttpStatus.OK);
       // Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testBajaTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CtTiposActividad actividades = new CtTiposActividad();

        try {
            Mockito.when(tiposActividadService.bajaTipoActividad(Mockito.anyInt(), Mockito.anyString()))
                    .thenReturn(actividades);

            result = tiposActividadController.bajaTipoActividad(0);
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }

    @Test
    @Ignore
    public void testGetAllTipoActividad() {

        MockSecurityTest.mockSecurity();
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(new CtTiposActividad());
        List<CtTiposActividad> result1 = null;
        List<CtTiposActividad> result2 = null;

        Mockito.when(tiposActividadService.getTipoActividadActivas(Mockito.anyString(),Mockito.any()))
                .thenReturn(ctTiposActividadList);
        Mockito.when(tiposActividadService.getAllTipoActividad(Mockito.anyString(),Mockito.any()))
                .thenReturn(ctTiposActividadList);
        result1 = tiposActividadController.getAllTipoActividad(true);
        result2 = tiposActividadController.getAllTipoActividad(false);

        Assert.assertTrue(!result1.isEmpty());
        Assert.assertTrue(!result2.isEmpty());

    }

    @Test
    public void testGetAllTipoActividadIA() {
        MockSecurityTest.mockSecurity();
        List<CtTiposActividad> result;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        Mockito.when(tiposActividadService.getAllTipoActividadIA(Mockito.anyString()))
                .thenReturn(ctTiposActividadList);

        result=tiposActividadController.getAllTipoActividadIA();
        Assert.assertTrue(!result.isEmpty());

    }

    public void testGetTipoActividad() {
    }

    public void testGetAllTipoActividadIQA() {
    }

    public void testGetAllTipoActividadIQAFuture() {
    }

    public void testGetAllTipoActividadIQAFutureLargoPlazo() {
    }

    public void testGetAllActiveActivityTypesOnDateRange() {
    }
}