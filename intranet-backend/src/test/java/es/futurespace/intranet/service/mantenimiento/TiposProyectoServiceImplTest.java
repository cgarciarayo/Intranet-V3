package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.onstartup.TipoProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
//import es.futurespace.intranet.web.definitions.AuthoritiesConstants;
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


import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, TipoProyectoOnStartupCache.class /*AuthoritiesConstants.class*/})
public class TiposProyectoServiceImplTest {

    private final static String NOMBRE = "nombre";
    private final static String ID_USER = "id";
    private final static int ID = 0;

    @Mock
    private TipoProyectoRepository tipoProyectoRepository;


    @InjectMocks
    private TiposProyectoServiceImpl tiposProyectoService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(TipoProyectoOnStartupCache.class);
        ReflectionTestUtils.setField(tiposProyectoService,
                "tipoProyectoRepository",
                tipoProyectoRepository);
    }

    //Create
    @Test
    public void givenNullDescriptionWhenCreateTipoProyectoThrowException() {
        //Given
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();
        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        when(tipoProyectoOnStartupCache.getTipoProyectoByNombre(any())).thenReturn(null);
        when(TipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            tiposProyectoService.createTipoProyectos(ctTiposProyecto, ID_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingTipoProyectoWhenCreateTipoProyectoThrowEx() {
        //Given
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();
        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        ctTiposProyecto.setNombre(NOMBRE);

        when(tipoProyectoOnStartupCache.getTipoProyectoByNombre(any())).thenReturn(ctTiposProyecto);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            tiposProyectoService.createTipoProyectos(ctTiposProyecto, ID_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingTipoProyectoWhenCreateTipoProyectoThenOk() throws Exception {
        //Given
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();

        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        ctTiposProyecto.setNombre(NOMBRE);

        when(tipoProyectoOnStartupCache.getTipoProyectoByNombre(any())).thenReturn(null);
        when(tipoProyectoRepository.save(ctTiposProyecto)).thenReturn(ctTiposProyecto);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);

        //When
        CtTiposProyecto createdCtTiposProyecto = tiposProyectoService.createTipoProyectos(ctTiposProyecto, ID_USER);

        //Then
        Assert.assertEquals(ctTiposProyecto, createdCtTiposProyecto);
    }

    //UPDATE
    @Test
    public void givenNullDescriptionWhenUpdateTipoProyectoThrowException(){
        //Given
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();
        ctTiposProyecto.setIdTipoProyecto(ID);
        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        when(tipoProyectoOnStartupCache.getTipoProyectoByNombre(any())).thenReturn(ctTiposProyecto);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            tiposProyectoService.updateTipoProyectos(ctTiposProyecto, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingTipoProyectoWhenUpdateTipoProyectoThrowException(){
        //Given
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();
        ctTiposProyecto.setIdTipoProyecto(ID);
        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        when(tipoProyectoOnStartupCache.getTipoProyectoByNombre(any())).thenReturn(ctTiposProyecto);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            tiposProyectoService.updateTipoProyectos(ctTiposProyecto, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingTipoProyectoWhenUpdateTipoProyectoThenOk() throws Exception {
        //Given
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();
        ctTiposProyecto.setIdTipoProyecto(1);
        ctTiposProyecto.setNombre(NOMBRE);

        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        when(tipoProyectoOnStartupCache.getTipoProyectoById(any())).thenReturn(ctTiposProyecto);
        when(tipoProyectoRepository.save(ctTiposProyecto)).thenReturn(ctTiposProyecto);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);

        //When
        CtTiposProyecto updatedCtTiposProyecto = tiposProyectoService.updateTipoProyectos(ctTiposProyecto, ID_USER);

        //Then
        Assert.assertEquals(ctTiposProyecto, updatedCtTiposProyecto);
    }

    //DELETE
    @Test
    public void givenNonExistingTipoProyectoWhenDeleteTipoProyectoThenThrowException(){
        //Given
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();
        ctTiposProyecto.setIdTipoProyecto(ID);

        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        when(tipoProyectoOnStartupCache.getTipoProyectoById(ctTiposProyecto.getIdTipoProyecto())).thenReturn(null);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);

        //When
        Exception exception = null;
        try{
            tiposProyectoService.bajaTipoProyectos(ctTiposProyecto.getIdTipoProyecto(), ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingTipoProyectoWhenDeleteTipoProyectoThenOk() throws Exception {
        //Given
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();
        ctTiposProyecto.setIdTipoProyecto(ID);

        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        when(tipoProyectoOnStartupCache.getTipoProyectoById(any())).thenReturn(ctTiposProyecto);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);

        //When
        CtTiposProyecto deletedCtTiposProyecto = tiposProyectoService.bajaTipoProyectos(ctTiposProyecto.getIdTipoProyecto(), ID_USER);

        //Then
        Assert.assertEquals(deletedCtTiposProyecto, ctTiposProyecto);
    }

    // VALIDATIONS
    @Test
    public void givenNullNombreWhenValidateNombreThrowException(){
        //When
        Exception exception = null;
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();

        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        ctTiposProyecto.setNombre(null);

        when(tipoProyectoOnStartupCache.getTipoProyectoByNombre(any())).thenReturn(null);
        when(tipoProyectoRepository.save(ctTiposProyecto)).thenReturn(ctTiposProyecto);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);
        try{
            //When
            tiposProyectoService.createTipoProyectos(ctTiposProyecto, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenLongNombreWhenValidateNombreThrowException(){
        //When
        Exception exception = null;
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();

        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);

        ctTiposProyecto.setNombre("Este nombre es excesivamente largo asi que deberia fallar");

        when(tipoProyectoOnStartupCache.getTipoProyectoByNombre(any())).thenReturn(null);
        when(tipoProyectoRepository.save(ctTiposProyecto)).thenReturn(ctTiposProyecto);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);
        try{
            //When
            tiposProyectoService.createTipoProyectos(ctTiposProyecto, ID_USER);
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
        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = Mockito.mock(TipoProyectoOnStartupCache.class);
        when(tipoProyectoOnStartupCache.getInstance()).thenReturn(tipoProyectoOnStartupCache);
        try{
            tiposProyectoService.getTipoProyectos(null,ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
}
