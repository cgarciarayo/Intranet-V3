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
    void recuperarProyectosPropuestaMasDeSeisMsees_enviaUnAvisoPorProyectoUsandoElEmpleadoDePrueba() throws Exception {
        PrProyectos proyecto1 = new PrProyectos();
        proyecto1.setIdProyecto(4775);
        PrProyectos proyecto2 = new PrProyectos();
        proyecto2.setIdProyecto(4776);

        EmEmpleados empleadoPrueba = new EmEmpleados();
        empleadoPrueba.setIdCiaEmpleado(1785);
        empleadoPrueba.setEmail("prueba@futurespace.es");

        Mockito.when(proyectoRepository.getProyectosEstadoTresSinOferta(Mockito.any(Date.class)))
                .thenReturn(List.of(proyecto1, proyecto2));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1785)).thenReturn(Optional.of(empleadoPrueba));

        proyectoService.recuperarProyectosPropuestaMasDeSeisMsees();

        Mockito.verify(proyectoRepository).getProyectosEstadoTresSinOferta(Date.valueOf(LocalDate.now().minusMonths(6)));
        Mockito.verify(empleadosRepository, Mockito.times(4)).findByIdCiaEmpleado(1785);
        Mockito.verify(emailService).avisoProyectosPropuestaTiempoExcesivo(empleadoPrueba, empleadoPrueba, 4775);
        Mockito.verify(emailService).avisoProyectosPropuestaTiempoExcesivo(empleadoPrueba, empleadoPrueba, 4776);
    }

    @Test
    void recuperarProyectosPropuestaMasDeSeisMsees_noEnviaNadaCuandoNoHayProyectos() throws Exception {
        Mockito.when(proyectoRepository.getProyectosEstadoTresSinOferta(Mockito.any(Date.class)))
                .thenReturn(List.of());

        proyectoService.recuperarProyectosPropuestaMasDeSeisMsees();

        Mockito.verifyNoInteractions(emailService);
        Mockito.verify(empleadosRepository, Mockito.never()).findByIdCiaEmpleado(Mockito.anyInt());
    }

    @Test
    void recuperarProyectosPropuestaMasDeSeisMsees_lanzaExcepcionSiNoExisteElEmpleadoDePrueba() {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(4775);

        Mockito.when(proyectoRepository.getProyectosEstadoTresSinOferta(Mockito.any(Date.class)))
                .thenReturn(List.of(proyecto));
        Mockito.when(empleadosRepository.findByIdCiaEmpleado(1785)).thenReturn(Optional.empty());

        Assertions.assertThrows(IntranetException.class, () -> proyectoService.recuperarProyectosPropuestaMasDeSeisMsees());
        Mockito.verifyNoInteractions(emailService);
    }
}
