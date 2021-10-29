package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CompromisosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.CompromisoRepository;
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

import java.util.Date;
import java.util.Optional;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, CompromisosOnStartupCache.class, AuthoritiesConstants.class})
public class CompromisosServiceImplTest {

    private final static String NAME = "name";
    private final static String ID_USER = "id";
    private final static int ID = 0;

    @Mock
    private CompromisoRepository compromisoRepository;

    @InjectMocks
    private CompromisosServiceImpl compromisosService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(CompromisosOnStartupCache.class);
        PowerMockito.mockStatic(SecurityUtils.class);

        ReflectionTestUtils.setField(compromisosService,
                "compromisoRepository",
                compromisoRepository);
    }

    //Create
    @Test
    public void givenNullNameWhenCreateCompromisoThrowException() throws Exception {
        //Given
        CtCompromisos compromiso = new CtCompromisos();
        CompromisosOnStartupCache compromisosOnStartupCache = Mockito.mock(CompromisosOnStartupCache.class);

        when(compromisosOnStartupCache.getCompromisoByName(any())).thenReturn(null);
        when(CompromisosOnStartupCache.getInstance()).thenReturn(compromisosOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtCompromisos createCompromiso = compromisosService.createCompromiso(compromiso, ID_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingCompromisoWhenCreateCompromisoThrowEx() throws Exception {
        //Given
        CtCompromisos compromisos = new CtCompromisos();
        CompromisosOnStartupCache compromisosOnStartupCache = Mockito.mock(CompromisosOnStartupCache.class);

        compromisos.setNombre(NAME);

        when(compromisosOnStartupCache.getCompromisoByName(any())).thenReturn(compromisos);
        when(CompromisosOnStartupCache.getInstance()).thenReturn(compromisosOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtCompromisos createdCompromiso = compromisosService.createCompromiso(compromisos, ID_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingCompromisoWhenCreateCompromisoThenOk() throws Exception {
        //Given
        CtCompromisos compromisos = new CtCompromisos();

        CompromisosOnStartupCache compromisosOnStartupCache = Mockito.mock(CompromisosOnStartupCache.class);

        compromisos.setNombre(NAME);

        when(compromisosOnStartupCache.getCompromisoByName(any())).thenReturn(null);
        when(compromisoRepository.save(compromisos)).thenReturn(compromisos);
        when(CompromisosOnStartupCache.getInstance()).thenReturn(compromisosOnStartupCache);

        //When
        CtCompromisos createdCompromisos = compromisosService.createCompromiso(compromisos, ID_USER);

        //Then
        Assert.assertEquals(compromisos, createdCompromisos);
    }

    //UPDATE
    @Test
    public void givenNullNameWhenUpdateCompromisoThrowException(){
        //Given
        CtCompromisos compromisos = new CtCompromisos();
        compromisos.setIdCompromiso(ID);
        CompromisosOnStartupCache compromisosOnStartupCache = Mockito.mock(CompromisosOnStartupCache.class);

        when(compromisosOnStartupCache.getCompromisoByName(any())).thenReturn(compromisos);
        when(CompromisosOnStartupCache.getInstance()).thenReturn(compromisosOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtCompromisos updatedCompromiso = compromisosService.updateCompromiso(compromisos, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingCompromisoWhenUpdateCompromisoThrowException(){
        //Given
        CtCompromisos compromisos = new CtCompromisos();
        compromisos.setIdCompromiso(ID);
        CompromisosOnStartupCache compromisosOnStartupCache = Mockito.mock(CompromisosOnStartupCache.class);

        when(compromisosOnStartupCache.getCompromisoByName(any())).thenReturn(null);
        when(CompromisosOnStartupCache.getInstance()).thenReturn(compromisosOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtCompromisos updatedCompromiso = compromisosService.updateCompromiso(compromisos, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingCompromisoWhenUpdateCompromisoThenOk() throws Exception {
        //Given
        CtCompromisos compromisos = new CtCompromisos();
        compromisos.setIdCompromiso(ID);
        compromisos.setNombre(NAME);

        CompromisosOnStartupCache compromisosOnStartupCache = Mockito.mock(CompromisosOnStartupCache.class);

        when(compromisosOnStartupCache.getCompromisoById(any())).thenReturn(compromisos);
        when(CompromisosOnStartupCache.getInstance()).thenReturn(compromisosOnStartupCache);
        when(compromisoRepository.findById(any())).thenReturn(Optional.of(compromisos));

        //When
        CtCompromisos updatedCompromiso = compromisosService.updateCompromiso(compromisos, ID_USER);

        //Then
        Assert.assertEquals(compromisos, updatedCompromiso);
    }

    //DELETE
    @Test
    public void givenNonExistingCompromisoWhenDeleteCompromisoThenThrowException(){
        //Given
        CtCompromisos compromisos = new CtCompromisos();
        compromisos.setIdCompromiso(ID);

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);

        CompromisosOnStartupCache compromisosOnStartupCache = Mockito.mock(CompromisosOnStartupCache.class);

        when(compromisosOnStartupCache.getCompromisoById(compromisos.getIdCompromiso())).thenReturn(null);
        when(CompromisosOnStartupCache.getInstance()).thenReturn(compromisosOnStartupCache);
        when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleado.getIdCiaEmpleado());

        //When
        Exception exception = null;
        try{
            CtCompromisos bajaCompromiso = compromisosService.bajaCompromiso(compromisos.getIdCompromiso(), ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingCompromisoWhenDeleteCompromisoThenOk() throws Exception {
        //Given
        CtCompromisos compromisos = new CtCompromisos();
        compromisos.setIdCompromiso(ID);
        compromisos.setIdCiaUsuarioBaja(1);
        compromisos.setFechaBaja(new Date(System.currentTimeMillis()));

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);

        CompromisosOnStartupCache compromisosOnStartupCache = Mockito.mock(CompromisosOnStartupCache.class);

        when(compromisosOnStartupCache.getCompromisoById(any())).thenReturn(compromisos);
        when(CompromisosOnStartupCache.getInstance()).thenReturn(compromisosOnStartupCache);
        when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleado.getIdCiaEmpleado());
        when(compromisoRepository.saveAndFlush(compromisos)).thenReturn(compromisos);

        //When
        CtCompromisos bajaCompromiso = compromisosService.bajaCompromiso(compromisos.getIdCompromiso(), ID_USER);

        //Then
        Assert.assertEquals(bajaCompromiso, compromisos);
    }

    // VALIDATIONS
    @Test
    public void givenNullNameWhenValidateNameThrowException(){
        //When
        Exception exception = null;
        try{
            compromisosService.validateNombre(null, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullIdWhenValidateIdThrowException(){
        //When
        Exception exception = null;
        try{
            compromisosService.validateId(null, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

}