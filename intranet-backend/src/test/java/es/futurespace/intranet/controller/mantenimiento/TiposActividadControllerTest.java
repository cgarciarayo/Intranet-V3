package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TiposActividadService;
import org.apache.commons.lang3.StringUtils;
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
        ctTiposActividad.setNombre(StringUtils.EMPTY);
        ctTiposActividad.setIdCiaUsuarioAlta(0);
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
        Assert.assertNotNull(result.getBody());
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
    }

    @Test
    public void testUpdateTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposActividad> result = null;

        try {
            Mockito.when(tiposActividadService.updateTipoActividad(Mockito.any(),Mockito.any()))
                    .thenReturn(mockCtTiposActividad());
            result = tiposActividadController.updateTipoActividad(mockCtTiposActividad());
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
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
        Assert.assertNotNull(result);
    }

    @Test
    public void testGetAllTipoActividadTrue() {
        MockSecurityTest.mockSecurity();
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        try {
            Mockito.when(tiposActividadService.getTipoActividadActivas(Mockito.anyString(),Mockito.anyBoolean()))
                    .thenReturn(ctTiposActividadList);
            result = tiposActividadController.getAllTipoActividad(true);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertTrue(!result.isEmpty());
    }
    @Test
    public void testGetAllTipoActividadFalse() {
        MockSecurityTest.mockSecurity();
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        try {
            Mockito.when(tiposActividadService.getAllTipoActividad(Mockito.any(),Mockito.anyBoolean()))
                    .thenReturn(ctTiposActividadList);
            result = tiposActividadController.getAllTipoActividad(false);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertTrue(!result.isEmpty());
    }

    @Test
    public void testGetAllTipoActividadIA() {
        MockSecurityTest.mockSecurity();
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        try {
            Mockito.when(tiposActividadService.getAllTipoActividadIA(Mockito.anyString()))
                    .thenReturn(ctTiposActividadList);

            result=tiposActividadController.getAllTipoActividadIA();
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertTrue(!result.isEmpty());
    }

    @Test
    public void testGetTipoActividad()  {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposActividad> result = null;

        try{
            Integer idTipoActividad = Integer.valueOf(0);
            CtTiposActividad ctTiposActividad = new CtTiposActividad();

            Mockito.when(tiposActividadService.getTipoActividad(Mockito.any(),Mockito.any()))
                    .thenReturn(ctTiposActividad);

            result= tiposActividadController.getTipoActividad(idTipoActividad);
        }catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetAllTipoActividadIQA() {
        MockSecurityTest.mockSecurity();
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        try{
            Mockito.when(tiposActividadService.getAllTipoActividadIQA(Mockito.anyString()))
                    .thenReturn(ctTiposActividadList);

            result = tiposActividadController.getAllTipoActividadIQA();
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertTrue(!result.isEmpty());

    }

    @Test
    public void testGetAllTipoActividadIQAFuture() {
        MockSecurityTest.mockSecurity();
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        try{
            Mockito.when(tiposActividadService.getAllTipoActividadIQAFuture(Mockito.anyString()))
                    .thenReturn(ctTiposActividadList);

            result=tiposActividadController.getAllTipoActividadIQAFuture();
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertTrue(!result.isEmpty());
    }

    @Test
    public void testGetAllTipoActividadIQAFutureLargoPlazo() {
        MockSecurityTest.mockSecurity();
        List<CtTiposActividad> result = null;
        List<CtTiposActividad> ctTiposActividadList = new ArrayList<>();
        ctTiposActividadList.add(mockCtTiposActividad());

        try{
            Mockito.when(tiposActividadService.getAllTipoActividadIQAFutureLargoPlazo(Mockito.anyString()))
                    .thenReturn(ctTiposActividadList);

            result=tiposActividadController.getAllTipoActividadIQAFutureLargoPlazo();
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertTrue(!result.isEmpty());

    }

    @Test
    public void testGetAllActiveActivityTypesOnDateRange() {
        MockSecurityTest.mockSecurity();
        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());


        ResponseEntity<List<CtTiposActividad>> result = null;
        List<CtTiposActividad> actividades = new ArrayList<>();
        actividades.add(new CtTiposActividad());
        try {
            Mockito.when(tiposActividadService.getAllActiveActivityTypesOnDateRange(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyString()))
                    .thenReturn(actividades);
            result=tiposActividadController.getAllActiveActivityTypesOnDateRange(fecha1,fecha2);
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());

    }

    @Test
    public void testAltaTipoActividad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposActividad> result = null;

        try {
            CtTiposActividad tiposActividad = mockCtTiposActividad();

            Mockito.when(tiposActividadService.activarTipoActividad(Mockito.any(), Mockito.anyString()))
                    .thenReturn(tiposActividad);

            result = tiposActividadController.activarTipoActividad(tiposActividad);
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
}