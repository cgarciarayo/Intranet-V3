package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CalendarioOnStartUpCache;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.TiposJornadasRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.managment.*"})
@PrepareForTest({SecurityUtils.class, CalendarioOnStartUpCache.class, AuthoritiesConstants.class})
public class CalendarioServiceImplTest {

    private static final String NOMBRE_JORNADA_NORMAL ="Jornada Normal";
    private static final Integer ID_OFICINA_MADRID = 1;


    @Mock
    private CalendarioRepository calendarioRepository;

    @Mock
    private CalendarioVacacionesRepository calendarioVacacionesRepository;

    @Mock
    private TiposJornadasRepository tiposJornadasRepository;

    @Mock
    private static CalendarioOnStartUpCache calendarioCache;

    @InjectMocks
    private CalendarioServiceImpl calendarioService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(CalendarioOnStartUpCache.class);
        calendarioCache = Mockito.mock(CalendarioOnStartUpCache.class);

        ReflectionTestUtils.setField(calendarioService, "calendarioRepository", calendarioRepository);
        ReflectionTestUtils.setField(calendarioService, "tiposJornadasRepository", tiposJornadasRepository);
        ReflectionTestUtils.setField(calendarioService, "calendarioVacacionesRepository", calendarioVacacionesRepository);

    }

    @Ignore
    @Test
    public void givenValidWorkdayTypeWhenSaveThenOk() {
//        //Given
//        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();
//
//        tipoJornadaNew.setHoras(BigDecimal.TEN);
//        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
//        tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
//        tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioCache);
//        when(tiposJornadasRepository.save(any())).thenReturn(tipoJornadaNew);
//
//        //When
//        Exception exception = null;
//        CaTiposJornadas tipoJornadaGuardada = null;
//        try {
//            tipoJornadaGuardada = calendarioService.saveOrUpdateWorkdayType(tipoJornadaNew);
//        }
//        catch (Exception e){
//            exception = e;
//            e.printStackTrace();
//        }
//
//        //Then
//        Assert.assertNull(exception);
//        Assert.assertEquals(tipoJornadaNew, tipoJornadaGuardada);
    }
//
//    @Test
//    public void givenValidWorkdayTypeWhenUpdateThenOk() {
//        //Given
//        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();
//        tipoJornadaNew.setHoras(BigDecimal.ONE);
//        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
//        tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
//        tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);
//
//        CaTiposJornadas tipoJornadaOld = new CaTiposJornadas();
//        tipoJornadaOld.setIdTipoJornada(0);
//        tipoJornadaOld.setHoras(BigDecimal.TEN);
//        tipoJornadaOld.setPeriodoAplicacion(LocalDate.now().getYear());
//        tipoJornadaOld.setNombre(NOMBRE_JORNADA_NORMAL);
//        tipoJornadaOld.setIdOficina(ID_OFICINA_MADRID);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioCache);
//        when(tiposJornadasRepository.getOne(any())).thenReturn(tipoJornadaNew);
//
//        //When
//        Exception exception = null;
//        CaTiposJornadas result = null;
//        try {
//            result = calendarioService.saveOrUpdateWorkdayType(tipoJornadaNew);
//        }
//        catch (Exception e){
//            exception = e;
//            e.printStackTrace();
//        }
//
//        //Then
//        Assert.assertNull(exception);
//        Assert.assertEquals(result, tipoJornadaNew);
//    }
//
//    @Test
//    public void givenInvalidWorkdayHoursWhenUpdateThenOk() {
//        //Given
//        List<CaTiposJornadas> tiposJornadasList = new ArrayList<>();
//
//        CaTiposJornadas tipoJornadaNew = new CaTiposJornadas();
//        tipoJornadaNew.setHoras(new BigDecimal(25));
//        tipoJornadaNew.setPeriodoAplicacion(LocalDate.now().getYear());
//        tipoJornadaNew.setNombre(NOMBRE_JORNADA_NORMAL);
//        tipoJornadaNew.setIdOficina(ID_OFICINA_MADRID);
//
//        CaTiposJornadas tipoJornadaOld = new CaTiposJornadas();
//        tipoJornadaOld.setIdTipoJornada(0);
//        tipoJornadaOld.setHoras(BigDecimal.TEN);
//        tipoJornadaOld.setPeriodoAplicacion(LocalDate.now().getYear());
//        tipoJornadaOld.setNombre(NOMBRE_JORNADA_NORMAL);
//        tipoJornadaOld.setIdOficina(ID_OFICINA_MADRID);
//
//        tiposJornadasList.add(tipoJornadaNew);
//
//        when(CalendarioOnStartUpCache.getInstance()).thenReturn(calendarioCache);
//        when(tiposJornadasRepository.getOne(any())).thenReturn(tipoJornadaNew);
//
//        //When
//        Exception exception = null;
//        List<CaTiposJornadas> result = null;
//        try {
//            result = calendarioService.saveOrUpdateWorkdayTypes(tiposJornadasList);
//        }
//        catch (Exception e){
//            exception = e;
//            e.printStackTrace();
//        }
//
//        //Then
//        Assert.assertNotNull(exception);
//        Assert.assertEquals(exception.getClass(), IntranetException.class);
//    }
}


