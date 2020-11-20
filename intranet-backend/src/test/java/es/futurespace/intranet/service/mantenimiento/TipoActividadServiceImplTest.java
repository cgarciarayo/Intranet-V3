package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoActividadOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoActividadRepository;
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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

/**
 * Clase Test para los test unitarios de TipoActivdad
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*", "jass"})
@PrepareForTest({SecurityUtils.class, TipoActividadOnStartupCache.class, AuthoritiesConstants.class})
public class TipoActividadServiceImplTest {

    private final static String NAME = "nombre";
    private final static String ID_CIA_USER = "idCiaUsuario";
    private final static Integer ID_TIPO_ACTIVIDAD = 0;

    @Mock
    private TipoActividadRepository tipoActividadRepository;

    @InjectMocks
    TipoActividadServiceImpl tipoActividadService;

    /**
     * Inicializa Mockito y carga las caches
     */
    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(TipoActividadOnStartupCache.class);
    }

    /**
     * Crea un TipoActividad con el nombre = null
     */
    @Test
    public void givenNullNameWhenCreateTipoActividadThrowException() {
        //given
        CtTiposActividad tiposActividad = new CtTiposActividad();
        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        when(tipoActividadOnStartupCache.getTipoActividadByName(any())).thenReturn(null);
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        // when
        Exception exception = null;
        try {
            tipoActividadService.createTipoActividad(tiposActividad, ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Crea un TipoActividad con el nombre ya creado
     */
    @Test
    public void givenExistingTipoActividadWhenCreateTipoActividadThrowException() {
        //given
        CtTiposActividad tiposActividad = new CtTiposActividad();
        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        tiposActividad.setNombre(NAME);

        when(tipoActividadOnStartupCache.getTipoActividadByName(any())).thenReturn(tiposActividad);
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        // when
        Exception exception = null;
        try {
            tipoActividadService.createTipoActividad(tiposActividad, ID_CIA_USER);
        } catch (Exception t) {
            exception = t;
        }

        //then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Crea un TipoActividad no existente
     *
     * @throws Exception lanza una excepción general
     */
    @Test
    public void givenNotExistingTipoActividadWhenCreateTipoActividadThenOk() throws Exception {
        //given
        CtTiposActividad tiposActividad = new CtTiposActividad();
        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        tiposActividad.setNombre(NAME);
        tiposActividad.setIdCiaUsuarioAlta(1);

        when(tipoActividadOnStartupCache.getTipoActividadByName(any())).thenReturn(null);
        when(tipoActividadRepository.save(tiposActividad)).thenReturn(tiposActividad);
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        // when
        CtTiposActividad createdTipoActividad = tipoActividadService.createTipoActividad(tiposActividad, ID_CIA_USER);

        //then
        Assert.assertEquals(tiposActividad, createdTipoActividad);
    }

    /**
     * Modifica un TipoActividad con un nombre = null
     */
    @Test
    public void givenNullNameWhenUpdateTipoActividadThrowException() {
        //given
        CtTiposActividad tiposActividad = new CtTiposActividad();
        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        tiposActividad.setIdCiaUsuarioAlta(1);

        when(tipoActividadOnStartupCache.getTipoActividadByName(any())).thenReturn(tiposActividad);
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        // when
        Exception exception = null;
        try {
            tipoActividadService.updateTipoActividad(tiposActividad, ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Modifica un TipoActividad inexistente por otro valido
     */
    @Test
    public void givenNonExistingTipoActividadWhenUpdateTipoActividadThrowException() {
        //given
        CtTiposActividad tiposActividad = new CtTiposActividad();
        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        when(tipoActividadOnStartupCache.getTipoActividadByName(any())).thenReturn(tiposActividad);
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        // when
        Exception exception = null;
        try {
            tipoActividadService.updateTipoActividad(tiposActividad, ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }
        //then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Modifica un TipoActividad existente por otro valido
     *
     * @throws Exception lanza una excepción general
     */
    @Test
    public void givenExistingTipoActividadWhenUpdateTipoActividadThenOk() throws Exception {
        //given
        CtTiposActividad tiposActividad = new CtTiposActividad();
        Empleado empleado = new Empleado();

        PowerMockito.mockStatic(SecurityUtils.class);
        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        tiposActividad.setIdTipoActividad(ID_TIPO_ACTIVIDAD);
        tiposActividad.setIdCiaUsuarioAlta(1);
        tiposActividad.setNombre(NAME);
        empleado.setIdEmpleadoCia(1);

        when(tipoActividadOnStartupCache.getTipoActividadById(any())).thenReturn(tiposActividad);
        when(tipoActividadRepository.save(tiposActividad)).thenReturn(tiposActividad);
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        // when
        CtTiposActividad updatedTiposActividad = tipoActividadService.updateTipoActividad(tiposActividad, ID_CIA_USER);

        //then
        Assert.assertEquals(tiposActividad, updatedTiposActividad);
    }

    /**
     * Elimina un TipoActividad que no existe
     */
    @Test
    public void givenNonExistingTipoActividadWhenDeleteTipoActividadThenThrowException() {
        //given
        CtTiposActividad tiposActividad = new CtTiposActividad();

        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        tiposActividad.setIdTipoActividad(ID_TIPO_ACTIVIDAD);

        when(tipoActividadOnStartupCache.getTipoActividadById(tiposActividad.getIdTipoActividad())).thenReturn(null);
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        //when
        Exception exception = null;
        try {
            tipoActividadService.bajaTipoActividad(tiposActividad.getIdTipoActividad(), ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Elimina un TipoActividad que sí existe
     *
     * @throws Exception lanza una excepción general
     */
    @Test
    public void givenExistingTipoActividadWhenDeleteTipoActividadThenOk() throws Exception {
        //given
        CtTiposActividad tiposActividad = new CtTiposActividad();
        Empleado empleado = new Empleado();

        PowerMockito.mockStatic(SecurityUtils.class);
        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        tiposActividad.setIdTipoActividad(ID_TIPO_ACTIVIDAD);
        tiposActividad.setIdCiaUsuarioBaja(2);
        tiposActividad.setFechaBaja(new Date(System.currentTimeMillis()));
        empleado.setIdEmpleadoCia(1);

        when(tipoActividadOnStartupCache.getTipoActividadById(any())).thenReturn(tiposActividad);
        when(tipoActividadRepository.saveAndFlush(tiposActividad)).thenReturn(tiposActividad);
        when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleado.getIdEmpleadoCia());
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        //when
        CtTiposActividad deletedTipoActividad= tipoActividadService.bajaTipoActividad(tiposActividad.getIdTipoActividad(), ID_CIA_USER);

        //then
        Assert.assertEquals(deletedTipoActividad, tiposActividad);
    }

    /**
     * Devuelve una lista de TipoActividad activas
     */
    @Test
    public void getTiposActividadActivasListOk() {
        //given
        CtTiposActividad tiposActividad = new CtTiposActividad();
        List<CtTiposActividad> tiposActividadesList = new ArrayList<>();

        tiposActividad.setNombre(NAME);

        when(tipoActividadRepository.findTiposActividadActivos()).thenReturn(tiposActividadesList);

        //when
        List<CtTiposActividad> listedTiposActividad = tipoActividadService.getTipoActividadActivas(ID_CIA_USER, true);

        //then
        Assert.assertEquals(listedTiposActividad, tiposActividadesList);
    }

    // VALIDATIONS

    /**
     * Valida que el nombre de TipoActividad no sea nombre = null
     */
    @Test
    public void givenNullNameWhenValidateNameThrowException(){
        //When
        Exception exception = null;
        try{
            tipoActividadService.validateName(null, ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /**
     * Valida que el id de TipoActividad no sea null
     */
    @Test
    public void givenNullIdWhenValidateIdThrowException(){
        //When
        Exception exception = null;
        try{
            tipoActividadService.validateId(null, ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
}