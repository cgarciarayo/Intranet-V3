package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.CalidadDTO;
import es.futurespace.intranet.dto.rentabilidad.ProyectoEjecucionDTO;
import es.futurespace.intranet.dto.rentabilidad.RentabilidadProyectoDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.rentabilidad.EjecucionesService;
import es.futurespace.intranet.service.rentabilidad.EstadosRentabilidadService;
import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.springframework.http.HttpStatus.OK;

@ExtendWith(MockitoExtension.class)
public class RentabilidadControllerTest {

    @InjectMocks
    RentabilidadController rentabilidadController;

    @Mock
    RentabilidadService rentabilidadService;
    @Mock
    EjecucionesService ejecucionesService;
    @Mock
    EstadosRentabilidadService estadosRentabilidadService;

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
                    Integer.valueOf(0),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    0
            );
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(OK, response.getStatusCode());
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
                    Integer.valueOf(0),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    httpServletResponse,0
            );

            Assertions.assertEquals(OK, response.getStatus());
        } catch (IntranetException e) {
            Assertions.fail();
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
                    httpServletResponse,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(OK, response.getStatus());

    }

    @Test
    public void testGetEjecucionesByIdProyecto() {
        ResponseEntity<List<ProyectoEjecucionDTO>> response = null;
        List<ProyectoEjecucionDTO> result = new ArrayList<>();

        Mockito.when(ejecucionesService.getEjecucionesByIdProyecto(Mockito.anyInt()))
                .thenReturn(result);
        response = rentabilidadController.getEjecucionesByIdProyecto(0);
        Assertions.assertEquals(OK, response.getStatusCode());
    }

//    @Test
//    public void testGetAllDistribution() {
//        MockSecurityTest.mockSecurity();
//        ResponseEntity<List<DistribucionRentabilidadDTO>> response = null;
//        List<DistribucionRentabilidadDTO> results = new ArrayList<>();
//        Date fechaInicio = new Date();
//        java.sql.Date fechaInicioSql = new java.sql.Date(fechaInicio.getTime());
//
//        Date fechaFin = new Date();
//        java.sql.Date fechaFinSql = new java.sql.Date(fechaFin.getTime());
//        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
//        try {
//            Mockito.when(ejecucionesService.getAllProjectsExecution(Mockito.any(),
//                    Mockito.any(),
//                    Mockito.any(),
//                    Mockito.any(),
//                    Mockito.any())).thenReturn(results);
//            response = rentabilidadController.getAllDistribution(fechaInicioSql,
//                    fechaFinSql,
//                    new ArrayList<Integer>(),
//                    new ArrayList<Integer>(),
//                    new ArrayList<Integer>()
//            );
//        } catch (IntranetException e) {
//            Assert.fail();
//        }
//        Assert.assertEquals(OK, response.getStatusCode());
//    }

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
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.any()
            )).thenReturn(result);
            result.setStatus(OK);
            String rolEmpleado = null;
            response = rentabilidadController.getAllDistributionExcel(
                    fechaInicioSql,
                    fechaFinSql,
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    new ArrayList<Integer>(),
                    Boolean.TRUE,
                    rolEmpleado, httpServletResponse, 0
            );
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(OK, response.getStatus());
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
                    date2Sql, new ArrayList<>(), new ArrayList<>(),0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(OK, response.getStatusCode());
    }
}
