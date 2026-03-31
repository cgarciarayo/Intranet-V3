package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.repository.proyectos.PedidoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.repository.rentabilidad.PlanningRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.service.email.EmailService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ProyectoServiceImplTest {

    @Mock
    private EquiposTrabajoRepository equiposTrabajoRepository;
    @Mock
    private EmpleadosRepository empleadosRepository;
    @Mock
    private ProyectoRepository proyectoRepository;
    @Mock
    private EquiposTrabajoService equiposTrabajoService;
    @Mock
    private OfertasRepository ofertasRepository;
    @Mock
    private ValidadoresService validadoresService;
    @Mock
    private ValidadoresRepository validadoresRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private RolesEmpleadoRepository rolesEmpleadoRepository;
    @Mock
    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;
    @Mock
    private IaImputacionesProyectosRepository imputacionesProyectosRepository;
    @Mock
    private IaImputacionesHorasRepository imputacionesHorasRepository;
    @Mock
    private PlanningRepository planningRepository;
    @Mock
    private UnidadEjecucionRepository unidadEjecucionRepository;

    @InjectMocks
    private ProyectoServiceImpl proyectoService;

    @Test
    void avisarProyectosPedidoAcuerdoSinPlanning_enviaAvisoAlPlYManagerPorCadaProyecto() {
        PrProyectos proyecto1 = new PrProyectos();
        proyecto1.setIdProyecto(4775);
        proyecto1.setIdCiaRT(1001);
        PrProyectos proyecto2 = new PrProyectos();
        proyecto2.setIdProyecto(4776);
        proyecto2.setIdCiaRT(1002);

        EmEmpleados pl1 = new EmEmpleados();
        pl1.setIdCiaEmpleado(1001);
        pl1.setIdCiaManager(2001);
        pl1.setEmail("pl1@futurespace.es");

        EmEmpleados pl2 = new EmEmpleados();
        pl2.setIdCiaEmpleado(1002);
        pl2.setIdCiaManager(2002);
        pl2.setEmail("pl2@futurespace.es");

        EmEmpleados manager1 = new EmEmpleados();
        manager1.setIdCiaEmpleado(2001);
        manager1.setEmail("manager1@futurespace.es");

        EmEmpleados manager2 = new EmEmpleados();
        manager2.setIdCiaEmpleado(2002);
        manager2.setEmail("manager2@futurespace.es");

        Mockito.when(proyectoRepository.getProyectosSinPlanningByEstados(
                        List.of(4, 6),
                        Date.valueOf(LocalDate.now().minusYears(2))))
                .thenReturn(List.of(proyecto1, proyecto2));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1001)).thenReturn(Optional.of(pl1));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1002)).thenReturn(Optional.of(pl2));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(2001)).thenReturn(Optional.of(manager1));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(2002)).thenReturn(Optional.of(manager2));

        proyectoService.avisarProyectosPedidoAcuerdoSinPlanning();

        Mockito.verify(proyectoRepository).getProyectosSinPlanningByEstados(
                List.of(4, 6),
                Date.valueOf(LocalDate.now().minusYears(2)));
        Mockito.verify(emailService).avisoProyectoSinPlanning(pl1, manager1, proyecto1);
        Mockito.verify(emailService).avisoProyectoSinPlanning(pl2, manager2, proyecto2);
    }

    @Test
    void avisarProyectosPedidoAcuerdoSinPlanning_noEnviaNadaCuandoNoHayProyectos() {
        Mockito.when(proyectoRepository.getProyectosSinPlanningByEstados(
                        List.of(4, 6),
                        Date.valueOf(LocalDate.now().minusYears(2))))
                .thenReturn(List.of());

        proyectoService.avisarProyectosPedidoAcuerdoSinPlanning();

        Mockito.verifyNoInteractions(emailService);
        Mockito.verify(empleadosRepository, Mockito.never()).findByIdCiaEmpleado(Mockito.anyInt());
    }

    @Test
    void avisarProyectosPedidoAcuerdoSinPlanning_enviaSinManagerCuandoElPlNoLoTiene() {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setIdCiaRT(1001);

        EmEmpleados pl = new EmEmpleados();
        pl.setIdCiaEmpleado(1001);
        pl.setEmail("pl1@futurespace.es");

        Mockito.when(proyectoRepository.getProyectosSinPlanningByEstados(
                        List.of(4, 6),
                        Date.valueOf(LocalDate.now().minusYears(2))))
                .thenReturn(List.of(proyecto));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1001)).thenReturn(Optional.of(pl));

        proyectoService.avisarProyectosPedidoAcuerdoSinPlanning();

        Mockito.verify(emailService).avisoProyectoSinPlanning(pl, null, proyecto);
        Mockito.verify(empleadosRepository, Mockito.times(1)).findByIdCiaEmpleado(1001);
    }

    @Test
    void avisarProyectosPedidoAcuerdoSinPlanning_omiteProyectoCuandoElPlNoTieneEmail() {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setIdCiaRT(1001);

        EmEmpleados pl = new EmEmpleados();
        pl.setIdCiaEmpleado(1001);
        pl.setEmail(" ");

        Mockito.when(proyectoRepository.getProyectosSinPlanningByEstados(
                        List.of(4, 6),
                        Date.valueOf(LocalDate.now().minusYears(2))))
                .thenReturn(List.of(proyecto));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1001)).thenReturn(Optional.of(pl));

        proyectoService.avisarProyectosPedidoAcuerdoSinPlanning();

        Mockito.verifyNoInteractions(emailService);
    }

    @Test
    void recuperarProyectosPropuestaMasDeSeisMsees_enviaUnAvisoPorProyectoUsandoElEmpleadoDePrueba() throws Exception {
        PrProyectos proyecto1 = new PrProyectos();
        proyecto1.setIdProyecto(4775);
        proyecto1.setIdCiaRC(1785);
        PrProyectos proyecto2 = new PrProyectos();
        proyecto2.setIdProyecto(4776);
        proyecto2.setIdCiaRC(1785);

        EmEmpleados empleadoPrueba = new EmEmpleados();
        empleadoPrueba.setIdCiaEmpleado(1785);
        empleadoPrueba.setIdCiaManager(2001);
        empleadoPrueba.setEmail("prueba@futurespace.es");

        EmEmpleados managerPrueba = new EmEmpleados();
        managerPrueba.setIdCiaEmpleado(2001);
        managerPrueba.setEmail("manager@futurespace.es");

        Mockito.when(proyectoRepository.getProyectosActivosHaceMasDeSeisMeses(Mockito.any(Date.class)))
                .thenReturn(List.of(proyecto1, proyecto2));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1785)).thenReturn(Optional.of(empleadoPrueba));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(2001)).thenReturn(Optional.of(managerPrueba));

        proyectoService.recuperarProyectosPropuestaMasDeSeisMsees();

        Mockito.verify(proyectoRepository).getProyectosActivosHaceMasDeSeisMeses(
                Date.valueOf(LocalDate.now().minusMonths(6)));
        Mockito.verify(empleadosRepository, Mockito.times(2)).findByIdCiaEmpleado(1785);
        Mockito.verify(empleadosRepository, Mockito.times(2)).findByIdCiaEmpleado(2001);
        Mockito.verify(emailService).avisoProyectosPropuestaTiempoExcesivo(empleadoPrueba, managerPrueba, proyecto1);
        Mockito.verify(emailService).avisoProyectosPropuestaTiempoExcesivo(empleadoPrueba, managerPrueba, proyecto2);
    }

    @Test
    void recuperarProyectosPropuestaMasDeSeisMsees_noEnviaNadaCuandoNoHayProyectos() throws Exception {
        Mockito.when(proyectoRepository.getProyectosActivosHaceMasDeSeisMeses(Mockito.any(Date.class)))
                .thenReturn(List.of());

        proyectoService.recuperarProyectosPropuestaMasDeSeisMsees();

        Mockito.verifyNoInteractions(emailService);
        Mockito.verify(empleadosRepository, Mockito.never()).findByIdCiaEmpleado(Mockito.anyInt());
    }

    @Test
    void recuperarProyectosPropuestaMasDeSeisMsees_omiteProyectoSiNoExisteElRc() throws Exception {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setIdCiaRC(1785);

        Mockito.when(proyectoRepository.getProyectosActivosHaceMasDeSeisMeses(Mockito.any(Date.class)))
                .thenReturn(List.of(proyecto));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1785)).thenReturn(Optional.empty());

        proyectoService.recuperarProyectosPropuestaMasDeSeisMsees();

        Mockito.verifyNoInteractions(emailService);
    }

    @Test
    void recuperarProyectosPropuestaMasDeSeisMsees_continuaSinManager() throws Exception {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setIdCiaRC(1785);

        EmEmpleados empleadoPrueba = new EmEmpleados();
        empleadoPrueba.setIdCiaEmpleado(1785);
        empleadoPrueba.setIdCiaManager(2001);
        empleadoPrueba.setEmail("prueba@futurespace.es");

        Mockito.when(proyectoRepository.getProyectosActivosHaceMasDeSeisMeses(Mockito.any(Date.class)))
                .thenReturn(List.of(proyecto));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1785)).thenReturn(Optional.of(empleadoPrueba));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(2001)).thenReturn(Optional.empty());

        proyectoService.recuperarProyectosPropuestaMasDeSeisMsees();

        Mockito.verify(emailService).avisoProyectosPropuestaTiempoExcesivo(empleadoPrueba, null, proyecto);
    }

    @Test
    void recuperarProyectosPropuestaMasDeSeisMsees_omiteProyectoSiElRcNoTieneEmail() throws Exception {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);
        proyecto.setIdCiaRC(1785);

        EmEmpleados empleadoPrueba = new EmEmpleados();
        empleadoPrueba.setIdCiaEmpleado(1785);
        empleadoPrueba.setIdCiaManager(2001);
        empleadoPrueba.setEmail(" ");

        Mockito.when(proyectoRepository.getProyectosActivosHaceMasDeSeisMeses(Mockito.any(Date.class)))
                .thenReturn(List.of(proyecto));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1785)).thenReturn(Optional.of(empleadoPrueba));

        proyectoService.recuperarProyectosPropuestaMasDeSeisMsees();

        Mockito.verifyNoInteractions(emailService);
    }
}
