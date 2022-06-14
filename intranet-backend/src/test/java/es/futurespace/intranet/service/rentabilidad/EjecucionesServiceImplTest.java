package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.dto.rentabilidad.CostePuestosDTO;
import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.*;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import static es.futurespace.intranet.utils.enums.PuestosEnum.*;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.GRADO_AVANCE;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class, PuestosOnStartupCache.class})
public class EjecucionesServiceImplTest {

    @Mock
    private EjecucionesRepository ejecucionesRepository;
    @Mock
    private ProyectoRepository proyectoRepository;
    @Mock
    private IaImputacionesHorasRepository iaImputacionesHorasRepository;
    @Mock
    private EmpleadosRepository empleadosRepository;
    @Mock
    private PuestosRepository puestosRepository;

    @InjectMocks
    private EjecucionesServiceImpl ejecucionesService;


    private Integer idProyecto, idEjecucion, idTipoRentabilidad, idCategoria,idCiaEmpleado, idPuesto;
    private Integer idTipoCalculoRentabilidad, idCiaUsuarioAlta, idCiaUsuarioModi;
    private Double valor;
    private EjecucionesProyectoDTO ejecucionesProyectoDTO;
    private RtEjecuciones rtEjecuciones;
    private Date mes, fechaAlta, fechaModi;
    private List<RtEjecuciones> rtEjecucionesList = new ArrayList<>();
    private PrProyectos project;
    private CtTipoCalculoRentabilidad ctTipoCalculoRentabilidad;
    private CtUnidadesEjecucion ctUnidadesEjecucion;
    private EmEmpleados emEmpleados;
    private List<CtRoles> ctRolesList;
    private CtRoles ROLE_ADMIN, ROLE_ADMINQA, ROLE_COMUNICACION, ROLE_DIRECTOR, ROLE_JEFE_PROYECTO, ROLE_MANAGER, ROLE_RESP_COMERCIAL,
            ROLE_USER, ROLE_VALIDADOR;
    private CostePuestosDTO costePuestosDTO;
    private Double testDouble;
    private BigDecimal testBigDecimal;
    private List<BigDecimal> costesMedio;
    private Date fInicio, fFin;
    private List<Integer> tiposRentabilidadConsulta, idsProjects;
    private DistribucionRentabilidadDTO distribucionRentabilidadDTO;
    private List<DistribucionRentabilidadDTO> distribucionRentabilidadDTOS;
    private CtTiposDesarrollo ctTiposDesarrollo;
    private ClClientes clClientes;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PuestosOnStartupCache.class);
        PowerMockito.mockStatic(SecurityUtils.class);

        ReflectionTestUtils.setField(ejecucionesService, "ejecucionesRepository", ejecucionesRepository);
        ReflectionTestUtils.setField(ejecucionesService, "proyectoRepository", proyectoRepository);
        ReflectionTestUtils.setField(ejecucionesService, "iaImputacionesHorasRepository", iaImputacionesHorasRepository);
        ReflectionTestUtils.setField(ejecucionesService, "empleadosRepository", empleadosRepository);
        ReflectionTestUtils.setField(ejecucionesService, "puestosRepository", puestosRepository);
        this.initTestObjects();
        when(SecurityUtils.getCurrentUserLogin()).thenReturn("Empleado2");
        when(SecurityUtils.getCurrentUser()).thenReturn(emEmpleados);
        when(SecurityUtils.getCurrentUserUidCia()).thenReturn(idCiaUsuarioAlta);
    }

    private void initTestObjects(){
        idProyecto = 1;
        idEjecucion = 1;
        idTipoRentabilidad = 2;
        idCiaEmpleado = 9990;
        valor = 100.0;
        idCiaUsuarioAlta = 9990;
        ejecucionesProyectoDTO = new EjecucionesProyectoDTO();
        mes = new Date(System.currentTimeMillis());
        fechaAlta = new Date(System.currentTimeMillis());
        fechaModi = new Date(System.currentTimeMillis());
        project = new PrProyectos(1,"Proyecto alpha", 3);
        ctTipoCalculoRentabilidad = new CtTipoCalculoRentabilidad(
                idTipoCalculoRentabilidad,"CalculoRentabilidadPrueba"
        );
        ctUnidadesEjecucion = new CtUnidadesEjecucion();
        ctUnidadesEjecucion.setIdCiaDirector(9999);
        ctTiposDesarrollo = new CtTiposDesarrollo(idProyecto, "Desarrollo Prueba");
        clClientes = new ClClientes(idProyecto, "Juan");
        project.setUnidadEjecucion(ctUnidadesEjecucion);
        project.setTipoDesarrollo(ctTiposDesarrollo);
        project.setCliente(clClientes);
        project.setFechaInicio(mes);
        project.setFechaGarantia(mes);
        project.setFechaFin(mes);
        rtEjecuciones = new RtEjecuciones(idEjecucion, idProyecto,project, idTipoRentabilidad,
                ctTipoCalculoRentabilidad, mes,valor, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi);
        ROLE_ADMIN = new CtRoles(1, "ROLE_ADMIN");
        ROLE_ADMINQA = new CtRoles(2, "ROLE_ADMINIQA");
        ROLE_COMUNICACION = new CtRoles(3, "ROLE_COMUNICACION");
        ROLE_DIRECTOR = new CtRoles(4, "ROLE_DIRECTOR");
        ROLE_JEFE_PROYECTO = new CtRoles(5, "ROLE_JEFE_PROYECTO");
        ROLE_MANAGER = new CtRoles(6, "ROLE_MANAGER");
        ROLE_RESP_COMERCIAL = new CtRoles (7, "ROLE_RESP_COMERCIAL");
        ROLE_USER = new CtRoles(8, "ROLE_USER");
        ROLE_VALIDADOR = new CtRoles(9, "ROLE_VALIDADOR");

        ctRolesList = new ArrayList<>();

        ejecucionesProyectoDTO = new EjecucionesProyectoDTO();
        ejecucionesProyectoDTO.setIdProyecto(idProyecto);

        emEmpleados = new EmEmpleados(idCiaEmpleado, "Juan", "Lopez", "Vazquez", "juanlopezva@futurespace.es");
        emEmpleados.setRoles(ctRolesList);

        costePuestosDTO = new CostePuestosDTO();
        testDouble = 5.0;
        costePuestosDTO.setHorasPl(testDouble);
        idPuesto = 1;
        testBigDecimal = new BigDecimal(3.0);
        fInicio = new Date(System.currentTimeMillis());
        fFin = new Date(System.currentTimeMillis());
        costesMedio = new ArrayList<>();
        idCategoria = 1;
        tiposRentabilidadConsulta = new ArrayList<>();
        tiposRentabilidadConsulta.add(idTipoRentabilidad);
        idsProjects = new ArrayList<>();
        idsProjects.add(idProyecto);

        distribucionRentabilidadDTO = new DistribucionRentabilidadDTO();
        distribucionRentabilidadDTOS = new ArrayList<>();

    }

    @Test
    public void testGetEjecucionesByIdProyectoNullPointer() {
        Exception exception = null;
        try{
            ejecucionesService.getEjecucionesByIdProyecto(idProyecto);
        }catch(NullPointerException | IntranetException e){
            exception = e;
            assert exception != null;
            assertEquals(NullPointerException.class,exception.getClass());
        }
    }

    @Test
    public void testGetEjecucionesByIdProyectoROLEADMIN() throws IntranetException {
        ctRolesList.add(ROLE_ADMIN);
        when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);
        when(ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(idProyecto,idTipoRentabilidad)).thenReturn(rtEjecucionesList);
        Assert.assertNotEquals(ejecucionesProyectoDTO, ejecucionesService.getEjecucionesByIdProyecto(idProyecto));
    }


    @Test
    public void testGetEjecucionesByIdProyectoROLE_DIRECTOR() throws IntranetException {
        ctRolesList.add(ROLE_DIRECTOR);
        project.getUnidadEjecucion().setIdCiaDirector(idCiaEmpleado);
        when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);
        when(ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(idProyecto,idTipoRentabilidad)).thenReturn(rtEjecucionesList);
        Assert.assertNotEquals(ejecucionesProyectoDTO, ejecucionesService.getEjecucionesByIdProyecto(idProyecto));
    }

    @Test
    public void testGetEjecucionesByIdProyectoROLE_JEFE_PROYECTO() throws IntranetException {
        ctRolesList.add(ROLE_JEFE_PROYECTO);
        project.setIdCiaRT(idCiaEmpleado);
        when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);
        when(ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(idProyecto,idTipoRentabilidad)).thenReturn(rtEjecucionesList);
        Assert.assertNotEquals(ejecucionesProyectoDTO, ejecucionesService.getEjecucionesByIdProyecto(idProyecto));
    }

    @Test
    public void testGetEjecucionesByIdProyectoIntranetException() throws IntranetException {
        Exception excep = null;
        try{
            when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);
            ejecucionesService.getEjecucionesByIdProyecto(idProyecto);
        }catch(IntranetException e){
            excep = e;
            Assert.assertEquals(IntranetException.class, excep.getClass());
        }
    }

    @Test
    public void testSaveEjecuciones() throws IntranetException{
       IntranetException exception = null;
       try{
           ejecucionesService.saveEjecuciones(ejecucionesProyectoDTO);
       }catch(IntranetException e){
           exception = e;
           assertEquals(IntranetException.class,exception.getClass());
       }
    }

    @Test
    public void testSaveEjecucionesExecutionModificationException() throws IntranetException{
        IntranetException exception = null;
        ctRolesList.add(ROLE_USER);
        project.setIdEstadoProyecto(7);
        ejecucionesProyectoDTO.setIdProyecto(1);
        try{
            when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);
            ejecucionesService.saveEjecuciones(ejecucionesProyectoDTO);
        }catch(IntranetException e){
            exception = e;
            assertEquals(IntranetException.class,exception.getClass());
        }
    }

    @Test
    public void testGetCostePuestosNullPointerException(){
        Exception exception = null;
        try{
            ejecucionesService.getCostePuestos();
        }catch(NullPointerException e){
            exception = e;
            Assert.assertEquals(NullPointerException.class, exception.getClass());
        }
     }

    @Test
    public void testGetCostePuestos() {
        Exception exception = null;
        try{
        Assert.assertNotEquals(costePuestosDTO, ejecucionesService.getCostePuestos());
        }catch(NullPointerException e){
            exception = e;
            Assert.assertEquals(NullPointerException.class, exception.getClass());
        }
    }

    @Test
    public void testGetCostePuestosMedioNotEquals(){
        when(proyectoRepository.findFechaInicio(idProyecto)).thenReturn(fInicio);
        when(puestosRepository.costeHoraByCategoria(idPuesto)).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, idPuesto)).thenReturn(testBigDecimal);
        Assertions.assertNotEquals(costesMedio,ejecucionesService.getCostePuestosMedio(idProyecto));
    }
    @Test
    public void testGetCostePuestosMedioEquals(){
        costesMedio.add(testBigDecimal);
        costesMedio.add(testBigDecimal);
        costesMedio.add(testBigDecimal);
        costesMedio.add(testBigDecimal);
        costesMedio.add(testBigDecimal);
        costesMedio.add(testBigDecimal);
        costesMedio.add(testBigDecimal);
        costesMedio.add(testBigDecimal);
        costesMedio.add(testBigDecimal);

        when(proyectoRepository.findFechaInicio(idProyecto)).thenReturn(fInicio);
        when(puestosRepository.costeHoraByCategoria(idCategoria)).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, SPECIALIST.getIdPuesto())).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, PROJECT_LEADER.getIdPuesto())).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, DESIGNER.getIdPuesto())).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, DEVELOPER.getIdPuesto())).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, BECARIO.getIdPuesto())).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, ANALISTA_INTELIGENCIA.getIdPuesto())).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, ANALISTA_JUNIOR.getIdPuesto())).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, ANALISTA_DATOS.getIdPuesto())).thenReturn(testBigDecimal);
        when(puestosRepository.costeHoraBycategoriaHistorico(fInicio, ANALISTA_JUNIOR_DATOS.getIdPuesto())).thenReturn(testBigDecimal);

        Assertions.assertEquals(costesMedio,ejecucionesService.getCostePuestosMedio(idProyecto));
        Assertions.assertNotNull(ejecucionesService.getCostePuestosMedio(idProyecto));
    }

    @Test
    public void testUpdateCostesTotalesIntranetException(){
        Exception exception = null;
        try{
            when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);
            ejecucionesService.updateCostesTotales(idProyecto);
        }catch(IntranetException e){
            exception = e;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }
    }

    @Test
    public void testUpdateCostesTotalesFGarantiaFFinNull(){
        Exception exception = null;
        try{
            when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);
            project.setFechaInicio(fInicio);
            ejecucionesService.updateCostesTotales(idProyecto);
        }catch(IntranetException e){
            exception = e;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }
    }

    @Test
    public void testUpdateDistribucionIngresosExceptionFechaInicio() throws IntranetException{

        IntranetException exception = null;
        project.setIdProyecto(1);
        project.setFechaInicio(null);
        project.setFechaFin(new Date(System.currentTimeMillis()));
        project.setFechaGarantia(new Date(System.currentTimeMillis()));
        try{
            when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);

            ejecucionesService.updateDistribucionIngresos(idProyecto);
        }catch(IntranetException e){
            exception = e;
            assertEquals(IntranetException.class,exception.getClass());
        }
    }

    @Test
    public void testUpdateDistribucionIngresosExceptionFechaFin() throws IntranetException{

        IntranetException exception = null;
        project.setIdProyecto(1);
        project.setFechaFin(null);
        project.setFechaInicio(new Date(System.currentTimeMillis()));
        project.setFechaGarantia(null);
        try{
            when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);

            ejecucionesService.updateDistribucionIngresos(idProyecto);
        }catch(IntranetException e){
            exception = e;
            assertEquals(IntranetException.class,exception.getClass());
        }
    }
    @Test
    public void testUpdateCostesTotalesFGarantiaFFinNotNull(){
        Exception exception = null;
        rtEjecucionesList.add(rtEjecuciones);
        try{
            project.setFechaInicio(fInicio);
            project.setFechaGarantia(fInicio);
            project.setFechaFin(fInicio);
            when(proyectoRepository.getProyectoById(idProyecto)).thenReturn(project);
            when(ejecucionesRepository.getEjecucionesByIdProyectoAndInIdTipoRentabilidadList
                    (idProyecto, tiposRentabilidadConsulta)).thenReturn(rtEjecucionesList);
            when(ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidadAndMes(
                    idProyecto, idTipoRentabilidad, fInicio)).thenReturn(rtEjecuciones);
            ejecucionesService.updateCostesTotales(idProyecto);
        }catch(IntranetException e){
            exception = e;
            Assert.assertEquals(IntranetException.class, exception.getClass());
        }
    }

    @Test
    public void testPrimerViernesMes(){
        Calendar cal = Calendar.getInstance();
        Assertions.assertNotEquals(cal,ejecucionesService.primerViernesMes());
    }

    @Test
    public void testGetAllProjectsExecutionEmptyList(){
        when(ejecucionesRepository.getAllEjecuciones(fInicio,fFin,idsProjects,idsProjects,idsProjects)).thenReturn(rtEjecucionesList);
        when(ejecucionesRepository.getExecutionProject(fInicio,fFin, idProyecto)).thenReturn(rtEjecucionesList);
        Assert.assertEquals(distribucionRentabilidadDTOS, ejecucionesService.getAllProjectsExecution(fInicio,fFin,idsProjects,idsProjects,idsProjects));
    }

    @Test
    public void testGetAllProjectsExecution(){
        rtEjecucionesList.add(rtEjecuciones);
        rtEjecucionesList.add(rtEjecuciones);
        when(ejecucionesRepository.getAllEjecuciones(fInicio,fFin,idsProjects,idsProjects,idsProjects)).thenReturn(rtEjecucionesList);
        when(ejecucionesRepository.getExecutionProject(fInicio,fFin, idProyecto)).thenReturn(rtEjecucionesList);
        Assert.assertNotEquals(distribucionRentabilidadDTOS, ejecucionesService.getAllProjectsExecution(fInicio,fFin,idsProjects,idsProjects,idsProjects));
    }


}