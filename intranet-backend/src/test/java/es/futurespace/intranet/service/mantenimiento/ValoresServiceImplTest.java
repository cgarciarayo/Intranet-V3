package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.onstartup.ValoresOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, ValoresOnStartupCache.class, AuthoritiesConstants.class})
public class ValoresServiceImplTest {

    private final static String DESCRIPCION1 = "Nombre1Test";
    private final static String DESCRIPCION2 = "Nombre2Test";
    private final static Integer TIPO1 = 001;
    private final static Integer TIPO2 = 002;
    private final static Integer VALOR1 = 1;
    private final static Integer VALOR2 = 2;
    private final static String CLAVE1 = "Clave1Test";
    private final static String CLAVE2 = "Clave1Test";


    private final static Integer ID = 0;

    @Mock
    private ValoresRepository valoresRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private ValoresServiceImpl valoresService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ValoresOnStartupCache.class);
    }

    //Create

    @Test
    /**
     * Crea un tipo de desarrollo con nombre = null
     * @Result Lanza IntranetExcepcion NullName
     */
    public void givenNullNameWhenCreateValoresThenThrowException() throws Exception {
        //Given
        CtValores valores = new CtValores();
        ValoresOnStartupCache valoresOnStartupCache = Mockito.mock(ValoresOnStartupCache.class);

        when(valoresOnStartupCache.getValoresByDesc(any())).thenReturn(null);
        when(ValoresOnStartupCache.getInstance()).thenReturn(valoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            valoresService.createValores(valores);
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
    public void givenExistingNameWhenCreateValoresThenThrowException() throws Exception {
        //Given
        CtValores valores = new CtValores();
        ValoresOnStartupCache valoresOnStartupCache = Mockito.mock(ValoresOnStartupCache.class);

        valores.setDescripcion(DESCRIPCION1);

        when(valoresOnStartupCache.getValoresByDesc(any())).thenReturn(valores);
        when(valoresOnStartupCache.getInstance()).thenReturn(valoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            valoresService.createValores(valores);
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
    public void givenNonExistingNameWhenCreateValoresThenOk() throws Exception {
        //Given
        CtValores valores = new CtValores();
        valores.setDescripcion(DESCRIPCION2);
        valores.setValor(VALOR2);
        valores.setTipo(TIPO2);
        valores.setClave(CLAVE2);
        valores.setIdValores(ID);

        ValoresOnStartupCache valoresOnStartupCache = Mockito.mock(ValoresOnStartupCache.class);

        when(valoresOnStartupCache.getValoresByDesc(any())).thenReturn(null).thenReturn(valores);
        when(valoresRepository.save(valores)).thenReturn(valores);
        when(ValoresOnStartupCache.getInstance()).thenReturn(valoresOnStartupCache);

        //When
        CtValores createdTipoDesarrollo = valoresService.createValores(valores);

        //Then
        Assert.assertEquals(valores, createdTipoDesarrollo);
    }

    //UPDATE
    /**
     * Actualiza un tipo de desarrollo que existe por otro con nombre = null
     * @Result Lanza IntranetException NullName
     */
    @Test
    public void givenNullNameWhenUpdateValoresThenThrowException(){
        //Given
        CtValores valores = new CtValores();
        valores.setIdValores(ID);
        ValoresOnStartupCache valoresOnStartupCache = Mockito.mock(ValoresOnStartupCache.class);

        when(valoresOnStartupCache.getValoresByDesc(any())).thenReturn(valores);
        when(valoresOnStartupCache.getInstance()).thenReturn(valoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            valoresService.updateValores(valores);
        } catch (Exception e) {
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
    public void givenNonExistingNameWhenUpdateValoresThenThrowException(){
        //Given
        CtValores valores = new CtValores();
        valores.setIdValores(ID);
        ValoresOnStartupCache tipoDesarrolloOnStartupCache = Mockito.mock(ValoresOnStartupCache.class);

        when(tipoDesarrolloOnStartupCache.getValoresByDesc(any())).thenReturn(null);
        when(ValoresOnStartupCache.getInstance()).thenReturn(tipoDesarrolloOnStartupCache);

        //When
        Exception exception = null;
        try{
             valoresService.updateValores(valores);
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
    public void givenExistingNameWhenUpdateValoresThenOk() throws Exception {
        //Given
        CtValores valores = new CtValores();
        valores.setIdValores(ID);
        valores.setDescripcion(DESCRIPCION1);
        valores.setClave(CLAVE1);
        valores.setTipo(TIPO1);
        valores.setValor(VALOR1);

        ValoresOnStartupCache valoresOnStartupCache = Mockito.mock(ValoresOnStartupCache.class);

        when(valoresOnStartupCache.getValoresByDesc(any())).thenReturn(valores);
        when(valoresRepository.save(valores)).thenReturn(valores);
        when(ValoresOnStartupCache.getInstance()).thenReturn(valoresOnStartupCache);

        //When
        CtValores updateTipoDesarrollo = valoresService.updateValores(valores);

        //Then
        Assert.assertEquals(valores, updateTipoDesarrollo);
    }
    

    //DELETE
    /**
     * tipoDesarrolloServiceTest_7: Da de baja un tipo de desarrollo que no existe
     * @Result Lanza IntranetException TipoDesarrolloNotExist
     */
    @Test
    public void givenNonExistingIdWhenDeleteValoresThenThrowException(){
        //Given
        CtValores valores = new CtValores();
        valores.setIdValores(ID);

        ValoresOnStartupCache valoresOnStartupCache = Mockito.mock(ValoresOnStartupCache.class);

        when(valoresOnStartupCache.getValoresById(valores.getIdValores())).thenReturn(null);
        when(ValoresOnStartupCache.getInstance()).thenReturn(valoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            valoresService.bajaValores(valores);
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
    public void givenExistingIdWhenDeleteValoresThenOk() throws Exception {
        //Given
        CtValores valores = new CtValores();
        valores.setIdValores(ID);

        ValoresOnStartupCache valoresOnStartupCache = Mockito.mock(ValoresOnStartupCache.class);

        when(valoresOnStartupCache.getValoresByDesc(any())).thenReturn(valores);
        when(ValoresOnStartupCache.getInstance()).thenReturn(valoresOnStartupCache);

        //When
        CtValores dischargedTipoDesarrollo = valoresService.bajaValores(valores);

        //Then
        Assert.assertEquals(dischargedTipoDesarrollo, valores);
    }
}
