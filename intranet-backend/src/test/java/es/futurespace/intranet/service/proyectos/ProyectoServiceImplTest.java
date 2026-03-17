package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.*;
import es.futurespace.intranet.repository.rentabilidad.PlanningRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.enums.EstadosProyectoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import static es.futurespace.intranet.utils.enums.EstadosProyectoEnum.FINALIZADO;
import static es.futurespace.intranet.utils.enums.EstadosProyectoEnum.GARANTIA;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

public class ProyectoServiceImplTest {

    private ProyectoRepository proyectoRepository;
    private EquiposTrabajoRepository equiposTrabajoRepository;
    private EmpleadosRepository empleadosRepository;
    private EquiposTrabajoService equiposTrabajoService;
    private OfertasRepository ofertasRepository;
    private ValidadoresService validadoresService;
    private ValidadoresRepository validadoresRepository;
    private ClienteRepository clienteRepository;
    private PedidoRepository pedidoRepository;
    private EmailService emailService;
    private RolesEmpleadoRepository rolesEmpleadoRepository;
    private RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;
    private IaImputacionesProyectosRepository imputacionesProyectosRepository;
    private IaImputacionesHorasRepository imputacionesHorasRepository;
    private PlanningRepository planningRepository;
    private UnidadEjecucionRepository unidadEjecucionRepository;

    private ProyectoServiceImpl proyectoService;

    @BeforeEach
    void setUp() {
        proyectoRepository = mock(ProyectoRepository.class);
        equiposTrabajoRepository = mock(EquiposTrabajoRepository.class);
        empleadosRepository = mock(EmpleadosRepository.class);
        equiposTrabajoService = mock(EquiposTrabajoService.class);
        ofertasRepository = mock(OfertasRepository.class);
        validadoresService = mock(ValidadoresService.class);
        validadoresRepository = mock(ValidadoresRepository.class);
        clienteRepository = mock(ClienteRepository.class);
        pedidoRepository = mock(PedidoRepository.class);
        emailService = mock(EmailService.class);
        rolesEmpleadoRepository = mock(RolesEmpleadoRepository.class);
        rtEstadosRentabilidadRepository = mock(RtEstadosRentabilidadRepository.class);
        imputacionesProyectosRepository = mock(IaImputacionesProyectosRepository.class);
        imputacionesHorasRepository = mock(IaImputacionesHorasRepository.class);
        planningRepository = mock(PlanningRepository.class);
        unidadEjecucionRepository = mock(UnidadEjecucionRepository.class);

        proyectoService = new ProyectoServiceImpl(
                equiposTrabajoRepository,
                empleadosRepository,
                proyectoRepository,
                equiposTrabajoService,
                ofertasRepository,
                validadoresService,
                validadoresRepository,
                clienteRepository,
                pedidoRepository,
                emailService,
                rolesEmpleadoRepository,
                rtEstadosRentabilidadRepository,
                imputacionesProyectosRepository,
                imputacionesHorasRepository,
                planningRepository,
                unidadEjecucionRepository
        );
    }

    @Test
    public void testSetProjectFinalState_WhenPedidoAndFechaFinVencida_ShouldSetFinalizado() {
        PrProyectos proyecto = buildProyecto(
                EstadosProyectoEnum.PEDIDO.getIdEstadoProyecto(),
                LocalDate.now().minusDays(1),
                null
        );

        mockProjects(proyecto);

        proyectoService.setProjectFinalState();

        verify(proyectoRepository).projectStateChange(
                proyecto.getIdProyecto(),
                FINALIZADO.getIdEstadoProyecto()
        );
        verify(proyectoRepository, never()).save(any());
    }

    @Test
    public void testSetProjectFinalState_WhenPedidoAndFechaFinVencidaAndFechaGarantiaExiste_ShouldSetGarantia() {
        PrProyectos proyecto = buildProyecto(
                EstadosProyectoEnum.PEDIDO.getIdEstadoProyecto(),
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(10)
        );

        mockProjects(proyecto);

        proyectoService.setProjectFinalState();

        verify(proyectoRepository).projectStateChange(
                proyecto.getIdProyecto(),
                GARANTIA.getIdEstadoProyecto()
        );
    }

    private PrProyectos buildProyecto(Integer estado, LocalDate fechaFin, LocalDate fechaGarantia) {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(1);
        proyecto.setIdEstadoProyecto(estado);
        proyecto.setFechaFin(fechaFin != null ? Date.valueOf(fechaFin) : null);
        proyecto.setFechaGarantia(fechaGarantia != null ? Date.valueOf(fechaGarantia) : null);
        return proyecto;
    }

    private void mockProjects(PrProyectos... proyectos) {
        when(proyectoRepository.getProjectsByIdEstadoProyecto(anyList()))
                .thenReturn(List.of(proyectos));
    }
}