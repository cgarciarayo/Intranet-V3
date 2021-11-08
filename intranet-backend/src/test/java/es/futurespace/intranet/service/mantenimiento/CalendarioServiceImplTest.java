package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CalendarioOnStartUpCache;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.entity.mantenimiento.calendario.CtTiposDia;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.TiposJornadasRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioServiceImpl;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.managment.*"})
@PrepareForTest({SecurityUtils.class, CalendarioOnStartUpCache.class, AuthoritiesConstants.class})
public class CalendarioServiceImplTest {

    private static final String NOMBRE_JORNADA_NORMAL ="Jornada Normal";
    private static final String NOMBRE_JORNADA_INTENSIVA ="Jornada Intensiva";
    private static final String NOMBRE_JORNADA_REDUCIDA ="Jornada Reducida";
    private static final String NOMBRE_DIA_FUTURE ="Dia Future";
    private static final String NOMBRE_DIA_FESTIVO ="Dia Festivo";

    private static final Integer ID_JORNADA_NORMAL = 1;
    private static final Integer ID_JORNADA_INTENSIVA = 2;
    private static final Integer ID_JORNADA_REDUCIDA = 3;
    private static final Integer ID_DIA_FUTURE = 1;
    private static final Integer ID_DIA_FESTIVO = 2;

    private static final Integer ID_OFICINA_MADRID = 1;
    private static final Integer ID_OFICINA_CUENCA = 2;

    private static final Integer IDCIA_USUARIO_TEST = 0;

    // Mapa de calendario de pruebas, su generación se describe mas adelante
    // Simula un calendario guardado en BD
    // Key = numero de semana;
    // Value = lista de objetos CaCalendarios correspondientes a los dias guardados de esa semana
    private static Map<Integer,List<CaCalendarios>> calendarioTestMap;
    // Mapa de fechas correspondiente al mapa de calendario guardado en BD, facilita la generacion de test
    // Key = numero de semana;
    // Value = Mapa con key -> dia semana y value -> fecha
    private static Map<Integer,Map<DayOfWeek,Date>> datesMap;

    private static CtTiposDia tipoDiaFutureTest;
    private static CtTiposDia tipoDiaFestivoTest;
    private static CaTiposJornadas tipoJornadaNormalTest;
    private static CaTiposJornadas tipoJornadaIntensivaTest;
    private static CaTiposJornadas tipoJornadaReducidaTest;

    @Mock
    private CalendarioRepository calendarioRepository;

    @Mock
    private CalendarioVacacionesRepository calendarioVacacionesRepository;

    @Mock
    private SolicitudesVacacionesRepository solicitudesVacacionesRepository;

    @Mock
    private TiposJornadasRepository tiposJornadasRepository;

    @Mock
    private static CalendarioOnStartUpCache calendarioCache;

    @InjectMocks
    private CalendarioServiceImpl calendarioService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(CalendarioOnStartUpCache.class);
        PowerMockito.mockStatic(SecurityUtils.class);

        calendarioCache = Mockito.mock(CalendarioOnStartUpCache.class);

        ReflectionTestUtils.setField(calendarioService, "calendarioRepository", calendarioRepository);
        ReflectionTestUtils.setField(calendarioService, "tiposJornadasRepository", tiposJornadasRepository);
        ReflectionTestUtils.setField(calendarioService, "calendarioVacacionesRepository", calendarioVacacionesRepository);

        when(SecurityUtils.getCurrentUserUidCia()).thenReturn(IDCIA_USUARIO_TEST);
        when(SecurityUtils.getCurrentUserLogin()).thenReturn(this.getClass().getSimpleName());
        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioCache);

        initClass();
    }

    public static void initClass(){
        calendarioTestMap = new TreeMap<>();
        datesMap = new HashMap<>();

        tipoDiaFutureTest = new CtTiposDia();
        tipoDiaFutureTest.setNombre(NOMBRE_DIA_FUTURE);
        tipoDiaFutureTest.setIdTipoDia(ID_DIA_FUTURE);

        tipoDiaFestivoTest = new CtTiposDia();
        tipoDiaFestivoTest.setNombre(NOMBRE_DIA_FESTIVO);
        tipoDiaFestivoTest.setIdTipoDia(ID_DIA_FESTIVO);

        tipoJornadaNormalTest = new CaTiposJornadas();
        tipoJornadaNormalTest.setIdTipoJornada(ID_JORNADA_NORMAL);
        tipoJornadaNormalTest.setNombre(NOMBRE_JORNADA_NORMAL);
        tipoJornadaNormalTest.setIdOficina(ID_OFICINA_MADRID);
        tipoJornadaNormalTest.setHoras(BigDecimal.valueOf(8));
        tipoJornadaNormalTest.setPeriodoAplicacion(LocalDate.now().getYear()+1);

        tipoJornadaIntensivaTest = new CaTiposJornadas();
        tipoJornadaIntensivaTest.setIdTipoJornada(ID_JORNADA_INTENSIVA);
        tipoJornadaIntensivaTest.setNombre(NOMBRE_JORNADA_INTENSIVA);
        tipoJornadaIntensivaTest.setIdOficina(ID_OFICINA_MADRID);
        tipoJornadaIntensivaTest.setHoras(BigDecimal.valueOf(7.5));
        tipoJornadaIntensivaTest.setPeriodoAplicacion(LocalDate.now().getYear()+1);

        tipoJornadaReducidaTest = new CaTiposJornadas();
        tipoJornadaReducidaTest.setIdTipoJornada(ID_JORNADA_REDUCIDA);
        tipoJornadaReducidaTest.setNombre(NOMBRE_JORNADA_REDUCIDA);
        tipoJornadaReducidaTest.setIdOficina(ID_OFICINA_MADRID);
        tipoJornadaReducidaTest.setHoras(BigDecimal.valueOf(5));
        tipoJornadaReducidaTest.setPeriodoAplicacion(LocalDate.now().getYear()+1);

        generateMaps();
    }

    /** MAPA FINAL DEL CALENDARIO DE PRUEBAS
     * El mes de pruebas cambia según la fecha actual para asi probar mas casos de funcionamiento de calendario
     * Se guardara un calendario de pruebas correspondiente al mes siguiente de la fecha actual + 1 semana extra
     * El calendario de pruebas tendrá este formato
     *
     *      L       M       X       J       V       S       D
     * S1   []      []      []      []      []
     * S2   []      [U]     [E]     I       I
     * S3   R       RE      RU      R       R
     * S4   []      []      []      IE      I
     * S5   []      []      []      IU      I
     *
     * U = Dia Future
     * E = Dia Festivo
     * R = Jornada Reducida
     * I = Jornada Intensiva
     * [] = Jornada Normal (si no contiene dia especia U o E entonces no esta guardado en el mapa)
     *
     * NOTA: como la S1 es la semana de inicio del mes de pruebas, NO estará completa y no se debera usar para las pruebas
     */
    private static void generateMaps(){
        LocalDate inicioMesSiguiente = LocalDate.now().withDayOfMonth(1).plusMonths(1);
        LocalDate fechaPuntero = LocalDate.from(inicioMesSiguiente);
        DayOfWeek diaSemana;
        int semana = 1;
        CaCalendarios calendario;
        List<CaCalendarios> calendarioList = new ArrayList<>();
        Map<DayOfWeek, Date> semanaMap = new HashMap<>();

        while(semana <= 5){
            diaSemana = fechaPuntero.getDayOfWeek();

            // Si la fecha es fin de semana no se guarda nada
            if(!DayOfWeek.SATURDAY.equals(diaSemana) && !DayOfWeek.SUNDAY.equals(diaSemana)) {
                switch (semana) {
                    case 2:     // Semana 2
                        if(DayOfWeek.TUESDAY.equals(diaSemana)){
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaNormalTest);
                            calendario.setIdTipoDia(tipoDiaFutureTest.getIdTipoDia());
                            calendario.setTipoDia(tipoDiaFutureTest);

                            calendarioList.add(calendario);
                        }
                        else if(DayOfWeek.WEDNESDAY.equals(diaSemana)){
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaNormalTest);
                            calendario.setIdTipoDia(tipoDiaFestivoTest.getIdTipoDia());
                            calendario.setTipoDia(tipoDiaFestivoTest);

                            calendarioList.add(calendario);
                        }
                        else if(DayOfWeek.FRIDAY.equals(diaSemana) || DayOfWeek.THURSDAY.equals(diaSemana)){
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaIntensivaTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaIntensivaTest);
                            calendarioList.add(calendario);
                        }
                        break;
                    case 3:     // Semana 3
                        if(DayOfWeek.TUESDAY.equals(diaSemana)){
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaReducidaTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaReducidaTest);
                            calendario.setIdTipoDia(tipoDiaFestivoTest.getIdTipoDia());
                            calendario.setTipoDia(tipoDiaFestivoTest);

                            calendarioList.add(calendario);
                        }
                        else if(DayOfWeek.WEDNESDAY.equals(diaSemana)){
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaReducidaTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaReducidaTest);
                            calendario.setIdTipoDia(tipoDiaFutureTest.getIdTipoDia());
                            calendario.setTipoDia(tipoDiaFutureTest);

                            calendarioList.add(calendario);
                        }
                        else{
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaReducidaTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaReducidaTest);

                            calendarioList.add(calendario);
                        }
                        break;
                    case 4:
                        if(DayOfWeek.THURSDAY.equals(diaSemana)){
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaIntensivaTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaIntensivaTest);
                            calendario.setIdTipoDia(tipoDiaFestivoTest.getIdTipoDia());
                            calendario.setTipoDia(tipoDiaFestivoTest);

                            calendarioList.add(calendario);
                        }
                        else if(DayOfWeek.FRIDAY.equals(diaSemana)){
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaIntensivaTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaIntensivaTest);

                            calendarioList.add(calendario);
                        }
                        break;
                    case 5:
                        if(DayOfWeek.THURSDAY.equals(diaSemana)){
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaIntensivaTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaIntensivaTest);
                            calendario.setIdTipoDia(tipoDiaFutureTest.getIdTipoDia());
                            calendario.setTipoDia(tipoDiaFutureTest);

                            calendarioList.add(calendario);
                        }
                        else if(DayOfWeek.FRIDAY.equals(diaSemana)){
                            calendario = new CaCalendarios();
                            calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                            calendario.setIdTipoJornada(tipoJornadaIntensivaTest.getIdTipoJornada());
                            calendario.setTipoJornada(tipoJornadaIntensivaTest);

                            calendarioList.add(calendario);
                        }
                        break;
                    default:
                        break;
                }
            }

            semanaMap.put(diaSemana,Date.valueOf(fechaPuntero));

            if(DayOfWeek.SUNDAY.equals(diaSemana)){
                calendarioTestMap.put(semana, calendarioList);
                datesMap.put(semana,semanaMap);
                semanaMap = new HashMap<>();
                calendarioList = new ArrayList<>();
                semana++;
            }

            fechaPuntero = fechaPuntero.plusDays(1);
        }
    }

    /*+++++++++++++++++++++++++++++++++++++++++++++ TIPOS JORNADA ++++++++++++++++++++++++++++++++++++++++++++++++++++*/
    @Test
    public void givenValidOfficeAndYearWhenGettingWorkdayTypesThenOk() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        tiposJornadasList.add(tipoJornadaNormalTest);
        tiposJornadasList.add(tipoJornadaIntensivaTest);
        tiposJornadasList.add(tipoJornadaReducidaTest);

        when(calendarioCache.findWorkdayTypesByIdOfficeAndYear(any(),any())).thenReturn(tiposJornadasList);

        //When
        Exception exception = null;
        List<CaTiposJornadas> result = null;
        try {
            result = calendarioService.getWorkdayTypesByIdOfficeAndYear(ID_OFICINA_MADRID, LocalDate.now().getYear()+1);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(tiposJornadasList, result);
    }

    @Test
    public void givenInvalidOfficeWhenGettingWorkdayTypesThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        tiposJornadasList.add(tipoJornadaNormalTest);
        tiposJornadasList.add(tipoJornadaIntensivaTest);
        tiposJornadasList.add(tipoJornadaReducidaTest);

        when(calendarioCache.findWorkdayTypesByIdOfficeAndYear(any(),any())).thenReturn(tiposJornadasList);

        //When
        Exception exception = null;
        try {
            calendarioService.getWorkdayTypesByIdOfficeAndYear(999, LocalDate.now().getYear()+1);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenInvalidYearWhenGettingWorkdayTypesThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        tiposJornadasList.add(tipoJornadaNormalTest);
        tiposJornadasList.add(tipoJornadaIntensivaTest);
        tiposJornadasList.add(tipoJornadaReducidaTest);

        when(calendarioCache.findWorkdayTypesByIdOfficeAndYear(any(),any())).thenReturn(tiposJornadasList);

        //When
        Exception exception = null;
        try {
            calendarioService.getWorkdayTypesByIdOfficeAndYear(ID_OFICINA_MADRID, 2000);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenValidWorkdayTypesWhenSaveThenOk() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        for(int i=0; i<3; i++){
            switch (i){
                case 0:
                    tipoJornadaNew.setHoras(BigDecimal.TEN);
                    tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
                    tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
                    tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);
                    break;
                case 1:
                    tipoJornadaNew.setHoras(BigDecimal.ONE);
                    tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
                    tipoJornadaNew.setNombre(NOMBRE_JORNADA_REDUCIDA);
                    tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);
                    break;
                case 2:
                    tipoJornadaNew.setHoras(BigDecimal.valueOf(4.58));
                    tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
                    tipoJornadaNew.setNombre(NOMBRE_JORNADA_INTENSIVA);
                    tipoJornadaNew.setIdOficina(ID_OFICINA_CUENCA);
                    break;
            }

            tiposJornadasList.add(tipoJornadaNew);
        }

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any())).thenReturn(null);
        when(tiposJornadasRepository.saveAndFlush(any()))
                .thenReturn(tiposJornadasList.get(0))
                .thenReturn(tiposJornadasList.get(1))
                .thenReturn(tiposJornadasList.get(2));

        //When
        Exception exception = null;
        List<CaTiposJornadas> result = null;
        try {
            result = calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(tiposJornadasList, result);
    }
    @Test
    public void givenValidWorkdayTypesWhenUpdateThenOk() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        for(int i=0; i<3; i++){
            switch (i){
                case 0:
                    tipoJornadaNew.setHoras(BigDecimal.TEN);
                    tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
                    tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
                    tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);
                    break;
                case 1:
                    tipoJornadaNew.setHoras(BigDecimal.ONE);
                    tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
                    tipoJornadaNew.setNombre(NOMBRE_JORNADA_REDUCIDA);
                    tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);
                    break;
                case 2:
                    tipoJornadaNew.setHoras(BigDecimal.valueOf(4.58));
                    tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
                    tipoJornadaNew.setNombre(NOMBRE_JORNADA_INTENSIVA);
                    tipoJornadaNew.setIdOficina(ID_OFICINA_CUENCA);
                    break;
            }

            tiposJornadasList.add(tipoJornadaNew);
        }

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(tiposJornadasList.get(0))
                .thenReturn(tiposJornadasList.get(1))
                .thenReturn(tiposJornadasList.get(2));
        when(tiposJornadasRepository.getOne(any()))
                .thenReturn(tiposJornadasList.get(0))
                .thenReturn(tiposJornadasList.get(1))
                .thenReturn(tiposJornadasList.get(2));

        //When
        Exception exception = null;
        List<CaTiposJornadas> result = null;
        try {
            result = calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(tiposJornadasList, result);
    }

    @Test
    public void givenValidWorkdayTypesWhenSaveAndUpdateThenOk() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        for(int i=0; i<3; i++){
            switch (i){
                case 0:
                    tipoJornadaNew.setHoras(BigDecimal.TEN);
                    tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
                    tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
                    tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);
                    break;
                case 1:
                    tipoJornadaNew.setHoras(BigDecimal.ONE);
                    tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
                    tipoJornadaNew.setNombre(NOMBRE_JORNADA_REDUCIDA);
                    tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);
                    break;
                case 2:
                    tipoJornadaNew.setHoras(BigDecimal.valueOf(4.58));
                    tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
                    tipoJornadaNew.setNombre(NOMBRE_JORNADA_INTENSIVA);
                    tipoJornadaNew.setIdOficina(ID_OFICINA_CUENCA);
                    break;
            }

            tiposJornadasList.add(tipoJornadaNew);
        }

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(tiposJornadasList.get(0))
                .thenReturn(null)
                .thenReturn(tiposJornadasList.get(2));
        when(tiposJornadasRepository.getOne(any()))
                .thenReturn(tiposJornadasList.get(0))
                .thenReturn(tiposJornadasList.get(2));
        when(tiposJornadasRepository.saveAndFlush(any()))
                .thenReturn(tiposJornadasList.get(1));

        //When
        Exception exception = null;
        List<CaTiposJornadas> result = null;
        try {
            result = calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(tiposJornadasList, result);
    }

    @Test
    public void givenNullWorkdayTypeWhenSaveThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        tiposJornadasList.add(null);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(null);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenNullWorkdayTypeNameWhenSaveThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        tipoJornadaNew.setHoras(BigDecimal.TEN);
        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
        tipoJornadaNew.setNombre(null);
        tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);

        tiposJornadasList.add(tipoJornadaNew);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(null);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenInvalidWorkdayTypeNameWhenSaveThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        tipoJornadaNew.setHoras(BigDecimal.TEN);
        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
        tipoJornadaNew.setNombre("Jornada Invalida");
        tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);

        tiposJornadasList.add(tipoJornadaNew);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(null);
        when(tiposJornadasRepository.saveAndFlush(any()))
                .thenReturn(tiposJornadasList.get(0));

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenNullWorkdayTypeHoursWhenSaveThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        tipoJornadaNew.setHoras(null);
        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
        tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
        tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);

        tiposJornadasList.add(tipoJornadaNew);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(null);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenInvalidWorkdayTypeHoursWhenSaveThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        tipoJornadaNew.setHoras(BigDecimal.valueOf(24.01));
        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
        tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
        tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);

        tiposJornadasList.add(tipoJornadaNew);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(null);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenNullWorkdayTypeOfficeWhenSaveThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        tipoJornadaNew.setHoras(BigDecimal.TEN);
        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
        tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
        tipoJornadaNew.setIdOficina(null);

        tiposJornadasList.add(tipoJornadaNew);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(null);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenInvalidWorkdayTypeOfficeWhenSaveThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        tipoJornadaNew.setHoras(BigDecimal.TEN);
        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
        tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
        tipoJornadaNew.setIdOficina(999);

        tiposJornadasList.add(tipoJornadaNew);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(null);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenNullWorkdayTypeYearWhenSaveThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        tipoJornadaNew.setHoras(BigDecimal.TEN);
        tipoJornadaNew.setPeriodoAplicacion(null);
        tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
        tipoJornadaNew.setIdOficina(ID_OFICINA_CUENCA);

        tiposJornadasList.add(tipoJornadaNew);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(null);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenInvalidWorkdayTypeYearWhenSaveThenThrowException() {
        //Given
        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        tipoJornadaNew.setHoras(BigDecimal.TEN);
        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear()-1);
        tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
        tipoJornadaNew.setIdOficina(ID_OFICINA_CUENCA);

        tiposJornadasList.add(tipoJornadaNew);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),any()))
                .thenReturn(tipoJornadaNormalTest);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    /*+++++++++++++++++++++++++++++++++++++++++++++ DATOS VACACIONES ++++++++++++++++++++++++++++++++++++++++++++++++++*/
    @Test
    public void givenValidOfficeAndYearWhenGettingVacationDataThenOk() {
        //Given
        CaCalendariosVacaciones datosVacaciones = new CaCalendariosVacaciones();
        LocalDate date = LocalDate.of(LocalDate.now().getYear()+1,
                LocalDate.now().getMonth(), LocalDate.now().getDayOfMonth());

        datosVacaciones.setDiasVacaciones(22);
        datosVacaciones.setPeriodoAplicacion(date.getYear());
        datosVacaciones.setFechaCaducidad(Date.valueOf(date));

        when(calendarioCache.findVacationCalendarByYear(any())).thenReturn(datosVacaciones);

        //When
        Exception exception = null;
        CaCalendariosVacaciones result = null;
        try {
            result = calendarioService.getVacationDataByIdOfficeAndYear(ID_OFICINA_MADRID,LocalDate.now().getYear());
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(datosVacaciones, result);
    }


    @Test
    public void givenValidVacationDataWhenSaveVacationDataThenOk() {
        //Given
        CaCalendariosVacaciones datosVacaciones = new CaCalendariosVacaciones();
        LocalDate date = LocalDate.of(LocalDate.now().getYear()+1,
                LocalDate.now().getMonth(), LocalDate.now().getDayOfMonth());

        datosVacaciones.setDiasVacaciones(22);
        datosVacaciones.setPeriodoAplicacion(date.getYear());
        datosVacaciones.setFechaCaducidad(Date.valueOf(date));

        when(calendarioCache.findVacationCalendarByYear(any())).thenReturn(null).thenReturn(datosVacaciones);

        //When
        Exception exception = null;
        CaCalendariosVacaciones result = null;
        try {
            result = calendarioService.saveOrUpdateVacationData(datosVacaciones);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(datosVacaciones, result);
    }

    @Test
    public void givenValidVacationDataWhenUpdateVacationDataThenOk() {
        //Given
        LocalDate date = LocalDate.of(LocalDate.now().getYear()+1,
                LocalDate.now().getMonth(), LocalDate.now().getDayOfMonth());

        CaCalendariosVacaciones datosVacacionesOld = new CaCalendariosVacaciones();
        datosVacacionesOld.setDiasVacaciones(20);
        datosVacacionesOld.setPeriodoAplicacion(date.getYear());
        datosVacacionesOld.setFechaCaducidad(Date.valueOf(date));

        CaCalendariosVacaciones datosVacacionesNew = new CaCalendariosVacaciones();
        datosVacacionesNew.setDiasVacaciones(22);
        datosVacacionesNew.setPeriodoAplicacion(date.getYear());
        datosVacacionesNew.setFechaCaducidad(Date.valueOf(date.plusDays(1)));

        when(calendarioCache.findVacationCalendarByYear(any()))
                .thenReturn(datosVacacionesOld).thenReturn(datosVacacionesNew);

        //When
        Exception exception = null;
        CaCalendariosVacaciones result = null;
        try {
            result = calendarioService.saveOrUpdateVacationData(datosVacacionesNew);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(datosVacacionesNew, result);
    }

    @Test
    public void givenNullWhenUpdateVacationDataThenThrowException() {
        //Given
        LocalDate date = LocalDate.of(LocalDate.now().getYear()+1,
                LocalDate.now().getMonth(), LocalDate.now().getDayOfMonth());

        CaCalendariosVacaciones datosVacacionesOld = new CaCalendariosVacaciones();
        datosVacacionesOld.setDiasVacaciones(20);
        datosVacacionesOld.setPeriodoAplicacion(date.getYear());
        datosVacacionesOld.setFechaCaducidad(Date.valueOf(date));

        when(calendarioCache.findVacationCalendarByYear(any()))
                .thenReturn(datosVacacionesOld);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateVacationData(null);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenNullYearWhenUpdateVacationDataThenThrowException() {
        //Given
        LocalDate date = LocalDate.of(LocalDate.now().getYear()+1,
                LocalDate.now().getMonth(), LocalDate.now().getDayOfMonth());

        CaCalendariosVacaciones datosVacacionesOld = new CaCalendariosVacaciones();
        datosVacacionesOld.setPeriodoAplicacion(date.getYear());
        datosVacacionesOld.setDiasVacaciones(20);
        datosVacacionesOld.setFechaCaducidad(Date.valueOf(date));

        CaCalendariosVacaciones datosVacacionesNew = new CaCalendariosVacaciones();
        datosVacacionesNew.setPeriodoAplicacion(null);
        datosVacacionesNew.setDiasVacaciones(22);
        datosVacacionesNew.setFechaCaducidad(Date.valueOf(date.plusDays(1)));

        when(calendarioCache.findVacationCalendarByYear(any())).thenReturn(datosVacacionesOld);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateVacationData(datosVacacionesNew);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenInvalidYearWhenUpdateVacationDataThenThrowException() {
        //Given
        LocalDate date = LocalDate.of(LocalDate.now().getYear()+1,
                LocalDate.now().getMonth(), LocalDate.now().getDayOfMonth());

        CaCalendariosVacaciones datosVacacionesOld = new CaCalendariosVacaciones();
        datosVacacionesOld.setPeriodoAplicacion(date.getYear());
        datosVacacionesOld.setDiasVacaciones(20);
        datosVacacionesOld.setFechaCaducidad(Date.valueOf(date));

        CaCalendariosVacaciones datosVacacionesNew = new CaCalendariosVacaciones();
        datosVacacionesNew.setPeriodoAplicacion(LocalDate.now().getYear());
        datosVacacionesNew.setDiasVacaciones(22);
        datosVacacionesNew.setFechaCaducidad(Date.valueOf(date.plusDays(1)));

        when(calendarioCache.findVacationCalendarByYear(any())).thenReturn(datosVacacionesOld);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateVacationData(datosVacacionesNew);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenInvalidExpirationDateWhenUpdateVacationDataThenThrowException1() {
        //Given
        CaCalendariosVacaciones datosVacacionesOld = new CaCalendariosVacaciones();
        datosVacacionesOld.setPeriodoAplicacion(LocalDate.now().getYear());
        datosVacacionesOld.setDiasVacaciones(20);
        datosVacacionesOld.setFechaCaducidad(Date.valueOf(LocalDate.now().plusDays(7)));

        CaCalendariosVacaciones datosVacacionesNew = new CaCalendariosVacaciones();
        datosVacacionesNew.setPeriodoAplicacion(LocalDate.now().getYear());
        datosVacacionesNew.setFechaCaducidad(Date.valueOf(LocalDate.now().minusDays(1)));

        when(calendarioCache.findVacationCalendarByYear(any())).thenReturn(datosVacacionesOld);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateVacationData(datosVacacionesNew);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenInvalidExpirationDateWhenUpdateVacationDataThenThrowException2() {
        //Given
        CaCalendariosVacaciones datosVacacionesOld = new CaCalendariosVacaciones();
        datosVacacionesOld.setPeriodoAplicacion(LocalDate.now().getYear());
        datosVacacionesOld.setDiasVacaciones(20);
        datosVacacionesOld.setFechaCaducidad(Date.valueOf(LocalDate.now().minusDays(1)));

        CaCalendariosVacaciones datosVacacionesNew = new CaCalendariosVacaciones();
        datosVacacionesNew.setPeriodoAplicacion(LocalDate.now().getYear());
        datosVacacionesNew.setFechaCaducidad(Date.valueOf(LocalDate.now().plusDays(7)));

        when(calendarioCache.findVacationCalendarByYear(any())).thenReturn(datosVacacionesOld);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateVacationData(datosVacacionesNew);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenInvalidVacationDaysWhenUpdateVacationDataThenThrowException1() {
        //Given
        LocalDate date = LocalDate.of(LocalDate.now().getYear()+1,
                LocalDate.now().getMonth(), LocalDate.now().getDayOfMonth());

        CaCalendariosVacaciones datosVacacionesOld = new CaCalendariosVacaciones();
        datosVacacionesOld.setPeriodoAplicacion(date.getYear());
        datosVacacionesOld.setDiasVacaciones(20);
        datosVacacionesOld.setFechaCaducidad(Date.valueOf(LocalDate.now()));

        CaCalendariosVacaciones datosVacacionesNew = new CaCalendariosVacaciones();
        datosVacacionesNew.setPeriodoAplicacion(date.getYear());
        datosVacacionesNew.setDiasVacaciones(-1);

        when(calendarioCache.findVacationCalendarByYear(any())).thenReturn(datosVacacionesOld);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateVacationData(datosVacacionesNew);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    @Test
    public void givenInvalidVacationDaysWhenUpdateVacationDataThenThrowException2() {
        //Given
        CaCalendariosVacaciones datosVacacionesOld = new CaCalendariosVacaciones();
        datosVacacionesOld.setPeriodoAplicacion(LocalDate.now().getYear());
        datosVacacionesOld.setDiasVacaciones(20);
        datosVacacionesOld.setFechaCaducidad(Date.valueOf(LocalDate.now()));

        CaCalendariosVacaciones datosVacacionesNew = new CaCalendariosVacaciones();
        datosVacacionesNew.setPeriodoAplicacion(LocalDate.now().getYear());
        datosVacacionesNew.setDiasVacaciones(22);

        when(calendarioCache.findVacationCalendarByYear(any())).thenReturn(datosVacacionesOld);

        //When
        Exception exception = null;
        try {
            calendarioService.saveOrUpdateVacationData(datosVacacionesNew);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), IntranetException.class);
    }

    /*+++++++++++++++++++++++++++++++++++++++++++++ EVENTOS DE CALENDARIO *****+++++++++++++++++++++++++++++++++++++++*/
    @Test
    public void givenValidOfficeAndYearWhenGettingCalendarThenOk() {
        //Given
        List<CaCalendarios> calendariosList = new ArrayList<>();
        for(List<CaCalendarios> list : calendarioTestMap.values()){
            calendariosList.addAll(list);
        }

        when(calendarioCache.findCalendarByOfficeAndYear(any(),any())).thenReturn(calendariosList);

        //When
        Exception exception = null;
        List<CaCalendarios> result = new ArrayList<>();
        try {
            result = calendarioService.getCalendarByIdOfficeAndYear(ID_OFICINA_MADRID, LocalDate.now().getYear());
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertEquals(calendariosList,result);
        }
    }
    /**
     *      L       M       X       J       V       S       D
     * S1   []      []      []      []      []
     * S2   []      [U]     [E]     I       I
     * S3   R       RE      RU      R       R
     * S4   [x]     [x]     [x]      IE      I
     * S5   []      [x]     [x]      IU      I
     *
     * x = eventos de calendario a guardar
     */
    @Test
    public void givenValidCalendarsWhenSaveThenOk() {
        //Given
        List<CaCalendarios> calendarioList = new ArrayList<>();

        CaCalendarios calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(4).get(DayOfWeek.MONDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaIntensivaTest);
        calendarioAuxA.setTipoDia(tipoDiaFutureTest);

        CaCalendarios calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(4).get(DayOfWeek.TUESDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxB.setTipoDia(tipoDiaFestivoTest);

        CaCalendarios calendarioAuxC = new CaCalendarios();
        calendarioAuxC.setFechaCalendario(datesMap.get(4).get(DayOfWeek.WEDNESDAY));
        calendarioAuxC.setTipoJornada(tipoJornadaIntensivaTest);

        CaCalendarios calendarioAuxD = new CaCalendarios();
        calendarioAuxD.setFechaCalendario(datesMap.get(5).get(DayOfWeek.MONDAY));
        calendarioAuxD.setTipoJornada(tipoJornadaIntensivaTest);

        CaCalendarios calendarioAuxE = new CaCalendarios();
        calendarioAuxE.setFechaCalendario(datesMap.get(5).get(DayOfWeek.TUESDAY));
        calendarioAuxE.setTipoJornada(tipoJornadaReducidaTest);

        CaCalendarios calendarioAuxF = new CaCalendarios();
        calendarioAuxF.setFechaCalendario(datesMap.get(5).get(DayOfWeek.WEDNESDAY));
        calendarioAuxF.setTipoJornada(tipoJornadaReducidaTest);

        calendarioList.add(calendarioAuxA);
        calendarioList.add(calendarioAuxB);
        calendarioList.add(calendarioAuxC);
        calendarioList.add(calendarioAuxD);
        calendarioList.add(calendarioAuxE);
        calendarioList.add(calendarioAuxF);

        /* Generacion de lista con resultado esperado de la operacion */
        List<CaCalendarios> calendarioExpectedList = new ArrayList<>();
        calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(4).get(DayOfWeek.MONDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxA.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());
        calendarioAuxA.setTipoDia(tipoDiaFutureTest);
        calendarioAuxA.setIdTipoDia(tipoDiaFutureTest.getIdTipoDia());
        calendarioAuxA.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(4).get(DayOfWeek.TUESDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxB.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());
        calendarioAuxB.setTipoDia(tipoDiaFestivoTest);
        calendarioAuxB.setIdTipoDia(tipoDiaFestivoTest.getIdTipoDia());
        calendarioAuxB.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        calendarioAuxC = new CaCalendarios();
        calendarioAuxC.setFechaCalendario(datesMap.get(4).get(DayOfWeek.WEDNESDAY));
        calendarioAuxC.setTipoJornada(tipoJornadaIntensivaTest);
        calendarioAuxC.setIdTipoJornada(tipoJornadaIntensivaTest.getIdTipoJornada());
        calendarioAuxC.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        calendarioAuxD = new CaCalendarios();
        calendarioAuxD.setFechaCalendario(datesMap.get(5).get(DayOfWeek.MONDAY));
        calendarioAuxD.setTipoJornada(tipoJornadaIntensivaTest);
        calendarioAuxD.setIdTipoJornada(tipoJornadaIntensivaTest.getIdTipoJornada());
        calendarioAuxD.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        calendarioAuxE = new CaCalendarios();
        calendarioAuxE.setFechaCalendario(datesMap.get(5).get(DayOfWeek.TUESDAY));
        calendarioAuxE.setTipoJornada(tipoJornadaReducidaTest);
        calendarioAuxE.setIdTipoJornada(tipoJornadaReducidaTest.getIdTipoJornada());
        calendarioAuxE.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        calendarioAuxF = new CaCalendarios();
        calendarioAuxF.setFechaCalendario(datesMap.get(5).get(DayOfWeek.WEDNESDAY));
        calendarioAuxF.setTipoJornada(tipoJornadaReducidaTest);
        calendarioAuxF.setIdTipoJornada(tipoJornadaReducidaTest.getIdTipoJornada());
        calendarioAuxF.setIdCiaUsuarioAlta(IDCIA_USUARIO_TEST);

        calendarioExpectedList.add(calendarioAuxA);
        calendarioExpectedList.add(calendarioAuxB);
        calendarioExpectedList.add(calendarioAuxC);
        calendarioExpectedList.add(calendarioAuxD);
        calendarioExpectedList.add(calendarioAuxE);
        calendarioExpectedList.add(calendarioAuxF);

        /* Redireciones de flujo */
        when(calendarioCache.findCalendarByOfficeAndDate(any(),any())).thenReturn(null);
        when(calendarioCache.findWorkdayTypeOfDate(any(),any())).thenReturn(tipoJornadaNormalTest);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_NORMAL))).thenReturn(tipoJornadaNormalTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_INTENSIVA))).thenReturn(tipoJornadaIntensivaTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_REDUCIDA))).thenReturn(tipoJornadaReducidaTest);

        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FESTIVO)).thenReturn(tipoDiaFestivoTest);
        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FUTURE)).thenReturn(tipoDiaFutureTest);
        solicitudesVacacionesRepository.findActiveVacationRequestByIdOfficeBetweenDates(calendarioAuxA.getTipoJornada().getIdOficina(),calendarioAuxA.getFechaCalendario());
        //When
        Exception exception = null;
        List<CaCalendarios> result = null;

        try {
            result = calendarioService.saveOrUpdateCalendar(calendarioList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }

        //Then
        Assert.assertNull(exception);
        Assert.assertEquals(calendarioExpectedList, result);
    }

    /**
     *      L       M       X       J       V       S       D
     * S1   []      []      []      []      []
     * S2   []      [U]     [E]     xI       I
     * S3   R       RE      RU      xR       R
     * S4   []      []      []      IE      I
     * S5   []      []      []      IU      I
     *
     * x = eventos de calendairo a guardar
     */
    @Test
    public void givenValidCalendarWhenUpdateWorkdayTypeWithoutSpecialDayThenOk() {
        //Given
        List<CaCalendarios> calendarioAuxList = new ArrayList<>();
        List<CaCalendarios> calendarioResultList = new ArrayList<>();

        CaCalendarios calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(2).get(DayOfWeek.THURSDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaReducidaTest);

        CaCalendarios calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(3).get(DayOfWeek.THURSDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaIntensivaTest);

        calendarioAuxList.add(calendarioAuxA);
        calendarioAuxList.add(calendarioAuxB);

        when(calendarioCache.findCalendarByOfficeAndDate(any(),any()))
                .thenReturn(calendarioTestMap.get(2).get(2))
                .thenReturn(calendarioTestMap.get(3).get(3));
        when(calendarioCache.findWorkdayTypeOfDate(any(),any()))
                .thenReturn(tipoJornadaReducidaTest)
                .thenReturn(tipoJornadaIntensivaTest);

        /* Generacion de lista con resultado esperado */
        calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(2).get(DayOfWeek.THURSDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaReducidaTest);
        calendarioAuxA.setIdTipoJornada(tipoJornadaReducidaTest.getIdTipoJornada());
        calendarioAuxA.setIdCiaUsuarioModi(IDCIA_USUARIO_TEST);

        calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(3).get(DayOfWeek.THURSDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaIntensivaTest);
        calendarioAuxB.setIdTipoJornada(tipoJornadaIntensivaTest.getIdTipoJornada());
        calendarioAuxB.setIdCiaUsuarioModi(IDCIA_USUARIO_TEST);

        calendarioResultList.add(calendarioAuxA);
        calendarioResultList.add(calendarioAuxB);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_NORMAL))).thenReturn(tipoJornadaNormalTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_INTENSIVA))).thenReturn(tipoJornadaIntensivaTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_REDUCIDA))).thenReturn(tipoJornadaReducidaTest);

        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FESTIVO)).thenReturn(tipoDiaFestivoTest);
        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FUTURE)).thenReturn(tipoDiaFutureTest);
        solicitudesVacacionesRepository.findActiveVacationRequestByIdOfficeBetweenDates(calendarioAuxA.getTipoJornada().getIdOficina(),calendarioAuxA.getFechaCalendario());
        //When
        Exception exception = null;
        List<CaCalendarios> result = null;

        try {
            result = calendarioService.saveOrUpdateCalendar(calendarioAuxList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertEquals(calendarioResultList, result);
        }
    }

    /**
     *      L       M       X       J       V       S       D
     * S1   []      []      []      []      []
     * S2   []      [U]     [E]     I       I
     * S3   R       RE      xRU      R       R
     * S4   []      []      []      xIE      I
     * S5   []      []      []      IU      I
     *
     * x = eventos de calendario a guardar
     */
    @Test
    public void givenValidCalendarWhenUpdateWorkdayTypeWithSpecialDayThenOk() {
        //Given
        List<CaCalendarios> calendarioAuxList = new ArrayList<>();
        List<CaCalendarios> calendarioResultList = new ArrayList<>();

        CaCalendarios calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(3).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);

        CaCalendarios calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(4).get(DayOfWeek.THURSDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaNormalTest);

        calendarioAuxList.add(calendarioAuxA);
        calendarioAuxList.add(calendarioAuxB);

        /* Generacion de lista con resultado esperado */
        calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(3).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxA.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());
        calendarioAuxA.setTipoDia(tipoDiaFutureTest);
        calendarioAuxA.setIdTipoDia(tipoDiaFutureTest.getIdTipoDia());
        calendarioAuxA.setIdCiaUsuarioModi(IDCIA_USUARIO_TEST);

        calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(4).get(DayOfWeek.THURSDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxB.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());
        calendarioAuxB.setTipoDia(tipoDiaFestivoTest);
        calendarioAuxB.setIdTipoDia(tipoDiaFestivoTest.getIdTipoDia());
        calendarioAuxB.setIdCiaUsuarioModi(IDCIA_USUARIO_TEST);

        calendarioResultList.add(calendarioAuxA);
        calendarioResultList.add(calendarioAuxB);

        when(calendarioCache.findCalendarByOfficeAndDate(any(),any()))
                .thenReturn(calendarioTestMap.get(3).get(2))
                .thenReturn(calendarioTestMap.get(4).get(0));

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_NORMAL))).thenReturn(tipoJornadaNormalTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_INTENSIVA))).thenReturn(tipoJornadaIntensivaTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_REDUCIDA))).thenReturn(tipoJornadaReducidaTest);

        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FESTIVO)).thenReturn(tipoDiaFestivoTest);
        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FUTURE)).thenReturn(tipoDiaFutureTest);
        solicitudesVacacionesRepository.findActiveVacationRequestByIdOfficeBetweenDates(calendarioAuxA.getTipoJornada().getIdOficina(),calendarioAuxA.getFechaCalendario());

        //When
        Exception exception = null;
        List<CaCalendarios> result = null;

        try {
            result = calendarioService.saveOrUpdateCalendar(calendarioAuxList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertEquals(calendarioResultList, result);
        }
    }

    /**
     *      L       M       X       J       V       S       D
     * S1   []      []      []      []      []
     * S2   []      [U]     [xE]     I       I
     * S3   R       RE      RxU      R       R
     * S4   []      []      []      IE      I
     * S5   []      []      []      IU      I
     *
     * x = eventos de calendario a guardar
     */
    @Test
    public void givenValidCalendarWhenUpdateSpecialDayThenOk() {
        //Given
        List<CaCalendarios> calendarioAuxList = new ArrayList<>();
        List<CaCalendarios> calendarioResultList = new ArrayList<>();

        CaCalendarios calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(2).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxA.setTipoDia(tipoDiaFutureTest);

        CaCalendarios calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(3).get(DayOfWeek.WEDNESDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxB.setTipoDia(tipoDiaFestivoTest);

        calendarioAuxList.add(calendarioAuxA);
        calendarioAuxList.add(calendarioAuxB);

        /* Generacion de lista con resultado esperado */
        calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(2).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxA.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());
        calendarioAuxA.setTipoDia(tipoDiaFutureTest);
        calendarioAuxA.setIdTipoDia(tipoDiaFutureTest.getIdTipoDia());
        calendarioAuxA.setIdCiaUsuarioModi(IDCIA_USUARIO_TEST);

        calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(3).get(DayOfWeek.WEDNESDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaReducidaTest);
        calendarioAuxB.setIdTipoJornada(tipoJornadaReducidaTest.getIdTipoJornada());
        calendarioAuxB.setTipoDia(tipoDiaFestivoTest);
        calendarioAuxB.setIdTipoDia(tipoDiaFestivoTest.getIdTipoDia());
        calendarioAuxB.setIdCiaUsuarioModi(IDCIA_USUARIO_TEST);

        calendarioResultList.add(calendarioAuxA);
        calendarioResultList.add(calendarioAuxB);

        when(calendarioCache.findCalendarByOfficeAndDate(any(),any()))
                .thenReturn(calendarioTestMap.get(2).get(1))
                .thenReturn(calendarioTestMap.get(3).get(2));

        when(calendarioCache.findWorkdayTypeOfDate(any(), eq(datesMap.get(2).get(DayOfWeek.WEDNESDAY))))
                .thenReturn(tipoJornadaNormalTest);
        when(calendarioCache.findWorkdayTypeOfDate(any(), eq(datesMap.get(3).get(DayOfWeek.WEDNESDAY))))
                .thenReturn(tipoJornadaReducidaTest);

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_NORMAL))).thenReturn(tipoJornadaNormalTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_INTENSIVA))).thenReturn(tipoJornadaIntensivaTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_REDUCIDA))).thenReturn(tipoJornadaReducidaTest);

        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FESTIVO)).thenReturn(tipoDiaFestivoTest);
        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FUTURE)).thenReturn(tipoDiaFutureTest);
        solicitudesVacacionesRepository.findActiveVacationRequestByIdOfficeBetweenDates(calendarioAuxA.getTipoJornada().getIdOficina(),calendarioAuxA.getFechaCalendario());

        //When
        Exception exception = null;
        List<CaCalendarios> result = null;

        try {
            result = calendarioService.saveOrUpdateCalendar(calendarioAuxList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertEquals(calendarioResultList, result);
        }
    }

    @Test
    public void givenInvalidWorkdayNameWhenUpdateCalendarThenThrowException() {
        //Given
        List<CaCalendarios> calendarioAuxList = new ArrayList<>();
        CaTiposJornadas tipoJornadaAux = new CaTiposJornadas();
        tipoJornadaAux.setHoras(BigDecimal.TEN);
        tipoJornadaAux.setIdOficina(ID_OFICINA_MADRID);
        tipoJornadaAux.setNombre("JORNADA INVALIDA");

        CaCalendarios calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(2).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaAux);

        calendarioAuxList.add(calendarioAuxA);

        //When
        Exception exception = null;

        try {
            calendarioService.saveOrUpdateCalendar(calendarioAuxList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNotNull(exception);
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }
    }
    @Test
    public void givenInvalidWorkdayOfficeWhenUpdateCalendarThenThrowException() {
        //Given
        List<CaCalendarios> calendarioAuxList = new ArrayList<>();
        CaTiposJornadas tipoJornadaAux = new CaTiposJornadas();
        tipoJornadaAux.setHoras(BigDecimal.TEN);
        tipoJornadaAux.setNombre(NOMBRE_JORNADA_NORMAL);

        CaCalendarios calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(2).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaAux);

        calendarioAuxList.add(calendarioAuxA);

        //When
        Exception exception = null;

        try {
            calendarioService.saveOrUpdateCalendar(calendarioAuxList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNotNull(exception);
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }
    }

    @Test
    public void givenInvalidSpecialDayWhenUpdateCalendarThenThrowException() {
        //Given
        List<CaCalendarios> calendarioAuxList = new ArrayList<>();
        CtTiposDia tipoDiaAux = new CtTiposDia();
        tipoDiaAux.setNombre("DIA INVALIDO");

        CaCalendarios calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(2).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxA.setTipoDia(tipoDiaAux);

        calendarioAuxList.add(calendarioAuxA);

        //When
        Exception exception = null;

        try {
            calendarioService.saveOrUpdateCalendar(calendarioAuxList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNotNull(exception);
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }
    }

    /**
     *      L       M       X       J       V       S       D
     * S1   []      []      []      []      []
     * S2   []      [U]     [xE]     I       I
     * S3   R       RE      RxU      R       R
     * S4   []      []      []      IE      I
     * S5   []      []      []      IU      I
     *
     * x = eventos de calendario a borrar
     */
    @Test
    public void givenValidCalendarsWhenDeleteSpecialDaysThenOk() {
        //Given
        List<CaCalendarios> calendarioAuxList = new ArrayList<>();
        List<CaCalendarios> calendarioResultList = new ArrayList<>();

        CaCalendarios calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(2).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxA.setTipoDia(tipoDiaFutureTest);

        CaCalendarios calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(3).get(DayOfWeek.WEDNESDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxB.setTipoDia(tipoDiaFestivoTest);

        calendarioAuxList.add(calendarioAuxA);
        calendarioAuxList.add(calendarioAuxB);

        /* Generacion de lista con resultado esperado */
        calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(2).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxA.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());

        calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(3).get(DayOfWeek.WEDNESDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaReducidaTest);
        calendarioAuxB.setIdTipoJornada(tipoJornadaReducidaTest.getIdTipoJornada());

        calendarioResultList.add(calendarioAuxA);
        calendarioResultList.add(calendarioAuxB);

        when(calendarioCache.findCalendarByOfficeAndDate(any(),any()))
                .thenReturn(calendarioTestMap.get(2).get(1))
                .thenReturn(calendarioTestMap.get(3).get(2));

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_NORMAL))).thenReturn(tipoJornadaNormalTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_INTENSIVA))).thenReturn(tipoJornadaIntensivaTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_REDUCIDA))).thenReturn(tipoJornadaReducidaTest);

        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FESTIVO)).thenReturn(tipoDiaFestivoTest);
        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FUTURE)).thenReturn(tipoDiaFutureTest);

        //When
        Exception exception = null;
        List<CaCalendarios> result = null;

        try {
            result = calendarioService.deleteCalendar(calendarioAuxList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertEquals(calendarioResultList, result);
        }
    }

    /**
     *      L       M       X       J       V       S       D
     * S1   []      []      []      []      []
     * S2   []      [U]     [E]     I       I
     * S3   R       RE      xRU      R       R
     * S4   []      []      []      xIE      I
     * S5   []      []      []      IU      I
     *
     * x = eventos de calendario a borrar
     */
    @Test
    public void givenValidCalendarsWhenDeleteSpecialWorkdaysThenOk() {
        //Given
        List<CaCalendarios> calendarioAuxList = new ArrayList<>();
        List<CaCalendarios> calendarioResultList = new ArrayList<>();

        CaCalendarios calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(3).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);

        CaCalendarios calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(4).get(DayOfWeek.THURSDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaNormalTest);

        calendarioAuxList.add(calendarioAuxA);
        calendarioAuxList.add(calendarioAuxB);

        /* Generacion de lista con resultado esperado */
        calendarioAuxA = new CaCalendarios();
        calendarioAuxA.setFechaCalendario(datesMap.get(3).get(DayOfWeek.WEDNESDAY));
        calendarioAuxA.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxA.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());
        calendarioAuxA.setTipoDia(tipoDiaFutureTest);
        calendarioAuxA.setIdTipoDia(tipoDiaFutureTest.getIdTipoDia());

        calendarioAuxB = new CaCalendarios();
        calendarioAuxB.setFechaCalendario(datesMap.get(4).get(DayOfWeek.THURSDAY));
        calendarioAuxB.setTipoJornada(tipoJornadaNormalTest);
        calendarioAuxB.setIdTipoJornada(tipoJornadaNormalTest.getIdTipoJornada());
        calendarioAuxB.setTipoDia(tipoDiaFestivoTest);
        calendarioAuxB.setIdTipoDia(tipoDiaFestivoTest.getIdTipoDia());

        calendarioResultList.add(calendarioAuxA);
        calendarioResultList.add(calendarioAuxB);

        when(calendarioCache.findCalendarByOfficeAndDate(any(),any()))
                .thenReturn(calendarioTestMap.get(3).get(2))
                .thenReturn(calendarioTestMap.get(4).get(0));

        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_NORMAL))).thenReturn(tipoJornadaNormalTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_INTENSIVA))).thenReturn(tipoJornadaIntensivaTest);
        when(calendarioCache.findWorkdayTypeByIdOfficeYearAndName(any(),any(),eq(NOMBRE_JORNADA_REDUCIDA))).thenReturn(tipoJornadaReducidaTest);

        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FESTIVO)).thenReturn(tipoDiaFestivoTest);
        when(calendarioCache.findDayTypeByName(NOMBRE_DIA_FUTURE)).thenReturn(tipoDiaFutureTest);

        //When
        Exception exception = null;
        List<CaCalendarios> result = null;

        try {
            result = calendarioService.deleteCalendar(calendarioAuxList);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertEquals(calendarioResultList, result);
        }
    }

    /*+++++++++++++++++++++++++++++++++++++++++++++ METODOS AUXILIARES +++++++++++++++++++++++++++++++++++++++++++++++*/

    @Test
    public void givenExistingVacationCalendarWhenGettingActiveExpirationDateThenOK() {
        //Given
        CaCalendariosVacaciones datosVacaciones = new CaCalendariosVacaciones();
        datosVacaciones.setDiasVacaciones(22);
        datosVacaciones.setPeriodoAplicacion(LocalDate.now().getYear());
        datosVacaciones.setFechaCaducidad(Date.valueOf(LocalDate.now()));

        when(calendarioCache.findVacationCalendarByYear(any())).thenReturn(datosVacaciones);
        //When
        Exception exception = null;
        Date result = null;
        try {
            result = calendarioService.getActiveExpirationDate();
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertEquals(datosVacaciones.getFechaCaducidad(), result);
        }
    }

    @Test
    public void givenNonExistingVacationCalendarWhenGettingActiveExpirationDateThenOK() {
        //Given

        //When
        Exception exception = null;
        Date result = null;
        try {
            result = calendarioService.getActiveExpirationDate();
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertNull(result);
        }
    }

    /**
     *      L       M       X       J       V       S       D
     * S1   []      []      []      []      []
     * S2   [->]    [U]     [E]     I       I
     * S3   R       RE      RU      R       R
     * S4   []      []      []      IE      I
     * S5   []      []      [<-]      IU      I
     *
     * -> = fecha Inicio
     * <- = fechaFin
     */
    @Test
    public void givenValidDatesWhenGettingWorkdaysBetweenThemThenOk() {
        //Given
        Date fechaInicio = datesMap.get(2).get(DayOfWeek.MONDAY);
        Date fechaFin = datesMap.get(5).get(DayOfWeek.WEDNESDAY);

        List<CaCalendarios> calendariosList = new ArrayList<>();
        for(List<CaCalendarios> list : calendarioTestMap.values()){
            calendariosList.addAll(list);
        }

        when(calendarioCache.findCalendarByOfficeAndYear(any(),any())).thenReturn(calendariosList);

        //When
        Exception exception = null;
        List<Date> result = new ArrayList<>();
        try {
            result = calendarioService.getWorkdaysBetweenDates(fechaInicio,fechaFin,ID_OFICINA_MADRID);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertEquals(13,result.size());
        }
    }

    /**
     *      L       M       X       J       V       S       D
     * S1   []      []      []      []      []
     * S2   [->]    [U]     [E]     I       I
     * S3   R       RE      RU      R       R
     * S4   []      []      []      IE      I
     * S5   []      []      [<-]      IU      I
     *
     * -> = fecha Inicio
     * <- = fechaFin
     */
    @Test
    public void givenValidDatesWhenGettingFutureDaysBetweenThemThenOk() {
        //Given
        Date fechaInicio = datesMap.get(2).get(DayOfWeek.MONDAY);
        Date fechaFin = datesMap.get(5).get(DayOfWeek.WEDNESDAY);

        List<CaCalendarios> calendariosList = new ArrayList<>();
        for(List<CaCalendarios> list : calendarioTestMap.values()){
            calendariosList.addAll(list);
        }

        when(calendarioCache.findCalendarByOfficeAndYear(any(),any())).thenReturn(calendariosList);

        //When
        Exception exception = null;
        List<Date> result = new ArrayList<>();
        try {
            result = calendarioService.getFutureDaysBetweenDates(fechaInicio,fechaFin,ID_OFICINA_MADRID);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNull(exception);
            Assert.assertEquals(2,result.size());
        }
    }

    @Test
    public void givenInvalidDatesWhenGettingFutureDaysBetweenThemThenThrowException() {
        //Given
        Date fechaInicio = datesMap.get(2).get(DayOfWeek.MONDAY);
        Date fechaFin = datesMap.get(5).get(DayOfWeek.WEDNESDAY);

        //When
        Exception exception = null;
        try {
            calendarioService.getFutureDaysBetweenDates(fechaFin,fechaInicio,ID_OFICINA_MADRID);
        }
        catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        finally {
            //Then
            Assert.assertNotNull(exception);
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }
    }
}


