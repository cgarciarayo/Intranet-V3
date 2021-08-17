package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.entity.mantenimiento.calendario.CtTiposDia;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.CalendarioServiceImpl;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosServiceImpl;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.mail.MailSender;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;

import javax.mail.MessagingException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.sql.Date;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, EmEmpleados.class, AuthoritiesConstants.class})
public class VacacionesServiceImplTest {

    @Mock
    private ProyectoRepository proyectoRepository;

    /////////////////////////////////////////////////
    @Mock
    Environment env;
    @Mock
    @Qualifier("smtpMailSender")
    private MailSender mailSender;

    @Mock
    private SolicitudesVacacionesRepository solicitudesVacacionesRepository;

    @Mock
    private SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository;

    @Mock
    private EquiposTrabajoService equiposTrabajoService;

    @Mock
    private EmpleadosServiceImpl empleadosService;

    @Mock
    private CalendarioServiceImpl calendarioService;

    @InjectMocks
    private VacacionesServiceImpl vacacionesService;

    /*
    * Variables auxiliares para facilitar la compresion del codigo
    * IMPORTANTE: SI SE MODIFICA EL VALOR DE ESTAS VARIABLES EL MAPA DE CALENDARIO CAMBIA
    * */
    // Numero de dias que tiene la semana del calendario de pruebas
    private static final int DIAS_SEMANA = 7;
    // Numero de semanas/jornadas del calendario de pruebas
    private static final int SEMANAS_CALENDARIO = 6;
    // Fecha de inicio del calendario de pruebas
    private static final LocalDate FECHA_INICIO_CALENDARIO = LocalDate.now().minusWeeks(3);

    // K -> numero de semana (0-5); V -> lista de dias LocalDate dentro de la semana (0-7)
    // Es una matriz que genera un pseudo calendario de pruebas para simplificar los test
    // permite reemplazar las fechas por coordenadas x y en el calendario, para que asi los test funcionen
    // en cualquier época
    private final Map<Integer,List<LocalDate>> semanasDiasMap = new HashMap<>();

    private final List<CaCalendarios> calendario = new ArrayList<>();
    private final CaCalendariosVacaciones calendarioVacaciones = new CaCalendariosVacaciones();
    private EmEmpleados empleadoTest;
    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SecurityUtils.class);

        initTestCalendar();
        initTestEmployee();

        try {
            PowerMockito.doNothing().when(mailSender).send(any(), (String) any(),any(),any());
            when(env.getProperty(any())).thenReturn("ENV");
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
        empleadoTest.setNombre("Pablo Emilio");
        empleadoTest.setPrimerApellido("Escobar");
        empleadoTest.setSegundoApellido("Gaviria");
        empleadoTest.setEmail("notafakemail@futrespace.test");
        empleadoTest.setIdOficina(1);
        empleadoTest.setDiasVacacionesFuturo(22);
        empleadoTest.setDiasVacacionesPresente(9);
        empleadoTest.setDiasVacacionesPasado(3);
        empleadoTest.setDiasVacacionesTotal(12);
        empleadoTest.setVacacionesPasadoNoCaducan(false);
        empleadoTest.setManager(empleadoManager);
    }

    /** MAPA FINAL DEL CALENDARIO DE PRUEBAS
     * Todas las jornadas son consecutivas
     * Todos los dias del calendario son al menos jornada
     *
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [x] []  []  []  Jornada4
     * [C]  []  []  []  []  []  []  Jornada5
     *
     * H = Hoy, dia actual
     * C = Dia de caducidad de las vacaciones
     * X = Dias especiales (Future, festivos, ...)
     * [] = Dia de la Jornada
     */
    private void initTestCalendar(){

        LocalDate start = FECHA_INICIO_CALENDARIO;
        CaTiposJornadas jornadaTest = new CaTiposJornadas();
        jornadaTest.setNombre("JORNADA TEST");
        jornadaTest.setIdOficina(1);
        jornadaTest.setPeriodoAplicacion(LocalDate.now().getYear());
        jornadaTest.setHoras(BigDecimal.valueOf(8));
        jornadaTest.setIdTipoJornada(0);

        CtTiposDia diaEspecialTest = new CtTiposDia();
        diaEspecialTest.setNombre("DIA ESPECIAL TEST");
        diaEspecialTest.setIdTipoDia(0);

        // Creamos matriz para el calendario de pruebas
        for(int i=0; i<SEMANAS_CALENDARIO; i++){
            semanasDiasMap.put(i, Stream.iterate(start, d -> d.plusDays(1))
                    .limit(DIAS_SEMANA)
                    .collect(Collectors.toList()));

            start = start.plusWeeks(1);
        }

        // Creamos calendario de pruebas con las fechas contenidas en la matriz (jornadas)
        for(int i = 0; i< semanasDiasMap.size(); i++){
            CaCalendarios calendario = new CaCalendarios();
            calendario.setFechaInicio(Date.valueOf(semanasDiasMap.get(i).get(0)));
            calendario.setFechaFin(Date.valueOf(semanasDiasMap.get(i).get(6)));
            calendario.setTipoJornada(jornadaTest);
            this.calendario.add(calendario);
        }

        // Creamos dias especiales
        for(int i=0; i<5;i++){
            CaCalendarios calendario = new CaCalendarios();
            switch (i){
                case 0:
                    calendario.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(2)));
                    calendario.setFechaFin(calendario.getFechaInicio());
                    calendario.setTipoJornada(jornadaTest);
                    calendario.setTipoDia(diaEspecialTest);
                    break;
                case 1:
                    calendario.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(3)));
                    calendario.setFechaFin(calendario.getFechaInicio());
                    calendario.setTipoJornada(jornadaTest);
                    calendario.setTipoDia(diaEspecialTest);
                    break;
                case 2:
                    calendario.setFechaInicio(Date.valueOf(semanasDiasMap.get(3).get(3)));
                    calendario.setFechaFin(calendario.getFechaInicio());
                    calendario.setTipoJornada(jornadaTest);
                    calendario.setTipoDia(diaEspecialTest);
                    break;
                case 3:
                    calendario.setFechaInicio(Date.valueOf(semanasDiasMap.get(3).get(4)));
                    calendario.setFechaFin(calendario.getFechaInicio());
                    calendario.setTipoJornada(jornadaTest);
                    calendario.setTipoDia(diaEspecialTest);
                    break;
                case 4:
                    calendario.setFechaInicio(Date.valueOf(semanasDiasMap.get(4).get(3)));
                    calendario.setFechaFin(calendario.getFechaInicio());
                    calendario.setTipoJornada(jornadaTest);
                    calendario.setTipoDia(diaEspecialTest);
                    break;
            }
            this.calendario.add(calendario);
        }

        calendarioVacaciones.setFechaCaducidad(Date.valueOf(semanasDiasMap.get(5).get(0)));
        calendarioVacaciones.setPeriodoAplicacion(LocalDate.now().getYear());
        calendarioVacaciones.setDiasVacaciones(22);

    }

    /////////////////////////////////////////////////// SOLICITUDES ////////////////////////////////////////////////////

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  [A] [A] Jornada1
     * []   []  [X] [X] [B] [B] [B] Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * [C]  [C] [C] [x] []  []  []  Jornada4
     * [Cad][]  []  [D] [D] [D] [D] Jornada5
     */
    @Test
    public void givenValidVacationRequestsWhenCreateThenOK(){

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudC = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudD = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(1).get(5)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(1).get(6)));
        solicitudA.setDiasPasadoConsumidos(2);
        solicitudA.setDiasPresenteConsumidos(null);

        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(4)));
        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(2).get(6)));
        solicitudB.setDiasPasadoConsumidos(1);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudC.setFechaInicio(Date.valueOf(semanasDiasMap.get(4).get(0)));
        solicitudC.setFechaFin(Date.valueOf(semanasDiasMap.get(4).get(2)));
        solicitudC.setDiasPasadoConsumidos(0);
        solicitudC.setDiasPresenteConsumidos(3);

        solicitudD.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudD.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(6)));
        solicitudD.setDiasPasadoConsumidos(null);
        solicitudD.setDiasPresenteConsumidos(4);

        solicitudesList.add(solicitudC);
        solicitudesList.add(solicitudB);
        solicitudesList.add(solicitudA);
        solicitudesList.add(solicitudD);

        List<Date> diasJornadaA = new ArrayList<>();
        diasJornadaA.add(Date.valueOf(semanasDiasMap.get(1).get(5)));
        diasJornadaA.add(Date.valueOf(semanasDiasMap.get(1).get(6)));

        List<Date> diasJornadaB = new ArrayList<>();
        diasJornadaB.add(Date.valueOf(semanasDiasMap.get(2).get(4)));
        diasJornadaB.add(Date.valueOf(semanasDiasMap.get(2).get(5)));
        diasJornadaB.add(Date.valueOf(semanasDiasMap.get(2).get(6)));

        List<Date> diasJornadaC = new ArrayList<>();
        diasJornadaC.add(Date.valueOf(semanasDiasMap.get(4).get(0)));
        diasJornadaC.add(Date.valueOf(semanasDiasMap.get(4).get(1)));
        diasJornadaC.add(Date.valueOf(semanasDiasMap.get(4).get(2)));

        List<Date> diasJornadaD = new ArrayList<>();
        diasJornadaD.add(Date.valueOf(semanasDiasMap.get(5).get(3)));
        diasJornadaD.add(Date.valueOf(semanasDiasMap.get(5).get(4)));
        diasJornadaD.add(Date.valueOf(semanasDiasMap.get(5).get(5)));
        diasJornadaD.add(Date.valueOf(semanasDiasMap.get(5).get(6)));

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any()))
                    .thenReturn(diasJornadaC).thenReturn(diasJornadaB).thenReturn(diasJornadaA).thenReturn(diasJornadaD);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);

    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [AX][A] []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  []  []  []  []  []  Jornada5
     */
    @Test
    public void givenInvalidDates1WhenCreateVacationRequestThenThrowIntranetException(){

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(2).get(3)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(2).get(4)));
        solicitudA.setDiasPasadoConsumidos(2);
        solicitudA.setDiasPresenteConsumidos(null);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(2).get(4)));

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());

    }
    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  [A] [A] [AX][X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  []  []  []  []  []  Jornada5
     */
    @Test
    public void givenInvalidDates2WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(3).get(1)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(3).get(3)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(3);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(3).get(1)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(3).get(2)));

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  [A] [AX][A] []  []  Jornada4
     * [Cad][]  []  []  []  []  []  Jornada5
     */
    @Test
    public void givenInvalidDates3WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(4).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(4).get(4)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(3);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(4).get(2)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(4).get(4)));

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  [A] [A] [A]  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  []  []  []  []  []  Jornada5
     */
    @Test
    public void givenInvalidDates4WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(1).get(4)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(1).get(6)));
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(null);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(1).get(4)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(1).get(5)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(1).get(6)));

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  []  []  []  []  []  Jornada5
     * ...
     * A    A   A                   Jornada X (No esta registrada)
     * ...
     */
    @Test
    public void givenNotCalendarDatesWhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(LocalDate.now().plusWeeks(15)));
        solicitudA.setFechaFin(Date.valueOf(LocalDate.now().plusWeeks(15).plusDays(3)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(4);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  []  [A] [A] []  []  Jornada5
     *
     * A fechaInicio > A fechaFin
     */
    @Test
    public void givenSwapDatesWhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(4)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(4);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  []  [A] []  []  []  Jornada5
     *
     * A fechaFin = null
     */
    @Test
    public void givenNullEndDateWhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(1);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());


    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  []  [A] []  []  []  Jornada5
     *
     * A fechaInicio = null
     */
    @Test
    public void givenNullStartDateWhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(1);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());

    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  []  [A] [AB][B] []  Jornada5
     *
     */
    @Test
    public void givenAlreadySelectedDates1WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(4)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(2);

        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(4)));
        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(5)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesExistentes);

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  [B] [AB][A] []  []  Jornada5
     *
     * A fechaInicio = null
     */
    @Test
    public void givenAlreadySelectedDates2WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(4)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(2);

        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(2)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesExistentes);

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }


    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  [B] [AB][AB][B] []  Jornada5
     *
     */
    @Test
    public void givenAlreadySelectedDates3WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(4)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(2);

        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(4);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(2)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(5)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesExistentes);

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  [A] [AB][AB][A] []  Jornada5
     */
    @Test
    public void givenAlreadySelectedDates4WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(4);

        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(4)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesExistentes);

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  [A] [AB][AB][A] []  Jornada5
     *
     * Hay  solicitudes en BD guardadas pero estan canceladas
     */
    @Test
    public void givenAlreadySelectedDatesWhenCreateVacationRequestThenOK() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(4);

        solicitudB.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(3)));
        solicitudB.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(4)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesExistentes);

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  [A] [A] [A] [A] []  Jornada5
     *
     * Dias presente consumidos = 5
     */
    @Test
    public void givenMismatchingDaysDates1WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(5);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(2)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(5)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  [A] [A] [A] [A] []  Jornada5
     *
     * Dias presente consumidos = 4
     * Dias pasado consumidos = 1
     */
    @Test
    public void givenMismatchingDaysDates2WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setDiasPasadoConsumidos(1);
        solicitudA.setDiasPresenteConsumidos(4);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(2)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(5)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  [A] [A] [A] [A] []  Jornada5
     *
     * Dias presente consumidos = 3
     * Dias pasado consumidos = 1
     * Dias pasado Caducan = true
     */
    @Test
    public void givenMismatchingDaysDates3WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setDiasPasadoConsumidos(4);
        solicitudA.setDiasPresenteConsumidos(0);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(2)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(5)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  [A] [A] [A] [A] []  Jornada5
     *
     * Dias presente consumidos = 0
     * Dias pasado consumidos = 4
     * Dias pasado Caducan = true
     */
    @Test
    public void givenMismatchingDaysDates4WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setDiasPasadoConsumidos(4);
        solicitudA.setDiasPresenteConsumidos(0);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(2)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(5)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * [A]  [A] [A] [X] []  []  []  Jornada4
     * [Cad][]  []  []  []  []  []  Jornada5
     *
     * Dias presente consumidos = 1
     * Dias pasado consumidos = 3
     * Dias pasado Caducan = true
     */
    @Test
    public void givenMismatchingDaysDates5WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(4).get(0)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(4).get(2)));
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);

        solicitudesList.add(solicitudA);

        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(4).get(0)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(4).get(1)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(4).get(2)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    /**
     * D0   D1  D2  D3  D4  D5  D6
     *
     * []   []  []  []  []  []  []  Jornada0
     * []   []  []  []  []  []  []  Jornada1
     * []   []  [X] [X] []  []  []  Jornada2
     * [H]  []  []  [X] [X] []  []  Jornada3
     * []   []  []  [X] []  []  []  Jornada4
     * [Cad][]  [A] [A] [A] [A]  []  Jornada5
     *
     * Dias presente consumidos = 1
     * Dias pasado consumidos = 3
     * Dias pasado Caducan = false
     */
    @Test
    public void givenMatchingDaysDates6WhenCreateVacationRequestThenOK() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);
        empleadoTest.setVacacionesPasadoNoCaducan(true);

        solicitudesList.add(solicitudA);


        List<Date> diasJornada = new ArrayList<>();
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(2)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(3)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(4)));
        diasJornada.add(Date.valueOf(semanasDiasMap.get(5).get(5)));

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getVacationDataByIdOfficeAndYear(any(), any())).thenReturn(calendarioVacaciones);
            when(calendarioService.getWorkdaysBetweenDates(any(),any(),any())).thenReturn(diasJornada);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(new ArrayList<>());

            vacacionesService.saveUserVacationRequests(empleadoTest.getIdCiaEmpleado(), solicitudesList);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenValidIdWhenCancelVacationRequestThenOK() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.PENDIENTE_PL.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setEstadoVacaciones(estado);
        solicitudA.setIdEstadoVacaciones(estado.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);
        solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(solicitudesVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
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
    public void givenInvalidIdWhenCancelVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.PENDIENTE_PL.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setEstadoVacaciones(estado);
        solicitudA.setIdEstadoVacaciones(estado.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);
        solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(solicitudesVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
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
    public void givenIdNullWhenCancelVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.PENDIENTE_PL.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setEstadoVacaciones(estado);
        solicitudA.setIdEstadoVacaciones(estado.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);
        solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(solicitudesVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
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
    public void givenInvalidStatus1WhenCancelVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.CANCELADA.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setEstadoVacaciones(estado);
        solicitudA.setIdEstadoVacaciones(estado.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);
        solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(solicitudesVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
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
    public void givenInvalidStatus2WhenCancelVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.DISFRUTADA.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.DISFRUTADA.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setEstadoVacaciones(estado);
        solicitudA.setIdEstadoVacaciones(estado.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);
        solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(solicitudesVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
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
    public void givenInvalidUserWhenCancelVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        CtEstadosVacaciones estado = new CtEstadosVacaciones();
        estado.setEstado(EstadoVacacionesEnum.PENDIENTE_PL.getEstado());
        estado.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());

        solicitudA.setIdSolicitudVacaciones(69);
        solicitudA.setFechaInicio(Date.valueOf(semanasDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(semanasDiasMap.get(5).get(5)));
        solicitudA.setEstadoVacaciones(estado);
        solicitudA.setIdEstadoVacaciones(estado.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);
        solicitudA.setEmpleado(empleadoTest);
        solicitudA.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(solicitudesVacacionesRepository.findByIdCiaEmpleado(any())).thenReturn(solicitudesList);
            when(solicitudesVacacionesRepository.findById(69)).thenReturn(Optional.of(solicitudA));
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

}