package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.cache.onstartup.TransicionEstadosProyectoOnStartupCache;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.enums.PuestosEnum;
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
    private SolicitudListaProyectosDTO solicitudListaProyectosDTO;
    private PrProyectos proyectoTest;
    private Pageable pageable;
    private boolean activos;
    private String searchByCode;
    private String searchByName;
    private String filterStartDateDesde;
    private String filterStartDateHasta;
    private String filterEndDateDesde;
    private String filterEndDateHasta;
    private String filterWarrantyDateDesde;
    private String filterWarrantyDateHasta;
    private List<Integer> estados;
    private List<Integer> unidadesEjecucionElegidas;
    private List<Integer> idsCliente;
    private List<Integer> unidadesEjecucionValidas;
    private List<Integer> idsRts;
    private List<Integer> idsRcs;
    private List<Integer> idsProyectoPadre;
    private EmEmpleados empleadoLoggeado;

    //Mocks
    @Mock
    private ProyectoRepository proyectoRepository;
    @Mock
    private UnidadEjecucionRepository unidadEjecucionRepository;

    @Mock
    private EntityManager entityManager;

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
        this.initTestObjects();
        when(SecurityUtils.getCurrentUserLogin()).thenReturn(this.getClass().getSimpleName());
    }

    private void initTestObjects(){

        proyectoTest = new PrProyectos();
        proyectoTest.setIdProyecto(100000);

        Sort sort =  Sort.by(Sort.Direction.ASC,"sno");
        pageable = PageRequest.of(1,10,sort);

        activos = true;
        searchByCode = "";
        searchByName = "";
        filterStartDateDesde = "";
        filterStartDateHasta = "";
        filterEndDateDesde = "";
        filterEndDateHasta = "";
        filterWarrantyDateDesde = "";
        filterWarrantyDateHasta = "";

        estados = new ArrayList<>();
        unidadesEjecucionElegidas = new ArrayList<>();
        idsCliente = new ArrayList<>();
        unidadesEjecucionValidas = new ArrayList<>();
        idsRts = new ArrayList<>();
        idsRcs = new ArrayList<>();
        idsProyectoPadre = new ArrayList<>();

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

        solicitudListaProyectosDTO = new SolicitudListaProyectosDTO();
        solicitudListaProyectosDTO.setPageable(pageable);
        solicitudListaProyectosDTO.setActivos(activos);
        solicitudListaProyectosDTO.setSearchByCode(searchByCode);
        solicitudListaProyectosDTO.setSearchByName(searchByName);
        solicitudListaProyectosDTO.setFilterStartDateDesde(filterStartDateDesde);
        solicitudListaProyectosDTO.setFilterStartDateHasta(filterStartDateHasta);
        solicitudListaProyectosDTO.setFilterEndDateDesde(filterEndDateDesde);
        solicitudListaProyectosDTO.setFilterEndDateHasta(filterEndDateHasta);
        solicitudListaProyectosDTO.setEstados(estados);
        solicitudListaProyectosDTO.setUnidadesEjecucion(unidadesEjecucionElegidas);
        solicitudListaProyectosDTO.setClientesSelectedIds(idsCliente);
        solicitudListaProyectosDTO.setRtsSelectedIds(idsRts);
        solicitudListaProyectosDTO.setRcsSelectedIds(idsRcs);
        solicitudListaProyectosDTO.setProyectosPadreSelectedIds(idsProyectoPadre);
        solicitudListaProyectosDTO.setFilterWarrantyDateDesde(filterWarrantyDateDesde);
        solicitudListaProyectosDTO.setFilterWarrantyDateHasta(filterWarrantyDateHasta);
        solicitudListaProyectosDTO.setFilterEquipoTrabajo(false);
        solicitudListaProyectosDTO.setFilterOferta(false);
        solicitudListaProyectosDTO.setFilterPedido(false);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterStartDateDesdeDateWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        solicitudListaProyectosDTO.setFilterStartDateDesde("2021-01-01");
        solicitudListaProyectosDTO.setFilterStartDateHasta("");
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterStartDateHastaWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        solicitudListaProyectosDTO.setFilterStartDateDesde("");
        solicitudListaProyectosDTO.setFilterStartDateHasta("2021-01-20");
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterEndDateDesdeWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        solicitudListaProyectosDTO.setFilterEndDateDesde("2021-01-20");
        solicitudListaProyectosDTO.setFilterEndDateHasta("");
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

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
        solicitudListaProyectosDTO.setFilterEndDateDesde("");
        solicitudListaProyectosDTO.setFilterEndDateHasta("2021-01-20");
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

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
        solicitudListaProyectosDTO.setFilterStartDateDesde("2021-01-01");
        solicitudListaProyectosDTO.setFilterStartDateHasta("2021-01-20");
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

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
        solicitudListaProyectosDTO.setFilterEndDateDesde("2021-01-01");
        solicitudListaProyectosDTO.setFilterEndDateHasta("2021-01-20");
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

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
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.add(new CtRoles());
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(5);
        rolesList.get(1).setIdRol(7);
        rolesList.get(2).setIdRol(4);
        empleadoLoggeado.setRoles(rolesList);
        empleadoLoggeado.setIdPuesto(PuestosEnum.TAM.getIdPuesto());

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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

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
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(4);
        empleadoLoggeado.setRoles(rolesList);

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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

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
        unidadesEjecucionElegidas.add(1);
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(7);
        empleadoLoggeado.setRoles(rolesList);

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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenInvalidStringDateWhenGetGestionProyectosDTOThenThrowException(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        solicitudListaProyectosDTO.setFilterEndDateDesde("adfgefv");
        solicitudListaProyectosDTO.setActivos(false);
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(1);
        empleadoLoggeado.setRoles(rolesList);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
    }

    @Test
    public void givenValidIdProyectoPadreWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        solicitudListaProyectosDTO.setActivos(true);
        solicitudListaProyectosDTO.getProyectosPadreSelectedIds().add(0);
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(1);
        empleadoLoggeado.setRoles(rolesList);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenValidCodeStringWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        solicitudListaProyectosDTO.setActivos(false);
        solicitudListaProyectosDTO.setSearchByCode("1234");
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(1);
        empleadoLoggeado.setRoles(rolesList);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenValidNameStringWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        solicitudListaProyectosDTO.setActivos(false);
        solicitudListaProyectosDTO.setSearchByName("Prueba");
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(1);
        empleadoLoggeado.setRoles(rolesList);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenValidRTIdWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        solicitudListaProyectosDTO.setActivos(false);
        solicitudListaProyectosDTO.getRtsSelectedIds().add(5007);
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(1);
        empleadoLoggeado.setRoles(rolesList);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenValidRCIdWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        solicitudListaProyectosDTO.setActivos(false);
        solicitudListaProyectosDTO.getRcsSelectedIds().add(5007);
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(1);
        empleadoLoggeado.setRoles(rolesList);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterByOfertaTrueWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        solicitudListaProyectosDTO.setActivos(false);
        solicitudListaProyectosDTO.setFilterOferta(true);
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(1);
        empleadoLoggeado.setRoles(rolesList);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterByPedidoTrueWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        solicitudListaProyectosDTO.setActivos(false);
        solicitudListaProyectosDTO.setFilterPedido(true);
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(1);
        empleadoLoggeado.setRoles(rolesList);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }

    @Test
    public void givenFilterByEquipoTrueWhenGetGestionProyectosDTOThenOk(){
        Exception exception = null;

        this.initTestObjects();
        List<PrProyectos> proyectosList = new ArrayList<>();
        proyectosList.add(proyectoTest);
        solicitudListaProyectosDTO.setActivos(false);
        solicitudListaProyectosDTO.setFilterEquipoTrabajo(true);
        List<CtRoles> rolesList = new ArrayList<>();
        rolesList.add(new CtRoles());
        rolesList.get(0).setIdRol(1);
        empleadoLoggeado.setRoles(rolesList);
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
            when(proyectoRepository.checkActiveOffers(any())).thenReturn(1);
            when(proyectoRepository.checkActiveDelivery(any())).thenReturn(1);
            when(SecurityUtils.getCurrentUser()).thenReturn(empleadoLoggeado);

            gestionProyectosService.getGestionProyectosDTO(solicitudListaProyectosDTO, null);

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
    }
}
