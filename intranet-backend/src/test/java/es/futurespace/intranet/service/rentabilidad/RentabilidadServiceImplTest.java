package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import static org.mockito.Mockito.when;

import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.*;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.*;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.HORAS_BECARIO;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore("javax.management.*")
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class RentabilidadServiceImplTest {

    @Mock
    private  EstadosRentabilidadService estadosRentabilidadService;
    @Mock
    private  EjecucionesService ejecucionesService;
    @Mock
    private  EjecucionesRepository ejecucionesRepository;
    @Mock
    private  RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    private SecurityUtils securityUtilsCurrentUser;

    @InjectMocks
    private RentabilidadServiceImpl rentabilidadService;

    private EjecucionesProyectoDTO ejecucionesProyectoDTO;
    private Map<String, Double> mapCoste;
    private BigDecimal gastos;
    private BigDecimal ingresos;
    private PrProyectos projects;
    private Integer userUidCia;
    private RtEjecuciones rtEjecuciones;
    private Date mes, fechaAlta, fechaModi;
    private List<RtEjecuciones> rtEjecucionesList = new ArrayList<>();
    private List<Integer> idsTipoCalRentabilidad = new ArrayList<>();


    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        securityUtilsCurrentUser = null;


        idsTipoCalRentabilidad.add(HORAS_OTROS.getIdTipoCal());
        idsTipoCalRentabilidad.add(HORAS_PL.getIdTipoCal());
        idsTipoCalRentabilidad.add(HORAS_DESIGNER.getIdTipoCal());
        idsTipoCalRentabilidad.add(HORAS_DEVELOPER.getIdTipoCal());
        idsTipoCalRentabilidad.add(HORAS_OTROS.getIdTipoCal());
        idsTipoCalRentabilidad.add(HORAS_BECARIO.getIdTipoCal());
    }

    @Test
    public void testSaveEjecucionesAndUpdateRentabilidad() throws IntranetException {
        MockitoAnnotations.initMocks(this);
        Map <String, Double> costeTotal = new HashMap<>(Collections.emptyMap());
        costeTotal.put("a",0.0);
       EjecucionesProyectoDTO ejecucionesProyectoDTO = new EjecucionesProyectoDTO();
       ejecucionesProyectoDTO.setCosteTotal(costeTotal);
       Double valorOferta = 0.0;
        Exception ex = null;
        try{
            rentabilidadService.saveEjecucionesAndUpdateRentabilidad(ejecucionesProyectoDTO, valorOferta);
        }catch(IntranetException e){
            ex = e;
            assert ex != null;
            Assert.assertEquals(IntranetException.class, ex.getClass());
        }
    }

    @Test
    public void testSaveEjecucionesAndUpdateRentabilidadExcep(){
        MockitoAnnotations.initMocks(this);
        Map <String, Double> costeTotal = new HashMap<>(Collections.emptyMap());
        costeTotal.put("a",100.0);
        EjecucionesProyectoDTO ejecucionesProyectoDTO = new EjecucionesProyectoDTO();
        ejecucionesProyectoDTO.setCosteTotal(costeTotal);
        Double valorOferta = 0.0;
        Exception ex = null;
        try{
            rentabilidadService.saveEjecucionesAndUpdateRentabilidad(ejecucionesProyectoDTO, valorOferta);
        }catch(IntranetException e){
            ex = e;
            assert ex != null;
            Assert.assertEquals(IntranetException.class, ex.getClass());
        }
    }

    @Test
    public void testSaveEstadosRentabilidadAndUpdateDistribucionesAndCostes(){
        Integer idProyecto = 1;
        Double valorOferta = 5.5;
        Double rentabilidadInicial = 7.0;
        Double rentabilidadMinimaObjetivo = 10.0;
        Exception ex = null;
        try{
            rentabilidadService.saveEstadosRentabilidadAndUpdateDistribucionesAndCostes(idProyecto,valorOferta,
                    rentabilidadInicial,rentabilidadMinimaObjetivo);
        }catch(IntranetException e){
            ex = e;
            assert ex != null;
            Assert.assertEquals(IntranetException.class, ex.getClass());
        }
    }

    @Test
    public void testIngresosMenosGastosValenCero(){
        Integer idProyecto = 1;
        gastos = new BigDecimal(0);
        rentabilidadService.ingresosMenosGastos(idProyecto);
        Assert.assertEquals(gastos, rentabilidadService.ingresosMenosGastos(idProyecto));
    }

    @Test
    public void testIngresosMenosGastosValenDistintoDeCero(){

        Integer idProyecto = 1;
        gastos = new BigDecimal(0);
        ingresos = new BigDecimal(2);
        Exception ex = null;
        Integer idEjecucion = 1;
        projects = new PrProyectos(1,"Proyecto alpha", 3);
        Integer idTipoCalculoRentabilidad = 1;
        CtTipoCalculoRentabilidad ctTipoCalculoRentabilidad = new CtTipoCalculoRentabilidad(
                idTipoCalculoRentabilidad,"CalculoRentabilidadPrueba"
        );
        mes = new Date(System.currentTimeMillis());
        Double valor = 500.0;
        fechaAlta = new Date(System.currentTimeMillis());
        Integer idCiaUsuarioAlta = 9990;
        fechaModi = new Date(System.currentTimeMillis());
        Integer idCiaUsuarioModi = 9990;
        rtEjecuciones = new RtEjecuciones(idEjecucion,idProyecto,projects,idTipoCalculoRentabilidad,
                ctTipoCalculoRentabilidad, mes,valor,fechaAlta,idCiaUsuarioAlta,fechaModi,idCiaUsuarioModi);

        rtEjecucionesList.add(rtEjecuciones);
        rtEjecucionesList.add(rtEjecuciones);
        rtEjecucionesList.add(rtEjecuciones);

        when(rtEstadosRentabilidadRepository.getValorOfertaNotNull(idProyecto)).thenReturn(ingresos);
        when(rtEstadosRentabilidadRepository.findGastosByProyecto(idProyecto,idsTipoCalRentabilidad)).thenReturn(rtEjecucionesList);
        rentabilidadService.ingresosMenosGastos(idProyecto);
        Assert.assertEquals(ingresos, rentabilidadService.ingresosMenosGastos(idProyecto));

    }

    @Test
    public void testIngresosMenosGastosValenDistintoDeCeroException(){

        Integer idProyecto = 1;
        gastos = new BigDecimal(0);
        ingresos = new BigDecimal(200);
        Exception ex = null;
        Integer idEjecucion = 1;
        projects = new PrProyectos(1,"Proyecto alpha", 3);
        Integer idTipoCalculoRentabilidad = 1;
        CtTipoCalculoRentabilidad ctTipoCalculoRentabilidad = new CtTipoCalculoRentabilidad(
                idTipoCalculoRentabilidad,"CalculoRentabilidadPrueba"
        );
        mes = new Date(System.currentTimeMillis());
        Double valor = 500.0;
        fechaAlta = new Date(System.currentTimeMillis());
        Integer idCiaUsuarioAlta = 9990;
        fechaModi = new Date(System.currentTimeMillis());
        Integer idCiaUsuarioModi = 9990;
        rtEjecuciones = new RtEjecuciones(idEjecucion,idProyecto,projects,idTipoCalculoRentabilidad,
                ctTipoCalculoRentabilidad, mes,valor,fechaAlta,idCiaUsuarioAlta,fechaModi,idCiaUsuarioModi);

        rtEjecucionesList.add(rtEjecuciones);
        rtEjecucionesList.add(rtEjecuciones);
        rtEjecucionesList.add(rtEjecuciones);

        when(rtEstadosRentabilidadRepository.getValorOfertaNotNull(idProyecto)).thenReturn(ingresos);
        when(rtEstadosRentabilidadRepository.findGastosByProyecto(idProyecto,idsTipoCalRentabilidad)).thenReturn(rtEjecucionesList);
        Assert.assertThrows(IndexOutOfBoundsException.class,
                   () -> {
                       rentabilidadService.ingresosMenosGastos(idProyecto);
                   });
    }

    @Test
    public void testRentabilidadPadreNull(){
        userUidCia = 1;
        projects = new PrProyectos(1,"Proyecto alpha", 3);
        Exception ex = null;
        try{
            rentabilidadService.rentabilidadPadre(projects, userUidCia);
        }catch(NullPointerException e){
            ex = e;
            assert ex != null;
            Assert.assertEquals(NullPointerException.class, ex.getClass());
        }
    }
}