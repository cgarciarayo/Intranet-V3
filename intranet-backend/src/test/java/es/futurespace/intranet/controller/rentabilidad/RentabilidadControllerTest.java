package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.*;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.rentabilidad.EjecucionesService;
import es.futurespace.intranet.service.rentabilidad.EstadosRentabilidadService;
import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.springframework.http.HttpStatus.OK;

public class RentabilidadControllerTest {

    @InjectMocks
    RentabilidadController rentabilidadController;

    @Mock
    RentabilidadService rentabilidadService;
    @Mock
    EjecucionesService ejecucionesService;
    @Mock
    EstadosRentabilidadService estadosRentabilidadService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetByDinamicQuery() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> response = null;
        ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> result = new ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>>(OK);

        Date fechaInicio = new Date();
        java.sql.Date fechaInicioSql = new java.sql.Date(fechaInicio.getTime());

        Date fechaFin = new Date();
        java.sql.Date fechaFinSql = new java.sql.Date(fechaFin.getTime());

        try {
            Mockito.when(estadosRentabilidadService.getRentProject(Mockito.any(), Mockito.any(), Mockito.any(),
                    Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()
            )).thenReturn(result.getBody());

            response = rentabilidadController.getByDinamicQuery(
                    StringUtils.EMPTY,
                    fechaInicioSql,
                    fechaFinSql,
                    new Integer(0),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>()
            );
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetExcelRentabilidad() {
        MockSecurityTest.mockSecurity();
        ModelAndView response = new ModelAndView();
        ModelAndView result = new ModelAndView();


        Date fechaInicio = new Date();
        java.sql.Date fechaInicioSql = new java.sql.Date(fechaInicio.getTime());

        Date fechaFin = new Date();
        java.sql.Date fechaFinSql = new java.sql.Date(fechaFin.getTime());

        HttpServletResponse httpServletResponse = new MockHttpServletResponse();

        try {
            Mockito.when(estadosRentabilidadService.exportConsultaRent(
                    Mockito.anyString(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any()
            )).thenReturn(result);
            result.setStatus(OK);
            response = rentabilidadController.getExcelRentabilidad(
                    StringUtils.EMPTY,
                    fechaInicioSql,
                    fechaFinSql,
                    new Integer(0),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    httpServletResponse
            );

            Assert.assertEquals(OK, response.getStatus());
        } catch (IntranetException e) {
            Assert.fail();
        }


    }

    @Test
    public void testGetExcelCalidadProyecto() {
        MockSecurityTest.mockSecurity();
        ModelAndView response = new ModelAndView();
        ModelAndView result = new ModelAndView();
        Date fechaInicio = new Date();

        java.sql.Date fechaInicioSql = new java.sql.Date(fechaInicio.getTime());

        Date fechaFin = new Date();
        java.sql.Date fechaFinSql = new java.sql.Date(fechaFin.getTime());

        HttpServletResponse httpServletResponse = new MockHttpServletResponse();

        try {
            Mockito.when(estadosRentabilidadService.exportConsultaCalidad(Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any())).thenReturn(result);
            result.setStatus(OK);
            response = rentabilidadController.getExcelCalidadProyecto(fechaInicioSql,
                    fechaFinSql,
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<String>(),
                    new ArrayList<String>(),
                    httpServletResponse);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(OK, response.getStatus());

    }

    @Test
    public void testGetEjecucionesByIdProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EjecucionesProyectoDTO> response = null;
        EjecucionesProyectoDTO result = new EjecucionesProyectoDTO();
        result.setIdProyecto(0);

        try {
            Mockito.when(ejecucionesService.getEjecucionesByIdProyecto(Mockito.anyInt()))
                    .thenReturn(result);
            response = rentabilidadController.getEjecucionesByIdProyecto(0);

        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(OK, response.getStatusCode());
    }

    @Test
    public void testDeleteEjecution() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> response = null;
        List<java.sql.Date> dateList = new ArrayList<>();
        Integer idProyecto = new Integer(0);

        try {
            Mockito.doNothing().when(rentabilidadService).deleteEjecution(Mockito.any(), Mockito.any());
            response = rentabilidadController.deleteEjecution(dateList, idProyecto);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(OK, response.getStatusCode());
    }

    @Test
    public void testSaveEjecuciones() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Integer> response = null;

        try {
            response = rentabilidadController.saveEjecuciones(new EjecucionesProyectoDTO(),
                    Double.valueOf(1000));

            Assert.assertEquals(OK, response.getStatusCode());
        }catch (IntranetException e){
            Assert.fail();
        }
    }

    @Test
    public void testGetCostePuestos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CostePuestosDTO> result = null;
        CostePuestosDTO costePuestosDTO = new CostePuestosDTO();

        try {
            Mockito.when(ejecucionesService.getCostePuestos()).thenReturn(costePuestosDTO);
            result = rentabilidadController.getCostePuestos();
        }catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEstadosRentabilidadByIdProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EstadoRentabilidadDTO> response = null;
        EstadoRentabilidadDTO result = new EstadoRentabilidadDTO();
        result.setIdProyecto(0);

        try {
            Mockito.when(estadosRentabilidadService.getEstadosRentabilidadByIdProyecto(Mockito.any()))
                    .thenReturn(result);
            response = rentabilidadController.getEstadosRentabilidadByIdProyecto(0);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(OK, response.getStatusCode());
    }

    @Test
    public void testSaveEstadosRentabilidad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Integer> result = null;

        try {
            Mockito.doNothing().when(rentabilidadService).saveEstadosRentabilidadAndUpdateDistribucionesAndCostes(Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any());
            result = rentabilidadController.saveEstadosRentabilidad(new EstadoRentabilidadDTO());

        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(OK, result.getStatusCode());
    }

    @Test
    public void testGetAllDistribution() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<DistribucionRentabilidadDTO>> response = null;
        List<DistribucionRentabilidadDTO> results = new ArrayList<>();
        Date fechaInicio = new Date();
        java.sql.Date fechaInicioSql = new java.sql.Date(fechaInicio.getTime());

        Date fechaFin = new Date();
        java.sql.Date fechaFinSql = new java.sql.Date(fechaFin.getTime());
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        try {
            Mockito.when(ejecucionesService.getAllProjectsExecution(Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any())).thenReturn(results);
            response = rentabilidadController.getAllDistribution(fechaInicioSql,
                    fechaFinSql,
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>()
            );
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(OK, response.getStatusCode());
    }

    @Test
    public void testGetAllDistributionExcel() {
        MockSecurityTest.mockSecurity();
        ModelAndView response = new ModelAndView();
        ModelAndView result = new ModelAndView();


        Date fechaInicio = new Date();
        java.sql.Date fechaInicioSql = new java.sql.Date(fechaInicio.getTime());

        Date fechaFin = new Date();
        java.sql.Date fechaFinSql = new java.sql.Date(fechaFin.getTime());

        HttpServletResponse httpServletResponse = new MockHttpServletResponse();

        try {
            Mockito.when(estadosRentabilidadService.getMensualIncomesDistributionExcel(
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any()
            )).thenReturn(result);
            result.setStatus(OK);
            response = rentabilidadController.getAllDistributionExcel(
                    fechaInicioSql,
                    fechaFinSql,
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    httpServletResponse
            );
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(OK, response.getStatus());
    }

    @Test
    public void testGetCalidad() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CalidadDTO>> response = null;
        List<CalidadDTO> result = new ArrayList<>();
        Date date1 = new Date();
        Date date2 = new Date();
        java.sql.Date date1Sql = new java.sql.Date(date1.getTime());
        java.sql.Date date2Sql = new java.sql.Date(date2.getTime());

        Mockito.when(estadosRentabilidadService.getCalidadProject(
                Mockito.any(),
                Mockito.any(),
                Mockito.any(),
                Mockito.any()
        )).thenReturn(result);

        try {
            response = rentabilidadController.getCalidad(date1Sql,
                    date2Sql, new ArrayList<>(), new ArrayList<>());
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(OK, response.getStatusCode());
    }

    @Test
    public void testIntegrarIAsRentabilidad() {
        MockSecurityTest.mockSecurity();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        String date1 = sdf.format(new Date());
        String date2 = sdf.format(new Date());

        try {
            Mockito.doNothing().when(ejecucionesService).integrarIAsRentabilidad(Mockito.anyString(),
                    Mockito.anyString(),
                    Mockito.any());
            rentabilidadController.integrarIAsRentabilidad(date1, date2, new ArrayList<>());

            Mockito.verify(ejecucionesService, times(1)).integrarIAsRentabilidad(Mockito.anyString(),
                    Mockito.anyString(),
                    Mockito.any());
        } catch (ParseException | IntranetException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testIntegrarIAsRentabilidadCron() throws IntranetException {
        MockSecurityTest.mockSecurity();
        Mockito.doNothing().when(ejecucionesService).integrarIAsRentabilidadCron();
        rentabilidadController.integrarIAsRentabilidadCron();

        Mockito.verify(ejecucionesService, times(1)).integrarIAsRentabilidadCron();
    }

    @Test
    public void testActualizarRentabilidadProyectosPadre() throws IntranetException {
        MockSecurityTest.mockSecurity();
        Mockito.doNothing().when(rentabilidadService).getProyectosHijosToUpdateProyectoPadre();
        rentabilidadController.actualizarRentabilidadProyectosPadre();

        Mockito.verify(rentabilidadService, times(1)).getProyectosHijosToUpdateProyectoPadre();
    }

    @Test
    public void testActualizarRentabilidadProyectosPadreCron() throws IntranetException {
        MockSecurityTest.mockSecurity();
        Mockito.doNothing().when(rentabilidadService).getProyectosHijosToUpdateProyectoPadre();
        rentabilidadController.actualizarRentabilidadProyectosPadreCron();

        Mockito.verify(rentabilidadService, times(1)).getProyectosHijosToUpdateProyectoPadre();
    }
}
