package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.dto.vacaciones.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.vacaciones.VacacionesService;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class VacacionesControllerTest {

    @InjectMocks
    VacacionesController vacacionesController;

    @Mock
    VacacionesService vacacionesService;

    @Mock
    CalendarioService calendarioService;
    @Mock
    EmpleadosService empleadosService;

    @Test
    public void testGetVacationCalendar() {

        ResponseEntity<List<Pair<Date, String>>> response = null;
        CaCalendarios calendarios = new CaCalendarios();
        List<CaCalendarios> calendariosList = new ArrayList<>();
        calendariosList.add(calendarios);

        CaCalendariosVacaciones datosVacaciones = new CaCalendariosVacaciones();
        datosVacaciones.setFechaCaducidad(new Date(System.currentTimeMillis()));

        EmEmpleados empleado = new EmEmpleados();
        empleado.setNombre("Nombre");
        empleado.setPrimerApellido("Apellido");
        empleado.setSegundoApellido("SegundoApellido");
        empleado.setIdOficina(1);


        try {
            Mockito.when(empleadosService.findEmpleadoByIdCia(Mockito.anyInt())).thenReturn(empleado);
            Mockito.when(calendarioService.getCalendarByIdOfficeAndYear(Mockito.anyInt(), Mockito.anyInt()))
                    .thenReturn(calendariosList);

            Mockito.when(calendarioService.getVacationDataByIdOfficeAndYear(Mockito.anyInt(), Mockito.anyInt()))
                    .thenReturn(datosVacaciones);

            response = vacacionesController.getVacationCalendar(0, 0,0);

        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }


    @Test
    public void testGetVacationRequests() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesDTO>> response = null;
        ValidacionesVacacionesDTO validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
        List<ValidacionesVacacionesDTO> validacionesVacacionesDTOS = Arrays.asList(validacionesVacacionesDTO);
        try {
            Mockito.when(empleadosService.findEmpleadoByIdCia(Mockito.anyInt())).thenReturn(new EmEmpleados());
            Mockito.when(vacacionesService.getUserVacationPeriods(Mockito.any()))
                    .thenReturn(validacionesVacacionesDTOS);

            response = vacacionesController.getVacationRequests(0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetVacationRequestsEstado(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesDTO>> response = null;
        ValidacionesVacacionesDTO validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
        List<ValidacionesVacacionesDTO> validacionesVacacionesDTOS=Arrays.asList(validacionesVacacionesDTO);
        try{
            Mockito.when(empleadosService.findEmpleadoByIdCia(Mockito.anyInt())).thenReturn(new EmEmpleados());
            Mockito.when(vacacionesService.getUserVacationPeriodsEstado(Mockito.anyInt(),Mockito.anyInt())).thenReturn(validacionesVacacionesDTOS);
            response=vacacionesController.getVacationRequestsEstado(0,15,0);
        } catch (IntranetException e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK,response.getStatusCode());
    }

    @Test
    public void testCreateVacationRequests() {
        MockSecurityTest.mockSecurity();

        List<Date> diasSolicitados = new ArrayList<>();

        ResponseEntity<List<VcPeriodosVacaciones>> response = null;
        List<VcPeriodosVacaciones> vacacionesList = new ArrayList<>();

        try {
            Mockito.when(vacacionesService.saveUserVacationPeriods(Mockito.any(), Mockito.any(),Mockito.any()))
                    .thenReturn((List<VcPeriodosVacaciones>) vacacionesList);
            response = vacacionesController.createVacationRequests(diasSolicitados, 3017,"vista",0);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (MessagingException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());

    }

    @Test
    public void testCancelVacationRequestIf() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<VcPeriodosVacaciones> response = null;
        VcSolicitudesVacaciones vacacionesList = new VcSolicitudesVacaciones();

        try {
            Mockito.when(vacacionesService.cancelVacationRequest(Mockito.any(), Mockito.any()))
                    .thenReturn(vacacionesList);
            response = vacacionesController.cancelVacationRequest(1, -1,0);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    @Test
    public void testCancelVacationRequestElse() {
        ResponseEntity<VcPeriodosVacaciones> response = null;
        VcSolicitudesVacaciones vacacionesList = new VcSolicitudesVacaciones();

        try {
            Mockito.when(empleadosService.findEmpleadoByIdCia(Mockito.anyInt())).thenReturn(new EmEmpleados());
            Mockito.when(vacacionesService.cancelVacationRequest(Mockito.any(), Mockito.any()))
                    .thenReturn(vacacionesList);
            response = vacacionesController.cancelVacationRequest(1, 0,0);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (MessagingException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetVacationValidationRT() {

        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> response;
        List<ValidacionesVacacionesGroupByEmpleadoDTO> result = null;
       try {
           Mockito.when(vacacionesService.getSolicitudesVacacionesPendienteValidarPL(Mockito.any()))
                   .thenReturn(result);
           response = vacacionesController.getVacationValidationRT(0);
           Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());

       }catch (IntranetException e){
           Assertions.fail();
       }

    }

    @Test
    public void testGetSolicitudesTeamWork() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> response;
        List<ValidacionesVacacionesGroupByEmpleadoDTO> validacionesVacacionesGroupByEmpleadoDTOS = new ArrayList<>();

        try {
            Mockito.when(vacacionesService.getSolicitudesTeamWork())
                    .thenReturn(validacionesVacacionesGroupByEmpleadoDTOS);

            response = vacacionesController.getSolicitudesTeamWork(0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        }catch (IntranetException e){
            Assertions.fail();
        }
    }

    @Test
    public void testGetOverlaps() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesConflictoDTO>> response;
        List<ValidacionesVacacionesConflictoDTO> validacionesVacacionesConflictoDTOS = new ArrayList<>();

        //Mockear servicio
        try {
            Mockito.when(vacacionesService.findConflictos(Mockito.any()))
                    .thenReturn(validacionesVacacionesConflictoDTOS);
            response = vacacionesController.getOverlaps(0,0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        }catch (IntranetException e){
            Assertions.fail();
        }
    }

    @Test
    public void testGetSolicitudesVacacionesPendienteValidarPLManager() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesDTO>> response;
        List<ValidacionesVacacionesDTO> validacionesVacacionesDTOS = new ArrayList<>();

        try {

            Mockito.when(vacacionesService.getSolicitudesVacacionesPendienteValidarRRHH()).thenReturn(validacionesVacacionesDTOS);
            response = vacacionesController.getSolicitudesVacacionesPendienteValidarRRHH(0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        }catch (IntranetException e){
            Assertions.fail();
        }
    }

    @Test
    public void testGetSolicitudesVacacionesPendienteValidarRRHH() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesDTO>> response;
        List<ValidacionesVacacionesDTO> validacionesVacacionesDTO = new ArrayList<>();

        try {

            Mockito.when(vacacionesService.getSolicitudesVacacionesPendienteValidarRRHH())
                    .thenReturn(validacionesVacacionesDTO);
            response = vacacionesController.getSolicitudesVacacionesPendienteValidarRRHH(0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        }catch (IntranetException e){
            Assertions.fail();
        }
    }

    @Test
    public void testGetSolicitudesVacacionesPendienteValidarManager() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> response = null;
        List<ValidacionesVacacionesGroupByEmpleadoDTO> validacionesVacacionesDTO = new ArrayList<>();

        try {
            Mockito.when(vacacionesService.getSolicitudesVacacionesPendienteValidarByManager()).thenReturn(validacionesVacacionesDTO);

            response = vacacionesController.getSolicitudesVacacionesPendienteValidarManager(0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testPutRespuestaSolicitudesVacacionesPL() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Integer> response = null;
        Integer result = Integer.valueOf(1);
        RespuestaValidacionSolicitudesDTO respuestaValidacionSolicitudesDTO = new RespuestaValidacionSolicitudesDTO();
        respuestaValidacionSolicitudesDTO.setIdSolicitud(0);
        respuestaValidacionSolicitudesDTO.setComentario(StringUtils.EMPTY);
        respuestaValidacionSolicitudesDTO.setIsValidada(true);

        try {
            Mockito.when(vacacionesService.checkResponseValidationSolicitudByPL(
                    Mockito.anyInt(), Mockito.anyBoolean(), Mockito.anyString()
            )).thenReturn(result);

            response = vacacionesController.putRespuestaSolicitudesVacacionesPL(respuestaValidacionSolicitudesDTO,0);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (MessagingException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testPutRespuestaSolicitudesVacacionesPendienteValidarManager() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<String> response;
        RespuestaValidacionSolicitudesDTO respuestaValidacionSolicitudesDTO = new RespuestaValidacionSolicitudesDTO();
        respuestaValidacionSolicitudesDTO.setIdSolicitud(0);
        respuestaValidacionSolicitudesDTO.setComentario(StringUtils.EMPTY);
        respuestaValidacionSolicitudesDTO.setIsValidada(true);

        try {
            Mockito.doNothing().when(vacacionesService).checkResponseValidationSolicitudByManager(
                    Mockito.anyInt(),
                    Mockito.anyBoolean(),
                    Mockito.anyString()
            );
            response = vacacionesController.putRespuestaSolicitudesVacacionesPendienteValidarManager(
                    respuestaValidacionSolicitudesDTO,0
            );
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }

    @Test
    public void testGetSolicitudVacacionesByIdEstadoSolicitud() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesDTO>> response;
        ValidacionesVacacionesDTO validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
        SolicitudesVacacionesDTO solicitudesVacacionesDTO = new SolicitudesVacacionesDTO();
        solicitudesVacacionesDTO.setIdSolicitudVacaciones(0);
        validacionesVacacionesDTO.setSolicitudesVacaciones(solicitudesVacacionesDTO);
        List<ValidacionesVacacionesDTO> solicitudesVacaciones = Arrays.asList(validacionesVacacionesDTO);

        try {
            Mockito.when(vacacionesService.findByIdEstadoVacaciones(Mockito.any()))
                    .thenReturn(solicitudesVacaciones);

            response = vacacionesController.getSolicitudVacacionesByIdEstadoSolicitud(0,0);
            Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
            Assertions.assertTrue(!response.getBody().isEmpty());
        }catch (IntranetException e){
            Assertions.fail();
        }

    }

    @Test
    public void testUpdateValidationDTOByRRHH() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<ValidacionesVacacionesDTO> response = null;
        ValidacionesVacacionesDTO validacionesVacacionesDTO = new ValidacionesVacacionesDTO();

        try {
            try {
                Mockito.when(vacacionesService.updateValidationDTOByRRHH(Mockito.any()))
                        .thenReturn(validacionesVacacionesDTO);
            } catch (MessagingException e) {
                Assertions.fail();
            }
            response = vacacionesController.updateValidationDTOByRRHH(0, validacionesVacacionesDTO,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertNotNull(response.getBody());
    }

    @Test
    public void testGetVacationRequestQuery() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>>> response = null;
        VacacionesEmpleadoDTO vacacionesEmpleadoDTO = new VacacionesEmpleadoDTO();
        List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = new ArrayList<>();
        java.util.Date fechaInicio = new java.util.Date();
        java.util.Date fechaFin = new java.util.Date();

        Date fechaInicioSQL = new Date(fechaInicio.getTime());
        Date fechaFinSQL = new Date(fechaFin.getTime());

        try {
            Mockito.when(vacacionesService.getVacationRequestQuery(Mockito.any(), Mockito.any(),
                            Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(result);


            response = vacacionesController.getVacationRequestQuery(
                    StringUtils.EMPTY,
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    fechaInicioSQL,
                    fechaFinSQL,
                    StringUtils.EMPTY,
                    0
            );
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertNotNull(response.getBody());
    }

    @Test
    public void testGetPastVacationDays() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<VacacionesPasadasDTO>> response = null;
        List<VacacionesPasadasDTO> result = new ArrayList<>();
        List<Integer> idEmpleadosList = Arrays.asList(0, 1, 2);
        List<Integer> idRTsList = Arrays.asList(1, 2);

        try {
            Mockito.when(vacacionesService.getPastVacationDays(Mockito.any(), Mockito.any())).thenReturn(result);
            response = vacacionesController.getPastVacationDays(0, idEmpleadosList, idRTsList,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertNotNull(response.getBody());
    }

    @Test
    public void testGetConsultaExcel() {
        MockSecurityTest.mockSecurity();
        ModelAndView result = new ModelAndView();
        ModelAndView response = new ModelAndView();
        List<Integer> idEmpleadosList = new ArrayList<>();
        List<Integer> idProyectos = new ArrayList<>();
        List<Integer> idManagerList = new ArrayList<>();
        List<String> proyectos = new ArrayList<>();
        HttpServletResponse responseHttp = Mockito.mock(HttpServletResponse.class);

        java.util.Date fechaInicio = new java.util.Date();
        java.util.Date fechaFin = new java.util.Date();

        Date fechaInicioSQL = new Date(fechaInicio.getTime());
        Date fechaFinSQL = new Date(fechaFin.getTime());

        try {
            Mockito.when(vacacionesService.getConsultaExcel(Mockito.any(),
                            Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),
                            Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(result);
            response = vacacionesController.getConsultaExcel(StringUtils.EMPTY,
                    idEmpleadosList, idProyectos, idManagerList, fechaInicioSQL, fechaFinSQL,
                    StringUtils.EMPTY, proyectos, responseHttp,0
            );
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(response);
    }

    @Test
    public void testGetConsultaDiasVacacionesPasadasExcel() {
        MockSecurityTest.mockSecurity();
        HttpServletResponse responseHttp = Mockito.mock(HttpServletResponse.class);

        List<Integer> idEmpleadosList = new ArrayList<>();
        List<Integer> idRTsList = new ArrayList<>();

        ModelAndView result = new ModelAndView();
        ModelAndView response = new ModelAndView();

        try {
            Mockito.when(vacacionesService.getConsultaDiasVacacionesPasadasExcel(Mockito.any(),
                            Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(result);
            response = vacacionesController.getConsultaDiasVacacionesPasadasExcel(0,
                    idEmpleadosList, idRTsList, responseHttp,0);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(response);
    }
}