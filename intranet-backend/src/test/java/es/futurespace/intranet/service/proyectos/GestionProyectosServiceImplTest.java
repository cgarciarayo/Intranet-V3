package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.cache.onstartup.TransicionEstadosProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class, TransicionEstadosProyectoOnStartupCache.class})
public class GestionProyectosServiceImplTest {

    //Variables para los test
    private PrProyectos proyectoTest;
    private Pageable pageable;
    private boolean activos;
    private Integer filterOption;
    private String searchByCode;
    private String searchByName;
    private String filterStartDateStart;
    private String filterStartDateEnd;
    private String filterEndDateStart;
    private String filterEndDateEnd;
    private List<Integer> estados;
    private List<Integer> unidadesEjecucionElegidas;
    private List<Integer> idsCliente;
    private List<Integer> unidadesEjecucionValidas;
    private List<Integer> idsRts;
    private List<Integer> idsRcs;
    private EmEmpleados empleadoLoggeado;

    //Mocks
    @Mock
    private ProyectoRepository proyectoRepository;
    @Mock
    private UnidadEjecucionRepository unidadEjecucionRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private GestionProyectosServiceImpl gestionProyectosService;

    @Before
    public void init() {

        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(TransicionEstadosProyectoOnStartupCache.class);
        PowerMockito.mockStatic(SecurityUtils.class);

        ReflectionTestUtils.setField(gestionProyectosService, "proyectoRepository", proyectoRepository);
        ReflectionTestUtils.setField(gestionProyectosService, "unidadEjecucionRepository", unidadEjecucionRepository);
        ReflectionTestUtils.setField(gestionProyectosService, "entityManager", entityManager);
        ReflectionTestUtils.setField(gestionProyectosService, "clienteRepository", clienteRepository);
        this.initTestObjects();
        when(SecurityUtils.getCurrentUserLogin()).thenReturn(this.getClass().getSimpleName());
        when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);
    }

    private void initTestObjects(){

        proyectoTest = new PrProyectos();
        proyectoTest.setIdProyecto(100000);

        Sort sort =  Sort.by(Sort.Direction.ASC,"sno");
        pageable = PageRequest.of(1,10,sort);

        activos = true;
        filterOption = 4;
        searchByCode = "";
        searchByName = "";
        filterStartDateStart = "";
        filterStartDateEnd = "";
        filterEndDateStart = "";
        filterEndDateEnd = "";

        estados = new ArrayList<>();
        unidadesEjecucionElegidas = new ArrayList<>();
        idsCliente = new ArrayList<>();
        unidadesEjecucionValidas = new ArrayList<>();
        idsRts = new ArrayList<>();
        idsRcs = new ArrayList<>();

        int i;
        for (i = 0; i<50;i++){
            unidadesEjecucionValidas.add(i);
        }

        empleadoLoggeado = new EmEmpleados();
        empleadoLoggeado.setIdCiaEmpleado(100000);
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(5);
        empleadoLoggeado.setRoles(rolesList);
        empleadoLoggeado.setIdPuesto(13);
    }

    @Test
    public void givenEmptyFiltersWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenCodeFilterWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        searchByCode="12";
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenNameFilterWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        searchByName="prueba";
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterStartDateStartDateWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        filterStartDateStart = "2021-01-01";
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterStartDateEndWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        filterStartDateEnd = "2021-01-20";
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterEndDateStartWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        filterEndDateStart= "2021-01-20";
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterEndDateEndWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        filterEndDateEnd= "2021-01-20";
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterStartDateStartAndFilterStartDateEndEndWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        filterStartDateStart = "2021-01-01";
        filterStartDateEnd = "2021-01-20";
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterEndDateStartAndFilterEndDateEndEndWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        filterEndDateStart = "2021-01-01";
        filterEndDateEnd = "2021-01-20";
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenEstadosWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        estados.add(1);
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenClientesWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        idsCliente.add(10000);
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenUnidadesEjecucionWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        filterOption=3;
        unidadesEjecucionElegidas.add(1);
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);

        try {
            Query query = mock(Query.class);
            when(query.setFirstResult(anyInt())).thenReturn(query);
            when(query.setMaxResults(anyInt())).thenReturn(query);
            when(query.getResultList()).thenReturn(proyectosList);
            when(query.getSingleResult()).thenReturn(BigInteger.valueOf(1));
            when(proyectoRepository.getProyectoById(any())).thenReturn(proyectoTest);
            when(entityManager.createNativeQuery(anyString(), eq(PrProyectos.class))).thenReturn(query);
            when(entityManager.createNativeQuery(anyString())).thenReturn(query);
            when(unidadEjecucionRepository.getUnidadesEjecucionValidas(any())).thenReturn(unidadesEjecucionValidas);
            when(proyectoRepository.checkWorkTeam(any())).thenReturn(1);
            when(proyectoRepository.checkOffers(any())).thenReturn(1);
            when(proyectoRepository.checkDelivery(any())).thenReturn(1);

            gestionProyectosService.getGestionProyectosDTO(pageable,activos,searchByCode,searchByName,
                    filterStartDateStart,filterStartDateEnd,filterEndDateStart,filterEndDateEnd,estados,
                    unidadesEjecucionElegidas,idsCliente,idsRts,idsRcs);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }
}
