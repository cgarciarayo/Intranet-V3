package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.AlarmasOnStartUpCache;
import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.AlarmasRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.alarma.AlarmaPeriodicaManager;
import es.futurespace.intranet.service.mantenimiento.alarma.AlarmaServiceImpl;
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

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AlarmasOnStartUpCache.class /*AuthoritiesConstants.class*/})
public class AlarmasServiceImplTest {

    /*Constants variables*/
    private final static Integer ID_ALARMA = 1;
    private final static String NOMBRE = "Alarma de test";
    private final static String DESCRIPCION = "Descripcion de test";
    private final static Integer PERIDICIDAD = 1;
    private final static String TIPO_NOTIFICACION = "Envio Email";
    private final static String CONSULTA = "SELECT nada FROM ningun_sitio";
    private final static String ASUNTO = "Email de test";
    private final static String PLANTILLA = "Has recibido un correo de test";
    private final static String USER_LOGGED = "TEST_USER";
    private final static boolean PERIODICA = true;
    private final static boolean ENCENDIDA = true;
    private final static Date FECHA_AFTER_CURRENT = new Date(System.currentTimeMillis() + 86400000); // current time plus one day
    private final static Date FECHA_BEFORE_CURRENT = new Date(System.currentTimeMillis() - 86400000); // current time minus one day

    @Mock
    private AlarmasRepository alarmasRepository;

    @Mock
    private AlarmaPeriodicaManager alarmaPeriodicaManager; // We dont want to actually create threads

    @InjectMocks
    private AlarmaServiceImpl alarmaService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(AlarmasOnStartUpCache.class);
    }

    /*
    TESTS ONLY FOR THE SERVICE IMPLEMENTATIONS METHODS
    */

    ////////////////////////////////////// TEST FOR PERIODIC ALARMS \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\


    ////////////////////////////////////////// CREATE ALARMAS \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    // Tests for createAlarm
    @Test
    public void givenAlarmWithNullParamsWhenCreate(){
        AlAlarmas alarma = new AlAlarmas();
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(null); // We put a null parameter
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setEstado(ENCENDIDA);

        // Exception to compare
        Exception exception = null;
        try{
            alarmaService.createAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
        exception = e;
    }
    //Then
    assert exception != null;
    Assert.assertEquals(IntranetException .class, exception.getClass());
    }

    @Test
    public void givenAlarmWithDateBeforeCurrentOnCreate(){
        AlAlarmas alarma = new AlAlarmas();
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(TIPO_NOTIFICACION); // We put a null parameter
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setEstado(ENCENDIDA);

        // We put a date before the current
        Date fechaInicio;

        /////////////////////////// 1 day \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

        // Create a LocalDate of the current time minus 1 day
        LocalDateTime localDateTime = LocalDateTime.now().minusDays(1);
        fechaInicio = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        alarma.setFechaInicio(fechaInicio);

        Exception exception = null;

        try{
            alarmaService.createAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());


        /////////////////////////// 1 hour \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
        // Create a LocalDate of the current time minus 1 hour
        localDateTime = LocalDateTime.now().minusHours(1);
        fechaInicio = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        alarma.setFechaInicio(fechaInicio);

        exception = null;

        try{
            alarmaService.createAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());


        /////////////////////////// 1 minute \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
        // Create a LocalDate of the current time minus 1 minute
        localDateTime = LocalDateTime.now().minusMinutes(1);
        fechaInicio = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        alarma.setFechaInicio(fechaInicio);

        exception = null;

        try{
            alarmaService.createAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());
    }

    @Test
    public void givenAlarmWithNameThatAlreadyExists(){
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        AlAlarmas alarma = new AlAlarmas();
        //We create a valid alarm to create
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(TIPO_NOTIFICACION);
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setFechaInicio(FECHA_AFTER_CURRENT);
        alarma.setEstado(ENCENDIDA);

        AlAlarmas alarmaReturned = new AlAlarmas();
        alarmaReturned.setNombre(NOMBRE);



        //But return an alarm with that name already
        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaByNombre(NOMBRE)).thenReturn(alarmaReturned);
        Exception exception = null;

        try{
            alarmaService.createAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());

    }

    @Test
    public void givenAlarmWithNameAlreadyExistsButDischarged(){
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        AlAlarmas alarma = new AlAlarmas();
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(TIPO_NOTIFICACION);
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setFechaInicio(FECHA_AFTER_CURRENT);
        alarma.setEstado(ENCENDIDA);

        // Alarm returned by the cache
        AlAlarmas alarmaReturned = new AlAlarmas();
        alarmaReturned.setNombre(NOMBRE);
        alarmaReturned.setFechaBaja(new Date(System.currentTimeMillis()));


        // Same as before but the returned alarm has its dicharged date seted
        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaByNombre(NOMBRE)).thenReturn(alarmaReturned);
        when(alarmasRepository.saveAndFlush(alarma)).thenReturn(alarma);
        Mockito.doNothing().when(alarmaPeriodicaManager).arrancarHiloAlarma(alarma); // DO NOT CREATE A THREAD
        Exception exception = null;
        AlAlarmas alarmaResultado = null;

        try{
            alarmaResultado = alarmaService.createAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception == null;
        assert alarmaResultado != null;
        Assert.assertEquals(alarma, alarmaResultado);
    }

    @Test
    public void givenValidAlarmCreateAlarm(){
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        AlAlarmas alarma = new AlAlarmas();
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(TIPO_NOTIFICACION);
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setFechaInicio(FECHA_AFTER_CURRENT);
        alarma.setEstado(ENCENDIDA);


        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaByNombre(NOMBRE)).thenReturn(null);
        when(alarmasRepository.saveAndFlush(alarma)).thenReturn(alarma);
        Mockito.doNothing().when(alarmaPeriodicaManager).arrancarHiloAlarma(alarma); // DO NOT CREATE A THREAD
        Exception exception = null;
        AlAlarmas alarmaResultado = null;

        try{
            alarmaResultado = alarmaService.createAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception == null;
        assert alarmaResultado != null;
        Assert.assertEquals(alarma, alarmaResultado);

    }


    ////////////////////////////////////////// UPDATE ALARMAS \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    // Tests for updateAlarms
    @Test
    public void givenAlarmWithNullParamsWhenUpdate(){
        AlAlarmas alarma = new AlAlarmas();
        alarma.setIdAlarma(ID_ALARMA);
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(null); // We put a null parameter
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setEstado(ENCENDIDA);

        // Exception to compare
        Exception exception = null;
        try{
            alarmaService.updateAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());
    }

    @Test
    public void givenNonExistentAlarmThrowException(){
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        AlAlarmas alarma = new AlAlarmas();
        alarma.setIdAlarma(ID_ALARMA);
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(TIPO_NOTIFICACION);
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setEstado(ENCENDIDA);

        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaById(ID_ALARMA)).thenReturn(null);

        // Exception to compare
        Exception exception = null;
        try{
            alarmaService.updateAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());

    }

    @Test
    public void givenAlarmWithDateBeforeCurrentOnUpdate(){
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        AlAlarmas alarma = new AlAlarmas();
        alarma.setIdAlarma(ID_ALARMA);
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(TIPO_NOTIFICACION); // We put a null parameter
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setEstado(ENCENDIDA);
        alarma.setFechaInicio(new Date());

        // We need a returned alarm with different date than the recieved (checking if the field is changed)
        AlAlarmas alarmaReturned = new AlAlarmas();
        alarmaReturned.setFechaInicio(FECHA_AFTER_CURRENT);


        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaById(ID_ALARMA)).thenReturn(alarmaReturned);

        // We put a date before the current
        Date fechaInicio;

        /////////////////////////// 1 day \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
        // Create a LocalDate of the current time minus 1 day
        LocalDateTime localDateTime = LocalDateTime.now().minusDays(1);
        fechaInicio = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        alarma.setFechaInicio(fechaInicio);

        Exception exception = null;

        try{
            alarmaService.updateAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());

        /////////////////////////// 1 hour \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
        // Create a LocalDate of the current time minus 1 hour
        localDateTime = LocalDateTime.now().minusHours(1);
        fechaInicio = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        alarma.setFechaInicio(fechaInicio);

        exception = null;

        try{
            alarmaService.updateAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());

        /////////////////////////// 1 minute \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
        // Create a LocalDate of the current time minus 1 minute
        localDateTime = LocalDateTime.now().minusMinutes(1);
        fechaInicio = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        alarma.setFechaInicio(fechaInicio);

        exception = null;

        try{
            alarmaService.updateAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());
    }

    @Test
    public void givenAlarmWithDateBeforeCurrentNotModified(){
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);

        AlAlarmas alarma = new AlAlarmas();
        alarma.setIdAlarma(ID_ALARMA);
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(TIPO_NOTIFICACION); // We put a null parameter
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setEstado(ENCENDIDA);
        alarma.setFechaInicio(FECHA_BEFORE_CURRENT);

        // We need a returned alarm with same date than the recieved, so should let us modify it
        // Even if the date is before the current
        AlAlarmas alarmaReturned = new AlAlarmas();
        alarmaReturned.setFechaInicio(FECHA_BEFORE_CURRENT);

        // We create a dummy thread
        new Thread(alarma.getIdAlarma().toString()){
            @Override
            public void run(){
                try {
                    Thread.sleep(Long.MAX_VALUE); // We put to sleep for about 292 billion years ....
                }catch (InterruptedException e){}
            }
        }.start();

        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaById(ID_ALARMA)).thenReturn(alarmaReturned);
        Mockito.doNothing().when(alarmasRepository).updateAlarma(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()); // Do not update an alarm
        Mockito.doNothing().when(alarmaPeriodicaManager).arrancarHiloAlarma(alarma); // DO NOT CREATE A THREAD
        Exception exception = null;
        AlAlarmas alarmaResultado = null;

        try{
            alarmaResultado = alarmaService.updateAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception == null;
        assert alarmaResultado != null;
        Assert.assertEquals(alarma, alarmaResultado);
    }


    @Ignore
    @Test
    public void givenAlarmWhoseThreaDontExistWhenUpdate(){
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        AlAlarmas alarma = new AlAlarmas();
        alarma.setIdAlarma(ID_ALARMA);
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(TIPO_NOTIFICACION);
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setEstado(ENCENDIDA);
        alarma.setFechaInicio(FECHA_AFTER_CURRENT);

        AlAlarmas alarmaReturned = new AlAlarmas();
        alarmaReturned.setFechaInicio(FECHA_AFTER_CURRENT);



        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaById(ID_ALARMA)).thenReturn(alarmaReturned);

        // All the parameters ar ok but the thread does not exist
        Exception exception = null;
        try{
            alarmaService.updateAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }
        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());
    }

    @Test
    public void givenValidAlarmUpdateAlarm(){
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        AlAlarmas alarma = new AlAlarmas();
        alarma.setIdAlarma(ID_ALARMA);
        alarma.setNombre(NOMBRE);
        alarma.setDescripcion(DESCRIPCION);
        alarma.setPeriodicidad(PERIDICIDAD);
        alarma.setTipoNotificacion(TIPO_NOTIFICACION);
        alarma.setConsulta(CONSULTA);
        alarma.setAsunto(ASUNTO);
        alarma.setPlantilla(PLANTILLA);
        alarma.setTipoAlarma(PERIODICA);
        alarma.setEstado(ENCENDIDA);
        alarma.setFechaInicio(FECHA_AFTER_CURRENT);


        // We create a dummy thread
        new Thread(alarma.getIdAlarma().toString()){
           @Override
           public void run(){
               try {
                   Thread.sleep(Long.MAX_VALUE); // We put to sleep for about 292 billion years ....
               }catch (InterruptedException e){}
           }
        }.start();

        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaById(ID_ALARMA)).thenReturn(alarma);
        Mockito.doNothing().when(alarmasRepository).updateAlarma(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()); // Do not update an alarm
        Mockito.doNothing().when(alarmaPeriodicaManager).arrancarHiloAlarma(alarma); // DO NOT CREATE A THREAD
        Exception exception = null;
        AlAlarmas alarmaResultado = null;

        try{
            alarmaResultado = alarmaService.updateAlarma(USER_LOGGED, alarma);
        }catch (Exception e){
            exception = e;
        }

        //Checking we get an exception
        assert exception == null;
        assert alarmaResultado != null;
        Assert.assertEquals(alarma, alarmaResultado);

    }


    ////////////////////////////////////////// DELETE ALARMAS \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    @Test
    public void givenAlarmWhoseIdDoesntExist(){
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaById(ID_ALARMA)).thenReturn(null);
        Exception exception = null;
        try{
            alarmaService.deleteAlarma(USER_LOGGED, ID_ALARMA);
        }catch(Exception e ){
            exception = e;
        }

        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());

    }

    @Ignore
    @Test
    public void givenAlarmWhoseThreaDontExistWhenDelete(){
        AlAlarmas alarma = new AlAlarmas();
        alarma.setIdAlarma(ID_ALARMA);
        alarma.setTipoAlarma(PERIODICA);
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaById(ID_ALARMA)).thenReturn(alarma);
        Exception exception = null;
        try{
            alarmaService.deleteAlarma(USER_LOGGED, ID_ALARMA);
        }catch(Exception e ){
            exception = e;
        }

        assert exception != null;
        Assert.assertEquals(IntranetException .class, exception.getClass());
    }

    @Test
    public void givenValidAlarmDeleteAlarm(){
        AlAlarmas alarma = new AlAlarmas();
        alarma.setIdAlarma(ID_ALARMA);
        alarma.setTipoAlarma(PERIODICA);
        AlarmasOnStartUpCache alarmasOnStartUpCache = Mockito.mock(AlarmasOnStartUpCache.class);
        when(AlarmasOnStartUpCache.getInstance()).thenReturn(alarmasOnStartUpCache);
        when(alarmasOnStartUpCache.getAlarmaById(ID_ALARMA)).thenReturn(alarma);
        Mockito.doNothing().when(alarmasRepository).dischargeAlarma(any(), any(), any());

        // We create a dummy thread
        new Thread(alarma.getIdAlarma().toString()){
            @Override
            public void run(){
                try {
                    Thread.sleep(Long.MAX_VALUE); // We put to sleep for about 292 billion years ....
                }catch (InterruptedException e){}
            }
        }.start();

        AlAlarmas alarmaResultado = null;
        Exception exception = null;
        try{
           alarmaResultado = alarmaService.deleteAlarma(USER_LOGGED, ID_ALARMA);
        }catch(Exception e ){
            exception = e;
        }

        assert exception == null;
        Assert.assertEquals(alarmaResultado, alarma);
    }











}
