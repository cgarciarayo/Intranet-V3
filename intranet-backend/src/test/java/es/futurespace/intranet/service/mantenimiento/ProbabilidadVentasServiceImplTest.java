package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.ProbabilidadVentasOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadVentas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ProbabilidadVentasRepository;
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
@PrepareForTest({SecurityUtils.class, ProbabilidadVentasOnStartupCache.class /*AuthoritiesConstants.class*/})
public class ProbabilidadVentasServiceImplTest {
    private final static Integer PROBABILIDAD = 50;
    private final static String ID_USER = "id";
    private final static int ID = 0;

    @Mock
    private ProbabilidadVentasRepository probabilidadVentasRepository;


    @InjectMocks
    private ProbabilidadVentasServiceImpl probabilidadVentasService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ProbabilidadVentasOnStartupCache.class);
    }

    //Create
    @Test
    public void givenNullDescriptionWhenCreateProbabilidadVentasThrowException() {
        //Given
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();
        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);

        when(probabilidadVentasOnStartupCache.getProbabilidadVentasByProbabilidad(any())).thenReturn(null);
        when(ProbabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadVentasService.createProbabilidadVentas(ID_USER, ctProbabilidadVentas);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingProbabilidadVentasWhenCreateProbabilidadVentasThrowEx() {
        //Given
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();
        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);

        ctProbabilidadVentas.setProbabilidad(PROBABILIDAD);

        when(probabilidadVentasOnStartupCache.getProbabilidadVentasByProbabilidad(any())).thenReturn(ctProbabilidadVentas);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadVentasService.createProbabilidadVentas(ID_USER, ctProbabilidadVentas);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingProbabilidadVentasWhenCreateProbabilidadVentasThenOk() throws Exception {
        //Given
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();

        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);

        ctProbabilidadVentas.setProbabilidad(PROBABILIDAD);

        when(probabilidadVentasOnStartupCache.getProbabilidadVentasByProbabilidad(any())).thenReturn(null);
        when(probabilidadVentasRepository.save(ctProbabilidadVentas)).thenReturn(ctProbabilidadVentas);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);

        //When
        CtProbabilidadVentas createdCtProbabilidadVentas = probabilidadVentasService.createProbabilidadVentas(ID_USER, ctProbabilidadVentas);

        //Then
        Assert.assertEquals(ctProbabilidadVentas, createdCtProbabilidadVentas);
    }

    //UPDATE
    @Test
    public void givenNullDescriptionWhenUpdateProbabilidadVentasThrowException(){
        //Given
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();
        ctProbabilidadVentas.setidProbabilidadVentas(ID);
        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);

        when(probabilidadVentasOnStartupCache.getProbabilidadVentasByProbabilidad(any())).thenReturn(ctProbabilidadVentas);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadVentasService.updateProbabilidadVentas(ID_USER, ctProbabilidadVentas);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingProbabilidadVentasWhenUpdateProbabilidadVentasThrowException(){
        //Given
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();
        ctProbabilidadVentas.setidProbabilidadVentas(ID);
        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);

        when(probabilidadVentasOnStartupCache.getProbabilidadVentasByProbabilidad(any())).thenReturn(ctProbabilidadVentas);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadVentasService.updateProbabilidadVentas(ID_USER, ctProbabilidadVentas);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingProbabilidadVentasWhenUpdateProbabilidadVentasThenOk() throws Exception {
        //Given
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();
        ctProbabilidadVentas.setidProbabilidadVentas(1);
        ctProbabilidadVentas.setProbabilidad(PROBABILIDAD);

        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);

        when(probabilidadVentasOnStartupCache.getProbabilidadVentasById(any())).thenReturn(ctProbabilidadVentas);
        when(probabilidadVentasRepository.save(ctProbabilidadVentas)).thenReturn(ctProbabilidadVentas);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);

        //When
        CtProbabilidadVentas updatedCtProbabilidadVentas = probabilidadVentasService.updateProbabilidadVentas(ID_USER, ctProbabilidadVentas);

        //Then
        Assert.assertEquals(ctProbabilidadVentas, updatedCtProbabilidadVentas);
    }

    //DELETE
    @Test
    public void givenNonExistingProbabilidadVentasWhenDeleteProbabilidadVentasThenThrowException(){
        //Given
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();
        ctProbabilidadVentas.setidProbabilidadVentas(ID);

        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);

        when(probabilidadVentasOnStartupCache.getProbabilidadVentasById(ctProbabilidadVentas.getIdProbabilidadVentas())).thenReturn(null);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);

        //When
        Exception exception = null;
        try{
            probabilidadVentasService.bajaProbabilidadVentas(ID_USER, ctProbabilidadVentas.getIdProbabilidadVentas());
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingProbabilidadVentasWhenDeleteProbabilidadVentasThenOk() throws Exception {
        //Given
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();
        ctProbabilidadVentas.setidProbabilidadVentas(ID);

        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);

        when(probabilidadVentasOnStartupCache.getProbabilidadVentasById(any())).thenReturn(ctProbabilidadVentas);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);

        //When
        CtProbabilidadVentas deletedCtProbabilidadVentas = probabilidadVentasService.bajaProbabilidadVentas(ID_USER, ctProbabilidadVentas.getIdProbabilidadVentas());

        //Then
        Assert.assertEquals(deletedCtProbabilidadVentas, ctProbabilidadVentas);
    }

    // VALIDATIONS
    @Test
    public void givenNullProbabilidadWhenValidateProbabilidadThrowException(){
        //When
        Exception exception = null;
        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();
        ctProbabilidadVentas.setProbabilidad(null);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);
        try{
            probabilidadVentasService.createProbabilidadVentas(ID_USER, ctProbabilidadVentas);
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
        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);
        try{
            probabilidadVentasService.getProbabilidadVentas(ID_USER, null);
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
        ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = Mockito.mock(ProbabilidadVentasOnStartupCache.class);
        CtProbabilidadVentas ctProbabilidadVentas = new CtProbabilidadVentas();
        ctProbabilidadVentas.setProbabilidad(101);
        when(probabilidadVentasOnStartupCache.getInstance()).thenReturn(probabilidadVentasOnStartupCache);
        try{
            probabilidadVentasService.createProbabilidadVentas(ID_USER, ctProbabilidadVentas);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
}
