package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.iamigracion.EmImputacionesHoras;
import es.futurespace.intranet.entity.iamigracion.EmPeriodoImputaciones;
import es.futurespace.intranet.entity.iamigracion.EmProyectosImputados;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.excel.ConsultaEstadoExcelView;
import es.futurespace.intranet.excel.ConsultaIAsEstadoValidacionesExcelView;
import es.futurespace.intranet.excel.ConsultaIAsExcelView;
import es.futurespace.intranet.excel.InformesProductividadExcelView;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.CtEstadosImputacionesRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.ImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.TipoProyectoRepository;
import es.futurespace.intranet.repository.mantenimiento.TiposActividadRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.commons.lang3.time.StopWatch;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.servlet.http.HttpServletResponse;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.math.BigInteger;
import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.enums.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.constants.Constants.*;
import static es.futurespace.intranet.utils.constants.LogConstants.ERROR_LOG;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
public class ImputacionesActividadServiceImpl implements ImputacionesActividadService {

    private static final Logger log = LogManager.getLogger(ImputacionesActividadServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    /* Constantes de clase */
    private static final String CONTENIDO_LITERAL = "contenido";
    private static final String FECHA_INICIO = "fechaInicio";
    private static final String FECHA_FIN = "fechaFin";
    private static final String FORMATO_EXCEL = ".xlsx\"";
    private static final String CONTENT_DISPOSITION = "Content-Disposition";
    private static final String IDS_CIA_EMPLEADO = "idsCiaEmpleado";
    private static final String NOMBRE_EMPLEADO = "nombreEmpleado";
    private static final String ESTADO = "estado";
    private static final String ACTIVIDAD = "conActividad";
    private static final String MANAGER_NAMES = "managerNames";
    private static final String RT_NAMES = "rTNames";
    private static final String LISTA_RTS = "listaRts";
    private static final String LISTA_MANAGERS = "listaManagers";
    private static final String PENDIENTE = "Pendiente";
    private static final String VALIDADA = "Validada";
    private static final String LUNES = "MONDAY";
    private static final String MARTES = "TUESDAY";
    private static final String MIERCOLES = "WEDNESDAY";
    private static final String JUEVES = "THURSDAY";
    private static final String VIERNES = "FRIDAY";
    private static final String SABADO = "SATURDAY";
    private static final String DOMINGO = "SUNDAY";

    private static final String ADMINISTRACION = "administraciónRRHH";
    private static final String DIRECTOR = "director";
    private static final String RC = "responsableComercial";
    private static final String RT = "responsableTécnico";
    private static final String MANAGER = "mánager";
    private static final String VALIDADOR = "validador";

    private static final Integer MODIFICADA = 5;

    private static final int ID_ESTADO_VALIDADO = 3;
    private static final int ID_ESTADO_COMPLETADO = 2;
    private static final Integer FUTURE_SPACE_ID_CIA = 0;
    private static final Integer FUTURE_DAY_ID = 1;
    private static final Integer PUBLIC_HOLIDAY_DAY_ID = 2;
    private static final Integer ACTIVITY_TYPE_FUTURE_DAY_ID = 13;
    private static final Integer ACTIVITY_TYPE_PUBLIC_HOLIDAY_DAY_ID = 2;

    List<ImputacionesMesDTO> imputacionesMes = new ArrayList<>();
    private final EntityManager entityManager;
    private final CalendarioService calendarioService;
    private final PeriodoImputacionesRepository periodoImputacionesRepository;
    private final ImputacionesProyectosRepository imputacionesProyectosRepository;
    private final IaImputacionesHorasRepository imputacionesHorasRepository;
    private final EmpleadosRepository empleadosRepository;
    private final ProyectoRepository proyectosRepository;
    private final CalendarioRepository calendarioRepository;
    private final TiposActividadRepository tiposActividadRepository;
    private final TipoProyectoRepository tipoProyectoRepository;
    private final ProyectoRepository proyectoRepository;
    private final ConsultaIAsExcelView consultaIAsExcelView;
    private final Environment env;
    private final CtEstadosImputacionesRepository ctEstadosImputacionesRepository;
    private final InformesProductividadExcelView informesProductividadExcelView;
    private final ConsultaEstadoExcelView consultaEstadoExcelView;
    private final ConsultaIAsEstadoValidacionesExcelView consultaIAsEstadoValidacionesExcelView;

    @Autowired
    public ImputacionesActividadServiceImpl(EntityManager entityManager,
                                            CalendarioService calendarioService,
                                            PeriodoImputacionesRepository periodoImputacionesRepository,
                                            ImputacionesProyectosRepository imputacionesProyectosRepository,
                                            IaImputacionesHorasRepository imputacionesHorasRepository,
                                            EmpleadosRepository empleadosRepository,
                                            ProyectoRepository proyectosRepository,
                                            CalendarioRepository calendarioRepository,
                                            TiposActividadRepository tiposActividadRepository,
                                            TipoProyectoRepository tipoProyectoRepository,
                                            ConsultaIAsExcelView consultaIAsExcelView,
                                            InformesProductividadExcelView informesProductividadExcelView,
                                            ConsultaEstadoExcelView consultaEstadoExcelView,
                                            Environment env, ProyectoRepository proyectoRepository,
                                            CtEstadosImputacionesRepository ctEstadosImputacionesRepository,
                                            ConsultaIAsEstadoValidacionesExcelView consultaIAsEstadoValidacionesExcelView) {
        this.entityManager = entityManager;
        this.calendarioService = calendarioService;
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.empleadosRepository = empleadosRepository;
        this.proyectosRepository = proyectosRepository;
        this.calendarioRepository = calendarioRepository;
        this.tiposActividadRepository = tiposActividadRepository;
        this.tipoProyectoRepository = tipoProyectoRepository;
        this.consultaIAsExcelView = consultaIAsExcelView;
        this.informesProductividadExcelView = informesProductividadExcelView;
        this.consultaEstadoExcelView = consultaEstadoExcelView;
        this.env = env;
        this.ctEstadosImputacionesRepository = ctEstadosImputacionesRepository;
        this.proyectoRepository = proyectoRepository;
        this.consultaIAsEstadoValidacionesExcelView = consultaIAsEstadoValidacionesExcelView;
    }

    public ModelAndView exportConsultaEstado(List<ConsultaEstadoDTO> informes, Date fechaInicio, Date fechaFin, List<Integer> idsCiaEmpleados, List<String> nombreEmpleados, String estado, HttpServletResponse response
    ) {
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        mapaAuxiliar.put(CONTENIDO_LITERAL, informes);
        mapaAuxiliar.put(FECHA_INICIO, fechaInicio);
        mapaAuxiliar.put(FECHA_FIN, fechaFin);
        mapaAuxiliar.put(IDS_CIA_EMPLEADO, idsCiaEmpleados);
        mapaAuxiliar.put(NOMBRE_EMPLEADO, nombreEmpleados);
        mapaAuxiliar.put(ESTADO, estado);
        String strFInicio = fechaInicio.toString();
        String strFFin = fechaFin.toString();
        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsConsultaEstado" + strFInicio + "-" + strFFin + FORMATO_EXCEL);

        return new ModelAndView(this.consultaEstadoExcelView, mapaAuxiliar);

    }

    public ModelAndView exportInformesProductividad(List<InformesProductividadDTO> informes, Date fechaInicio, Date fechaFin, boolean conActividad, HttpServletResponse response
    ) {
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        mapaAuxiliar.put(CONTENIDO_LITERAL, informes);
        mapaAuxiliar.put(FECHA_INICIO, fechaInicio);
        mapaAuxiliar.put(FECHA_FIN, fechaFin);
        mapaAuxiliar.put(ACTIVIDAD, conActividad);
        String strFInicio = fechaInicio.toString();
        String strFFin = fechaFin.toString();
        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsInformesProductividad" + strFInicio + "-" + strFFin + FORMATO_EXCEL);

        return new ModelAndView(this.informesProductividadExcelView, mapaAuxiliar);

    }

    public List<InformesProductividadDTO> getProductivityReportOnDateRange(Date fechaInicio, Date fechaFin,
                                                                           List<Integer> idsCiaEmpleados,
                                                                           List<Integer> idsProyectos,
                                                                           List<Integer> idsUnidadesEjecucion,
                                                                           boolean conActividad,
                                                                           List<Integer> idsTiposActividad) {

        try {
            // Declarar variables
            List<InformesProductividadDTO> informes = new ArrayList<>();
            InformesProductividadDTO informe = new InformesProductividadDTO();
            ImputacionesMesDTO imputacionMes = new ImputacionesMesDTO();
            List<ImputacionesSemanalesDTO> imputacionesSemanalesEmpleado;
            ImputacionesSemanalesDTO imputacionesSemanalesDTO = new ImputacionesSemanalesDTO();
            List<LocalDate> meses;
            List<String> semanas;
            List<Integer> periodosImputacion;
            List<String> periodoImputacionesAux;
            IaPeriodoImputaciones periodoImputacion;
            List<IaImputacionesProyectos> imputacionesProyecto;
            List<ImputacionesEstadoYTotalDTO> imputacionesEstadoYTotalDTO;
            List<Integer> idsImputacionProyecto;
            List<IaImputacionesProyectos> imputacionProyectos;
            float horas;
            boolean repetido = false;
            List<Integer> idEmpleados;
            List<EstadosMesDTO> estadosMesDTOS;
            EstadosMesDTO estadosMesDTO;
            List<Integer> proyectos;
            List<Integer> proyectosAux;

            // Si no se indican tipos de actividad, se utilizan todos
            if (idsTiposActividad.isEmpty()) {
                idsTiposActividad = tiposActividadRepository.findAllIds();
            }

            // Obtener empleados para los que se va a buscar la productividad
            if (!idsCiaEmpleados.isEmpty()) {
                idEmpleados = periodoImputacionesRepository.getEmpleadosWhoImputedOnDateRanged(idsCiaEmpleados, fechaInicio, fechaFin);
            } else {
                idEmpleados = periodoImputacionesRepository.getEmpleadosWhoImputedOnDateRangedNoEmpleados(fechaInicio, fechaFin);
            }
            List<EmEmpleados> empleados = empleadosRepository.getAllActiveEmployeesByIdCiaLimited(idEmpleados);
            List<IaPeriodoImputaciones> periodoImputaciones =
                    periodoImputacionesRepository.getImputationsOnDateRangeByIdsCiaEmpleado(idEmpleados, fechaInicio, fechaFin);

            // Para cada empleado se construye el DTO y se añade a la lista
            for (EmEmpleados empleado : empleados) {
                informe.setEmpleado(empleado);

                periodosImputacion = periodoImputacionesRepository.getImputationsOnDateRangeByIdCiaEmpleado(empleado.getIdCiaEmpleado(), fechaInicio, fechaFin);

                // Calcula cuántos meses hay de diferencia entres las fechas de la consulta
                meses = calcularMesesConsultar(fechaInicio, fechaFin);

                // Rellena la lista de estados
                estadosMesDTOS = new ArrayList<>();
                for (LocalDate mes : meses) {
                    periodoImputacionesAux = new ArrayList<>();
                    estadosMesDTO = new EstadosMesDTO();
                    estadosMesDTO.setMonth(mes.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "ES")));
                    semanas = calculateMonthWorkWeeks(Date.valueOf(mes));
                    for (int i = 0; i < semanas.size(); i++) {
                        String[] fechas = semanas.get(i).split("/");
                        Date fechaInicioSemana = Date.valueOf(fechas[0]);
                        String estadoAux = PENDIENTE;
                        for (IaPeriodoImputaciones periodo : periodoImputaciones) {
                            if (mes.getMonth().getValue() == periodo.getFechaInicio().getMonth() + 1 &&
                                    (fechaInicioSemana.equals(periodo.getFechaInicio()))) {
                                estadoAux = periodo.getEstadoImputacion().getNombre();
                            }
                        }
                        periodoImputacionesAux.add(estadoAux);
                    }
                    estadosMesDTO.setEstados(periodoImputacionesAux);
                    estadosMesDTOS.add(estadosMesDTO);
                }

                informe.setEstados(estadosMesDTOS);

                // Obtiene las filas de ImputacionesProyectos en función de los filtros recibidos
                if (idsProyectos.isEmpty() && idsUnidadesEjecucion.isEmpty()) {
                    imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByIdsPeriodoImputaciones(periodosImputacion, idsTiposActividad);
                } else if (!idsProyectos.isEmpty() && idsUnidadesEjecucion.isEmpty()) {
                    imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodosImputacionesAndProjects(periodosImputacion, idsProyectos, idsTiposActividad);
                } else if (idsProyectos.isEmpty()) {
                    proyectos = proyectosRepository.getActiveProjectsIdOnDateRangeByExecutionsUnitId(fechaInicio, fechaFin, idsUnidadesEjecucion);
                    imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodosImputacionesAndProjects(periodosImputacion, proyectos, idsTiposActividad);
                } else {
                    proyectos = proyectosRepository.getActiveProjectsIdOnDateRangeByExecutionsUnitId(fechaInicio, fechaFin, idsUnidadesEjecucion);
                    proyectosAux = new ArrayList<>();
                    for (int proyecto : proyectos) {
                        if (idsProyectos.contains(proyecto)) {
                            proyectosAux.add(proyecto);
                        }
                    }
                    imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodosImputacionesAndProjects(periodosImputacion, proyectosAux, idsTiposActividad);
                }

                // Si no hay registros que coincidan con los filtros se pasa al siguiente empleado
                if (imputacionesProyecto.isEmpty()) {
                    continue;
                }

                // Para cada registro se calcula el total de horas para cada semana y se construye el DTO
                imputacionesSemanalesEmpleado = new ArrayList<>();
                for (IaImputacionesProyectos imputacionProyecto : imputacionesProyecto) {

                    if (imputacionProyecto.getProyecto().getUnidadEjecucion() == null) {
                        imputacionesSemanalesDTO.setUnidadEjecucion(null);
                    } else {
                        imputacionesSemanalesDTO.setUnidadEjecucion(imputacionProyecto.getProyecto().getUnidadEjecucion().getNombre());
                    }
                    imputacionesSemanalesDTO.setIdProyectoPadre(imputacionProyecto.getProyecto().getIdProyectoPadre());
                    imputacionesSemanalesDTO.setIdProyecto(imputacionProyecto.getIdProyecto());
                    imputacionesSemanalesDTO.setProyecto(imputacionProyecto.getProyecto().getNombre());
                    imputacionesSemanalesDTO.setTipoProyecto(tipoProyectoRepository.getOne(imputacionProyecto.getProyecto().getIdTipoProyecto()).getNombre());
                    if (imputacionProyecto.getProyecto().getCliente() == null) {
                        imputacionesSemanalesDTO.setCliente(null);
                    } else {
                        imputacionesSemanalesDTO.setCliente(imputacionProyecto.getProyecto().getCliente().getNombre());
                    }
                    imputacionesSemanalesDTO.setActividad(imputacionProyecto.getTipoActividad().getNombre());

                    imputacionesMes = new ArrayList<>();

                    periodoImputacion = periodoImputaciones.stream().filter(periodo -> periodo.getIdPeriodoImputacion().equals(imputacionProyecto.getIdPeriodoImputacion())).findFirst().orElse(null);
                    int nMes = 0;
                    for (LocalDate mes : meses) {
                        imputacionMes.setMonth(mes.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "ES")));
                        imputacionMes.setMonth(imputacionMes.getMonth().substring(0, 1).toUpperCase() + imputacionMes.getMonth().substring(1));
                        imputacionMes.setYear(mes.getYear());

                        semanas = calculateMonthWorkWeeks(Date.valueOf(mes));

                        imputacionesEstadoYTotalDTO = new ArrayList<>(semanas.size());
                        for (int i = 0; i < semanas.size(); i++) {
                            imputacionesEstadoYTotalDTO.add(i, null);
                        }
                        for (int i = 0; i < semanas.size(); i++) {
                            String[] fechas = semanas.get(i).split("/");
                            Date fechaInicioSemana = Date.valueOf(fechas[0]);
                            if (mes.getMonth().getValue() == periodoImputacion.getFechaInicio().getMonth() + 1 &&
                                    (fechaInicioSemana.equals(periodoImputacion.getFechaInicio()))) {
                                if (conActividad) {
                                    horas = imputacionesHorasRepository.getTotalHoursByImputacionProyecto(imputacionProyecto.getIdImputacionProyecto());
                                } else {
                                    IaPeriodoImputaciones finalPeriodoImputacion = periodoImputacion;
                                    imputacionProyectos = imputacionesProyecto.stream().filter(imputacion -> imputacion.getIdProyecto().equals(imputacionProyecto.getIdProyecto())
                                            && imputacion.getIdPeriodoImputacion().equals(finalPeriodoImputacion.getIdPeriodoImputacion())).collect(Collectors.toList());
                                    idsImputacionProyecto = new ArrayList<>();
                                    for (IaImputacionesProyectos imputacion : imputacionProyectos) {
                                        idsImputacionProyecto.add(imputacion.getIdImputacionProyecto());
                                    }
                                    horas = imputacionesHorasRepository.getTotalHoursByImputacionProyectos(idsImputacionProyecto);
                                }
                                imputacionesEstadoYTotalDTO.set(i, new ImputacionesEstadoYTotalDTO(periodoImputacion.getEstadoImputacion().getNombre(), horas));
                            } else if ((imputacionesSemanalesEmpleado.stream().filter(imputacion -> imputacion.getIdProyecto().equals(imputacionProyecto.getIdProyecto()) &&
                                    imputacion.getActividad().equals(imputacionProyecto.getTipoActividad().getNombre())).findFirst().orElse(null) != null)
                                    || (!conActividad && imputacionesSemanalesEmpleado.stream().filter(imputacion -> imputacion.getIdProyecto().equals(imputacionProyecto.getIdProyecto())).findFirst().orElse(null) != null)) {
                                repetido = true;
                                imputacionesEstadoYTotalDTO.set(i,
                                        new ImputacionesEstadoYTotalDTO(imputacionesSemanalesEmpleado.get(imputacionesSemanalesEmpleado.size() - 1).getImputacionesMes().get(nMes).getImputaciones().get(i).getEstado(),
                                                imputacionesSemanalesEmpleado.get(imputacionesSemanalesEmpleado.size() - 1).getImputacionesMes().get(nMes).getImputaciones().get(i).getTotalHoras()));
                            } else {
                                imputacionesEstadoYTotalDTO.set(i, new ImputacionesEstadoYTotalDTO());
                            }
                        }
                        imputacionMes.setImputaciones(imputacionesEstadoYTotalDTO);
                        imputacionesMes.add(imputacionMes);
                        imputacionMes = new ImputacionesMesDTO();
                        nMes++;
                    }
                    imputacionesSemanalesDTO.setImputacionesMes(imputacionesMes);
                    if (repetido) {
                        imputacionesSemanalesEmpleado.set(imputacionesSemanalesEmpleado.size() - 1, imputacionesSemanalesDTO);
                    } else {
                        imputacionesSemanalesEmpleado.add(imputacionesSemanalesDTO);
                    }
                    repetido = false;
                    imputacionesSemanalesDTO = new ImputacionesSemanalesDTO();
                }
                informe.setImputacionesSemanales(imputacionesSemanalesEmpleado);
                informes.add(informe);
                informe = new InformesProductividadDTO();
            }
            return informes;
        } catch (Exception e) {
            log.error(e);
            return Collections.emptyList();
        }
    }

    @Override
    public IAPorSemanaDTO getIAPorSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado) {
        try {
            IAPorSemanaDTO iaPorSemanaDTO = new IAPorSemanaDTO();
            IaPeriodoImputaciones periodoImputaciones =
                    periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin);
            if (null == periodoImputaciones) {
                return null;
            }
            iaPorSemanaDTO.setIdPeriodoImputacion(periodoImputaciones.getIdPeriodoImputacion());
            iaPorSemanaDTO.setEstadoImputacion(periodoImputaciones.getEstadoImputacion());

            List<IaImputacionesProyectos> imputacionesProyectos =
                    imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(periodoImputaciones.getIdPeriodoImputacion());
            IaImputacionesProyectosDTO iaImputacionesProyectosDTO;

            List<IaImputacionesProyectosDTO> iaImputacionesProyectosDTOS = new ArrayList<>();
            for (IaImputacionesProyectos imputacionProyecto : imputacionesProyectos) {
                iaImputacionesProyectosDTO = new IaImputacionesProyectosDTO();
                iaImputacionesProyectosDTO.setIdImputacionProyecto(imputacionProyecto.getIdImputacionProyecto());
                iaImputacionesProyectosDTO.setActividad(imputacionProyecto.getTipoActividad());
                iaImputacionesProyectosDTO.setEstadoImputacion(imputacionProyecto.getEstadoImputacion());
                iaImputacionesProyectosDTO.setProyecto(proyectosRepository.findByIdNoRecursive(imputacionProyecto.getIdProyecto()));
                iaImputacionesProyectosDTO.setHoras(imputacionesHorasRepository.getImputedHoursByImputacionProyectoWithoutId(imputacionProyecto.getIdImputacionProyecto()));
                iaImputacionesProyectosDTOS.add(iaImputacionesProyectosDTO);
            }
            iaPorSemanaDTO.setImputacionesProyectos(iaImputacionesProyectosDTOS);
            return iaPorSemanaDTO;
        } catch (Exception e) {
            log.error(e.toString() + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    public IAPorSemanaDTO getIARechazada(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin) {
        try {
            log.info(fechaInicio);
            log.info(fechaFin);
            IAPorSemanaDTO iaPorSemanaDTO = new IAPorSemanaDTO();
            IaPeriodoImputaciones periodoImputaciones =
                    periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin);
            if (periodoImputaciones == null) {
                return null;
            }
            iaPorSemanaDTO.setIdPeriodoImputacion(periodoImputaciones.getIdPeriodoImputacion());
            iaPorSemanaDTO.setEstadoImputacion(periodoImputaciones.getEstadoImputacion());

            List<IaImputacionesProyectos> imputacionesProyectos =
                    imputacionesProyectosRepository.getRejectedIAs(periodoImputaciones.getIdPeriodoImputacion());
            if (imputacionesProyectos.isEmpty()) {
                return null;
            }
            imputacionesProyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(periodoImputaciones.getIdPeriodoImputacion());

            IaImputacionesProyectosDTO iaImputacionesProyectosDTO;

            List<IaImputacionesProyectosDTO> iaImputacionesProyectosDTOS = new ArrayList<>();
            for (IaImputacionesProyectos imputacionProyecto : imputacionesProyectos) {
                iaImputacionesProyectosDTO = new IaImputacionesProyectosDTO();
                iaImputacionesProyectosDTO.setIdImputacionProyecto(imputacionProyecto.getIdImputacionProyecto());
                iaImputacionesProyectosDTO.setActividad(imputacionProyecto.getTipoActividad());
                iaImputacionesProyectosDTO.setEstadoImputacion(imputacionProyecto.getEstadoImputacion());
                iaImputacionesProyectosDTO.setProyecto(proyectosRepository.findByIdNoRecursive(imputacionProyecto.getIdProyecto()));
                iaImputacionesProyectosDTO.setHoras(imputacionesHorasRepository.getImputedHoursByImputacionProyectoWithoutId(imputacionProyecto.getIdImputacionProyecto()));
                iaImputacionesProyectosDTOS.add(iaImputacionesProyectosDTO);
            }
            iaPorSemanaDTO.setImputacionesProyectos(iaImputacionesProyectosDTOS);
            return iaPorSemanaDTO;
        } catch (Exception e) {
            log.error(e);
            throw e;
        }
    }

    public void validateImputacionActividadDTO(ImputacionActividadDTO imputacionActividadDTO, Integer controlVista) throws IntranetException {

        AtomicReference<Boolean> imputationDisabled = new AtomicReference<>(false);

        if (controlVista == 1) {
            // Comprueba que el usuario que imputa sea el mismo que el que se va a imputar
            if (SecurityUtils.getCurrentUserUidCia().intValue() != imputacionActividadDTO.getIdCiaEmpleado().intValue()) {
                throw new IntranetException(SecurityUtils.getCurrentUserLogin() + "(" + SecurityUtils.getCurrentUserUidCia() + ")" +
                        " no puede imputar al usuario con id " + imputacionActividadDTO.getIdCiaEmpleado());
            }
            // Comprueba que las fechas introducidas son el lunes y el domingo de esa misma semana
            // Get calendar set to current date and time
            Calendar c = Calendar.getInstance();
            c.setTime(imputacionActividadDTO.getFechaInicio());
            c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            Date lunesActual = new Date(c.getTime().getTime());
            c.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
            Date domingoActual = new Date(c.getTime().getTime());

            log.info("Lunes semana: " + lunesActual + " Domingo semana: " + domingoActual);
            log.info("Lunes imputado: " + imputacionActividadDTO.getFechaInicio() + " Domingo imputado: " + imputacionActividadDTO.getFechaFin());

            if (!(imputacionActividadDTO.getFechaInicio().toString().equals(lunesActual.toString()) && imputacionActividadDTO.getFechaFin().toString().equals(domingoActual.toString()))) {
                throw new IntranetException(SecurityUtils.getCurrentUserLogin() + "- Error al validar fechas " +
                        " fechaInicio: " + imputacionActividadDTO.getFechaInicio() +
                        " fechaFin: " + imputacionActividadDTO.getFechaFin());
            }

        } else if (controlVista == 2) {
            // Comprueba que el usuario sea administrador
            this.checkAdminPermissions();

            // Comprueba que las fechas introducidas son el lunes y el domingo de esa misma semana
            // Get calendar set to current date and time
            Calendar c = Calendar.getInstance();
            c.setTime(imputacionActividadDTO.getFechaInicio());
            c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            Date lunesActual = new Date(c.getTime().getTime());
            c.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
            Date domingoActual = new Date(c.getTime().getTime());

            log.info("Lunes semana: " + lunesActual + " Domingo semana: " + domingoActual);
            log.info("Lunes imputado: " + imputacionActividadDTO.getFechaInicio() + " Domingo imputado: " + imputacionActividadDTO.getFechaFin());

            if (!(imputacionActividadDTO.getFechaInicio().toString().equals(lunesActual.toString()) && imputacionActividadDTO.getFechaFin().toString().equals(domingoActual.toString()))) {
                throw new IntranetException(SecurityUtils.getCurrentUserLogin() + "- Error al validar fechas " +
                        " fechaInicio: " + imputacionActividadDTO.getFechaInicio() +
                        " fechaFin: " + imputacionActividadDTO.getFechaFin());
            }
        } else {
            // Comprueba que el usuario que imputa sea el mismo que el que se va a imputar
            if (SecurityUtils.getCurrentUserUidCia().intValue() != imputacionActividadDTO.getIdCiaEmpleado().intValue()) {
                throw new IntranetException(SecurityUtils.getCurrentUserLogin() + "(" + SecurityUtils.getCurrentUserUidCia() + ")" +
                        " no puede imputar al usuario con id " + imputacionActividadDTO.getIdCiaEmpleado());
            }
            // Comprueba que la fecha de inicio es menor a la fecha final y que el día actual está comprendido entre las dos fechas
            // Get calendar set to current date and time
            Calendar c = Calendar.getInstance();
            c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            Date lunesActual = new Date(c.getTime().getTime());
            c.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
            Date domingoActual = new Date(c.getTime().getTime());
            c.add(Calendar.DATE, -7);
            c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            Date lunesAnterior = new Date(c.getTime().getTime());
            c.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
            Date domingoAnterior = new Date(c.getTime().getTime());

            log.info("Lunes actual: " + lunesActual + " Domingo actual: " + domingoActual);
            log.info("Lunes anterior: " + lunesAnterior + " Domingo anterior: " + domingoAnterior);
            log.info("Lunes imputado: " + imputacionActividadDTO.getFechaInicio() + " Domingo imputado: " + imputacionActividadDTO.getFechaFin());

            if (!(imputacionActividadDTO.getFechaInicio().toString().equals(lunesActual.toString()) && imputacionActividadDTO.getFechaFin().toString().equals(domingoActual.toString()))
                    && !(imputacionActividadDTO.getFechaInicio().toString().equals(lunesAnterior.toString()) && imputacionActividadDTO.getFechaFin().toString().equals(domingoAnterior.toString()))) {
                throw new IntranetException(SecurityUtils.getCurrentUserLogin() + "- Error al validar fechas " +
                        " fechaInicio: " + imputacionActividadDTO.getFechaInicio() +
                        " fechaFin: " + imputacionActividadDTO.getFechaFin());
            }

            //Comprobación de que no se ha imputado a un proyecto fuera de fecha de garantía o fuera de fecha fin en su defecto
            List<ImputacionDTO> listImputaciones = imputacionActividadDTO.getImputaciones();


            if (listImputaciones != null && !listImputaciones.isEmpty()) {
                listImputaciones.forEach(imputacion -> {
                    PrProyectos proyecto = proyectoRepository.findProyectoById(imputacion.getIdProyecto());
                    java.util.Date today = Calendar.getInstance().getTime();
                    if (proyecto.getFechaGarantia() != null && today.after(proyecto.getFechaGarantia())) {
                        imputationDisabled.set(true);
                    } else if (today.after(proyecto.getFechaFin())) {
                        imputationDisabled.set(true);
                    }
                });
            }
        }

        if (Boolean.TRUE.equals(imputationDisabled.get())) {
            throw new IntranetException(ErroresEnum.PROJECT_FINISHED_IMPUTATION);
        }

        // Comprueba que el estado existe en la base de datos
        if (!ctEstadosImputacionesRepository.findById(imputacionActividadDTO.getIdEstado()).isPresent()) {
            throw new IntranetException("El estado " + imputacionActividadDTO.getIdEstado() + " no existe");
        }

        // Valida las imputaciones
        for (ImputacionDTO imputacion : imputacionActividadDTO.getImputaciones()) {

            // Comprueba que el proyecto existe en la base de datos
            if (!((JpaRepository<PrProyectos, Integer>) proyectosRepository).findById(imputacion.getIdProyecto()).isPresent()) {

                throw new IntranetException("El proyecto " + imputacion.getIdProyecto() + " no existe");
            }

            // Comprueba que el tipo actividad existe en la base de datos
            if (!tiposActividadRepository.findById(imputacion.getIdTipoActividad()).isPresent()) {
                throw new IntranetException("El tipo de actividad " + imputacion.getIdTipoActividad() + " no existe");
            }

            // Comprueba que el estado existe en la base de datos
            if (!ctEstadosImputacionesRepository.findById(imputacion.getIdEstado()).isPresent()) {
                throw new IntranetException("El estado " + imputacion.getIdEstado() + " no existe");
            }

            // Comprueba que el registro de imputacionProyecto existe en la base de datos
            if (imputacion.getIdImputacionProyecto() != null && !imputacionesProyectosRepository.findById(imputacion.getIdImputacionProyecto()).isPresent()) {
                throw new IntranetException("El registro de imputacionProyecto " + imputacion.getIdImputacionProyecto() + " no existe");
            }

            // Valida las horas
            for (Float hora : imputacion.getHoras()) {
                if (hora == null || hora < 0 || hora > 24) {
                    throw new IntranetException("Empleado: " + SecurityUtils.getCurrentUserLogin() + " Proyecto: " + imputacion.getIdProyecto() + " Tipo actividad: " + imputacion.getIdTipoActividad() + " Horas: " + hora);
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean saveIA(ImputacionActividadDTO imputacionActividadDTO, Integer controlVista) throws IntranetException {
        try {
            // Valida los datos recibidos
            this.validateImputacionActividadDTO(imputacionActividadDTO, controlVista);

            // Si no hay registros inserta uno nuevo
            IaPeriodoImputaciones periodosImputaciones =
                    periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                            imputacionActividadDTO.getIdCiaEmpleado(),
                            imputacionActividadDTO.getFechaInicio(),
                            imputacionActividadDTO.getFechaFin());
            IaPeriodoImputaciones periodoImputaciones = new IaPeriodoImputaciones();
            if (null == periodosImputaciones) {
                // Inserta un registro en iaPeriodoImputaciones con los datos recibidos
                periodoImputaciones.setIdCiaEmpleado(imputacionActividadDTO.getIdCiaEmpleado());
                periodoImputaciones.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                periodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
                periodoImputaciones.setFechaInicio(imputacionActividadDTO.getFechaInicio());
                periodoImputaciones.setFechaFin(imputacionActividadDTO.getFechaFin());
                periodoImputaciones.setIdEstadoImputacion(imputacionActividadDTO.getIdEstado());
                periodoImputacionesRepository.save(periodoImputaciones);
                periodoImputaciones =
                        periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                                imputacionActividadDTO.getIdCiaEmpleado(),
                                imputacionActividadDTO.getFechaInicio(),
                                imputacionActividadDTO.getFechaFin());
            } else {
                periodoImputaciones = periodosImputaciones;
            }

            List<IaImputacionesProyectos> imputacionProyecto =
                    imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(
                            periodoImputaciones.getIdPeriodoImputacion());

            List<Integer> listaImputacionesProyecto = new ArrayList<>();
            for (int i = 0; i < imputacionActividadDTO.getImputaciones().size(); i++) {
                IaImputacionesProyectos imputacionesProyectos = new IaImputacionesProyectos();
                boolean exists = false;
                for (IaImputacionesProyectos imputacionesProyectosAux : imputacionProyecto) {
                    log.info(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad() + " - " +
                            imputacionActividadDTO.getImputaciones().get(i).getIdProyecto());
                    log.info(imputacionesProyectosAux.getTipoActividad().getIdTipoActividad() + " - " +
                            imputacionesProyectosAux.getIdProyecto());
                    if (imputacionesProyectosAux.getTipoActividad().getIdTipoActividad().equals(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad()) &&
                            imputacionesProyectosAux.getIdProyecto().equals(imputacionActividadDTO.getImputaciones().get(i).getIdProyecto())) {
                        exists = true;
                        imputacionesProyectos = imputacionesProyectosAux;
                        listaImputacionesProyecto.add(imputacionesProyectos.getIdImputacionProyecto());
                        break;
                    }
                }
                // Si no hay registros inserta uno nuevo
                if (!exists) {
                    // Inserta un registro en iaImputacionesProyectos con los datos recibidos
                    PrProyectos proyecto = proyectosRepository.getProyectoById(imputacionActividadDTO.getImputaciones().get(i).getIdProyecto());
                    imputacionesProyectos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesProyectos.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesProyectos.setPeriodoImputacion(periodoImputaciones);
                    imputacionesProyectos.setIdPeriodoImputacion(periodoImputaciones.getIdPeriodoImputacion());
                    imputacionesProyectos.setIdProyecto(proyecto.getIdProyecto());
                    imputacionesProyectos.setIdTipoActividad(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad());
                    imputacionesProyectos.setIdEstadoImputacion(imputacionActividadDTO.getImputaciones().get(i).getIdEstado());

                    IaImputacionesProyectos savedImputacionesProyectos = imputacionesProyectosRepository.saveAndFlush(imputacionesProyectos);

                    // Inserta un registro en iaImputacionesProyectos por cada día laboral de la semana
                    IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();

                    imputacionesDia.setImputacionProyecto(savedImputacionesProyectos);
                    Integer idImputacionesProyecto = savedImputacionesProyectos.getIdImputacionProyecto();
                    listaImputacionesProyecto.add(idImputacionesProyecto);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(imputacionActividadDTO.getFechaInicio());
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(0));
                    log.info(imputacionesDia);
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    Date fecha = addOneDay(imputacionActividadDTO.getFechaInicio());
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(1));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(2));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(3));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(4));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(5));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(6));
                    imputacionesHorasRepository.save(imputacionesDia);
                } else {
                    log.info(imputacionesProyectos);
                    // Si ya existen registros (se está modificando la IA) se actualizan los campos necesarios
                    periodoImputacionesRepository.updateIdEstado(periodoImputaciones.getIdPeriodoImputacion(), imputacionActividadDTO.getIdEstado());
                    imputacionesProyectosRepository.updateTipoActividad(imputacionesProyectos.getIdImputacionProyecto(),
                            imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad(), imputacionActividadDTO.getImputaciones().get(i).getIdEstado());
                    //actualizamos el estado de la imputación en la imputación del proyecto para que la vuelva a ver el RT
                    log.info("Actualizando el estado de la imputación al proyecto [{}] con id=[{}]. Lanzando {}", imputacionesProyectos.getIdProyecto(),
                            imputacionesProyectos.getIdImputacionProyecto(), ImputacionesActividadServiceImpl.class.getSimpleName());
                    imputacionesProyectosRepository.updateIdImputacionProyecto(MODIFICADA, imputacionesProyectos.getIdImputacionProyecto());

                    List<IaImputacionesHoras> idsImputacion = imputacionesHorasRepository.getImputedHoursByImputacionProyecto(imputacionesProyectos.getIdImputacionProyecto());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(6).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(0),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(5).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(1),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(4).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(2),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(3).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(3),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(2).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(4),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(1).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(5),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.updateHorasImputadas(idsImputacion.get(0).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(6),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());
                }
            }
            log.info("Deleted " + imputacionesProyectosRepository.deleteImputaciones(listaImputacionesProyecto, periodoImputaciones.getIdPeriodoImputacion()) + " imputations");
            return true;
        } catch (Exception e) {
            log.error(e + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    public void validateImputacionActividadDTOSemanaLargoPlazo(ImputacionActividadDTO imputacionActividadDTO) throws IntranetException {
        // Comprueba que el estado existe en la base de datos
        if (!ctEstadosImputacionesRepository.findById(imputacionActividadDTO.getIdEstado()).isPresent()) {
            throw new IntranetException("El estado " + imputacionActividadDTO.getIdEstado() + " no existe");
        }

        // Valida las imputaciones
        for (ImputacionDTO imputacion : imputacionActividadDTO.getImputaciones()) {

            // Comprueba que el proyecto existe en la base de datos
            if (!((JpaRepository<PrProyectos, Integer>) proyectosRepository).findById(imputacion.getIdProyecto()).isPresent()) {
                throw new IntranetException("El proyecto " + imputacion.getIdProyecto() + " no existe");
            }

            // Comprueba que el tipo actividad existe en la base de datos
            if (!tiposActividadRepository.findById(imputacion.getIdTipoActividad()).isPresent()) {
                throw new IntranetException("El tipo de actividad " + imputacion.getIdTipoActividad() + " no existe");
            }

            // Comprueba que el estado existe en la base de datos
            if (!ctEstadosImputacionesRepository.findById(imputacion.getIdEstado()).isPresent()) {
                throw new IntranetException("El estado " + imputacion.getIdEstado() + " no existe");
            }

            // Comprueba que el registro de imputacionProyecto existe en la base de datos
            if (imputacion.getIdImputacionProyecto() != null && !imputacionesProyectosRepository.findById(imputacion.getIdImputacionProyecto()).isPresent()) {
                throw new IntranetException("El registro de imputacionProyecto " + imputacion.getIdImputacionProyecto() + " no existe");
            }

            // Valida las horas
            for (Float hora : imputacion.getHoras()) {
                if (hora == null || hora < 0 || hora > 24) {
                    throw new IntranetException("Empleado: " + SecurityUtils.getCurrentUserLogin() + " Proyecto: " + imputacion.getIdProyecto() + " Tipo actividad: " + imputacion.getIdTipoActividad() + " Horas: " + hora);
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean saveIASemanaLargoPlazo(ImputacionActividadDTO imputacionActividadDTO, Date fechaInicioLargoPlazo, Date fechaFinLargoPlazo) throws IntranetException {
        try {
            // Valida los datos recibidos
            this.validateImputacionActividadDTOSemanaLargoPlazo(imputacionActividadDTO);

            Integer idCiaEmpleado = imputacionActividadDTO.getIdCiaEmpleado();
            Date fechaInicio = imputacionActividadDTO.getFechaInicio();
            Date fechaFin = imputacionActividadDTO.getFechaFin();
            LocalDate ldFechaInicio = fechaInicio.toLocalDate();
            LocalDate ldFechaFin = fechaFin.toLocalDate();
            LocalDate ldFechaPuntero;
            Date fechaPuntero;
            List<LocalDate> diasFuture = new ArrayList<>();
            List<LocalDate> diasFestivo = new ArrayList<>();
            LocalDate ldFechaInicioLargoPlazo = null;
            LocalDate ldFechaFinLargoPlazo = null;
            if (null != fechaInicioLargoPlazo) {
                ldFechaInicioLargoPlazo = fechaInicioLargoPlazo.toLocalDate();
            }
            if (null != fechaFinLargoPlazo) {
                ldFechaFinLargoPlazo = fechaFinLargoPlazo.toLocalDate();
            }
            List<CaCalendarios> calendarios = calendarioService.getCalendarsByEmployeeAndDates(idCiaEmpleado, fechaInicio, fechaFin);
            Collections.sort(calendarios, Comparator.comparing(CaCalendarios::getFechaCalendario));
            Integer idImputacionProyecto = null;
            Integer idImputacionProyectoDiaFuture = null;
            Integer idImputacionProyectoDiaFestivo = null;
            Float horasImputadas;
            // Si no hay registros inserta uno nuevo
            IaPeriodoImputaciones periodoImputaciones =
                    periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                            idCiaEmpleado,
                            fechaInicio,
                            fechaFin);
            IaPeriodoImputaciones nuevoPeriodoImputaciones = new IaPeriodoImputaciones();
            if (null == periodoImputaciones) {
                // Inserta un registro en iaPeriodoImputaciones con los datos recibidos
                nuevoPeriodoImputaciones.setIdCiaEmpleado(idCiaEmpleado);
                nuevoPeriodoImputaciones.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                nuevoPeriodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
                nuevoPeriodoImputaciones.setFechaInicio(fechaInicio);
                nuevoPeriodoImputaciones.setFechaFin(fechaFin);
                nuevoPeriodoImputaciones.setIdEstadoImputacion(imputacionActividadDTO.getIdEstado());
                periodoImputacionesRepository.save(nuevoPeriodoImputaciones);
                nuevoPeriodoImputaciones =
                        periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                                idCiaEmpleado,
                                fechaInicio,
                                fechaFin);
            } else {
                nuevoPeriodoImputaciones = periodoImputaciones;
            }

            List<IaImputacionesProyectos> proyectosYaImputados =
                    imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(
                            nuevoPeriodoImputaciones.getIdPeriodoImputacion());

            List<Integer> listaImputacionesProyectos = new ArrayList<>();
            for (int i = 0; i < imputacionActividadDTO.getImputaciones().size(); i++) {
                IaImputacionesProyectos nuevaImputacionProyecto = new IaImputacionesProyectos();
                boolean exists = false;
                for (IaImputacionesProyectos proyectoYaImputado : proyectosYaImputados) {
                    if (proyectoYaImputado.getTipoActividad().getIdTipoActividad().equals(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad()) &&
                            proyectoYaImputado.getIdProyecto().equals(imputacionActividadDTO.getImputaciones().get(i).getIdProyecto())) {
                        exists = true;
                        nuevaImputacionProyecto = proyectoYaImputado;
                        listaImputacionesProyectos.add(nuevaImputacionProyecto.getIdImputacionProyecto());
                        break;
                    }
                }
                // Si no hay registros inserta uno nuevo
                if (!exists) {
                    ldFechaPuntero = ldFechaInicio;
                    int dia = 0;
                    boolean diaNoEspecial = false;
                    boolean diaFuture = false;
                    boolean diaFestivo = false;
                    while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1)) && dia < 7) {
                        if (((null != ldFechaInicioLargoPlazo) && (ldFechaPuntero.isEqual(ldFechaInicioLargoPlazo) || ldFechaPuntero.isAfter(ldFechaInicioLargoPlazo))) || ((null == fechaInicioLargoPlazo) && (null == fechaFinLargoPlazo)) || ((null != ldFechaFinLargoPlazo) && (ldFechaPuntero.isBefore(ldFechaFinLargoPlazo) || ldFechaPuntero.isEqual(ldFechaFinLargoPlazo)))) {
                            if (dia < calendarios.size() && ldFechaPuntero.isEqual((calendarios.get(dia).getFechaCalendario()).toLocalDate()) && Objects.equals(calendarios.get(dia).getIdTipoDia(), FUTURE_DAY_ID)) {
                                diaFuture = true;
                            } else if (dia < calendarios.size() && ldFechaPuntero.isEqual((calendarios.get(dia).getFechaCalendario()).toLocalDate()) && Objects.equals(calendarios.get(dia).getIdTipoDia(), PUBLIC_HOLIDAY_DAY_ID)) {
                                diaFestivo = true;
                            } else {
                                diaNoEspecial = true;
                            }
                        }

                        ldFechaPuntero = ldFechaPuntero.plusDays(1);
                        dia++;
                    }
                    // Inserta un registro en iaImputacionesProyectos con los datos recibidos si existe algún día no especial
                    if (diaNoEspecial) {
                        nuevaImputacionProyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                        nuevaImputacionProyecto.setFechaAlta(new Date(System.currentTimeMillis()));
                        nuevaImputacionProyecto.setIdPeriodoImputacion(nuevoPeriodoImputaciones.getIdPeriodoImputacion());
                        nuevaImputacionProyecto.setIdProyecto(imputacionActividadDTO.getImputaciones().get(i).getIdProyecto());
                        nuevaImputacionProyecto.setIdTipoActividad(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad());
                        nuevaImputacionProyecto.setIdEstadoImputacion(imputacionActividadDTO.getImputaciones().get(i).getIdEstado());

                        IaImputacionesProyectos savedImputacionProyecto = imputacionesProyectosRepository.save(nuevaImputacionProyecto);
                        idImputacionProyecto = savedImputacionProyecto.getIdImputacionProyecto();
                        listaImputacionesProyectos.add(idImputacionProyecto);
                    }
                    // Inserta un registro en iaImputacionesProyectos con los datos correspondientes si existe algún día Future
                    if (i == 0 && diaFuture) {
                        IaImputacionesProyectos nuevaImputacionProyectoDiaFuture = new IaImputacionesProyectos();
                        nuevaImputacionProyectoDiaFuture.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                        nuevaImputacionProyectoDiaFuture.setFechaAlta(new Date(System.currentTimeMillis()));
                        nuevaImputacionProyectoDiaFuture.setIdPeriodoImputacion(nuevoPeriodoImputaciones.getIdPeriodoImputacion());
                        nuevaImputacionProyectoDiaFuture.setIdProyecto(FUTURE_SPACE_ID_CIA);
                        nuevaImputacionProyectoDiaFuture.setIdTipoActividad(ACTIVITY_TYPE_FUTURE_DAY_ID);
                        nuevaImputacionProyectoDiaFuture.setIdEstadoImputacion(ID_ESTADO_VALIDADO);

                        IaImputacionesProyectos savedImputacionProyectoDiaFuture = imputacionesProyectosRepository.save(nuevaImputacionProyectoDiaFuture);
                        idImputacionProyectoDiaFuture = savedImputacionProyectoDiaFuture.getIdImputacionProyecto();
                        listaImputacionesProyectos.add(idImputacionProyectoDiaFuture);
                    }
                    // Inserta un registro en iaImputacionesProyectos con los datos correspondientes si existe algún día festivo
                    if (i == 0 && diaFestivo) {
                        IaImputacionesProyectos nuevaImputacionProyectoDiaFestivo = new IaImputacionesProyectos();
                        nuevaImputacionProyectoDiaFestivo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                        nuevaImputacionProyectoDiaFestivo.setFechaAlta(new Date(System.currentTimeMillis()));
                        nuevaImputacionProyectoDiaFestivo.setIdPeriodoImputacion(nuevoPeriodoImputaciones.getIdPeriodoImputacion());
                        nuevaImputacionProyectoDiaFestivo.setIdProyecto(FUTURE_SPACE_ID_CIA);
                        nuevaImputacionProyectoDiaFestivo.setIdTipoActividad(ACTIVITY_TYPE_PUBLIC_HOLIDAY_DAY_ID);
                        nuevaImputacionProyectoDiaFestivo.setIdEstadoImputacion(ID_ESTADO_VALIDADO);

                        IaImputacionesProyectos savedImputacionProyectoDiaFestivo = imputacionesProyectosRepository.save(nuevaImputacionProyectoDiaFestivo);
                        idImputacionProyectoDiaFestivo = savedImputacionProyectoDiaFestivo.getIdImputacionProyecto();
                        listaImputacionesProyectos.add(idImputacionProyectoDiaFestivo);
                    }
                    // Inserta un registro en iaImputacionesHoras por cada día laboral de la semana
                    ldFechaPuntero = ldFechaInicio;
                    fechaPuntero = fechaInicio;
                    dia = 0;
                    while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1)) && dia < 7) {
                        // día dentro del rango de Largo Plazo
                        if (((null != ldFechaInicioLargoPlazo) && (ldFechaPuntero.isEqual(ldFechaInicioLargoPlazo) || ldFechaPuntero.isAfter(ldFechaInicioLargoPlazo))) || ((null == fechaInicioLargoPlazo) && (null == fechaFinLargoPlazo)) || ((null != ldFechaFinLargoPlazo) && (ldFechaPuntero.isBefore(ldFechaFinLargoPlazo) || ldFechaPuntero.isEqual(ldFechaFinLargoPlazo)))) {
                            if (diaNoEspecial) {
                                IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                                imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                                imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                                imputacionesDia.setFechaImputacion(fechaPuntero);
                                imputacionesDia.setIdImputacionProyecto(idImputacionProyecto);
                                if (dia < calendarios.size() && ldFechaPuntero.isEqual((calendarios.get(dia).getFechaCalendario()).toLocalDate()) && (Objects.equals(calendarios.get(dia).getIdTipoDia(), FUTURE_DAY_ID) || Objects.equals(calendarios.get(dia).getIdTipoDia(), PUBLIC_HOLIDAY_DAY_ID))) {
                                    imputacionesDia.setHorasImputadas(0.0f);
                                } else {
                                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(dia));
                                }

                                imputacionesHorasRepository.save(imputacionesDia);
                            }
                            if (i == 0 && diaFuture && !diasFuture.contains(ldFechaPuntero)) {
                                IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                                imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                                imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                                imputacionesDia.setFechaImputacion(fechaPuntero);
                                imputacionesDia.setIdImputacionProyecto(idImputacionProyectoDiaFuture);
                                if (dia < calendarios.size() && ldFechaPuntero.isEqual((calendarios.get(dia).getFechaCalendario()).toLocalDate()) && Objects.equals(calendarios.get(dia).getIdTipoDia(), FUTURE_DAY_ID)) {
                                    imputacionesDia.setHorasImputadas(calendarios.get(dia).getTipoJornada().getHoras().floatValue());
                                    diasFuture.add(ldFechaPuntero);
                                } else {
                                    imputacionesDia.setHorasImputadas(0.0f);
                                }

                                imputacionesHorasRepository.save(imputacionesDia);
                            }
                            if (i == 0 && diaFestivo && !diasFestivo.contains(ldFechaPuntero)) {
                                IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                                imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                                imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                                imputacionesDia.setFechaImputacion(fechaPuntero);
                                imputacionesDia.setIdImputacionProyecto(idImputacionProyectoDiaFestivo);
                                if (dia < calendarios.size() && ldFechaPuntero.isEqual((calendarios.get(dia).getFechaCalendario()).toLocalDate()) && Objects.equals(calendarios.get(dia).getIdTipoDia(), PUBLIC_HOLIDAY_DAY_ID)) {
                                    imputacionesDia.setHorasImputadas(calendarios.get(dia).getTipoJornada().getHoras().floatValue());
                                    diasFestivo.add(ldFechaPuntero);
                                } else {
                                    imputacionesDia.setHorasImputadas(0.0f);
                                }

                                imputacionesHorasRepository.save(imputacionesDia);
                            }
                        }
                        // día fuera del rango de Largo Plazo
                        else {
                            if (diaNoEspecial) {
                                IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                                imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                                imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                                imputacionesDia.setFechaImputacion(fechaPuntero);
                                imputacionesDia.setIdImputacionProyecto(idImputacionProyecto);
                                imputacionesDia.setHorasImputadas(0.0f);

                                imputacionesHorasRepository.save(imputacionesDia);
                            }
                            if (diaFuture) {
                                IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                                imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                                imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                                imputacionesDia.setFechaImputacion(fechaPuntero);
                                imputacionesDia.setIdImputacionProyecto(idImputacionProyectoDiaFuture);
                                imputacionesDia.setHorasImputadas(0.0f);

                                imputacionesHorasRepository.save(imputacionesDia);
                            }
                            if (diaFestivo) {
                                IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                                imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                                imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                                imputacionesDia.setFechaImputacion(fechaPuntero);
                                imputacionesDia.setIdImputacionProyecto(idImputacionProyectoDiaFestivo);
                                imputacionesDia.setHorasImputadas(0.0f);

                                imputacionesHorasRepository.save(imputacionesDia);
                            }
                        }

                        fechaPuntero = addOneDay(fechaPuntero);
                        ldFechaPuntero = ldFechaPuntero.plusDays(1);
                        dia++;
                    }
                } else {
                    // Si ya existen registros (se está modificando la IA) se actualizan los campos necesarios
                    periodoImputacionesRepository.updateIdEstado(nuevoPeriodoImputaciones.getIdPeriodoImputacion(), imputacionActividadDTO.getIdEstado());
                    imputacionesProyectosRepository.updateTipoActividad(nuevaImputacionProyecto.getIdImputacionProyecto(),
                            imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad(), imputacionActividadDTO.getImputaciones().get(i).getIdEstado());

                    List<IaImputacionesHoras> listaImputaciones = imputacionesHorasRepository.getImputedHoursByImputacionProyecto(nuevaImputacionProyecto.getIdImputacionProyecto());

                    ldFechaPuntero = ldFechaInicio;
                    fechaPuntero = fechaInicio;
                    int dia = 0;
                    while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1)) && dia < 7) {
                        // Actualiza las horas imputadas con horasEsperadasDiaEspecial si idTipoDia es 1 o 2 (Día Future o festivo)
                        horasImputadas = imputacionActividadDTO.getImputaciones().get(i).getHoras().get(dia);
                        if (((null != ldFechaInicioLargoPlazo) && (ldFechaPuntero.isEqual(ldFechaInicioLargoPlazo) || ldFechaPuntero.isAfter(ldFechaInicioLargoPlazo))) || ((null == fechaInicioLargoPlazo) && (null == fechaFinLargoPlazo)) || ((null != ldFechaFinLargoPlazo) && (ldFechaPuntero.isBefore(ldFechaFinLargoPlazo) || ldFechaPuntero.isEqual(ldFechaFinLargoPlazo)))) {
                            if (dia < calendarios.size() && ldFechaPuntero.isEqual((calendarios.get(dia).getFechaCalendario()).toLocalDate()) && (Objects.equals(calendarios.get(dia).getIdTipoDia(), FUTURE_DAY_ID) || Objects.equals(calendarios.get(dia).getIdTipoDia(), PUBLIC_HOLIDAY_DAY_ID))) {
                                horasImputadas = calendarios.get(dia).getTipoJornada().getHoras().floatValue();
                            }
                        }
                        imputacionesHorasRepository.updateHorasImputadas(listaImputaciones.get(6 - dia).getIdImputacion(),
                                horasImputadas,
                                new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                        fechaPuntero = addOneDay(fechaPuntero);
                        ldFechaPuntero = ldFechaPuntero.plusDays(1);
                        dia++;
                    }
                }
            }
            log.info("Deleted " + imputacionesProyectosRepository.deleteImputaciones(listaImputacionesProyectos, nuevoPeriodoImputaciones.getIdPeriodoImputacion()) + " imputations");
            return true;
        } catch (Exception e) {
            log.error(e.toString() + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    public void validateImputacionActividadDTOLargoPlazo(ImputacionLargoPlazoDTO imputacionLargoPlazo) throws IntranetException {
        // Comprueba que la fecha de inicio es menor a la fecha final
        Date fechaInicio = imputacionLargoPlazo.getFechaInicio();
        Date fechaFin = imputacionLargoPlazo.getFechaFin();
        if (fechaInicio.after(fechaFin)) {
            throw new IntranetException(SecurityUtils.getCurrentUserLogin() + "- Error al validar fechas " +
                    " fechaInicio: " + fechaInicio +
                    " fechaFin: " + fechaFin.toString());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean saveIALargoPlazo(ImputacionLargoPlazoDTO imputacionLargoPlazo) throws IntranetException {

        log.debug(imputacionLargoPlazo);
        //Se comprueba que se tienen los roles necesarios
        this.checkAdminPermissions();

        // Valida los datos recibidos
        this.validateImputacionActividadDTOLargoPlazo(imputacionLargoPlazo);

        int idEstadoPrimeraSemana;
        int idEstadoUltimaSemana;

        Integer idCiaEmpleado = imputacionLargoPlazo.getIdCiaEmpleado();

        List<ActividadLargoPlazoDTO> imputaciones = imputacionLargoPlazo.getImputaciones();

        Date fechaInicioLargoPlazo = imputacionLargoPlazo.getFechaInicio();
        Date fechaFinLargoPlazo = imputacionLargoPlazo.getFechaFin();
        LocalDate ldFechaInicioLargoPlazo = fechaInicioLargoPlazo.toLocalDate();
        LocalDate ldFechaFinLargoPlazo = fechaFinLargoPlazo.toLocalDate();

        int initialDayOfWeek = DayOfWeek.from(ldFechaInicioLargoPlazo).getValue();
        if (1 == initialDayOfWeek) {
            idEstadoPrimeraSemana = ID_ESTADO_VALIDADO;
        } else {
            idEstadoPrimeraSemana = ID_ESTADO_COMPLETADO;
        }
        int finalDayOfWeek = DayOfWeek.from(ldFechaFinLargoPlazo).getValue();
        if (7 == finalDayOfWeek) {
            idEstadoUltimaSemana = ID_ESTADO_VALIDADO;
        } else {
            idEstadoUltimaSemana = ID_ESTADO_COMPLETADO;
        }

        // Primera semana:
        Date iniLunes = Date.valueOf(ldFechaInicioLargoPlazo.plusDays(1 - initialDayOfWeek));
        Date iniMartes = Date.valueOf(ldFechaInicioLargoPlazo.plusDays(2 - initialDayOfWeek));
        Date iniMiercoles = Date.valueOf(ldFechaInicioLargoPlazo.plusDays(3 - initialDayOfWeek));
        Date iniJueves = Date.valueOf(ldFechaInicioLargoPlazo.plusDays(4 - initialDayOfWeek));
        Date iniViernes = Date.valueOf(ldFechaInicioLargoPlazo.plusDays(5 - initialDayOfWeek));

        Date iniDomingo = Date.valueOf(ldFechaInicioLargoPlazo.plusDays(7 - initialDayOfWeek));

        List<ImputacionDTO> primeraImputacionDTOList = new ArrayList<>();

        IaPeriodoImputaciones primerPeriodoImputacion =
                periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, iniLunes, iniDomingo);

        if (null != primerPeriodoImputacion) {
            Integer idPrimerPeriodoImputacion = primerPeriodoImputacion.getIdPeriodoImputacion();
            List<IaImputacionesProyectos> proyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputacion(idPrimerPeriodoImputacion);

            if (!proyectos.isEmpty()) {

                imputaciones.forEach(imputacion -> {

                    proyectos.forEach(proyecto -> {

                        Integer idImputacionProyecto = proyecto.getIdImputacionProyecto();

                        List<Float> horasProyecto = imputacionesHorasRepository.getImputedHoursByImputacionProyectoWithoutIdAsc(idImputacionProyecto);

                        Integer idProyecto = proyecto.getIdProyecto();
                        Integer idTipoActividad = proyecto.getIdTipoActividad();
                        // Si el proyecto-actividad de los ya imputados no coinciden con los de Largo Plazo, se añaden a primeraImputacionDTOList
                        if (!Objects.equals(idProyecto, imputacion.getIdProyecto()) || !Objects.equals(idTipoActividad, imputacion.getIdTipoActividad())) {

                            ImputacionDTO primeraImputacionDTO = new ImputacionDTO(idProyecto,
                                    idTipoActividad, ID_ESTADO_COMPLETADO, idImputacionProyecto, horasProyecto);

                            primeraImputacionDTOList.add(primeraImputacionDTO);
                        }
                    });

                });
                // Si el proyecto-actividad de Largo Plazo coincide con los ya imputados, el siguiente método ya deja las horas ya imputadas fuera de rango
                primeraSemana(idEstadoPrimeraSemana, idCiaEmpleado, imputaciones, fechaInicioLargoPlazo, iniLunes, iniMartes,
                        iniMiercoles, iniJueves, iniViernes, iniDomingo, primeraImputacionDTOList, idPrimerPeriodoImputacion);

            } else {
                primeraSemana(idEstadoPrimeraSemana, idCiaEmpleado, imputaciones, fechaInicioLargoPlazo, iniLunes, iniMartes,
                        iniMiercoles, iniJueves, iniViernes, iniDomingo, primeraImputacionDTOList, idPrimerPeriodoImputacion);
            }

        } else {
            primeraSemana(idEstadoPrimeraSemana, idCiaEmpleado, imputaciones, fechaInicioLargoPlazo, iniLunes, iniMartes,
                    iniMiercoles, iniJueves, iniViernes, iniDomingo, primeraImputacionDTOList, null);
        }
        // FIN Primera semana

        // De la segunda a la penúltima semana:
        for (LocalDate date = ldFechaInicioLargoPlazo.plusDays(8 - initialDayOfWeek);
             date.isBefore(ldFechaFinLargoPlazo.plusDays(1 - finalDayOfWeek)); date = date.plusDays(7)) {

            List<ImputacionDTO> imputacionDTOList = new ArrayList<>();

            imputaciones.forEach(imputacion -> {

                List<Float> horasImp = new ArrayList<>();

                Float horas = imputacion.getHoras();
                horasImp.add(horas);
                horasImp.add(horas);
                horasImp.add(horas);
                horasImp.add(horas);
                horasImp.add(horas);
                horasImp.add(0.0f); // horas de los sábados seteadas a 0
                horasImp.add(0.0f); // horas de los domingos seteadas a 0

                ImputacionDTO imputacionDTO = new ImputacionDTO(imputacion.getIdProyecto(),
                        imputacion.getIdTipoActividad(), ID_ESTADO_VALIDADO, null, horasImp);

                imputacionDTOList.add(imputacionDTO);
            });

            ImputacionActividadDTO imputacionActividadDTO =
                    new ImputacionActividadDTO(idCiaEmpleado, Date.valueOf(date), Date.valueOf(date.plusDays(6)), ID_ESTADO_VALIDADO, imputacionDTOList);

            saveIASemanaLargoPlazo(imputacionActividadDTO, null, null);
        }
        // FIN De la segunda a la penúltima semana

        // Última semana:
        Date ultDomingo = Date.valueOf(ldFechaFinLargoPlazo.plusDays(7 - finalDayOfWeek));
        Date ultSabado = Date.valueOf(ldFechaFinLargoPlazo.plusDays(6 - finalDayOfWeek));
        Date ultViernes = Date.valueOf(ldFechaFinLargoPlazo.plusDays(5 - finalDayOfWeek));
        Date ultJueves = Date.valueOf(ldFechaFinLargoPlazo.plusDays(4 - finalDayOfWeek));
        Date ultMiercoles = Date.valueOf(ldFechaFinLargoPlazo.plusDays(3 - finalDayOfWeek));
        Date ultMartes = Date.valueOf(ldFechaFinLargoPlazo.plusDays(2 - finalDayOfWeek));
        Date ultLunes = Date.valueOf(ldFechaFinLargoPlazo.plusDays(1 - finalDayOfWeek));

        List<ImputacionDTO> ultimaImputacionDTOList = new ArrayList<>();

        IaPeriodoImputaciones ultimoPeriodoImputacion =
                periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, ultLunes, ultDomingo);

        if (null != ultimoPeriodoImputacion) {
            Integer idUltimoPeriodoImputacion = ultimoPeriodoImputacion.getIdPeriodoImputacion();
            List<IaImputacionesProyectos> proyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputacion(idUltimoPeriodoImputacion);

            if (!proyectos.isEmpty()) {

                imputaciones.forEach(imputacion -> {

                    proyectos.forEach(proyecto -> {

                        Integer idImputacionProyecto = proyecto.getIdImputacionProyecto();

                        List<Float> horasProyecto = imputacionesHorasRepository.getImputedHoursByImputacionProyectoWithoutIdAsc(idImputacionProyecto);

                        Integer idProyecto = proyecto.getIdProyecto();
                        Integer idTipoActividad = proyecto.getIdTipoActividad();
                        // Si el proyecto-actividad de los ya imputados no coinciden con los de Largo Plazo, se añaden a primeraImputacionDTOList
                        if (!Objects.equals(idProyecto, imputacion.getIdProyecto()) || !Objects.equals(idTipoActividad, imputacion.getIdTipoActividad())) {

                            ImputacionDTO ultimaImputacionDTO = new ImputacionDTO(idProyecto,
                                    idTipoActividad, ID_ESTADO_COMPLETADO, idImputacionProyecto, horasProyecto);

                            ultimaImputacionDTOList.add(ultimaImputacionDTO);
                        }
                    });

                });
                // Si el proyecto-actividad de Largo Plazo coincide con los ya imputados, el siguiente método ya deja las horas ya imputadas fuera de rango
                ultimaSemana(idEstadoUltimaSemana, idCiaEmpleado, imputaciones, fechaFinLargoPlazo, ultDomingo, ultSabado,
                        ultViernes, ultJueves, ultMiercoles, ultMartes, ultLunes, ultimaImputacionDTOList, idUltimoPeriodoImputacion);

            } else {
                ultimaSemana(idEstadoUltimaSemana, idCiaEmpleado, imputaciones, fechaFinLargoPlazo, ultDomingo, ultSabado,
                        ultViernes, ultJueves, ultMiercoles, ultMartes, ultLunes, ultimaImputacionDTOList, idUltimoPeriodoImputacion);
            }

        } else {
            ultimaSemana(idEstadoUltimaSemana, idCiaEmpleado, imputaciones, fechaFinLargoPlazo, ultDomingo, ultSabado,
                    ultViernes, ultJueves, ultMiercoles, ultMartes, ultLunes, ultimaImputacionDTOList, null);
        }
        // FIN Última semana

        return true;
    }

    private void ultimaSemana(int idEstado, Integer idCiaEmpleado, List<ActividadLargoPlazoDTO> imputaciones, Date fechaFinLargoPlazo, Date ultDomingo, Date ultSabado, Date ultViernes, Date ultJueves, Date ultMiercoles, Date ultMartes, Date ultLunes, List<ImputacionDTO> ultimaImputacionDTOList, Integer idUltimoPeriodoImputacion) throws IntranetException {
        imputaciones.forEach(imputacion -> {

            List<Float> horasImpUltimoPeriodo = new ArrayList<>();

            Pair<Boolean, Float> ultimoDomingo = setHorasDiaSemana(fechaFinLargoPlazo, ultDomingo, idUltimoPeriodoImputacion, imputacion, false);
            Float horasUltimoDomingo = ultimoDomingo.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoDomingo);
            Boolean sobreescribirUltimoSabado = ultimoDomingo.getFirst();

            Pair<Boolean, Float> ultimoSabado = setHorasDiaSemana(fechaFinLargoPlazo, ultSabado, idUltimoPeriodoImputacion, imputacion, sobreescribirUltimoSabado);
            Float horasUltimoSabado = ultimoSabado.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoSabado);
            Boolean sobreescribirUltimoViernes = ultimoSabado.getFirst();

            Pair<Boolean, Float> ultimoViernes = setHorasDiaSemana(fechaFinLargoPlazo, ultViernes, idUltimoPeriodoImputacion, imputacion, sobreescribirUltimoViernes);
            Float horasUltimoViernes = ultimoViernes.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoViernes);
            Boolean sobreescribirUltimoJueves = ultimoViernes.getFirst();

            Pair<Boolean, Float> ultimoJueves = setHorasDiaSemana(fechaFinLargoPlazo, ultJueves, idUltimoPeriodoImputacion, imputacion, sobreescribirUltimoJueves);
            Float horasUltimoJueves = ultimoJueves.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoJueves);
            Boolean sobreescribirUltimoMiercoles = ultimoJueves.getFirst();

            Pair<Boolean, Float> ultimoMiercoles = setHorasDiaSemana(fechaFinLargoPlazo, ultMiercoles, idUltimoPeriodoImputacion, imputacion, sobreescribirUltimoMiercoles);
            Float horasUltimoMiercoles = ultimoMiercoles.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoMiercoles);
            Boolean sobreescribirUltimoMartes = ultimoMiercoles.getFirst();

            Pair<Boolean, Float> ultimoMartes = setHorasDiaSemana(fechaFinLargoPlazo, ultMartes, idUltimoPeriodoImputacion, imputacion, sobreescribirUltimoMartes);
            Float horasUltimoMartes = ultimoMartes.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoMartes);
            Boolean sobreescribirUltimoLunes = ultimoMartes.getFirst();

            Pair<Boolean, Float> ultimoLunes = setHorasDiaSemana(fechaFinLargoPlazo, ultLunes, idUltimoPeriodoImputacion, imputacion, sobreescribirUltimoLunes);
            Float horasUltimoLunes = ultimoLunes.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoLunes);

            Collections.reverse(horasImpUltimoPeriodo);

            ImputacionDTO ultimaImputacionDTO = new ImputacionDTO(imputacion.getIdProyecto(),
                    imputacion.getIdTipoActividad(), idEstado, null, horasImpUltimoPeriodo);

            ultimaImputacionDTOList.add(ultimaImputacionDTO);
        });

        ImputacionActividadDTO ultimaImputacionActividadDTO =
                new ImputacionActividadDTO(idCiaEmpleado, ultLunes, ultDomingo, idEstado, ultimaImputacionDTOList);

        saveIASemanaLargoPlazo(ultimaImputacionActividadDTO, null, fechaFinLargoPlazo);
    }

    private void primeraSemana(int idEstado, Integer idCiaEmpleado, List<ActividadLargoPlazoDTO> imputaciones, Date fechaInicioLargoPlazo, Date iniLunes, Date iniMartes, Date iniMiercoles, Date iniJueves, Date iniViernes, Date iniDomingo, List<ImputacionDTO> primeraImputacionDTOList, Integer idPrimerPeriodoImputacion) throws IntranetException {
        imputaciones.forEach(imputacion -> {

            List<Float> horasImpPrimerPeriodo = new ArrayList<>();

            Pair<Boolean, Float> primerLunes = setHorasDiaSemana(fechaInicioLargoPlazo, iniLunes, idPrimerPeriodoImputacion, imputacion, false);
            Float horasPrimerLunes = primerLunes.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerLunes);
            Boolean sobreescribirPrimerMartes = primerLunes.getFirst();

            Pair<Boolean, Float> primerMartes = setHorasDiaSemana(fechaInicioLargoPlazo, iniMartes, idPrimerPeriodoImputacion, imputacion, sobreescribirPrimerMartes);
            Float horasPrimerMartes = primerMartes.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerMartes);
            Boolean sobreescribirPrimerMiercoles = primerMartes.getFirst();

            Pair<Boolean, Float> primerMiercoles = setHorasDiaSemana(fechaInicioLargoPlazo, iniMiercoles, idPrimerPeriodoImputacion, imputacion, sobreescribirPrimerMiercoles);
            Float horasPrimerMiercoles = primerMiercoles.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerMiercoles);
            Boolean sobreescribirPrimerJueves = primerMiercoles.getFirst();

            Pair<Boolean, Float> primerJueves = setHorasDiaSemana(fechaInicioLargoPlazo, iniJueves, idPrimerPeriodoImputacion, imputacion, sobreescribirPrimerJueves);
            Float horasPrimerJueves = primerJueves.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerJueves);
            Boolean sobreescribirPrimerViernes = primerJueves.getFirst();

            Pair<Boolean, Float> primerViernes = setHorasDiaSemana(fechaInicioLargoPlazo, iniViernes, idPrimerPeriodoImputacion, imputacion, sobreescribirPrimerViernes);
            Float horasPrimerViernes = primerViernes.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerViernes);

            horasImpPrimerPeriodo.add(0.0f); // horas del primer sábado seteadas a 0
            horasImpPrimerPeriodo.add(0.0f); // horas del primer domingo seteadas a 0

            ImputacionDTO primeraImputacionDTO = new ImputacionDTO(imputacion.getIdProyecto(),
                    imputacion.getIdTipoActividad(), idEstado, null, horasImpPrimerPeriodo);

            primeraImputacionDTOList.add(primeraImputacionDTO);
        });

        ImputacionActividadDTO primeraImputacionActividadDTO =
                new ImputacionActividadDTO(idCiaEmpleado, iniLunes, iniDomingo, idEstado, primeraImputacionDTOList);

        saveIASemanaLargoPlazo(primeraImputacionActividadDTO, fechaInicioLargoPlazo, null);
    }

    private Pair<Boolean, Float> setHorasDiaSemana(Date fecha, Date dia, Integer idPeriodoImputacion, ActividadLargoPlazoDTO imputacion, boolean sobreescribir) {

        Float horas = 0.0f;
        if (fecha.toLocalDate().equals(dia.toLocalDate()) || sobreescribir) {
            sobreescribir = true;
            horas = imputacion.getHoras();
        } else {

            if (null != idPeriodoImputacion) {
                Integer idImputacionProyecto = imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(idPeriodoImputacion,
                        imputacion.getIdProyecto(), imputacion.getIdTipoActividad());

                if (null != idImputacionProyecto) {
                    Float horasImp = imputacionesHorasRepository.getHorasImputadasByIdImputacionProyectoAndFechaImputacion(dia, idImputacionProyecto);

                    if (null == horasImp) {
                        horasImp = 0.0f;
                    }
                    horas = horasImp;
                } else {
                    horas = 0.0f;
                }
            }
        }
        return Pair.of(sobreescribir, horas);
    }

    private java.sql.Date addOneDay(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, 1);
        date = new Date(c.getTime().getTime());
        return date;
    }

    public List<ConsultaEstadoDTO> getEstadosImputacionesEmpleados(Date fechaInicio, Date fechaFin, Integer estado, List<Integer> idEmpleados) {
        try {
            List<Integer> idEstados = new ArrayList<>();
            if (estado == 0 || estado == -1) {
                idEstados.add(1);
                idEstados.add(2);
                idEstados.add(3);
                idEstados.add(4);
                idEstados.add(5);
                idEstados.add(6);
            } else {
                idEstados.add(estado);
            }
            List<IaPeriodoImputaciones> periodoImputaciones;
            if (idEmpleados.isEmpty()) {
                periodoImputaciones = periodoImputacionesRepository.getEstadosImputacionesAllEmpleados(fechaInicio, fechaFin, idEstados);
            } else {
                periodoImputaciones =
                        periodoImputacionesRepository.getEstadosImputacionesEmpleados(fechaInicio, fechaFin, idEstados, idEmpleados);
            }
            List<ConsultaEstadoDTO> consultaEstado = new ArrayList<>();
            List<Integer> estados = new ArrayList<>();
            List<Integer> estadosFullSize = new ArrayList<>();
            List<LocalDate> fechasInicio = new ArrayList<>();
            List<LocalDate> fechasInicioFullSize = new ArrayList<>();

            int j = 0;

            EmEmpleados empleado0 = periodoImputaciones.get(0).getEmpleado();
            for (IaPeriodoImputaciones periodoImputacion : periodoImputaciones) {
                if (periodoImputacion.getIdCiaEmpleado().equals(empleado0.getIdCiaEmpleado())) {
                    estados.add(periodoImputacion.getIdEstadoImputacion());
                    fechasInicio.add(periodoImputacion.getFechaInicio().toLocalDate());
                } else {
                    j = 0;
                    for (LocalDate date = fechaInicio.toLocalDate(); date.isBefore(fechaFin.toLocalDate()); date = date.plusDays(7)) {
                        if (j < fechasInicio.size() && fechasInicio.get(j).equals(date)) {
                            fechasInicioFullSize.add(fechasInicio.get(j));
                            estadosFullSize.add(estados.get(j));
                            j++;
                        } else {
                            fechasInicioFullSize.add(null);
                            estadosFullSize.add(null);
                        }
                    }
                    ConsultaEstadoDTO consultaEstadoDTO = new ConsultaEstadoDTO();
                    consultaEstadoDTO.setIdCiaEmpleado(empleado0.getIdCiaEmpleado());
                    consultaEstadoDTO.setNombre(empleado0.getNombre());
                    consultaEstadoDTO.setPrimerApellido(empleado0.getPrimerApellido());
                    consultaEstadoDTO.setSegundoApellido(empleado0.getSegundoApellido());
                    consultaEstadoDTO.setFechaInicio(fechasInicioFullSize);
                    consultaEstadoDTO.setIdEstadoImputacion(estadosFullSize);
                    consultaEstado.add(consultaEstadoDTO);
                    empleado0 = periodoImputacion.getEmpleado();
                    estados = new ArrayList<>();
                    estadosFullSize = new ArrayList<>();
                    fechasInicio = new ArrayList<>();
                    fechasInicioFullSize = new ArrayList<>();
                }
            }
            j = 0;
            for (LocalDate date = fechaInicio.toLocalDate(); date.isBefore(fechaFin.toLocalDate()); date = date.plusDays(7)) {
                if (j < fechasInicio.size() && fechasInicio.get(j).equals(date)) {
                    fechasInicioFullSize.add(fechasInicio.get(j));
                    estadosFullSize.add(estados.get(j));
                    j++;
                } else {
                    fechasInicioFullSize.add(null);
                    estadosFullSize.add(null);
                }
            }
            ConsultaEstadoDTO consultaEstadoDTO = new ConsultaEstadoDTO();
            consultaEstadoDTO.setIdCiaEmpleado(empleado0.getIdCiaEmpleado());
            consultaEstadoDTO.setNombre(empleado0.getNombre());
            consultaEstadoDTO.setPrimerApellido(empleado0.getPrimerApellido());
            consultaEstadoDTO.setSegundoApellido(empleado0.getSegundoApellido());
            consultaEstadoDTO.setFechaInicio(fechasInicioFullSize);
            consultaEstadoDTO.setIdEstadoImputacion(estadosFullSize);
            consultaEstado.add(consultaEstadoDTO);
            return consultaEstado;
        } catch (IndexOutOfBoundsException e) {
            return Collections.emptyList();
        } catch (Exception e) {
            log.error(e.toString());
            throw e;
        }
    }

    private Integer calculateMonthsDifference(Date fechaInicio, Date fechaFin) {

        try {
            //Fecha inicio en objeto Calendar
            Calendar startCalendar = Calendar.getInstance();
            startCalendar.setTime(fechaInicio);

            //Fecha finalización en objeto Calendar
            Calendar endCalendar = Calendar.getInstance();
            endCalendar.setTime(fechaFin);

            //Cálculo de meses para las fechas de inicio y finalización
            int startMes = (startCalendar.get(Calendar.YEAR) * 12) + startCalendar.get(Calendar.MONTH);
            int endMes = (endCalendar.get(Calendar.YEAR) * 12) + endCalendar.get(Calendar.MONTH);

            //Diferencia en meses entre las dos fechas
            int mesesDiferencia = 0;
            mesesDiferencia = endMes - startMes;

            log.info("Número de meses de diferencia: {}", mesesDiferencia);
            return mesesDiferencia;
        } catch (Exception e) {
            log.error("", e);
            return null;
        }
    }

    private List<LocalDate> calcularMesesConsultar(Date fechaInicio, Date fechaFin) {

        LocalDate mes = fechaInicio.toLocalDate();
        LocalDate mesSiguiente;

        List<LocalDate> mesesConsultar = new ArrayList<>();
        mesesConsultar.add(mes);

        for (int i = calculateMonthsDifference(fechaInicio, fechaFin); i > 0; i--) {

            mesSiguiente = mes.plusMonths(1);
            mes = mesSiguiente;

            mesesConsultar.add(mesSiguiente);
        }

        log.info("fechas de consulta: {}", mesesConsultar);
        return mesesConsultar;
    }

    private List<String> calculateMonthWorkWeeks(Date mesConsulta) {

        String periodoSemana;
        LocalDate fechaInicioMesConsulta = mesConsulta.toLocalDate();
        LocalDate fechaFinMesConsulta = fechaInicioMesConsulta.plusMonths(1).minusDays(1);

        LocalDate fechaInicioMesLaborable;
        LocalDate fechaFinMesLaborable;

        if (fechaInicioMesConsulta.getDayOfWeek().toString().equals(SABADO)) {
            fechaInicioMesLaborable = fechaInicioMesConsulta.plusDays(2);
        } else if (fechaInicioMesConsulta.getDayOfWeek().toString().equals(DOMINGO)) {
            fechaInicioMesLaborable = fechaInicioMesConsulta.plusDays(1);
        } else {
            fechaInicioMesLaborable = fechaInicioMesConsulta;
        }

        if (fechaFinMesConsulta.getDayOfWeek().toString().equals(SABADO)) {
            fechaFinMesLaborable = fechaFinMesConsulta.minusDays(1);
        } else if (fechaFinMesConsulta.getDayOfWeek().toString().equals(DOMINGO)) {
            fechaFinMesLaborable = fechaFinMesConsulta.minusDays(2);
        } else {
            fechaFinMesLaborable = fechaFinMesConsulta;
        }
        int ultimoDiaLaborable = fechaFinMesLaborable.getDayOfMonth();

        LocalDate fechaInicioSemanaLaborable = fechaInicioMesLaborable;
        LocalDate fechaFinSemanaLaborable = fechaInicioSemanaLaborable;

        String diaInicio = fechaInicioSemanaLaborable.getDayOfWeek().toString();

        switch (diaInicio) {
            case LUNES:
                fechaFinSemanaLaborable = fechaInicioSemanaLaborable.plusDays(4);
                break;
            case MARTES:
                fechaFinSemanaLaborable = fechaInicioSemanaLaborable.plusDays(3);
                break;
            case MIERCOLES:
                fechaFinSemanaLaborable = fechaInicioSemanaLaborable.plusDays(2);
                break;
            case JUEVES:
                fechaFinSemanaLaborable = fechaInicioSemanaLaborable.plusDays(1);
                break;
            case VIERNES:
                break;
            default:
                log.error("invalid start week day: {}", diaInicio);
                //TODO: lanzar excepción
                break;

        }

        periodoSemana = fechaInicioSemanaLaborable + "/" + fechaFinSemanaLaborable;
        List<String> semanasConsultar = new ArrayList<>();
        semanasConsultar.add(periodoSemana);

        LocalDate fechaInicioSiguienteSemana;
        LocalDate fechaFinSiguienteSemana;

        for (int i = 0; i < ultimoDiaLaborable; i++) {

            fechaInicioSiguienteSemana = fechaFinSemanaLaborable.plusDays(3);

            if (fechaInicioSiguienteSemana.isAfter(fechaFinMesLaborable)) {
                fechaInicioSiguienteSemana = fechaFinMesLaborable;
            }

            fechaFinSiguienteSemana = fechaInicioSiguienteSemana.plusDays(4);

            if (fechaFinSiguienteSemana.isAfter(fechaFinMesLaborable)) {
                fechaFinSiguienteSemana = fechaFinMesLaborable;
            }

            periodoSemana = fechaInicioSiguienteSemana + "/" + fechaFinSiguienteSemana;
            semanasConsultar.add(periodoSemana);

            fechaFinSemanaLaborable = fechaFinSiguienteSemana;

            if (fechaFinSiguienteSemana.isEqual(fechaFinMesLaborable)) {
                break;
            }
        }
        return semanasConsultar;
    }

    /**
     * Devuelve las imputaciones de los empleados para que sean consultadas
     *
     * @param originView            vista origen
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idManagerList         lista con los proyectos sobre los que se desea realizar la consulta
     * @param idRTList              lista con los ids de los Responsables Técnicos de la consulta
     * @param idProyectoList        lista con los ids de los Proyectos de la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @return ias, lista de imputaciones de actividad de los empleados
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de administrador
     */
    @Override
    public Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQuery(String originView,
                                                                                        List<Integer> idEmpleadoList,
                                                                                        Date fechaInicio,
                                                                                        Date fechaFin,
                                                                                        List<Integer> idManagerList,
                                                                                        List<Integer> idRTList,
                                                                                        List<Integer> idProyectoList,
                                                                                        List<Integer> idUnidadEjecucionList)
            throws IntranetException {

        List<IaImputacionesProyectos> ias = new ArrayList<>();
        List<Float> horasJornadas = new ArrayList<>();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (originView.equals(DIRECTOR)) {
            originView = ADMINISTRACION;
        }
        switch (originView) {
            case ADMINISTRACION:
                //Se comprueba que se tienen los roles de director o administración
                this.checkDirectorOrAdminPermissions();
                horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
                if (!idManagerList.isEmpty()) {
                    ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdsManager(idManagerList, fechaInicio, fechaFin);
                } else if (!idRTList.isEmpty()) {
                    ias = imputacionesProyectosRepository.getIAsByIdsRT(idRTList, fechaInicio, fechaFin);
                } else if (!idUnidadEjecucionList.isEmpty()) {
                    ias = imputacionesProyectosRepository.getIAsByExecutionUnit(idUnidadEjecucionList, fechaInicio, fechaFin);
                } else if (idEmpleadoList.isEmpty()) {
                    idEmpleadoList = empleadosRepository.getAllIdCiaEmpleadoActive();
                    ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
                } else {
                    ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
                }
                break;
            case MANAGER:
                //Se comprueba que se tiene el rol de manager
                this.checkManagerPermissions();
                horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
                if (idEmpleadoList.isEmpty()) {
                    List<Integer> listIdCiaManager = new ArrayList<>();
                    Integer idCiaManager = empleadoLogged.getIdCiaEmpleado(); //Id del manager
                    listIdCiaManager.add(idCiaManager);
                    idEmpleadoList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(listIdCiaManager);
                }
                if (idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()) {
                    ias = imputacionesProyectosRepository.getActivityAllocationRequestQuery(idEmpleadoList, fechaInicio, fechaFin);
                } else if (!idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()) {
                    ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProject(idEmpleadoList, fechaInicio, fechaFin, idProyectoList);
                } else if (idProyectoList.isEmpty()) {
                    ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idUnidadEjecucionList);
                } else {
                    ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProjectAndExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);
                }
                break;
            case RT:
                //Se comprueba que se tiene el rol responsable técnico
                this.checkRTPermissions();
                horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
                Integer idCiaRT = empleadoLogged.getIdCiaEmpleado(); //Id del RT
                ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdRT(fechaInicio, fechaFin, idCiaRT, idProyectoList, idEmpleadoList, idUnidadEjecucionList);
                break;
            case RC:
                //Se comprueba que se tiene el rol responsable comercial
                this.checkRCPermissions();
                horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
                Integer idCiaRC = empleadoLogged.getIdCiaEmpleado(); //Id del RC
                ias = imputacionesProyectosRepository.getIAsByRC(fechaInicio, fechaFin, idCiaRC, idProyectoList, idEmpleadoList, idUnidadEjecucionList);
                break;
            case VALIDADOR:
                //Se comprueba que se tiene el rol de validador
                this.checkValidatorPermissions();
                horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
                Integer idCiaValidador = SecurityUtils.getCurrentUserUidCia();
                if (idProyectoList.isEmpty()) {
                    idProyectoList = proyectoRepository.findIdsProyectosByValidator(idCiaValidador);
                }
                ias = imputacionesProyectosRepository.getActivityAllocationRequestByValidador(fechaInicio, fechaFin, idCiaValidador, idProyectoList, idEmpleadoList, idUnidadEjecucionList);
                break;
            default:
                break;
        }
        return getMap(ias, horasJornadas, fechaInicio, fechaFin);
    }
//    NO UTILIZADO
//    @Override
//    public Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryAdmin(List<Integer> idEmpleadoList,
//                                                                                             Date fechaInicio,
//                                                                                             Date fechaFin,
//                                                                                             List<Integer> idManagerList,
//                                                                                             List<Integer> idRTList,
//                                                                                             List<Integer> idUnidadEjecucionList)
//            throws IntranetException {
//
//        //Se comprueba que se tienen los roles necesarios de director o administrador
//        this.checkDirectorOrAdminPermissions();
//
//        List<Float> horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
//
//
//        List<IaImputacionesProyectos> ias;
//
//        if (!idManagerList.isEmpty()) {
//            ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdsManager(idManagerList, fechaInicio, fechaFin);
//        } else if (!idRTList.isEmpty()) {
//            ias = imputacionesProyectosRepository.getIAsByIdsRT(idRTList, fechaInicio, fechaFin);
//        } else if (!idUnidadEjecucionList.isEmpty()) {
//            ias = imputacionesProyectosRepository.getIAsByExecutionUnit(idUnidadEjecucionList, fechaInicio, fechaFin);
//        } else if (idEmpleadoList.isEmpty()) {
//            idEmpleadoList = empleadosRepository.getAllIdCiaEmpleadoActive();
//            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
//        } else {
//            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
//        }
//        return getMap(ias, horasJornadas, fechaInicio, fechaFin);
//
//    }

    /**
     * Consulta el estado de las validaciones de las IAs por managers
     *
     * @return una lista de managers con sus empleados y sus periodos de imputaciones y sus repectivos estados.
     * @Param fechaInicio desde donde empezamos a buscar
     * @Param fechaFin donde terminamos de buscar
     * @Param idManager una lista con los id del empleado para buscar donde es manager
     **/
    @Override
    public List<EstadoValidacionManagerDTO> getValidationsManagers(Date fechaInicio, Date fechaFin, List<Integer> idManager) throws IntranetException {

        //Se comprueba que se tienen los roles necesarios
        this.checkAdminPermissions();

        Set<EmEmpleados> ManagersList = periodoImputacionesRepository.getManagersStatusValidations(fechaInicio, fechaFin, idManager);
        List<EstadoValidacionManagerDTO> listaManager = new ArrayList<>();
        //creamos el manager
        for (EmEmpleados manager : ManagersList) {
            EstadoValidacionManagerDTO managerValidador = new EstadoValidacionManagerDTO();
            managerValidador.setIdCiaEmpleado(manager.getIdCiaEmpleado());
            managerValidador.setNombre(manager.getNombre() + " " + manager.getPrimerApellido() + " " + manager.getSegundoApellido());
            //creamos la lista de empleados con sus periodos
            List<EmpleadoPeriodoDTO> empleadosPeriodosList = new ArrayList<>();
            //seleccionamos los los empleados del manager
            Set<EmEmpleados> empleadosList = periodoImputacionesRepository.getIdCiaEmpleadoPeriodoImputacion(fechaInicio, fechaFin, manager.getIdCiaEmpleado());

            for (EmEmpleados empleado : empleadosList) {
                //consultamos los periodo del empleado
                List<IaPeriodoImputaciones> periodos = periodoImputacionesRepository.getPeriodoByEmpleado(fechaInicio, fechaFin, empleado.getIdCiaEmpleado());
                EmpleadoPeriodoDTO emp = new EmpleadoPeriodoDTO();
                emp.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
                emp.setNombre(empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido());
                //creamos la lista de periodo y sus estados
                LinkedHashSet<PeriodoDTO> periodosList = new LinkedHashSet<>();
                for (IaPeriodoImputaciones periodo : periodos) {
                    PeriodoDTO periodoEmpleado = new PeriodoDTO();
                    periodoEmpleado.setPeriodo(this.formatDate(periodo.getFechaInicio()) + " - " + this.formatDate(periodo.getFechaFin()));
                    periodoEmpleado.setEstado(periodo.getEstadoImputacion().getNombre());
                    periodosList.add(periodoEmpleado);
                }
                //seteamos la lista de periodos del empleado
                List<PeriodoDTO> listPeriodos = new ArrayList<PeriodoDTO>(periodosList);
                emp.setPeriodos(listPeriodos);
                //agregamos al empleado a la lista de empleados
                empleadosPeriodosList.add(emp);
            }
            //seteamos la lista de empleados al manager
            managerValidador.setEmpleados(empleadosPeriodosList);
            //agregamos al manager en la lista de managers
            listaManager.add(managerValidador);
        }
        return listaManager;

    }

    /**
     * Método para devolver una lista de periodos de validaciones en un rango determinado
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde termina la búsqueda
     * @return una lista de string con los periodos
     **/
    @Override
    public LinkedHashSet<String> getPeriodosValidaciones(Date fechaInicio, Date fechaFin) {

        LinkedHashSet<String> list = new LinkedHashSet<>();

        List<IaPeriodoImputaciones> listaFechas = periodoImputacionesRepository.getPeridoFechas(fechaInicio, fechaFin);

        for (IaPeriodoImputaciones fecha : listaFechas) {
            String periodo = this.formatDate(fecha.getFechaInicio()) + " - " + this.formatDate(fecha.getFechaFin());
            list.add(periodo);
        }

        return list;
    }

    /**
     * Consulta el estado de las validaciones de las IAs por responsable técnicos
     *
     * @return una lista de RT con sus proyectos y sus periodos de imputaciones con su respectivo estado.
     * @Param fechaInicio desde donde empezamos a buscar
     * @Param fechaFin donde terminamos de buscar
     * @Param idRT una lista con los ids de los RT
     **/
    @Override
    public List<EstadoValidacionRTDTO> getValidationsRT(Date fechaInicio, Date fechaFin, List<Integer> idRT) throws IntranetException {

        List<EstadoValidacionRTDTO> listaRT = new ArrayList<>();
        Set<EmEmpleados> rtList = imputacionesProyectosRepository.getRTs(fechaInicio, fechaFin, idRT);

        //creamos al responsable técnico
        for (EmEmpleados rt : rtList) {
            EstadoValidacionRTDTO responsableT = new EstadoValidacionRTDTO();
            responsableT.setIdCiaEmpleado(rt.getIdCiaEmpleado());
            responsableT.setNombre(rt.getNombre() + " " + rt.getPrimerApellido() + " " + rt.getSegundoApellido());
            List<ProyectoPeriodoDTO> proyectos = new ArrayList<>();

            //obtenemos la lista de proyectos del RT
            Set<PrProyectos> listProyectos = imputacionesProyectosRepository.getProyectos(fechaInicio, fechaFin, responsableT.getIdCiaEmpleado());
            for (PrProyectos project : listProyectos) {
                ProyectoPeriodoDTO proyecto = new ProyectoPeriodoDTO();
                proyecto.setCodigo(project.getIdProyecto());
                proyecto.setNombre(project.getNombre());
                List<PeriodoDTO> periodos = new ArrayList<>();
                //obtenemos la lista de imputaciones del proyecto
                List<IaImputacionesProyectos> imputacionList = imputacionesProyectosRepository.getImputacionesProyecto(fechaInicio, fechaFin, proyecto.getCodigo());
                for (IaImputacionesProyectos imputacion : imputacionList) {
                    PeriodoDTO periodo = new PeriodoDTO();
                    periodo.setPeriodo(this.formatDate(imputacion.getPeriodoImputacion().getFechaInicio()) + " - " + this.formatDate(imputacion.getPeriodoImputacion().getFechaFin()));
                    periodo.setEstado(imputacion.getEstadoImputacion().getNombre().equals(VALIDADA) ? VALIDADA : PENDIENTE);
                    //recorremos la lista de periodos para comprobar que no exista un periodo igual pero con otro estado de validacion
                    if (!periodos.isEmpty()) {
                        for (int i = 0; i < periodos.size(); i++) {
                            if (periodos.get(i).getPeriodo().equals(periodo.getPeriodo())) {
                                if (!periodos.get(i).getEstado().equals(VALIDADA)) {
                                    periodo.setEstado(PENDIENTE);
                                    if (!periodos.contains(periodo)) periodos.add(periodo);
                                }
                            } else if (!periodos.contains(periodo)) {
                                periodos.add(periodo);
                            }
                        }
                    } else {
                        periodos.add(periodo);
                    }
                }
                //seteamos la lista de periodos al proyecto
                LinkedHashSet<PeriodoDTO> listaFinalPeriodos = new LinkedHashSet<>(periodos);
                proyecto.setPeriodos(listaFinalPeriodos);
                proyectos.add(proyecto);
                //seteamos la lista de proyectos al RT
                responsableT.setProyectos(proyectos);
            }
            //agregamos el RT a la lista de RT
            listaRT.add(responsableT);
        }
        return listaRT;
    }
//    NO UTILIZADO
//    @Override
//    public Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryManager(List<Integer> idEmpleadoList,
//                                                                                               Date fechaInicio,
//                                                                                               Date fechaFin,
//                                                                                               List<Integer> idProyectoList,
//                                                                                               List<Integer> idUnidadEjecucionList)
//            throws IntranetException {
//
//        //Se comprueba que se tienen los roles necesarios de manager
//        this.checkManagerPermissions();
//
//        List<Float> horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
//
//        List<IaImputacionesProyectos> ias;
//
//        if (idEmpleadoList.isEmpty()) {
//
//            EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
//
//            List<Integer> listIdCiaManager = new ArrayList<>();
//            Integer idCiaManager = empleadoLogged.getIdCiaEmpleado(); //Id del manager
//            listIdCiaManager.add(idCiaManager);
//
//            idEmpleadoList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(listIdCiaManager);
//        }
//
//        if (idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()) {
//            ias = imputacionesProyectosRepository.getActivityAllocationRequestQuery(idEmpleadoList, fechaInicio, fechaFin);
//        } else if (!idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()) {
//            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProject(idEmpleadoList, fechaInicio, fechaFin, idProyectoList);
//        } else if (idProyectoList.isEmpty()) {
//            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idUnidadEjecucionList);
//        } else {
//            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProjectAndExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);
//        }
//
//        return getMap(ias, horasJornadas, fechaInicio, fechaFin);
//
//    }

//    NO UTILIZADO
//    @Override
//    public Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryRT(List<Integer> idEmpleadoList,
//                                                                                          Date fechaInicio,
//                                                                                          Date fechaFin,
//                                                                                          List<Integer> idProyectoList,
//                                                                                          List<Integer> idUnidadEjecucionList)
//            throws IntranetException {
//
//        //Se comprueba que se tienen los roles necesarios
//        this.checkRTPermissions();
//        List<Float> horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
//
//        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
//        Integer idCiaRT = empleadoLogged.getIdCiaEmpleado(); //Id del RT
//
//        List<IaImputacionesProyectos> ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdRT(fechaInicio, fechaFin, idCiaRT, idProyectoList, idEmpleadoList, idUnidadEjecucionList);
//        return getMap(ias, horasJornadas, fechaInicio, fechaFin);
//    }

//    NO UTILIZADO
//    @Override
//    public Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryRC(List<Integer> idEmpleadoList, Date fechaInicio,
//                                                                                          Date fechaFin, List<Integer> idProyectoList,
//                                                                                          List<Integer> idUnidadEjecucionList)
//            throws IntranetException {
//        //Se comprueba que se tienen los roles necesarios
//        this.checkRCPermissions();
//
//        List<Float> horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
//
//        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
//        Integer idCiaRC = empleadoLogged.getIdCiaEmpleado(); //Id del RC
//
//        List<IaImputacionesProyectos> ias = imputacionesProyectosRepository.getIAsByRC(fechaInicio, fechaFin, idCiaRC, idProyectoList, idEmpleadoList, idUnidadEjecucionList);
//        return getMap(ias, horasJornadas, fechaInicio, fechaFin);
//    }

//    NO UTILIZADO
//    @Override
//    public Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryValidador(List<Integer> idEmpleadoList,
//                                                                                                 Date fechaInicio,
//                                                                                                 Date fechaFin,
//                                                                                                 List<Integer> idProyectoList,
//                                                                                                 List<Integer> idUnidadEjecucionList) throws IntranetException {
//        //Se comprueba que se tienen los roles necesarios de validador
//        this.checkValidatorPermissions();
//        List<Float> horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
//        List<IaImputacionesProyectos> ias;
//        Integer idCiaValidador = SecurityUtils.getCurrentUserUidCia();
//
//        if (idProyectoList.isEmpty()) {
//            idProyectoList = proyectoRepository.findIdsProyectosByValidator(idCiaValidador);
//        }
//
//        ias = imputacionesProyectosRepository.getActivityAllocationRequestByValidador(fechaInicio, fechaFin, idCiaValidador, idProyectoList, idEmpleadoList, idUnidadEjecucionList);
//        return getMap(ias, horasJornadas, fechaInicio, fechaFin);
//    }

    private Map<String, List<ImputacionesProyectoDTO>> getMap(List<IaImputacionesProyectos> imputacionesProyectos, List<Float> horasJornadas, Date fechaInicio, Date fechaFin) {

        Map<String, List<ImputacionesProyectoDTO>> mapa = new HashMap<>();
        List<Pair<Float, Integer>> horasImputadas;
        List<String> fechaImputacion;
        Float horasTotales;
        EmpleadosIaDTO emp;
        ImputacionesProyectoDTO impDto;
        List<IaImputacionesHoras> horasImp;

        for (IaImputacionesProyectos imp : imputacionesProyectos) {
            horasTotales = 0.0f;
            horasImputadas = new ArrayList<>();
            String clave = imp.getIdProyecto().toString();
            mapa.putIfAbsent(clave, new ArrayList<>());

            horasImp = imputacionesHorasRepository.getHorasImputadas(fechaInicio, fechaFin, imp.getIdTipoActividad(), imp.getPeriodoImputacion().getIdCiaEmpleado(), imp.getIdProyecto());
            fechaImputacion = imputacionesHorasRepository.getFechasImputacionByIdImputacionProyecto(fechaInicio, fechaFin, imp.getIdTipoActividad(), imp.getPeriodoImputacion().getIdCiaEmpleado(), imp.getIdProyecto());

            for (IaImputacionesHoras ih : horasImp) {
                horasImputadas.add(Pair.of(ih.getHorasImputadas(), ih.getImputacionProyecto().getIdEstadoImputacion()));
                horasTotales += ih.getHorasImputadas();

            }

            emp = new EmpleadosIaDTO();
            emp.setIdCiaEmpleado(imp.getPeriodoImputacion().getEmpleado().getIdCiaEmpleado());
            emp.setNombre(imp.getPeriodoImputacion().getEmpleado().getNombre());
            emp.setPrimerApellido(imp.getPeriodoImputacion().getEmpleado().getPrimerApellido());
            emp.setSegundoApellido(imp.getPeriodoImputacion().getEmpleado().getSegundoApellido());
            emp.setPuesto(imp.getPeriodoImputacion().getEmpleado().getPuesto().getNombre());
            emp.setOficina(imp.getPeriodoImputacion().getEmpleado().getOficina().getNombre());
            emp.setHorasImputadas(horasImputadas);
            emp.setActividad(imp.getTipoActividad().getNombre());
            emp.setFechaImputacion(fechaImputacion);
            emp.setHorasTotales(horasTotales);

            String nombreUE;
            if (imp.getProyecto().getIdUnidadEjecucion() == null)
                nombreUE = "Ninguna";
            else
                nombreUE = imp.getProyecto().getUnidadEjecucion().getNombre();

            impDto = new ImputacionesProyectoDTO(imp.getIdProyecto(),
                    imp.getProyecto().getCliente().getNombre(), imp.getProyecto().getNombre(),
                    nombreUE, emp, horasJornadas);

            if (!mapa.get(clave).contains(impDto))
                mapa.get(clave).add(impDto);
        }
        return mapa;
    }
//    NO UTILIZADO
//    @Override
//    public ModelAndView getConsultaAdminExcel(List<Integer> idEmpleadosList,
//                                              Date fechaInicio,
//                                              Date fechaFin,
//                                              List<Integer> idManagerList,
//                                              List<Integer> idRTList,
//                                              List<Integer> idUnidadEjecucionList,
//                                              List<String> managerAndRTNames,
//                                              HttpServletResponse response,
//                                              String userLogged)
//            throws IntranetException {
//
//        //Se comprueba que se tienen los roles necesarios de director o administrador
//        this.checkDirectorOrAdminPermissions();
//
//        Map<String, List<ImputacionesProyectoDTO>> result = getActivityAllocationRequestQueryAdmin(idEmpleadosList,
//                fechaInicio,
//                fechaFin,
//                idManagerList,
//                idRTList,
//                idUnidadEjecucionList);
//
//        String managerNames = managerAndRTNames.get(0).replace(",", ", ");
//        String rTNames = managerAndRTNames.get(1).replace(",", ", ");
//        Map<String, Object> mapaAuxiliar = new HashMap<>();
//        mapaAuxiliar.put(CONTENIDO_LITERAL, result);
//        mapaAuxiliar.put("fechaInicio", fechaInicio);
//        mapaAuxiliar.put("fechaFin", fechaFin);
//        mapaAuxiliar.put("managerNames", managerNames);
//        mapaAuxiliar.put("rTNames", rTNames);
//        mapaAuxiliar.put("admin", true);
//
//        String strFInicio = fechaInicio.toString();
//        String strFFin = fechaFin.toString();
//        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsConsultaAdmin" + strFInicio + "-" + strFFin + ".xlsx\"");
//
//        return new ModelAndView(consultaIAsExcelView, mapaAuxiliar);
//    }

//    NO UTILIZADO
//    @Override
//    public ModelAndView getConsultaManagerExcel(List<Integer> idEmpleadoList,
//                                                Date fechaInicio,
//                                                Date fechaFin,
//                                                List<Integer> idProyectoList,
//                                                List<Integer> idUnidadEjecucionList,
//                                                HttpServletResponse response,
//                                                String userLogged)
//            throws IntranetException {
//
//        //Se comprueba que se tienen los roles necesarios de manager
//        this.checkManagerPermissions();
//
//        Map<String, List<ImputacionesProyectoDTO>> result = getActivityAllocationRequestQueryManager(idEmpleadoList,
//                fechaInicio,
//                fechaFin,
//                idProyectoList,
//                idUnidadEjecucionList);
//
//        Map<String, Object> mapaAuxiliar = new HashMap<>();
//        mapaAuxiliar.put(CONTENIDO_LITERAL, result);
//        mapaAuxiliar.put("fechaInicio", fechaInicio);
//        mapaAuxiliar.put("fechaFin", fechaFin);
//
//        String strFInicio = fechaInicio.toString();
//        String strFFin = fechaFin.toString();
//        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsConsultaManager" + strFInicio + "-" + strFFin + ".xlsx\"");
//
//        return new ModelAndView(consultaIAsExcelView, mapaAuxiliar);
//    }

//    NO UTILIZADO
//    @Override
//    public ModelAndView getConsultaRTExcel(List<Integer> idEmpleadoList,
//                                           Date fechaInicio,
//                                           Date fechaFin,
//                                           List<Integer> idProyectoList,
//                                           List<Integer> idUnidadEjecucionList,
//                                           HttpServletResponse response,
//                                           String userLogged)
//            throws IntranetException {
//
//        //Se comprueba que se tienen los roles necesarios de responsable técnico
//        this.checkRTPermissions();
//
//        Map<String, List<ImputacionesProyectoDTO>> result = getActivityAllocationRequestQueryRT(idEmpleadoList,
//                fechaInicio,
//                fechaFin,
//                idProyectoList,
//                idUnidadEjecucionList);
//
//        Map<String, Object> mapaAuxiliar = new HashMap<>();
//        mapaAuxiliar.put(CONTENIDO_LITERAL, result);
//        mapaAuxiliar.put("fechaInicio", fechaInicio);
//        mapaAuxiliar.put("fechaFin", fechaFin);
//
//        String strFInicio = fechaInicio.toString();
//        String strFFin = fechaFin.toString();
//        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsConsultaRT" + strFInicio + "-" + strFFin + ".xlsx\"");
//
//        return new ModelAndView(consultaIAsExcelView, mapaAuxiliar);
//    }

//    NO UTILIZADO
//    @Override
//    public ModelAndView getConsultaRCExcel(List<Integer> idEmpleadoList,
//                                           Date fechaInicio,
//                                           Date fechaFin,
//                                           List<Integer> idProyectoList,
//                                           List<Integer> idUnidadEjecucionList,
//                                           HttpServletResponse response,
//                                           String userLogged)
//            throws IntranetException {
//
//        //Se comprueba que se tienen los roles necesarios de responsable técnico
//        this.checkRCPermissions();
//
//        Map<String, List<ImputacionesProyectoDTO>> result = getActivityAllocationRequestQueryRC(idEmpleadoList,
//                fechaInicio,
//                fechaFin,
//                idProyectoList,
//                idUnidadEjecucionList);
//
//        Map<String, Object> mapaAuxiliar = new HashMap<>();
//        mapaAuxiliar.put(CONTENIDO_LITERAL, result);
//        mapaAuxiliar.put("fechaInicio", fechaInicio);
//        mapaAuxiliar.put("fechaFin", fechaFin);
//
//        String strFInicio = fechaInicio.toString();
//        String strFFin = fechaFin.toString();
//        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsConsultaRC" + strFInicio + "-" + strFFin + ".xlsx\"");
//
//        return new ModelAndView(consultaIAsExcelView, mapaAuxiliar);
//    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de las consultas de imputaciones
     *
     * @param originView            vista origen
     * @param idEmpleadosList       lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idManagerList         lista con los proyectos sobre los que se desea realizar la consulta
     * @param idRTList              lista con los ids de los Responsables Técnicos de la consulta
     * @param idProyectoList        lista con los ids de los Proyectos de la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @param managerAndRTNames     lista de los nombres de manager y rt
     * @return modelandview, excel con la consulta
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de administrador
     */
    @Override
    public ModelAndView getConsultaExcel(String originView,
                                         List<Integer> idEmpleadosList,
                                         Date fechaInicio,
                                         Date fechaFin,
                                         List<Integer> idManagerList,
                                         List<Integer> idRTList,
                                         List<Integer> idProyectoList,
                                         List<Integer> idUnidadEjecucionList,
                                         List<String> managerAndRTNames,
                                         HttpServletResponse response,
                                         String userLogged)
            throws IntranetException {

        Map<String, List<ImputacionesProyectoDTO>> result = getActivityAllocationRequestQuery(
                originView,
                idEmpleadosList,
                fechaInicio,
                fechaFin,
                idManagerList,
                idRTList,
                idProyectoList,
                idUnidadEjecucionList);

        Map<String, Object> mapaAuxiliar = new HashMap<>();
        mapaAuxiliar.put(CONTENIDO_LITERAL, result);
        mapaAuxiliar.put(FECHA_INICIO, fechaInicio);
        mapaAuxiliar.put(FECHA_FIN, fechaFin);
        if (originView.equals(DIRECTOR) || originView.equals(ADMINISTRACION)) {
            String managerNames = managerAndRTNames.get(0).replace(",", ", ");
            String rTNames = managerAndRTNames.get(1).replace(",", ", ");
            mapaAuxiliar.put(MANAGER_NAMES, managerNames);
            mapaAuxiliar.put(RT_NAMES, rTNames);
        }
        mapaAuxiliar.put(originView, true);
        String strFInicio = fechaInicio.toString();
        String strFFin = fechaFin.toString();
        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsConsulta" + originView + strFInicio + "-" + strFFin + FORMATO_EXCEL);

        return new ModelAndView(consultaIAsExcelView, mapaAuxiliar);
    }

    /**
     * Exportacion excel de los estado de las validaciones de RT y managers
     **/
    @Override
    public ModelAndView getStatusValidationsExcel(Date fechaInicio, Date fechaFin,
                                                  List<Integer> idManager, List<Integer> idRT,
                                                  HttpServletResponse response, String userLogged) throws IntranetException {

        //check de permisos de administrador
        this.checkAdminPermissions();

        String fechaIni = this.formatDate(fechaInicio);
        String fechaF = this.formatDate(fechaFin);
        Map<String, Object> mapaAuxiliar = new HashMap<>();

        mapaAuxiliar.put(FECHA_INICIO, fechaIni);
        mapaAuxiliar.put(FECHA_FIN, fechaF);

        if (idManager.isEmpty() && !idRT.isEmpty()) {
            List<EstadoValidacionRTDTO> rtList = this.getValidationsRT(fechaInicio, fechaFin, idRT);
            mapaAuxiliar.put(LISTA_RTS, rtList);

        } else if (idRT.isEmpty() && !idManager.isEmpty()) {
            List<EstadoValidacionManagerDTO> managerList = this.getValidationsManagers(fechaInicio, fechaFin, idManager);
            mapaAuxiliar.put(LISTA_MANAGERS, managerList);

        } else if (idManager.isEmpty() && idRT.isEmpty()) {
            List<EstadoValidacionRTDTO> rtList = this.getValidationsRT(fechaInicio, fechaFin, idRT);
            List<EstadoValidacionManagerDTO> managerList = this.getValidationsManagers(fechaInicio, fechaFin, idManager);
            mapaAuxiliar.put(LISTA_RTS, rtList);
            mapaAuxiliar.put(LISTA_MANAGERS, managerList);
        }

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsConsultaEstadoValidaciones" + fechaIni + "-" + fechaF + FORMATO_EXCEL);

        return new ModelAndView(consultaIAsEstadoValidacionesExcelView, mapaAuxiliar);


    }
//    NO UTILIZADO
//    @Override
//    public ModelAndView exportConsultaValidador(List<Integer> idEmpleadoList, Date fechaInicio,
//                                                Date fechaFin, List<Integer> idProyectoList,
//                                                List<Integer> idUnidadEjecucionList, HttpServletResponse response) throws IntranetException {
//
//        //Se comprueba que se tienen los roles necesarios de validador
//        this.checkValidatorPermissions();
//
//        String fechaIni = this.formatDate(fechaInicio);
//        String fechaF = this.formatDate(fechaFin);
//        Map<String, Object> mapaAuxiliar = new HashMap<>();
//
//        Map<String, List<ImputacionesProyectoDTO>> result = this.getActivityAllocationRequestQueryValidador(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);
//
//        mapaAuxiliar.put(CONTENIDO_LITERAL, result);
//        mapaAuxiliar.put("fechaInicio", fechaInicio);
//        mapaAuxiliar.put("fechaFin", fechaFin);
//
//        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsConsultaValidador" + fechaIni + "-" + fechaF + ".xlsx\"");
//
//        return new ModelAndView(consultaIAsExcelView, mapaAuxiliar);
//    }

    //////////////////////////////////////////////// Checks \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para comprobar si el empleado tiene rol de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkAdminPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de manager
     *
     * @throws IntranetException cuando no tiene permisos de manager
     */
    private void checkManagerPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_MANAGER.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not manager role or admin role ", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de Jefe Proyecto o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de Jefe Proyecto ni de administrador
     */
    private void checkRTPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not manager role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el usuario tiene rol de responsable comercial
     **/
    private void checkRCPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not RC role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de director o de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkDirectorOrAdminPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not manager role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    private void checkValidatorPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_VALIDADOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error("[{}] - User has not PL role or validator role or admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para formatear las fechas
     **/
    private String formatDate(Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        String result = formato.format(fecha);
        return result;
    }
    /////////////////////////////////////////Migración////////////////////////////////////////////////////////

    /**
     * Servicio para iniciar la migración de imputaciones de V2. Para la migración se cogen los periodos de imputación
     * de 1 en 1 y para ese periodo se revisan los proyectos imputados y se migran y después las horas imputadas en ese
     * periodo. Este servicio genera un script SQL con los INSERTS necesarios para poder cargar los datos de imputaciones
     * antiguos en las nuevas tablas
     * Para poder ejecutar este servicio, es necesario que el empleado sea ADMINISTRADOR
     *
     * @return 0 si la operación se completa sin excepciones
     * @throws IntranetException cuando el usuario no tiene autorización para iniciar la migración de los datos
     */
    @Override
    public Integer migrarDatosV2() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();

//        if (empleadoLogged.getRoles().stream().filter(
//                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
//            log.info("[{}] - Employee has not admin role, can not start ias migration", userLoggedIn);
//            throw new IntranetException(UNAUTHORIZED_ROL);
//        }

        log.info("[{}] - Started migration of ias from V2", userLoggedIn);

        userLoggedIn = "FUTURE SPACE";

        long numeroPeriodos;
        try {

            Query query = entityManager.createNativeQuery("SELECT COUNT(*) FROM EM_PERIODO_IMPUTACIONES");

            numeroPeriodos = ((BigInteger) query.getSingleResult()).longValue();


        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

        log.info("[{}] - {} Regiters of ia periods", userLoggedIn, numeroPeriodos);

        TypedQuery<EmPeriodoImputaciones> queryPeriodos = entityManager.createQuery("" +
                        "SELECT e FROM EmPeriodoImputaciones e",
                EmPeriodoImputaciones.class);


        FileWriter fichero = null;
        PrintWriter pw = null;

        StopWatch st = new StopWatch();

        try {
            EmPeriodoImputaciones periodo;

            // Creación del fichero sql para la migración
            fichero = new FileWriter(env.getProperty("fichero.migracion"));
            pw = new PrintWriter(fichero);

            pw.println("-- Migracion imputaciones V2");
            pw.println("USE INTRANET_V3_V2_MIGRA;");
            pw.println("START TRANSACTION;");

            //Date format para la fecha alta
            String pattern = "yyyy-MM-dd HH:mm:ss";
            DateFormat df = new SimpleDateFormat(pattern);
            StringBuilder queryBuilder;

            st.start();

            //Revisar periodo a periodo
            for (int indexPeriodo = 0; indexPeriodo < numeroPeriodos; indexPeriodo++) {

                queryBuilder = new StringBuilder();

                log.info("[{}] - Started IA {} of {}", userLoggedIn, indexPeriodo, numeroPeriodos);

                queryPeriodos.setMaxResults(1);
                queryPeriodos.setFirstResult(indexPeriodo);

                //Obtener un periodo, los datos del empleado y rellenar la tabla de IA_PERIODO_IMPUTACION

                periodo = queryPeriodos.getSingleResult();

                try {
                    Integer usuarioAlta;
                    //Si el usuario de alta no tiene puesto el codigo de empleado, se pone revisando el codigo de la imputacion
                    try {
                        usuarioAlta = Integer.parseInt(periodo.getUsuarioAlta());
                    } catch (Exception e) {
                        usuarioAlta = periodo.getId().getIdEmpleado();
                    }

                    queryBuilder.append(INSERT_PERIODO_IA).append(periodo.getId().getIdEmpleado())
                            .append(SEPARADOR).append(periodo.getId().getFechaInicio()).append(SEPARADOR)
                            .append(periodo.getId().getFechaFin()).append(SEPARADOR).append(this.getIdEstadoIa(periodo.getEstado()))
                            .append(SEPARADOR).append(usuarioAlta).append(SEPARADOR)
                            .append(df.format(periodo.getFechaAlta())).append(SEPARADOR).append(FUTURE_SPACE_ID_CIA)
                            .append(CURRENT_TIMESTAMP).append(";");

                    pw.println(queryBuilder);

                    queryBuilder = new StringBuilder();

                    queryBuilder.append("SET @idPeriodo = (SELECT idPeriodoImputacion FROM IA_PERIODO_IMPUTACIONES WHERE ")
                            .append("idCiaEmpleado = '").append(periodo.getId().getIdEmpleado()).append("' AND fechaInicio = '")
                            .append(periodo.getId().getFechaInicio()).append("' AND fechaFin = '").append(periodo.getId().getFechaFin())
                            .append("');");
                    pw.println(queryBuilder);

                    //Migrar los proyectos imputados
                    this.migrarProyectosImputados(periodo, pw, df, userLoggedIn);
                    //Migrar las horas imputadas
                    this.migrarHorasImputadas(periodo, pw, df, userLoggedIn);

                } catch (Exception e) {
                    log.error("[{}] - Imputed period can not be migrated. Employee {}, date {} - {}",
                            userLoggedIn, periodo.getId().getIdEmpleado(),
                            periodo.getId().getFechaInicio(), periodo.getId().getFechaFin());
                    log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                    errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));

                }

                log.debug("[{}] - Period {} - {} ms", userLoggedIn, indexPeriodo, st.getTime());
            }
            pw.println("COMMIT;");

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
        }

        try {
            if (null != fichero)
                fichero.close();
            if (null != pw)
                pw.close();
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
        }

        log.debug("[{}] - Total elapsed time - {} ms", userLoggedIn, st.getTime());
        return 0;
    }

    /**
     * Método para migrar los proyectos imputados de un determinado periodo
     *
     * @param periodo el objeto EmPeriodoImputaciones del modelo de v2
     * @param pw      el objeto para escribir en el fichero
     * @param df      el objeto para dar formato a las fechas de alta
     */
    public void migrarProyectosImputados(EmPeriodoImputaciones periodo, PrintWriter pw, DateFormat df, String userLoggedIn) {

        TypedQuery<EmProyectosImputados> queryProyectos = entityManager.createQuery(
                "SELECT e FROM EmProyectosImputados AS e WHERE e.id.idEmpleado = '" + periodo.getId().getIdEmpleado().toString()
                        + "' AND e.id.fechaInicio ='" + periodo.getId().getFechaInicio().toString() + "' AND e.id.fechaFin =' " +
                        periodo.getId().getFechaFin().toString() + "'", EmProyectosImputados.class);

        List<EmProyectosImputados> proyectosImputados;
        //Date format para la fecha alta

        proyectosImputados = queryProyectos.getResultList();
        log.info("[{}] - {} imputed projects", userLoggedIn, proyectosImputados.size());

        List<Integer> tiposActividad;
        TypedQuery<Integer> queryImputacionesHoras;

        StringBuilder queryBuilder = new StringBuilder();
        queryBuilder.append(INSERT_IA_PROYECTO);

        for (EmProyectosImputados proyectoImputado : proyectosImputados) {

            queryImputacionesHoras = entityManager.createQuery(
                    "SELECT DISTINCT e.id.idTipoActividad FROM EmImputacionesHoras AS e WHERE e.id.idEmpleado = '" +
                            proyectoImputado.getId().getIdEmpleado().toString() + "' AND e.id.fechaInicio='" +
                            proyectoImputado.getId().getFechaInicio().toString() + "' AND e.id.fechaFin=' " +
                            proyectoImputado.getId().getFechaFin().toString() + "' AND e.id.idProyecto= '" +
                            proyectoImputado.getId().getIdProyecto() + " '", Integer.class);

            tiposActividad = queryImputacionesHoras.getResultList();


            for (Integer tipoActividad : tiposActividad) {

                try {
                    Integer usuarioAlta;
                    try {
                        usuarioAlta = Integer.parseInt(proyectoImputado.getUsuarioAlta());
                    } catch (Exception e) {
                        usuarioAlta = periodo.getId().getIdEmpleado();
                    }

                    queryBuilder.append("((SELECT @idPeriodo)").append(",'")
                            .append(proyectoImputado.getId().getIdProyecto()).append(SEPARADOR)
                            .append(tipoActividad).append(SEPARADOR).append(this.getIdEstadoIa(proyectoImputado.getEstado()))
                            .append("',");

                    if (proyectoImputado.getObservaciones() == null) {
                        queryBuilder.append(" NULL,");
                    } else {
                        queryBuilder.append("'").append(proyectoImputado.getObservaciones()).append("',");
                    }

                    if (proyectoImputado.getIdEmpleadoValidador() == null) {
                        queryBuilder.append(" NULL,");
                    } else {
                        queryBuilder.append("'").append(proyectoImputado.getIdEmpleadoValidador()).append("',");
                    }
                    queryBuilder.append("'").append(df.format(proyectoImputado.getFechaAlta())).append(SEPARADOR)
                            .append(usuarioAlta).append(SEPARADOR)
                            .append(FUTURE_SPACE_ID_CIA).append(CURRENT_TIMESTAMP).append(",");

                } catch (Exception e) {
                    log.error("[{}] - Imputed project can not be migrated. Employee {}, date {} - {}, project {}",
                            userLoggedIn, proyectoImputado.getId().getIdEmpleado(),
                            proyectoImputado.getId().getFechaInicio(), proyectoImputado.getId().getFechaFin(),
                            proyectoImputado.getId().getIdProyecto());
                    log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                    errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));

                }

            }
        }
        if (queryBuilder.toString().length() == INSERT_IA_PROYECTO.length()) {
            return;
        }

        queryBuilder.replace(queryBuilder.length() - 1, queryBuilder.length(), ";");
        pw.println(queryBuilder);

    }

    /**
     * Método para migrar las horas imputadas de un determinado periodo
     *
     * @param periodo el objeto EmPeriodoImputaciones del modelo de v2
     * @param pw      el objeto para escribir en el fichero
     * @param df      el objeto para dar formato a las fechas de alta
     */
    public void migrarHorasImputadas(EmPeriodoImputaciones periodo, PrintWriter pw, DateFormat df,
                                     String userLoggedIn) {
        TypedQuery<EmImputacionesHoras> queryHoras = entityManager.createQuery(
                "SELECT e FROM EmImputacionesHoras AS e WHERE e.id.idEmpleado = '" + periodo.getId().getIdEmpleado().toString()
                        + "' AND e.id.fechaInicio ='" + periodo.getId().getFechaInicio().toString() + "' AND e.id.fechaFin =' " +
                        periodo.getId().getFechaFin().toString() + "'", EmImputacionesHoras.class);

        List<EmImputacionesHoras> horasImputadas;

        horasImputadas = queryHoras.getResultList();
        log.info("[{}] - {} imputed hours", userLoggedIn, horasImputadas.size());

        StringBuilder queryBuilder = new StringBuilder();
        queryBuilder.append(INSERT_HORAS_IA);

        for (EmImputacionesHoras imputacionHora : horasImputadas) {

            try {

                Integer usuarioAlta;
                try {
                    usuarioAlta = Integer.parseInt(imputacionHora.getUsuarioAlta());
                } catch (Exception e) {
                    usuarioAlta = periodo.getId().getIdEmpleado();
                }

                queryBuilder.append("((SELECT idImputacionProyecto FROM IA_IMPUTACIONES_PROYECTO WHERE idPeriodoImputacion =")
                        .append("(SELECT @idPeriodo) ").append("AND idProyecto =").append(imputacionHora.getId().getIdProyecto())
                        .append(" AND idTipoActividad =").append(imputacionHora.getId().getIdTipoActividad()).append("),'")
                        .append(imputacionHora.getId().getFechaActividad()).append(SEPARADOR).append(imputacionHora.getNumeroHoras())
                        .append(SEPARADOR).append(usuarioAlta).append(SEPARADOR)
                        .append(df.format(imputacionHora.getFechaAlta())).append(SEPARADOR).append(FUTURE_SPACE_ID_CIA)
                        .append(CURRENT_TIMESTAMP).append(",");


            } catch (Exception e) {
                log.error("[{}] - Imputed hours can not be migrated. Employee {}, date {}, project {}, activity {} ",
                        userLoggedIn, imputacionHora.getId().getIdEmpleado(),
                        imputacionHora.getId().getFechaActividad(), imputacionHora.getId().getIdProyecto(),
                        imputacionHora.getId().getIdTipoActividad());
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));

            }

        }
        if (queryBuilder.toString().length() == INSERT_HORAS_IA.length()) {
            return;
        }
        queryBuilder.replace(queryBuilder.length() - 1, queryBuilder.length(), ";");
        pw.println(queryBuilder);

    }

    private Integer getIdEstadoIa(String estado) {
        switch (estado) {
            case "C":
                return 2;
            case "V":
                return 3;
            case "P":
                return 1;
            case "R":
                return 4;
            case "M":
                return 5;
            default:
                return 6;
        }
    }
}
