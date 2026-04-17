package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.*;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.excel.ConsultaEstadoExcelView;
import es.futurespace.intranet.excel.ConsultaIAsEstadoValidacionesExcelView;
import es.futurespace.intranet.excel.ConsultaIAsExcelView;
import es.futurespace.intranet.excel.InformesProductividadExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.CtEstadosImputacionesRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.TipoProyectoRepository;
import es.futurespace.intranet.repository.mantenimiento.TiposActividadRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.IasConstants;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.anyInt;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

import static es.futurespace.intranet.utils.constants.IasConstants.CRON_AVISO_IMPUTACION_FIN_MES;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImputacionesActividadServiceTest {
    @Mock
    private ConsultaEstadoExcelView consultaEstadoExcelView;

    @Mock
    private InformesProductividadExcelView informesProductividadExcelView;

    @InjectMocks
    private ImputacionesActividadServiceImpl service;

    @Mock
    private CalendarioService calendarioService;
    @Mock
    private PeriodoImputacionesRepository periodoImputacionesRepository;
    @Mock
    private ProyectoRepository proyectoRepository;
    @Mock
    private IaImputacionesProyectosRepository imputacionesProyectosRepository;
    @Mock
    private IaImputacionesHorasRepository imputacionesHorasRepository;
    @Mock
    private EmpleadosRepository empleadosRepository;
    @Mock
    private ValidadoresRepository validadoresRepository;
    @Mock
    private CalendarioRepository calendarioRepository;
    @Mock
    private TiposActividadRepository tiposActividadRepository;
    @Mock
    private TipoProyectoRepository tipoProyectoRepository;
    @Mock
    private ConsultaIAsExcelView consultaIAsExcelView;
    @Mock
    private CtEstadosImputacionesRepository ctEstadosImputacionesRepository;
    @Mock
    private ConsultaIAsEstadoValidacionesExcelView consultaIAsEstadoValidacionesExcelView;
    @Mock
    private EmailService emailService;
    @Mock
    private HttpServletResponse response;

    private ImputacionDTO buildImputacionDTO(Integer idProyecto, Integer idTipoActividad,
            Integer idEstado, Integer idImputacionProyecto, List<Float> horas) {
        ImputacionDTO dto = new ImputacionDTO();
        dto.setIdProyecto(idProyecto);
        dto.setIdTipoActividad(idTipoActividad);
        dto.setIdEstado(idEstado);
        dto.setIdImputacionProyecto(idImputacionProyecto);
        dto.setHoras(horas);
        return dto;
    }

    private ImputacionActividadDTO buildImputacionActividadDTO(Integer idCiaEmpleado, Integer idEstado,
            Date fechaInicio, Date fechaFin, List<ImputacionDTO> imputaciones) {
        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(idCiaEmpleado);
        dto.setIdEstado(idEstado);
        dto.setFechaInicio(fechaInicio);
        dto.setFechaFin(fechaFin);
        dto.setImputaciones(imputaciones);
        return dto;
    }

    private Object invokePrivateMethod(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        java.lang.reflect.Method method = target.getClass().getDeclaredMethod(methodName, paramTypes);
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    private ActividadLargoPlazoDTO buildActividadLargoPlazoDTO(Integer idProyecto, Integer idTipoActividad, Float horas) {
        ActividadLargoPlazoDTO dto = new ActividadLargoPlazoDTO();
        dto.setIdProyecto(idProyecto);
        dto.setIdTipoActividad(idTipoActividad);
        dto.setHoras(horas);
        return dto;
    }

    @Test
    void exportConsultaEstado_validInput_returnsModelAndView() {
        // Arrange
        List<ConsultaEstadoDTO> informes = Collections.singletonList(new ConsultaEstadoDTO());
        Date fechaInicio = Date.valueOf("2023-01-01");
        Date fechaFin = Date.valueOf("2023-01-31");
        List<Integer> idsCiaEmpleados = List.of(1, 2, 3);
        List<String> nombreEmpleados = List.of("John", "Jane");
        String estado = "VALIDADO";

        // Act
        ModelAndView result = service.exportConsultaEstado(informes, fechaInicio, fechaFin, idsCiaEmpleados, nombreEmpleados, estado, response);

        // Assert
        assertEquals(consultaEstadoExcelView, result.getView());
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("contenido", informes);
        expectedMap.put("fechaInicio", fechaInicio);
        expectedMap.put("fechaFin", fechaFin);
        expectedMap.put("idsCiaEmpleado", idsCiaEmpleados);
        expectedMap.put("nombreEmpleado", nombreEmpleados);
        expectedMap.put("estado", estado);
        assertEquals(expectedMap, result.getModel());

        verify(response).setHeader("Content-Disposition", "attachment; filename=\"IAsConsultaEstado2023-01-01-2023-01-31.xlsx\"");
    }

    @Test
    void exportInformesProductividad_validInput_returnsModelAndView() {
        // Arrange
        List<InformesProductividadDTO> informes = Collections.singletonList(new InformesProductividadDTO());
        Date fechaInicio = Date.valueOf("2023-01-01");
        Date fechaFin = Date.valueOf("2023-01-31");
        boolean conActividad = true;

        // Act
        ModelAndView result = service.exportInformesProductividad(informes, fechaInicio, fechaFin, conActividad, response);

        // Assert
        assertEquals(informesProductividadExcelView, result.getView());
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("contenido", informes);
        expectedMap.put("fechaInicio", fechaInicio);
        expectedMap.put("fechaFin", fechaFin);
        expectedMap.put("conActividad", true);
        assertEquals(expectedMap, result.getModel());

        verify(response).setHeader("Content-Disposition", "attachment; filename=\"IAsInformesProductividad2023-01-01-2023-01-31.xlsx\"");
    }


    @Test
    void getProductivityReportOnDateRange_withOneMonthRangeAndAvailableData_returnsExpectedResult() {
        LocalDate base = LocalDate.of(2000, 1, 1);
        Date fechaInicio = Date.valueOf(base);
        Date fechaFin = Date.valueOf(base.plusMonths(1));

        List<Integer> idsCiaEmpleados = List.of(1);
        List<Integer> idsProyectos = List.of();
        List<Integer> idsUnidadesEjecucion = List.of();
        List<Integer> lineasNegocio = List.of();
        List<Integer> idsTiposActividad = List.of();
        boolean conActividad = false;

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);

        CtEstadosImputaciones estado = new CtEstadosImputaciones();
        estado.setNombre("ABIERTA");

        IaPeriodoImputaciones periodoImputacion = new IaPeriodoImputaciones();
        periodoImputacion.setIdPeriodoImputacion(1);
        periodoImputacion.setFechaInicio(fechaInicio);
        periodoImputacion.setEstadoImputacion(estado);

        CtUnidadesEjecucion unidadEjecucion = new CtUnidadesEjecucion();
        unidadEjecucion.setNombre("UE Test");

        CtLineasNegocio lineaNegocio = new CtLineasNegocio();
        lineaNegocio.setLineaNegocio("LN Test");

        ClClientes cliente = new ClClientes();
        cliente.setNombre("Cliente Test");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(1);
        proyecto.setIdProyectoPadre(0);
        proyecto.setNombre("Proyecto Test");
        proyecto.setUnidadEjecucion(unidadEjecucion);
        proyecto.setLineasNegocio(lineaNegocio);
        proyecto.setIdLineasNegocio(1);
        proyecto.setIdTipoProyecto(1);
        proyecto.setCliente(cliente);

        CtTiposActividad tipoActividad = new CtTiposActividad();
        tipoActividad.setNombre("Actividad Test");

        CtTiposProyecto tipoProyecto = new CtTiposProyecto();
        tipoProyecto.setNombre("Tipo Proyecto Test");

        IaImputacionesProyectos imputacionProyecto = new IaImputacionesProyectos();
        imputacionProyecto.setIdImputacionProyecto(1);
        imputacionProyecto.setIdPeriodoImputacion(1);
        imputacionProyecto.setIdProyecto(1);
        imputacionProyecto.setProyecto(proyecto);
        imputacionProyecto.setTipoActividad(tipoActividad);

        when(tiposActividadRepository.findAllIds()).thenReturn(List.of(1));
        when(periodoImputacionesRepository.getEmpleadosWhoImputedOnDateRanged(idsCiaEmpleados, fechaInicio, fechaFin))
                .thenReturn(List.of(1));
        when(empleadosRepository.getAllActiveEmployeesByIdCiaLimited(List.of(1)))
                .thenReturn(List.of(empleado));
        when(periodoImputacionesRepository.getImputationsOnDateRangeByIdsCiaEmpleado(List.of(1), fechaInicio, fechaFin))
                .thenReturn(List.of(periodoImputacion));
        when(periodoImputacionesRepository.getImputationsOnDateRangeByIdCiaEmpleado(1, fechaInicio, fechaFin))
                .thenReturn(List.of(1));
        when(imputacionesProyectosRepository.getImputedProjectsByIdsPeriodoImputaciones(anyList(), anyList()))
                .thenReturn(List.of(imputacionProyecto));
        when(tipoProyectoRepository.getOne(1)).thenReturn(tipoProyecto);

        List<InformesProductividadDTO> result = service.getProductivityReportOnDateRange(
                fechaInicio,
                fechaFin,
                idsCiaEmpleados,
                idsProyectos,
                idsUnidadesEjecucion,
                lineasNegocio,
                conActividad,
                idsTiposActividad
        );

        assertEquals(1, result.size());
        assertEquals(empleado, result.get(0).getEmpleado());
    }

    @Test
    void obtenerInicioSemana_whenDateIsWednesday_returnsPreviousMonday() {
        LocalDate fecha = LocalDate.of(2026, 4, 15); // miércoles

        LocalDate result = ImputacionesActividadServiceImpl.obtenerInicioSemana(fecha);

        assertEquals(LocalDate.of(2026, 4, 13), result);
        assertEquals(DayOfWeek.MONDAY, result.getDayOfWeek());
    }

    @Test
    void obtenerInicioSemana_whenDateIsMonday_returnsSameDate() {
        LocalDate fecha = LocalDate.of(2026, 4, 13); // lunes

        LocalDate result = ImputacionesActividadServiceImpl.obtenerInicioSemana(fecha);

        assertEquals(fecha, result);
    }

    @Test
    void getIAPorSemana_whenPeriodWithoutObservaciones_returnsMainData() throws Exception {
        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");
        Integer idCiaEmpleado = 1;

        CtEstadosImputaciones estado = new CtEstadosImputaciones();
        estado.setNombre("ABIERTA");

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdPeriodoImputacion(10);
        periodo.setEstadoImputacion(estado);
        periodo.setObservaciones(null);

        CtTiposActividad actividad = new CtTiposActividad();
        actividad.setIdTipoActividad(3);
        actividad.setNombre("Actividad test");

        IaImputacionesProyectos imputacionProyecto = new IaImputacionesProyectos();
        imputacionProyecto.setIdImputacionProyecto(100);
        imputacionProyecto.setIdProyecto(200);
        imputacionProyecto.setIdPeriodoImputacion(10);
        imputacionProyecto.setTipoActividad(actividad);
        imputacionProyecto.setEstadoImputacion(estado);

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(200);
        proyecto.setNombre("Proyecto test");

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(idCiaEmpleado);
        empleado.setHorasSemanales(BigDecimal.valueOf(40.0));

        when(periodoImputacionesRepository.getImputationPeriodBetweenDateRangeByIdCiaEmpleado(
                idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(List.of(periodo));

        when(imputacionesProyectosRepository.getImputedProjectsByIdsPeriodosImputaciones(List.of(10)))
                .thenReturn(List.of(imputacionProyecto));

        when(calendarioService.getCalendarsByEmployeeAndDates(idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(Collections.emptyList());

        when(empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado))
                .thenReturn(Optional.of(empleado));

        when(proyectoRepository.findByIDProyecto(200))
                .thenReturn(proyecto);

        when(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyecto(100))
                .thenReturn(new ArrayList<>(List.of(8f, 8f, 8f, 8f, 8f)));

        when(imputacionesHorasRepository.obtenerFechasIaImputacionesHorasByIdImputacionProyecto(
                fechaInicio, fechaFin, 3, idCiaEmpleado, 100))
                .thenReturn(List.of(
                        "13/04/2026",
                        "14/04/2026",
                        "15/04/2026",
                        "16/04/2026",
                        "17/04/2026"
                ));

        IAPorSemanaDTO result = service.getIAPorSemana(fechaInicio, fechaFin, idCiaEmpleado);

        assertNotNull(result);
        assertEquals(10, result.getIdPeriodoImputacion());
        assertEquals(estado, result.getEstadoImputacion());
        assertNotNull(result.getImputacionesProyectos());
        assertEquals(1, result.getImputacionesProyectos().size());

        IaImputacionesProyectosDTO dto = result.getImputacionesProyectos().get(0);
        assertEquals(100, dto.getIdImputacionProyecto());
        assertEquals(actividad, dto.getActividad());
        assertEquals(proyecto, dto.getProyecto());
        assertNotNull(dto.getHoras());
        assertEquals(7, dto.getHoras().size());
    }

    @Test
    void getIAPorSemana_whenEmployeeDoesNotExist_throwsRuntimeException() throws IntranetException {
        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");
        Integer idCiaEmpleado = 1;

        when(periodoImputacionesRepository.getImputationPeriodBetweenDateRangeByIdCiaEmpleado(
                idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(Collections.emptyList());

        when(imputacionesProyectosRepository.getImputedProjectsByIdsPeriodosImputaciones(Collections.emptyList()))
                .thenReturn(Collections.emptyList());

        when(calendarioService.getCalendarsByEmployeeAndDates(idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(Collections.emptyList());

        when(empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                service.getIAPorSemana(fechaInicio, fechaFin, idCiaEmpleado));
    }

    @Test
    void getIAVacacionesPorSemana_whenRepositoryReturnsNull_returnsNull() {
        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");
        Integer idCiaEmpleado = 1;

        when(periodoImputacionesRepository.getImputationPeriodHolidayOnDateRangeByIdCiaEmpleado(
                idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(null);

        List<IAPorSemanaDTO> result = service.getIAVacacionesPorSemana(fechaInicio, fechaFin, idCiaEmpleado);

        assertNull(result);
    }

    @Test
    void getIAVacacionesPorSemana_whenValidData_returnsVacationDtos() {
        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");
        Integer idCiaEmpleado = 1;

        CtEstadosImputaciones estado = new CtEstadosImputaciones();
        estado.setNombre("CERRADA");

        CtTiposActividad actividad = new CtTiposActividad();
        actividad.setIdTipoActividad(1);
        actividad.setNombre("Vacaciones");

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdPeriodoImputacion(10);
        periodo.setEstadoImputacion(estado);

        IaImputacionesProyectos imputacionProyecto = new IaImputacionesProyectos();
        imputacionProyecto.setIdImputacionProyecto(100);
        imputacionProyecto.setIdProyecto(200);
        imputacionProyecto.setTipoActividad(actividad);
        imputacionProyecto.setEstadoImputacion(estado);

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(200);
        proyecto.setNombre("Proyecto vacaciones");

        when(periodoImputacionesRepository.getImputationPeriodHolidayOnDateRangeByIdCiaEmpleado(
                idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(List.of(periodo));

        when(imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(10))
                .thenReturn(List.of(imputacionProyecto));

        when(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyecto(100))
                .thenReturn(new ArrayList<>(List.of(8f, 8f)));

        when(imputacionesHorasRepository.obtenerFechasIaImputacionesHorasByIdImputacionProyecto(
                fechaInicio, fechaFin, 1, idCiaEmpleado, 100))
                .thenReturn(List.of("14/04/2026", "15/04/2026"));

        when(proyectoRepository.findByIDProyecto(200))
                .thenReturn(proyecto);

        List<IAPorSemanaDTO> result = service.getIAVacacionesPorSemana(fechaInicio, fechaFin, idCiaEmpleado);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(10, result.get(0).getIdPeriodoImputacion());
        assertEquals(estado, result.get(0).getEstadoImputacion());
        assertNotNull(result.get(0).getImputacionesProyectos());
        assertEquals(1, result.get(0).getImputacionesProyectos().size());
        assertEquals(7, result.get(0).getImputacionesProyectos().get(0).getHoras().size());
    }

    @Test
    void getIAPermisosPorSemana_whenRepositoryReturnsNull_returnsNull() {
        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");
        Integer idCiaEmpleado = 1;

        when(periodoImputacionesRepository.getImputationPeriodPermitOnDateRangeByIdCiaEmpleado(
                idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(null);

        List<IAPorSemanaDTO> result = service.getIAPermisosPorSemana(fechaInicio, fechaFin, idCiaEmpleado);

        assertNull(result);
    }

    @Test
    void getIAPermisosPorSemana_whenValidData_returnsPermitDtos() {
        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");
        Integer idCiaEmpleado = 1;

        CtEstadosImputaciones estado = new CtEstadosImputaciones();
        estado.setNombre("ABIERTA");

        CtTiposActividad actividad = new CtTiposActividad();
        actividad.setIdTipoActividad(5);
        actividad.setNombre("Permiso");

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdPeriodoImputacion(20);
        periodo.setEstadoImputacion(estado);

        IaImputacionesProyectos imputacionProyecto = new IaImputacionesProyectos();
        imputacionProyecto.setIdImputacionProyecto(300);
        imputacionProyecto.setIdProyecto(400);
        imputacionProyecto.setTipoActividad(actividad);
        imputacionProyecto.setEstadoImputacion(estado);

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(400);
        proyecto.setNombre("Proyecto permiso");

        when(periodoImputacionesRepository.getImputationPeriodPermitOnDateRangeByIdCiaEmpleado(
                idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(List.of(periodo));

        when(imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(20))
                .thenReturn(List.of(imputacionProyecto));

        when(proyectoRepository.findByIDProyecto(400))
                .thenReturn(proyecto);

        when(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyecto(300))
                .thenReturn(new ArrayList<>(List.of(4f, 0f, 4f)));

        List<IAPorSemanaDTO> result = service.getIAPermisosPorSemana(fechaInicio, fechaFin, idCiaEmpleado);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(20, result.get(0).getIdPeriodoImputacion());
        assertEquals(estado, result.get(0).getEstadoImputacion());
        assertNotNull(result.get(0).getImputacionesProyectos());
        assertEquals(1, result.get(0).getImputacionesProyectos().size());

        IaImputacionesProyectosDTO dto = result.get(0).getImputacionesProyectos().get(0);
        assertEquals(300, dto.getIdImputacionProyecto());
        assertEquals(actividad, dto.getActividad());
        assertEquals(proyecto, dto.getProyecto());
        assertEquals(List.of(4f, 0f, 4f), dto.getHoras());
    }

    @Test
    void getIARechazada_whenPeriodoIsNull_returnsNull() {
        Integer idCiaEmpleado = 1;
        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(null);

        IAPorSemanaDTO result = service.getIARechazada(idCiaEmpleado, fechaInicio, fechaFin);

        assertNull(result);
    }

    @Test
    void getIARechazada_whenRejectedIAsIsEmpty_returnsNull() {
        Integer idCiaEmpleado = 1;
        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");

        CtEstadosImputaciones estado = new CtEstadosImputaciones();
        estado.setIdEstadoImputacion(3);
        estado.setNombre("RECHAZADA");

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdPeriodoImputacion(10);
        periodo.setEstadoImputacion(estado);

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(periodo);

        when(imputacionesProyectosRepository.getRejectedIAs(10))
                .thenReturn(List.of());

        IAPorSemanaDTO result = service.getIARechazada(idCiaEmpleado, fechaInicio, fechaFin);

        assertNull(result);
    }

    @Test
    void getIARechazada_whenValidData_returnsDto() {
        Integer idCiaEmpleado = 1;
        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");

        CtEstadosImputaciones estado = new CtEstadosImputaciones();
        estado.setIdEstadoImputacion(3);
        estado.setNombre("RECHAZADA");

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdPeriodoImputacion(10);
        periodo.setEstadoImputacion(estado);

        CtTiposActividad actividad = new CtTiposActividad();
        actividad.setIdTipoActividad(5);
        actividad.setNombre("Actividad test");

        IaImputacionesProyectos imputacionProyecto = new IaImputacionesProyectos();
        imputacionProyecto.setIdImputacionProyecto(100);
        imputacionProyecto.setIdProyecto(200);
        imputacionProyecto.setTipoActividad(actividad);
        imputacionProyecto.setEstadoImputacion(estado);

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(200);
        proyecto.setNombre("Proyecto rechazado");

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                idCiaEmpleado, fechaInicio, fechaFin))
                .thenReturn(periodo);

        when(imputacionesProyectosRepository.getRejectedIAs(10))
                .thenReturn(List.of(imputacionProyecto));

        when(imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(10))
                .thenReturn(List.of(imputacionProyecto));

        when(proyectoRepository.findByIdNoRecursive(200))
                .thenReturn(proyecto);

        when(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyecto(100))
                .thenReturn(new ArrayList<>(List.of(8f, 8f)));

        when(imputacionesHorasRepository.obtenerFechasIaImputacionesHorasByIdImputacionProyecto(
                fechaInicio, fechaFin, 5, idCiaEmpleado, 100))
                .thenReturn(List.of("14/04/2026", "15/04/2026"));

        IAPorSemanaDTO result = service.getIARechazada(idCiaEmpleado, fechaInicio, fechaFin);

        assertNotNull(result);
        assertEquals(10, result.getIdPeriodoImputacion());
        assertEquals(estado, result.getEstadoImputacion());
        assertNotNull(result.getImputacionesProyectos());
        assertEquals(1, result.getImputacionesProyectos().size());

        IaImputacionesProyectosDTO dto = result.getImputacionesProyectos().get(0);
        assertEquals(100, dto.getIdImputacionProyecto());
        assertEquals(actividad, dto.getActividad());
        assertEquals(estado, dto.getEstadoImputacion());
        assertEquals(proyecto, dto.getProyecto());
        assertNotNull(dto.getHoras());
        assertEquals(7, dto.getHoras().size());
    }

    @Test
    void validateImputacionActividadDTO_whenControlVista1AndDifferentUser_throwsException() {
        ImputacionActividadDTO dto = buildImputacionActividadDTO(
                99,
                1,
                Date.valueOf("2026-04-13"),
                Date.valueOf("2026-04-19"),
                List.of()
        );

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserUidCia).thenReturn(1);
            mocked.when(SecurityUtils::getCurrentUserLogin).thenReturn("usuario.test");

            assertThrows(IntranetException.class, () ->
                    service.validateImputacionActividadDTO(dto, 1));
        }
    }

    @Test
    void validateImputacionActividadDTO_whenControlVista1AndDatesAreNotMondayToSunday_throwsException() {
        ImputacionActividadDTO dto = buildImputacionActividadDTO(
                1,
                1,
                Date.valueOf("2026-04-14"), // martes
                Date.valueOf("2026-04-19"), // domingo
                List.of()
        );

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserUidCia).thenReturn(1);
            mocked.when(SecurityUtils::getCurrentUserLogin).thenReturn("usuario.test");

            assertThrows(IntranetException.class, () ->
                    service.validateImputacionActividadDTO(dto, 1));
        }
    }

    @Test
    void validateImputacionActividadDTO_whenControlVista2AndDatesAreNotSameWeek_throwsException() {
        ImputacionActividadDTO dto = buildImputacionActividadDTO(
                1,
                1,
                Date.valueOf("2026-04-13"), // lunes
                Date.valueOf("2026-04-20"), // lunes siguiente
                List.of()
        );

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserLogin).thenReturn("usuario.test");

            assertThrows(IntranetException.class, () ->
                    service.validateImputacionActividadDTO(dto, 2));
        }
    }

    @Test
    void validateImputacionActividadDTO_whenProjectFinishedAndHoursAfterLimit_throwsException() {
        ImputacionDTO imputacion = buildImputacionDTO(
                10,
                2,
                1,
                null,
                new ArrayList<>(List.of(0f, 0f, 8f, 0f, 0f, 0f, 0f))
        );

        ImputacionActividadDTO dto = buildImputacionActividadDTO(
                1,
                1,
                Date.valueOf("2026-04-13"),
                Date.valueOf("2026-04-19"),
                List.of(imputacion)
        );

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);
        proyecto.setFechaGarantia(Date.valueOf("2026-04-14")); // martes

        when(proyectoRepository.findProyectoById(10)).thenReturn(proyecto);

        assertThrows(IntranetException.class, () ->
                service.validateImputacionActividadDTO(dto, 0));
    }

    @Test
    void validateImputacionActividadDTO_whenMainStateDoesNotExist_throwsException() {
        ImputacionDTO imputacion = buildImputacionDTO(
                10,
                2,
                1,
                null,
                new ArrayList<>(List.of(8f, 0f, 0f, 0f, 0f, 0f, 0f))
        );

        ImputacionActividadDTO dto = buildImputacionActividadDTO(
                1,
                99,
                Date.valueOf("2026-04-13"),
                Date.valueOf("2026-04-19"),
                List.of(imputacion)
        );

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);
        proyecto.setFechaFin(Date.valueOf("2026-12-31"));

        when(proyectoRepository.findProyectoById(10)).thenReturn(proyecto);
        when(ctEstadosImputacionesRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(IntranetException.class, () ->
                service.validateImputacionActividadDTO(dto, 0));
    }
    @Test
    void validateImputacionActividadDTO_whenProjectDoesNotExist_throwsException() {
        ImputacionDTO imputacion = buildImputacionDTO(
                10,
                2,
                1,
                null,
                new ArrayList<>(List.of(8f, 0f, 0f, 0f, 0f, 0f, 0f))
        );

        ImputacionActividadDTO dto = buildImputacionActividadDTO(
                1,
                1,
                Date.valueOf("2026-04-13"),
                Date.valueOf("2026-04-19"),
                List.of(imputacion)
        );

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);
        proyecto.setFechaFin(Date.valueOf("2026-12-31"));

        when(proyectoRepository.findProyectoById(10)).thenReturn(proyecto);
        when(ctEstadosImputacionesRepository.findById(1))
                .thenReturn(Optional.of(new CtEstadosImputaciones()));
        when(proyectoRepository.findById(10)).thenReturn(Optional.empty());

        assertThrows(IntranetException.class, () ->
                service.validateImputacionActividadDTO(dto, 0));
    }

    @Test
    void validateImputacionActividadDTO_whenActivityTypeDoesNotExist_throwsException() {
        ImputacionDTO imputacion = buildImputacionDTO(
                10,
                2,
                1,
                null,
                new ArrayList<>(List.of(8f, 0f, 0f, 0f, 0f, 0f, 0f))
        );

        ImputacionActividadDTO dto = buildImputacionActividadDTO(
                1,
                1,
                Date.valueOf("2026-04-13"),
                Date.valueOf("2026-04-19"),
                List.of(imputacion)
        );

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);
        proyecto.setFechaFin(Date.valueOf("2026-12-31"));

        when(proyectoRepository.findProyectoById(10)).thenReturn(proyecto);
        when(ctEstadosImputacionesRepository.findById(1))
                .thenReturn(Optional.of(new CtEstadosImputaciones()));
        when(proyectoRepository.findById(10)).thenReturn(Optional.of(proyecto));
        when(tiposActividadRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(IntranetException.class, () ->
                service.validateImputacionActividadDTO(dto, 0));
    }

    @Test
    void validateImputacionActividadDTO_whenImputacionStateDoesNotExist_throwsException() {
        ImputacionDTO imputacion = buildImputacionDTO(
                10,
                2,
                7,
                null,
                new ArrayList<>(List.of(8f, 0f, 0f, 0f, 0f, 0f, 0f))
        );

        ImputacionActividadDTO dto = buildImputacionActividadDTO(
                1,
                1,
                Date.valueOf("2026-04-13"),
                Date.valueOf("2026-04-19"),
                List.of(imputacion)
        );

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);
        proyecto.setFechaFin(Date.valueOf("2026-12-31"));

        when(proyectoRepository.findProyectoById(10)).thenReturn(proyecto);
        when(ctEstadosImputacionesRepository.findById(1))
                .thenReturn(Optional.of(new CtEstadosImputaciones()));
        when(proyectoRepository.findById(10)).thenReturn(Optional.of(proyecto));
        when(tiposActividadRepository.findById(2))
                .thenReturn(Optional.of(new CtTiposActividad()));
        when(ctEstadosImputacionesRepository.findById(7))
                .thenReturn(Optional.empty());

        assertThrows(IntranetException.class, () ->
                service.validateImputacionActividadDTO(dto, 0));
    }

    @Test
    void validateImputacionActividadDTO_whenHourIsNegative_throwsException() {
        ImputacionDTO imputacion = buildImputacionDTO(
                10,
                2,
                1,
                null,
                new ArrayList<>(List.of(-1f, 0f, 0f, 0f, 0f, 0f, 0f))
        );

        ImputacionActividadDTO dto = buildImputacionActividadDTO(
                1,
                1,
                Date.valueOf("2026-04-13"),
                Date.valueOf("2026-04-19"),
                List.of(imputacion)
        );

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);
        proyecto.setFechaFin(Date.valueOf("2026-12-31"));

        when(proyectoRepository.findProyectoById(10)).thenReturn(proyecto);
        when(ctEstadosImputacionesRepository.findById(1))
                .thenReturn(Optional.of(new CtEstadosImputaciones()));
        when(proyectoRepository.findById(10)).thenReturn(Optional.of(proyecto));
        when(tiposActividadRepository.findById(2))
                .thenReturn(Optional.of(new CtTiposActividad()));

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserLogin).thenReturn("usuario.test");

            assertThrows(IntranetException.class, () ->
                    service.validateImputacionActividadDTO(dto, 0));
        }
    }


    @Test
    void saveIA_whenNoPeriodoAndNoExistingProjectImputation_insertsEverything() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");

        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setIdProyecto(10);
        imputacion.setIdTipoActividad(2);
        imputacion.setIdEstado(1);
        imputacion.setHoras(new ArrayList<>(List.of(8f, 8f, 0f, 0f, 0f, 0f, 0f)));

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setIdEstado(1);
        dto.setFechaInicio(fechaInicio);
        dto.setFechaFin(fechaFin);
        dto.setImputaciones(new ArrayList<>(List.of(imputacion)));

        IaPeriodoImputaciones periodoGuardado = new IaPeriodoImputaciones();
        periodoGuardado.setIdPeriodoImputacion(100);
        periodoGuardado.setIdEstadoImputacion(IasConstants.COMPLETADA);

        IaImputacionesProyectos imputacionProyectoGuardada = new IaImputacionesProyectos();
        imputacionProyectoGuardada.setIdImputacionProyecto(200);

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);

        doNothing().when(spyService).validateImputacionActividadDTO(any(), anyInt());

        doReturn(periodoGuardado).when(spyService).calculoHoras(any(), any(), anyInt());

        doReturn(IasConstants.COMPLETADA)
                .when(spyService).autovalidarIASiEmpleadoEsRToValidador(any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(1, fechaInicio, fechaFin))
                .thenReturn(null);

        when(periodoImputacionesRepository.save(any(IaPeriodoImputaciones.class)))
                .thenReturn(periodoGuardado);

        when(periodoImputacionesRepository.getIdPeriodoImputacionByIdCiaEmpleado(fechaInicio, fechaFin, 1))
                .thenReturn(List.of(100));

        when(imputacionesProyectosRepository.getImputedProjectsByIdsPeriodoImputaciones(List.of(100)))
                .thenReturn(Collections.emptyList());

        when(proyectoRepository.getProyectoById(10)).thenReturn(proyecto);

        when(imputacionesProyectosRepository.save(any(IaImputacionesProyectos.class)))
                .thenReturn(imputacionProyectoGuardada);

        when(imputacionesProyectosRepository.deleteImputaciones(anyList(), eq(100)))
                .thenReturn(0);

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserUidCia).thenReturn(1);

            Boolean result = spyService.saveIA(dto, 0);

            assertTrue(result);
        }

        verify(periodoImputacionesRepository, atLeastOnce()).save(any(IaPeriodoImputaciones.class));
        verify(imputacionesProyectosRepository).save(any(IaImputacionesProyectos.class));
        verify(imputacionesHorasRepository, times(2)).save(any(IaImputacionesHoras.class));
    }


    @Test
    void saveIA_whenControlVista2_setsPeriodoAsValidada() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");

        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setIdProyecto(10);
        imputacion.setIdTipoActividad(3);
        imputacion.setIdEstado(1);
        imputacion.setHoras(new ArrayList<>(List.of(8f, 0f, 0f, 0f, 0f, 0f, 0f)));

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setIdEstado(1);
        dto.setFechaInicio(fechaInicio);
        dto.setFechaFin(fechaFin);
        dto.setImputaciones(new ArrayList<>(List.of(imputacion)));

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdPeriodoImputacion(100);
        periodo.setIdEstadoImputacion(IasConstants.COMPLETADA);

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);

        IaImputacionesProyectos imputacionProyectoGuardada = new IaImputacionesProyectos();
        imputacionProyectoGuardada.setIdImputacionProyecto(200);

        doNothing().when(spyService).validateImputacionActividadDTO(any(), anyInt());
        doReturn(IasConstants.COMPLETADA)
                .when(spyService).autovalidarIASiEmpleadoEsRToValidador(any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(1, fechaInicio, fechaFin))
                .thenReturn(periodo);

        when(periodoImputacionesRepository.save(any(IaPeriodoImputaciones.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        when(periodoImputacionesRepository.getIdPeriodoImputacionByIdCiaEmpleado(fechaInicio, fechaFin, 1))
                .thenReturn(List.of(100));

        when(imputacionesProyectosRepository.getImputedProjectsByIdsPeriodoImputaciones(List.of(100)))
                .thenReturn(Collections.emptyList());

        when(proyectoRepository.getProyectoById(10)).thenReturn(proyecto);

        when(imputacionesProyectosRepository.save(any(IaImputacionesProyectos.class)))
                .thenReturn(imputacionProyectoGuardada);

        when(imputacionesProyectosRepository.deleteImputaciones(anyList(), eq(100)))
                .thenReturn(0);

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserUidCia).thenReturn(1);

            Boolean result = spyService.saveIA(dto, 2);

            assertTrue(result);
        }

        verify(periodoImputacionesRepository, atLeastOnce()).save(argThat(p ->
                p.getIdEstadoImputacion().equals(IasConstants.VALIDADA)));
    }

    @Test
    void saveIA_whenPeriodoIsRechazada_changesToModificada() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        Date fechaInicio = Date.valueOf("2026-04-13");
        Date fechaFin = Date.valueOf("2026-04-19");

        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setIdProyecto(10);
        imputacion.setIdTipoActividad(3);
        imputacion.setIdEstado(1);
        imputacion.setHoras(new ArrayList<>(List.of(8f, 0f, 0f, 0f, 0f, 0f, 0f)));

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setIdEstado(1);
        dto.setFechaInicio(fechaInicio);
        dto.setFechaFin(fechaFin);
        dto.setImputaciones(new ArrayList<>(List.of(imputacion)));

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdPeriodoImputacion(100);
        periodo.setIdEstadoImputacion(IasConstants.RECHAZADA);

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);

        IaImputacionesProyectos imputacionProyectoGuardada = new IaImputacionesProyectos();
        imputacionProyectoGuardada.setIdImputacionProyecto(200);

        doNothing().when(spyService).validateImputacionActividadDTO(any(), anyInt());
        doReturn(IasConstants.COMPLETADA)
                .when(spyService).autovalidarIASiEmpleadoEsRToValidador(any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(1, fechaInicio, fechaFin))
                .thenReturn(periodo);

        when(periodoImputacionesRepository.getIdPeriodoImputacionByIdCiaEmpleado(fechaInicio, fechaFin, 1))
                .thenReturn(List.of(100));

        when(imputacionesProyectosRepository.getImputedProjectsByIdsPeriodoImputaciones(List.of(100)))
                .thenReturn(Collections.emptyList());

        when(proyectoRepository.getProyectoById(10)).thenReturn(proyecto);

        when(imputacionesProyectosRepository.save(any(IaImputacionesProyectos.class)))
                .thenReturn(imputacionProyectoGuardada);

        when(imputacionesProyectosRepository.deleteImputaciones(anyList(), eq(100)))
                .thenReturn(0);

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserUidCia).thenReturn(1);

            Boolean result = spyService.saveIA(dto, 0);

            assertTrue(result);
        }

        assertEquals(IasConstants.MODIFICADA, periodo.getIdEstadoImputacion());
        assertNotNull(periodo.getEstadoImputacion());
    }

    @Test
    void volcadoDatosIA_copiesExpectedFields() {
        ImputacionDTO original = new ImputacionDTO();
        original.setIdProyecto(10);
        original.setIdTipoActividad(2);
        original.setIdEstado(1);

        List<Float> horas = new ArrayList<>(List.of(8f, 4f, 0f));
        List<Integer> posHorasImputadas = new ArrayList<>(List.of(1, 1, 0, 0, 0, 0, 0));

        ImputacionDTO result = service.volcadoDatosIA(original, horas, posHorasImputadas);

        assertNotNull(result);
        assertEquals(10, result.getIdProyecto());
        assertEquals(2, result.getIdTipoActividad());
        assertEquals(1, result.getIdEstado());
        assertEquals(horas, result.getHoras());
        assertEquals(posHorasImputadas, result.getPosHorasImputadas());
    }

    @Test
    void calculoHoras_whenHoursAreLessThanWeekly_setsPendiente() throws IntranetException {
        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setHoras(new ArrayList<>(List.of(8f, 8f, 8f, 8f, 0f, 0f))); // 32

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setImputaciones(List.of(imputacion));

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);
        empleado.setHorasSemanales(BigDecimal.valueOf(40));

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setFechaInicio(Date.valueOf("2026-04-13"));
        periodo.setFechaFin(Date.valueOf("2026-04-19"));

        when(empleadosRepository.findByIdCiaEmpleado(1)).thenReturn(Optional.of(empleado));
        when(calendarioService.getCalendarsByEmployeeAndDates(
                1, periodo.getFechaInicio(), periodo.getFechaFin()))
                .thenReturn(Collections.emptyList());

        IaPeriodoImputaciones result = service.calculoHoras(dto, periodo, 0);

        assertNotNull(result.getEstadoImputacion());
        assertEquals(IasConstants.IA_PENDIENTE, result.getIdEstadoImputacion());
    }

    @Test
    void calculoHoras_whenHoursCompleteAndControlVista1_setsModificada() throws IntranetException {
        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setHoras(new ArrayList<>(List.of(8f, 8f, 8f, 8f, 8f))); // 40

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setImputaciones(List.of(imputacion));

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);
        empleado.setHorasSemanales(BigDecimal.valueOf(40));

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setFechaInicio(Date.valueOf("2026-04-13"));
        periodo.setFechaFin(Date.valueOf("2026-04-19"));

        when(empleadosRepository.findByIdCiaEmpleado(1)).thenReturn(Optional.of(empleado));
        when(calendarioService.getCalendarsByEmployeeAndDates(
                1, periodo.getFechaInicio(), periodo.getFechaFin()))
                .thenReturn(Collections.emptyList());

        IaPeriodoImputaciones result = service.calculoHoras(dto, periodo, 1);

        assertNotNull(result.getEstadoImputacion());
        assertEquals(IasConstants.MODIFICADA, result.getIdEstadoImputacion());
    }

    @Test
    void calculoHoras_whenHoursCompleteAndControlVista0_setsCompletada() throws IntranetException {
        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setHoras(new ArrayList<>(List.of(8f, 8f, 8f, 8f, 8f))); // 40

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setImputaciones(List.of(imputacion));

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);
        empleado.setHorasSemanales(BigDecimal.valueOf(40));

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setFechaInicio(Date.valueOf("2026-04-13"));
        periodo.setFechaFin(Date.valueOf("2026-04-19"));

        when(empleadosRepository.findByIdCiaEmpleado(1)).thenReturn(Optional.of(empleado));
        when(calendarioService.getCalendarsByEmployeeAndDates(
                1, periodo.getFechaInicio(), periodo.getFechaFin()))
                .thenReturn(Collections.emptyList());

        IaPeriodoImputaciones result = service.calculoHoras(dto, periodo, 0);

        assertNotNull(result.getEstadoImputacion());
        assertEquals(IasConstants.COMPLETADA, result.getIdEstadoImputacion());
    }

    @Test
    void calculoHoras_whenEmployeeWeeklyHoursIsNull_uses40ByDefault() throws IntranetException {
        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setHoras(new ArrayList<>(List.of(8f, 8f, 8f, 8f, 8f))); // 40

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setImputaciones(List.of(imputacion));

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);
        empleado.setHorasSemanales(null);

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setFechaInicio(Date.valueOf("2026-04-13"));
        periodo.setFechaFin(Date.valueOf("2026-04-19"));

        when(empleadosRepository.findByIdCiaEmpleado(1)).thenReturn(Optional.of(empleado));
        when(calendarioService.getCalendarsByEmployeeAndDates(
                1, periodo.getFechaInicio(), periodo.getFechaFin()))
                .thenReturn(Collections.emptyList());

        IaPeriodoImputaciones result = service.calculoHoras(dto, periodo, 0);

        assertNotNull(result.getEstadoImputacion());
        assertEquals(IasConstants.COMPLETADA, result.getIdEstadoImputacion());
    }

    @Test
    void calculoHoras_whenSpecialWorkdayExists_reducesRequiredWeeklyHours() throws IntranetException {
        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setHoras(new ArrayList<>(List.of(8f, 8f, 8f, 8f, 7.5f))); // 39.5

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setImputaciones(List.of(imputacion));

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);
        empleado.setHorasSemanales(BigDecimal.valueOf(40));

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setFechaInicio(Date.valueOf("2026-04-13"));
        periodo.setFechaFin(Date.valueOf("2026-04-19"));

        CaCalendarios calendario = mock(CaCalendarios.class, RETURNS_DEEP_STUBS);
        when(calendario.getTipoJornada().getNombre()).thenReturn("Jornada Especial");

        when(empleadosRepository.findByIdCiaEmpleado(1)).thenReturn(Optional.of(empleado));
        when(calendarioService.getCalendarsByEmployeeAndDates(
                1, periodo.getFechaInicio(), periodo.getFechaFin()))
                .thenReturn(List.of(calendario));

        IaPeriodoImputaciones result = service.calculoHoras(dto, periodo, 0);

        assertNotNull(result.getEstadoImputacion());
        assertEquals(IasConstants.COMPLETADA, result.getIdEstadoImputacion());
    }

    @Test
    void autovalidarIASiEmpleadoEsRToValidador_whenUserIsRT_returnsValidada() {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);
        proyecto.setIdCiaRT(99);

        IaImputacionesProyectos imputacionProyecto = new IaImputacionesProyectos();
        imputacionProyecto.setIdCiaUsuarioAlta(99);
        imputacionProyecto.setIdPeriodoImputacion(100);

        when(validadoresRepository.findActiveValidadoresByIdProyecto(10))
                .thenReturn(Collections.emptyList());

        Integer result = service.autovalidarIASiEmpleadoEsRToValidador(proyecto, imputacionProyecto);

        assertEquals(IasConstants.VALIDADA, result);
        verify(periodoImputacionesRepository).validatePeriodoById(100, IasConstants.VALIDADA);
    }

    @Test
    void autovalidarIASiEmpleadoEsRToValidador_whenUserIsValidator_returnsValidada() {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);
        proyecto.setIdCiaRT(50);

        IaImputacionesProyectos imputacionProyecto = new IaImputacionesProyectos();
        imputacionProyecto.setIdCiaUsuarioAlta(99);
        imputacionProyecto.setIdPeriodoImputacion(100);

        EmEmpleados empleadoValidador = new EmEmpleados();
        empleadoValidador.setIdCiaEmpleado(99);

        PrValidadores validador = new PrValidadores();
        validador.setEmpleado(empleadoValidador);

        when(validadoresRepository.findActiveValidadoresByIdProyecto(10))
                .thenReturn(List.of(validador));

        Integer result = service.autovalidarIASiEmpleadoEsRToValidador(proyecto, imputacionProyecto);

        assertEquals(IasConstants.VALIDADA, result);
        verify(periodoImputacionesRepository).validatePeriodoById(100, IasConstants.VALIDADA);
    }

    @Test
    void autovalidarIASiEmpleadoEsRToValidador_whenUserIsNotRTNorValidator_returnsCompletada() {
        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);
        proyecto.setIdCiaRT(50);

        IaImputacionesProyectos imputacionProyecto = new IaImputacionesProyectos();
        imputacionProyecto.setIdCiaUsuarioAlta(99);
        imputacionProyecto.setIdPeriodoImputacion(100);

        EmEmpleados empleadoValidador = new EmEmpleados();
        empleadoValidador.setIdCiaEmpleado(77);

        PrValidadores validador = new PrValidadores();
        validador.setEmpleado(empleadoValidador);

        when(validadoresRepository.findActiveValidadoresByIdProyecto(10))
                .thenReturn(List.of(validador));

        Integer result = service.autovalidarIASiEmpleadoEsRToValidador(proyecto, imputacionProyecto);

        assertEquals(IasConstants.COMPLETADA, result);
        verify(periodoImputacionesRepository, never()).validatePeriodoById(anyInt(), anyInt());
    }


    @Test
    void enviarCorreoRTyManager_whenModifiedAndProjectZero_sendsEmailToManager() throws Exception {
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        int diff = cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY;
        if (diff < 0) {
            diff = 7 + diff;
        }
        cal.add(Calendar.DAY_OF_MONTH, -diff);
        cal.add(Calendar.DAY_OF_MONTH, -7); // lunes de la semana anterior
        Date fechaInicio = new Date(cal.getTimeInMillis());

        cal.add(Calendar.DAY_OF_MONTH, 6);
        Date fechaFin = new Date(cal.getTimeInMillis());

        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setIdProyecto(0);
        imputacion.setIdEstado(es.futurespace.intranet.utils.constants.Constants.ESTADO_IA_MODIFICADA);

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setFechaInicio(fechaInicio);
        dto.setFechaFin(fechaFin);
        dto.setImputaciones(List.of(imputacion));

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);
        empleado.setIdCiaManager(2);

        EmEmpleados manager = new EmEmpleados();
        manager.setIdCiaEmpleado(2);
        manager.setNombre("Manager");
        manager.setPrimerApellido("Test");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(0);

        when(empleadosRepository.findByIdCiaEmpleado(1)).thenReturn(Optional.of(empleado));
        when(empleadosRepository.findByIdCiaEmpleado(2)).thenReturn(Optional.of(manager));
        when(proyectoRepository.findProyectoById(0)).thenReturn(proyecto);

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserLogin).thenReturn("usuario.test");

            service.enviarCorreoRTyManager(dto);
        }

        verify(emailService).emailAvisoManagerRtIARechazadaEditada(
                eq("usuario.test"),
                same(manager),
                same(proyecto),
                eq(fechaInicio.toString()),
                eq(fechaFin.toString())
        );
    }

    @Test
    void enviarCorreoRRHHyEmpleado_whenModified_sendsRejectedEmail() throws Exception {
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        int diff = cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY;
        if (diff < 0) {
            diff = 7 + diff;
        }
        cal.add(Calendar.DAY_OF_MONTH, -diff);
        cal.add(Calendar.DAY_OF_MONTH, -7); // semana anterior
        Date fechaInicio = new Date(cal.getTimeInMillis());

        cal.add(Calendar.DAY_OF_MONTH, 6);
        Date fechaFin = new Date(cal.getTimeInMillis());

        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setIdProyecto(10);
        imputacion.setIdEstado(es.futurespace.intranet.utils.constants.Constants.ESTADO_IA_MODIFICADA);

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setFechaInicio(fechaInicio);
        dto.setFechaFin(fechaFin);
        dto.setImputaciones(List.of(imputacion));

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);
        empleado.setEmail("empleado@futurespace.es");

        PrProyectos proyecto = new PrProyectos();
        proyecto.setIdProyecto(10);

        when(empleadosRepository.findByIdCiaEmpleado(1)).thenReturn(Optional.of(empleado));
        when(proyectoRepository.findProyectoById(10)).thenReturn(proyecto);

        service.enviarCorreoRRHHyEmpleado(dto);

        verify(emailService).emailAvisoRRHHRtIARechazadaEditada(
                eq("empleado"),
                same(proyecto),
                eq(fechaInicio.toString()),
                eq(fechaFin.toString()),
                same(empleado)
        );
    }

    @Test
    void saveIASemanaLargoPlazo_whenMainStateDoesNotExist_throwsException() {
        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setIdEstado(999);
        dto.setFechaInicio(Date.valueOf("2026-04-13"));
        dto.setFechaFin(Date.valueOf("2026-04-19"));
        dto.setImputaciones(Collections.emptyList());

        when(ctEstadosImputacionesRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(IntranetException.class, () ->
                service.saveIASemanaLargoPlazo(
                        dto,
                        Date.valueOf("2026-04-13"),
                        Date.valueOf("2026-05-31")
                ));
    }

    @Test
    void saveIASemanaLargoPlazo_whenHourIsGreaterThan24_throwsException() {
        ImputacionDTO imputacion = new ImputacionDTO();
        imputacion.setIdProyecto(10);
        imputacion.setIdTipoActividad(2);
        imputacion.setIdEstado(1);
        imputacion.setHoras(List.of(25f));

        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setIdEstado(1);
        dto.setFechaInicio(Date.valueOf("2026-04-13"));
        dto.setFechaFin(Date.valueOf("2026-04-19"));
        dto.setImputaciones(List.of(imputacion));

        when(ctEstadosImputacionesRepository.findById(1))
                .thenReturn(Optional.of(new CtEstadosImputaciones()));
        when(proyectoRepository.findById(10))
                .thenReturn(Optional.of(new PrProyectos()));
        when(tiposActividadRepository.findById(2))
                .thenReturn(Optional.of(new CtTiposActividad()));
        when(ctEstadosImputacionesRepository.findById(imputacion.getIdEstado()))
                .thenReturn(Optional.of(new CtEstadosImputaciones()));

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserLogin).thenReturn("usuario.test");

            assertThrows(IntranetException.class, () ->
                    service.saveIASemanaLargoPlazo(
                            dto,
                            Date.valueOf("2026-04-13"),
                            Date.valueOf("2026-05-31")
                    ));
        }
    }


    @Test
    void saveIASemanaLargoPlazo_whenNoExistingPeriodAndNoImputaciones_returnsTrue() throws Exception {
        ImputacionActividadDTO dto = new ImputacionActividadDTO();
        dto.setIdCiaEmpleado(1);
        dto.setIdEstado(1);
        dto.setFechaInicio(Date.valueOf("2026-04-13"));
        dto.setFechaFin(Date.valueOf("2026-04-19"));
        dto.setImputaciones(Collections.emptyList());

        IaPeriodoImputaciones periodoGuardado = new IaPeriodoImputaciones();
        periodoGuardado.setIdPeriodoImputacion(100);

        when(ctEstadosImputacionesRepository.findById(1))
                .thenReturn(Optional.of(new CtEstadosImputaciones()));
        when(calendarioService.getCalendarsByEmployeeAndDates(
                1, dto.getFechaInicio(), dto.getFechaFin()))
                .thenReturn(Collections.emptyList());
        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                1, dto.getFechaInicio(), dto.getFechaFin()))
                .thenReturn(null);
        when(periodoImputacionesRepository.save(any(IaPeriodoImputaciones.class)))
                .thenReturn(periodoGuardado);
        when(imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(100))
                .thenReturn(Collections.emptyList());
        when(imputacionesProyectosRepository.deleteImputaciones(anyList(), eq(100)))
                .thenReturn(0);

        try (MockedStatic<SecurityUtils> mocked = mockStatic(SecurityUtils.class)) {
            mocked.when(SecurityUtils::getCurrentUserUidCia).thenReturn(1);

            Boolean result = service.saveIASemanaLargoPlazo(
                    dto,
                    Date.valueOf("2026-04-13"),
                    Date.valueOf("2026-05-31")
            );

            assertTrue(result);
        }

        verify(periodoImputacionesRepository).save(any(IaPeriodoImputaciones.class));
        verify(imputacionesProyectosRepository).deleteImputaciones(anyList(), eq(100));
    }

    @Test
    void saveIALargoPlazo_whenStartDateIsMondayAndWeekContainsFirstDay_processesFirstWeek() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        ImputacionLargoPlazoDTO dto = new ImputacionLargoPlazoDTO();
        dto.setIdCiaEmpleado(1);
        dto.setFechaInicio(Date.valueOf("2026-06-01")); // lunes y primer día del mes
        dto.setFechaFin(Date.valueOf("2026-06-07"));    // domingo
        dto.setImputaciones(List.of(actividad));

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(anyInt(), any(Date.class), any(Date.class)))
                .thenReturn(null);

        Boolean result = spyService.saveIALargoPlazo(dto);

        assertTrue(result);
    }

    @Test
    void saveIALargoPlazo_whenEndDateIsNotSunday_processesLastWeekAsCompleted() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        ImputacionLargoPlazoDTO dto = new ImputacionLargoPlazoDTO();
        dto.setIdCiaEmpleado(1);
        dto.setFechaInicio(Date.valueOf("2026-06-01"));
        dto.setFechaFin(Date.valueOf("2026-06-25")); // no domingo
        dto.setImputaciones(List.of(actividad));

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(anyInt(), any(Date.class), any(Date.class)))
                .thenReturn(null);

        Boolean result = spyService.saveIALargoPlazo(dto);

        assertTrue(result);
    }

    @Test
    void saveIALargoPlazo_whenRangeHasIntermediateWeeks_callsSaveIASemanaLargoPlazo() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        ImputacionLargoPlazoDTO dto = new ImputacionLargoPlazoDTO();
        dto.setIdCiaEmpleado(1);
        dto.setFechaInicio(Date.valueOf("2026-04-01"));
        dto.setFechaFin(Date.valueOf("2026-04-30"));
        dto.setImputaciones(List.of(actividad));

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(anyInt(), any(Date.class), any(Date.class)))
                .thenReturn(null);

        Boolean result = spyService.saveIALargoPlazo(dto);

        assertTrue(result);
        verify(spyService, atLeastOnce()).saveIASemanaLargoPlazo(any(), any(), any());
    }

    @Test
    void saveIALargoPlazo_whenExistingPeriodAndExistingProjects_readsExistingImputations() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        ImputacionLargoPlazoDTO dto = new ImputacionLargoPlazoDTO();
        dto.setIdCiaEmpleado(1);
        dto.setFechaInicio(Date.valueOf("2026-06-01"));
        dto.setFechaFin(Date.valueOf("2026-06-21"));
        dto.setImputaciones(List.of(actividad));

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdPeriodoImputacion(100);

        IaImputacionesProyectos proyectoExistente = new IaImputacionesProyectos();
        proyectoExistente.setIdImputacionProyecto(200);
        proyectoExistente.setIdProyecto(99);
        proyectoExistente.setIdTipoActividad(8);

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(anyInt(), any(Date.class), any(Date.class)))
                .thenReturn(periodo);
        when(imputacionesProyectosRepository.getImputedProjectsByPeriodoImputacion(100))
                .thenReturn(List.of(proyectoExistente));
        when(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyectoAsc(200))
                .thenReturn(List.of(8f, 8f, 8f, 8f, 8f, 0f, 0f));

        Boolean result = spyService.saveIALargoPlazo(dto);

        assertTrue(result);
        verify(imputacionesProyectosRepository, atLeastOnce()).getImputedProjectsByPeriodoImputacion(100);
        verify(imputacionesHorasRepository, atLeastOnce()).obtenerNumeroHorasImputadasPorImputacionProyectoAsc(200);
    }

    @Test
    void saveIALargoPlazo_whenMultipleActivities_stillDelegatesWeeklySave() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad1 = new ActividadLargoPlazoDTO();
        actividad1.setIdProyecto(10);
        actividad1.setIdTipoActividad(2);

        ActividadLargoPlazoDTO actividad2 = new ActividadLargoPlazoDTO();
        actividad2.setIdProyecto(20);
        actividad2.setIdTipoActividad(3);

        ImputacionLargoPlazoDTO dto = new ImputacionLargoPlazoDTO();
        dto.setIdCiaEmpleado(1);
        dto.setFechaInicio(Date.valueOf("2026-04-01"));
        dto.setFechaFin(Date.valueOf("2026-04-30"));
        dto.setImputaciones(List.of(actividad1, actividad2));

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(anyInt(), any(Date.class), any(Date.class)))
                .thenReturn(null);

        Boolean result = spyService.saveIALargoPlazo(dto);

        assertTrue(result);
        verify(spyService, atLeastOnce()).saveIASemanaLargoPlazo(any(), any(), any());
    }


    @Test
    void setPeriodoImputacion_whenValidadaAndWeekContainsFirstDay_callsSaveIASemanaLargoPlazo() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        List<ActividadLargoPlazoDTO> imputaciones = List.of(actividad);

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(anyInt(), any(Date.class), any(Date.class)))
                .thenReturn(null);

        invokePrivateMethod(
                spyService,
                "setPeriodoImputacion",
                new Class<?>[]{int.class, LocalDate.class, int.class, Integer.class, List.class, int.class, Date.class},
                IasConstants.VALIDADA,
                LocalDate.of(2026, 6, 1), // lunes, día 1 del mes
                1,
                1,
                imputaciones,
                IasConstants.VALIDADA,
                Date.valueOf("2026-06-01")
        );

        verify(spyService).saveIASemanaLargoPlazo(any(ImputacionActividadDTO.class), eq(Date.valueOf("2026-06-01")), isNull());
    }

    @Test
    void setPeriodoImputacion_whenCompletado_callsSaveIASemanaLargoPlazoForLastWeek() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        List<ActividadLargoPlazoDTO> imputaciones = List.of(actividad);

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(anyInt(), any(Date.class), any(Date.class)))
                .thenReturn(null);

        invokePrivateMethod(
                spyService,
                "setPeriodoImputacion",
                new Class<?>[]{int.class, LocalDate.class, int.class, Integer.class, List.class, int.class, Date.class},
                IasConstants.COMPLETADA,
                LocalDate.of(2026, 6, 25),
                4,
                1,
                imputaciones,
                IasConstants.COMPLETADA,
                Date.valueOf("2026-06-25")
        );

        verify(spyService).saveIASemanaLargoPlazo(any(ImputacionActividadDTO.class), isNull(), eq(Date.valueOf("2026-06-25")));
    }

    @Test
    void setPeriodoImputacion_whenExistingPeriodAndProjects_readsExistingProjectHours() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        List<ActividadLargoPlazoDTO> imputaciones = List.of(actividad);

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdPeriodoImputacion(100);

        IaImputacionesProyectos proyectoExistente = new IaImputacionesProyectos();
        proyectoExistente.setIdImputacionProyecto(200);
        proyectoExistente.setIdProyecto(99);
        proyectoExistente.setIdTipoActividad(8);

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        when(periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(anyInt(), any(Date.class), any(Date.class)))
                .thenReturn(periodo);
        when(imputacionesProyectosRepository.getImputedProjectsByPeriodoImputacion(100))
                .thenReturn(List.of(proyectoExistente));
        when(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyectoAsc(200))
                .thenReturn(List.of(8f, 8f, 8f, 8f, 8f, 0f, 0f));

        invokePrivateMethod(
                spyService,
                "setPeriodoImputacion",
                new Class<?>[]{int.class, LocalDate.class, int.class, Integer.class, List.class, int.class, Date.class},
                IasConstants.VALIDADA,
                LocalDate.of(2026, 6, 1),
                1,
                1,
                imputaciones,
                IasConstants.VALIDADA,
                Date.valueOf("2026-06-01")
        );

        verify(imputacionesProyectosRepository).getImputedProjectsByPeriodoImputacion(100);
        verify(imputacionesHorasRepository).obtenerNumeroHorasImputadasPorImputacionProyectoAsc(200);
    }

    @Test
    void semanaIntermedia_callsSaveIASemanaLargoPlazo() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        List<ActividadLargoPlazoDTO> imputaciones = List.of(actividad);
        List<ImputacionDTO> primeraImputacionDTOList = new ArrayList<>();

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        invokePrivateMethod(
                spyService,
                "semanaIntermedia",
                new Class<?>[]{int.class, Integer.class, List.class, Date.class, Date.class, Date.class, Date.class, Date.class, Date.class, Date.class, List.class, Integer.class},
                IasConstants.VALIDADA,
                1,
                imputaciones,
                Date.valueOf("2026-04-01"),
                Date.valueOf("2026-04-13"),
                Date.valueOf("2026-04-14"),
                Date.valueOf("2026-04-15"),
                Date.valueOf("2026-04-16"),
                Date.valueOf("2026-04-17"),
                Date.valueOf("2026-04-19"),
                primeraImputacionDTOList,
                null
        );

        verify(spyService).saveIASemanaLargoPlazo(any(ImputacionActividadDTO.class), eq(Date.valueOf("2026-04-01")), isNull());
    }

    @Test
    void primeraSemana_whenFirstDayIsMonday_buildsWeekAndCallsSave() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        List<ActividadLargoPlazoDTO> imputaciones = List.of(actividad);
        List<ImputacionDTO> primeraImputacionDTOList = new ArrayList<>();

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        invokePrivateMethod(
                spyService,
                "primeraSemana",
                new Class<?>[]{int.class, Integer.class, List.class, Date.class, Date.class, Date.class, Date.class, Date.class, Date.class, Date.class, Date.class, List.class, Integer.class},
                IasConstants.VALIDADA,
                1,
                imputaciones,
                Date.valueOf("2026-06-01"),
                Date.valueOf("2026-06-01"),
                Date.valueOf("2026-06-02"),
                Date.valueOf("2026-06-03"),
                Date.valueOf("2026-06-04"),
                Date.valueOf("2026-06-05"),
                Date.valueOf("2026-06-06"),
                Date.valueOf("2026-06-07"),
                primeraImputacionDTOList,
                null
        );

        ArgumentCaptor<ImputacionActividadDTO> captor = ArgumentCaptor.forClass(ImputacionActividadDTO.class);

        verify(spyService).saveIASemanaLargoPlazo(captor.capture(), eq(Date.valueOf("2026-06-01")), isNull());

        ImputacionActividadDTO enviado = captor.getValue();
        assertNotNull(enviado);
        assertEquals(1, enviado.getIdCiaEmpleado());
        assertEquals(Date.valueOf("2026-06-01"), enviado.getFechaInicio());
        assertEquals(Date.valueOf("2026-06-07"), enviado.getFechaFin());
        assertEquals(1, enviado.getImputaciones().size());
        assertEquals(7, enviado.getImputaciones().get(0).getHoras().size());
    }

    @Test
    void primeraSemana_whenFirstDayIsSaturdayOrSunday_setsAllHoursToZero() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        List<ActividadLargoPlazoDTO> imputaciones = List.of(actividad);
        List<ImputacionDTO> primeraImputacionDTOList = new ArrayList<>();

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        invokePrivateMethod(
                spyService,
                "primeraSemana",
                new Class<?>[]{int.class, Integer.class, List.class, Date.class, Date.class, Date.class, Date.class, Date.class, Date.class, Date.class, Date.class, List.class, Integer.class},
                IasConstants.VALIDADA,
                1,
                imputaciones,
                Date.valueOf("2026-08-01"), // sábado
                Date.valueOf("2026-07-27"),
                Date.valueOf("2026-07-28"),
                Date.valueOf("2026-07-29"),
                Date.valueOf("2026-07-30"),
                Date.valueOf("2026-07-31"),
                Date.valueOf("2026-08-01"),
                Date.valueOf("2026-08-02"),
                primeraImputacionDTOList,
                null
        );

        ArgumentCaptor<ImputacionActividadDTO> captor = ArgumentCaptor.forClass(ImputacionActividadDTO.class);

        verify(spyService).saveIASemanaLargoPlazo(captor.capture(), eq(Date.valueOf("2026-08-01")), isNull());

        List<Float> horas = captor.getValue().getImputaciones().get(0).getHoras();
        assertEquals(List.of(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f), horas);
    }

    @Test
    void ultimaSemana_callsSaveIASemanaLargoPlazo() throws Exception {
        ImputacionesActividadServiceImpl spyService = Mockito.spy(service);

        ActividadLargoPlazoDTO actividad = new ActividadLargoPlazoDTO();
        actividad.setIdProyecto(10);
        actividad.setIdTipoActividad(2);

        List<ActividadLargoPlazoDTO> imputaciones = List.of(actividad);
        List<ImputacionDTO> ultimaImputacionDTOList = new ArrayList<>();

        doReturn(true).when(spyService).saveIASemanaLargoPlazo(any(), any(), any());

        spyService.ultimaSemana(
                IasConstants.COMPLETADA,
                1,
                imputaciones,
                Date.valueOf("2026-06-25"),
                Date.valueOf("2026-06-28"),
                Date.valueOf("2026-06-27"),
                Date.valueOf("2026-06-26"),
                Date.valueOf("2026-06-25"),
                Date.valueOf("2026-06-24"),
                Date.valueOf("2026-06-23"),
                Date.valueOf("2026-06-22"),
                ultimaImputacionDTOList,
                null
        );

        ArgumentCaptor<ImputacionActividadDTO> captor = ArgumentCaptor.forClass(ImputacionActividadDTO.class);

        verify(spyService).saveIASemanaLargoPlazo(captor.capture(), isNull(), eq(Date.valueOf("2026-06-25")));

        ImputacionActividadDTO enviado = captor.getValue();
        assertNotNull(enviado);
        assertEquals(Date.valueOf("2026-06-22"), enviado.getFechaInicio());
        assertEquals(Date.valueOf("2026-06-28"), enviado.getFechaFin());
        assertEquals(1, enviado.getImputaciones().size());
        assertEquals(7, enviado.getImputaciones().get(0).getHoras().size());
    }

    @Test
    void sobreescribirHoras_whenPeriodoIsNull_returnsTrue() throws Exception {
        ActividadLargoPlazoDTO imputacion = buildActividadLargoPlazoDTO(10, 2, 8f);

        Boolean result = (Boolean) invokePrivateMethod(
                service,
                "sobreescribirHoras",
                new Class<?>[]{Integer.class, Integer.class, ActividadLargoPlazoDTO.class, Date.class},
                1, null, imputacion, Date.valueOf("2026-04-13")
        );

        assertTrue(result);
    }

    @Test
    void sobreescribirHoras_whenSameEmployeeAndNonZeroHours_returnsFalse() throws Exception {
        ActividadLargoPlazoDTO imputacion = buildActividadLargoPlazoDTO(10, 2, 8f);
        Date dia = Date.valueOf("2026-04-13");

        when(imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(100, 10, 2))
                .thenReturn(200);
        when(imputacionesHorasRepository.obtenerTotalHorasImputadasPorImputacionProyectoFechaImputacion(dia, 200))
                .thenReturn(4.0f);
        when(imputacionesHorasRepository.obtenerEmpleadoQueHaImputado(dia, 200))
                .thenReturn(1);

        Boolean result = (Boolean) invokePrivateMethod(
                service,
                "sobreescribirHoras",
                new Class<?>[]{Integer.class, Integer.class, ActividadLargoPlazoDTO.class, Date.class},
                1, 100, imputacion, dia
        );

        assertFalse(result);
    }

    @Test
    void sobreescribirHoras_whenDifferentEmployee_returnsTrue() throws Exception {
        ActividadLargoPlazoDTO imputacion = buildActividadLargoPlazoDTO(10, 2, 8f);
        Date dia = Date.valueOf("2026-04-13");

        when(imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(100, 10, 2))
                .thenReturn(200);
        when(imputacionesHorasRepository.obtenerTotalHorasImputadasPorImputacionProyectoFechaImputacion(dia, 200))
                .thenReturn(4.0f);
        when(imputacionesHorasRepository.obtenerEmpleadoQueHaImputado(dia, 200))
                .thenReturn(99);

        Boolean result = (Boolean) invokePrivateMethod(
                service,
                "sobreescribirHoras",
                new Class<?>[]{Integer.class, Integer.class, ActividadLargoPlazoDTO.class, Date.class},
                1, 100, imputacion, dia
        );

        assertTrue(result);
    }

    @Test
    void sobreescribirHoras_whenSameEmployeeAndZeroHours_returnsTrue() throws Exception {
        ActividadLargoPlazoDTO imputacion = buildActividadLargoPlazoDTO(10, 2, 8f);
        Date dia = Date.valueOf("2026-04-13");

        when(imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(100, 10, 2))
                .thenReturn(200);
        when(imputacionesHorasRepository.obtenerTotalHorasImputadasPorImputacionProyectoFechaImputacion(dia, 200))
                .thenReturn(0.0f);
        when(imputacionesHorasRepository.obtenerEmpleadoQueHaImputado(dia, 200))
                .thenReturn(1);

        Boolean result = (Boolean) invokePrivateMethod(
                service,
                "sobreescribirHoras",
                new Class<?>[]{Integer.class, Integer.class, ActividadLargoPlazoDTO.class, Date.class},
                1, 100, imputacion, dia
        );

        assertTrue(result);
    }

    @Test
    void setHorasDiaSemana_whenSobrescribirIsTrue_returnsActivityHours() throws Exception {
        ActividadLargoPlazoDTO imputacion = buildActividadLargoPlazoDTO(10, 2, 7.5f);

        @SuppressWarnings("unchecked")
        Object pair = invokePrivateMethod(
                service,
                "setHorasDiaSemana",
                new Class<?>[]{Date.class, Integer.class, ActividadLargoPlazoDTO.class, boolean.class},
                Date.valueOf("2026-04-13"), 100, imputacion, true
        );

        java.lang.reflect.Method getFirst = pair.getClass().getMethod("getFirst");
        java.lang.reflect.Method getSecond = pair.getClass().getMethod("getSecond");

        assertEquals(true, getFirst.invoke(pair));
        assertEquals(7.5f, (Float) getSecond.invoke(pair));
    }

    @Test
    void setHorasDiaSemana_whenNotSobrescribirAndProjectExists_returnsStoredHours() throws Exception {
        ActividadLargoPlazoDTO imputacion = buildActividadLargoPlazoDTO(10, 2, 8f);
        Date dia = Date.valueOf("2026-04-13");

        when(imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(100, 10, 2))
                .thenReturn(200);
        when(imputacionesHorasRepository.obtenerTotalHorasImputadasPorImputacionProyectoFechaImputacion(dia, 200))
                .thenReturn(6.0f);

        Object pair = invokePrivateMethod(
                service,
                "setHorasDiaSemana",
                new Class<?>[]{Date.class, Integer.class, ActividadLargoPlazoDTO.class, boolean.class},
                dia, 100, imputacion, false
        );

        java.lang.reflect.Method getFirst = pair.getClass().getMethod("getFirst");
        java.lang.reflect.Method getSecond = pair.getClass().getMethod("getSecond");

        assertEquals(false, getFirst.invoke(pair));
        assertEquals(6.0f, (Float) getSecond.invoke(pair));
    }

    @Test
    void setHorasDiaSemana_whenStoredHoursAreNull_returnsZero() throws Exception {
        ActividadLargoPlazoDTO imputacion = buildActividadLargoPlazoDTO(10, 2, 8f);
        Date dia = Date.valueOf("2026-04-13");

        when(imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(100, 10, 2))
                .thenReturn(200);
        when(imputacionesHorasRepository.obtenerTotalHorasImputadasPorImputacionProyectoFechaImputacion(dia, 200))
                .thenReturn(null);

        Object pair = invokePrivateMethod(
                service,
                "setHorasDiaSemana",
                new Class<?>[]{Date.class, Integer.class, ActividadLargoPlazoDTO.class, boolean.class},
                dia, 100, imputacion, false
        );

        java.lang.reflect.Method getSecond = pair.getClass().getMethod("getSecond");
        assertEquals(0.0f, (Float) getSecond.invoke(pair));
    }
    @Test
    void setHorasDiaSemana_whenProjectDoesNotExist_returnsZero() throws Exception {
        ActividadLargoPlazoDTO imputacion = buildActividadLargoPlazoDTO(10, 2, 8f);
        Date dia = Date.valueOf("2026-04-13");

        when(imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(100, 10, 2))
                .thenReturn(null);

        Object pair = invokePrivateMethod(
                service,
                "setHorasDiaSemana",
                new Class<?>[]{Date.class, Integer.class, ActividadLargoPlazoDTO.class, boolean.class},
                dia, 100, imputacion, false
        );

        java.lang.reflect.Method getSecond = pair.getClass().getMethod("getSecond");
        assertEquals(0.0f, (Float) getSecond.invoke(pair));
    }

    @Test
    void getEstadosImputacionesEmpleados_whenNoPeriods_returnsEmptyList() {
        Date fechaInicio = Date.valueOf("2026-04-01");
        Date fechaFin = Date.valueOf("2026-05-01");

        when(periodoImputacionesRepository.getEstadosImputacionesAllEmpleados(
                eq(fechaInicio), eq(fechaFin), anyList()))
                .thenReturn(Collections.emptyList());

        List<ConsultaEstadoDTO> result =
                service.getEstadosImputacionesEmpleados(fechaInicio, fechaFin, 0, Collections.emptyList());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getEstadosImputacionesEmpleados_whenEstadoIsSpecific_usesEmployeeFilterRepository() {
        Date fechaInicio = Date.valueOf("2026-04-01");
        Date fechaFin = Date.valueOf("2026-05-01");

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);
        empleado.setNombre("Ana");
        empleado.setPrimerApellido("Pérez");
        empleado.setSegundoApellido("López");

        IaPeriodoImputaciones periodo = new IaPeriodoImputaciones();
        periodo.setIdCiaEmpleado(1);
        periodo.setEmpleado(empleado);
        periodo.setFechaInicio(Date.valueOf("2026-04-01"));
        periodo.setIdEstadoImputacion(4);

        when(periodoImputacionesRepository.getEstadosImputacionesEmpleados(
                eq(fechaInicio), eq(fechaFin), eq(List.of(4)), eq(List.of(1))))
                .thenReturn(List.of(periodo));

        List<ConsultaEstadoDTO> result =
                service.getEstadosImputacionesEmpleados(fechaInicio, fechaFin, 4, List.of(1));

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getIdCiaEmpleado());
    }

    @Test
    void getEstadosImputacionesEmpleados_whenEstadoIsZero_expandsAllStates() {
        Date fechaInicio = Date.valueOf("2026-04-01");
        Date fechaFin = Date.valueOf("2026-05-01");

        when(periodoImputacionesRepository.getEstadosImputacionesAllEmpleados(
                eq(fechaInicio), eq(fechaFin), eq(List.of(1, 2, 3, 4, 5, 6))))
                .thenReturn(Collections.emptyList());

        List<ConsultaEstadoDTO> result =
                service.getEstadosImputacionesEmpleados(fechaInicio, fechaFin, 0, Collections.emptyList());

        assertTrue(result.isEmpty());
    }

    @Test
    void calculateMonthsDifference_whenSameMonth_returnsZero() {
        Integer result = service.calculateMonthsDifference(
                Date.valueOf("2026-04-01"),
                Date.valueOf("2026-04-30")
        );

        assertEquals(0, result);
    }

    @Test
    void calculateMonthsDifference_whenDifferentMonths_returnsCorrectDifference() {
        Integer result = service.calculateMonthsDifference(
                Date.valueOf("2026-01-15"),
                Date.valueOf("2026-04-15")
        );

        assertEquals(3, result);
    }

    @Test
    void calcularMesesConsultar_whenRangeCoversSeveralMonths_returnsIntermediateMonths() {
        List<LocalDate> result = service.calcularMesesConsultar(
                Date.valueOf("2026-01-01"),
                Date.valueOf("2026-04-01")
        );

        assertEquals(List.of(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 3, 1)
        ), result);
    }

    @Test
    void calcularMesesConsultar_whenSameMonth_returnsOnlyStartMonth() {
        List<LocalDate> result = service.calcularMesesConsultar(
                Date.valueOf("2026-04-01"),
                Date.valueOf("2026-04-30")
        );

        assertEquals(List.of(LocalDate.of(2026, 4, 1)), result);
    }

    @Test
    void calculateMonthWorkWeeks_whenMonthStartsOnMonday_returnsExpectedWeeks() throws Exception {
        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) invokePrivateMethod(
                service,
                "calculateMonthWorkWeeks",
                new Class<?>[]{Date.class},
                Date.valueOf("2026-06-01") // junio 2026 empieza en lunes
        );

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("2026-06-01/2026-06-05", result.get(0));
    }

    @Test
    void calculateMonthWorkWeeks_whenMonthStartsOnSunday_skipsToMonday() throws Exception {
        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) invokePrivateMethod(
                service,
                "calculateMonthWorkWeeks",
                new Class<?>[]{Date.class},
                Date.valueOf("2026-02-01") // domingo
        );

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("2026-02-02/2026-02-06", result.get(0));
    }



    ////////////////////////////////////////////////////////////
    @Test
    void checkAndNotifyMissingIAs_noEmployees_doesNotSendEmail() {
        service.checkAndNotifyMissingIAs(Collections.emptyList(), Date.valueOf("2026-03-01"), Date.valueOf("2026-03-31"));

        Mockito.verifyNoInteractions(emailService);
        Mockito.verifyNoInteractions(calendarioService);
        Mockito.verifyNoInteractions(imputacionesHorasRepository);
    }

    @Test
    void checkAndNotifyMissingIAs_validEmployeeWithMissingHours_sendsEmail() throws MessagingException, IntranetException {
        Date fechaInicio = Date.valueOf("2026-03-02"); // lunes
        Date fechaFin = Date.valueOf("2026-03-02");

        EmEmpleados empleado = new EmEmpleados();
        empleado.setIdCiaEmpleado(1);
        empleado.setIdCiaManager(2);
        empleado.setEmail("empleado@futurespace.es");
        empleado.setHorasSemanales(BigDecimal.valueOf(40));

        EmEmpleados manager = new EmEmpleados();
        manager.setIdCiaEmpleado(2);
        manager.setEmail("manager@futurespace.es");

        CaCalendarios calendario = Mockito.mock(CaCalendarios.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(calendario.getFechaCalendario()).thenReturn(fechaInicio);

        // CLAVE: null => laborable
        Mockito.when(calendario.getIdTipoDia()).thenReturn(null);

        // 8 horas esperadas ese día
        Mockito.when(calendario.getTipoJornada().getHoras()).thenReturn(BigDecimal.valueOf(8));

        Mockito.when(calendarioService.getCalendarsByEmployeeAndDates(1, fechaInicio, fechaFin))
                .thenReturn(List.of(calendario));

        // No ha imputado nada ese día
        Mockito.when(imputacionesHorasRepository.sumHorasEmpleadoGroupByFecha(1, fechaInicio, fechaFin))
                .thenReturn(Collections.emptyList());

        Mockito.when(empleadosRepository.findByIdCiaEmpleado(2))
                .thenReturn(Optional.of(manager));

        service.checkAndNotifyMissingIAs(List.of(empleado), fechaInicio, fechaFin);

        Mockito.verify(emailService).cronAvisoImputacionesMesAnteriorPendientes(
                Mockito.eq(CRON_AVISO_IMPUTACION_FIN_MES),
                Mockito.same(empleado),
                Mockito.same(manager),
                Mockito.eq("2026-03-02"),
                Mockito.eq("2026-03-02"),
                Mockito.argThat(new ArgumentMatcher<List<IaSemanaIncompletaDTO>>() {
                    @Override
                    public boolean matches(List<IaSemanaIncompletaDTO> semanas) {
                        if (semanas == null || semanas.size() != 1) {
                            return false;
                        }

                        IaSemanaIncompletaDTO semana = semanas.get(0);
                        return LocalDate.of(2026, 3, 2).equals(semana.getFechaInicioSemana())
                               && LocalDate.of(2026, 3, 8).equals(semana.getFechaFinSemana())
                               && Math.abs(semana.getHorasEsperadas() - 8.0f) < 0.01f
                               && Math.abs(semana.getHorasImputadas() - 0.0f) < 0.01f
                               && Math.abs(semana.getHorasFaltantes() - 8.0f) < 0.01f;
                    }
                })
        );
    }
}