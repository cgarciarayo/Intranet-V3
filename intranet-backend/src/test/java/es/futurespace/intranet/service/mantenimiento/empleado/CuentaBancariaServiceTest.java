package es.futurespace.intranet.service.mantenimiento.empleado;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.domain.Empleado;
import es.futurespace.intranet.domain.Puestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.EmpleadoRepository;
import es.futurespace.intranet.repository.PuestosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.MailSender;
import es.futurespace.intranet.service.SmtpMailSender;
import es.futurespace.intranet.service.empleado.CuentaBancariaServiceImpl;
import es.futurespace.intranet.web.definitions.AuthoritiesConstants;
import es.futurespace.intranet.web.definitions.MailConstants;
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
import org.springframework.core.env.Environment;

import javax.inject.Inject;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*", "javax.crypto.*"})
@PrepareForTest({SecurityUtils.class, PuestosOnStartupCache.class, AuthoritiesConstants.class})
public class CuentaBancariaServiceTest {
    @Mock
    private EmpleadoRepository empleadoRepository;

    @Mock
    private Environment env;

    @Mock
    private MailSender mailSender;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private CuentaBancariaServiceImpl cuentaBancariaService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PuestosOnStartupCache.class);
    }

    @Test
    public void givenNullDataWhenDesencriptarCuentaBancariaBBDDThrowException() throws Exception {
        //Given
        String numeroCuentaEncriptado = null;

        //When
        Exception exception = null;
        try{
            String cuenta = cuentaBancariaService.desencriptarCuentaBancariaBBDD(numeroCuentaEncriptado);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenCorrectEncriptedAccountWhenDesencriptarCuentaBancariaBBDDThenOk() throws Exception {
        //Given
        String numeroCuentaEncriptado = "9VACGXfCEGsJ7c9NIUbgYGIriPbcnCy+fv/CYrEJiug=";
        String numeroCuentaPlano="ES4400980091771234567891";

        //When
        String numeroCuentaResultado = cuentaBancariaService.desencriptarCuentaBancariaBBDD(numeroCuentaEncriptado);

        //Then
        Assert.assertEquals(numeroCuentaPlano, numeroCuentaResultado);
    }

    @Test
    public void givenNullDataWhenEncriptarCuentaBancariaBBDDThrowException() throws Exception {
        //Given
        String numeroCuenta = null;

        //When
        Exception exception = null;
        try{
            String cuentaEncriptada = cuentaBancariaService.encriptarCuentaBancariaBBDD(numeroCuenta);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenOkDatatWhenEncriptarCuentaBancariaBBDDThenOk() throws Exception {
        //Given
        String numeroCuentaEncriptado = "9VACGXfCEGsJ7c9NIUbgYGIriPbcnCy+fv/CYrEJiug=";
        String numeroCuentaPlano="ES4400980091771234567891";

        //When
        String numeroCuentaResultado = cuentaBancariaService.encriptarCuentaBancariaBBDD(numeroCuentaPlano);

        //Then
        Assert.assertEquals(numeroCuentaEncriptado, numeroCuentaResultado);
    }

    @Test
    public void givenNullDataWhenEncriptarCuentaBancariaFrontThrowException() throws Exception {
        //Given
        String numeroCuenta = null;

        //When
        Exception exception = null;
        try{
            String cuentaEncriptada = cuentaBancariaService.encriptarCuentaBancariaFront(numeroCuenta);
        } catch (IllegalStateException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IllegalStateException.class, exception.getClass());
    }

    @Test
    public void givenOkDatatWhenEncriptarCuentaBancariaFrontThenOk() throws Exception {
        //Given
        String numeroCuentaEncriptado = "hiPSwJPGRCt76sejig4IzB7zRmoevqe8tOt05yS9nLM=";
        String numeroCuentaPlano="ES4400980091771234567891";

        //When
        String numeroCuentaResultado = cuentaBancariaService.encriptarCuentaBancariaFront(numeroCuentaPlano);

        //Then
        Assert.assertEquals(numeroCuentaEncriptado, numeroCuentaResultado);
    }

    @Test
    public void givenNullDataWhenDesencriptarCuentaBancariaFrontThrowException() throws Exception {
        //Given
        String numeroCuentaEncriptado = null;

        //When
        Exception exception = null;
        try{
            String cuenta = cuentaBancariaService.desencriptarCuentaBancariaFront(numeroCuentaEncriptado);
        } catch (NullPointerException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(NullPointerException.class, exception.getClass());
    }

    @Test
    public void givenCorrectEncriptedAccountWhenDesencriptarCuentaBancariaFrontThenOk() throws Exception {
        //Given
        String numeroCuentaEncriptado = "hiPSwJPGRCt76sejig4IzB7zRmoevqe8tOt05yS9nLM=";
        String numeroCuentaPlano="ES4400980091771234567891";

        //When
        String numeroCuentaResultado = cuentaBancariaService.desencriptarCuentaBancariaFront(numeroCuentaEncriptado);

        //Then
        Assert.assertEquals(numeroCuentaPlano, numeroCuentaResultado);
    }

    @Test
    public void givenNullDataWhenupdateCuentaBancariaThrowException() throws Exception {
        //Given
        String numeroCuentaEncriptado = null;

        //When
        Exception exception = null;
        try{
            cuentaBancariaService.updateCuentaBancaria(numeroCuentaEncriptado);
        } catch (NullPointerException e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(NullPointerException.class, exception.getClass());
    }

    @Test
    public void givenOkDataWhenupdateCuentaBancariaThenOk() throws Exception {
        //Given
        PowerMockito.mockStatic(SecurityUtils.class);
        Empleado empleado = new Empleado();
        empleado.setEmail("rodolfo@futurespace.test");
        empleado.setNombre("Peter");
        empleado.setPrimerApellido("Anguila");
        empleado.setSegundoApellido("Lopez");
        String textoSubject=String.format(MailConstants.EMPLEADO_SUBJECT,empleado.getNombre(),empleado.getPrimerApellido(),empleado.getSegundoApellido());
        String textoBody=String.format(MailConstants.EMPLEADO_BODY,empleado.getNombre(),empleado.getPrimerApellido(),empleado.getSegundoApellido());
        String numeroCuentaEncriptadoFront = "hiPSwJPGRCt76sejig4IzB7zRmoevqe8tOt05yS9nLM=";
        String numeroCuentaEncriptadoBBDD = "9VACGXfCEGsJ7c9NIUbgYGIriPbcnCy+fv/CYrEJiug=";

        //When
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        when(env.getProperty("mail.rrhh")).thenReturn("rodolfoPruebas@pruebas.test");
        String resultado = cuentaBancariaService.updateCuentaBancaria(numeroCuentaEncriptadoFront);

        //Then
        Assert.assertEquals(numeroCuentaEncriptadoBBDD, resultado);
    }
}
