
package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.onstartup.EstadosOfertaOnStartupCache;
import es.futurespace.intranet.cache.onstartup.TipoDesarrolloOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EstadoOfertaRepository;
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
@PrepareForTest({SecurityUtils.class, EstadosOfertaOnStartupCache.class, AuthoritiesConstants.class})
public class EstadosOfertaServiceImplTest {

    private final static String NOMBRE1 = "Nombre1Test";
    private final static String NOMBRE2 = "Nombre2Test";
    private final static Integer ID = 0;

    @Mock
    private EstadoOfertaRepository estadoOfertaRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private EstadosOfertaServiceImpl estadosOfertaService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(EstadosOfertaOnStartupCache.class);
    }

    //Create

    @Test
    /**
     * Crea un estado de oferta con nombre = null
     * @Result Lanza IntranetExcepcion NullName
     */
    public void givenNullNameWhenCreateEstadoOfertaThenThrowException() throws Exception {
        //Given
        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        EstadosOfertaOnStartupCache estadosOfertaCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        when(estadosOfertaCache.getEstadoOfertaByName(any())).thenReturn(null);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadosOfertaCache);

        //When
        Exception exception = null;
        try{
            estadosOfertaService.createEstadoOferta(estadoOferta);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    /**
     * Crea un estado de oferta con nombre con mas de 50 caracteres
     * @Result Lanza IntranetExcepcion MAX_LENGTH_FIELD_EXCEEDED
     */
    public void givenLongNameWhenCreateEstadoOfertaThenThrowException() throws Exception {
        //Given
        String nombre = "";
        for (int i=0; i<50; i++){
            nombre += "A";
        }

        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        estadoOferta.setNombre(nombre);
        estadoOferta.setIdEstadoOferta(ID);

        EstadosOfertaOnStartupCache estadosOfertaOnStartupCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        when(estadosOfertaOnStartupCache.getEstadoOfertaByName(any())).thenReturn(null).thenReturn(estadoOferta);
        when(estadoOfertaRepository.save(estadoOferta)).thenReturn(estadoOferta);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadosOfertaOnStartupCache);

        //When
        Exception exception = null;
        try{
            estadosOfertaService.createEstadoOferta(estadoOferta);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Crea un estado de oferta que ya existe
     * @Result Lanza IntranetExcepcion NameAlreadyExist
     */
    @Test
    public void givenExistingNameWhenCreateEstadoOfertaThenThrowException() throws Exception {
        //Given
        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        EstadosOfertaOnStartupCache estadosOfertaCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        estadoOferta.setNombre(NOMBRE1);

        when(estadosOfertaCache.getEstadoOfertaByName(any())).thenReturn(estadoOferta);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadosOfertaCache);

        //When
        Exception exception = null;
        try{
            estadosOfertaService.createEstadoOferta(estadoOferta);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Crea un estado de oferta que no existe
     * @Result Devuelve el estado de oferta creado
     */
    @Test
    public void givenNonExistingNameWhenCreateEstadoOfertaThenOk() throws Exception {
        //Given
        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        estadoOferta.setNombre(NOMBRE1);
        estadoOferta.setIdEstadoOferta(ID);

        EstadosOfertaOnStartupCache estadosOfertaCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        when(estadosOfertaCache.getEstadoOfertaByName(any())).thenReturn(null).thenReturn(estadoOferta);
        when(estadoOfertaRepository.save(estadoOferta)).thenReturn(estadoOferta);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadosOfertaCache);

        //When
        CtEstadosOferta createdEstadoOferta = estadosOfertaService.createEstadoOferta(estadoOferta);

        //Then
        Assert.assertEquals(estadoOferta, createdEstadoOferta);
    }
    /**
     * Crea un estado de oferta con el nombre de otro que ya existe pero esta dado de baja
     * @Result Devuelve el esatado de oferta
     */
    /*
    @Test
    public void givenExistingNameWhenCreateEstadoOfertaThenOk() throws Exception {

    }
    */

    //UPDATE
    /**
     * Actualiza un estado de oferta que existe por otro con nombre = null
     * @Result Lanza IntranetException NullName
     */
    @Test
    public void givenNullNameWhenUpdateEstadoOfertaThenThrowException(){
        //Given
        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        estadoOferta.setIdEstadoOferta(ID);
        EstadosOfertaOnStartupCache estadosOfertaCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        when(estadosOfertaCache.getEstadoOfertaByName(any())).thenReturn(estadoOferta);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadosOfertaCache);

        //When
        Exception exception = null;
        try{
            estadosOfertaService.updateEstadoOferta(estadoOferta);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    /**
     * Actualiza un estado de oferta con nombre con mas de 50 caracteres
     * @Result Lanza IntranetExcepcion MAX_LENGTH_FIELD_EXCEEDED
     */
    public void givenLongNameWhenUpdateEstadoOfertaThenThrowException() throws Exception {
        //Given
        String nombre = "";
        for (int i=0; i<50; i++){
            nombre += "A";
        }

        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        estadoOferta.setNombre(nombre);
        estadoOferta.setIdEstadoOferta(ID);

        EstadosOfertaOnStartupCache estadosOfertaOnStartupCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        when(estadosOfertaOnStartupCache.getEstadoOfertaById(any())).thenReturn(estadoOferta);
        when(estadoOfertaRepository.save(estadoOferta)).thenReturn(estadoOferta);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadosOfertaOnStartupCache);

        //When
        Exception exception = null;
        try{
            estadosOfertaService.createEstadoOferta(estadoOferta);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Actualiza un estado de oferta que no existe por otro valido
     * @Result Lanza IntranetException EstadoOfertaNotExist
     */
    @Test
    public void givenNonExistingNameWhenUpdateEstadoOfertaThenThrowException(){
        //Given
        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        estadoOferta.setIdEstadoOferta(ID);
        EstadosOfertaOnStartupCache estadoOfertaCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        when(estadoOfertaCache.getEstadoOfertaByName(any())).thenReturn(null);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadoOfertaCache);

        //When
        Exception exception = null;
        try{
            estadosOfertaService.updateEstadoOferta(estadoOferta);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Actualiza un estado de oferta que existe por otro valido
     * @Result Devuelve estado de oferta actualizado
     */
    @Test
    public void givenExistingNameWhenUpdateEstadoOfertaThenOk() throws Exception {
        //Given
        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        estadoOferta.setIdEstadoOferta(ID);
        estadoOferta.setNombre(NOMBRE1);

        EstadosOfertaOnStartupCache estadosOfertaCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        when(estadosOfertaCache.getEstadoOfertaById(any())).thenReturn(estadoOferta);
        when(estadoOfertaRepository.save(estadoOferta)).thenReturn(estadoOferta);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadosOfertaCache);

        //When
        CtEstadosOferta updatedEstadoOferta = estadosOfertaService.updateEstadoOferta(estadoOferta);

        //Then
        Assert.assertEquals(estadoOferta, updatedEstadoOferta);
    }
    /**
     * Actualiza un estado de oferta que existe por otro otro que ya existe
     * @Result Lanza IntranetException EstadoOfertaAlreadyExist
     */
    /*
    @Test
    public void givenAlreadyExistingNameWhenUpdateEstadoOfertaThenTrowException() throws Exception {

    }

    */

    //DELETE
    /**
     * Da de baja un estado de oferta que no existe
     * @Result Lanza IntranetException EstadoOfertaNotExist
     */
    @Test
    public void givenNonExistingIdWhenDeleteEstadoOfertaThenThrowException(){
        //Given
        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        estadoOferta.setIdEstadoOferta(ID);

        EstadosOfertaOnStartupCache estadoOfertaCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        when(estadoOfertaCache.getEstadoOfertaById(estadoOferta.getIdEstadoOferta())).thenReturn(null);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadoOfertaCache);

        //When
        Exception exception = null;
        try{
            estadosOfertaService.dischargeEstadoOferta(estadoOferta);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Da de baja un estado de oferta que existe
     * @Result Devuelve estado de oferta dado de baja
     */
    @Test
    public void givenExistingIdWhenDeleteEstadoOfertaThenOk() throws Exception {
        //Given
        CtEstadosOferta estadoOferta = new CtEstadosOferta();
        estadoOferta.setIdEstadoOferta(ID);

        EstadosOfertaOnStartupCache estadoOfertaCache = Mockito.mock(EstadosOfertaOnStartupCache.class);

        when(estadoOfertaCache.getEstadoOfertaById(any())).thenReturn(estadoOferta);
        when(EstadosOfertaOnStartupCache.getInstance()).thenReturn(estadoOfertaCache);

        //When
        CtEstadosOferta dischargedEstadoOferta = estadosOfertaService.dischargeEstadoOferta(estadoOferta);

        //Then
        Assert.assertEquals(dischargedEstadoOferta, estadoOferta);
    }

}

