package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.Puestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, PuestosOnStartupCache.class, AuthoritiesConstants.class})
public class PuestosServiceImplTest {

    private final static String DESCRIPTION = "descripcion";
    private final static String ID_USER = "id";
    private final static long ID = 0;
    private final static BigDecimal COST_PER_HOUR = new BigDecimal(10);

    @Mock
    private PuestosRepository puestosRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private PuestosServiceImpl puestosService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PuestosOnStartupCache.class);
    }

    //Create
    @Test
    public void givenNullDescriptionWhenCreatePuestoThrowException() throws Exception {
        //Given
        Puestos puesto = new Puestos();
        puesto.setCosteHora(COST_PER_HOUR);
        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(null);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            Puestos createPuesto = puestosService.createPuestos(puesto, ID_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingPuestoWhenCreatePuestoThrowEx() throws Exception {
        //Given
        Puestos puesto = new Puestos();
        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        puesto.setDescripcion(DESCRIPTION);
        puesto.setCosteHora(COST_PER_HOUR);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(puesto);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            Puestos createdPuesto = puestosService.createPuestos(puesto, ID_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingPuestoWhenCreatePuestoThenOk() throws Exception {
        //Given
        Puestos puestos = new Puestos();
        List<Puestos> puestosList = new ArrayList<>();

        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        puestos.setDescripcion(DESCRIPTION);
        puestos.setCosteHora(COST_PER_HOUR);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(null);
        when(puestosRepository.save(puestos)).thenReturn(puestos);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Puestos createdPuestos = puestosService.createPuestos(puestos, ID_USER);

        //Then
        Assert.assertEquals(puestos, createdPuestos);
    }

    //UPDATE
    @Test
    public void givenNullDescriptionWhenUpdatePuestoThrowException(){
        //Given
        Puestos puestos = new Puestos();
        puestos.setIdPuesto(ID);
        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(puestos);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            Puestos updatedPuesto = puestosService.updatePuestos(puestos, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingPuestoWhenUpdatePuestoThrowException(){
        //Given
        Puestos puestos = new Puestos();
        puestos.setIdPuesto(ID);
        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosByDesc(any())).thenReturn(null);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            Puestos updatedPuesto = puestosService.updatePuestos(puestos, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingPuestoWhenUpdatePuestoThenOk() throws Exception {
        //Given
        Puestos puestos = new Puestos();
        puestos.setIdPuesto(1L);
        puestos.setDescripcion(DESCRIPTION);
        puestos.setCosteHora(COST_PER_HOUR);

        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosById(any())).thenReturn(puestos);
        when(puestosRepository.save(puestos)).thenReturn(puestos);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Puestos updatedPuesto = puestosService.updatePuestos(puestos, ID_USER);

        //Then
        Assert.assertEquals(puestos, updatedPuesto);
    }

    //DELETE
    @Test
    public void givenNonExistingPuestoWhenDeletePuestoThenThrowException(){
        //Given
        Puestos puestos = new Puestos();
        puestos.setIdPuesto(ID);

        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosById(puestos.getIdPuesto())).thenReturn(null);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Exception exception = null;
        try{
            Puestos deletedPuesto = puestosService.bajaPuestos(puestos.getIdPuesto(), ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingPuestoWhenDeletePuestoThenOk() throws Exception {
        //Given
        Puestos puestos = new Puestos();
        puestos.setIdPuesto(ID);

        PuestosOnStartupCache puestosOnStartupCache = Mockito.mock(PuestosOnStartupCache.class);

        when(puestosOnStartupCache.getPuestosById(any())).thenReturn(puestos);
        when(PuestosOnStartupCache.getInstance()).thenReturn(puestosOnStartupCache);

        //When
        Puestos deletedPuesto = puestosService.bajaPuestos(puestos.getIdPuesto(), ID_USER);

        //Then
        Assert.assertEquals(deletedPuesto, puestos);
    }

    // VALIDATIONS
    @Test
    public void givenNullDescriptionWhenValidateDescriptionThrowException(){
        //When
        Exception exception = null;
        try{
            puestosService.validateDescription(null, ID_USER);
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
            puestosService.validateId(null, ID_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

}