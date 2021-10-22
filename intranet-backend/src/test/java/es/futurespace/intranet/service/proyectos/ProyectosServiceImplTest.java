package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.cache.onstartup.TransicionEstadosProyectoOnStartupCache;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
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

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

//@RunWith(PowerMockRunner.class)
//@PowerMockIgnore({"javax.management.*"})
//@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class, TransicionEstadosProyectoOnStartupCache.class})
public class ProyectosServiceImplTest {
//
//    private final static String USER_LOGGED_IN = "user";
//    private final static Integer ID_PROJECT = 4011;
//    private final static String PROJECT_NAME = "Intranet";
//    private final static Integer ID_EMPLOYEE = 1081;
//    private final static String PROYECT_PLACE = "Oficina";
//    private final static Date START_DATE = Date.valueOf("2020-01-01");
//    private final static Date FINAL_DATE = Date.valueOf("2020-06-15");
//    private final static Date GARANTEE_DATE = Date.valueOf("2020-12-31");
//    private final static Integer PROJECT_TYPE = 1; //cliente
//    private final static Integer DEVELOP_TYPE = 1;//servicios O&M
//    private final static Integer ID_CLIENT = 1123;
//    private final static Integer EJECUTION_UNIT = 1; //marketing
//    private final static Integer CM_RESPONSABLE = 1043;
//    private final static Integer PR_RESPONSABLE = 9071;
//    private final static Integer DOCUMENTATION = 1;
//    private final static Integer PROJECT_STATE = 3;
//
//    @Mock
//    private EquiposTrabajoRepository equiposTrabajoRepository;
//
//    @Mock
//    private EmpleadosRepository empleadosRepository;
//    @Mock
//    private ClienteRepository clienteRepository;
//    @Mock
//    private ProyectoRepository proyectoRepository;
//    @Mock
//    private OfertasRepository ofertasRepository;
//
//    @InjectMocks
//    private ProyectoServiceImpl proyectoService;
//
//    @Before
//    public void init() {
//
//        MockitoAnnotations.initMocks(this);
//        PowerMockito.mockStatic(TransicionEstadosProyectoOnStartupCache.class);
//    }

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