package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.ia.CtEstadosImputacionesService;
import es.futurespace.intranet.service.ia.IaImputacionesHorasService;
import es.futurespace.intranet.service.ia.IaPeriodoImputacionesService;
import es.futurespace.intranet.service.ia.ImputacionesActividadService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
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
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.*;

public class ImputacionesActividadControllerTest {

    @InjectMocks
    private ImputacionesActividadController imputacionesActividadController;

    @Mock
    private ImputacionesActividadService imputacionesActividadService;
    @Mock
    private EmpleadosService empleadosService;

    @Mock
    private CtEstadosImputacionesService ctEstadosImputacionesService;

    @Mock
    private IaPeriodoImputacionesService iaPeriodoImputacionesService;

    @Mock
    private IaImputacionesHorasService iaImputacionesHorasService;
    @Mock
    private EmailService emailService;
    @Mock
    private EmpleadosRepository empleadosRepository;
    @Mock
    private ProyectoRepository proyectoRepository;


    private final Date fechaInicio = new Date(System.currentTimeMillis());
    private final Date fechaFin = new Date(System.currentTimeMillis());

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetIAPorSemana() {
        MockSecurityTest.mockSecurity();

        IAPorSemanaDTO iaPorSemanaDTO = new IAPorSemanaDTO();
        ResponseEntity<IAPorSemanaDTO> result = null;


        Mockito.when(imputacionesActividadService.getIAPorSemana(Mockito.any(), Mockito.any(), Mockito.anyInt())).thenReturn(iaPorSemanaDTO);
        try {
            result = imputacionesActividadController.getIAPorSemana(fechaInicio, fechaFin, 0);
        } catch (Exception e) {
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

        Mockito.when(imputacionesActividadService.getIARechazada(Mockito.anyInt(), Mockito.any(), Mockito.any())).thenReturn(iaPorSemanaDTO);

        try {
            result = imputacionesActividadController.getIARechazada(fechaInicio, fechaFin, 0);
        } catch (Exception e) {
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
            Mockito.when(imputacionesActividadService.saveIA(Mockito.any(), Mockito.anyInt())).thenReturn(a);
            Mockito.when(imputacionesActividadService.saveIA(Mockito.any(), Mockito.anyInt())).thenReturn(b);
            result = imputacionesActividadController.saveIA(imputaciones, 0);
        } catch (IntranetException e) {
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

        try {
            Mockito.when(imputacionesActividadService.saveIALargoPlazo(Mockito.any())).thenReturn(a);
            Mockito.when(imputacionesActividadService.saveIALargoPlazo(Mockito.any())).thenReturn(b);
            result = imputacionesActividadController.saveIALargoPlazo(imputacionLargoPlazo);
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEstadosImputacionesEmpleados() {
        MockSecurityTest.mockSecurity();
        List<ConsultaEstadoDTO> consultaEstadoDTOS = new ArrayList<>();
        consultaEstadoDTOS.add(new ConsultaEstadoDTO());
        ResponseEntity<List<ConsultaEstadoDTO>> result = null;

        List<Integer> data = Arrays.asList(0, 1, 2, 3);

        Mockito.when(imputacionesActividadService.getEstadosImputacionesEmpleados(Mockito.any(), Mockito.any(), Mockito.anyInt(), Mockito.any())).thenReturn(consultaEstadoDTOS);

        try {
            result = imputacionesActividadController.getEstadosImputacionesEmpleados(fechaInicio, fechaFin, 0, data);
        } catch (Exception e) {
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

        List<Integer> data = Arrays.asList(0, 1, 2, 3);


        try {
            Mockito.when(empleadosService.getAllEmpleadoPorManager(Mockito.any())).thenReturn(empleadosPorManager);
            Mockito.when(imputacionesActividadService.getEstadosImputacionesEmpleados(Mockito.any(), Mockito.any(), Mockito.anyInt(), Mockito.any())).thenReturn(consultaEstadoDTOS);
            result = imputacionesActividadController.getEstadosImputacionesManager(fechaInicio, fechaFin, 0, data);
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEstadosImputacionesRt() {
        MockSecurityTest.mockSecurity();
        List<ConsultaEstadoDTO> consultaEstadoDTOS = new ArrayList<>();
        consultaEstadoDTOS.add(new ConsultaEstadoDTO());
        List<EmEmpleados> empleadosPorRt = new ArrayList<>();
        empleadosPorRt.add(new EmEmpleados());
        ResponseEntity<List<ConsultaEstadoDTO>> result = null;

        List<Integer> data = Arrays.asList(0, 1, 2, 3);

        try {
            Mockito.when(empleadosService.getAllEmpleadoPorRt(Mockito.any())).thenReturn(empleadosPorRt);
            Mockito.when(imputacionesActividadService.getEstadosImputacionesEmpleados(Mockito.any(), Mockito.any(), Mockito.anyInt(), Mockito.any())).thenReturn(consultaEstadoDTOS);
            result = imputacionesActividadController.getEstadosImputacionesRt(fechaInicio, fechaFin, 0, data);
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testGetInformeProductividad() {
        MockSecurityTest.mockSecurity();
        List<InformesProductividadDTO> informesProductividadDTOS = new ArrayList<>();
        informesProductividadDTOS.add(new InformesProductividadDTO());
        ResponseEntity<List<InformesProductividadDTO>> result = null;

        try {
            Mockito.when(imputacionesActividadService.getProductivityReportOnDateRange(
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.anyList(),
                    Mockito.anyList(),
                    Mockito.anyList(),
                    Mockito.anyBoolean(),
                    Mockito.anyList())).thenReturn(informesProductividadDTOS);

            result = imputacionesActividadController.getInformeProductividad(
                    fechaInicio,
                    fechaFin,
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    true,
                    new ArrayList<>()
                    );
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }


    @Test
    public void testExportInformesProductividad() {
        MockSecurityTest.mockSecurity();
        ModelAndView result = new ModelAndView();
        result.setStatus(HttpStatus.OK);
        List<InformesProductividadDTO> informesProductividadDTOS = new ArrayList<>();
        informesProductividadDTOS.add(new InformesProductividadDTO());
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);


        try {
            Mockito.when(imputacionesActividadService.getProductivityReportOnDateRange(Mockito.any(), Mockito.any(), Mockito.anyList(), Mockito.anyList(), Mockito.anyList(), Mockito.anyBoolean(), Mockito.anyList())).thenReturn(informesProductividadDTOS);
            Mockito.when(imputacionesActividadService.exportInformesProductividad(
                    Mockito.anyList(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.anyBoolean(),
                    Mockito.any()
            )).thenReturn(result);

            result = imputacionesActividadController.exportInformesProductividad(
                    fechaInicio,
                    fechaFin,
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    true
                    , new ArrayList<>()
                    , response);

        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatus());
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

        Mockito.when(imputacionesActividadService.getEstadosImputacionesEmpleados(Mockito.any(Date.class), Mockito.any(Date.class), Mockito.anyInt(), Mockito.anyList())).thenReturn(consultaEstadoList);


        try {
            Mockito.when(imputacionesActividadService.exportConsultaEstado(Mockito.anyList(), Mockito.any(Date.class), Mockito.any(Date.class), Mockito.anyList(), Mockito.anyList(), Mockito.anyString(), Mockito.any(HttpServletResponse.class)

            )).thenReturn(result);

            result = imputacionesActividadController.exportConsultaEstado(new ArrayList<>(), new ArrayList<>(), fechaInicio, fechaFin, 0, StringUtils.EMPTY, Mockito.mock(HttpServletResponse.class));
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatus());

    }

    @Test
    public void testGetActivityAllocationRequestQuery() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Map<String, List<ImputacionesProyectoDTO>>> response;
        Map<String, List<ImputacionesProyectoDTO>> imputacionesProyectoDTO = new HashMap<>();

        try {
            Mockito.when(imputacionesActividadService.getActivityAllocationRequestQuery(Mockito.anyString(), Mockito.anyList(), Mockito.any(Date.class), Mockito.any(Date.class), Mockito.anyList(), Mockito.anyList(), Mockito.anyList(), Mockito.anyList())).thenReturn(imputacionesProyectoDTO);

            response = imputacionesActividadController.getActivityAllocationRequestQuery(StringUtils.EMPTY, new ArrayList<>(), fechaInicio, fechaFin, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());

        } catch (IntranetException e) {
            Assert.fail();
        }
    }

    @Test
    public void testGetConsultaIAsExcel() {
        MockSecurityTest.mockSecurity();
        ModelAndView response = new ModelAndView();
        response.setStatus(HttpStatus.OK);
        try {
            Mockito.when(imputacionesActividadService.getConsultaExcel(
                    Mockito.anyString(),
                    Mockito.anyList(),
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.anyList(),
                    Mockito.anyList(),
                    Mockito.anyList(),
                    Mockito.anyList(),
                    Mockito.anyList(),
                    Mockito.any(HttpServletResponse.class),
                    Mockito.anyString())).thenReturn(response);

            response = imputacionesActividadController.getConsultaIAsExcel(
                    StringUtils.EMPTY,
                    new ArrayList<>(),
                    fechaInicio,
                    fechaFin,
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    Mockito.mock(HttpServletResponse.class));

            Assert.assertEquals(HttpStatus.OK, response.getStatus());
        } catch (IntranetException e) {
            Assert.fail();
        }
    }

    @Test
    public void testGetConsultaIAsEstadoValidacionesExcel() {
        MockSecurityTest.mockSecurity();
        ModelAndView excel = new ModelAndView();
        ModelAndView response;

        try {
            Mockito.when(imputacionesActividadService.getStatusValidationsExcel(Mockito.any(Date.class), Mockito.any(Date.class), Mockito.anyList(), Mockito.anyList(), Mockito.any(), Mockito.any())).thenReturn(excel);

            response = imputacionesActividadController.getConsultaIAsEstadoValidacionesExcel(fechaInicio, fechaFin, new ArrayList<>(), new ArrayList<>(), Mockito.mock(HttpServletResponse.class));

            Assert.assertNotNull(response);
        } catch (IntranetException e) {
            Assert.fail();
        }

    }

    @Test
    public void testGetEstados() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtEstadosImputaciones>> response = null;
        List<CtEstadosImputaciones> estadosImputaciones = new ArrayList<>();
        CtEstadosImputaciones ctEstadosImputaciones = new CtEstadosImputaciones();
        ctEstadosImputaciones.setIdEstadoImputacion(0);
        estadosImputaciones.add(ctEstadosImputaciones);

        Mockito.when(ctEstadosImputacionesService.getAll()).thenReturn(estadosImputaciones);

        try {
            response = imputacionesActividadController.getEstados();
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetIaEstados() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<IAsPasadasDTO>> response;

        List<IAsPasadasDTO> iAsPasadasDTOList = new ArrayList<>();
        IAsPasadasDTO iAsPasadasDTO = new IAsPasadasDTO();
        iAsPasadasDTO.setIdCiaEmpleado(0);
        iAsPasadasDTO.setIdEstadoImputacion(0);
        iAsPasadasDTOList.add(iAsPasadasDTO);


        try {
            Mockito.when(iaPeriodoImputacionesService.getData(Mockito.anyInt(), Mockito.any(Date.class), Mockito.any(Date.class), Mockito.anyList())).thenReturn(iAsPasadasDTOList);

            response = imputacionesActividadController.getIaEstados(0, fechaInicio, fechaFin, new ArrayList<>());

            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }

    }

    @Test
    public void testGetAllIaEstados() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<IaPeriodoImputaciones>> response;
        List<IaPeriodoImputaciones> iaPeriodoImputacionesList = new ArrayList<>();
        IaPeriodoImputaciones iaPeriodoImputaciones = new IaPeriodoImputaciones();
        iaPeriodoImputacionesList.add(iaPeriodoImputaciones);

        try {
            Mockito.when(iaPeriodoImputacionesService.getDataWithOutDates(Mockito.any(), Mockito.any())).thenReturn(iaPeriodoImputacionesList);
            response = imputacionesActividadController.getAllIaEstados(new ArrayList<>());

            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }

    }

    @Test
    public void testGetSatusManagers() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EstadoValidacionManagerDTO>> response;
        List<EstadoValidacionManagerDTO> estadoRentabilidadDTOList = new ArrayList<>();
        estadoRentabilidadDTOList.add(new EstadoValidacionManagerDTO());

        java.util.Date date1 = new java.util.Date();
        java.util.Date date2 = new java.util.Date();

        java.sql.Date fecha1 = new java.sql.Date(date1.getTime());
        java.sql.Date fecha2 = new java.sql.Date(date2.getTime());
        try {
            Mockito.when(imputacionesActividadService.getValidationsManagers(
                    Mockito.any(),
                    Mockito.any(),
                    Mockito.anyList()
            )).thenReturn(estadoRentabilidadDTOList);
            response=imputacionesActividadController.getSatusManagers(fecha1,fecha2,new ArrayList<>());
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }
    }

    @Test
    public void testGetFechasManagers() {
        MockSecurityTest.mockSecurity();
        LinkedHashSet<String> fechas = new LinkedHashSet<>();

        Mockito.when(imputacionesActividadService.getPeriodosValidaciones(Mockito.any(), Mockito.any())).thenReturn(fechas);

        ResponseEntity<LinkedHashSet<String>> response = imputacionesActividadController.getFechasManagers(fechaInicio, fechaFin);
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetSatusRT() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EstadoValidacionRTDTO>> response;
        List<EstadoValidacionRTDTO> ias = new ArrayList<>();

        try {
            Mockito.when(imputacionesActividadService.getValidationsRT(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(ias);

            response = imputacionesActividadController.getSatusRT(fechaInicio, fechaFin, new ArrayList<>());

            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }


    }

    @Test
    public void testAllIAsEmployeesStateAdmin() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ImputacionesProyectoDTO>> response = null;
        List<ImputacionesProyectoDTO> ias = new ArrayList<>();

        try {
            Mockito.when(iaPeriodoImputacionesService.getIaAdmin(fechaInicio, fechaFin, new ArrayList<>())).thenReturn(ias);
            response = imputacionesActividadController.allIAsEmployeesStateAdmin(fechaInicio, fechaFin, new ArrayList<>());
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    /*
    @Test
    public void testGetAllIAsFromPastManager() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Map<Integer, Map<Integer, Map<String, List<ValidacionIAsHorasDTO>>>>> response;
        Map<Integer, Map<Integer, Map<String, List<ValidacionIAsHorasDTO>>>> result = new HashMap<>();


        try {
            Mockito.when(iaPeriodoImputacionesService.getImputacionesPendientesValidar(Mockito.any(), Mockito.any())).thenReturn(result);

            response = imputacionesActividadController.getAllIAsFromPastManager(0, StringUtils.EMPTY);

            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());

        } catch (IntranetException e) {
            Assert.fail();
        }

    }

     */

    @Test
    public void testGetImputationOtherProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>>> response;
        Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> result = new HashMap<>();

        try {
            Mockito.when(iaPeriodoImputacionesService.getImputationOtherProjectsInfo(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(result);


            response = imputacionesActividadController.getImputationOtherProjects(fechaInicio, fechaFin, StringUtils.EMPTY);

            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }


    }

    @Test
    public void testGetAllIAsForValidationByWeek() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>>> response;
        Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> result = new HashMap<>();

        try {
            Mockito.when(iaPeriodoImputacionesService.getImputacionesByPeriodAndState(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(result);

            response = imputacionesActividadController.getAllIAsForValidationByWeek(fechaInicio, fechaFin, 0, StringUtils.EMPTY);

            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }

    }

    @Test
    public void testValidateIA() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<HttpStatus> response;

        try {
            Mockito.doNothing().when(iaPeriodoImputacionesService).validateIAByIdImputacionProyecto(Mockito.anyList(), Mockito.anyBoolean(), Mockito.anyString());
            response = imputacionesActividadController.validateIA(new ArrayList<>(), true, StringUtils.EMPTY);
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }
    }

    @Test
    public void testValidateAllIAs(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<HttpStatus> response;

        try {
            Mockito.doNothing().when(iaPeriodoImputacionesService).validateIAByIdImputacionProyecto(Mockito.anyList(), Mockito.anyBoolean(), Mockito.anyString());
            response = imputacionesActividadController.validateAllIAs(new ArrayList<>());
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }
    }

    @Test
    public void testGetEmpleadosSinImputacion() {
        MockSecurityTest.mockSecurity();
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(new EmEmpleados());

        Mockito.when(iaImputacionesHorasService.getEmpleadosSinImputacion(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(empleadosList);

        ResponseEntity<List<EmEmpleados>> response = imputacionesActividadController.getEmpleadosSinImputacion(0, StringUtils.EMPTY, StringUtils.EMPTY);
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testEnviarEmailRecordatorio() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<HttpStatus> response;
        Optional<EmEmpleados> empleados=Optional.of(new EmEmpleados());
        PrProyectos proyectos=new PrProyectos();
        try{
            Mockito.when(empleadosRepository.findByIdCiaEmpleado(Mockito.anyInt())).thenReturn(empleados);
            Mockito.when(proyectoRepository.findProyectoById(Mockito.anyInt())).thenReturn(proyectos);
            Mockito.doNothing().when(emailService).emailRecordatorioRellenarIA(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyString(),Mockito.anyString());
            response=imputacionesActividadController.enviarEmailRecordatorio(0,0, StringUtils.EMPTY, StringUtils.EMPTY);
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        }  catch (Exception e){
            Assert.fail();
        }
    }

    @Test
    public void testEnviarEmailAvisoRechazo() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<HttpStatus> response;
        Optional<EmEmpleados> empleados=Optional.of(new EmEmpleados());
        PrProyectos proyectos=new PrProyectos();
        try{
            Mockito.when(empleadosRepository.findByIdCiaEmpleado(Mockito.anyInt())).thenReturn(empleados);
            Mockito.when(proyectoRepository.findProyectoById(Mockito.anyInt())).thenReturn(proyectos);
            Mockito.doNothing().when(emailService).emailAvisoRechazoIA(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyString(),Mockito.anyString(),Mockito.anyString());
            response=imputacionesActividadController.enviarEmailAvisoRechazo(0,0,StringUtils.EMPTY,StringUtils.EMPTY,StringUtils.EMPTY);
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        }catch (Exception e){
            Assert.fail();
        }

    }



    @Test
    public void testEnviarEmailAvisoIARechazadaEditada() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<HttpStatus> response;
        Optional<EmEmpleados> empleados=Optional.of(new EmEmpleados());
        PrProyectos proyectos=new PrProyectos();
        try{
            Mockito.doNothing().when(emailService).emailAvisoManagerRtIARechazadaEditada(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyString(),Mockito.anyString());
            Mockito.when(empleadosRepository.findByIdCiaEmpleado(Mockito.anyInt())).thenReturn(empleados);
            Mockito.when(proyectoRepository.findProyectoById(Mockito.anyInt())).thenReturn(proyectos);
            response=imputacionesActividadController.enviarEmailAvisoIARechazadaEditada(0,new ArrayList<>(),StringUtils.EMPTY,StringUtils.EMPTY);
            Assert.assertEquals(HttpStatus.OK,response.getStatusCode());
        } catch (Exception e){
            Assert.fail();
        }
    }
}