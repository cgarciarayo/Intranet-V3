
package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.onstartup.TipoDesarrolloOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoDesarrolloRepository;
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

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, TipoDesarrolloOnStartupCache.class, AuthoritiesConstants.class})
public class TipoDesarrolloServiceImplTest {

    private final static String NOMBRE1 = "Nombre1Test";
    private final static String NOMBRE2 = "Nombre2Test";
    private final static Integer ID = 0;

    @Mock
    private TipoDesarrolloRepository tipoDesarrolloRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private TipoDesarrolloServiceImpl tipoDesarrolloService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(TipoDesarrolloOnStartupCache.class);
    }

    //Create

    @Test
    /**
     * Crea un tipo de desarrollo con nombre = null
     * @Result Lanza IntranetExcepcion NullName
     */
    public void givenNullNameWhenCreateTipoDesarrolloThenThrowException() throws Exception {
        //Given
        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloByName(any())).thenReturn(null);
        when(TipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        Exception exception = null;
        try{
            tipoDesarrolloService.createTipoDesarrollo(tipoDesarrollo);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    /**
     * Crea un tipo de desarrollo con nombre con mas de 50 caracteres
     * @Result Lanza IntranetExcepcion MAX_LENGTH_FIELD_EXCEEDED
     */
    public void givenLongNameWhenCreateTipoDesarrolloThenThrowException() throws Exception {
        //Given
        String nombre = "";
        for (int i=0; i<50; i++){
            nombre += "A";
        }

        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        tipoDesarrollo.setNombre(nombre);
        tipoDesarrollo.setIdTipoDesarrollo(ID);

        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloByName(any())).thenReturn(null).thenReturn(tipoDesarrollo);
        when(tipoDesarrolloRepository.save(tipoDesarrollo)).thenReturn(tipoDesarrollo);
        when(TipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        Exception exception = null;
        try{
            tipoDesarrolloService.createTipoDesarrollo(tipoDesarrollo);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Crea un tipo de desarrollo que ya existe
     * @Result Lanza IntranetExcepcion NameAlreadyExist
     */
    @Test
    public void givenExistingNameWhenCreateTipoDesarrolloThenThrowException() throws Exception {
        //Given
        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        tipoDesarrollo.setNombre(NOMBRE1);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloByName(any())).thenReturn(tipoDesarrollo);
        when(tipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        Exception exception = null;
        try{
            tipoDesarrolloService.createTipoDesarrollo(tipoDesarrollo);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Crea un tipo de desarrollo que no existe
     * @Result Devuelve el tipo de desarrollo creado
     */
    @Test
    public void givenNonExistingNameWhenCreateTipoDesarrolloThenOk() throws Exception {
        //Given
        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        tipoDesarrollo.setNombre(NOMBRE1);
        tipoDesarrollo.setIdTipoDesarrollo(ID);

        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloByName(any())).thenReturn(null).thenReturn(tipoDesarrollo);
        when(tipoDesarrolloRepository.save(tipoDesarrollo)).thenReturn(tipoDesarrollo);
        when(TipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        CtTiposDesarrollo createdTipoDesarrollo = tipoDesarrolloService.createTipoDesarrollo(tipoDesarrollo);

        //Then
        Assert.assertEquals(tipoDesarrollo, createdTipoDesarrollo);
    }
    /**
     * Crea un tipo de desarrollo con el nombre de otro que ya existe pero esta dado de baja
     * @Result Devuelve el tipo de desarrollo
     */
    /*
    @Test
    public void givenExistingNameWhenCreateTipoDesarrolloThenOk() throws Exception {

    }
    */

    //UPDATE
    /**
     * Actualiza un tipo de desarrollo que existe por otro con nombre = null
     * @Result Lanza IntranetException NullName
     */
    @Test
    public void givenNullNameWhenUpdateTipoDesarrolloThenThrowException(){
        //Given
        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        tipoDesarrollo.setIdTipoDesarrollo(ID);
        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloByName(any())).thenReturn(tipoDesarrollo);
        when(tipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        Exception exception = null;
        try{
            tipoDesarrolloService.updateTipoDesarrollo(tipoDesarrollo);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    /**
     * Crea un tipo de desarrollo con nombre con mas de 50 caracteres
     * @Result Lanza IntranetExcepcion MAX_LENGTH_FIELD_EXCEEDED
     */
    public void givenLongNameWhenUpdateTipoDesarrolloThenThrowException() throws Exception {
        //Given
        String nombre = "";
        for (int i=0; i<50; i++){
            nombre += "A";
        }

        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        tipoDesarrollo.setNombre(nombre);
        tipoDesarrollo.setIdTipoDesarrollo(ID);

        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloById(any())).thenReturn(tipoDesarrollo);
        when(tipoDesarrolloRepository.save(tipoDesarrollo)).thenReturn(tipoDesarrollo);
        when(TipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        Exception exception = null;
        try{
            tipoDesarrolloService.createTipoDesarrollo(tipoDesarrollo);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Actualiza un tipo de desarrollo que no existe por otro valido
     * @Result Lanza IntranetException TipoDesarrolloNotExist
     */
    @Test
    public void givenNonExistingNameWhenUpdateTipoDesarrolloThenThrowException(){
        //Given
        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        tipoDesarrollo.setIdTipoDesarrollo(ID);
        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloByName(any())).thenReturn(null);
        when(TipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        Exception exception = null;
        try{
            tipoDesarrolloService.updateTipoDesarrollo(tipoDesarrollo);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Actualiza un tipo de desarrollo que existe por otro valido
     * @Result Devuelve tipo de desarrollo actualizado
     */
    @Test
    public void givenExistingNameWhenUpdateTipoDesarrolloThenOk() throws Exception {
        //Given
        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        tipoDesarrollo.setIdTipoDesarrollo(ID);
        tipoDesarrollo.setNombre(NOMBRE1);

        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloById(any())).thenReturn(tipoDesarrollo);
        when(tipoDesarrolloRepository.save(tipoDesarrollo)).thenReturn(tipoDesarrollo);
        when(TipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        CtTiposDesarrollo updateTipoDesarrollo = tipoDesarrolloService.updateTipoDesarrollo(tipoDesarrollo);

        //Then
        Assert.assertEquals(tipoDesarrollo, updateTipoDesarrollo);
    }
    /**
     * Actualiza un tipo de desarrollo que existe por otro otro que ya existe
     * @Result Lanza IntranetException TipoDesarrolloAlreadyExist
     */
    /*
    @Test
    public void givenAlreadyExistingNameWhenUpdateTipoDesarrolloThenTrowException() throws Exception {
        //Given
        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        tipoDesarrollo.setIdTipoDesarrollo(ID);
        tipoDesarrollo.setNombre(NOMBRE1);

        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo())).thenReturn(null);
        when(tipoDesarrolloRepository.save(tipoDesarrollo)).thenReturn(tipoDesarrollo);
        when(TipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        Exception exception = null;
        try{
            tipoDesarrolloService.updateTipoDesarrollo(tipoDesarrollo);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    */

    //DELETE
    /**
     * tipoDesarrolloServiceTest_7: Da de baja un tipo de desarrollo que no existe
     * @Result Lanza IntranetException TipoDesarrolloNotExist
     */
    @Test
    public void givenNonExistingIdWhenDeleteTipoDesarrolloThenThrowException(){
        //Given
        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        tipoDesarrollo.setIdTipoDesarrollo(ID);

        TipoDesarrolloOnStartupCache desarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(desarrolloOnStartupCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo())).thenReturn(null);
        when(TipoDesarrolloOnStartupCache.getInstance()).thenReturn(desarrolloOnStartupCache);

        //When
        Exception exception = null;
        try{
            tipoDesarrolloService.dischargeTipodesarrollo(tipoDesarrollo);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * tipoDesarrolloServiceTest_8: Da de baja un tipo de desarrollo que existe
     * @Result Devuelve tipo de desarrollo dado de baja
     */
    @Test
    public void givenExistingIdWhenDeleteTipoDesarrolloThenOk() throws Exception {
        //Given
        CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
        tipoDesarrollo.setIdTipoDesarrollo(ID);

        TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(TipoDesarrolloOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getTipoDesarrolloById(any())).thenReturn(tipoDesarrollo);
        when(TipoDesarrolloOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        CtTiposDesarrollo dischargedTipoDesarrollo = tipoDesarrolloService.dischargeTipodesarrollo(tipoDesarrollo);

        //Then
        Assert.assertEquals(dischargedTipoDesarrollo, tipoDesarrollo);
    }

}

