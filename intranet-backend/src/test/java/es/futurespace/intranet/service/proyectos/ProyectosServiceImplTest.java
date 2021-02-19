package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.Mail;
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

import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
public class ProyectosServiceImplTest {

    private final static String USER_LOGGED_IN = "user";
    private final static Integer ID_PROJECT = 4011;
    private final static String PROJECT_NAME= "Intranet";
    private final static Integer ID_EMPLOYEE=1081;
    private final static String PROYECT_PLACE= "Oficina";
    private final static Date START_DATE= Date.valueOf("2020-01-01");
    private final static Date FINAL_DATE=Date.valueOf("2020-06-15");
    private final static Date GARANTEE_DATE= Date.valueOf("2020-12-31");
    private final static Integer PROJECT_TYPE=1; //cliente
    private final static Integer DEVELOP_TYPE=1;//servicios O&M
    private final static Integer ID_CLIENT=1123;
    private final static Integer EJECUTION_UNIT=1; //marketing
    private final static Integer CM_RESPONSABLE=1043;
    private final static Integer PR_RESPONSABLE=9071;
    private final static Integer DOCUMENTATION=1;
    private final static Integer PROJECT_STATE=3;

    @Mock
    private EquiposTrabajoRepository equiposTrabajoRepository;

    @Mock
    private EmpleadosRepository empleadosRepository;

    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks
    private ProyectoServiceImpl proyectoService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    //Set Contrato
    @Test
    public void givenNullIdProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullNameProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullFinalDateSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullDocumentationProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullTipoDesarrolloProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullTipoProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullLugarProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullEstadoProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullFechaInicioProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);

        //When
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullFechaGarantiaProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);

        //When
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullUnidadEjecucionProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullIdClienteSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);


        //When
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullIdResponsableCMSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsablePR(PR_RESPONSABLE);

        //When
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullResponsablePRProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);

        //When
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenFechaFinBeforeFechaInicioProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaFin(Date.valueOf("2019-12-01"));
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenFechaGarantiaBeforeFechaInicioProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaGarantia(Date.valueOf("2019-12-01"));
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenFechaGarantiaBeforeFechaFinProyectoSetContratoThrowsIntraneetException(){
        //Given
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaGarantia(Date.valueOf("2020-02-01"));
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
        public void givenExistingNameProyectoSetContratoThrowsIntraneetException(){
        //Given

        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        proyecto.setNombre(PROJECT_NAME);
        proyecto.setFechaGarantia(GARANTEE_DATE);
        proyecto.setIdTipoGestorDocumental(DOCUMENTATION);
        proyecto.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyecto.setTipoproyecto(PROJECT_TYPE);
        proyecto.setLugar(PROYECT_PLACE);
        proyecto.setIdEstadoproyecto(PROJECT_STATE);
        proyecto.setFechaInicio(START_DATE);
        proyecto.setFechaFin(FINAL_DATE);
        proyecto.setUnidadEjecucion(EJECUTION_UNIT);
        proyecto.setIdCliente(ID_CLIENT);
        proyecto.setResponsableCM(CM_RESPONSABLE);
        proyecto.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);
        when(proyectoRepository.findProyectoByNombre(any())).thenReturn(proyecto);

        Exception exception = null;
        try{
            proyectoService.setContrato(proyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /*@Test
    public void givenProyectoWhenSetContratoThenOk() throws IntranetException {
        //Given
        PrProyectos proyectos=new PrProyectos();
        proyectos.setId(ID_PROJECT);
        proyectos.setNombre(PROJECT_NAME);
        proyectos.setFechaGarantia(GARANTEE_DATE);
        proyectos.setIdTipoGestorDocumental(DOCUMENTATION);
        proyectos.setIdTipoDesarrollo(DEVELOP_TYPE);
        proyectos.setIdTipoProyecto(PROJECT_TYPE);
        proyectos.setLugar(PROYECT_PLACE);
        proyectos.setIdEstadoproyecto(PROJECT_STATE);
        proyectos.setFechaInicio(START_DATE);
        proyectos.setFechaFin(FINAL_DATE);
        proyectos.setIdUnidadEjecucion(EJECUTION_UNIT);
        proyectos.setIdCliente(ID_CLIENT);
        proyectos.setResponsableCM(CM_RESPONSABLE);
        proyectos.setResponsablePR(PR_RESPONSABLE);
        CltClientes cliente=new CltClientes();
        cliente.setIdCliente(ID_CLIENT);

        //When
        when(clienteRepository.findByIdCliente(any())).thenReturn(cliente);

        //When
        PrProyectos proyectosFound = proyectoService.setContrato(proyectos,USER_LOGGED_IN);

        //Then
        Assert.assertEquals(proyectos, proyectosFound);
    }*/

    //getEmpleadoPorProyecto
    /*@Test
    public void givenNullIdProyectoWhenFindEmpleadoPorProyectoThrowsException(){
        //Given
        Integer idProyecto = null;
        //When
        Exception exception = null;
        try{
            equiposTrabajoService.getEmpleadoPorProyecto(idProyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenIdProyectoWhenGetEmpleadoPorProyectThenOk() throws IntranetException {
        //Given
        List<EmEmpleados> empleadosGiven = new ArrayList<>();

        //When
        List<EmEmpleados> empleadosFound = equiposTrabajoService.getEmpleadoPorProyecto(ID_PROJECT,USER_LOGGED_IN);

        //Then
        Assert.assertEquals(empleadosGiven, empleadosFound);
    }

    //FindByIdProyecto
    @Test
    public void givenNullIdProyectoWhenFindByIdProyectoThrowsException(){
        //Given
        Integer idProyecto = null;
        //When
        Exception exception = null;
        try{
            equiposTrabajoService.findByIdProyecto(idProyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenIdProyectoWhenFinByIdProyectoThenOk() throws IntranetException {
        //Given
        List<PrEquiposTrabajo> equiposTrabajoGiven = new ArrayList<>();

        //When
        List<PrEquiposTrabajo> equiposTrabajoFound = equiposTrabajoService.findByIdProyecto(ID_PROJECT,USER_LOGGED_IN);

        //Then
        Assert.assertEquals(equiposTrabajoGiven, equiposTrabajoFound);
    }

    //FindByIdempleadoIdProyecto
    @Test
    public void givenNullIdProyectoWhenFindByIdEmpleadoIdProyectoThrowsException(){
        //Given
        Integer idProyecto = null;
        //When
        Exception exception = null;
        try{
            equiposTrabajoService.findByIdEmpleadoAndIdProyecto(ID_EMPLOYEE,idProyecto,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenNullIdCiaEmpleadoWhenFindByIdEmpleadoIdProyectoThrowsException(){
        //Given
        Integer idEmpleado=null;
        //When
        Exception exception = null;
        try{
            equiposTrabajoService.findByIdEmpleadoAndIdProyecto(idEmpleado,ID_PROJECT,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenIdProyectoWhenFindByIdEmpleadoAndIdProyectoThenOk() throws IntranetException {
        //Given
        PrEquiposTrabajo equiposTrabajoGiven = new PrEquiposTrabajo();
        EmEmpleados empleado=new EmEmpleados();
        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
        Date fechaInicio=Date.valueOf("2020-01-1");
        Date fechaFin=Date.valueOf("2020-12-31");
        Integer dedicacion=50;
        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
        equiposTrabajoGiven.setEmpleado(empleado);
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        equiposTrabajoGiven.setProyecto(proyecto);
        equiposTrabajoGiven.setFechaInicio(fechaInicio);
        equiposTrabajoGiven.setFechaFin(fechaFin);
        equiposTrabajoGiven.setDedicacion(dedicacion);
        equiposTrabajoGiven.setFechaAlta(fechaAlta);
        equiposTrabajoGiven.setIdProyectoEmpleado(3);
        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleado);
        when(equiposTrabajoRepository.findByIdEmpleadoAndIdProyecto(any(),any())).thenReturn(equiposTrabajoGiven);
        //When
        PrEquiposTrabajo equiposTrabajoFound = equiposTrabajoService.findByIdEmpleadoAndIdProyecto(ID_EMPLOYEE,ID_PROJECT,USER_LOGGED_IN);

        //Then
        Assert.assertEquals(equiposTrabajoGiven, equiposTrabajoFound);
    }

    //getEmpleadosNoHanImputado
    @Test
    public void givenNullIdProyectoWhenGetEmpleadosNoHanImputadoThrowsException(){
        //Given
        Integer idProyecto=null;
        //When
        Exception exception = null;
        try{
            equiposTrabajoService.getEmpleadosNoHanImputadoAlProyecto(idProyecto,null,null,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullFechaInicioWhenGetEmpleadosNoHanImputadoThrowsException(){
        //Given
        Date fechaInicio=null;
        Date fechafin=Date.valueOf("2020-11-12");
        //When
        Exception exception = null;
        try{
            equiposTrabajoService.getEmpleadosNoHanImputadoAlProyecto(ID_PROJECT,fechaInicio,fechafin,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenNullFechaFinWhenGetEmpleadosNoHanImputadoThrowsException(){
        //Given
        Date fechaInicio=Date.valueOf("2020-10-12");
        Date fechafin=null;
        //When
        Exception exception = null;
        try{
            equiposTrabajoService.getEmpleadosNoHanImputadoAlProyecto(ID_PROJECT,fechaInicio,fechafin,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenIdProyectoWhenGetEmpleadosNoHanImputadoThenOk() throws IntranetException {
        //Given
        List<EmEmpleados> empleadosGiven = new ArrayList<>();
        Date fechInicio=Date.valueOf("2020-10-12");
        Date fechafin=Date.valueOf("2020-11-12");
        //When
        List<EmEmpleados> empleadosFound = equiposTrabajoService.getEmpleadosNoHanImputadoAlProyecto(ID_PROJECT,fechInicio,fechafin,USER_LOGGED_IN);

        //Then
        Assert.assertEquals(empleadosGiven, empleadosFound);
    }

    //AsignarequipoTrabajo
    @Test
    public void givenNullIdCiaEmpleadoWhenAsignarEquipoTrabajoThrowsException(){
        //Given
        Date fechaInicio=Date.valueOf("2020-01-1");
        Date fechaFin=Date.valueOf("2020-12-31");
        EmEmpleados empleado=new EmEmpleados();
        Integer dedicacion=50;
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
        equipo.setProyecto(proyecto);
        equipo.setEmpleado(empleado);
        equipo.setDedicacion(dedicacion);
        equipo.setFechaAlta(fechaAlta);
        equipo.setFechaFin(fechaFin);
        equipo.setFechaInicio(fechaInicio);
        List<PrEquiposTrabajo> aux=new ArrayList<>();
        aux.add(equipo);

        //When
        Exception exception = null;
        try{
            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    @Test
    public void givenNullFechaInicioWhenAsignarEquipoTrabajoThrowsException(){
        //Given
        Date fechaInicio=null;
        Date fechaFin=Date.valueOf("2020-12-31");
        EmEmpleados empleado=new EmEmpleados();
        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
        Integer dedicacion=50;
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
        equipo.setProyecto(proyecto);
        equipo.setEmpleado(empleado);
        equipo.setDedicacion(dedicacion);
        equipo.setFechaAlta(fechaAlta);
        equipo.setFechaFin(fechaFin);
        equipo.setFechaInicio(fechaInicio);
        List<PrEquiposTrabajo> aux=new ArrayList<>();
        aux.add(equipo);

        //When
        Exception exception = null;
        try{
            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullFechaFinWhenAsignarEquipoTrabajoThrowsException(){
        //Given
        Date fechaInicio=Date.valueOf("2020-01-1");
        Date fechaFin=null;
        EmEmpleados empleado=new EmEmpleados();
        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
        Integer dedicacion=50;
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
        equipo.setProyecto(proyecto);
        equipo.setEmpleado(empleado);
        equipo.setDedicacion(dedicacion);
        equipo.setFechaAlta(fechaAlta);
        equipo.setFechaFin(fechaFin);
        equipo.setFechaInicio(fechaInicio);
        List<PrEquiposTrabajo> aux=new ArrayList<>();
        aux.add(equipo);

        //When
        Exception exception = null;
        try{
            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullDedicacionWhenAsignarEquipoTrabajoThrowsException(){
        //Given
        Date fechaInicio=Date.valueOf("2020-01-1");
        Date fechaFin=Date.valueOf("2020-12-31");
        EmEmpleados empleado=new EmEmpleados();
        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
        Integer dedicacion=null;
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
        equipo.setProyecto(proyecto);
        equipo.setEmpleado(empleado);
        equipo.setDedicacion(dedicacion);
        equipo.setFechaAlta(fechaAlta);
        equipo.setFechaFin(fechaFin);
        equipo.setFechaInicio(fechaInicio);
        List<PrEquiposTrabajo> aux=new ArrayList<>();
        aux.add(equipo);

        //When
        Exception exception = null;
        try{
            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNullFechaAltaWhenAsignarEquipoTrabajoThrowsException(){
        //Given
        Date fechaInicio=Date.valueOf("2020-01-1");
        Date fechaFin=Date.valueOf("2020-12-31");
        EmEmpleados empleado=new EmEmpleados();
        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
        Integer dedicacion=50;
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        java.util.Date fechaAlta= null;
        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
        equipo.setProyecto(proyecto);
        equipo.setEmpleado(empleado);
        equipo.setDedicacion(dedicacion);
        equipo.setFechaAlta(fechaAlta);
        equipo.setFechaFin(fechaFin);
        equipo.setFechaInicio(fechaInicio);
        List<PrEquiposTrabajo> aux=new ArrayList<>();
        aux.add(equipo);

        //When
        Exception exception = null;
        try{
            equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }
        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenEquipoTrabajoWhenAsignarEquipoTrabajoThenOK() throws IntranetException{
        //Given
        Date fechaInicio=Date.valueOf("2020-01-1");
        Date fechaFin=Date.valueOf("2020-12-31");
        EmEmpleados empleado=new EmEmpleados();
        empleado.setIdCiaEmpleado(ID_EMPLOYEE);
        Integer dedicacion=50;
        PrProyectos proyecto=new PrProyectos();
        proyecto.setId(ID_PROJECT);
        java.util.Date fechaAlta= new Date(System.currentTimeMillis());
        PrEquiposTrabajo equipo=new PrEquiposTrabajo();
        equipo.setProyecto(proyecto);
        equipo.setEmpleado(empleado);
        equipo.setDedicacion(dedicacion);
        equipo.setFechaAlta(fechaAlta);
        equipo.setFechaFin(fechaFin);
        equipo.setFechaInicio(fechaInicio);
        List<PrEquiposTrabajo> aux=new ArrayList<>();
        List<EmEmpleados> empleadoList=new ArrayList<>();
        empleadoList.add(empleado);
        aux.add(equipo);
        when(empleadosRepository.findByIdCiaEmpleado(any())).thenReturn(empleado);
        when(empleadosRepository.findEmpleadosfromWorkTeam(any())).thenReturn(empleadoList);
        when(equiposTrabajoRepository.findByIdProyecto(any())).thenReturn(aux);
        when(equiposTrabajoRepository.findByIdEmpleadosDelProyecto(any())).thenReturn(empleadoList);

        //Given
        List<Mail> equipoTrabajoGiven = new ArrayList<>();
        //When
        List<Mail> equiposTrabajoFound = equiposTrabajoService.asignarEquipoTrabajo(aux,ID_PROJECT,USER_LOGGED_IN);

        //Then
        Assert.assertEquals(equipoTrabajoGiven, equiposTrabajoFound);
    }*/

}
