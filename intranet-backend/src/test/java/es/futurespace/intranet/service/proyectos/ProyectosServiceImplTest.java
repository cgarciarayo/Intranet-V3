package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.cache.onstartup.TransicionEstadosProyectoOnStartupCache;
import es.futurespace.intranet.dto.proyectos.FichaProyectoDTO;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.*;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.enums.RolesEnum;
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

import javax.mail.MessagingException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class, TransicionEstadosProyectoOnStartupCache.class})
public class ProyectosServiceImplTest {

    private final static String USER_LOGGED_IN = "user";
    private final static Integer ID_PROJECT = 17999;
    private final static String PROJECT_NAME = "Intranet";
    private final static Integer ID_EMPLOYEE = 1081;
    private final static String PROYECT_PLACE = "Oficina";
    private final static Date START_DATE = Date.valueOf("2020-01-01");
    private final static Date FINAL_DATE = Date.valueOf("2020-06-15");
    private final static Date GARANTEE_DATE = Date.valueOf("2020-12-31");
    private final static Integer PROJECT_TYPE = 1; //cliente
    private final static Integer DEVELOP_TYPE = 1;//servicios O&M
    private final static Integer ID_CLIENT = 1123;
    private final static Integer EJECUTION_UNIT = 1; //marketing
    private final static Integer CM_RESPONSABLE = 1043;
    private final static Integer PR_RESPONSABLE = 9071;
    private final static Integer DOCUMENTATION = 1;
    private final static Integer PROJECT_STATE = 3;
    private EmEmpleados empleadoTest;
    private PrProyectos proyectoTest, proyectoTest2, proyectoTest3;
    private PrValidadores validadorTest;
    private Integer idProyecto1, idProyecto2,idCiaRT, idCiaRC, idCiaEmpleado, getIdTipoProyecto,getIdTipoDesarrollo;
    private List<ProyectosDTO> proyectosDTOList;
    private List<PrProyectos> proyectosList;
    private Date fInicio, fFin, fGarantia;
    @Mock
    private EquiposTrabajoRepository equiposTrabajoRepository;

    @Mock
    private EmpleadosRepository empleadosRepository;
    @Mock
    private ProyectoRepository proyectoRepository;
    @Mock
    private ValidadoresService validadoresService;
    @Mock
    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    @InjectMocks
    private ProyectoServiceImpl proyectoService;



    @Before
    public void init() {

        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(TransicionEstadosProyectoOnStartupCache.class);
        PowerMockito.mockStatic(SecurityUtils.class);
        this.initTestEmployee();
        this.initTestProject();
        this.initTestValidador();

        ReflectionTestUtils.setField(proyectoService, "empleadosRepository", empleadosRepository);
        ReflectionTestUtils.setField(proyectoService, "proyectoRepository", proyectoRepository);
        ReflectionTestUtils.setField(proyectoService, "validadoresService", validadoresService);
        ReflectionTestUtils.setField(proyectoService, "equiposTrabajoRepository", equiposTrabajoRepository);

        when(SecurityUtils.getCurrentUserLogin()).thenReturn(this.getClass().getSimpleName());
    }

    private void initTestEmployee(){
        EmEmpleados empleadoManager = new EmEmpleados();
        empleadoManager.setIdCiaEmpleado(9998);
        empleadoManager.setNombre("Antonela");
        empleadoManager.setPrimerApellido("Manivela");
        empleadoManager.setSegundoApellido("Pomela");
        empleadoManager.setEmail("notafakemail2@futrespace.test");

        empleadoTest = new EmEmpleados();
        empleadoTest.setIdCiaEmpleado(9999);
        empleadoTest.setNombre("Pablo Emilio");
        empleadoTest.setPrimerApellido("Escobar");
        empleadoTest.setSegundoApellido("Gaviria");
        empleadoTest.setEmail("notafakemail@futrespace.test");
        empleadoTest.setIdOficina(1);
        empleadoTest.setManager(empleadoManager);

        CtRoles roles = new CtRoles();
        roles.setIdRol(RolesEnum.ROLE_VALIDADOR.getIdRol());

        empleadoTest.setRoles(new ArrayList<>());
        empleadoTest.getRoles().add(roles);
    }

    private void initTestProject(){

        CtTiposGestorDocumental tiposGestorDocumental = new CtTiposGestorDocumental();
        tiposGestorDocumental.setDescripcion("Drive");
        fInicio = new Date(System.currentTimeMillis());
        fFin = fInicio;
        fGarantia = fInicio;


        idCiaRC = 9999;
        idCiaRT = 9998;
        idCiaEmpleado = 9997;

        proyectoTest = new PrProyectos();
        proyectoTest.setIdProyecto(ID_PROJECT);
        proyectoTest.setTipoGestorDocumental(tiposGestorDocumental);
        proyectoTest.setFechaInicio(Date.valueOf(LocalDate.of(2020,1,1)));
        proyectoTest.setFechaFin(Date.valueOf(LocalDate.of(2022,1,1)));

        idProyecto1 = 15767;


        PrProyectos proyectoTest2 = new PrProyectos(idProyecto1,"Proyecto 1",fInicio,
                fFin,fGarantia, "Lugar1", "Observaciones1", 4, 4, 4,4, idCiaRT,
                idCiaRC, 3, 12, 12);
        FichaProyectoDTO fProDTO = new FichaProyectoDTO(proyectoTest2);
        ProyectosDTO pr1 = new ProyectosDTO(fProDTO,null, null, null,null);
        idProyecto2 = 15739;
        PrProyectos proyectoTest3 = new PrProyectos(idProyecto2,"Proyecto 1",fInicio,
                fFin,fGarantia, "Lugar1", "Observaciones1", 4, 4, 4,4, idCiaRT,
                idCiaRC, 3, 12, 12);
        FichaProyectoDTO fProDTO2 = new FichaProyectoDTO(proyectoTest3);
        ProyectosDTO pr2 = new ProyectosDTO(fProDTO,null, null, null,null);
        List<ProyectosDTO> proyectosDTOTestList = new ArrayList<>();
        proyectosDTOTestList.add(pr1);
        proyectosDTOTestList.add(pr2);
        List<PrProyectos> proyectosTestList = new ArrayList<>();
        proyectosTestList.add(proyectoTest2);
        proyectosTestList.add(proyectoTest3);

    }
    private void initTestValidador(){
        validadorTest = new PrValidadores();
        validadorTest.setIdCiaEmpleado(9997);
        validadorTest.setIdProyecto(17999);
        validadorTest.setIdValidador(1);
        validadorTest.setFechaInicio(Date.valueOf(LocalDate.of(2020,1,1)));
        validadorTest.setFechaFin(Date.valueOf(LocalDate.of(2022,1,1)));
    }


    /*@Test
    public void testUpdateProyectosDTO() throws MessagingException, IntranetException {
        when(proyectoRepository.getProyectoById(any()).getIdCiaRT()).thenReturn(idCiaRT);
        when(proyectoRepository.getProyectoById(any()).getIdCiaRT()).thenReturn(idCiaRC);
        when(rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(any())).thenReturn(any());
        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleadoTest);
        Assert.assertEquals(proyectosDTOList, proyectoService.updateProyectosDTO(proyectosDTOList));
    }*/


    //Obtener empleados que pueden ser validadores
    @Test
    public void allOkWhenGetValidadoresThenOk(){
        // WHEN
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);
        EmEmpleados anotherEmployee = new EmEmpleados();
        anotherEmployee = new EmEmpleados();
        anotherEmployee.setIdCiaEmpleado(9950);
        anotherEmployee.setNombre("Isabel");
        anotherEmployee.setPrimerApellido("Diaz");
        anotherEmployee.setSegundoApellido("Ayuso");
        anotherEmployee.setEmail("iayuso@futrespace.test");
        anotherEmployee.setIdOficina(1);
        empleadosList.add(anotherEmployee);

        List<EmEmpleados> result = null;
        try {
            when(empleadosRepository.findEmpleadosCanBeValidators()).thenReturn(empleadosList);

            result = proyectoService.getEmpleadosCanBeValidators();

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNull(exception);
        Assert.assertEquals(empleadosList, result);
    }

    @Test
    public void givenAnyExceptionWhenGetValidadoresThenThrowException(){
        // WHEN
        Exception exception = null;

        List<EmEmpleados> result = null;
        try {
            when(empleadosRepository.findEmpleadosCanBeValidators()).thenThrow(new NullPointerException());
            proyectoService.getEmpleadosCanBeValidators();

        } catch (Exception e) {
            exception = e;
            e.printStackTrace();
        }

        // THEN
        Assert.assertNotNull(exception);
        Assert.assertEquals(exception.getClass(), NullPointerException.class);
    }

    // Obtener proyecto
    @Ignore
    public void givenIdProyectoWhenGetProyectoDTOThenOk(){
        Exception exception = null;
        List<EmEmpleados> empleadosList = new ArrayList<>();
        empleadosList.add(empleadoTest);
        new EmEmpleados();
        EmEmpleados anotherEmployee;
        anotherEmployee = new EmEmpleados();
        anotherEmployee.setIdCiaEmpleado(9950);
        anotherEmployee.setNombre("Isabel");
        anotherEmployee.setPrimerApellido("Diaz");
        anotherEmployee.setSegundoApellido("Ayuso");
        anotherEmployee.setEmail("iayuso@futrespace.test");
        anotherEmployee.setIdOficina(1);
        empleadosList.add(anotherEmployee);


        List<PrValidadores> validadoresList = new ArrayList<>();
        validadoresList.add(validadorTest);
        PrValidadores anotherValidador = new PrValidadores();
        anotherValidador.setIdValidador(2);
        anotherValidador.setIdCiaEmpleado(empleadoTest.getIdCiaEmpleado());
        anotherValidador.setIdProyecto(proyectoTest.getIdProyecto());
        validadoresList.add(anotherValidador);
        //When
        try {
            when(proyectoRepository.findProyectoById(any())).thenReturn(proyectoTest);
            when(validadoresService.getValidadoresByIdProyecto(any(),any())).thenReturn(validadoresList);
            when(empleadosRepository.findByIdCiaEmpleadoLimited(any())).thenReturn(empleadoTest);
            when(equiposTrabajoRepository.getEmpleadosDelProyectoById(any())).thenReturn(new ArrayList<>());

            proyectoService.getProyectoDTO(proyectoTest.getIdProyecto(),USER_LOGGED_IN);
        }catch (Exception e){
            exception = e;
            e.printStackTrace();
        }
        Assert.assertNull(exception);

    }
    //CREATE PROJECT
    @Ignore
    public void givenNullNameWhenCreateProjectDTOThrowException() throws Exception {

        //Given
        ProyectosDTO proyectosDTO = new ProyectosDTO();
        proyectosDTO.setProyecto(new FichaProyectoDTO(proyectoTest));

        when(proyectoRepository.save(any())).thenReturn(null);
        when(proyectoRepository.getOne(any())).thenReturn(null);

        //When
        Exception exception = null;
        try{
            proyectoService.createProyectoDTO(proyectosDTO);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    @Ignore
    public void givenExistingNameWhenCreateProjectThenTrowException() throws Exception {
        //Given
        ProyectosDTO proyectosDTO = new ProyectosDTO();
        proyectoTest.setNombre(PROJECT_NAME);
        proyectosDTO.setProyecto(new FichaProyectoDTO(proyectoTest));

        PrProyectos proyectoAux = new PrProyectos();
        proyectoAux.setIdProyecto(proyectoTest.getIdProyecto()+1);
        proyectoAux.setNombre(PROJECT_NAME);

        when(proyectoRepository.save(any())).thenReturn(proyectosDTO);
        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyectoAux);
        when(proyectoRepository.getOne(any())).thenReturn(proyectoTest);

        //When
        Exception exception = null;
        try{
            proyectoService.createProyectoDTO(proyectosDTO);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //UPDATE PROJECT
    @Test
    @Ignore
    public void givenNullNameWhenUpdateProjectDTOThrowException() throws Exception {

        //Given
        ProyectosDTO proyectosDTO = new ProyectosDTO();
        proyectosDTO.setProyecto(new FichaProyectoDTO(proyectoTest));

        when(proyectoRepository.save(any())).thenReturn(null);
        when(proyectoRepository.getOne(any())).thenReturn(null);

        //When
        Exception exception = null;
        try{
            proyectoService.updateProyectoDTO(proyectosDTO.getProyecto().getIdProyecto(),proyectosDTO);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    @Ignore
    public void givenExistingNameWhenUpdateProjectThenTrowException() throws Exception {
        //Given
        ProyectosDTO proyectosDTO = new ProyectosDTO();
        proyectoTest.setNombre(PROJECT_NAME);
        proyectosDTO.setProyecto(new FichaProyectoDTO(proyectoTest));

        PrProyectos proyectoAux = new PrProyectos();
        proyectoAux.setIdProyecto(proyectoTest.getIdProyecto()+1);
        proyectoAux.setNombre(PROJECT_NAME);

        when(proyectoRepository.save(any())).thenReturn(proyectosDTO);
        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyectoAux);
        when(proyectoRepository.getOne(any())).thenReturn(proyectoTest);

        //When
        Exception exception = null;
        try{
            proyectoService.updateProyectoDTO(proyectosDTO.getProyecto().getIdProyecto(),proyectosDTO);
        } catch (IntranetException e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
/*
    @Test
    public void testUpdateProyectosDTO(){

        when(proyectoRepository.getProyectoById(idProyecto).getIdCiaRT()).thenReturn(idCiaRT);
        when(proyectoRepository.getProyectoById(idProyecto).getIdCiaRT()).thenReturn(idCiaRC);
        when(empleadosRepository.findByIdCiaEmpleado(idCiaRT)).thenReturn(empleadoTest);
        when(proyectoRepository.findProyectoById(ID_PROJECT)).thenReturn(proyectoTest2);
        when(proyectoRepository.findProyectoById(2)).thenReturn(proyectoTest3);

        Assert.assertEquals(proyectosDTOList, proyectoService.updateProyectosDTO(proyectosDTOList));

    }*/



    //Set Contrato
//    @Test
//    public void givenNullNameProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullFinalDateSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullDocumentationProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullTipoDesarrolloProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullTipoProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullLugarProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullEstadoProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullFechaInicioProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullFechaGarantiaProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//
//        //When
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullUnidadEjecucionProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullIdClienteSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        Integer idCliente=null;
//        ClClientes cliente=new ClClientes();
//        cliente.setIdCliente(idCliente);
//
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullIdRcSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//
//        //When
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenNullResponsablePRProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setIdCiaRC(CM_RESPONSABLE);
//        ClClientes cliente=new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenFechaFinBeforeFechaInicioProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaFin(Date.valueOf("2019-12-01"));
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenFechaGarantiaBeforeFechaInicioProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaGarantia(Date.valueOf("2019-12-01"));
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenFechaGarantiaBeforeFechaFinProyectoSetContratoThrowsIntraneetException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaGarantia(Date.valueOf("2020-02-01"));
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenExistingNameProyectoSetContratoThrowsIntraneetException() {
//        //Given
//
//        PrProyectos proyecto = new PrProyectos();
//        PrProyectos proyectosBDD=new PrProyectos();
//        proyectosBDD.setId(23);
//        proyectosBDD.setNombre(PROJECT_NAME);
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyectosBDD);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//
//        Exception exception = null;
//        try {
//            proyectoService.setContrato(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    /*@Ignore
//    public void givenProyectoWhenSetContratoThenOk() throws IntranetException {
//        //Given
//        PrProyectos proyectos=new PrProyectos();
//        proyectos.setId(ID_PROJECT);
//        proyectos.setNombre(PROJECT_NAME);
//        proyectos.setFechaGarantia(GARANTEE_DATE);
//        proyectos.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyectos.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyectos.setIdTipoProyecto(PROJECT_TYPE);
//        proyectos.setLugar(PROYECT_PLACE);
//        proyectos.setIdEstadoproyecto(PROJECT_STATE);
//        proyectos.setFechaInicio(START_DATE);
//        proyectos.setFechaFin(FINAL_DATE);
//        proyectos.setIdUnidadEjecucion(EJECUTION_UNIT);
//        proyectos.setIdCliente(ID_CLIENT);
//        proyectos.setResponsableCM(CM_RESPONSABLE);
//        proyectos.setResponsablePR(PR_RESPONSABLE);
//        ClClientes cliente=new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//
//        //When
//        PrProyectos proyectosFound = proyectoService.setContrato(proyectos,USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(proyectos, proyectosFound);
//    }*/
//
//    //getSiguienteEstadoByEstadoActual
//    @Ignore
//    public void givenNullEstadoActualWhengetSiguienteEstadoByEstadoActualThrowsException() {
//        //Given
//        Integer estadoActual = null;
//        //When
//        Exception exception = null;
//        try {
//            proyectoService.getSiguienteEstadoByEstadoActual(estadoActual, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//
//    @Ignore
//    public void givenEstadoActualWhengetSiguienteEstadoByEstadoActualThenOk() throws IntranetException {
//        //Given
//        List<Integer> estadosSiguientesGiven = new ArrayList<>();
//        TransicionEstadosProyectoOnStartupCache transicionEstadosProyectoOnStartupCache = Mockito.mock(TransicionEstadosProyectoOnStartupCache.class);
//        //When
//        when(transicionEstadosProyectoOnStartupCache.getAllCtTransicionEstadosProyectoEstadoSiguienteById(any())).thenReturn(estadosSiguientesGiven);
//        when(TransicionEstadosProyectoOnStartupCache.getInstance()).thenReturn(transicionEstadosProyectoOnStartupCache);
//        List<Integer> estadosSiguientesFound = proyectoService.getSiguienteEstadoByEstadoActual(PROJECT_STATE, USER_LOGGED_IN);
//
//        //Then
//        Assert.assertEquals(estadosSiguientesGiven, estadosSiguientesFound);
//    }
//
//    //UpdateProyecto
//    @Ignore
//    public void givenSameNameWhenupdateProyectoTrhrowsException() {
//        //Given
//        PrProyectos proyecto = new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//        PrProyectos proyectoBDD=new PrProyectos();
//        proyectoBDD.setId(23);
//        proyectoBDD.setNombre(PROJECT_NAME);
//
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyectoBDD);
//
//        Exception exception = null;
//        try {
//            proyectoService.updateProyecto(proyecto, USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//    //getTAMYPM
//    @Ignore
//    public void givenNullProyectoFromgetTAMYPMThrowsIntranetException(){
//        EmEmpleados empleado=new EmEmpleados();
//        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
//        PanelProyectoDTO proyectoDTO=new PanelProyectoDTO();
////        Map<String,List<Integer>> equipo=new HashMap<>();
//        List<PrEquiposTrabajo> equipo = new ArrayList<>();
//        PrProyectos proyecto=new PrProyectos();
//        proyectoDTO.setProyecto(proyecto);
//        proyectoDTO.setEquipo(equipo);
//        String projectLeader="Lider";
//        Exception exception = null;
//        List<EmEmpleados> empleadosTAM=new ArrayList<>();
//        List<EmEmpleados> empleadosPM=new ArrayList<>();
//
//        //When
//        when(empleadosRepository.getPMProyecto(any())).thenReturn(empleadosPM);
//        when(empleadosRepository.getTAMProyecto(any())).thenReturn(empleadosTAM);
//
//        try {
//            proyectoService.getTAMYPM(proyectoDTO, projectLeader,USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//    @Ignore
//    public void givenNullEmployeeFromgetTAMYPMThrowsIntranetException(){
//        PanelProyectoDTO proyectoDTO=new PanelProyectoDTO();
////        Map<String,List<Integer>> equipo=null;
//        List<PrEquiposTrabajo> equipo = new ArrayList<>();
//        PrProyectos proyecto=new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//        List<PrOfertas> ofertas=new ArrayList<>();
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        proyectoDTO.setProyecto(proyecto);
//        proyectoDTO.setEquipo(equipo);
//        String projectLeader="Lider";
//        Exception exception = null;
//        List<EmEmpleados> empleadosTAM=new ArrayList<>();
//        List<EmEmpleados> empleadosPM=new ArrayList<>();
//
//        //When
//        when(empleadosRepository.getPMProyecto(any())).thenReturn(empleadosPM);
//        when(empleadosRepository.getTAMProyecto(any())).thenReturn(empleadosTAM);
//
//        try {
//            proyectoService.getTAMYPM(proyectoDTO, projectLeader,USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }
//    @Ignore
//    public void givenNullEquipoFromgetTAMYPMThrowsIntranetException(){
//        PanelProyectoDTO proyectoDTO=new PanelProyectoDTO();
////        Map<String,List<Integer>> equipo=null;
//        List<PrEquiposTrabajo> equipo = new ArrayList<>();
//        PrProyectos proyecto=new PrProyectos();
//        proyecto.setId(ID_PROJECT);
//        proyecto.setNombre(PROJECT_NAME);
//        proyecto.setFechaGarantia(GARANTEE_DATE);
//        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
//        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
//        proyecto.setTipoProyecto(PROJECT_TYPE);
//        proyecto.setLugar(PROYECT_PLACE);
//        proyecto.setIdEstadoproyecto(PROJECT_STATE);
//        proyecto.setFechaInicio(START_DATE);
//        proyecto.setFechaFin(FINAL_DATE);
//        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
//        proyecto.setIdCliente(ID_CLIENT);
//        proyecto.setResponsableComercial(CM_RESPONSABLE);
//        proyecto.setResponsableTecnico(PR_RESPONSABLE);
//        ClClientes cliente = new ClClientes();
//        cliente.setIdCliente(ID_CLIENT);
//        List<PrOfertas> ofertas=new ArrayList<>();
//        //When
//        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
//        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);
//        when(proyectoRepository.findProyectoById(any())).thenReturn(proyecto);
//        proyectoDTO.setProyecto(proyecto);
//        proyectoDTO.setEquipo(equipo);
//        String projectLeader="Lider";
//        Exception exception = null;
//        List<EmEmpleados> empleadosTAM=new ArrayList<>();
//        List<EmEmpleados> empleadosPM=new ArrayList<>();
//
//        //When
//        when(empleadosRepository.getPMProyecto(any())).thenReturn(empleadosPM);
//        when(empleadosRepository.getTAMProyecto(any())).thenReturn(empleadosTAM);
//
//        try {
//            proyectoService.getTAMYPM(proyectoDTO, projectLeader,USER_LOGGED_IN);
//        } catch (Exception e) {
//            exception = e;
//        }
//        //Then
//        assert exception != null;
//        Assert.assertEquals(IntranetException.class, exception.getClass());
//    }

}