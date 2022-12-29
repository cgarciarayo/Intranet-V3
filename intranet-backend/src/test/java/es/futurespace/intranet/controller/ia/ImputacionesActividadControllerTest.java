package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.ia.ImputacionesActividadService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import org.apache.commons.lang3.StringUtils;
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
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ImputacionesActividadControllerTest{

    @InjectMocks
    ImputacionesActividadController imputacionesActividadController;

    @Mock
    ImputacionesActividadService imputacionesActividadService;
    @Mock
    EmpleadosService empleadosService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetIAPorSemana() {
        MockSecurityTest.mockSecurity();

        IAPorSemanaDTO iaPorSemanaDTO = new IAPorSemanaDTO();
        ResponseEntity<IAPorSemanaDTO> result = null;
        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        Mockito.when(imputacionesActividadService.getIAPorSemana(Mockito.any(),Mockito.any(),Mockito.anyInt())).thenReturn(iaPorSemanaDTO);
        try {
            result =imputacionesActividadController.getIAPorSemana(fecha1,fecha2,0);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetIARechazada() {
        MockSecurityTest.mockSecurity();
        IAPorSemanaDTO iaPorSemanaDTO = new IAPorSemanaDTO();
        ResponseEntity<IAPorSemanaDTO> result = null;

        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());



        Mockito.when(imputacionesActividadService.getIARechazada(Mockito.anyInt(),Mockito.any(),Mockito.any())).thenReturn(iaPorSemanaDTO);

        try{
            result= imputacionesActividadController.getIARechazada(fecha1,fecha2,0);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testSaveIA() {
        MockSecurityTest.mockSecurity();
        Boolean a = true;
        Boolean b = false;
        ResponseEntity<Boolean> result = null;
        ImputacionActividadDTO imputaciones = new ImputacionActividadDTO();

        try {
            Mockito.when(imputacionesActividadService.saveIA(Mockito.any(),Mockito.anyInt())).thenReturn(a);
            Mockito.when(imputacionesActividadService.saveIA(Mockito.any(),Mockito.anyInt())).thenReturn(b);
            result=imputacionesActividadController.saveIA(imputaciones,0);
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());

    }

    @Test
    public void testSaveIALargoPlazo() {
        MockSecurityTest.mockSecurity();
        Boolean a = true;
        Boolean b = false;
        ResponseEntity<Boolean> result = null;
        ImputacionLargoPlazoDTO imputacionLargoPlazo = new ImputacionLargoPlazoDTO();

        try{
            Mockito.when(imputacionesActividadService.saveIALargoPlazo(Mockito.any())).thenReturn(a);
            Mockito.when(imputacionesActividadService.saveIALargoPlazo(Mockito.any())).thenReturn(b);
            result = imputacionesActividadController.saveIALargoPlazo(imputacionLargoPlazo);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEstadosImputacionesEmpleados() {
        MockSecurityTest.mockSecurity();
        List<ConsultaEstadoDTO> consultaEstadoDTOS= new ArrayList<>();
        consultaEstadoDTOS.add(new ConsultaEstadoDTO());
        ResponseEntity<List<ConsultaEstadoDTO>> result = null;
        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        List<Integer> data = Arrays.asList(0, 1, 2, 3);

        Mockito.when(imputacionesActividadService.getEstadosImputacionesEmpleados(Mockito.any(),Mockito.any(),Mockito.anyInt(),Mockito.any())).thenReturn(consultaEstadoDTOS);

        try{
        result=imputacionesActividadController.getEstadosImputacionesEmpleados(fecha1,fecha2,0,data);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEstadosImputacionesManager() {
        MockSecurityTest.mockSecurity();
        List<ConsultaEstadoDTO> consultaEstadoDTOS = new ArrayList<>();
        consultaEstadoDTOS.add(new ConsultaEstadoDTO());
        List<List<EmEmpleados>> empleadosPorManager = new ArrayList<>();

        ResponseEntity<List<ConsultaEstadoDTO>> result = null;
        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        List<Integer> data = Arrays.asList(0, 1, 2, 3);


        try{
            Mockito.when(empleadosService.getAllEmpleadoPorManager(Mockito.any())).thenReturn(empleadosPorManager);
            Mockito.when(imputacionesActividadService.getEstadosImputacionesEmpleados(Mockito.any(),Mockito.any(),Mockito.anyInt(),Mockito.any())).thenReturn(consultaEstadoDTOS);
            result=imputacionesActividadController.getEstadosImputacionesManager(fecha1,fecha2,0,data);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEstadosImputacionesRt() {
        MockSecurityTest.mockSecurity();
        List<ConsultaEstadoDTO> consultaEstadoDTOS=new ArrayList<>();
        consultaEstadoDTOS.add(new ConsultaEstadoDTO());
        List<EmEmpleados> empleadosPorRt = new ArrayList<>();
        empleadosPorRt.add(new EmEmpleados());
        ResponseEntity<List<ConsultaEstadoDTO>> result = null;
        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        List<Integer> data = Arrays.asList(0, 1, 2, 3);

        try{
            Mockito.when(empleadosService.getAllEmpleadoPorRt(Mockito.any())).thenReturn(empleadosPorRt);
            Mockito.when(imputacionesActividadService.getEstadosImputacionesEmpleados(Mockito.any(),Mockito.any(),Mockito.anyInt(),Mockito.any())).
                    thenReturn(consultaEstadoDTOS);
            result = imputacionesActividadController.getEstadosImputacionesRt(fecha1,fecha2,0,data);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    @Ignore
    public void testGetInformeProductividad() {
        MockSecurityTest.mockSecurity();
        List<InformesProductividadDTO> informesProductividadDTOS=new ArrayList<>();
        informesProductividadDTOS.add(new InformesProductividadDTO());
        ResponseEntity<List<InformesProductividadDTO>> result1 = null;
        ResponseEntity<List<InformesProductividadDTO>> result2 = null;

        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        List<Integer> data1 = Arrays.asList(0, 1, 2, 3);
        List<Integer> data2 = Arrays.asList(0, 1, 2, 3);
        List<Integer> data3 = Arrays.asList(0, 1, 2, 3);
        List<Integer> data4 = Arrays.asList(0, 1, 2, 3);

        boolean a = true;
        boolean b = false;


        try{
            Mockito.when(imputacionesActividadService.getProductivityReportOnDateRange(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(informesProductividadDTOS);
            result1=imputacionesActividadController.getInformeProductividad(fecha1,fecha2,data1,data2,data3,a,data4);
            result2=imputacionesActividadController.getInformeProductividad(fecha1,fecha2,data1,data2,data3,b,data4);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertNotNull(result1.getBody());

        Assert.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assert.assertNotNull(result2.getBody());
    }


    @Test
    @Ignore
    public void testExportInformesProductividad() {
        MockSecurityTest.mockSecurity();
        ModelAndView result1=new ModelAndView();
        ModelAndView result2=new ModelAndView();
        List<InformesProductividadDTO> informesProductividadDTOS=new ArrayList<>();
        informesProductividadDTOS.add(new InformesProductividadDTO());

        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();
        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());

        List<Integer> idC = Arrays.asList(0, 1, 2, 3);
        List<Integer> idP = Arrays.asList(0, 1, 2, 3);
        List<Integer> idU = Arrays.asList(0, 1, 2, 3);
        List<Integer> idT = Arrays.asList(0, 1, 2, 3);
        boolean a = true;
        boolean b = false;
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);


        try{
            Mockito.when(imputacionesActividadService.getProductivityReportOnDateRange(Mockito.any(),Mockito.any(),Mockito.anyList(),Mockito.anyList(),Mockito.anyList(),Mockito.anyBoolean(),Mockito.anyList())).
                    thenReturn(informesProductividadDTOS);
            result1=imputacionesActividadController.exportInformesProductividad(fecha1,fecha2,idC,idP,idU,a,idT,response);
            result2=imputacionesActividadController.exportInformesProductividad(fecha1,fecha2,idC,idP,idU,b,idT,response);
        } catch (Exception e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result1.getStatus());
        Assert.assertEquals(HttpStatus.OK, result2.getStatus());

    }


    @Test
    public void testExportConsultaEstado() {
        MockSecurityTest.mockSecurity();
        ModelAndView result = new ModelAndView();
        result.setStatus(HttpStatus.OK);
        ConsultaEstadoDTO consultaEstadoDTO = new ConsultaEstadoDTO();
        consultaEstadoDTO.setIdEstadoImputacion(Collections.singletonList(0));
        List<ConsultaEstadoDTO> consultaEstadoList = new ArrayList<>();
        consultaEstadoList.add(consultaEstadoDTO);

        Date fechaInicio = new Date(System.currentTimeMillis());
        Date fechaFin = new Date(System.currentTimeMillis());

        Mockito.when(imputacionesActividadService.getEstadosImputacionesEmpleados(
                Mockito.any(Date.class),
                Mockito.any(Date.class),
                Mockito.anyInt(),
                Mockito.anyList()
        )).thenReturn(consultaEstadoList);


        try {
            Mockito.when(imputacionesActividadService.exportConsultaEstado(
                    Mockito.anyList(),
                    Mockito.any(Date.class),
                    Mockito.any(Date.class),
                    Mockito.anyList(),
                    Mockito.anyList(),
                    Mockito.anyString(),
                    Mockito.any(HttpServletResponse.class)

            )).thenReturn(result);

            result = imputacionesActividadController.exportConsultaEstado(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    fechaInicio,
                    fechaFin,
                    0,
                    StringUtils.EMPTY,
                    Mockito.mock(HttpServletResponse.class)
            );
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatus());

    }

    public void testGetActivityAllocationRequestQuery() {
    }

    public void testGetConsultaIAsExcel() {
    }

    public void testGetConsultaIAsEstadoValidacionesExcel() {
    }

    public void testGetEstados() {
    }

    public void testGetIaEstados() {
    }

    public void testGetAllIaEstados() {
    }

    public void testGetSatusManagers() {
    }

    public void testGetFechassManagers() {
    }

    public void testGetSatusRT() {
    }

    public void testMigracionV2() {
    }

    public void testAllIAsEmployeesStateAdmin() {
    }

    public void testGetAllIAsFromPastManager() {
    }

    public void testGetImputationOtherProjects() {
    }

    public void testGetAllIAsForValidationByWeek() {
    }

    public void testValidateIA() {
    }

    public void testGetEmpleadosSinImputacion() {

    }

    public void testEnviarEmailRecordatorio() {
    }

    public void testEnviarEmailAvisoRechazo() {
    }


    public void testEnviarEmailAvisoIARechazadaEditada() {

    }
}