package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.UnidadesEjecucionService;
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

public class UnidadesEjecucionControllerTest {

    @InjectMocks
    private UnidadesEjecucionController unidadesEjecucionController;

    @Mock
    private UnidadesEjecucionService unidadesEjecucionService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testCreateUnidadEjecucion() {
        MockSecurityTest.mockSecurity();
    }

    @Test
    public void testGetAll() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtUnidadesEjecucion>> result = null;

        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadesEjecucionList = Arrays.asList(unidadesEjecucion);

        try {
            Mockito.when(unidadesEjecucionService.getAllUnits())
                    .thenReturn(unidadesEjecucionList);
            result = unidadesEjecucionController.getAll();
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }

    @Test
    public void testUpdateUnidadEjecucion() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtUnidadesEjecucion> result = null;
        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        unidadesEjecucion.setIdUnidadEjecucion(0);
        unidadesEjecucion.setNombre("prueba");

        try {
            Mockito.when(unidadesEjecucionService.updateUnidadEjecucion(Mockito.any(), Mockito.anyString()))
                    .thenReturn(unidadesEjecucion);
            result = unidadesEjecucionController.updateUnidadEjecucion(unidadesEjecucion);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }

    @Test
    public void testSearchUnidadesActivas() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<UnidadesEjecucionDTO>> result1 = null;
        ResponseEntity<List<UnidadesEjecucionDTO>> result2 = null;
        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        List<UnidadesEjecucionDTO> unidadesEjecucionDTOList = new ArrayList<>();

        unidadesEjecucion.setIdUnidadEjecucion(0);
        unidadesEjecucion.setNombre("prueba");
        List<CtUnidadesEjecucion> ctUnidadesEjecucionList = Arrays.asList(unidadesEjecucion);

        try {
            Mockito.when(unidadesEjecucionService.getUnidadesEjecucionActivasList(Mockito.anyString()))
                    .thenReturn(ctUnidadesEjecucionList);
            Mockito.when(unidadesEjecucionService.setEmpleados(Mockito.any(), Mockito.any()))
                    .thenReturn(unidadesEjecucionDTOList);

            result1 = unidadesEjecucionController.searchUnidadesActivas(true);
            result2 = unidadesEjecucionController.searchUnidadesActivas(true);

        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertTrue(result1 != null);
        Assert.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assert.assertTrue(result2 != null);
    }

    @Test
    public void testDeleteUnidadEjecucion() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<Void> result = null;
        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        unidadesEjecucion.setIdUnidadEjecucion(0);

        try {
            Mockito.when(unidadesEjecucionService.deleteUnidadEjecucion(Mockito.any(), Mockito.any()))
                    .thenReturn(unidadesEjecucion);
            result = unidadesEjecucionController.deleteUnidadEjecucion(0);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);

    }

    @Test
    public void testGetAllActiveExecutionUnitsOnDateRange() {

        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date sqlDate1 = new java.sql.Date(date1.getTime());
        java.sql.Date sqlDate2 = new java.sql.Date(date2.getTime());

        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtUnidadesEjecucion>> result = null;
        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadesEjecucionList = Arrays.asList(unidadesEjecucion);

        try {
            Mockito.when(unidadesEjecucionService.getAllActiveExecutionUnitsOnDateRange(Mockito.any(),
                            Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(unidadesEjecucionList);

            result = unidadesEjecucionController.getAllActiveExecutionUnitsOnDateRange(sqlDate1, sqlDate2);

        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);

    }

    @Test
    public void testGetIdsUnidadesEjecucionByIdCiaEmpleado() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtUnidadesEjecucion>> result = null;
        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadesEjecucionList = Arrays.asList(unidadesEjecucion);


        Mockito.when(unidadesEjecucionService.getUnidadEjecucionByIdCiaDirector(Mockito.anyInt(), Mockito.any()))
                .thenReturn(unidadesEjecucionList);

        result = unidadesEjecucionController.getIdsUnidadesEjecucionByIdCiaEmpleado();

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result != null);
    }

    @Test
    public void testGetEUFromProjectsForCurrentUser() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtUnidadesEjecucion>> result1 = null;
        ResponseEntity<List<CtUnidadesEjecucion>> result2 = null;
        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadesEjecucionList = Arrays.asList(unidadesEjecucion);

        try {
            Mockito.when(unidadesEjecucionService.getEUFromProjectsByCurrentUser(Mockito.anyBoolean()))
                    .thenReturn(unidadesEjecucionList);
            result1 = unidadesEjecucionController.getEUFromProjectsForCurrentUser(true);
            result2 = unidadesEjecucionController.getEUFromProjectsForCurrentUser(false);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertTrue(result1 != null);
        Assert.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assert.assertTrue(result2 != null);
    }
}