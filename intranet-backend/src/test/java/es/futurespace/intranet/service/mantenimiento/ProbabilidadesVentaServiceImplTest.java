package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.ProbabilidadesVentaOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ProbabilidadesVentaRepository;
import es.futurespace.intranet.security.SecurityUtils;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, ProbabilidadesVentaOnStartupCache.class /*AuthoritiesConstants.class*/})
public class ProbabilidadesVentaServiceImplTest {
    private final static Integer PROBABILIDAD = 50;
    private final static String ID_USER = "id";
    private final static int ID = 0;

    @Mock
    private ProbabilidadesVentaRepository probabilidadesVentaRepository;


    @InjectMocks
    private ProbabilidadesVentaServiceImpl probabilidadesVentaService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ProbabilidadesVentaOnStartupCache.class);
    }

    //Create
    @Test
    public void givenNullDescriptionWhenCreateProbabilidadesVentaThrowException() {
        //Given
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);

        when(probabilidadesVentaOnStartupCache.getProbabilidadesVentaByProbabilidad(any())).thenReturn(null);
        when(ProbabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadesVentaService.createProbabilidadesVenta(ID_USER, ctProbabilidadesVenta);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingProbabilidadesVentaWhenCreateProbabilidadesVentaThrowEx() {
        //Given
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);

        ctProbabilidadesVenta.setProbabilidad(PROBABILIDAD);

        when(probabilidadesVentaOnStartupCache.getProbabilidadesVentaByProbabilidad(any())).thenReturn(ctProbabilidadesVenta);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadesVentaService.createProbabilidadesVenta(ID_USER, ctProbabilidadesVenta);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingProbabilidadesVentaWhenCreateProbabilidadesVentaThenOk() throws Exception {
        //Given
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();

        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);

        ctProbabilidadesVenta.setProbabilidad(PROBABILIDAD);

        when(probabilidadesVentaOnStartupCache.getProbabilidadesVentaByProbabilidad(any())).thenReturn(null);
        when(probabilidadesVentaRepository.save(ctProbabilidadesVenta)).thenReturn(ctProbabilidadesVenta);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);

        //When
        CtProbabilidadesVenta createdCtProbabilidadesVenta = probabilidadesVentaService.createProbabilidadesVenta(ID_USER, ctProbabilidadesVenta);

        //Then
        Assert.assertEquals(ctProbabilidadesVenta, createdCtProbabilidadesVenta);
    }

    //UPDATE
    @Test
    public void givenNullDescriptionWhenUpdateProbabilidadesVentaThrowException(){
        //Given
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ctProbabilidadesVenta.setIdProbabilidadesVenta(ID);
        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);

        when(probabilidadesVentaOnStartupCache.getProbabilidadesVentaByProbabilidad(any())).thenReturn(ctProbabilidadesVenta);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadesVentaService.updateProbabilidadesVenta(ID_USER, ctProbabilidadesVenta);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingProbabilidadesVentaWhenUpdateProbabilidadesVentaThrowException(){
        //Given
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ctProbabilidadesVenta.setIdProbabilidadesVenta(ID);
        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);

        when(probabilidadesVentaOnStartupCache.getProbabilidadesVentaByProbabilidad(any())).thenReturn(ctProbabilidadesVenta);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadesVentaService.updateProbabilidadesVenta(ID_USER, ctProbabilidadesVenta);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingProbabilidadesVentaWhenUpdateProbabilidadesVentaThenOk() throws Exception {
        //Given
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ctProbabilidadesVenta.setIdProbabilidadesVenta(1);
        ctProbabilidadesVenta.setProbabilidad(PROBABILIDAD);

        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);

        when(probabilidadesVentaOnStartupCache.getProbabilidadesVentaById(any())).thenReturn(ctProbabilidadesVenta);
        when(probabilidadesVentaRepository.save(ctProbabilidadesVenta)).thenReturn(ctProbabilidadesVenta);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);

        //When
        CtProbabilidadesVenta updatedCtProbabilidadesVenta = probabilidadesVentaService.updateProbabilidadesVenta(ID_USER, ctProbabilidadesVenta);

        //Then
        Assert.assertEquals(ctProbabilidadesVenta, updatedCtProbabilidadesVenta);
    }

    //DELETE
    @Test
    public void givenNonExistingProbabilidadesVentaWhenDeleteProbabilidadesVentaThenThrowException(){
        //Given
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ctProbabilidadesVenta.setIdProbabilidadesVenta(ID);

        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);

        when(probabilidadesVentaOnStartupCache.getProbabilidadesVentaById(ctProbabilidadesVenta.getIdProbabilidadesVenta())).thenReturn(null);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadesVentaService.bajaProbabilidadesVenta(ID_USER, ctProbabilidadesVenta.getIdProbabilidadesVenta());
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingProbabilidadesVentaWhenDeleteProbabilidadesVentaThenOk() throws Exception {
        //Given
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ctProbabilidadesVenta.setIdProbabilidadesVenta(ID);

        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);

        when(probabilidadesVentaOnStartupCache.getProbabilidadesVentaById(any())).thenReturn(ctProbabilidadesVenta);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);

        //When
        CtProbabilidadesVenta deletedCtProbabilidadesVenta = probabilidadesVentaService.bajaProbabilidadesVenta(ID_USER, ctProbabilidadesVenta.getIdProbabilidadesVenta());

        //Then
        Assert.assertEquals(deletedCtProbabilidadesVenta, ctProbabilidadesVenta);
    }

    // VALIDATIONS
    @Test
    public void givenNullProbabilidadWhenValidateProbabilidadThrowException(){
        //When
        Exception exception = null;
        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ctProbabilidadesVenta.setProbabilidad(null);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);
        try{
            probabilidadesVentaService.createProbabilidadesVenta(ID_USER, ctProbabilidadesVenta);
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
        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);
        try{
            probabilidadesVentaService.getProbabilidadesVenta(ID_USER, null);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenAbove100ProbabilityThrowException(){
        //When
        Exception exception = null;
        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = Mockito.mock(ProbabilidadesVentaOnStartupCache.class);
        CtProbabilidadesVenta ctProbabilidadesVenta = new CtProbabilidadesVenta();
        ctProbabilidadesVenta.setProbabilidad(101);
        when(probabilidadesVentaOnStartupCache.getInstance()).thenReturn(probabilidadesVentaOnStartupCache);
        try{
            probabilidadesVentaService.createProbabilidadesVenta(ID_USER, ctProbabilidadesVenta);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
}
