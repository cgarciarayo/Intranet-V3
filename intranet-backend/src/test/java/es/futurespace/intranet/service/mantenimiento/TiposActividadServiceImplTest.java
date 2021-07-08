package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoActividadOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TiposActividadRepository;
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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

/**
 * Clase Test para los test unitarios de TipoActivdad
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*", "jass"})
@PrepareForTest({SecurityUtils.class, TipoActividadOnStartupCache.class, AuthoritiesConstants.class})
public class TiposActividadServiceImplTest {

    private final static String NAME = "nombre";
    private final static String ID_CIA_USER = "idCiaUsuario";
    private final static Integer ID_TIPO_ACTIVIDAD = 0;

    @Mock
    private TiposActividadRepository tiposActividadRepository;

    @InjectMocks
    TiposActividadServiceImpl tiposActividadService;

    /**
     * Inicializa Mockito y carga las caches
     */
    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(TipoActividadOnStartupCache.class);
        ReflectionTestUtils.setField(tiposActividadService,
                "tiposActividadRepository",
                tiposActividadRepository);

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
            tiposActividadService.createTipoActividad(tiposActividad, ID_CIA_USER);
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
            tiposActividadService.createTipoActividad(tiposActividad, ID_CIA_USER);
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
        when(tiposActividadRepository.save(tiposActividad)).thenReturn(tiposActividad);
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        // when
        CtTiposActividad createdTipoActividad = tiposActividadService.createTipoActividad(tiposActividad, ID_CIA_USER);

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
            tiposActividadService.updateTipoActividad(tiposActividad, ID_CIA_USER);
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
            tiposActividadService.updateTipoActividad(tiposActividad, ID_CIA_USER);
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
        tiposActividad.setIdTipoActividad(ID_TIPO_ACTIVIDAD);
        tiposActividad.setIdCiaUsuarioAlta(1);
        tiposActividad.setNombre(NAME);

        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        when(tipoActividadOnStartupCache.getTipoActividadById(any())).thenReturn(tiposActividad);
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);
        when(tiposActividadRepository.findById(any())).thenReturn(Optional.of(tiposActividad));

        //When
        CtTiposActividad updatedTiposActividad = tiposActividadService.updateTipoActividad(tiposActividad, ID_CIA_USER);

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
            tiposActividadService.bajaTipoActividad(tiposActividad.getIdTipoActividad(), ID_CIA_USER);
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
        EmEmpleados empleado = new EmEmpleados();

        PowerMockito.mockStatic(SecurityUtils.class);
        TipoActividadOnStartupCache tipoActividadOnStartupCache = Mockito.mock(TipoActividadOnStartupCache.class);

        tiposActividad.setIdTipoActividad(ID_TIPO_ACTIVIDAD);
        tiposActividad.setIdCiaUsuarioBaja(2);
        tiposActividad.setFechaBaja(new Date(System.currentTimeMillis()));
        empleado.setIdCiaEmpleado(1);

        when(tipoActividadOnStartupCache.getTipoActividadById(any())).thenReturn(tiposActividad);
        when(tiposActividadRepository.saveAndFlush(tiposActividad)).thenReturn(tiposActividad);
        when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleado.getIdCiaEmpleado());
        when(TipoActividadOnStartupCache.getInstance()).thenReturn(tipoActividadOnStartupCache);

        //when
        CtTiposActividad deletedTipoActividad= tiposActividadService.bajaTipoActividad(tiposActividad.getIdTipoActividad(), ID_CIA_USER);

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

        when(tiposActividadRepository.findTiposActividadActivos()).thenReturn(tiposActividadesList);

        //when
        List<CtTiposActividad> listedTiposActividad = tiposActividadService.getTipoActividadActivas(ID_CIA_USER, true);

        //then
        Assert.assertEquals(listedTiposActividad, tiposActividadesList);
    }
}