package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioServiceImpl;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosServiceImpl;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.mail.MailSender;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.test.util.ReflectionTestUtils;

import javax.mail.MessagingException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_MANAGER;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({VacacionesServiceImpl.class, SecurityUtils.class, EmEmpleados.class, AuthoritiesConstants.class, LocalDate.class})
public class VacacionesServiceImplTest {

    private static final Integer IDCIA_USUARIO_TEST = 0;


    @Mock
    Environment env;
    @Mock
    @Qualifier("smtpMailSender")
    private MailSender mailSender;

    @Mock
    private PeriodosVacacionesRepository periodosVacacionesRepository;

    @Mock
    private SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository;

    @Mock
    private SolicitudesVacacionesRepository solicitudesVacacionesRepository;

    @Mock
    private EquiposTrabajoService equiposTrabajoService;

    @Mock
    private EmpleadosServiceImpl empleadosService;

    @Mock
    private CalendarioServiceImpl calendarioService;

    @InjectMocks
    private VacacionesServiceImpl vacacionesService;

    // K -> numero de semana (0-5); V -> lista de dias LocalDate dentro de la semana (0-7)
    // Es una matriz que genera un pseudo calendario de pruebas para simplificar los test
    // permite reemplazar las fechas por coordenadas x y en el calendario, para que asi los test funcionen
    // en cualquier época
    private final Map<Integer,List<LocalDate>> semanasDiasMap = new HashMap<>();

    private final CaCalendariosVacaciones calendarioVacaciones = new CaCalendariosVacaciones();
    private EmEmpleados empleadoTest;
    private EmEmpleados managerTest;
    private List<VcSolicitudesVacaciones> solicitudesVacacionesList;
    private List<VcPeriodosVacaciones> periodosVacacionesList;
    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SecurityUtils.class);

        initTestCalendar();
        initTestEmployee();
        initSolicitudesYPeriodos();

        PowerMockito.stub(PowerMockito.method(LocalDate.class,"now")).toReturn(semanasDiasMap.get(2).get(2));

        ReflectionTestUtils.setField(vacacionesService, "mailSender", mailSender);
        ReflectionTestUtils.setField(vacacionesService, "env", env);
        ReflectionTestUtils.setField(vacacionesService, "empleadosService", empleadosService);
        ReflectionTestUtils.setField(vacacionesService, "equiposTrabajoService", equiposTrabajoService);
        ReflectionTestUtils.setField(vacacionesService, "calendarioService", calendarioService);
        ReflectionTestUtils.setField(vacacionesService, "periodosVacacionesRepository", periodosVacacionesRepository);
        ReflectionTestUtils.setField(vacacionesService, "solicitudesVacacionesProyectoRepository",
                solicitudesVacacionesProyectoRepository);
        ReflectionTestUtils.setField(vacacionesService, "solicitudesVacacionesRepository",
                solicitudesVacacionesRepository);

        try {
            PowerMockito.doNothing().when(mailSender).send(any(), (String) any(),any(),any());
            when(env.getProperty(any())).thenReturn("ENV");
            when(SecurityUtils.getCurrentUserUidCia()).thenReturn(IDCIA_USUARIO_TEST);
            when(SecurityUtils.getCurrentUserLogin()).thenReturn(this.getClass().getSimpleName());
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
    private void initTestEmployee(){
        EmEmpleados empleadoManager = new EmEmpleados();
        empleadoManager.setIdCiaEmpleado(9998);
        empleadoManager.setNombre("Antonela");
        empleadoManager.setPrimerApellido("Manivela");
        empleadoManager.setSegundoApellido("Pomela");
        empleadoManager.setEmail("notafakemail2@futrespace.test");

        empleadoTest = new EmEmpleados();
        empleadoTest.setIdCiaEmpleado(9999);
        empleadoTest.setIdCiaManager(9998);
        empleadoTest.setNombre("Pablo Emilio");
        empleadoTest.setPrimerApellido("Escobar");
        empleadoTest.setSegundoApellido("Gaviria");
        empleadoTest.setEmail("notafakemail@futrespace.test");
        empleadoTest.setIdOficina(1);
        empleadoTest.setDiasVacacionesFuturo(22);
        empleadoTest.setDiasVacacionesPresente(12);
        empleadoTest.setDiasSobreesfuerzo(3);
        empleadoTest.setDiasVacacionesPasado(5);
        empleadoTest.setDiasVacacionesTotal(17);
        empleadoTest.setVacacionesPasadoNoCaducan(false);
        empleadoTest.setManager(empleadoManager);

        managerTest = new EmEmpleados();
        managerTest.setIdCiaEmpleado(9998);
        managerTest.setNombre("Pablo Emilio");
        managerTest.setPrimerApellido("Escobar");
        managerTest.setSegundoApellido("Gaviria");
        managerTest.setEmail("notafakemail@futrespace.test");
        managerTest.setIdOficina(1);
        managerTest.setDiasVacacionesFuturo(22);
        managerTest.setDiasVacacionesPresente(12);
        managerTest.setDiasVacacionesPasado(5);
        managerTest.setDiasSobreesfuerzo(3);
        managerTest.setDiasVacacionesTotal(17);
        managerTest.setVacacionesPasadoNoCaducan(false);
        managerTest.setManager(empleadoManager);
        CtRoles rolManager = new CtRoles();
        rolManager.setIdRol(ROLE_MANAGER.getIdRol());
        managerTest.setRoles(new ArrayList<>());
        managerTest.getRoles().add(rolManager);
    }
    private void initSolicitudesYPeriodos(){
        VcSolicitudesVacaciones solicitudesVacaciones = new VcSolicitudesVacaciones();
        solicitudesVacaciones.setIdSolicitudVacaciones(9999);
        solicitudesVacaciones.setIdCiaEmpleado(9999);
        solicitudesVacaciones.setIdEstadoVacaciones(11);
        solicitudesVacaciones.setDiasPasadoConsumidos(0);
        solicitudesVacaciones.setDiasPresenteConsumidos(3);
        solicitudesVacaciones.setDiasSobreEsfuerzoConsumidos(1);
        solicitudesVacaciones.setEmpleado(empleadoTest);

        solicitudesVacacionesList= new ArrayList<>();
        solicitudesVacacionesList.add(solicitudesVacaciones);

        solicitudesVacaciones = new VcSolicitudesVacaciones();
        solicitudesVacaciones.setIdSolicitudVacaciones(9999);
        solicitudesVacaciones.setIdCiaEmpleado(9999);
        solicitudesVacaciones.setIdEstadoVacaciones(11);
        solicitudesVacaciones.setDiasPasadoConsumidos(0);
        solicitudesVacaciones.setDiasPresenteConsumidos(3);
        solicitudesVacaciones.setDiasSobreEsfuerzoConsumidos(1);

        solicitudesVacacionesList.add(solicitudesVacaciones);

        VcPeriodosVacaciones periodosVacaciones = new VcPeriodosVacaciones();
        periodosVacaciones.setIdPeriodoVacaciones(9999);
        periodosVacaciones.setIdSolicitudVacaciones(9999);
        periodosVacaciones.setIdCiaEmpleado(9999);
        periodosVacaciones.setFechaInicio(Date.valueOf(LocalDate.of(2021,2,3)));
        periodosVacaciones.setFechaFin(Date.valueOf(LocalDate.of(2021,2,5)));

        periodosVacacionesList = new ArrayList<>();
        periodosVacacionesList.add(periodosVacaciones);

        periodosVacaciones = new VcPeriodosVacaciones();
        periodosVacaciones.setIdPeriodoVacaciones(9999);
        periodosVacaciones.setIdSolicitudVacaciones(9999);
        periodosVacaciones.setIdCiaEmpleado(9999);
        periodosVacaciones.setFechaInicio(Date.valueOf(LocalDate.of(2021,2,3)));
        periodosVacaciones.setFechaFin(Date.valueOf(LocalDate.of(2021,2,5)));

        periodosVacacionesList.add(periodosVacaciones);
    }

    /** MAPA FINAL DEL CALENDARIO DE PRUEBAS
     *
     *          D0      D1      D2      D3      D4      D5      D6
     *
     * S0       []      []      []      []      []
     * S1       []      []      []      []      []
     * S2       []      []      [H]     []      []
     * S3       []      []      []      []      []
     * S4       []      [X]     []      []      []
     * S6       []      []      []      []      []
     *
     * H = Hoy, dia actual
     * X = Dia de caducidad de las vacaciones
     * [] = Dia de la Jornada
     */
    private void initTestCalendar(){
        // El calendario de pruebas empieza el lunes de hace 2 semanas
        LocalDate start = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue()-1).minusWeeks(2);
        // Creamos matriz para el calendario de pruebas
        for(int i=0; i<6; i++){
            semanasDiasMap.put(i, Stream.iterate(start, d -> d.plusDays(1))
                    .limit(7)
                    .collect(Collectors.toList()));

            start = start.plusWeeks(1);
        }

        calendarioVacaciones.setFechaCaducidad(Date.valueOf(semanasDiasMap.get(4).get(1)));
        calendarioVacaciones.setPeriodoAplicacion(LocalDate.now().getYear());
        calendarioVacaciones.setDiasVacaciones(22);

    }

    /////////////////////////////////////////////////// SOLICITUDES ////////////////////////////////////////////////////

    /** MAPA DEL TEST
     *          D0      D1      D2      D3      D4      D5      D6
     *
     * S0       []      []      []      []      []
     * S1       []      []      []      []      []
     * S2       [A]     [A]     [HA]    []      []
     * S3       []      []      []      []      []
     * S4       []      [X]     []      []      []
     * S6       []      []      []      []      []
     *
     * H = Hoy, dia actual
     * X = Dia de caducidad de las vacaciones
     * [] = Dia de la Jornada
     */
    @Test
    @Ignore
    public void givenConsecutivePastDatesWhenCreateVacationRequestThenOK(){
        List<Date> fechasSolicitud = new ArrayList<>();
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(2)));

        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();
        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();

        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(0)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(2).get(2)));
        solicitudA.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        solicitudesList.add(solicitudA);

        // WHEN
        Exception exception = null;
        List<VcPeriodosVacaciones> result = new ArrayList<>();

        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(new CaCalendarios());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            result = vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
        Assert.assertEquals(solicitudesList, result);
    }

    /** MAPA DEL TEST
     *          D0      D1      D2      D3      D4      D5      D6
     *
     * S0       []      []      []      []      []
     * S1       []      []      [A]     [A]     [A]
     * S2       [B]     [B]     [HB]    []      []
     * S3       []      []      []      []      []
     * S4       []      [X]     []      []      []
     * S6       []      []      []      []      []
     *
     * H = Hoy, dia actual
     * X = Dia de caducidad de las vacaciones
     * [] = Dia de la Jornada
     */
    @Test
    @Ignore
    public void givenNonConsecutivePastDatesWhenCreateVacationRequestThenOK(){
        List<Date> fechasSolicitud = new ArrayList<>();
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(2)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(1).get(4)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(1).get(3)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(1).get(2)));

        ValidacionesVacacionesDTO solicitudA = new ValidacionesVacacionesDTO();
        solicitudA.getSolicitudesVacaciones().setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
//        solicitudA.getPeriodosVacaciones().setFechaInicio(Date.valueOf(semanasDiasMap.get(1).get(2)));
//        solicitudA.getPeriodosVacaciones().setFechaFin(Date.valueOf(semanasDiasMap.get(1).get(4)));
//        solicitudA.getSolicitudesVacaciones().setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        ValidacionesVacacionesDTO solicitudB = new ValidacionesVacacionesDTO();
        solicitudB.getSolicitudesVacaciones().setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
//        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(0)));
//        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(2).get(2)));
//        solicitudB.getSolicitudesVacaciones().setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        List<ValidacionesVacacionesDTO> solicitudesList = new ArrayList<>();
        solicitudesList.add(solicitudA);
        solicitudesList.add(solicitudB);

        // WHEN
        Exception exception = null;
        List<VcPeriodosVacaciones> result = new ArrayList<>();

        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(new CaCalendarios());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            result = vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
        Assert.assertEquals(solicitudesList, result);
    }

    /** MAPA DEL TEST
     *          D0      D1      D2      D3      D4      D5      D6
     *
     * S0       []      []      []      []      []
     * S1       []      []      []      []      []
     * S2       [A]     [A]     [HA]    [B]     [B]
     * S3       []      []      []      []      []
     * S4       []      [X]     []      []      []
     * S6       []      []      []      []      []
     *
     * H = Hoy, dia actual
     * X = Dia de caducidad de las vacaciones
     * [] = Dia de la Jornada
     */
    @Test
    @Ignore
    public void givenNonConsecutivePastAndPresentDatesWhenCreateVacationRequestThenOK(){
        List<Date> fechasSolicitud = new ArrayList<>();
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(2)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(4)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(3)));

        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(0)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(2).get(2)));
        solicitudA.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        VcPeriodosVacaciones solicitudB = new VcPeriodosVacaciones();
        //solicitudB.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones());
        solicitudB.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(3)));
        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(2).get(4)));
        //solicitudB.setDiasPasadoConsumidos(2);
        //solicitudB.setDiasPresenteConsumidos(0);
        solicitudB.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();
        solicitudesList.add(solicitudA);
        solicitudesList.add(solicitudB);

        // WHEN
        Exception exception = null;
        List<VcPeriodosVacaciones> result = new ArrayList<>();

        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(new CaCalendarios());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            result = vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
        Assert.assertEquals(solicitudesList, result);
    }

    /** MAPA DEL TEST
     *          D0      D1      D2      D3      D4      D5      D6
     *
     * S0       []      []      []      []      []
     * S1       []      []      []      []      []
     * S2       []      []      [H]     []      []
     * S3       [A]     []      []      [B]     [B]
     * S4       [C]     [CX]    []      []      [D]
     * S6       []      []      []      []      []
     *
     * H = Hoy, dia actual
     * X = Dia de caducidad de las vacaciones
     * [] = Dia de la Jornada
     */
    @Test
    @Ignore
    public void givenNonConsecutiveDatesWhenCreateVacationRequestThenOK(){
        List<Date> fechasSolicitud = new ArrayList<>();
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(3).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(3).get(3)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(3).get(4)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(5).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(5).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(5).get(4)));

        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(3).get(0)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(3).get(0)));
        solicitudA.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        VcPeriodosVacaciones solicitudB = new VcPeriodosVacaciones();
        solicitudB.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(3).get(3)));
        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(3).get(4)));
        solicitudB.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        VcPeriodosVacaciones solicitudC = new VcPeriodosVacaciones();
        solicitudC.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudC.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(0)));
        solicitudC.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(1)));
        solicitudC.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        VcPeriodosVacaciones solicitudD = new VcPeriodosVacaciones();
        solicitudD.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudD.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(4)));
        solicitudD.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(4)));
        solicitudD.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();
        solicitudesList.add(solicitudA);
        solicitudesList.add(solicitudB);
        solicitudesList.add(solicitudC);
        solicitudesList.add(solicitudD);


        // WHEN
        Exception exception = null;
        List<VcPeriodosVacaciones> result = new ArrayList<>();

        try {
            empleadoTest.setDiasVacacionesPasado(0);

            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(new CaCalendarios());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            result = vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
        Assert.assertEquals(solicitudesList.size(), result.size());
        for(int i=0; i<solicitudesList.size(); i++){
            Assert.assertEquals(solicitudesList.get(i), result.get(i));
        }
    }

    /** MAPA DEL TEST
     *          D0      D1      D2      D3      D4      D5      D6
     *
     * S0       []      []      []      []      []
     * S1       []      []      []      []      []
     * S2       [A]     [A]     [HA]    [B]     [B]
     * S3       [C]     [C]     [C]     []      [D]
     * S4       []      [X]     []      []      []
     * S6       []      []      []      []      []
     *
     * H = Hoy, dia actual
     * X = Dia de caducidad de las vacaciones
     * [] = Dia de la Jornada
     */
    @Test
    @Ignore
    public void givenAllCasesOfNonConsecutiveDatesWhenCreateVacationRequestThenOK(){
        List<Date> fechasSolicitud = new ArrayList<>();
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(2)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(4)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(2).get(3)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(3).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(3).get(2)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(3).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(3).get(4)));

        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(0)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(2).get(2)));
        solicitudA.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        VcPeriodosVacaciones solicitudB = new VcPeriodosVacaciones();
        solicitudB.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(3)));
        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(2).get(4)));
        solicitudB.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        VcPeriodosVacaciones solicitudC = new VcPeriodosVacaciones();
        solicitudC.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudC.setFechaInicio(Date.valueOf(semanasDiasMap.get(3).get(0)));
        solicitudC.setFechaFin(Date.valueOf(semanasDiasMap.get(3).get(2)));
        solicitudC.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        VcPeriodosVacaciones solicitudD = new VcPeriodosVacaciones();
        solicitudD.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudD.setFechaInicio(Date.valueOf(semanasDiasMap.get(3).get(4)));
        solicitudD.setFechaFin(Date.valueOf(semanasDiasMap.get(3).get(4)));
        solicitudD.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();
        solicitudesList.add(solicitudA);
        solicitudesList.add(solicitudB);
        solicitudesList.add(solicitudC);
        solicitudesList.add(solicitudD);

        // WHEN
        Exception exception = null;
        List<VcPeriodosVacaciones> result = new ArrayList<>();

        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(new CaCalendarios());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            result = vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
        Assert.assertEquals(solicitudesList.size(), result.size());
        for(int i=0; i<solicitudesList.size(); i++){
            Assert.assertEquals(solicitudesList.get(i), result.get(i));
        }
    }

    /** MAPA DEL TEST
     *          D0      D1      D2      D3      D4      D5      D6
     *
     * S0       []      []      []      []      []
     * S1       []      []      []      []      []
     * S2       []      []      [H]     []      []
     * S3       []      []      []      []      []
     * S4       [A]     [XA]    [B]     [B]     []
     * S6       []      []      []      []      []
     *
     * H = Hoy, dia actual
     * X = Dia de caducidad de las vacaciones
     * [] = Dia de la Jornada
     */
    @Test
    @Ignore
    public void givenExpiringPastDaysWhenCreateVacationRequestThenOK(){
        List<Date> fechasSolicitud = new ArrayList<>();
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(2)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(3)));

        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();
        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(4).get(0)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(4).get(3)));
        solicitudA.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        solicitudesList.add(solicitudA);

        empleadoTest.setVacacionesPasadoNoCaducan(false);

        // WHEN
        Exception exception = null;
        List<VcPeriodosVacaciones> result = new ArrayList<>();

        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(new CaCalendarios());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            result = vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
        Assert.assertEquals(solicitudesList, result);
    }

    /** MAPA DEL TEST
     *          D0      D1      D2      D3      D4      D5      D6
     *
     * S0       []      []      []      []      []
     * S1       []      []      []      []      []
     * S2       []      []      [H]     []      []
     * S3       []      []      []      []      []
     * S4       [A]     [XA]    [B]     [B]     []
     * S6       []      []      []      []      []
     *
     * H = Hoy, dia actual
     * X = Dia de caducidad de las vacaciones
     * [] = Dia de la Jornada
     */
    @Test
    @Ignore
    public void givenNonExpiringPastDaysWhenCreateVacationRequestThenOK(){
        List<Date> fechasSolicitud = new ArrayList<>();
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(2)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(3)));

        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();
        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(4).get(0)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(4).get(3)));
        solicitudA.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        solicitudesList.add(solicitudA);

        empleadoTest.setVacacionesPasadoNoCaducan(true);

        // WHEN
        Exception exception = null;
        List<VcPeriodosVacaciones> result = new ArrayList<>();

        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(new CaCalendarios());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            result = vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
        Assert.assertEquals(solicitudesList, result);
    }

    @Test
    public void givenInvalidEmployeeWhenCreateVacationRequestThenThrowException(){
        List<Date> fechasSolicitud = new ArrayList<>();

        // WHEN
        Exception exception = null;

        try {
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(null);
            vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenPastDateMoreThan10DaysWhenCreateVacationRequestThenThrowException(){
        List<Date> dates = new ArrayList<>(Collections.nCopies(11, Date.valueOf(LocalDate.now().minusDays(11))));

        // WHEN
        Exception exception = null;

        try {
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(dates);

            vacacionesService.saveUserVacationPeriods(dates, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotAWorkdayDateWhenCreateVacationRequestThenThrowException(){
        List<Date> dates = new ArrayList<>(Collections.nCopies(11, Date.valueOf(LocalDate.now().minusDays(11))));

        CaCalendarios diaCalendario = new CaCalendarios();
        diaCalendario.setIdTipoDia(1);

        // WHEN
        Exception exception = null;

        try {
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(diaCalendario);

            vacacionesService.saveUserVacationPeriods(dates, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    @Ignore
    public void givenAlreadyRequestedDatesWhenCreateVacationRequestThenThrowException(){
        List<Date> fechasSolicitud = new ArrayList<>();
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(2)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(3)));

        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();
        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(4).get(0)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(4).get(3)));
        solicitudA.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        solicitudesList.add(solicitudA);

        // WHEN
        Exception exception = null;

        try {
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(new CaCalendarios());

            vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenTooMuchDaysWhenCreateVacationRequestThenThrowException(){
        List<Date> fechasSolicitud = new ArrayList<>();
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(0)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(1)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(2)));
        fechasSolicitud.add(Date.valueOf(semanasDiasMap.get(4).get(3)));

        empleadoTest.setDiasVacacionesPasado(0);
        empleadoTest.setDiasVacacionesPresente(0);

        // WHEN
        Exception exception = null;

        try {
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(new ArrayList<>());
            when(calendarioService.getCalendarByDate(any(),any())).thenReturn(new CaCalendarios());

            vacacionesService.saveUserVacationPeriods(fechasSolicitud, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    @Ignore
    public void givenValidIdWhencancelVacationPeriodThenOK() {

        // GIVEN
        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();

        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.PENDIENTE_PL.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        //solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(periodosVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
            when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleadoTest.getIdCiaEmpleado());

            vacacionesService.cancelVacationRequest(69, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenInvalidIdWhenCancelVacationPeriodThenThrowIntranetException() {

        // GIVEN
        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();

        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.PENDIENTE_PL.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        //solicitudA.setEstadoVacaciones(estado);
        //solicitudA.setIdEstadoVacaciones(estado.getIdEstadoVacaciones());
        //solicitudA.setDiasPasadoConsumidos(3);
        //solicitudA.setDiasPresenteConsumidos(1);
        //solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(periodosVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
            when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleadoTest.getIdCiaEmpleado());

            vacacionesService.cancelVacationRequest(70, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenIdNullWhencancelVacationPeriodThenThrowIntranetException() {

        // GIVEN
        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();

        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.PENDIENTE_PL.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        //solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(periodosVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
            when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleadoTest.getIdCiaEmpleado());

            vacacionesService.cancelVacationRequest(null, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenInvalidStatus1WhencancelVacationPeriodThenThrowIntranetException() {

        // GIVEN
        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();

        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.CANCELADA.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        //solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(periodosVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
            when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleadoTest.getIdCiaEmpleado());

            vacacionesService.cancelVacationRequest(69, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenInvalidStatus2WhencancelVacationPeriodThenThrowIntranetException() {

        // GIVEN
        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();

        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.DISFRUTADA.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.DISFRUTADA.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        //solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(periodosVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
            when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleadoTest.getIdCiaEmpleado());

            vacacionesService.cancelVacationRequest(69, empleadoTest.getIdCiaEmpleado());

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenInvalidUserWhencancelVacationPeriodThenThrowIntranetException() {

        // GIVEN
        List<VcPeriodosVacaciones> solicitudesList = new ArrayList<>();

        VcPeriodosVacaciones solicitudA = new VcPeriodosVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.PENDIENTE_PL.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        //solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            //when(periodosVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(periodosVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
            when(SecurityUtils.getCurrentUserUidCia()).thenReturn(8888);

            vacacionesService.cancelVacationRequest(69, 8888);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidUserWhenGetSolicitudesVacacionesPendienteValidarByManagerThenOk(){
        when(SecurityUtils.getCurrentUser()).thenReturn(managerTest);
        when(SecurityUtils.getCurrentUserLogin()).thenReturn("Pruebas");
        when(solicitudesVacacionesRepository.findSolicitudPendienteDeValidarPorManagerByIdCiaManager(anyInt()))
                .thenReturn(solicitudesVacacionesList);
        when(periodosVacacionesRepository.findByIdSolicitudVacaciones(any())).thenReturn(periodosVacacionesList);

        Exception exception = null;
        try {
            vacacionesService.getSolicitudesVacacionesPendienteValidarByManager();
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenValidUserWithNoValidationsWhenGetSolicitudesVacacionesPendienteValidarByManagerThenOk(){
        when(SecurityUtils.getCurrentUser()).thenReturn(managerTest);
        when(SecurityUtils.getCurrentUserLogin()).thenReturn("Pruebas");
        when(solicitudesVacacionesRepository.findSolicitudPendienteDeValidarPorManagerByIdCiaManager(anyInt()))
                .thenReturn(new ArrayList<>());
        when(periodosVacacionesRepository.findByIdSolicitudVacaciones(any())).thenReturn(periodosVacacionesList);

        Exception exception = null;
        try {
            vacacionesService.getSolicitudesVacacionesPendienteValidarByManager();
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenInValidUserWhenGetSolicitudesVacacionesPendienteValidarByManagerThenThrowIntranetException(){
        when(SecurityUtils.getCurrentUser()).thenReturn(empleadoTest);
        when(SecurityUtils.getCurrentUserLogin()).thenReturn("Pruebas");
        when(solicitudesVacacionesRepository.findSolicitudPendienteDeValidarPorManagerByIdCiaManager(anyInt()))
                .thenReturn(solicitudesVacacionesList);
        when(periodosVacacionesRepository.findByIdSolicitudVacaciones(any())).thenReturn(periodosVacacionesList);

        Exception exception = null;
        try {
            vacacionesService.getSolicitudesVacacionesPendienteValidarByManager();
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidatedWhenCheckResponseValidationSolicitudByManagerThenOk(){

        Exception exception = null;
        try {
            when(SecurityUtils.getCurrentUser()).thenReturn(managerTest);
            when(SecurityUtils.getCurrentUserLogin()).thenReturn("Pruebas");
            when(solicitudesVacacionesRepository.findByIdSolicitudVacaciones(anyInt()))
                    .thenReturn(solicitudesVacacionesList.get(0));
            when(periodosVacacionesRepository.findByIdSolicitudVacaciones(any())).thenReturn(periodosVacacionesList);
            doNothing().when(solicitudesVacacionesRepository).updateVacationStateAndDescription(anyInt(),anyInt(),
                    anyString(),anyInt());
            when(empleadosService.updateVacationDaysEmployee(anyInt(),anyInt(),anyInt(),anyInt(),anyInt())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());

            vacacionesService.checkResponseValidationSolicitudByManager(1,true,"Hola");
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }
    @Test
    public void givenRejectedWhenCheckResponseValidationSolicitudByManagerThenOk(){

        Exception exception = null;
        try {
            when(SecurityUtils.getCurrentUser()).thenReturn(managerTest);
            when(SecurityUtils.getCurrentUserLogin()).thenReturn("Pruebas");
            when(solicitudesVacacionesRepository.findByIdSolicitudVacaciones(anyInt()))
                    .thenReturn(solicitudesVacacionesList.get(0));
            when(periodosVacacionesRepository.findByIdSolicitudVacaciones(any())).thenReturn(periodosVacacionesList);
            doNothing().when(solicitudesVacacionesRepository).updateVacationStateAndDescription(anyInt(),anyInt(),
                    anyString(),anyInt());
            when(empleadosService.updateVacationDaysEmployee(anyInt(),anyInt(),anyInt(),anyInt(),anyInt())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());

            vacacionesService.checkResponseValidationSolicitudByManager(1,false,"Hola");
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenNullSolicitudWhenCheckResponseValidationSolicitudByManagerThenThrowIntranetException(){

        Exception exception = null;
        try {
            when(SecurityUtils.getCurrentUser()).thenReturn(managerTest);
            when(SecurityUtils.getCurrentUserLogin()).thenReturn("Pruebas");
            when(solicitudesVacacionesRepository.findByIdSolicitudVacaciones(anyInt()))
                    .thenReturn(null);
            when(periodosVacacionesRepository.findByIdSolicitudVacaciones(any())).thenReturn(periodosVacacionesList);
            doNothing().when(solicitudesVacacionesRepository).updateVacationStateAndDescription(anyInt(),anyInt(),
                    anyString(),anyInt());
            when(empleadosService.updateVacationDaysEmployee(anyInt(),anyInt(),anyInt(),anyInt(),anyInt())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());

            vacacionesService.checkResponseValidationSolicitudByManager(1,false,"Hola");
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotEmployeeManagerWhenCheckResponseValidationSolicitudByManagerThenThrowIntranetException(){

        Exception exception = null;
        Integer idCiaManager = managerTest.getIdCiaEmpleado();
        managerTest.setIdCiaEmpleado(idCiaManager-100);
        try {
            when(SecurityUtils.getCurrentUser()).thenReturn(managerTest);
            when(SecurityUtils.getCurrentUserLogin()).thenReturn("Pruebas");
            when(solicitudesVacacionesRepository.findByIdSolicitudVacaciones(anyInt()))
                    .thenReturn(solicitudesVacacionesList.get(0));
            when(periodosVacacionesRepository.findByIdSolicitudVacaciones(any())).thenReturn(periodosVacacionesList);
            doNothing().when(solicitudesVacacionesRepository).updateVacationStateAndDescription(anyInt(),anyInt(),
                    anyString(),anyInt());
            when(empleadosService.updateVacationDaysEmployee(anyInt(),anyInt(),anyInt(),anyInt(),anyInt())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());

            vacacionesService.checkResponseValidationSolicitudByManager(1,false,"Hola");
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        managerTest.setIdCiaEmpleado(idCiaManager);
        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotPendingOfManagerValidationWhenCheckResponseValidationSolicitudByManagerThenThrowIntranetException(){

        Exception exception = null;
        VcSolicitudesVacaciones solicitudesVacaciones = new VcSolicitudesVacaciones();
        solicitudesVacaciones.setIdSolicitudVacaciones(9999);
        solicitudesVacaciones.setIdCiaEmpleado(9999);
        solicitudesVacaciones.setIdEstadoVacaciones(12);
        solicitudesVacaciones.setDiasPasadoConsumidos(0);
        solicitudesVacaciones.setDiasPresenteConsumidos(4);
        solicitudesVacaciones.setEmpleado(empleadoTest);
        try {
            when(SecurityUtils.getCurrentUser()).thenReturn(managerTest);
            when(SecurityUtils.getCurrentUserLogin()).thenReturn("Pruebas");
            when(solicitudesVacacionesRepository.findByIdSolicitudVacaciones(anyInt()))
                    .thenReturn(solicitudesVacaciones);
            when(periodosVacacionesRepository.findByIdSolicitudVacaciones(any())).thenReturn(periodosVacacionesList);
            doNothing().when(solicitudesVacacionesRepository).updateVacationStateAndDescription(anyInt(),anyInt(),
                    anyString(),anyInt());
            when(empleadosService.updateVacationDaysEmployee(anyInt(),anyInt(),anyInt(),anyInt(),anyInt())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());

            vacacionesService.checkResponseValidationSolicitudByManager(1,false,"Hola");
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenCommentNullWhenRejectValidationWhenCheckResponseValidationSolicitudByManagerThenThrowIntranetException(){

        Exception exception = null;
        try {
            when(SecurityUtils.getCurrentUser()).thenReturn(managerTest);
            when(SecurityUtils.getCurrentUserLogin()).thenReturn("Pruebas");
            when(solicitudesVacacionesRepository.findByIdSolicitudVacaciones(anyInt()))
                    .thenReturn(solicitudesVacacionesList.get(0));
            when(periodosVacacionesRepository.findByIdSolicitudVacaciones(any())).thenReturn(periodosVacacionesList);
            doNothing().when(solicitudesVacacionesRepository).updateVacationStateAndDescription(anyInt(),anyInt(),
                    anyString(),anyInt());
            when(empleadosService.updateVacationDaysEmployee(anyInt(),anyInt(),anyInt(),anyInt(),anyInt())).thenReturn(null);
            doNothing().when(mailSender).send(anyString(),anyString(),anyString(),anyString());

            vacacionesService.checkResponseValidationSolicitudByManager(1,false,null);
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

}