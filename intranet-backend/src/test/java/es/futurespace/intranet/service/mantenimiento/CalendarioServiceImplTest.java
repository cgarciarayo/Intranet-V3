package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CalendarioOnStartUpCache;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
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

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.managment.*"})
@PrepareForTest({SecurityUtils.class, CalendarioOnStartUpCache.class, AuthoritiesConstants.class})
public class CalendarioServiceImplTest {

    /*Constants variables*/
    private final static Integer ID_CALENDARIO = 1;
    private final static Date FECHA_INICIO = new Date(2021-1-1);
    private final static Date FECHA_FIN = new Date(2021-1-31);
    private final static String NOMBRE = "Jornada Normal";
    private final static Integer ID_OFICINA = 1;
    private final static BigDecimal NUMERO_HORAS = new BigDecimal(8);
    private final static String ID_CIA_USER = "idCiaUsuario";
    private final static Integer DIAS_VACACIONES = 22;
    private final static Date FECHA_CADUCIDAD =  new Date(2021-4-31);

    @Mock
    private CalendarioRepository calendarioRepository;

    @Mock
    private CalendarioVacacionesRepository emVacacionesAdminRepository;

    @InjectMocks
    private CalendarioServiceImpl calendarioService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(CalendarioOnStartUpCache.class);
    }

    /*
    TESTS FOR THE SERVICE IMPLEMENTATIONS METHODS
    */

    ////////////////////////////////////////// SIN REFACTORIZAR \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    // Tests for getCalendario
    @Ignore
    @Test
    public void givenNullIdOficinaWhenRetrievingCalendarioThrowException() {
        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);

        //When
        Exception exception = null;
        try {
            calendarioService.getCalendarByIdOfficeAndYear(1, LocalDate.now().getYear());
        } catch (Exception e){
            exception = e;
        }
       //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
//
//    //CREATE
//    //Test for createDia
//    @Test
//    public void givenNullDayWhenCreatingDiaThrowException() {
//        CaCalendarios calendario = new CaCalendarios();
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//        List<CaCalendarios> dias = new ArrayList<>();
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//        dias.add(calendario);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createDia(dias, ID_CIA_USER);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for createDia
//    @Test
//    public void givenNullFechaInicioWhenCreatingDiaThrowException() {
//        CaCalendarios calendario = new CaCalendarios();
//        calendario.setFechaFin(FECHA_FIN);
//        calendario.setNombre(NOMBRE);
//        calendario.setIdOficina(ID_OFICINA);
//        calendario.setNumeroHoras(NUMERO_HORAS);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//        List<CaCalendarios> dias = new ArrayList<>();
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//        dias.add(calendario);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createDia(dias, ID_CIA_USER);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for createDia
//    @Test
//    public void givenNullFechaFinWhenCreatingDiaThrowException() {
//        CaCalendarios calendario = new CaCalendarios();
//        calendario.setFechaInicio(FECHA_INICIO);
//        calendario.setNombre(NOMBRE);
//        calendario.setIdOficina(ID_OFICINA);
//        calendario.setNumeroHoras(NUMERO_HORAS);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//        List<CaCalendarios> dias = new ArrayList<>();
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//        dias.add(calendario);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createDia(dias, ID_CIA_USER);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for createDia
//    @Test
//    public void givenNullNombreWhenCreatingDiaThrowException() {
//        CaCalendarios calendario = new CaCalendarios();
//        calendario.setFechaInicio(FECHA_INICIO);
//        calendario.setFechaFin(FECHA_FIN);
//        calendario.setIdOficina(ID_OFICINA);
//        calendario.setNumeroHoras(NUMERO_HORAS);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//        List<CaCalendarios> dias = new ArrayList<>();
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//        dias.add(calendario);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createDia(dias, ID_CIA_USER);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for createDia
//    @Test
//    public void givenNullNumHorasWhenCreatingDiaThrowException() {
//        CaCalendarios calendario = new CaCalendarios();
//        calendario.setFechaInicio(FECHA_INICIO);
//        calendario.setFechaFin(FECHA_FIN);
//        calendario.setNombre(NOMBRE);
//        calendario.setIdOficina(ID_OFICINA);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//        List<CaCalendarios> dias = new ArrayList<>();
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//        dias.add(calendario);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createDia(dias, ID_CIA_USER);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for createDia
//    @Test
//    public void givenCorrectDayWhenCreatingDiaThenOk() {
//        CaCalendarios calendario = new CaCalendarios();
//        calendario.setFechaInicio(FECHA_INICIO);
//        calendario.setFechaFin(FECHA_FIN);
//        calendario.setNombre(NOMBRE);
//        calendario.setIdOficina(ID_OFICINA);
//        calendario.setNumeroHoras(NUMERO_HORAS);
//
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//        List<CaCalendarios> dias = new ArrayList<>();
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        dias.add(calendario);
//        List<CaCalendarios> diasGuardados = null;
//
//        //When
//        Exception exception = null;
//        try {
//            diasGuardados = calendarioService.createDia(dias, ID_CIA_USER);
//        } catch (Exception e){
//            exception = e;
//        }
//        //Then
//        Assert.assertEquals(dias, diasGuardados);
//    }
//
//    //Test for crateJornada
//    @Test
//    public void givenEmptyJornadaWhenCreatingJornadaThrowsException(){
//        CaCalendarios jornada = new CaCalendarios();
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createJornada(jornada, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for crateJornada
//    @Test
//    public void givenNullFechaInicioWhenCreatingJornadaThrowsException(){
//        CaCalendarios jornada = new CaCalendarios();
//        jornada.setFechaFin(FECHA_FIN);
//        jornada.setNombre(NOMBRE);
//        jornada.setIdOficina(ID_OFICINA);
//        jornada.setNumeroHoras(NUMERO_HORAS);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createJornada(jornada, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for crateJornada
//    @Test
//    public void givenNullFechaFinWhenCreatingJornadaThrowsException(){
//        CaCalendarios jornada = new CaCalendarios();
//        jornada.setFechaInicio(FECHA_INICIO);
//        jornada.setNombre(NOMBRE);
//        jornada.setIdOficina(ID_OFICINA);
//        jornada.setNumeroHoras(NUMERO_HORAS);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createJornada(jornada, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for crateJornada
//    @Test
//    public void givenNullNombreWhenCreatingJornadaThrowsException(){
//        CaCalendarios jornada = new CaCalendarios();
//        jornada.setFechaInicio(FECHA_INICIO);
//        jornada.setFechaFin(FECHA_FIN);
//        jornada.setIdOficina(ID_OFICINA);
//        jornada.setNumeroHoras(NUMERO_HORAS);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createJornada(jornada, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for crateJornada
//    @Test
//    public void givenNullIdOficinaWhenCreatingJornadaThrowsException(){
//        CaCalendarios jornada = new CaCalendarios();
//        jornada.setFechaInicio(FECHA_INICIO);
//        jornada.setFechaFin(FECHA_FIN);
//        jornada.setNombre(NOMBRE);
//        jornada.setNumeroHoras(NUMERO_HORAS);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createJornada(jornada, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for crateJornada
//    @Test
//    public void givenNullNumeroHorasWhenCreatingJornadaThrowsException(){
//        CaCalendarios jornada = new CaCalendarios();
//        jornada.setFechaInicio(FECHA_INICIO);
//        jornada.setFechaFin(FECHA_FIN);
//        jornada.setNombre(NOMBRE);
//        jornada.setIdOficina(ID_OFICINA);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createJornada(jornada, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for crateJornada
//    @Test
//    public void givenCorrectJornadaWhenCreatingJornadaThenOk(){
//        CaCalendarios jornada = new CaCalendarios();
//        jornada.setFechaInicio(FECHA_INICIO);
//        jornada.setFechaFin(FECHA_FIN);
//        jornada.setNombre(NOMBRE);
//        jornada.setIdOficina(ID_OFICINA);
//        jornada.setNumeroHoras(NUMERO_HORAS);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(calendarioRepository.save(jornada)).thenReturn(jornada);
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//        CaCalendarios jornadaCreada = new CaCalendarios();
//
//        //When
//        Exception exception = null;
//        try {
//            jornadaCreada = calendarioService.createJornada(jornada, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        Assert.assertEquals(jornada, jornadaCreada);
//    }
//
//    //Test for createCaducidad
//    @Test
//    public void givenNullDescripcionWhenCreatingCaducidadThrowException(){
//        CaCalendariosVacaciones diaCaducidad = new CaCalendariosVacaciones();
//        diaCaducidad.setNumVacaciones(DIAS_VACACIONES);
//        diaCaducidad.setFechaCaducidad(FECHA_CADUCIDAD);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createCaducidad(diaCaducidad, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for createCaducidad
//    @Test
//    public void givenNullDiasVacacionesWhenCreatingCaducidadThrowException(){
//        CaCalendariosVacaciones diaCaducidad = new CaCalendariosVacaciones();
//        diaCaducidad.setDescripcion(NOMBRE);
//        diaCaducidad.setFechaCaducidad(FECHA_CADUCIDAD);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createCaducidad(diaCaducidad, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for createCaducidad
//    @Test
//    public void givenNullFechaCaducidadWhenCreatingCaducidadThrowException(){
//        CaCalendariosVacaciones diaCaducidad = new CaCalendariosVacaciones();
//        diaCaducidad.setDescripcion(NOMBRE);
//        diaCaducidad.setNumVacaciones(DIAS_VACACIONES);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.createCaducidad(diaCaducidad, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for createCaducidad
//    @Test
//    public void givenCorrectCaducidadWhenCreatingCaducidadThenOk(){
//        CaCalendariosVacaciones diaCaducidad = new CaCalendariosVacaciones();
//        diaCaducidad.setDescripcion(NOMBRE);
//        diaCaducidad.setNumVacaciones(DIAS_VACACIONES);
//        diaCaducidad.setFechaCaducidad(FECHA_CADUCIDAD);
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        when(emVacacionesAdminRepository.save(diaCaducidad)).thenReturn(diaCaducidad);
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//        CaCalendariosVacaciones caducidadCreada = new CaCalendariosVacaciones();
//
//        //When
//        Exception exception = null;
//        try {
//            caducidadCreada = calendarioService.createCaducidad(diaCaducidad, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        Assert.assertEquals(diaCaducidad, caducidadCreada);
//    }
//
//    //UPDATE
//    //Test for updateJornada
//    @Test
//    public void givenInvalidNuevaJornadaWhenUpdatingJornadaThrowException(){
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        CaCalendarios jornadaNueva = new CaCalendarios();
//        CaCalendarios jornadaModificada = new CaCalendarios();
//        jornadaModificada.setFechaInicio(FECHA_INICIO);
//        jornadaModificada.setFechaFin(FECHA_FIN);
//        jornadaModificada.setNombre(NOMBRE);
//        jornadaModificada.setIdOficina(ID_OFICINA);
//        jornadaModificada.setNumeroHoras(NUMERO_HORAS);
//
//        List<CaCalendarios> jornadas = new ArrayList<>();
//        jornadas.add(jornadaNueva);
//        jornadas.add(jornadaModificada);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.updateJornada(jornadas, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for updateJornada
//    @Test
//    public void givenInvalidAntiguaJornadaWhenUpdatingJornadaThrowException(){
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        CaCalendarios jornadaNueva = new CaCalendarios();
//        jornadaNueva.setFechaInicio(FECHA_INICIO);
//        jornadaNueva.setFechaFin(FECHA_FIN);
//        jornadaNueva.setNombre(NOMBRE);
//        jornadaNueva.setIdOficina(ID_OFICINA);
//        jornadaNueva.setNumeroHoras(NUMERO_HORAS);
//        CaCalendarios jornadaModificada = new CaCalendarios();
//
//        when(calendarioOnStartUpCache.getDiasById(any())).thenReturn(jornadaModificada);
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        List<CaCalendarios> jornadas = new ArrayList<>();
//        jornadas.add(jornadaNueva);
//        jornadas.add(jornadaModificada);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.updateJornada(jornadas, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for updateJornada
//    @Test
//    public void givenTwoCorrectJornadaWhenUpdatingJornadaThenOk(){
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        CaCalendarios jornadaNueva = new CaCalendarios();
//        jornadaNueva.setFechaInicio(FECHA_INICIO);
//        jornadaNueva.setFechaFin(FECHA_FIN);
//        jornadaNueva.setNombre(NOMBRE);
//        jornadaNueva.setIdOficina(ID_OFICINA);
//        jornadaNueva.setNumeroHoras(NUMERO_HORAS);
//        CaCalendarios jornadaModificada = new CaCalendarios();
//        jornadaModificada.setFechaInicio(FECHA_INICIO);
//        jornadaModificada.setFechaFin(FECHA_FIN);
//        jornadaModificada.setNombre(NOMBRE);
//        jornadaModificada.setIdOficina(ID_OFICINA);
//        jornadaModificada.setNumeroHoras(NUMERO_HORAS);
//
//        when(calendarioOnStartUpCache.getDiasById(any())).thenReturn(jornadaModificada);
//        when(calendarioRepository.getIdsJornadasEnIntervalo(any(),any(),any())).thenReturn(new ArrayList<>());
//        when(calendarioRepository.save(jornadaNueva)).thenReturn(jornadaNueva);
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        List<CaCalendarios> jornadas = new ArrayList<>();
//        jornadas.add(jornadaNueva);
//        jornadas.add(jornadaModificada);
//
//        //When
//        Exception exception = null;
//        CaCalendarios nuevajornada = new CaCalendarios();
//        try {
//            nuevajornada = calendarioService.updateJornada(jornadas, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        Assert.assertEquals(nuevajornada, jornadaNueva);
//    }
//
//    //Test for updateJornada
//    @Test
//    public void givenThreeCorrectJornadasWhenUpdatingJornadaThenOk(){
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//
//        CaCalendarios jornadaNueva = new CaCalendarios();
//        jornadaNueva.setFechaInicio(FECHA_INICIO);
//        jornadaNueva.setFechaFin(FECHA_FIN);
//        jornadaNueva.setNombre(NOMBRE);
//        jornadaNueva.setIdOficina(ID_OFICINA);
//        jornadaNueva.setNumeroHoras(NUMERO_HORAS);
//        CaCalendarios jornadaModificada = new CaCalendarios();
//        jornadaModificada.setIdCalendario(ID_CALENDARIO);
//        jornadaModificada.setFechaInicio(FECHA_INICIO);
//        jornadaModificada.setFechaFin(FECHA_FIN);
//        jornadaModificada.setNombre(NOMBRE);
//        jornadaModificada.setIdOficina(ID_OFICINA);
//        jornadaModificada.setNumeroHoras(NUMERO_HORAS);
//        CaCalendarios jornadaModificada2 = new CaCalendarios();
//        jornadaModificada2.setIdCalendario(ID_CALENDARIO);
//        jornadaModificada2.setFechaInicio(FECHA_INICIO);
//        jornadaModificada2.setFechaFin(FECHA_FIN);
//        jornadaModificada2.setNombre(NOMBRE);
//        jornadaModificada2.setIdOficina(ID_OFICINA);
//        jornadaModificada2.setNumeroHoras(NUMERO_HORAS);
//
//        when(calendarioOnStartUpCache.getDiasById(any())).thenReturn(jornadaModificada);
//        when(calendarioRepository.getIdsJornadasEnIntervalo(any(),any(),any())).thenReturn(new ArrayList<>());
//        when(calendarioRepository.save(jornadaNueva)).thenReturn(jornadaNueva);
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        List<CaCalendarios> jornadas = new ArrayList<>();
//        jornadas.add(jornadaNueva);
//        jornadas.add(jornadaModificada);
//        jornadas.add(jornadaModificada2);
//
//        //When
//        Exception exception = null;
//        CaCalendarios nuevajornada = new CaCalendarios();
//        try {
//            nuevajornada = calendarioService.updateJornada(jornadas, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        Assert.assertEquals(nuevajornada, jornadaNueva);
//    }
//
//    //DELETE
//    //Test for DeleteDia
//    @Test
//    public void givenNullIdWhenDeletingDiaThrowException() {
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//        List<Integer> idsDias = new ArrayList<>();
//        idsDias.add(null);
//
//        when(calendarioOnStartUpCache.getDiasById(any())).thenReturn(null);
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.eliminarDias(idsDias, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for DeleteDia
//    @Test
//    public void givenInvalidDiaWhenDeletingDiaThrowException() {
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//        CaCalendarios dia = new CaCalendarios();
//        List<Integer> idsDias = new ArrayList<>();
//        idsDias.add(ID_CALENDARIO);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//        when(calendarioOnStartUpCache.getDiasById(any())).thenReturn(dia);
//
//        //When
//        Exception exception = null;
//        try {
//            calendarioService.eliminarDias(idsDias, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    //Test for DeleteDia
//    @Test
//    public void givenCorrectDiaWhenDeletingDiaThenOk() {
//        CalendarioOnStartUpCache calendarioOnStartUpCache = Mockito.mock(CalendarioOnStartUpCache.class);
//        CaCalendarios dia = new CaCalendarios();
//        dia.setFechaInicio(FECHA_INICIO);
//        dia.setFechaFin(FECHA_FIN);
//        dia.setNombre(NOMBRE);
//        dia.setIdOficina(ID_OFICINA);
//        dia.setNumeroHoras(NUMERO_HORAS);
//        List<Integer> idsDias = new ArrayList<>();
//        idsDias.add(ID_CALENDARIO);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioOnStartUpCache);
//        when(calendarioOnStartUpCache.getDiasById(any())).thenReturn(dia);
//
//        //When
//        Exception exception = null;
//        List<Integer> diasEliminado = new ArrayList<>();
//        try {
//            diasEliminado = calendarioService.eliminarDias(idsDias, ID_CIA_USER);
//        }catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        Assert.assertEquals(diasEliminado, idsDias);
//    }
}


