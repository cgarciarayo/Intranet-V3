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
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

    private static final Integer ID_OFICINA_MADRID = 1;
    private static final Integer ID_OFICINA_CUENCA = 2;

    private List<CaTiposJornadas> tiposJornadasList;
    private List<CaCalendarios> calendarioList;
    private Map<Integer,List<CaCalendarios>> calendarioMap;

    @Mock
    private CalendarioRepository calendarioRepository;

    @Mock
    private CalendarioVacacionesRepository calendarioVacacionesRepository;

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

        tiposJornadasList = new ArrayList<>();
        calendarioList = new ArrayList<>();

        when(SecurityUtils.getCurrentUserUidCia()).thenReturn(0);
        when(SecurityUtils.getCurrentUserLogin()).thenReturn(this.getClass().getSimpleName());
        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioCache);
    }


    /**
     *
     */
    private void generateCalendarMap(){
        CtTiposDia tipoDiaFuture = new CtTiposDia();
        tipoDiaFuture.setNombre(NOMBRE_DIA_FUTURE);
        tipoDiaFuture.setIdTipoDia(1);

        CtTiposDia tipoDiaFestivo = new CtTiposDia();
        tipoDiaFestivo.setNombre(NOMBRE_DIA_FESTIVO);
        tipoDiaFestivo.setIdTipoDia(2);

        CaTiposJornadas tipoJornadaNormal = new CaTiposJornadas();
        tipoJornadaNormal.setIdTipoJornada(1);
        tipoJornadaNormal.setNombre(NOMBRE_JORNADA_NORMAL);
        tipoJornadaNormal.setIdOficina(ID_OFICINA_MADRID);
        tipoJornadaNormal.setHoras(BigDecimal.valueOf(8));
        tipoJornadaNormal.setPeriodoAplicacion(LocalDate.now().getYear()+1);

        CaTiposJornadas tipoJornadaIntensiva = new CaTiposJornadas();
        tipoJornadaNormal.setIdTipoJornada(2);
        tipoJornadaIntensiva.setNombre(NOMBRE_JORNADA_INTENSIVA);
        tipoJornadaIntensiva.setIdOficina(ID_OFICINA_MADRID);
        tipoJornadaIntensiva.setHoras(BigDecimal.valueOf(7.5));
        tipoJornadaIntensiva.setPeriodoAplicacion(LocalDate.now().getYear()+1);

        CaTiposJornadas tipoJornadaReducida = new CaTiposJornadas();
        tipoJornadaNormal.setIdTipoJornada(3);
        tipoJornadaIntensiva.setNombre(NOMBRE_JORNADA_REDUCIDA);
        tipoJornadaIntensiva.setIdOficina(ID_OFICINA_MADRID);
        tipoJornadaIntensiva.setHoras(BigDecimal.valueOf(5));
        tipoJornadaIntensiva.setPeriodoAplicacion(LocalDate.now().getYear()+1);

        LocalDate inicioMesSiguiente = LocalDate.now().withDayOfMonth(1).plusMonths(1);
        LocalDate finMesSiguiente = LocalDate.now().withDayOfMonth(1).plusMonths(2).minusDays(1);
        LocalDate fechaPuntero = LocalDate.from(inicioMesSiguiente);
        DayOfWeek diaSemana;
        int diaMes;
        int semana = 0;
        CaCalendarios calendario = new CaCalendarios();
        List<CaCalendarios> listaSemana = new ArrayList<>();

        while(!fechaPuntero.isAfter(finMesSiguiente)){
            diaSemana = fechaPuntero.getDayOfWeek();
            diaMes = fechaPuntero.getDayOfMonth();

            if(!DayOfWeek.SATURDAY.equals(diaSemana) && DayOfWeek.SUNDAY.equals(diaSemana)) {
                if(DayOfWeek.FRIDAY.equals(diaSemana)){
                    calendario.setFechaCalendario(Date.valueOf(fechaPuntero));
                    calendario.setIdTipoJornada(tipoJornadaIntensiva.getIdTipoJornada());
                    calendario.setTipoJornada(tipoJornadaIntensiva);

                    calendarioList.add(calendario);
                }
            }
            if(DayOfWeek.SUNDAY.equals(diaSemana)){
            }
        }
    }

    /*+++++++++++++++++++++++++++++++++++++++++++++ TIPOS JORNADA ++++++++++++++++++++++++++++++++++++++++++++++++++++*/
    @Test
    public void givenValidWorkdayTypesWhenSaveThenOk() {
        //Given
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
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
        tiposJornadasList.clear();
        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();

        tipoJornadaNew.setHoras(BigDecimal.TEN);
        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear()-1);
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

    /*+++++++++++++++++++++++++++++++++++++++++++++ DATOS VACACIONES ++++++++++++++++++++++++++++++++++++++++++++++++++*/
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
    public void givenValidCalendarsWhenSaveThenOk() {
        //Given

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
        Assert.assertEquals(calendarioList, result);
    }

    /*+++++++++++++++++++++++++++++++++++++++++++++ METODOS AUXILIARES +++++++++++++++++++++++++++++++++++++++++++++++*/

}


