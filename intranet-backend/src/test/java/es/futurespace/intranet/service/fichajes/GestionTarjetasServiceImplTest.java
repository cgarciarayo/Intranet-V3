package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.GestionTarjetasRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.json.simple.parser.ParseException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.core.env.Environment;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import static es.futurespace.intranet.utils.Constants.CONNECT_CHECK_OUT;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AcTarjetas.class, AuthoritiesConstants.class})
public class GestionTarjetasServiceImplTest {

    private static final String USER_LOGGED = "TEST_USER";
    private static final int USER_LOGGED_ID_CIA = -2;
    private static final String PROCEDENCIA = "ninguna";
    private static final String NUM_TARJETA = "000000000000";
    private static final int ID_EMPLEADO = -1;

    @InjectMocks
    private GestionTarjetasServiceImpl gestionTarjetasService;

    @Mock
    private EmpleadosService empleadosService;

    @Mock
    private GestionTarjetasRepository gestionTarjetasRepository;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private Environment env;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(gestionTarjetasService,
                "gestionTarjetasRepository",
                gestionTarjetasRepository);
        ReflectionTestUtils.setField(gestionTarjetasService,
                "empleadosService",
                empleadosService);
        ReflectionTestUtils.setField(gestionTarjetasService,
                "env",
                env);
        ReflectionTestUtils.setField(gestionTarjetasService,
                "restTemplate",
                restTemplate);
    }

    @Test
    public void givenInvalidUserDeleteCardForExternalUser(){
        when(gestionTarjetasRepository.findByIdUsuario(any())).thenReturn(null);

        //When
        Exception exception = null;
        try{
            gestionTarjetasService.deleteCardForExternalUser(-1,CONNECT_CHECK_OUT);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void throwResourceAccessExceptionGetAccessControlCardsBySite(){

        //Se lanza una excepción de que no puede conectarse a la rasp. Da un poco igual desde que linea se lance mientras
        //esté dentro del try
        when(env.getProperty(any())).thenThrow(ResourceAccessException.class);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.getAccessControlCardsBySite(PROCEDENCIA,USER_LOGGED);
        } catch (IntranetException | ParseException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void throwResourceAccessExceptionAddCard2RaspBerry(){
        //Se lanza una excepción de que no puede conectarse a la rasp. Da un poco igual desde que linea se lance mientras
        //esté dentro del try
        when(env.getProperty(any())).thenThrow(ResourceAccessException.class);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.addCard2RaspBerry("-1", NUM_TARJETA, PROCEDENCIA) ;
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void throwResourceAccessExceptionModifyCardFromRaspBerry(){
        //Se lanza una excepción de que no puede conectarse a la rasp. Da un poco igual desde que linea se lance mientras
        //esté dentro del try
        when(env.getProperty(any())).thenThrow(ResourceAccessException.class);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.modifyCardFromRaspBerry("-1", NUM_TARJETA, PROCEDENCIA) ;
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void throwResourceAccessExceptionDeleteCardFromRaspBerry(){
        //Se lanza una excepción de que no puede conectarse a la rasp. Da un poco igual desde que linea se lance mientras
        //esté dentro del try
        when(env.getProperty(any())).thenThrow(ResourceAccessException.class);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.deleteCardFromRaspBerry("-1", NUM_TARJETA, PROCEDENCIA) ;
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void employeeNullWhenRegisterPermanentCardForEmployee(){
        when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(null);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.registerPermanentCardForEmployee(ID_EMPLEADO, USER_LOGGED, USER_LOGGED_ID_CIA);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void employeeCardNullWhenRegisterPermanentCardForEmployee(){
        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(-1);
        empleado.setTarjeta(null);
        when(empleadosService.findEmpleadoByIdCia(any())).thenReturn(empleado);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.registerPermanentCardForEmployee(ID_EMPLEADO, USER_LOGGED, USER_LOGGED_ID_CIA);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void employeeCardRegisterWhenRegisterPermanentCardForEmployee(){
        AcTarjetas tarjeta = new AcTarjetas();
        tarjeta.setTarjeta("000000000000");
        when(gestionTarjetasRepository.getEmployeeCardById(any())).thenReturn(tarjeta);
        //When
        Exception exception = null;
        try{
            gestionTarjetasService.registerPermanentCardForEmployee(ID_EMPLEADO, USER_LOGGED, USER_LOGGED_ID_CIA);
        } catch (IntranetException e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
}
