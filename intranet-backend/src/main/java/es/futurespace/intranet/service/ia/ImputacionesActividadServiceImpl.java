package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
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
import es.futurespace.intranet.repository.ia.ImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.TipoProyectoRepository;
import es.futurespace.intranet.repository.mantenimiento.TiposActividadRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.fichajes.FichajesCron;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.DateUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.ia.ImputacionesUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.Constants.*;
import static es.futurespace.intranet.utils.enums.ErroresEnum.EMPLOYEE_NOT_FOUND;

/**
 * The type Imputaciones actividad service.
 */
@Service
@Log4j2
public class ImputacionesActividadServiceImpl implements ImputacionesActividadService {
    /**
     * The Imputaciones mes.
     */
    List<ImputacionesMesDTO> imputacionesMes = new ArrayList<>();
    private final CalendarioService calendarioService;
    private final PeriodoImputacionesRepository periodoImputacionesRepository;
    private final ImputacionesProyectosRepository imputacionesProyectosRepository;
    private final IaImputacionesHorasRepository imputacionesHorasRepository;
    private final EmpleadosRepository empleadosRepository;
    private final ValidadoresRepository validadoresRepository;
    private final ProyectoRepository proyectosRepository;
    private final CalendarioRepository calendarioRepository;
    private final TiposActividadRepository tiposActividadRepository;
    private final TipoProyectoRepository tipoProyectoRepository;
    private final ProyectoRepository proyectoRepository;
    private final ConsultaIAsExcelView consultaIAsExcelView;
    private final CtEstadosImputacionesRepository ctEstadosImputacionesRepository;
    private final InformesProductividadExcelView informesProductividadExcelView;
    private final ConsultaEstadoExcelView consultaEstadoExcelView;
    private final ConsultaIAsEstadoValidacionesExcelView consultaIAsEstadoValidacionesExcelView;
    private final EmailService emailService;

    /**
     * Instantiates a new Imputaciones actividad service.
     *
     * @param calendarioService                      the calendario service
     * @param periodoImputacionesRepository          the periodo imputaciones repository
     * @param imputacionesProyectosRepository        the imputaciones proyectos repository
     * @param imputacionesHorasRepository            the imputaciones horas repository
     * @param empleadosRepository                    the empleados repository
     * @param validadoresRepository                  the validadores repository
     * @param proyectosRepository                    the proyectos repository
     * @param calendarioRepository                   the calendario repository
     * @param tiposActividadRepository               the tipos actividad repository
     * @param tipoProyectoRepository                 the tipo proyecto repository
     * @param consultaIAsExcelView                   the consulta i as excel view
     * @param informesProductividadExcelView         the informes productividad excel view
     * @param consultaEstadoExcelView                the consulta estado excel view
     * @param proyectoRepository                     the proyecto repository
     * @param ctEstadosImputacionesRepository        the ct estados imputaciones repository
     * @param consultaIAsEstadoValidacionesExcelView the consulta i as estado validaciones excel view
     * @param emailService                           the email service
     */
    @Autowired
    public ImputacionesActividadServiceImpl(CalendarioService calendarioService,
                                            PeriodoImputacionesRepository periodoImputacionesRepository,
                                            ImputacionesProyectosRepository imputacionesProyectosRepository,
                                            IaImputacionesHorasRepository imputacionesHorasRepository,
                                            EmpleadosRepository empleadosRepository,
                                            ValidadoresRepository validadoresRepository, ProyectoRepository proyectosRepository,
                                            CalendarioRepository calendarioRepository,
                                            TiposActividadRepository tiposActividadRepository,
                                            TipoProyectoRepository tipoProyectoRepository,
                                            ConsultaIAsExcelView consultaIAsExcelView,
                                            InformesProductividadExcelView informesProductividadExcelView,
                                            ConsultaEstadoExcelView consultaEstadoExcelView,
                                            ProyectoRepository proyectoRepository,
                                            CtEstadosImputacionesRepository ctEstadosImputacionesRepository,
                                            ConsultaIAsEstadoValidacionesExcelView consultaIAsEstadoValidacionesExcelView, EmailService emailService) {

        this.calendarioService = calendarioService;
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.empleadosRepository = empleadosRepository;
        this.validadoresRepository = validadoresRepository;
        this.proyectosRepository = proyectosRepository;
        this.calendarioRepository = calendarioRepository;
        this.tiposActividadRepository = tiposActividadRepository;
        this.tipoProyectoRepository = tipoProyectoRepository;
        this.consultaIAsExcelView = consultaIAsExcelView;
        this.informesProductividadExcelView = informesProductividadExcelView;
        this.consultaEstadoExcelView = consultaEstadoExcelView;
        this.ctEstadosImputacionesRepository = ctEstadosImputacionesRepository;
        this.proyectoRepository = proyectoRepository;
        this.consultaIAsEstadoValidacionesExcelView = consultaIAsEstadoValidacionesExcelView;
        this.emailService = emailService;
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

            // Si no se indican tipos de actividad, se devuelve la lista completa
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
                        String estadoAux = PENDIENTE_STR;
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
                                    horas = imputacionesHorasRepository.obtenerTotalHorasPorImputacionProyecto(imputacionProyecto.getIdImputacionProyecto());
                                } else {
                                    IaPeriodoImputaciones finalPeriodoImputacion = periodoImputacion;
                                    imputacionProyectos = imputacionesProyecto.stream().filter(imputacion -> imputacion.getIdProyecto().equals(imputacionProyecto.getIdProyecto())
                                            && imputacion.getIdPeriodoImputacion().equals(finalPeriodoImputacion.getIdPeriodoImputacion())).collect(Collectors.toList());
                                    idsImputacionProyecto = new ArrayList<>();
                                    for (IaImputacionesProyectos imputacion : imputacionProyectos) {
                                        idsImputacionProyecto.add(imputacion.getIdImputacionProyecto());
                                    }
                                    horas = imputacionesHorasRepository.obtenerTotalHorasPorRangoImputacionProyectos(idsImputacionProyecto);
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
                iaImputacionesProyectosDTO.setHoras(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyecto(imputacionProyecto.getIdImputacionProyecto()));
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
                iaImputacionesProyectosDTO.setHoras(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyecto(imputacionProyecto.getIdImputacionProyecto()));
                iaImputacionesProyectosDTOS.add(iaImputacionesProyectosDTO);
            }
            iaPorSemanaDTO.setImputacionesProyectos(iaImputacionesProyectosDTOS);
            return iaPorSemanaDTO;
        } catch (Exception e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * Validate imputacion actividad dto.
     *
     * @param imputacionActividadDTO the imputacion actividad dto
     * @param controlVista           the control vista
     * @throws IntranetException the intranet exception
     */
    public void validateImputacionActividadDTO(ImputacionActividadDTO imputacionActividadDTO, Integer controlVista) throws IntranetException {

        AtomicReference<Boolean> imputationDisabled = new AtomicReference<>(false);

        if (controlVista == 1) {
            validateImputacionActividadDTOControlVista1(imputacionActividadDTO);
        } else if (controlVista == 2) {
            validateImputacionActividadDTOControlVista2(imputacionActividadDTO);
        } else {
            //validarFechasImputacion(imputacionActividadDTO);

            //Comprobación de que no se ha imputado a un proyecto fuera de fecha de garantía o fuera de fecha fin en su defecto
            List<ImputacionDTO> listImputaciones = imputacionActividadDTO.getImputaciones();

            if (listImputaciones != null && !listImputaciones.isEmpty()) {
                listImputaciones.forEach(imputacion -> {
                    PrProyectos proyecto = proyectoRepository.findProyectoById(imputacion.getIdProyecto());
                    java.util.Date today = Calendar.getInstance().getTime();

                    if (proyecto.getFechaGarantia() != null) {
                        if (today.after(proyecto.getFechaGarantia())) {
                            imputationDisabled.set(true);
                        }
                    } else {
                        if (proyecto.getFechaFin() != null && today.after(proyecto.getFechaFin())) {
                            imputationDisabled.set(true);
                        }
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
            validarImputacion(imputacion);
        }
    }

    private void validateImputacionActividadDTOControlVista1(ImputacionActividadDTO imputacionActividadDTO)
            throws IntranetException {

        // Comprueba que el usuario que imputa sea el mismo que el que se va a imputar
        if (SecurityUtils.getCurrentUserUidCia().intValue() != imputacionActividadDTO.getIdCiaEmpleado().intValue()) {
            throw new IntranetException(SecurityUtils.getCurrentUserLogin() + "(" + SecurityUtils.getCurrentUserUidCia() + ")" +
                    LogConstants.LOG_NOT_IMP_ID + imputacionActividadDTO.getIdCiaEmpleado());
        }

        // Comprueba que las fechas introducidas son el lunes y el domingo de esa misma semana
        // Get calendar set to current date and time
        Calendar c = Calendar.getInstance();
        c.setTime(imputacionActividadDTO.getFechaInicio());
        c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        Date lunesActual = new Date(c.getTime().getTime());
        c.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        Date domingoActual = new Date(c.getTime().getTime());

        log.info(LogConstants.LOG_LUNES_SEMANA + lunesActual + LogConstants.LOG_DOMINGO_SEMANA + domingoActual);
        log.info(LogConstants.LOG_LUNES_IMPUTADO + imputacionActividadDTO.getFechaInicio() +
                LogConstants.LOG_DOMINGO_IMPUTADO + imputacionActividadDTO.getFechaFin());

        if (!(imputacionActividadDTO.getFechaInicio().toString().equals(lunesActual.toString()) && imputacionActividadDTO.getFechaFin().toString().equals(domingoActual.toString()))) {
            throw new IntranetException(SecurityUtils.getCurrentUserLogin() + LogConstants.LOG_ERROR_VALIDAR_FECHAS +
                    LogConstants.LOG_FECHA_INICIO + imputacionActividadDTO.getFechaInicio() +
                    LogConstants.LOG_FECHA_FIN + imputacionActividadDTO.getFechaFin());
        }
    }

    private void validateImputacionActividadDTOControlVista2(ImputacionActividadDTO imputacionActividadDTO) throws IntranetException {
        // Comprueba que las fechas introducidas son el lunes y el domingo de esa misma semana
        // Get calendar set to current date and time
        Calendar c = Calendar.getInstance();
        c.setTime(imputacionActividadDTO.getFechaInicio());
        c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        Date lunesActual = new Date(c.getTime().getTime());
        c.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        Date domingoActual = new Date(c.getTime().getTime());

        log.info(LogConstants.LOG_LUNES_SEMANA + lunesActual + LogConstants.LOG_DOMINGO_SEMANA + domingoActual);
        log.info(LogConstants.LOG_LUNES_IMPUTADO + imputacionActividadDTO.getFechaInicio() +
                LogConstants.LOG_DOMINGO_IMPUTADO + imputacionActividadDTO.getFechaFin());

        if (!(imputacionActividadDTO.getFechaInicio().toString().equals(lunesActual.toString()) && imputacionActividadDTO.getFechaFin().toString().equals(domingoActual.toString()))) {
            throw new IntranetException(SecurityUtils.getCurrentUserLogin() + LogConstants.LOG_ERROR_VALIDAR_FECHAS +
                    LogConstants.LOG_FECHA_INICIO + imputacionActividadDTO.getFechaInicio() +
                    LogConstants.LOG_FECHA_FIN + imputacionActividadDTO.getFechaFin());
        }
    }

    private void validarFechasImputacion(ImputacionActividadDTO imputacionActividadDTO) throws IntranetException {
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

        log.info(LogConstants.LOG_LUNES_ACTUAL + lunesActual + LogConstants.LOG_DOMINGO_ACTUAL + domingoActual);
        log.info(LogConstants.LOG_LUNES_ANTERIOR + lunesAnterior + LogConstants.LOG_DOMINGO_ANTERIOR +
                domingoAnterior);
        log.info(LogConstants.LOG_LUNES_IMPUTADO + imputacionActividadDTO.getFechaInicio() +
                LogConstants.LOG_DOMINGO_IMPUTADO + imputacionActividadDTO.getFechaFin());

        Date fechaInicio = imputacionActividadDTO.getFechaInicio();
        Date fechaFin = imputacionActividadDTO.getFechaFin();

        boolean semanaActual = fechaInicio.toString().equals(lunesActual.toString()) && fechaFin.toString().equals(domingoActual.toString());
        boolean semanaAnterior = fechaInicio.toString().equals(lunesAnterior.toString()) && fechaFin.toString().equals(domingoAnterior.toString());

        if (!semanaActual && !semanaAnterior) {
            throw new IntranetException(SecurityUtils.getCurrentUserLogin() + LogConstants.LOG_ERROR_VALIDAR_FECHAS +
                    LogConstants.LOG_FECHA_INICIO + imputacionActividadDTO.getFechaInicio() +
                    LogConstants.LOG_FECHA_FIN + imputacionActividadDTO.getFechaFin());
        }
    }

    /**
     * Validar imputaciones.
     *
     * @param imputacion the imputacion
     */
    private void validarImputacion(ImputacionDTO imputacion) throws IntranetException {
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
    @Autowired
    private FichajesCron fichajesCron;
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveIA(ImputacionActividadDTO imputacionActividadDTO, Integer controlVista) throws IntranetException {


        try {
            // Valida los datos recibidos
            this.validateImputacionActividadDTO(imputacionActividadDTO, controlVista);
            fichajesCron.checkConnectionTimeOfEmployees();
            // Si no hay registros inserta uno nuevo
            IaPeriodoImputaciones periodoImputaciones =
                    periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                            imputacionActividadDTO.getIdCiaEmpleado(),
                            imputacionActividadDTO.getFechaInicio(),
                            imputacionActividadDTO.getFechaFin()
                            );



            //Comprobación de si existe la imputación para ese periodo o no
            if (periodoImputaciones == null) {
                // Inserta un registro en iaPeriodoImputaciones con los datos recibidos
                periodoImputaciones = new IaPeriodoImputaciones();
                periodoImputaciones.setIdCiaEmpleado(imputacionActividadDTO.getIdCiaEmpleado());
                periodoImputaciones.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                periodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
                periodoImputaciones.setFechaInicio(imputacionActividadDTO.getFechaInicio());
                periodoImputaciones.setFechaFin(imputacionActividadDTO.getFechaFin());
                periodoImputaciones.setIdEstadoImputacion(imputacionActividadDTO.getIdEstado());
                periodoImputaciones = periodoImputacionesRepository.save(periodoImputaciones);
            }
            EmEmpleados empleado= empleadosRepository.findByIdCiaEmpleado(imputacionActividadDTO.getIdCiaEmpleado()).get();
          List <ImputacionDTO> listaImputaciones=imputacionActividadDTO.getImputaciones();
          double horas=0;
          for(ImputacionDTO imp:listaImputaciones){
              for(float horasAux:imp.getHoras()){
                  horas=horas+horasAux;
              }
          }
            double horasSemana=horas;

            BigDecimal horasSemanalesEmpleado=empleado.getHorasSemanales();
            //si el valor de las horas es null en bbdd seteamos 40 por defecto, y no salte null pointer
            if(horasSemanalesEmpleado==null){
                horasSemanalesEmpleado=BigDecimal.valueOf(40);
            }
            CtEstadosImputaciones estadosImputaciones=new CtEstadosImputaciones();
            if(horasSemana!=horasSemanalesEmpleado.doubleValue()){
                estadosImputaciones.setIdEstadoImputacion(IA_PENDIENTE);
                estadosImputaciones.setNombre(PENDIENTE_STR);
                periodoImputaciones.setIdEstadoImputacion(IA_PENDIENTE);
                periodoImputaciones.setEstadoImputacion(estadosImputaciones);

            }else{
                estadosImputaciones.setIdEstadoImputacion(COMPLETADA);
                estadosImputaciones.setNombre(COMPLETADA_STR);
                periodoImputaciones.setIdEstadoImputacion(COMPLETADA);
                periodoImputaciones.setEstadoImputacion(estadosImputaciones);
            }
            periodoImputaciones = periodoImputacionesRepository.save(periodoImputaciones);

            if (controlVista == 2){
                CtEstadosImputaciones ctEstadoImputacionValidada = new CtEstadosImputaciones();
                ctEstadoImputacionValidada.setIdEstadoImputacion(VALIDADA);
                ctEstadoImputacionValidada.setNombre(VALIDADA_STR);
                periodoImputaciones.setEstadoImputacion(ctEstadoImputacionValidada);

                periodoImputaciones.setIdEstadoImputacion(ctEstadoImputacionValidada.getIdEstadoImputacion());
                periodoImputaciones = periodoImputacionesRepository.save(periodoImputaciones);
            }

            //Se obtienen las imputaciones a los proyectos
            List<IaImputacionesProyectos> imputacionProyecto =
                    imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(
                            periodoImputaciones.getIdPeriodoImputacion());

            List<Integer> listaImputacionesProyecto = new ArrayList<>();

            for (int i = 0; i < imputacionActividadDTO.getImputaciones().size(); i++) {

                IaImputacionesProyectos imputacionesProyectos = new IaImputacionesProyectos();
                boolean exists = false;


                for (IaImputacionesProyectos aux : imputacionProyecto) {
                    log.info(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad() + " - " +
                            imputacionActividadDTO.getImputaciones().get(i).getIdProyecto());
                    log.info(aux.getTipoActividad().getIdTipoActividad() + " - " +
                            aux.getIdProyecto());

                    if (aux.getTipoActividad().getIdTipoActividad().equals(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad()) &&
                            aux.getIdProyecto().equals(imputacionActividadDTO.getImputaciones().get(i).getIdProyecto())) {

                        exists = true;
                        imputacionesProyectos = aux;
                        listaImputacionesProyecto.add(imputacionesProyectos.getIdImputacionProyecto());
                        break;
                    }
                }

                PrProyectos proyecto = proyectosRepository.getProyectoById(imputacionActividadDTO.getImputaciones().get(i).getIdProyecto());

                imputacionesProyectos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                imputacionesProyectos.setFechaAlta(new Date(System.currentTimeMillis()));
                imputacionesProyectos.setPeriodoImputacion(periodoImputaciones);
                imputacionesProyectos.setIdProyecto(proyecto.getIdProyecto());
                imputacionesProyectos.setEstadoImputacion(periodoImputaciones.getEstadoImputacion());
                imputacionesProyectos.setIdEstadoImputacion(periodoImputaciones.getIdEstadoImputacion());
                imputacionesProyectos.setIdTipoActividad(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad());
                if(controlVista == 2) {
                    imputacionesProyectos.setIdEstadoImputacion(VALIDADA);
                }else{
                    imputacionesProyectos.setIdEstadoImputacion(autovalidarIASiEmpleadoEsRToValidador(proyecto, imputacionesProyectos));
                }

                // Si no hay registros inserta uno nuevo
                if (!exists) {
                    // Inserta un registro en iaImputacionesProyectos con los datos recibidos
                    imputacionesProyectos = imputacionesProyectosRepository.save(imputacionesProyectos);
                    listaImputacionesProyecto.add(imputacionesProyectos.getIdImputacionProyecto());
                    Integer idImputacionesProyecto = imputacionesProyectos.getIdImputacionProyecto();

                    // Inserta un registro en iaImputacionesProyectos por cada día laboral de la semana
                    IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(imputacionActividadDTO.getFechaInicio());
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(0));
                    log.info(imputacionesDia);
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    java.sql.Date fecha = DateUtil.sumarDias(imputacionActividadDTO.getFechaInicio(), 1);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(1));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = DateUtil.sumarDias(fecha, 1);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(2));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = DateUtil.sumarDias(fecha, 1);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(3));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = DateUtil.sumarDias(fecha, 1);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(4));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = DateUtil.sumarDias(fecha, 1);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(5));
                    imputacionesHorasRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesHoras();
                    fecha = DateUtil.sumarDias(fecha, 1);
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
                    periodoImputacionesRepository.updateIdEstado(periodoImputaciones.getIdPeriodoImputacion(), imputacionesProyectos.getIdEstadoImputacion());
                    if (imputacionesProyectos.getIdProyecto() !=0 & imputacionesProyectos.getIdTipoActividad() != 1){
                    imputacionesProyectosRepository.updateTipoActividad(imputacionesProyectos.getIdImputacionProyecto(),
                            imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad(), imputacionActividadDTO.getImputaciones().get(i).getIdEstado());
                    //actualizamos el estado de la imputación en la imputación del proyecto para que la vuelva a ver el RT
                    log.info(LogConstants.LOG_UPDATE_IMP_PROJECT, imputacionesProyectos.getIdProyecto(),
                            imputacionesProyectos.getIdImputacionProyecto(), ImputacionesActividadServiceImpl.class.getSimpleName());
                    if (controlVista != 2) {
                        if (this.autovalidarIASiEmpleadoEsRToValidador(proyecto, imputacionesProyectos) != 3) {
                            imputacionesProyectosRepository.updateIdImputacionProyecto(MODIFICADA, imputacionesProyectos.getIdImputacionProyecto());
                        }
                    } else {
                        imputacionesProyectosRepository.updateIdImputacionProyecto(VALIDADA, imputacionesProyectos.getIdImputacionProyecto());
                    }

                    List<IaImputacionesHoras> idsImputacion = imputacionesHorasRepository.obtenerHorasImputadasPorImputacionProyecto(imputacionesProyectos.getIdImputacionProyecto());

                    imputacionesHorasRepository.actualizarHorasImputadas(idsImputacion.get(6).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(0),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.actualizarHorasImputadas(idsImputacion.get(5).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(1),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.actualizarHorasImputadas(idsImputacion.get(4).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(2),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.actualizarHorasImputadas(idsImputacion.get(3).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(3),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.actualizarHorasImputadas(idsImputacion.get(2).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(4),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.actualizarHorasImputadas(idsImputacion.get(1).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(5),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesHorasRepository.actualizarHorasImputadas(idsImputacion.get(0).getIdImputacion(),
                            imputacionActividadDTO.getImputaciones().get(i).getHoras().get(6),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());
                }
                }
            }

            if (controlVista == 0) {
                enviarCorreoRTyManager(imputacionActividadDTO);
            }
            log.info("Deleted " + imputacionesProyectosRepository.deleteImputaciones(listaImputacionesProyecto, periodoImputaciones.getIdPeriodoImputacion()) + " imputations");
            return true;
        } catch (Exception e) {
            log.error(e + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    /**
     * En caso de que no exista imputación a un proyecto, se comprueba que el usuario sea
     * validador/PL si es así la IA pasará a validada, si no, seguirá en completada
     *
     * @param proyecto              the proyecto
     * @param imputacionesProyectos the imputaciones proyectos
     * @return el estado de la imputación (Integer)
     */
    public Integer autovalidarIASiEmpleadoEsRToValidador(PrProyectos proyecto, IaImputacionesProyectos imputacionesProyectos) {

        List<PrValidadores> validadoresProyecto = validadoresRepository.findActiveValidadoresByIdProyecto(proyecto.getIdProyecto());

        if (proyecto.getIdCiaRT().equals(imputacionesProyectos.getIdCiaUsuarioAlta())) {
            periodoImputacionesRepository.validatePeriodoById(imputacionesProyectos.getIdPeriodoImputacion(), VALIDADA);
            return VALIDADA;
        } else if (!validadoresProyecto.isEmpty()) {
            for (PrValidadores validador : validadoresProyecto) {
                if (validador.getEmpleado().getIdCiaEmpleado().equals(imputacionesProyectos.getIdCiaUsuarioAlta())) {
                    periodoImputacionesRepository.validatePeriodoById(imputacionesProyectos.getIdPeriodoImputacion(), VALIDADA);
                    return VALIDADA;
                }
            }
        }
        periodoImputacionesRepository.validatePeriodoById(imputacionesProyectos.getIdPeriodoImputacion(), imputacionesProyectos.getIdEstadoImputacion());

        return imputacionesProyectos.getIdEstadoImputacion();
    }

    /**
     * Enviar correo r ty manager.
     *
     * @param imputacionActividadDTO the imputacion actividad dto
     * @throws IntranetException the intranet exception
     */
    public void enviarCorreoRTyManager(ImputacionActividadDTO imputacionActividadDTO) throws IntranetException {


        AtomicBoolean managerAvisado = new AtomicBoolean(false);

        //Obtengo el mánager del empleado que imputa
        EmEmpleados manager = empleadosRepository.findByIdCiaEmpleado(imputacionActividadDTO.getIdCiaEmpleado())
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

        log.info("Enviando correos a Mánager y Responsable técnico...");
        log.info("Enviando correo a mánager: " + manager.getNombre() + ' ' + manager.getPrimerApellido());


        //Recorro los proyectos para realizar el envío de correos
        for (ImputacionDTO imputacion : imputacionActividadDTO.getImputaciones()) {

            try {
                //Si la imputación se encuentra modificada
                if (ESTADO_IA_MODIFICADA.equals(imputacion.getIdEstado())) {
                    if (imputacion.getIdProyecto() == 0 && manager != null && !managerAvisado.get()) {
                        managerAvisado.set(true);
                        emailService.emailAvisoManagerRtIARechazadaEditada(
                                SecurityUtils.getCurrentUserLogin(),
                                manager,
                                proyectoRepository.findProyectoById(imputacion.getIdProyecto()),
                                imputacionActividadDTO.getFechaInicio().toString(),
                                imputacionActividadDTO.getFechaFin().toString());

                    } else if (imputacion.getIdProyecto() != 0 &&
                            proyectoRepository.findProyectoById(imputacion.getIdProyecto()).getResponsableTecnico() != null) {
                        EmEmpleados responsableTecnico = proyectoRepository.findProyectoById(imputacion.getIdProyecto()).getResponsableTecnico();
                        log.info("Enviando correo a responsable técnico: " + responsableTecnico.getNombre() + ' ' + responsableTecnico.getPrimerApellido());
                        emailService.emailAvisoManagerRtIARechazadaEditada(
                                SecurityUtils.getCurrentUserLogin(),
                                responsableTecnico,
                                proyectosRepository.findProyectoById(imputacion.getIdProyecto()),
                                imputacionActividadDTO.getFechaInicio().toString(),
                                imputacionActividadDTO.getFechaFin().toString()
                        );
                    }
                }
            } catch (MessagingException e) {
                log.error(e);
                throw new IntranetException(e);
            }
        }
    }

    private void validaImputacionActividadDTOSemanaLargoPlazo(ImputacionActividadDTO imputacionActividadDTO)
            throws IntranetException {

        // Comprueba que el estado existe en la base de datos
        if (!ctEstadosImputacionesRepository.findById(imputacionActividadDTO.getIdEstado()).isPresent()) {
            throw new IntranetException("El estado " + imputacionActividadDTO.getIdEstado() + " no existe");
        }

        // Valida las imputaciones
        for (ImputacionDTO imputacion : imputacionActividadDTO.getImputaciones()) {

            // Comprueba que el proyecto existe en la base de datos
            if (!proyectosRepository.findById(imputacion.getIdProyecto()).isPresent()) {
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
            if (imputacion.getIdImputacionProyecto() != null &&
                    !imputacionesProyectosRepository.findById(imputacion.getIdImputacionProyecto()).isPresent()) {

                throw new IntranetException("El registro de imputacionProyecto " + imputacion.getIdImputacionProyecto()
                        + " no existe");
            }

            validaHorasImputacionActividadDTOSemanaLargoPlazo(imputacion);
        }
    }

    private void validaHorasImputacionActividadDTOSemanaLargoPlazo(ImputacionDTO imputacion) throws IntranetException {
        // Valida las horas
        for (Float hora : imputacion.getHoras()) {
            if (hora == null || hora < 0 || hora > 24) {
                throw new IntranetException("Empleado: " + SecurityUtils.getCurrentUserLogin() + " Proyecto: " +
                        imputacion.getIdProyecto() + " Tipo actividad: " + imputacion.getIdTipoActividad() + " Horas: "
                        + hora);
            }
        }
    }

    /**
     * Save ia semana largo plazo boolean.
     *
     * @param imputacionActividadDTO the imputacion actividad dto
     * @param fechaInicioLargoPlazo  the fecha inicio largo plazo
     * @param fechaFinLargoPlazo     the fecha fin largo plazo
     * @return the boolean
     * @throws IntranetException the intranet exception
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveIASemanaLargoPlazo(ImputacionActividadDTO imputacionActividadDTO, Date fechaInicioLargoPlazo,
                                          Date fechaFinLargoPlazo) throws IntranetException {

        try {
            // Valida los datos recibidos
            this.validaImputacionActividadDTOSemanaLargoPlazo(imputacionActividadDTO);

            Integer idCiaEmpleado = imputacionActividadDTO.getIdCiaEmpleado();

            Date fechaInicio = imputacionActividadDTO.getFechaInicio();
            Date fechaFin = imputacionActividadDTO.getFechaFin();

            List<CaCalendarios> calendarios = calendarioService.getCalendarsByEmployeeAndDates(idCiaEmpleado, fechaInicio, fechaFin);
            Collections.sort(calendarios, Comparator.comparing(CaCalendarios::getFechaCalendario));

            // Si no hay registros inserta uno nuevo
            IaPeriodoImputaciones periodoImputaciones = periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(
                    idCiaEmpleado, fechaInicio, fechaFin);

            if (periodoImputaciones == null) {
                // Inserta un registro en iaPeriodoImputaciones con los datos recibidos
                periodoImputaciones = new IaPeriodoImputaciones();
                periodoImputaciones.setIdCiaEmpleado(idCiaEmpleado);
                periodoImputaciones.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                periodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
                periodoImputaciones.setFechaInicio(fechaInicio);
                periodoImputaciones.setFechaFin(fechaFin);
                periodoImputaciones.setIdEstadoImputacion(ID_ESTADO_VALIDADO);
                periodoImputaciones = periodoImputacionesRepository.save(periodoImputaciones);
            }

            List<IaImputacionesProyectos> proyectosYaImputados =
                    imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(periodoImputaciones.getIdPeriodoImputacion());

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

                java.util.Date fechaLimite = DateUtil.sumarDias(fechaFin, 1);
                if (!exists) {
                    crearIASemanaLargoPlazo(i, periodoImputaciones, imputacionActividadDTO, fechaInicio, new java.sql.Date(fechaLimite.getTime()),
                            fechaInicioLargoPlazo, fechaFinLargoPlazo, calendarios);
                } else {
                    modificarIASemanaLargoPlazo(i, periodoImputaciones, nuevaImputacionProyecto, imputacionActividadDTO,
                            fechaInicio, new java.sql.Date(fechaLimite.getTime()), fechaInicioLargoPlazo, fechaFinLargoPlazo, calendarios);
                }
            }

            log.info("Deleted " + imputacionesProyectosRepository.deleteImputaciones(listaImputacionesProyectos,
                    periodoImputaciones.getIdPeriodoImputacion()) + " imputations");
            return true;
        } catch (Exception e) {
            log.error(e + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    private void crearIASemanaLargoPlazo(int i, IaPeriodoImputaciones periodoImputaciones, ImputacionActividadDTO imputacionActividadDTO,
                                         Date fechaInicio, Date fechaLimite, Date fechaInicioLargoPlazo, Date fechaFinLargoPlazo,
                                         List<CaCalendarios> calendarios) throws IntranetException {
        Date fechaPuntero = fechaInicio;

        int dia = 0;
        boolean diaNoEspecial = false;
        boolean diaFuture = false;
        boolean diaFestivo = false;

        while (fechaPuntero.before(fechaLimite) && dia < 7) {
            Boolean condition1 = fechaInicioLargoPlazo != null && (fechaPuntero.equals(fechaInicioLargoPlazo) || fechaPuntero.after(fechaInicioLargoPlazo));
            Boolean condition2 = fechaInicioLargoPlazo == null && fechaFinLargoPlazo == null;
            Boolean condition3 = fechaFinLargoPlazo != null && (fechaPuntero.before(fechaFinLargoPlazo) || fechaPuntero.equals(fechaFinLargoPlazo));

            if (condition1 || condition2 || condition3) {
                if (dia < calendarios.size() && fechaPuntero.equals((calendarios.get(dia).getFechaCalendario()))
                        && FUTURE_DAY_ID.equals(calendarios.get(dia).getIdTipoDia())) {
                    diaFuture = true;
                } else if (dia < calendarios.size() && fechaPuntero.equals((calendarios.get(dia).getFechaCalendario()))
                        && PUBLIC_HOLIDAY_DAY_ID.equals(calendarios.get(dia).getIdTipoDia())) {
                    diaFestivo = true;
                } else {
                    diaNoEspecial = true;
                }
            }

            fechaPuntero = new java.sql.Date(DateUtil.sumarDias(fechaPuntero, 1).getTime());
            dia++;
        }

        List<Integer> listaImputacionesProyectos = new ArrayList<>();
        Integer idImputacionProyecto = null;
        Integer idImputacionProyectoDiaFuture = null;
        Integer idImputacionProyectoDiaFestivo = null;

        // Inserta un registro en iaImputacionesProyectos con los datos recibidos si existe algún día no especial
        if (diaNoEspecial) {
            IaImputacionesProyectos imputacionProyecto = ImputacionesUtil.generarIaImputacionesProyectos(periodoImputaciones.getIdPeriodoImputacion(),
                    imputacionActividadDTO.getImputaciones().get(i).getIdProyecto(), imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad(),
                    ID_ESTADO_VALIDADO);
            imputacionProyecto = imputacionesProyectosRepository.save(imputacionProyecto);
            idImputacionProyecto = imputacionProyecto.getIdImputacionProyecto();
            listaImputacionesProyectos.add(idImputacionProyecto);
        }

        // Inserta un registro en iaImputacionesProyectos con los datos correspondientes si existe algún día Future
        if (i == 0 && diaFuture) {
            IaImputacionesProyectos imputacionProyecto = ImputacionesUtil.generarIaImputacionesProyectos(periodoImputaciones.getIdPeriodoImputacion(),
                    FUTURE_SPACE_ID_CIA, ACTIVITY_TYPE_FUTURE_DAY_ID, ID_ESTADO_VALIDADO);
            imputacionProyecto = imputacionesProyectosRepository.save(imputacionProyecto);
            idImputacionProyectoDiaFuture = imputacionProyecto.getIdImputacionProyecto();
            listaImputacionesProyectos.add(idImputacionProyectoDiaFuture);
        }

        // Inserta un registro en iaImputacionesProyectos con los datos correspondientes si existe algún día festivo
        if (i == 0 && diaFestivo) {
            IaImputacionesProyectos imputacionProyecto = ImputacionesUtil.generarIaImputacionesProyectos(periodoImputaciones.getIdPeriodoImputacion(),
                    FUTURE_SPACE_ID_CIA, ACTIVITY_TYPE_PUBLIC_HOLIDAY_DAY_ID, ID_ESTADO_VALIDADO);
            imputacionProyecto = imputacionesProyectosRepository.save(imputacionProyecto);
            idImputacionProyectoDiaFestivo = imputacionProyecto.getIdImputacionProyecto();
            listaImputacionesProyectos.add(idImputacionProyectoDiaFestivo);
        }

        List<Date> diasFuture = new ArrayList<>();
        List<Date> diasFestivo = new ArrayList<>();

        // Inserta un registro en iaImputacionesHoras por cada día laboral de la semana
        fechaPuntero = fechaInicio;
        dia = 0;
        while (fechaPuntero.before(fechaLimite) && dia < 7) {
            Boolean condition1 = fechaInicioLargoPlazo != null && (fechaPuntero.equals(fechaInicioLargoPlazo) || fechaPuntero.after(fechaInicioLargoPlazo));
            Boolean condition2 = fechaInicioLargoPlazo == null && fechaFinLargoPlazo == null;
            Boolean condition3 = fechaFinLargoPlazo != null && (fechaPuntero.before(fechaFinLargoPlazo) || fechaPuntero.equals(fechaFinLargoPlazo));

            // día dentro del rango de Largo Plazo
            if (condition1 || condition2 || condition3) {
                if (diaNoEspecial) {
                    IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fechaPuntero);
                    imputacionesDia.setIdImputacionProyecto(idImputacionProyecto);
                    if (dia < calendarios.size() && fechaPuntero.equals(calendarios.get(dia).getFechaCalendario()) &&
                            (FUTURE_DAY_ID.equals(calendarios.get(dia).getIdTipoDia()) || PUBLIC_HOLIDAY_DAY_ID.equals(calendarios.get(dia).getIdTipoDia()))) {
                        imputacionesDia.setHorasImputadas(0.0f);
                    } else {
                        imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(dia));
                    }

                    imputacionesHorasRepository.save(imputacionesDia);
                }

                if (i == 0 && diaFuture && !diasFuture.contains(fechaPuntero)) {
                    IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fechaPuntero);
                    imputacionesDia.setIdImputacionProyecto(idImputacionProyectoDiaFuture);
                    if (dia < calendarios.size() && fechaPuntero.equals((calendarios.get(dia).getFechaCalendario())) && Objects.equals(calendarios.get(dia).getIdTipoDia(), FUTURE_DAY_ID)) {
                        imputacionesDia.setHorasImputadas(calendarios.get(dia).getTipoJornada().getHoras().floatValue());
                        diasFuture.add(fechaPuntero);
                    } else {
                        imputacionesDia.setHorasImputadas(0.0f);
                    }
                    imputacionesHorasRepository.save(imputacionesDia);
                }

                if (i == 0 && diaFestivo && !diasFestivo.contains(fechaPuntero)) {
                    IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fechaPuntero);
                    imputacionesDia.setIdImputacionProyecto(idImputacionProyectoDiaFestivo);
                    if (dia < calendarios.size() && fechaPuntero.equals(calendarios.get(dia).getFechaCalendario()) && Objects.equals(calendarios.get(dia).getIdTipoDia(), PUBLIC_HOLIDAY_DAY_ID)) {
                        imputacionesDia.setHorasImputadas(calendarios.get(dia).getTipoJornada().getHoras().floatValue());
                        diasFestivo.add(fechaPuntero);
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

            fechaPuntero = new java.sql.Date(DateUtil.sumarDias(fechaPuntero, 1).getTime());
            dia++;
        }
    }

    //Si ya existen registros (se está modificando la IA) se actualizan los campos necesarios
    private void modificarIASemanaLargoPlazo(int i, IaPeriodoImputaciones periodoImputaciones, IaImputacionesProyectos nuevaImputacionProyecto,
                                             ImputacionActividadDTO imputacionActividadDTO, Date fechaInicio, Date fechaLimite,
                                             Date fechaInicioLargoPlazo, Date fechaFinLargoPlazo, List<CaCalendarios> calendarios) throws IntranetException {

        periodoImputacionesRepository.updateIdEstado(periodoImputaciones.getIdPeriodoImputacion(), ID_ESTADO_VALIDADO);
        imputacionesProyectosRepository.updateTipoActividad(nuevaImputacionProyecto.getIdImputacionProyecto(),
                imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad(), ID_ESTADO_VALIDADO);

        List<IaImputacionesHoras> listaImputaciones = imputacionesHorasRepository.obtenerHorasImputadasPorImputacionProyecto(nuevaImputacionProyecto.getIdImputacionProyecto());
        Date fechaPuntero = fechaInicio;

        int dia = 0;
        while (fechaPuntero.before(fechaLimite) && dia < 7) {
            // Actualiza las horas imputadas con horasEsperadasDiaEspecial si idTipoDia es 1 o 2 (Día Future o festivo)
            Float horasImputadas = imputacionActividadDTO.getImputaciones().get(i).getHoras().get(dia);

            if (((null != fechaInicioLargoPlazo) && (fechaPuntero.equals(fechaInicioLargoPlazo) || fechaPuntero.after(fechaInicioLargoPlazo))) || ((null == fechaInicioLargoPlazo) && (null == fechaFinLargoPlazo)) || ((null != fechaFinLargoPlazo) && (fechaPuntero.before(fechaFinLargoPlazo) || fechaPuntero.equals(fechaFinLargoPlazo)))) {
                if (dia < calendarios.size() && fechaPuntero.equals(calendarios.get(dia).getFechaCalendario()) && (Objects.equals(calendarios.get(dia).getIdTipoDia(), FUTURE_DAY_ID) || Objects.equals(calendarios.get(dia).getIdTipoDia(), PUBLIC_HOLIDAY_DAY_ID))) {
                    horasImputadas = calendarios.get(dia).getTipoJornada().getHoras().floatValue();
                }
            }

            imputacionesHorasRepository.actualizarHorasImputadas(listaImputaciones.get(6 - dia).getIdImputacion(), horasImputadas,
                    new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

            fechaPuntero = new java.sql.Date(DateUtil.sumarDias(fechaPuntero, 1).getTime());
            dia++;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean saveIALargoPlazo(ImputacionLargoPlazoDTO imputacionLargoPlazo) throws IntranetException {

        log.debug(imputacionLargoPlazo);

        // Valida los datos recibidos
        DateUtil.validarInicioAnteriorFin(imputacionLargoPlazo.getFechaInicio(), imputacionLargoPlazo.getFechaFin());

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
        Date iniLunes = Date.valueOf(ldFechaInicioLargoPlazo.plusDays((long) 1 - initialDayOfWeek));
        Date iniMartes = Date.valueOf(ldFechaInicioLargoPlazo.plusDays((long) 2 - initialDayOfWeek));
        Date iniMiercoles = Date.valueOf(ldFechaInicioLargoPlazo.plusDays((long) 3 - initialDayOfWeek));
        Date iniJueves = Date.valueOf(ldFechaInicioLargoPlazo.plusDays((long) 4 - initialDayOfWeek));
        Date iniViernes = Date.valueOf(ldFechaInicioLargoPlazo.plusDays((long) 5 - initialDayOfWeek));
        Date iniDomingo = Date.valueOf(ldFechaInicioLargoPlazo.plusDays((long) 7 - initialDayOfWeek));

        List<ImputacionDTO> primeraImputacionDTOList = new ArrayList<>();

        IaPeriodoImputaciones primerPeriodoImputacion =
                periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, iniLunes, iniDomingo);

        if (null != primerPeriodoImputacion) {
            Integer idPrimerPeriodoImputacion = primerPeriodoImputacion.getIdPeriodoImputacion();
            List<IaImputacionesProyectos> proyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputacion(idPrimerPeriodoImputacion);

            if (!proyectos.isEmpty()) {
                imputaciones.forEach(imputacion ->
                        proyectos.forEach(proyecto -> {

                            Integer idImputacionProyecto = proyecto.getIdImputacionProyecto();

                            List<Float> horasProyecto = imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyectoAsc(idImputacionProyecto);

                            Integer idProyecto = proyecto.getIdProyecto();
                            Integer idTipoActividad = proyecto.getIdTipoActividad();
                            // Si el proyecto-actividad de los ya imputados no coinciden con los de Largo Plazo, se añaden a primeraImputacionDTOList
                            if (!Objects.equals(idProyecto, imputacion.getIdProyecto()) || !Objects.equals(idTipoActividad, imputacion.getIdTipoActividad())) {

                                ImputacionDTO primeraImputacionDTO = new ImputacionDTO(idProyecto,
                                        idTipoActividad, ID_ESTADO_VALIDADO, idImputacionProyecto, horasProyecto);
                                primeraImputacionDTOList.add(primeraImputacionDTO);
                            }
                        }));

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
        for (LocalDate date = ldFechaInicioLargoPlazo.plusDays((long) 8 - initialDayOfWeek);
             date.isBefore(ldFechaFinLargoPlazo.plusDays(1L - finalDayOfWeek)); date = date.plusDays(7)) {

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
        Date ultDomingo = Date.valueOf(ldFechaFinLargoPlazo.plusDays((long) 7 - finalDayOfWeek));
        Date ultSabado = Date.valueOf(ldFechaFinLargoPlazo.plusDays((long) 6 - finalDayOfWeek));
        Date ultViernes = Date.valueOf(ldFechaFinLargoPlazo.plusDays((long) 5 - finalDayOfWeek));
        Date ultJueves = Date.valueOf(ldFechaFinLargoPlazo.plusDays((long) 4 - finalDayOfWeek));
        Date ultMiercoles = Date.valueOf(ldFechaFinLargoPlazo.plusDays((long) 3 - finalDayOfWeek));
        Date ultMartes = Date.valueOf(ldFechaFinLargoPlazo.plusDays((long) 2 - finalDayOfWeek));
        Date ultLunes = Date.valueOf(ldFechaFinLargoPlazo.plusDays((long) 1 - finalDayOfWeek));

        List<ImputacionDTO> ultimaImputacionDTOList = new ArrayList<>();

        IaPeriodoImputaciones ultimoPeriodoImputacion =
                periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, ultLunes, ultDomingo);

        if (null != ultimoPeriodoImputacion) {
            Integer idUltimoPeriodoImputacion = ultimoPeriodoImputacion.getIdPeriodoImputacion();
            List<IaImputacionesProyectos> proyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputacion(idUltimoPeriodoImputacion);

            if (!proyectos.isEmpty()) {

                imputaciones.forEach(imputacion ->
                        proyectos.forEach(proyecto -> {

                            Integer idImputacionProyecto = proyecto.getIdImputacionProyecto();

                            List<Float> horasProyecto = imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyectoAsc(idImputacionProyecto);

                            Integer idProyecto = proyecto.getIdProyecto();
                            Integer idTipoActividad = proyecto.getIdTipoActividad();
                            // Si el proyecto-actividad de los ya imputados no coinciden con los de Largo Plazo, se añaden a primeraImputacionDTOList
                            if (!Objects.equals(idProyecto, imputacion.getIdProyecto()) || !Objects.equals(idTipoActividad, imputacion.getIdTipoActividad())) {

                                ImputacionDTO ultimaImputacionDTO = new ImputacionDTO(idProyecto,
                                        idTipoActividad, ID_ESTADO_COMPLETADO, idImputacionProyecto, horasProyecto);

                                ultimaImputacionDTOList.add(ultimaImputacionDTO);
                            }
                        }));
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

    private void ultimaSemana(int idEstado, Integer idCiaEmpleado, List<ActividadLargoPlazoDTO> imputaciones, Date fechaFinLargoPlazo,
                              Date ultDomingo, Date ultSabado, Date ultViernes, Date ultJueves, Date ultMiercoles, Date ultMartes,
                              Date ultLunes, List<ImputacionDTO> ultimaImputacionDTOList, Integer idUltimoPeriodoImputacion) throws IntranetException {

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
                    Float horasImp = imputacionesHorasRepository.obtenerTotalHorasImputadasPorImputacionProyectoFechaImputacion(dia, idImputacionProyecto);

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

    public List<ConsultaEstadoDTO> getEstadosImputacionesEmpleados(Date fechaInicio, Date fechaFin, Integer estado,
                                                                   List<Integer> idEmpleados) {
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

            int j;

            EmEmpleados empleado0 = periodoImputaciones.get(0).getEmpleado();
            for (IaPeriodoImputaciones periodoImputacion : periodoImputaciones) {
                if (periodoImputacion.getIdCiaEmpleado().equals(empleado0.getIdCiaEmpleado())) {
                    estados.add(periodoImputacion.getIdEstadoImputacion());
                    fechasInicio.add(DateUtil.convertToLocalDate(periodoImputacion.getFechaInicio()));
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

            consultaEstado.add(ImputacionesUtil.generarConsultaEstadoDTO(empleado0, fechasInicioFullSize, estadosFullSize));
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
            int mesesDiferencia;
            mesesDiferencia = endMes - startMes;

            log.info(LogConstants.LOG_CONTADOR_MESES, mesesDiferencia);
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

        log.info(LogConstants.LOG_FECHAS_CONSULTA, mesesConsultar);
        return mesesConsultar;
    }

    private List<String> calculateMonthWorkWeeks(Date mesConsulta) throws IntranetException {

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
                log.error(LogConstants.LOG_INVALID_START, diaInicio);
                throw new IntranetException(LogConstants.LOG_INVALID_START);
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
        EmEmpleados empleadoLogged = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        if (originView.equals(DIRECTOR)) {
            originView = ADMINISTRACION;
        }

        switch (originView) {
            case ADMINISTRACION:
                //Se comprueba que se tienen los roles de director o administración
                horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
                ias = obtenerActividadAdministracion(idEmpleadoList, idManagerList, idRTList,
                        idProyectoList, idUnidadEjecucionList, fechaInicio, fechaFin);
                break;
            case MANAGER:
                //Se comprueba que se tiene el rol de manager
                horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
                if (idEmpleadoList.isEmpty()) {
                    List<Integer> listIdCiaManager = new ArrayList<>();
                    Integer idCiaManager = empleadoLogged.getIdCiaEmpleado(); //Id del manager
                    listIdCiaManager.add(idCiaManager);
                    idEmpleadoList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(listIdCiaManager);
                }
                ias = obtenerActividadManager(idEmpleadoList, idProyectoList, idUnidadEjecucionList, fechaInicio,
                        fechaFin);
                break;
            case RT:
                //Se comprueba que se tiene el rol responsable técnico
                horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
                Integer idCiaRT = empleadoLogged.getIdCiaEmpleado(); //Id del RT
                ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdRT(fechaInicio, fechaFin, idCiaRT, idProyectoList, idEmpleadoList, idUnidadEjecucionList);
                break;
            case RC:
                //Se comprueba que se tiene el rol responsable comercial
                horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);
                Integer idCiaRC = empleadoLogged.getIdCiaEmpleado(); //Id del RC
                ias = imputacionesProyectosRepository.getIAsByRC(fechaInicio, fechaFin, idCiaRC, idProyectoList, idEmpleadoList, idUnidadEjecucionList);
                break;
            case VALIDADOR:
                //Se comprueba que se tiene el rol de validador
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

    private List<IaImputacionesProyectos> obtenerActividadAdministracion(List<Integer> idEmpleadoList, List<Integer> idManagerList,
                                                                         List<Integer> idRTList, List<Integer> idProyectoList,
                                                                         List<Integer> idUnidadEjecucionList, Date fechaInicio,
                                                                         Date fechaFin) {

        List<IaImputacionesProyectos> ias;

        if (!idManagerList.isEmpty()) {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdsManager(idManagerList, fechaInicio, fechaFin);
        } else if (!idRTList.isEmpty()) {
            ias = imputacionesProyectosRepository.getIAsByIdsRT(idRTList, fechaInicio, fechaFin);
        } else if (!idUnidadEjecucionList.isEmpty()) {
            ias = imputacionesProyectosRepository.getIAsByExecutionUnit(idUnidadEjecucionList, fechaInicio, fechaFin);
        } else if (idEmpleadoList.isEmpty() && idProyectoList.isEmpty()) {
            idEmpleadoList = empleadosRepository.getAllIdCiaEmpleadoActive();
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
        } else if (!idProyectoList.isEmpty()) {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProjectAdmin(fechaInicio, fechaFin, idProyectoList);
        } else {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
        }

        return ias;
    }

    private List<IaImputacionesProyectos> obtenerActividadManager(List<Integer> idEmpleadoList, List<Integer> idProyectoList,
                                                                  List<Integer> idUnidadEjecucionList, Date fechaInicio,
                                                                  Date fechaFin) {

        List<IaImputacionesProyectos> ias;

        if (idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()) {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQuery(idEmpleadoList, fechaInicio, fechaFin);
        } else if (!idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()) {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProject(idEmpleadoList, fechaInicio, fechaFin, idProyectoList);
        } else if (idProyectoList.isEmpty()) {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idUnidadEjecucionList);
        } else {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProjectAndExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);
        }

        return ias;
    }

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

            horasImp = imputacionesHorasRepository.obtenerHorasImputadas(fechaInicio, fechaFin, imp.getIdTipoActividad(), imp.getPeriodoImputacion().getIdCiaEmpleado(), imp.getIdProyecto());
            fechaImputacion = imputacionesHorasRepository.obtenerFechasIaImputacionesHoras(fechaInicio, fechaFin, imp.getIdTipoActividad(), imp.getPeriodoImputacion().getIdCiaEmpleado(), imp.getIdProyecto());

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
                nombreUE = NOMBRE_UE;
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

    /**
     * Consulta el estado de las validaciones de las IAs por managers
     *
     * @return una lista de managers con sus empleados y sus periodos de imputaciones y sus repectivos estados.
     * @Param DfechaInicio desde donde empezamos a buscar
     * @Param fechaFin donde terminamos de buscar
     * @Param idManager una lista con los id del empleado para buscar donde es manager
     **/
    @Override
    public List<EstadoValidacionManagerDTO> getValidationsManagers(Date fechaInicio, Date fechaFin, List<Integer> idManager) throws IntranetException {


        Set<EmEmpleados> managersList = periodoImputacionesRepository.getManagersStatusValidations(fechaInicio, fechaFin, idManager);
        List<EstadoValidacionManagerDTO> listaManager = new ArrayList<>();
        //creamos el manager
        for (EmEmpleados manager : managersList) {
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
                    periodoEmpleado.setPeriodo(DateUtil.formatDate(periodo.getFechaInicio()) + " - " + DateUtil.formatDate(periodo.getFechaFin()));
                    periodoEmpleado.setEstado(periodo.getEstadoImputacion().getNombre());
                    periodosList.add(periodoEmpleado);
                }
                //seteamos la lista de periodos del empleado
                List<PeriodoDTO> listPeriodos = new ArrayList<>(periodosList);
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
            String periodo = DateUtil.formatDate(fecha.getFechaInicio()) + " - " + DateUtil.formatDate(fecha.getFechaFin());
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

        for (EmEmpleados rt : rtList) {

            EstadoValidacionRTDTO responsableT = new EstadoValidacionRTDTO();
            responsableT.setIdCiaEmpleado(rt.getIdCiaEmpleado());
            responsableT.setNombre(rt.getNombre() + " " + rt.getPrimerApellido() + " " + rt.getSegundoApellido());

            rellenarDatosResponsableTecnico(fechaInicio, fechaFin, responsableT);

            //agregamos el RT a la lista de RT
            listaRT.add(responsableT);
        }

        return listaRT;
    }

    private void rellenarDatosResponsableTecnico(Date fechaInicio, Date fechaFin, EstadoValidacionRTDTO responsableT) {
        List<ProyectoPeriodoDTO> proyectos = new ArrayList<>();

        //obtenemos la lista de proyectos del RT
        Set<PrProyectos> listProyectos = imputacionesProyectosRepository.getProyectos(fechaInicio, fechaFin,
                responsableT.getIdCiaEmpleado());

        for (PrProyectos project : listProyectos) {
            ProyectoPeriodoDTO proyecto = new ProyectoPeriodoDTO();
            proyecto.setCodigo(project.getIdProyecto());
            proyecto.setNombre(project.getNombre());

            List<PeriodoDTO> periodos = obtenerListaImputacionesProyecto(fechaInicio, fechaFin, proyecto);

            //seteamos la lista de periodos al proyecto
            LinkedHashSet<PeriodoDTO> listaFinalPeriodos = new LinkedHashSet<>(periodos);
            proyecto.setPeriodos(listaFinalPeriodos);
            proyectos.add(proyecto);
        }

        //seteamos la lista de proyectos al RT
        responsableT.setProyectos(proyectos);
    }

    private List<PeriodoDTO> obtenerListaImputacionesProyecto(Date fechaInicio, Date fechaFin, ProyectoPeriodoDTO proyecto) {
        List<PeriodoDTO> periodos = new ArrayList<>();
        //obtenemos la lista de imputaciones del proyecto
        List<IaImputacionesProyectos> imputacionList = imputacionesProyectosRepository.getImputacionesProyecto(fechaInicio, fechaFin, proyecto.getCodigo());
        for (IaImputacionesProyectos imputacion : imputacionList) {
            PeriodoDTO periodo = new PeriodoDTO();
            periodo.setPeriodo(DateUtil.formatDate(imputacion.getPeriodoImputacion().getFechaInicio()) + " - " +
                    DateUtil.formatDate(imputacion.getPeriodoImputacion().getFechaFin()));
            periodo.setEstado(imputacion.getEstadoImputacion().getNombre().equals(VALIDADA_STR) ? VALIDADA_STR : PENDIENTE_STR);

            if (!periodos.isEmpty()) {
                //recorremos la lista de periodos para comprobar que no exista un periodo igual pero con otro estado de validacion
                comprobarPeriodos(periodos, periodo);
            } else {
                periodos.add(periodo);
            }
        }

        return periodos;
    }

    /**
     * Método que sirve para recorrer la lista de periodos para comprobar que no exista un periodo igual
     * pero con otro estado de validacion
     *
     * @param periodos Lista de periodos
     * @param periodo periodo a comprobar
     */
    private void comprobarPeriodos(List<PeriodoDTO> periodos, PeriodoDTO periodo) {
        for (int i = 0; i < periodos.size(); i++) {
            if (periodos.get(i).getPeriodo().equals(periodo.getPeriodo())) {
                if (!periodos.get(i).getEstado().equals(VALIDADA_STR)) {
                    periodo.setEstado(PENDIENTE_STR);
                    if (!periodos.contains(periodo)) periodos.add(periodo);
                }
            } else if (!periodos.contains(periodo)) {
                periodos.add(periodo);
            }
        }
    }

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


        String fechaIni = DateUtil.formatDate(fechaInicio);
        String fechaF = DateUtil.formatDate(fechaFin);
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

}
