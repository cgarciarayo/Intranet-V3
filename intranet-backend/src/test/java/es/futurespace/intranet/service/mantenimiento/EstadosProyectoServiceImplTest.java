package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.onstartup.EstadosProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EstadosProyectoRepository;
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


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, EstadosProyectoOnStartupCache.class, AuthoritiesConstants.class})
public class EstadosProyectoServiceImplTest {
    private final static String NAME = "nombre";
    private final static String ID_CIA_USER = "idCiaUsuario";
    private final static Integer ID_ESTADOS_PROYECTO = 0;

    @Mock
    private EstadosProyectoRepository estadosProyectoRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private EstadosProyectoServiceImpl estadosProyectoService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(EstadosProyectoOnStartupCache.class);
        ReflectionTestUtils.setField(estadosProyectoService,
                "estadosProyectoRepository",
                estadosProyectoRepository);
    }

    //CREATE
    @Test
    public void givenNullNameWhenCreateEstadosProyectoThrowException() throws Exception {
        //Given
        CtEstadosProyecto estadoProyecto = new CtEstadosProyecto();
        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        when(estadosProyectoOnStartupCache.getEstadosProyectoByName(any())).thenReturn(null);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            estadosProyectoService.createEstadosProyecto(estadoProyecto, ID_CIA_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingEstadosProyectoWhenCreateEstadosProyectoThrowEx() throws Exception {
        //Given
        CtEstadosProyecto estadosProyecto = new CtEstadosProyecto();
        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        estadosProyecto.setNombre(NAME);

        when(estadosProyectoOnStartupCache.getEstadosProyectoByName(any())).thenReturn(estadosProyecto);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            estadosProyectoService.createEstadosProyecto(estadosProyecto, ID_CIA_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingEstadosProyectoWhenCreatingEstadosProyectoThenOk() throws Exception{
        //given
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();

        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        ctEstadosProyecto.setNombre(NAME);

        when(estadosProyectoOnStartupCache.getEstadosProyectoByName(any())).thenReturn(null);
        when(estadosProyectoRepository.save(ctEstadosProyecto)).thenReturn(ctEstadosProyecto);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        CtEstadosProyecto createdEstadosProyecto = estadosProyectoService.createEstadosProyecto(ctEstadosProyecto, ID_CIA_USER);

        //Then
        Assert.assertEquals(ctEstadosProyecto, createdEstadosProyecto);
    }

    @Test
    public void givenLongNameWhenCreateEstadosProyectoThenThrowException() throws Exception {
        //Given
        String nombre = "";
        for (int i=0; i<=50; i++){
            nombre += "A";
        }

        CtEstadosProyecto estadosProyecto = new CtEstadosProyecto();
        estadosProyecto.setNombre(nombre);
        estadosProyecto.setIdEstadosProyecto(ID_ESTADOS_PROYECTO);

        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        when(estadosProyectoOnStartupCache.getEstadosProyectoByName(any())).thenReturn(null).thenReturn(estadosProyecto);
        when(estadosProyectoRepository.save(estadosProyecto)).thenReturn(estadosProyecto);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            estadosProyectoService.createEstadosProyecto(estadosProyecto, ID_CIA_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //UPDATE
    @Test
    public void givenNullNameWhenUpdateEstadosProyectoThrowException(){
        //Given
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdEstadosProyecto(ID_ESTADOS_PROYECTO);
        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        when(estadosProyectoOnStartupCache.getEstadosProyectoByName(any())).thenReturn(ctEstadosProyecto);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            estadosProyectoService.updateEstadosProyecto(ctEstadosProyecto, ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingEstadosProyectoWhenUpdateEstadosProyectoThrowException(){
        //Given
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdEstadosProyecto(ID_ESTADOS_PROYECTO);
        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        when(estadosProyectoOnStartupCache.getEstadosProyectoByName(any())).thenReturn(null);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            estadosProyectoService.updateEstadosProyecto(ctEstadosProyecto, ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingEstadosProyectoWhenUpdateEstadosProyectoThenOk() throws Exception {
        //Given
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdEstadosProyecto(1);
        ctEstadosProyecto.setNombre(NAME);

        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        when(estadosProyectoOnStartupCache.getEstadosProyectoById(any())).thenReturn(ctEstadosProyecto);
        when(estadosProyectoRepository.save(ctEstadosProyecto)).thenReturn(ctEstadosProyecto);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        CtEstadosProyecto updatedEstadosProyecto = estadosProyectoService.updateEstadosProyecto(ctEstadosProyecto, ID_CIA_USER);

        //Then
        Assert.assertEquals(ctEstadosProyecto, updatedEstadosProyecto);
    }

    //DELETE
    @Test
    public void givenNonExistingEstadosProyectoWhenDeleteEstadosProyectoThenThrowException(){
        //Given
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdEstadosProyecto(ID_ESTADOS_PROYECTO);

        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        when(estadosProyectoOnStartupCache.getEstadosProyectoById(ctEstadosProyecto.getIdEstadosProyecto())).thenReturn(null);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtEstadosProyecto deletedEstadosProyecto = estadosProyectoService.bajaEstadosProyecto(ctEstadosProyecto.getIdEstadosProyecto(), ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenLongNameWhenUpdateEstadosProyectoThenThrowException() throws Exception {
        //Given
        String nombre = "";
        for (int i=0; i<50; i++){
            nombre += "A";
        }

        CtEstadosProyecto estadosProyecto = new CtEstadosProyecto();
        estadosProyecto.setNombre(nombre);
        estadosProyecto.setIdEstadosProyecto(ID_ESTADOS_PROYECTO);

        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        when(estadosProyectoOnStartupCache.getEstadosProyectoById(any())).thenReturn(estadosProyecto);
        when(estadosProyectoRepository.save(estadosProyecto)).thenReturn(estadosProyecto);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            estadosProyectoService.createEstadosProyecto(estadosProyecto, ID_CIA_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingEstadosProyectoWhenDeleteEstadosProyectoThenOk() throws Exception {
        //Given
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdEstadosProyecto(ID_ESTADOS_PROYECTO);

        EstadosProyectoOnStartupCache estadosProyectoOnStartupCache = Mockito.mock(EstadosProyectoOnStartupCache.class);

        when(estadosProyectoOnStartupCache.getEstadosProyectoById(any())).thenReturn(ctEstadosProyecto);
        when(EstadosProyectoOnStartupCache.getInstance()).thenReturn(estadosProyectoOnStartupCache);

        //When
        CtEstadosProyecto deletedEstadosProyecto = estadosProyectoService.bajaEstadosProyecto(ctEstadosProyecto.getIdEstadosProyecto(), ID_CIA_USER);

        //Then
        Assert.assertEquals(deletedEstadosProyecto, ctEstadosProyecto);
    }
}
