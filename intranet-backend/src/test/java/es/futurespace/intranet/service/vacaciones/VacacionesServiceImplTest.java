package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.controller.vacaciones.VacacionesController;
import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;

import javax.mail.MessagingException;
import java.text.ParseException;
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
    private EmpleadosService empleadosService;

    @Mock
    private CalendarioService calendarioService;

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

    // K numero de jornada (0-5); V lista de dias LocalDate dentro de la jornada (0-7)
    private final Map<Integer,List<LocalDate>> jornadaDiasMap = new HashMap<>();

    private final CalendarioDTO calendario = new CalendarioDTO();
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
        empleadoTest.setManager(empleadoTest);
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
        List<CaCalendarios> listaDias = new ArrayList<>();
        List<CaCalendarios> listaJornadas = new ArrayList<>();

        LocalDate start = FECHA_INICIO_CALENDARIO;

        // Creamos jornadas del calendario
        for(int i=0; i<SEMANAS_CALENDARIO; i++){
            jornadaDiasMap.put(i, Stream.iterate(start, d -> d.plusDays(1))
                    .limit(DIAS_SEMANA)
                    .collect(Collectors.toList()));

            start = start.plusWeeks(1);
        }

        for(int i=0; i<jornadaDiasMap.size(); i++){
            CaCalendarios jornada = new CaCalendarios();
            jornada.setFechaInicio(Date.valueOf(jornadaDiasMap.get(i).get(0)));
            jornada.setFechaFin(Date.valueOf(jornadaDiasMap.get(i).get(6)));

            listaJornadas.add(jornada);
        }

        // Creamos dias especiales
        for(int i=0; i<5;i++){
            CaCalendarios diaEspecial = new CaCalendarios();
            switch (i){
                case 0:
                    diaEspecial.setFechaInicio(Date.valueOf(jornadaDiasMap.get(2).get(2)));
                    diaEspecial.setFechaFin(diaEspecial.getFechaInicio());
                    break;
                case 1:
                    diaEspecial.setFechaInicio(Date.valueOf(jornadaDiasMap.get(2).get(3)));
                    diaEspecial.setFechaFin(diaEspecial.getFechaInicio());
                    break;
                case 2:
                    diaEspecial.setFechaInicio(Date.valueOf(jornadaDiasMap.get(3).get(3)));
                    diaEspecial.setFechaFin(diaEspecial.getFechaInicio());
                    break;
                case 3:
                    diaEspecial.setFechaInicio(Date.valueOf(jornadaDiasMap.get(3).get(4)));
                    diaEspecial.setFechaFin(diaEspecial.getFechaInicio());
                    break;
                case 4:
                    diaEspecial.setFechaInicio(Date.valueOf(jornadaDiasMap.get(4).get(3)));
                    diaEspecial.setFechaFin(diaEspecial.getFechaInicio());
                    break;
            }
            listaDias.add(diaEspecial);
        }

        CaCalendarios caducidad = new CaCalendarios();
        caducidad.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(0)));
        caducidad.setFechaFin(caducidad.getFechaInicio());

        listaDias.add(caducidad);

        // Establecemos los datos en el calendario
        this.calendario.setListaJornadas(listaJornadas);
        this.calendario.setListaDias(listaDias);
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenValidVacationRequestsWhenCreateThenOK(){

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudC = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudD = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(1).get(5)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(1).get(6)));
        solicitudA.setDiasPasadoConsumidos(2);
        solicitudA.setDiasPresenteConsumidos(null);

        solicitudB.setFechaInicio(Date.valueOf(jornadaDiasMap.get(2).get(4)));
        solicitudB.setFechaFin(Date.valueOf(jornadaDiasMap.get(2).get(6)));
        solicitudB.setDiasPasadoConsumidos(1);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudC.setFechaInicio(Date.valueOf(jornadaDiasMap.get(4).get(0)));
        solicitudC.setFechaFin(Date.valueOf(jornadaDiasMap.get(4).get(2)));
        solicitudC.setDiasPasadoConsumidos(0);
        solicitudC.setDiasPresenteConsumidos(3);

        solicitudD.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudD.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(6)));
        solicitudD.setDiasPasadoConsumidos(null);
        solicitudD.setDiasPresenteConsumidos(4);

        solicitudesList.add(solicitudC);
        solicitudesList.add(solicitudB);
        solicitudesList.add(solicitudA);
        solicitudesList.add(solicitudD);

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(),any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenInvalidDates1WhenCreateVacationRequestThenThrowIntranetException(){

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(2).get(3)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(2).get(4)));
        solicitudA.setDiasPasadoConsumidos(2);
        solicitudA.setDiasPresenteConsumidos(null);

        solicitudesList.add(solicitudA);

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(),any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(),any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenInvalidDates2WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(3).get(1)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(3).get(3)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(3);

        solicitudesList.add(solicitudA);

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenInvalidDates3WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(4).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(4).get(4)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(3);

        solicitudesList.add(solicitudA);

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenInvalidDates4WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(1).get(4)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(1).get(6)));
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(null);

        solicitudesList.add(solicitudA);

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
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

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenSwapDatesWhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(4)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(4);

        solicitudesList.add(solicitudA);

        // WHEN
        Exception exception = null;
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenNullEndDateWhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(1);

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenNullStartDateWhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(1);

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
     * A fechaInicio = null
     */
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenAlreadySelectedDates1WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(4)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(2);

        solicitudB.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(4)));
        solicitudB.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenAlreadySelectedDates2WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(4)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(2);

        solicitudB.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudB.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenAlreadySelectedDates3WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(4)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(2);

        solicitudB.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudB.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(4);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenAlreadySelectedDates4WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(4);

        solicitudB.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudB.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(4)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenAlreadySelectedDatesWhenCreateVacationRequestThenOK() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();
        List<VcSolicitudesVacaciones> solicitudesExistentes = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();
        VcSolicitudesVacaciones solicitudB = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(4);

        solicitudB.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(3)));
        solicitudB.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(4)));
        solicitudB.setDiasPasadoConsumidos(null);
        solicitudB.setDiasPresenteConsumidos(2);

        solicitudesExistentes.add(solicitudA);
        solicitudesList.add(solicitudB);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenMismatchingDaysDates1WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
        solicitudA.setIdEstadoVacaciones(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());
        solicitudA.setDiasPasadoConsumidos(null);
        solicitudA.setDiasPresenteConsumidos(5);

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenMismatchingDaysDates2WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
        solicitudA.setDiasPasadoConsumidos(1);
        solicitudA.setDiasPresenteConsumidos(4);

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenMismatchingDaysDates3WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
        solicitudA.setDiasPasadoConsumidos(4);
        solicitudA.setDiasPresenteConsumidos(0);

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenMismatchingDaysDates4WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
        solicitudA.setDiasPasadoConsumidos(4);
        solicitudA.setDiasPresenteConsumidos(0);

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenMismatchingDaysDates5WhenCreateVacationRequestThenThrowIntranetException() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(4).get(0)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(4).get(2)));
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
    @Ignore // TODO vfernandez: Eliminar etiqueta @Ignore cuando se corrija la parte correspondiente de calendario
    @Test
    public void givenMatchingDaysDates6WhenCreateVacationRequestThenOK() {

        // GIVEN
        List<VcSolicitudesVacaciones> solicitudesList = new ArrayList<>();

        VcSolicitudesVacaciones solicitudA = new VcSolicitudesVacaciones();

        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
        solicitudA.setDiasPasadoConsumidos(3);
        solicitudA.setDiasPresenteConsumidos(1);
        empleadoTest.setVacacionesPasadoNoCaducan(true);

        solicitudesList.add(solicitudA);

        Exception exception = null;

        // WHEN
        try {
            when(equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(any(), any())).thenReturn(new ArrayList<>());
            when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleadoTest);
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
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
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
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
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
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
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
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
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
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
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
        solicitudA.setFechaInicio(Date.valueOf(jornadaDiasMap.get(5).get(2)));
        solicitudA.setFechaFin(Date.valueOf(jornadaDiasMap.get(5).get(5)));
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
            when(calendarioService.getCalendario(any(), any())).thenReturn(calendario);
            when(calendarioService.getFechaCaducidad(any())).thenReturn(Date.valueOf(jornadaDiasMap.get(5).get(0)));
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
        /////////////////////////////////////////////////// CONSULTA ///////////////////////////////////////////////////////

    @Ignore // TODO v: Eliminar etiqueta @Ignore cuando se revisen los test
    @Test
    public void getListEmPeticionesFromRepositoryVacaciones() throws ParseException, IntranetException {
        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(1002);
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados)).thenReturn(listaEmSolicitudesVacaciones);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();

        peticiones.addAll(vacacionesService.getPeticionesVacaciones("2019-04-29 2019-04-30", idsCiaEmpleados, null, 'D'));
        Assert.assertEquals(peticiones, listaEmSolicitudesVacaciones);


    }
    @Ignore
    @Test
    public void getListEmPetcionesForMangerImplementation() throws ParseException, IntranetException {
        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(1002);
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados)).thenReturn(listaEmSolicitudesVacaciones);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();

        peticiones.addAll(vacacionesService.getPeticionesVacacionesManager("2019-04-29 2019-04-30", idsCiaEmpleados, 'D'));
        Assert.assertEquals(peticiones, listaEmSolicitudesVacaciones);


    }

    @Ignore
    @Test
    public void getListPeticionesForPLImplementation() throws ParseException, IntranetException {
        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(1002);
        List<Integer> idsProyectos = new ArrayList<>();
        idsProyectos.add(4344);
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados)).thenReturn(listaEmSolicitudesVacaciones);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();

        peticiones.addAll(vacacionesService.getPeticionesVacacionesPL("2019-04-29 2019-04-30", idsCiaEmpleados, idsProyectos, 'D'));
        Assert.assertEquals(peticiones, listaEmSolicitudesVacaciones);


    }

    @Ignore
    @Test
    public void getPeticionesByIdProject() throws ParseException, IntranetException {
        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(1002);
        List<Integer> idsProyectos = new ArrayList<>();
        idsProyectos.add(4344);
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(solicitudesVacacionesProyectoRepository.getVacationByProjectID(fechaInicio, fechaFin, idsProyectos, idsEstados)).thenReturn(listaEmSolicitudesVacaciones);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();

        peticiones.addAll(vacacionesService.findPeticionesByProjectID(fechaInicio, fechaFin, idsProyectos, idsEstados, "USUARIOTEST"));
        Assert.assertEquals(peticiones, listaEmSolicitudesVacaciones);


    }

    @Ignore
    @Test
    public void getSerializadoresDeVacaciones() {
        /**
         * CONSTANTES SERIALIZACION DE VACACIONES
         *
         */

        String NOMBRE = "nombre";
        String APELLIDO1 = "apellido1";
        String APELLIDO2 = "apellido2";
        String PROYECTOS = "proyectos";
        String FINICIO = "fechaInicio";
        String FFIN = "fechaFin";
        String DESCRIPCION = "descripcion";
        String EMPLEADOS = "empleados";
        String VALORES = "valores";
        String ERRORJSON = "Error al parsear un JSON";
        String CLIENTE = "cliente";
        String NOMBREM = "nombreM";
        String APELLIDO1M = "apellido1M";
        String APELLIDO2M = "apellido2M";
        String ESTADO = "estado";

        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        EmEmpleados emplado = new EmEmpleados();
        emPeticionesVacaciones.setEmpleado(emplado);
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);

        /*
         ************************************************************************
         *************************MOCK DE PROYECTO*******************************
         ************************************************************************
         */
        PrProyectos proyectoMock = new PrProyectos();
        proyectoMock.setId(0);
        proyectoMock.setNombre("FUTURESPACE");
        proyectoMock.setFechaInicio(Date.valueOf("2000-12-01"));
        proyectoMock.setIdCliente(1);
        when(proyectoRepository.getProyecto0()).thenReturn(proyectoMock);
        /*
        MOCK CLIENTE
         */
        ClClientes cliente = new ClClientes();
        cliente.setIdCliente(1);
        cliente.setNombre("FUTURE SPACE");
        cliente.setCif("A81508723");
        //when(proyectoRepository.getProyecto0().getCliente().getNombre()).thenReturn("FUTURE SPACE");
        /*
         ************************************************************************
         *****************CONTENIDO DE LA FUNCION SERIALIZAR VACACIONES**********
         ************************************************************************

         */

        JSONObject objetoPeticiones = new JSONObject();
        Map<EmEmpleados, List<VcSolicitudesVacaciones>> mapaEmpleadoPeticiones = new LinkedHashMap<>();
        //esta parte lo que hace es meter en un mapa de mapas la informacion, para ordenarla por proyecto y empleado
        LocalDate fInicioLocalD = fechaInicio.toLocalDate();
        LocalDate fFinLocalD = fechaFin.toLocalDate();
        /* devolveremos la ingo del protecto 0 (id, descripcion y cliente) */
        PrProyectos proyecto0 = proyectoRepository.getProyecto0();


        for (VcSolicitudesVacaciones peti : listaEmSolicitudesVacaciones) {
            EmEmpleados idEmpleadoAux = peti.getEmpleado();
            if (mapaEmpleadoPeticiones.containsKey(idEmpleadoAux)) {
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            } else {
                mapaEmpleadoPeticiones.put(idEmpleadoAux, new ArrayList<VcSolicitudesVacaciones>());
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            }
        }
        try {
            // en el objeto devolvere la info preparada para imprimir: proyecto, empleados y pet. vacaciones por cada empleado
            JSONObject objetoJson = new JSONObject();
            JSONObject objetoProyecto = new JSONObject();
            objetoProyecto.put("id", proyecto0.getIdProyecto());
            objetoProyecto.put(DESCRIPCION, proyecto0.getNombre());
            objetoProyecto.put(CLIENTE,"FUTURE SPACE");

            JSONArray arrayEmpleados = new JSONArray();

            for (Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado : mapaEmpleadoPeticiones.entrySet()) {
                JSONObject objetoEmpleado = new JSONObject();

                objetoEmpleado.put("id", empleado.getKey().getIdCiaEmpleado());
                objetoEmpleado.put(NOMBRE, empleado.getKey().getNombre());
                objetoEmpleado.put(APELLIDO1, empleado.getKey().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2, empleado.getKey().getSegundoApellido());


                objetoEmpleado.put(NOMBREM, "NOMBRE MANAGER");
                objetoEmpleado.put(APELLIDO1M,"APELLIDO MANAGER");
                objetoEmpleado.put(APELLIDO2M, "SEGUNDO APELLIDO MANGER");

                /* lista con los dias que se han pedido */
                float sumaTotal = 0;
                ArrayList<JSONArray> arrays = obtieneArrays(fInicioLocalD, fFinLocalD, empleado);

                JSONArray arrayHoras = arrays.get(0);
                JSONArray arrayEstados = arrays.get(1);

                for (int i = 0; i < arrayHoras.length(); i++) {
                    if (arrayHoras.getInt(i) != 0) {
                        sumaTotal++;
                        arrayHoras.put(i, 1);
                    }
                }

                arrayHoras.put(sumaTotal);
                insertarPrimeroEnArray(arrayHoras, sumaTotal);
                insertarPrimeroEnArrayString(arrayEstados, "");
                objetoEmpleado.put("peticionesVacaciones", arrayHoras);
                objetoEmpleado.put("estadoPeticiones", arrayEstados);
                arrayEmpleados.put(objetoEmpleado);
            }
            objetoProyecto.put(EMPLEADOS, arrayEmpleados);
            objetoJson.put("0", objetoProyecto);
            objetoPeticiones.put(PROYECTOS, objetoJson);

        } catch (JSONException jsone) {
            Logger log = FsLogManager.getLogger(VacacionesServiceImpl.class);
            log.error(ERRORJSON, jsone);
        }

    }
    private ArrayList<JSONArray> obtieneArrays(LocalDate fInicioLocalD, LocalDate fFinLocalD, Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado) throws JSONException {
        JSONArray arrayHoras = new JSONArray();
        JSONArray arrayEstados = new JSONArray();
        List<Long> idsRechazadoOCancelado = new ArrayList<>();
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones());//13L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones());//14L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones());//15L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());//17L

        //Procedencia es la sede que se desea consultar 1 para Madrid 0 para Cuenca
        Integer procedencia = 1;
        EmEmpleados e = empleado.getKey();

        procedencia=1;


        int cont=0;
        for (LocalDate dia = fInicioLocalD; dia.isBefore(fFinLocalD.plusDays(1)); dia = dia.plusDays(1)) {
            //cada dia de la petición
            arrayHoras.put(0);
            arrayEstados.put("");
            for (VcSolicitudesVacaciones p : empleado.getValue()) {
                /* itero sobre las fechas de la peticion, ya que solo tiene f inicio y fin, y no del dia en si */
                for (LocalDate diaVacac = p.getFechaInicio().toLocalDate(); diaVacac.isBefore(p.getFechaFin().toLocalDate().plusDays(1)); diaVacac = diaVacac.plusDays(1)) {
                    /* si es el mismo dia lo introduzco en el array */
                    if (diaVacac.equals(dia)) {
                        if(arrayEstados.get(cont) !=""){
                            if (!idsRechazadoOCancelado.contains(p.getEstadoVacaciones().getIdEstadoVacaciones())){
                               // if(calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia) == null){
                                    procedencia = 1;
                               // }
                               // arrayHoras.put(cont, calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia).doubleValue());//8 horas a mano, ver si puedo comparar con IH
                                //arrayHoras.put(cont, 8); //8 horas a mano, ver si puedo comparar con IH
                                arrayHoras.put(cont, 8);
                                arrayEstados.put(cont, p.getEstadoVacaciones().getEstado());
                            }
                        } else{
                           // if(calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia) == null){
                                procedencia = 1;
                            //}
                            arrayHoras.put(cont, 8); //8 horas a mano, ver si puedo comparar con IH

                            arrayEstados.put(cont, p.getEstadoVacaciones().getEstado());
                        }
                        break;
                    }
                }
            }
            cont++;
        }

        ArrayList<JSONArray> arrays = new ArrayList<>();
        arrays.add(arrayHoras);
        arrays.add(arrayEstados);
        return arrays;
    }

    public void insertarPrimeroEnArray(JSONArray array, float suma) {
        Logger log = FsLogManager.getLogger(VacacionesServiceImpl.class);
        try {
            int pos = 0;
            // este bucle es para mover todos los objetos una posicion
            for (int i = array.length(); i > pos; i--) {
                array.put(i, array.get(i - 1));
            }
            array.put(pos, suma);
        } catch (JSONException e) {
            log.error("ERROR", e);
        }
    }

    public void insertarPrimeroEnArrayString(JSONArray array, String primero) {
        Logger log = FsLogManager.getLogger(VacacionesServiceImpl.class);
        try {

            int pos = 0;
            // este bucle es para mover todos los objetos una posicion
            for (int i = array.length(); i > pos; i--) {
                array.put(i, array.get(i - 1));
            }
            array.put(pos, primero);
        } catch (JSONException e) {
            log.error("ERROR", e);
        }
    }

    @Ignore
    @Test
    public void testGetValidateByPL() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        ResponseEntity<List<VcSolicitudesVacaciones>> listResponseEntity = vc.getValidateByPL();

    }

    @Ignore
    @Test
    public void testGetValidateByManager() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        ResponseEntity<List<VcSolicitudesVacaciones>> listResponseEntity = vc.getValidateByManager();

    }

    @Ignore
    @Test
    public void testGetValidateByRRHH() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        ResponseEntity<Map<Integer, List<VcSolicitudesVacaciones>>> listResponseEntity = vc.getValidateByRRHH();

    }

    @Ignore
    @Test
    public void testSetHollidaysValidated() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        Integer idSolicitudesVacaciones = 3254;
        Integer idProyecto = null;
        ResponseEntity<Boolean> listResponseEntity = vc.setHollidaysValidated(idSolicitudesVacaciones, idProyecto);

    }

    @Ignore
    @Test
    public void testSetHollidaysRejected() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        Integer idSolicitudesVacaciones = 3254;
        String motivo = "prueba rechazo";
        ResponseEntity<Boolean> listResponseEntity = vc.setHollidaysRejected(idSolicitudesVacaciones, motivo);

    }
}