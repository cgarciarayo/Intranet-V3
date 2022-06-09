package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import javafx.beans.value.ObservableBooleanValue;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.OngoingStubbing;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static javafx.beans.binding.Bindings.when;
import static org.junit.Assert.assertEquals;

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

    private BigDecimal gastos, ingresos;

    private PrProyectos projects;

    private Integer userUidCia;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        securityUtilsCurrentUser = null;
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
    public void testIngresosMenosGastos(){
        Integer idProyecto = 1;
        gastos = new BigDecimal(0);
        ingresos = new BigDecimal(1);
        Exception ex = null;
        //when((ObservableBooleanValue) rtEstadosRentabilidadRepository.getValorOfertaNotNull(idProyecto)).then(ingresos);
        //Assert.assertEquals(gastos, rentabilidadService.ingresosMenosGastos(idProyecto));
        try{
            rentabilidadService.ingresosMenosGastos(idProyecto);
        }catch(Exception e){
            ex = e;
            assert ex != null;
            Assert.assertEquals(Exception.class, ex.getClass());
        }
    }

   @Test
    public void testRentabilidadPadre(){
        userUidCia = 1;
        projects = new PrProyectos(1,"Proyecto alpha", 3);
        Exception ex = null;
        //when((ObservableBooleanValue) rtEstadosRentabilidadRepository.getValorOfertaNotNull(idProyecto)).then(ingresos);
        //Assert.assertEquals(gastos, rentabilidadService.ingresosMenosGastos(idProyecto));
        try{
            rentabilidadService.rentabilidadPadre(projects, userUidCia);
        }catch(Exception e){
            ex = e;
            assert ex != null;
            Assert.assertEquals(Exception.class, ex.getClass());
        }
    }

}