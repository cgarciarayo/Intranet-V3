package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.cache.onstartup.UnidadesEjecucionOnStartupCache;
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
import java.util.*;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, UnidadesEjecucionOnStartupCache.class, AuthoritiesConstants.class})
public class UnidadesEjecucionServiceImplTest {

    @Mock
    private UnidadEjecucionRepository unidadEjecucionRepository;

//    @Mock
//    private DirectorUnidadesEjecucionRepository directorUnidadesEjecucionRepository;

    @InjectMocks
    UnidadesEjecucionServiceImpl unidadesEjecucionService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(UnidadesEjecucionOnStartupCache.class);
    }

    @Test
    public void givenNullDescriptionWhenCreateUnidadEjecucionThrowException() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionByDesc(any())).thenReturn(null);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        // when
        Exception exception = null;
        try {
            CtUnidadesEjecucion createdUnidadEjecucion = unidadesEjecucionService.createUnidadEjecucion(unidadEjecucion, trid);
        } catch (Exception e) {
            exception = e;
        }

        //then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullIdCiaDirectorWhenCreateUnidadEjecucionThrowException() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setNombre("una descripcion");
        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionByDesc(any())).thenReturn(null);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        // when
        Exception exception = null;
        try {
            CtUnidadesEjecucion createdUnidadEjecucion = unidadesEjecucionService.createUnidadEjecucion(unidadEjecucion, trid);
        } catch (Exception e) {
            exception = e;
        }

        //then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingUEWhenCreateUnidadEjecucionThrowEx() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setNombre("una descripcion");
        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionByDesc(any())).thenReturn(unidadEjecucion);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        // when
        Exception exception = null;
        try {
            CtUnidadesEjecucion createdUnidadEjecucion = unidadesEjecucionService.createUnidadEjecucion(unidadEjecucion, trid);
        } catch (Exception t) {
            exception = t;
        }

        //then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNotExistingUEWhenCreateUnidadEjecucionThenOk() throws Exception {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadEjecucionList = new ArrayList<>();

        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setNombre("una descripcion");
        unidadEjecucion.setIdCiaDirector(1);
        String trid = "id";


        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionByDesc(any())).thenReturn(null);
        when(unidadEjecucionRepository.save(unidadEjecucion)).thenReturn(unidadEjecucion);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        // when
        CtUnidadesEjecucion createdUnidadEjecucion = unidadesEjecucionService.createUnidadEjecucion(unidadEjecucion, trid);

        //then
        Assert.assertEquals(unidadEjecucion, createdUnidadEjecucion);
    }

    @Test
    public void givenNullDescriptionWhenEditUnidadEjecucionThrowException() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setIdCiaDirector(1);
        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionByDesc(any())).thenReturn(unidadEjecucion);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        // when
        Exception exception = null;
        try {
            CtUnidadesEjecucion updatedUnidadEjecucion = unidadesEjecucionService.updateUnidadEjecucion(unidadEjecucion, trid);
        } catch (Exception e) {
            exception = e;
        }

        //then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullIdCiaDirectorWhenUpdateUnidadEjecucionThrowException() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setNombre("una descripcion");
        unidadEjecucion.setId(1);
        unidadEjecucion.setIdCiaDirector(null);
        String trid = "id";


        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionByDesc(any())).thenReturn(unidadEjecucion);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        // when
        Exception exception = null;
        try {
            CtUnidadesEjecucion updatedUnidadEjecucion = unidadesEjecucionService.updateUnidadEjecucion(unidadEjecucion, trid);
        } catch (Exception e) {
            exception = e;
        }

        //then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingUEWhenUpdateUnidadEjecucionThrowException() throws IntranetInvalidParamException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionByDesc(any())).thenReturn(null);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        // when
        Exception exception = null;
        try {
            CtUnidadesEjecucion updatedUnidadEjecucion = unidadesEjecucionService.updateUnidadEjecucion(unidadEjecucion, trid);
        } catch (Exception e) {
            exception = e;
        }
        //then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingUEWhenUpdateUnidadEjecucionThenOk() throws Exception {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        Empleado empleado = new Empleado();

        PowerMockito.mockStatic(SecurityUtils.class);
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setId(1);
        unidadEjecucion.setIdCiaDirector(1);
        unidadEjecucion.setIdCiaPM(1);
        unidadEjecucion.setNombre("descripcion");
        String trid = "id";
        empleado.setIdEmpleadoCia(1);

        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionById(any())).thenReturn(unidadEjecucion);
        when(unidadEjecucionRepository.save(unidadEjecucion)).thenReturn(unidadEjecucion);
        when(SecurityUtils.getCurrentUser()).thenReturn(empleado);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        // when
        CtUnidadesEjecucion updatedUnidadEjecucion = unidadesEjecucionService.updateUnidadEjecucion(unidadEjecucion, trid);

        //then
        Assert.assertEquals(unidadEjecucion, updatedUnidadEjecucion);
    }

    @Test
    public void givenNonExistingUnidadEjecucionWhenDeleteUnidadEjecucionThenThrowException() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();

        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setId(1);
        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionById(unidadEjecucion.getId())).thenReturn(null);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        //when
        Exception exception = null;
        try {
            CtUnidadesEjecucion deletedUnidadEjecucion = unidadesEjecucionService.deleteUnidadEjecucion(unidadEjecucion.getId(), trid);
        } catch (Exception e) {
            exception = e;
        }

        //then
        Assert.assertEquals(IntranetException.class, exception.getClass());

    }

    @Test
    public void givenExistingUnidadEjecucionWhenDeleteUnidadEjecucionThenOk() throws Exception {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        Empleado empleado = new Empleado();

        PowerMockito.mockStatic(SecurityUtils.class);
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setId(1);
        unidadEjecucion.setIdCiaUsuarioBaja(2);
        unidadEjecucion.setFechaBaja(new Date(System.currentTimeMillis()));
        String trid = "id";
        empleado.setIdEmpleadoCia(1);

        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionById(any())).thenReturn(unidadEjecucion);
        when(unidadEjecucionRepository.saveAndFlush(unidadEjecucion)).thenReturn(unidadEjecucion);
        when(SecurityUtils.getCurrentUserUidCia()).thenReturn(empleado.getIdEmpleadoCia());
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        //when
        CtUnidadesEjecucion deletedUnidadEjecucion = unidadesEjecucionService.deleteUnidadEjecucion(unidadEjecucion.getId(), trid);

        //then
        Assert.assertEquals(deletedUnidadEjecucion, unidadEjecucion);
    }


    @Test
    public void setEmpleadosOk() {
        //given
        List<CtUnidadesEjecucion> unidadEjecucion = new ArrayList<>();
        List<UnidadesEjecucionDTO> unidadesEjecucionDTOS = new ArrayList<>();

        String trid = "id";

        //when
        List<UnidadesEjecucionDTO> setEmpleados = unidadesEjecucionService.setEmpleados(unidadEjecucion, trid);

        //then
        Assert.assertEquals(setEmpleados, unidadesEjecucionDTOS);

    }

    @Test
    public void getUnidadesEjecucionActivasListOk() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadEjecucionList = new ArrayList<>();

        unidadEjecucion.setNombre("una descripcion");
        String trid = "id";

        when(unidadEjecucionRepository.searchActives()).thenReturn(unidadEjecucionList);

        //when
        List<CtUnidadesEjecucion> listedUnidades = unidadesEjecucionService.getUnidadesEjecucionActivasList(trid);

        //then
        Assert.assertEquals(listedUnidades, unidadEjecucionList);
    }

    @Test
    public void getAllUnidadesEjecucionNoPage() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadEjecucionList = new ArrayList<>();

        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setNombre("una descripcion");
        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getAllUnidadEjecucion()).thenReturn(unidadEjecucionList);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        //when
        List<CtUnidadesEjecucion> listedUnidades = unidadesEjecucionService.getAllUnidadesEjecucionNoPage(trid);

        //then
        Assert.assertEquals(listedUnidades, unidadEjecucionList);
    }

    @Test
    public void listUnidadesEjecucionByUserAuthorityWhenAdminOk() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadEjecucionList = new ArrayList<>();
        Empleado empleado = new Empleado();

        PowerMockito.mock(AuthoritiesConstants.class);
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        Authority authority = new Authority(AuthoritiesConstants.ADMIN);

        unidadEjecucion.setNombre("una descripcion");
        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getAllUnidadEjecucion()).thenReturn(unidadEjecucionList);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        //when
        List<CtUnidadesEjecucion> listedUnidades = unidadesEjecucionService.listUnidadesEjecucionByUserAuthority(empleado, trid);

        //then
        Assert.assertEquals(listedUnidades, unidadEjecucionList);
    }

    @Test
    public void listUnidadesEjecucionByUserAuthorityWhenNotAdminOk() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadEjecucionList = new ArrayList<>();

        Empleado empleado = new Empleado();

        PowerMockito.mock(AuthoritiesConstants.class);
        PowerMockito.mockStatic(UnidadesEjecucionOnStartupCache.class);
        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        Authority authority = new Authority(AuthoritiesConstants.JEFE_PROYECTO);

        unidadEjecucion.setNombre("una descripcion");
        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getAllUnidadEjecucion()).thenReturn(unidadEjecucionList);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        //when
        List<CtUnidadesEjecucion> listedUnidades = unidadesEjecucionService.listUnidadesEjecucionByUserAuthority(empleado, trid);

        //then
        Assert.assertEquals(listedUnidades, unidadEjecucionList);
    }

    @Test
    public void getUnidadEjecucionByIdOk() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();

        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setId(1);
        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionById(unidadEjecucion.getId())).thenReturn(unidadEjecucion);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        //when
        CtUnidadesEjecucion obtainedUnidadEjecucion = unidadesEjecucionService.getUnidadEjecucionById(unidadEjecucion.getId(), trid);

        //then
        Assert.assertEquals(obtainedUnidadEjecucion, unidadEjecucion);
    }

    @Test
    public void getAllIdsUnidadesEjecucionoK() throws IntranetException {
        //given
        List<Integer> unidadEjecucionIdsList = new ArrayList<>();

        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        String trid = "id";

        when(unidadesEjecucionOnStartupCache.getAllUnidadEjecucionIdList()).thenReturn(unidadEjecucionIdsList);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);


        //when
        List<Integer> idsList = unidadesEjecucionService.getAllIdsUnidadesEjecucion(trid);

        //then
        Assert.assertEquals(idsList, unidadEjecucionIdsList);
    }

    @Test
    public void findUnidadEjecucionByDescriptionOk() throws IntranetException {
        //given
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();

        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        unidadEjecucion.setNombre("descripcion");
        String trid = "id";


        when(unidadesEjecucionOnStartupCache.getUnidadEjecucionByDesc(unidadEjecucion.getNombre())).thenReturn(unidadEjecucion);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        //when
        CtUnidadesEjecucion obtainedUnidadEjecucion = unidadesEjecucionService.findUnidadEjecucionByName(unidadEjecucion.getNombre(), trid);

        //then
        Assert.assertEquals(obtainedUnidadEjecucion, unidadEjecucion);
    }

    @Test
    public void listUnidadesEjecucionByIdEmpleadoOK() throws IntranetException {
        //given
        List<CtUnidadesEjecucion> unidadEjecucionList = new ArrayList<>();
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        Empleado empleado = new Empleado();

        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        String trid = "id";
        empleado.setIdEmpleadoCia(1);
        empleado.setId(1L);
        unidadEjecucion.setIdCiaDirector(1);
        unidadEjecucionList.add(unidadEjecucion);

        when(unidadesEjecucionOnStartupCache.unidadEjecucionPosibles(empleado.getId().intValue())).thenReturn(unidadEjecucionList);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        //when
        List<CtUnidadesEjecucion> listedUnidades = unidadesEjecucionService.listUnidadesEjecucionByIdEmpleado(empleado.getId(), trid);

        //then
        Assert.assertEquals(listedUnidades, unidadEjecucionList);

    }

//    @Test
//    public void findIdsDirectoresOk() throws IntranetException {
//        //given
//        List<Long> idsDirectores = new ArrayList<>();
//        String trid = "id";
//        idsDirectores.add(1L);
//        idsDirectores.add(2L);
//
//        when(directorUnidadesEjecucionRepository.getAllDirector()).thenReturn(idsDirectores);
//
//        // when
//        List<Long> foundIdsDirectores = unidadesEjecucionService.findIdsDirectores(trid);
//
//        //then
//        Assert.assertEquals(idsDirectores, foundIdsDirectores);
//    }

//    @Test
//    public void findIdUnidadesEjecucionByIdsDirectoresOk() throws IntranetException {
//        //given
//        List<Long> idsDirectores = new ArrayList<>();
//        List<Long> idsUnidadesEjecucion = new ArrayList<>();
//
//        String trid = "id";
//        idsDirectores.add(1L);
//        idsDirectores.add(2L);
//        idsUnidadesEjecucion.add(1L);
//        idsUnidadesEjecucion.add(2L);
//
//        when(directorUnidadesEjecucionRepository.findIdDivisionesEmpleado(idsDirectores)).thenReturn(idsUnidadesEjecucion);
//
//        // when
//        List<Long> foundIdsUnidadesByDirector = unidadesEjecucionService.findIdUnidadesEjecucionByIdsDirectores(idsDirectores, trid);
//
//        //then
//        Assert.assertEquals(idsUnidadesEjecucion, foundIdsUnidadesByDirector);
//    }

    @Test
    public void getUnidadesEjecucionWithouthDirectorOk() throws IntranetException {
        //given
        List<CtUnidadesEjecucion> unidadEjecucionList = new ArrayList<>();
        List<Integer> idsUnidadesEjecucion = new ArrayList<>();
        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        CtUnidadesEjecucion unidadEjecucion1 = new CtUnidadesEjecucion();

        UnidadesEjecucionOnStartupCache unidadesEjecucionOnStartupCache = Mockito.mock(UnidadesEjecucionOnStartupCache.class);

        String trid = "id";
        unidadEjecucion.setId(1);
        unidadEjecucion1.setId(2);
        unidadEjecucionList.add(unidadEjecucion);
        unidadEjecucionList.add(unidadEjecucion1);
        idsUnidadesEjecucion.add(1);


        when(unidadesEjecucionOnStartupCache.unidadEjecucionNotPosibles(idsUnidadesEjecucion)).thenReturn(unidadEjecucionList);
        when(UnidadesEjecucionOnStartupCache.getInstance()).thenReturn(unidadesEjecucionOnStartupCache);

        //when
        List<CtUnidadesEjecucion> foundUnidad = unidadesEjecucionService.getUnidadesEjecucionWithouthDirector(idsUnidadesEjecucion, trid);

        //then
        Assert.assertEquals(unidadEjecucionList, foundUnidad);
    }

}