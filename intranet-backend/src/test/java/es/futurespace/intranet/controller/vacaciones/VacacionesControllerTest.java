package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.dto.vacaciones.RespuestaValidacionSolicitudesDTO;
import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesConflictoDTO;
import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesDTO;
import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesGroupByEmpleadoDTO;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.vacaciones.VacacionesService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import javax.mail.MessagingException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class VacacionesControllerTest{

    @InjectMocks
    VacacionesController vacacionesController;

    @Mock
    VacacionesService vacacionesService;

    @Mock
    CalendarioService calendarioService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    @Ignore
    public void testGetVacationCalendar() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<Pair<Date, String>>> response = null;
        List<Pair<Date, String>> result = new ArrayList<>();
        List<CaCalendarios> calendariosList = new ArrayList<>();
        CaCalendariosVacaciones datosVacaciones = new CaCalendariosVacaciones();

        try {
            Mockito.when(calendarioService.getCalendarByIdOfficeAndYear(Mockito.any(), Mockito.any()))
                    .thenReturn(calendariosList);

            Mockito.when(calendarioService.getVacationDataByIdOfficeAndYear(Mockito.any(), Mockito.any()))
                    .thenReturn(datosVacaciones);

            response =  vacacionesController.getVacationCalendar(2022, 0);

        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());


    }

    @Ignore
    @Test
    public void testGetVacationRequests() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesDTO>> response = null;
        ValidacionesVacacionesDTO validacionesVacacionesDTO = new ValidacionesVacacionesDTO();
        List<ValidacionesVacacionesDTO> validacionesVacacionesDTOS = Arrays.asList(validacionesVacacionesDTO);
        try {
            //Falta mockear el servicio

            response = vacacionesController.getVacationRequests(0);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @Ignore
    public void testCreateVacationRequests() {
        MockSecurityTest.mockSecurity();

        List<Date> diasSolicitados = new ArrayList<>();

        ResponseEntity<List<VcPeriodosVacaciones>> response = null;
        List<VcPeriodosVacaciones> vacacionesList = new ArrayList<>();

        try {
            Mockito.when(vacacionesService.saveUserVacationPeriods(Mockito.any(), Mockito.any()))
                    .thenReturn(vacacionesList);
            response = vacacionesController.createVacationRequests(diasSolicitados, 0);
        } catch (IntranetException e) {
            Assert.fail();
        } catch (MessagingException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());

    }

    @Test
    @Ignore
    public void testCancelVacationRequest() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<VcPeriodosVacaciones> response = null;
        VcSolicitudesVacaciones vacacionesList = new VcSolicitudesVacaciones();

        try {
            Mockito.when(vacacionesService.cancelVacationRequest(Mockito.any(), Mockito.any()))
                    .thenReturn(vacacionesList);
            response = vacacionesController.cancelVacationRequest(1, 0);
        } catch (IntranetException e) {
            Assert.fail();
        } catch (MessagingException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetVacationValidationRT() {

        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> response = null;
        List<ValidacionesVacacionesGroupByEmpleadoDTO> result = null;
        Mockito.when(vacacionesService.getSolicitudesVacacionesPendienteValidarPL(Mockito.any()))
                .thenReturn(result);
        response = vacacionesController.getVacationValidationRT();

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetSolicitudesTeamWork() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> response = null;
        List<ValidacionesVacacionesGroupByEmpleadoDTO> validacionesVacacionesGroupByEmpleadoDTOS = new ArrayList<>();

        Mockito.when(vacacionesService.getSolicitudesTeamWork())
                .thenReturn(validacionesVacacionesGroupByEmpleadoDTOS);

        response = vacacionesController.getSolicitudesTeamWork();

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @Ignore
    public void testGetOverlaps() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesConflictoDTO>> response = null;
        List<ValidacionesVacacionesConflictoDTO> validacionesVacacionesConflictoDTOS = new ArrayList<>();

        //Mockear servicio

        response = vacacionesController.getOverlaps(0);
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());


    }

    @Test
    @Ignore
    public void testGetSolicitudesVacacionesPendienteValidarPLManager() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesDTO>> response = null;
        List<ValidacionesVacacionesDTO>validacionesVacacionesDTOS =  new ArrayList<>();


        Mockito.when(vacacionesService.getSolicitudesVacacionesPendienteValidarRRHH()).thenReturn(validacionesVacacionesDTOS);
        response = vacacionesController.getSolicitudesVacacionesPendienteValidarRRHH();

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetSolicitudesVacacionesPendienteValidarRRHH() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<ValidacionesVacacionesDTO>> response = null;
        List<ValidacionesVacacionesDTO> validacionesVacacionesDTO = new ArrayList<>();


        Mockito.when(vacacionesService.getSolicitudesVacacionesPendienteValidarRRHH())
                .thenReturn(validacionesVacacionesDTO);

        response = vacacionesController.getSolicitudesVacacionesPendienteValidarRRHH();

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @Ignore
    public void testGetSolicitudesVacacionesPendienteValidarManager() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Integer> response = null;
        Integer respone = 1;
        List<ValidacionesVacacionesDTO> validacionesVacacionesDTO = new ArrayList<>();
        RespuestaValidacionSolicitudesDTO respuestaValidacionSolicitudesDTO = new RespuestaValidacionSolicitudesDTO();

        try {
            Mockito.when(vacacionesService.checkResponseValidationSolicitudByPL(Mockito.any(),
                            Mockito.any(),
                            Mockito.any()))
                    .thenReturn(respone);

            response = vacacionesController.putRespuestaSolicitudesVacacionesPL(new RespuestaValidacionSolicitudesDTO());
        } catch (IntranetException e) {
            Assert.fail();
        } catch (MessagingException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    public void testPutRespuestaSolicitudesVacacionesPL() {
    }

    public void testPutRespuestaSolicitudesVacacionesPendienteValidarManager() {
    }

    public void testGetSolicitudVacacionesByIdEstadoSolicitud() {
    }

    public void testUpdateValidationDTOByRRHH() {
    }

    public void testGetVacationRequestQuery() {
    }

    public void testGetPastVacationDays() {
    }

    public void testGetConsultaExcel() {
    }

    public void testGetConsultaDiasVacacionesPasadasExcel() {
    }
}