package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmManager;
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
import es.futurespace.intranet.utils.DateUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.IasConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.ia.ImputacionesUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.Calendar;
import static es.futurespace.intranet.utils.constants.Constants.*;
import static es.futurespace.intranet.utils.constants.IasConstants.*;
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
    private final IaImputacionesProyectosRepository imputacionesProyectosRepository;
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
    public ImputacionesActividadServiceImpl(CalendarioService calendarioService,
                                            PeriodoImputacionesRepository periodoImputacionesRepository,
                                            IaImputacionesProyectosRepository imputacionesProyectosRepository,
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
                                                                           List<Integer> lineasNegocio,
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
                    estadosMesDTO.setYear(mes.getYear());
                    semanas = calculateMonthWorkWeeks(Date.valueOf(mes));
                    for (int i = 0; i < semanas.size(); i++) {
                        String[] fechas = semanas.get(i).split("/");
                        Date fechaInicioSemana = Date.valueOf(fechas[0]);
                        String estadoAux = PENDIENTE_STR;
                        for (IaPeriodoImputaciones periodo : periodoImputaciones) {
                            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
                            //Fecha inicio del periodo
                            CharSequence fechaComoCharSequence = formato.format(periodo.getFechaInicio());
                            LocalDate fechaInicioPeriodo = LocalDate.parse(fechaComoCharSequence);
                            LocalDate inicioSemanaPeriodo = obtenerInicioSemana(fechaInicioPeriodo);

                            //Fecha inicio de semana
                            CharSequence fechaComoCharSequenceFIS = formato.format(fechaInicioSemana);
                            LocalDate fechaInicioPeriodoFIS = LocalDate.parse(fechaComoCharSequenceFIS);
                            LocalDate inicioSemanaPeriodoFIS = obtenerInicioSemana(fechaInicioPeriodoFIS);

                            if (inicioSemanaPeriodoFIS.equals(inicioSemanaPeriodo)) {
                                estadoAux = periodo.getEstadoImputacion().getNombre();
                            }

                        }
                        //Almacena el estado de la semana
                        periodoImputacionesAux.add(estadoAux);
                    }
                    estadosMesDTO.setEstados(periodoImputacionesAux);
                    estadosMesDTOS.add(estadosMesDTO);
                }
                informe.setEstados(estadosMesDTOS);

                /***********************************************************************************************
                 * Modificación: ahora se puede filtrar por unidad de ejecución (UE) y línea de negocio (LN),  *
                 * el desplegable de líneas de negocio no estará habilitado si no se selecciona una            *
                 * UE. Varias casuísticas: Con proyecto seleccionado + (UE sin LN ó UE con LN) y               *
                 * No se ha seleccionado proyecto + (UE sin LN ó UE con LN).                                   *
                 ***********************************************************************************************/

                // Obtiene las filas de ImputacionesProyectos en función de los filtros recibidos
                if (idsProyectos.isEmpty() && idsUnidadesEjecucion.isEmpty()) {
                    imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByIdsPeriodoImputaciones(periodosImputacion, idsTiposActividad);
                } else if (!idsProyectos.isEmpty() && idsUnidadesEjecucion.isEmpty()) {
                    imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodosImputacionesAndProjects(periodosImputacion, idsProyectos, idsTiposActividad);
                } else if (idsProyectos.isEmpty()) { // ----> DESPLEGABLE DE PROYECTO CON CONTENIDO.
                    if(!lineasNegocio.isEmpty()) //Linea de Negocio distinto de Null.
                    {
                        proyectos = proyectosRepository.getActiveProjectsIdOnDateRangeByExecutionsUnitId(fechaInicio, fechaFin, idsUnidadesEjecucion, lineasNegocio);
                        imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodosImputacionesAndProjects(periodosImputacion, proyectos, idsTiposActividad);
                    }
                    else //Linea de Negocio a Null.
                    {
                        proyectos = proyectosRepository.getActiveProjectsIdOnDateRangeByExecutionsUnitIdLnNull(fechaInicio, fechaFin, idsUnidadesEjecucion);
                        imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodosImputacionesAndProjects(periodosImputacion, proyectos, idsTiposActividad);
                    }
                } else { // ----> DESPLEGABLE DE PROYECTO SIN CONTENIDO.
                    if(!lineasNegocio.isEmpty()) //Linea de Negocio distinto de Null.
                    {
                        proyectos = proyectosRepository.getActiveProjectsIdOnDateRangeByExecutionsUnitId(fechaInicio, fechaFin, idsUnidadesEjecucion, lineasNegocio);
                        //imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodosImputacionesAndProjects(periodosImputacion, proyectos, idsTiposActividad);
                    }
                    else //Linea de Negocio a Null.
                    {
                        proyectos = proyectosRepository.getActiveProjectsIdOnDateRangeByExecutionsUnitIdLnNull(fechaInicio, fechaFin, idsUnidadesEjecucion);
                        //imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodosImputacionesAndProjects(periodosImputacion, proye
                    }
                    //proyectos = proyectosRepository.getActiveProjectsIdOnDateRangeByExecutionsUnitId(fechaInicio, fechaFin, idsUnidadesEjecucion, lineasNegocio);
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

                        if (imputacionProyecto.getProyecto().getLineasNegocio() == null) { // ---> Desplegable de Lineas de Negocio vacío (No se selecciona nada).
                            imputacionesSemanalesDTO.setLineaNegocio(null);
                            //imputacionesSemanalesDTO.setLineaNegocio(imputacionProyecto.getProyecto().getLineasNegocio().getLineaNegocio());
                        }
                        else // ---> Desplegable de Lineas de Negocio con contenido.
                        {
                            if(lineasNegocio.isEmpty()) //No coincide con lo seleccionado en el desplegable, porque no se seleccionó nada.
                            {
                                imputacionesSemanalesDTO.setLineaNegocio(imputacionProyecto.getProyecto().getLineasNegocio().getLineaNegocio());
                            }
                            else if(lineasNegocio.get(0) == imputacionProyecto.getProyecto().getIdLineasNegocio()) //Coincide con lo seleccionado en el desplegable.
                            {
                                //Se guardará solo si coincide con lo seleccionado en el desplegable de líneas de negocio.
                                imputacionesSemanalesDTO.setLineaNegocio(imputacionProyecto.getProyecto().getLineasNegocio().getLineaNegocio());
                            }
                        }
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

                            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
                            CharSequence fechaComoCharSequence = formato.format(periodoImputacion.getFechaInicio());
                            LocalDate fechaInicioPeriodo = LocalDate.parse(fechaComoCharSequence);
                            LocalDate inicioSemanaPeriodo = obtenerInicioSemana(fechaInicioPeriodo);

                            CharSequence fechaComoCharSequenceFIS = formato.format(fechaInicioSemana);
                            LocalDate fechaInicioPeriodoFIS = LocalDate.parse(fechaComoCharSequenceFIS);
                            LocalDate inicioSemanaPeriodoFIS = obtenerInicioSemana(fechaInicioPeriodoFIS);

                            LocalDate inicioMes = mes.withDayOfMonth(1); // Primer día del mes actual
                            LocalDate finMes = mes.withDayOfMonth(mes.lengthOfMonth()); // Último día del mes actual

                            // Convertir a Date para la consulta
                            Date fechaInicioMes = Date.valueOf(inicioMes);
                            Date fechaFinMes = Date.valueOf(finMes);

                            if (inicioSemanaPeriodoFIS.equals(inicioSemanaPeriodo)) {

                                if (conActividad) {
                                    horas = Optional.ofNullable(imputacionesHorasRepository.obtenerTotalHorasPorImputacionProyectoYMes(
                                            imputacionProyecto.getIdImputacionProyecto(), fechaInicioMes, fechaFinMes)).orElse(0.0f);
                                } else {
                                    IaPeriodoImputaciones finalPeriodoImputacion = periodoImputacion;
                                    imputacionProyectos = imputacionesProyecto.stream()
                                            .filter(imputacion -> imputacion.getIdProyecto().equals(imputacionProyecto.getIdProyecto())
                                                    && imputacion.getIdPeriodoImputacion().equals(finalPeriodoImputacion.getIdPeriodoImputacion())
                                                    && (imputacion.getIdProyecto() != 0 || (imputacion.getIdProyecto() == 0 &&
                                                    imputacion.getTipoActividad().getNombre().equals(imputacionProyecto.getTipoActividad().getNombre()))))
                                            .collect(Collectors.toList());
                                    idsImputacionProyecto = new ArrayList<>();
                                    for (IaImputacionesProyectos imputacion : imputacionProyectos) {
                                        idsImputacionProyecto.add(imputacion.getIdImputacionProyecto());
                                    }
                                    horas = Optional.ofNullable(imputacionesHorasRepository.obtenerTotalHorasPorRangoImputacionProyectosYMes(
                                            idsImputacionProyecto, fechaInicioMes, fechaFinMes)).orElse(0.0f);
                                }
                                //asigna un objeto ImputacionesEstadoYTotalDTO en la posición correspondiente a una semana (i) dentro de la lista imputacionesEstadoYTotalDTO
                                imputacionesEstadoYTotalDTO.set(i, new ImputacionesEstadoYTotalDTO(periodoImputacion.getEstadoImputacion().getNombre(), horas));
                            } else if ((imputacionesSemanalesEmpleado.stream()
                                            .anyMatch(imputacion ->  imputacion.getIdProyecto().equals(imputacionProyecto.getIdProyecto())
                                            && (imputacion.getIdProyecto() != 0
                                            || (imputacion.getIdProyecto() == 0 && imputacion.getActividad().equals(imputacionProyecto.getTipoActividad().getNombre())))))
                                    /*|| (!conActividad && imputacionesSemanalesEmpleado.stream().anyMatch(imputacion -> imputacion.getIdProyecto().equals(imputacionProyecto.getIdProyecto())))*/) {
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

    public static LocalDate obtenerInicioSemana(LocalDate fecha) {
        // Ajusta la fecha al lunes de la semana
        return fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    @Override
    public IAPorSemanaDTO getIAPorSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado) throws IntranetException {
        try {
            IAPorSemanaDTO iaPorSemanaDTO = new IAPorSemanaDTO();
            List<IaPeriodoImputaciones> periodoImputaciones =
                    periodoImputacionesRepository.getImputationPeriodBetweenDateRangeByIdCiaEmpleado
                                                                                (idCiaEmpleado, fechaInicio, fechaFin);

            List<Integer> idsPeriodosImp = new ArrayList<>();

            /*Se añade información al DTO y los idsPeridosImputacion a la lista idsPeriodosImp los periodos que no sean
            vacaciones*/
            for (IaPeriodoImputaciones periodo : periodoImputaciones){
                if(periodo.getObservaciones()== null){
                    iaPorSemanaDTO.setIdPeriodoImputacion(periodo.getIdPeriodoImputacion());
                    iaPorSemanaDTO.setEstadoImputacion(periodo.getEstadoImputacion());
                    idsPeriodosImp.add(periodo.getIdPeriodoImputacion());
                }
            }

            List<IaImputacionesProyectosDTO> iaImputacionesProyectosDTOS = new ArrayList<>();

            List<IaImputacionesProyectos> imputacionesProyectos =
                            imputacionesProyectosRepository.getImputedProjectsByIdsPeriodosImputaciones(idsPeriodosImp);
            IaImputacionesProyectosDTO iaImputacionesProyectosDTO;


            // Días Festivos y Future
            Integer idPeriodoImputacion = 0;
            for(IaPeriodoImputaciones pImputaciones : periodoImputaciones){
                if(Objects.equals(pImputaciones.getObservaciones(), null)){
                    idPeriodoImputacion = pImputaciones.getIdPeriodoImputacion();
                }
            }
            List<CaCalendarios> calendarios = calendarioService.getCalendarsByEmployeeAndDates(idCiaEmpleado, fechaInicio, fechaFin);

            IaImputacionesProyectosDTO iaFestivos = new IaImputacionesProyectosDTO();
            IaImputacionesProyectosDTO iaFuture = new IaImputacionesProyectosDTO();

            int idTipoActividadFestivo = 2;
            int idTipoActividadFuture = 13;

            Optional<EmEmpleados> empleadoOptional = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado);
            EmEmpleados empleado = empleadoOptional.orElseThrow(
                    () -> new RuntimeException("El empleado no existe.")
            );
            Float horasSemanales = empleado.getHorasSemanales().floatValue();
            Float horasDiarias = horasSemanales/5;

            List<Float> horasFestivos = new ArrayList<>(Collections.nCopies(7, 0.0f));
            List<Float> horasFuture = new ArrayList<>(Collections.nCopies(7, 0.0f));

            // Filtrar si hay alguna imputación con idProyecto = 0 y idTipoActividad = 13. Sirve para controlar que
            //que no se haga la precarga de los días future si los has modificado desde la IA
            boolean existeImputacionDiaFuture = imputacionesProyectos.stream()
                    .anyMatch(ip -> ip.getIdProyecto() == 0 && ip.getTipoActividad().getIdTipoActividad() == 13);


            if(!calendarios.isEmpty()){

                Integer tipoDia;
                for(CaCalendarios c : calendarios){
                    tipoDia = c.getIdTipoDia();
                    if(tipoDia==null){
                        tipoDia=0;
                    }

                    List<IaImputacionesHoras> diaFestivoExiste = imputacionesHorasRepository.tipoActividadByFechaImputacionExiste
                            (c.getFechaCalendario(), idTipoActividadFestivo, idCiaEmpleado);
                    List<IaImputacionesHoras> diaFutureExiste = imputacionesHorasRepository.tipoActividadByFechaImputacionExiste
                            (c.getFechaCalendario(), idTipoActividadFuture, idCiaEmpleado);

                    if(tipoDia == 2 && (diaFestivoExiste == null || diaFestivoExiste.isEmpty())){
                        iaFestivos.setIdImputacionProyecto(null);
                        iaFestivos.setProyecto(proyectosRepository.findByIDProyecto(0));
                        Optional<CtTiposActividad> optionalActividad = tiposActividadRepository.findById(2);

                        CtTiposActividad ctTiposActividad = optionalActividad.orElseThrow(
                                () -> new RuntimeException("El tipo de actividad con ID 2 no existe.")
                        );
                        iaFestivos.setActividad(ctTiposActividad);

                        LocalDate fechaFestivo = c.getFechaCalendario().toLocalDate();
                        int dia = fechaFestivo.getDayOfWeek().getValue();

                        if(horasDiarias < 7.5f){
                            horasFestivos.set(dia-1, horasDiarias);
                        }else{
                            horasFestivos.set(dia-1, Float.parseFloat(c.getTipoJornada().getHoras().toString()));
                        }

                    }else if(tipoDia == 1 && (diaFutureExiste == null || diaFutureExiste.isEmpty())){
                        if (existeImputacionDiaFuture) {
                            continue; // Salta a la siguiente iteración del bucle
                        }

                        // Comprobar si hay imputaciones a otros proyectos este día
                        List<IaImputacionesProyectos> otrasImputacionesEseDia = imputacionesProyectosRepository
                                .imputacionesPorFechaYEmpleado(c.getFechaCalendario(), idCiaEmpleado);

                        // Devuelve true si no hay imputaciones a proyecto 0 actividad 13 (Día Future)
                        boolean haTrabajadoEseDia = otrasImputacionesEseDia.stream().anyMatch(ih ->
                                ih.getIdTipoActividad() != 13);

                        if (haTrabajadoEseDia) {
                            continue;  // Salta a la siguiente iteración del bucle y no precarga este día Future
                        }

                        iaFuture.setIdImputacionProyecto(null);
                        iaFuture.setProyecto(proyectosRepository.findByIDProyecto(0));
                        Optional<CtTiposActividad> optionalActividad = tiposActividadRepository.findById(13);

                        CtTiposActividad ctTiposActividad = optionalActividad.orElseThrow(
                                () -> new RuntimeException("El tipo de actividad con ID 13 no existe.")
                        );
                        iaFuture.setActividad(ctTiposActividad);

                        LocalDate fechaFuture = c.getFechaCalendario().toLocalDate();
                        int dia = fechaFuture.getDayOfWeek().getValue();

                        if(horasDiarias == 5.0f){
                            horasFuture.set(dia-1, horasDiarias);
                        }else{
                            horasFuture.set(dia-1, Float.parseFloat(c.getTipoJornada().getHoras().toString()));
                        }

                    }
                }

                //Asignación de horas de Festivos a la imputación precargada
                Collections.reverse(horasFestivos);
                int cuantasHorasFestivo = 0;
                for(Float h : horasFestivos){
                    if(h>0.0f){
                        cuantasHorasFestivo++;
                    }
                }

                if(cuantasHorasFestivo > 0){
                    iaFestivos.setHoras(horasFestivos);
                    iaImputacionesProyectosDTOS.add(iaFestivos);
                }

                //Asignación de horas de Días Future a la imputación precargada
                Collections.reverse(horasFuture);
                int cuantasHorasFuture = 0;
                for(Float h : horasFuture){
                    if(h>0.0f){
                        cuantasHorasFuture++;
                    }
                }

                if(cuantasHorasFuture > 0){
                    iaFuture.setHoras(horasFuture);
                    iaImputacionesProyectosDTOS.add(iaFuture);
                }
            }
            //Días Festivos y Future

            List <Integer> proyectos = new ArrayList<>();
            for (IaImputacionesProyectos imputacionProyecto : imputacionesProyectos) {
                iaImputacionesProyectosDTO = new IaImputacionesProyectosDTO();
                iaImputacionesProyectosDTO.setIdImputacionProyecto(imputacionProyecto.getIdImputacionProyecto());
                iaImputacionesProyectosDTO.setActividad(imputacionProyecto.getTipoActividad());
                iaImputacionesProyectosDTO.setEstadoImputacion(imputacionProyecto.getEstadoImputacion());
                iaImputacionesProyectosDTO.setProyecto(proyectosRepository.findByIDProyecto(imputacionProyecto.getIdProyecto()));
                iaImputacionesProyectosDTO.setHoras(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyecto(imputacionProyecto.getIdImputacionProyecto()));

                Date fechaActual = new java.sql.Date(System.currentTimeMillis());
                //Comprobación de tipo de actividad y fecha para mostrar vacaciones dependiendo de
                // la semana que se quiera consultar (actual o anterior) El mostrado en el front es
                // diferente.
                if(iaImputacionesProyectosDTO.getActividad().getIdTipoActividad() == 1){
                    if(fechaActual.after(fechaFin)){
                        iaImputacionesProyectosDTOS.add(iaImputacionesProyectosDTO);
                    }
                }else{
                    iaImputacionesProyectosDTOS.add(iaImputacionesProyectosDTO);
                }

                for(IaImputacionesProyectosDTO ias : iaImputacionesProyectosDTOS){
                    if(ias.getIdImputacionProyecto()!=null){
                        proyectos.add(ias.getProyecto().getIdProyecto());
                    }
                }

                //Transformación de IAS antiguas o incompletas a un ArrayList con las siete posiciones
                //de la semana que se van a mostrar en el Front
                //*
                List<Float> imputacionesSemanaACero = new ArrayList<>(Collections.nCopies(7,0.0f));
                List<Float> getHorasReverse = iaImputacionesProyectosDTO.getHoras();
                Collections.reverse(getHorasReverse);
                List<String> iaHoras = imputacionesHorasRepository.obtenerFechasIaImputacionesHorasByIdImputacionProyecto
                            (fechaInicio, fechaFin, iaImputacionesProyectosDTO.getActividad().getIdTipoActividad(),
                                                            idCiaEmpleado, imputacionProyecto.getIdImputacionProyecto());

                //Creación de lista con horas únicas para vacaciones de días sueltos.
                ArrayList<String> iaHorasUnicas = iaHoras.stream().distinct().collect(Collectors.toCollection(ArrayList::new));

                for(int i=0; i<iaHorasUnicas.size();i++){
                    String[] horasSplit = iaHoras.get(i).split("/");

                    int anio = Integer.parseInt(horasSplit[2]);
                    int mes = Integer.parseInt(horasSplit[1]);
                    int dia = Integer.parseInt(horasSplit[0]);

                    LocalDate fecha = LocalDate.of(anio, mes, dia);
                    DayOfWeek diaSemana = fecha.getDayOfWeek();
                    int indice = diaSemana.getValue();
                    imputacionesSemanaACero.set(indice-1, getHorasReverse.get(i));
                }

                Collections.reverse(imputacionesSemanaACero);
                iaImputacionesProyectosDTO.setHoras(imputacionesSemanaACero);
            }

            iaPorSemanaDTO.setImputacionesProyectos(iaImputacionesProyectosDTOS);
            return iaPorSemanaDTO;
        } catch (Exception e) {
            log.error(e.toString() + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    /**
     * Método que devuelve una lista del tipo "IAPorSemanaDTO" mediante su fecha de inicio, de fin y del id del empleado.
     * @param fechaInicio
     * @param fechaFin
     * @param idCiaEmpleado
     * @return
     */
    @Override
    public List<IAPorSemanaDTO> getIAVacacionesPorSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado) {
        try {
            List<IAPorSemanaDTO> iaPorSemanaDTO = new ArrayList<>();
            List<IaPeriodoImputaciones> periodoImputaciones =
                                    periodoImputacionesRepository.getImputationPeriodHolidayOnDateRangeByIdCiaEmpleado
                                                                        (idCiaEmpleado, fechaInicio, fechaFin);

            if (null == periodoImputaciones)
            {
                return null;
            }

            for (int i = 0; i < periodoImputaciones.size(); i++)
            {
                IAPorSemanaDTO iaPorSemanaDTOobjeto = new IAPorSemanaDTO();
                iaPorSemanaDTOobjeto.setIdPeriodoImputacion(periodoImputaciones.get(i).getIdPeriodoImputacion());
                iaPorSemanaDTOobjeto.setEstadoImputacion(periodoImputaciones.get(i).getEstadoImputacion());

                iaPorSemanaDTO.add(iaPorSemanaDTOobjeto);

                List<IaImputacionesProyectos> imputacionesProyectos =
                                        imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones
                                                                (periodoImputaciones.get(i).getIdPeriodoImputacion());

                IaImputacionesProyectosDTO iaImputacionesProyectosDTO;

                List<IaImputacionesProyectosDTO> iaImputacionesProyectosDTOS = new ArrayList<>();

                //Transformación de IAS antiguas o incompletas a un ArrayList con las siete posiciones
                //de la semana que se van a mostrar en el Front
                List<Float> imputacionesSemanaACero = new ArrayList<>(Collections.nCopies(7,0.0f));

                List<Float> getHorasReverse = imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyecto
                                                        (imputacionesProyectos.get(0).getIdImputacionProyecto());

                Collections.reverse(getHorasReverse);

                List<String> fechasHoras = imputacionesHorasRepository.obtenerFechasIaImputacionesHorasByIdImputacionProyecto(fechaInicio,
                                                fechaFin, imputacionesProyectos.get(0).getTipoActividad().getIdTipoActividad(),
                                                        idCiaEmpleado, imputacionesProyectos.get(0).getIdImputacionProyecto());

                //Creación de lista con horas únicas para vacaciones de días sueltos.
                ArrayList<String> iaHorasUnicas = fechasHoras.stream().distinct().collect(Collectors.toCollection(ArrayList::new));

                for(int j=0; j<iaHorasUnicas.size();j++){
                    String[] horasSplit = fechasHoras.get(j).split("/");

                    int anio = Integer.parseInt(horasSplit[2]);
                    int mes = Integer.parseInt(horasSplit[1]);
                    int dia = Integer.parseInt(horasSplit[0]);

                    LocalDate fecha = LocalDate.of(anio, mes, dia);
                    DayOfWeek diaSemana = fecha.getDayOfWeek();
                    int indice = diaSemana.getValue();
                    imputacionesSemanaACero.set(indice-1, getHorasReverse.get(j));
                }

                //Se le da la vuelta al array de horas para que en el front se procese bien
                Collections.reverse(imputacionesSemanaACero);

                for (IaImputacionesProyectos imputacionProyecto : imputacionesProyectos)
                {
                    iaImputacionesProyectosDTO = new IaImputacionesProyectosDTO();
                    iaImputacionesProyectosDTO.setIdImputacionProyecto(imputacionProyecto.getIdImputacionProyecto());
                    iaImputacionesProyectosDTO.setActividad(imputacionProyecto.getTipoActividad());
                    iaImputacionesProyectosDTO.setEstadoImputacion(imputacionProyecto.getEstadoImputacion());
                    iaImputacionesProyectosDTO.setProyecto(proyectosRepository.findByIDProyecto(imputacionProyecto.getIdProyecto()));
                    iaImputacionesProyectosDTO.setHoras(imputacionesSemanaACero);
                    iaImputacionesProyectosDTOS.add(iaImputacionesProyectosDTO);
                }

                iaPorSemanaDTO.get(i).setImputacionesProyectos(iaImputacionesProyectosDTOS);
            }
            return iaPorSemanaDTO;
        } catch (Exception e) {
            log.error(e.toString() + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    /**
     * Método que devuelve una lista del tipo "IAPorSemanaDTO" mediante su fecha de inicio, de fin y del id del empleado.
     * @param fechaInicio
     * @param fechaFin
     * @param idCiaEmpleado
     * @return
     */
    @Override
    public List<IAPorSemanaDTO> getIAPermisosPorSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado) {
        try {
            List<IAPorSemanaDTO> iaPorSemanaDTO = new ArrayList<>();
            List<IaPeriodoImputaciones> periodoImputaciones =
                    periodoImputacionesRepository.getImputationPeriodPermitOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin);

            if (null == periodoImputaciones)
            {
                return null;
            }

            for (int i = 0; i < periodoImputaciones.size(); i++)
            {
                IAPorSemanaDTO iaPorSemanaDTOobjeto = new IAPorSemanaDTO();
                iaPorSemanaDTOobjeto.setIdPeriodoImputacion(periodoImputaciones.get(i).getIdPeriodoImputacion());
                iaPorSemanaDTOobjeto.setEstadoImputacion(periodoImputaciones.get(i).getEstadoImputacion());

                iaPorSemanaDTO.add(iaPorSemanaDTOobjeto);

                List<IaImputacionesProyectos> imputacionesProyectos =
                        imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(periodoImputaciones.get(i).getIdPeriodoImputacion());

                IaImputacionesProyectosDTO iaImputacionesProyectosDTO;

                List<IaImputacionesProyectosDTO> iaImputacionesProyectosDTOS = new ArrayList<>();

                for (IaImputacionesProyectos imputacionProyecto : imputacionesProyectos)
                {
                    iaImputacionesProyectosDTO = new IaImputacionesProyectosDTO();
                    iaImputacionesProyectosDTO.setIdImputacionProyecto(imputacionProyecto.getIdImputacionProyecto());
                    iaImputacionesProyectosDTO.setActividad(imputacionProyecto.getTipoActividad());
                    iaImputacionesProyectosDTO.setEstadoImputacion(imputacionProyecto.getEstadoImputacion());
                    iaImputacionesProyectosDTO.setProyecto(proyectosRepository.findByIDProyecto(imputacionProyecto.getIdProyecto()));
                    iaImputacionesProyectosDTO.setHoras(imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyecto(imputacionProyecto.getIdImputacionProyecto()));
                    iaImputacionesProyectosDTOS.add(iaImputacionesProyectosDTO);
                }

                iaPorSemanaDTO.get(i).setImputacionesProyectos(iaImputacionesProyectosDTOS);
            }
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

                //Transformación de IAS antiguas o incompletas a un ArrayList con las siete posiciones
                //de la semana que se van a mostrar en el Front
                List<Float> imputacionesSemanaACero = new ArrayList<>(Collections.nCopies(7,0.0f));
                List<Float> getHorasReverse = iaImputacionesProyectosDTO.getHoras();
                Collections.reverse(getHorasReverse);
                List<String> iaHoras = imputacionesHorasRepository.obtenerFechasIaImputacionesHorasByIdImputacionProyecto
                        (fechaInicio, fechaFin, iaImputacionesProyectosDTO.getActividad().getIdTipoActividad(),
                                idCiaEmpleado, imputacionProyecto.getIdImputacionProyecto());

                //Creación de lista con horas únicas para vacaciones de días sueltos.
                ArrayList<String> iaHorasUnicas = iaHoras.stream().distinct().collect(Collectors.toCollection(ArrayList::new));

                for(int i=0; i<iaHorasUnicas.size();i++){
                    String[] horasSplit = iaHoras.get(i).split("/");

                    int anio = Integer.parseInt(horasSplit[2]);
                    int mes = Integer.parseInt(horasSplit[1]);
                    int dia = Integer.parseInt(horasSplit[0]);

                    LocalDate fecha = LocalDate.of(anio, mes, dia);
                    DayOfWeek diaSemana = fecha.getDayOfWeek();
                    int indice = diaSemana.getValue();
                    imputacionesSemanaACero.set(indice-1, getHorasReverse.get(i));
                }

                Collections.reverse(imputacionesSemanaACero);
                iaImputacionesProyectosDTO.setHoras(imputacionesSemanaACero);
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
            // Comprueba que el usuario que imputa sea el mismo que el que se va a imputar
            if (SecurityUtils.getCurrentUserUidCia().intValue() != imputacionActividadDTO.getIdCiaEmpleado().intValue()) {
                throw new IntranetException(SecurityUtils.getCurrentUserLogin() + "(" + SecurityUtils.getCurrentUserUidCia() + ")" +
                        LogConstants.LOG_NOT_IMP_ID + imputacionActividadDTO.getIdCiaEmpleado());
            }
            validateImputacionActividadDTOControlVista(imputacionActividadDTO);
        } else if (controlVista == 2) {
            validateImputacionActividadDTOControlVista(imputacionActividadDTO);
        } else {
            //Comprobación de que no se ha imputado a un proyecto fuera de fecha de garantía o fuera de fecha fin en su defecto
            List<ImputacionDTO> listImputaciones = imputacionActividadDTO.getImputaciones();

            if (listImputaciones != null && !listImputaciones.isEmpty()) {
                listImputaciones.forEach(imputacion -> {
                    PrProyectos proyecto = proyectoRepository.findProyectoById(imputacion.getIdProyecto());

                    // Recorre las horas introducidas en la imputación
                    for (int i = 0; i < imputacion.getHoras().size(); i++) {
                        // Solo verificamos si hay horas en el día actual
                        if (imputacion.getHoras().get(i) > 0) { // Se asegura que las horas sean mayores que cero
                            // Calcula la fecha de imputación
                            java.util.Date fechaImputacion = DateUtil.sumarDias(imputacionActividadDTO.getFechaInicio(), i);

                            // Verificar la fecha de garantía o fecha de fin si no hay garantía
                            java.util.Date fechaLimite = (proyecto.getFechaGarantia() != null) ?
                                    proyecto.getFechaGarantia() : proyecto.getFechaFin();

                            //Se normalizan las fechas para que solo comparen el día y no tengan en cuenta las horas, minutos y segundos
                            fechaImputacion = truncarHora(fechaImputacion);
                            fechaLimite = truncarHora(fechaLimite);

                            // Si fechaLimite no es null, permitimos imputar hasta el último día inclusive
                            if (fechaLimite != null && fechaImputacion.after(fechaLimite)) {
                                imputationDisabled.set(true); // Bloquear si ya pasó la fecha de garantía o la fecha de fin
                                break;
                            }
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
    /**
     * Método para truncar la hora de una fecha, dejándola a las 00:00:00
     * @param fecha Objeto que contiene la fecha que se va a modificar
     * @return Devuelve con las horas, minutos y segundos a 0
     */
    private java.util.Date truncarHora(java.util.Date fecha) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(fecha);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }
    private void validateImputacionActividadDTOControlVista(ImputacionActividadDTO imputacionActividadDTO)
            throws IntranetException {
        // Comprueba que las fechas introducidas son el lunes y el domingo de esa misma semana
        // Get calendar set to current date and time

        LocalDate lunesSemanaImputacion = imputacionActividadDTO.getFechaInicio().toLocalDate();
        LocalDate domingoSemanaImputacion = imputacionActividadDTO.getFechaFin().toLocalDate();

        // Las siguientes variables se usan para comprobar que los 2 días pertenezcan a la misma semana
        // Este método permite comprobar que 2 días pertenecen a la misma semana aunque esa semana tenga
        // justo en medio un cambio de año
        WeekFields weekFields = WeekFields.of(Locale.forLanguageTag("es-ES"));
        int semanaFechaInicio = lunesSemanaImputacion.get(weekFields.weekOfWeekBasedYear());
        int semanaFechaFin = domingoSemanaImputacion.get(weekFields.weekOfWeekBasedYear());
        int yearFechaInicio = lunesSemanaImputacion.get(weekFields.weekBasedYear());
        int yearFechaFin = domingoSemanaImputacion.get(weekFields.weekBasedYear());

        log.info(LogConstants.LOG_LUNES_IMPUTADO + imputacionActividadDTO.getFechaInicio() +
                LogConstants.LOG_DOMINGO_IMPUTADO + imputacionActividadDTO.getFechaFin());

        if (!(lunesSemanaImputacion.getDayOfWeek().equals(DayOfWeek.MONDAY) &&
                domingoSemanaImputacion.getDayOfWeek().equals(DayOfWeek.SUNDAY) &&
                semanaFechaInicio == semanaFechaFin &&
                yearFechaInicio == yearFechaFin)) {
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

    @Transactional(rollbackFor = Exception.class)
    public Boolean saveIA(ImputacionActividadDTO imputacionActividadDTO, Integer controlVista) throws IntranetException {

        try {

            List<ImputacionDTO> insertarIABBDD = new ArrayList<>();
            List<ImputacionDTO> imps = imputacionActividadDTO.getImputaciones();

            for(ImputacionDTO imp : imps){

                if(imp.getIdTipoActividad() == 2 || imp.getIdTipoActividad() == 13){
                    imp.setIdEstado(1);
                }

                List<Float> horas = new ArrayList<>();
                List<Integer> posHorasImputadas = new ArrayList<>(Collections.nCopies(7,0));
                int pos = 0;
                for(Float h : imp.getHoras()){

                    h = (h==null) ? 0.0f : h; //Estoy comprobando si el valor llega nulo para evitar errores.

                    if(h > 0.0f){
                        horas.add(h);
                        posHorasImputadas.set(pos, 1);
                    }
                    pos++;
                }

                horas.add(0.0f);

                ImputacionDTO impDTO = volcadoDatosIA(imp, horas, posHorasImputadas);
                insertarIABBDD.add(impDTO);
            }

            imputacionActividadDTO.setImputaciones(insertarIABBDD);

            // Valida los datos recibidos
            this.validateImputacionActividadDTO(imputacionActividadDTO, controlVista);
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
                periodoImputaciones = ImputacionesUtil.generarIaPeriodoImputaciones(
                        imputacionActividadDTO.getIdCiaEmpleado(),
                        imputacionActividadDTO.getFechaInicio(),
                        imputacionActividadDTO.getFechaFin(),
                        imputacionActividadDTO.getIdEstado()
                );
                periodoImputaciones = periodoImputacionesRepository.save(periodoImputaciones);
            }

            if (periodoImputaciones.getIdEstadoImputacion().equals(RECHAZADA)) {
                CtEstadosImputaciones estadosImputaciones = new CtEstadosImputaciones();
                estadosImputaciones.setNombre(MODIFICADA_STR);
                estadosImputaciones.setIdEstadoImputacion(MODIFICADA);
                periodoImputaciones.setIdEstadoImputacion(MODIFICADA);
                periodoImputaciones.setEstadoImputacion(estadosImputaciones);
            } else {
                if (!periodoImputaciones.getIdEstadoImputacion().equals(VALIDADA)) {
                    periodoImputaciones = calculoHoras(imputacionActividadDTO, periodoImputaciones, controlVista);
                    periodoImputaciones = periodoImputacionesRepository.save(periodoImputaciones);
                }
            }
            if (controlVista == 2) {
                CtEstadosImputaciones ctEstadoImputacionValidada = new CtEstadosImputaciones();
                ctEstadoImputacionValidada.setIdEstadoImputacion(VALIDADA);
                ctEstadoImputacionValidada.setNombre(VALIDADA_STR);
                periodoImputaciones.setEstadoImputacion(ctEstadoImputacionValidada);

                periodoImputaciones.setIdEstadoImputacion(ctEstadoImputacionValidada.getIdEstadoImputacion());
                periodoImputaciones = periodoImputacionesRepository.save(periodoImputaciones);
            }

            List <Integer> idsPeriodoImputacion = periodoImputacionesRepository.getIdPeriodoImputacionByIdCiaEmpleado(
                    imputacionActividadDTO.getFechaInicio(), imputacionActividadDTO.getFechaFin(), imputacionActividadDTO.getIdCiaEmpleado());

            //Se obtienen las imputaciones a los proyectos
            List<IaImputacionesProyectos> imputacionProyecto =
                    imputacionesProyectosRepository.getImputedProjectsByIdsPeriodoImputaciones(idsPeriodoImputacion);

            List<Integer> listaImputacionesProyecto = new ArrayList<>();

            for (int i = 0; i < imputacionActividadDTO.getImputaciones().size(); i++) {
//                if(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad() == 1){
//                    continue;
//                }
                IaImputacionesProyectos imputacionesProyectos = new IaImputacionesProyectos();
                boolean exists = false;

                for (IaImputacionesProyectos aux : imputacionProyecto) {
                    log.info(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad() + " - " +
                            imputacionActividadDTO.getImputaciones().get(i).getIdProyecto());
                    log.info(aux.getTipoActividad().getIdTipoActividad() + " - " + aux.getIdProyecto());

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
                imputacionesProyectos.setIdPeriodoImputacion(periodoImputaciones.getIdPeriodoImputacion());
                imputacionesProyectos.setIdProyecto(proyecto.getIdProyecto());
                imputacionesProyectos.setIdTipoActividad(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad());
                Integer estadoImputacion = 0;
                if (controlVista == 2) {
                    estadoImputacion = VALIDADA;
                    //enviarCorreoRRHHyEmpleado(imputacionActividadDTO);
                } else {
                    estadoImputacion = this.autovalidarIASiEmpleadoEsRToValidador(proyecto, imputacionesProyectos);
                }
                if (!estadoImputacion.equals(VALIDADA) && periodoImputaciones.getIdEstadoImputacion().equals(MODIFICADA)) {
                    estadoImputacion = MODIFICADA;
                }
                imputacionesProyectos.setIdEstadoImputacion(estadoImputacion);
                // Si no hay registros inserta uno nuevo
                if (!exists) {
                    // Inserta un registro en iaImputacionesProyectos con los datos recibidos
                    imputacionesProyectos = imputacionesProyectosRepository.save(imputacionesProyectos);
                    listaImputacionesProyecto.add(imputacionesProyectos.getIdImputacionProyecto());
                    Integer idImputacionesProyecto = imputacionesProyectos.getIdImputacionProyecto();

                    int posInformada = 0;
                    for (int j = 0; j < imputacionActividadDTO.getImputaciones().get(i).getPosHorasImputadas().size(); j++) {

                        if(imputacionActividadDTO.getImputaciones().get(i).getPosHorasImputadas().get(j) > 0){

                            java.sql.Date fecha = DateUtil.sumarDias(imputacionActividadDTO.getFechaInicio(), j);
                            IaImputacionesHoras imputacionesDia = ImputacionesUtil.generarIaImputacionesHoras(
                                    imputacionesProyectos, idImputacionesProyecto, fecha,
                                    imputacionActividadDTO.getImputaciones().get(i).getHoras().get(posInformada)
                            );
                            log.info(imputacionesDia);
                            imputacionesHorasRepository.save(imputacionesDia);
                            posInformada++;
                        }
                    }

                } else {
                    if(this.autovalidarIASiEmpleadoEsRToValidador(proyecto, imputacionesProyectos) == 3){
                        imputacionesProyectosRepository.updateTipoActividad(
                                imputacionesProyectos.getIdImputacionProyecto(),
                                imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad(),
                                3
                        );
                    }
                    else{
                        imputacionesProyectosRepository.updateTipoActividad(
                                imputacionesProyectos.getIdImputacionProyecto(),
                                imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad(),
                                imputacionActividadDTO.getImputaciones().get(i).getIdEstado()
                        );
                    }


                    if (controlVista != 2) {
                        if (this.autovalidarIASiEmpleadoEsRToValidador(proyecto, imputacionesProyectos) != 3) {
                            imputacionesProyectosRepository.updateIdImputacionProyecto(
                                    MODIFICADA, imputacionesProyectos.getIdImputacionProyecto());
                        }
                    } else {
                        imputacionesProyectosRepository.updateIdImputacionProyecto(
                                VALIDADA, imputacionesProyectos.getIdImputacionProyecto());
                    }

                    List<IaImputacionesHoras> idsImputacion = imputacionesHorasRepository.obtenerHorasImputadasPorImputacionProyecto(
                            imputacionesProyectos.getIdImputacionProyecto()
                    );

                    int posActualizar = 0;
                    Integer idImputacionesProyecto = imputacionesProyectos.getIdImputacionProyecto();

                    for (int j = 0; j < imputacionActividadDTO.getImputaciones().get(i).getPosHorasImputadas().size(); j++) {
                        java.sql.Date fechaImp = DateUtil.sumarDias(imputacionActividadDTO.getFechaInicio(), j);
                        LocalDate fecha = fechaImp.toLocalDate();
                        DayOfWeek diaSemana = fecha.getDayOfWeek();
                        int indice = diaSemana.getValue();
                        List<IaImputacionesHoras> existeEnBBDD = imputacionesHorasRepository.findByImputacionProyectoIdAndFechaImputacion(idImputacionesProyecto, fechaImp);
                        int hPosAnalizar = imputacionActividadDTO.getImputaciones().get(i).getPosHorasImputadas().get(indice-1);
                        Float horasIA = imputacionActividadDTO.getImputaciones().get(i).getHoras().get(posActualizar);

                        if (existeEnBBDD != null && !existeEnBBDD.isEmpty()) {
                            if(hPosAnalizar == 0) {
                                imputacionesHorasRepository.deleteIaImputacionesHoras(existeEnBBDD.get(0).getIdImputacion());
                            } else {
                                imputacionesHorasRepository.updateIaImputacionesHoras(existeEnBBDD.get(0).getIdImputacion(), horasIA);
                                posActualizar++;
                            }
                        } else if(hPosAnalizar>0) {

                            imputacionesHorasRepository.insertIaImputacionesHoras(idImputacionesProyecto,
                                    SecurityUtils.getCurrentUserUidCia(), new Date(System.currentTimeMillis()), fechaImp,
                                    imputacionActividadDTO.getImputaciones().get(i).getHoras().get(posActualizar));

                            posActualizar++;
                        }

                        if(posActualizar >= imputacionActividadDTO.getImputaciones().get(i).getHoras().size()){
                            break;
                        }
                    }
                }
            }

            if (controlVista == 0 || controlVista == 1) {
                // enviarCorreoRTyManager(imputacionActividadDTO);
            }

            log.info("Deleted " + imputacionesProyectosRepository.deleteImputaciones(
                    listaImputacionesProyecto, periodoImputaciones.getIdPeriodoImputacion()
            ) + " imputations");

            return true;
        } catch (Exception e) {
            log.error(e + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    public ImputacionDTO volcadoDatosIA(ImputacionDTO imp, List<Float> horas, List<Integer> posHorasImputadas) {
        ImputacionDTO impDTO = new ImputacionDTO();
        impDTO.setHoras(horas);
        impDTO.setIdProyecto(imp.getIdProyecto());
        impDTO.setIdTipoActividad(imp.getIdTipoActividad());
        impDTO.setIdEstado(imp.getIdEstado());
        impDTO.setPosHorasImputadas(posHorasImputadas);
        return impDTO;
    }

    /**
     * Se comprueban las horas que tiene el empleado y en función de las horas
     * imputadas el estado del PERIODO de la IA será uno u otro
     *
     * @param imputacionActividadDTO imputaciones de actividad del periodo
     * @param periodoImputaciones    periodo de imputación al guardar
     * @return el periodo de imputación
     */
    public IaPeriodoImputaciones calculoHoras(ImputacionActividadDTO imputacionActividadDTO, IaPeriodoImputaciones periodoImputaciones, Integer controlVista) {
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(imputacionActividadDTO.getIdCiaEmpleado()).get();
        List<ImputacionDTO> listaImputaciones = imputacionActividadDTO.getImputaciones();
        double horas = 0;
        for (ImputacionDTO imp : listaImputaciones) {
            for (float horasAux : imp.getHoras()) {
                horas = horas + horasAux;
            }
        }
        double horasSemana = horas;

        int conteoJornadasEspeciales = 0;
        try {
            List<CaCalendarios> calendarios = calendarioService.getCalendarsByEmployeeAndDates(empleado.getIdCiaEmpleado(), periodoImputaciones.getFechaInicio(), periodoImputaciones.getFechaFin());

            for(CaCalendarios calendario : calendarios){
                if(calendario.getTipoJornada().getNombre().equals("Jornada Especial")){
                    conteoJornadasEspeciales++;
                }
            }
        } catch (IntranetException e) {
            throw new RuntimeException(e);
        }


        BigDecimal horasSemanalesEmpleado = empleado.getHorasSemanales();
        //si el valor de las horas es null en bbdd seteamos 40 por defecto, y no salte null pointer
        if (horasSemanalesEmpleado == null) {
            horasSemanalesEmpleado = BigDecimal.valueOf(40);
        }

        double diferenciaEntreJornadas = 0.5;

        if(horasSemanalesEmpleado.compareTo(BigDecimal.valueOf(40.00)) == 0){
            String horasSemanales = String.valueOf(horasSemanalesEmpleado);
            double horasSemanalesDouble = Double.parseDouble(horasSemanales) - (diferenciaEntreJornadas*conteoJornadasEspeciales);
            horasSemanalesEmpleado = BigDecimal.valueOf(horasSemanalesDouble);
        }

        CtEstadosImputaciones estadosImputaciones = new CtEstadosImputaciones();
        if (horasSemana < horasSemanalesEmpleado.doubleValue()) {
            estadosImputaciones.setIdEstadoImputacion(IasConstants.IA_PENDIENTE);
            estadosImputaciones.setNombre(PENDIENTE_STR);
            periodoImputaciones.setIdEstadoImputacion(IasConstants.IA_PENDIENTE);
            periodoImputaciones.setEstadoImputacion(estadosImputaciones);

        } else {
            //Comprobar aqui el origen de la vista

            //En el caso de que venga de IAs pendientes se cambiará a Modificada para que PL y Mánager puedan validar
            if (controlVista == 1) {
                estadosImputaciones.setIdEstadoImputacion(MODIFICADA);
                estadosImputaciones.setNombre(MODIFICADA_STR);
                periodoImputaciones.setIdEstadoImputacion(MODIFICADA);
                periodoImputaciones.setEstadoImputacion(estadosImputaciones);
            } else {
                estadosImputaciones.setIdEstadoImputacion(COMPLETADA);
                estadosImputaciones.setNombre(COMPLETADA_STR);
                periodoImputaciones.setIdEstadoImputacion(COMPLETADA);
                periodoImputaciones.setEstadoImputacion(estadosImputaciones);
            }
        }
        return periodoImputaciones;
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
        return COMPLETADA;
    }


    /**
     * Enviar correo rt y manager.
     *
     * @param imputacionActividadDTO the imputacion actividad dto
     * @throws IntranetException the intranet exception
     */
    public void enviarCorreoRTyManager(ImputacionActividadDTO imputacionActividadDTO) throws IntranetException {


        AtomicBoolean managerAvisado = new AtomicBoolean(false);

        //Obtengo el mánager del empleado que imputa
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(imputacionActividadDTO.getIdCiaEmpleado())
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
        EmEmpleados managerEmpleado = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaManager())
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

        log.info("Enviando correos a Mánager y Responsable técnico...");
        log.info("Enviando correo a mánager: " + managerEmpleado.getNombre() + ' ' + managerEmpleado.getPrimerApellido());

       SimpleDateFormat f = new SimpleDateFormat("dd-MM-yyyy");
        // Obtener el calendario actual
        Calendar calendar = Calendar.getInstance();

        // Establecer el primer día de la semana como lunes
        calendar.setFirstDayOfWeek(Calendar.MONDAY);

        // Obtener el número de día de la semana actual
        int diaSemanaActual = calendar.get(Calendar.DAY_OF_WEEK);

        // Calcular la diferencia de días para llegar al lunes de esta semana
        int diferenciaDias = diaSemanaActual - Calendar.MONDAY;


        // Establecer el lunes de esta semana
        if (diferenciaDias < 0) {
            // Si es domingo, ajustar la diferencia para obtener el lunes anterior
            diferenciaDias = 7 + diferenciaDias;
        }
        // Restar la diferencia de días al calendario actual para obtener el lunes de esta semana
        calendar.add(Calendar.DAY_OF_MONTH, -diferenciaDias);
        // Obtener el objeto Date correspondiente al lunes de esta semana
        java.util.Date lunesDeEstaSemana =  calendar.getTime();

        String fechaAcutalString = f.format(lunesDeEstaSemana);
        String fechaInicoString = f.format(imputacionActividadDTO.getFechaInicio());
        //Recorro los proyectos para realizar el envío de correos
        for (ImputacionDTO imputacion : imputacionActividadDTO.getImputaciones()) {

            try {
                //Si la imputación se encuentra modificada
                if(!fechaInicoString.equals(fechaAcutalString)) {

                if (Constants.ESTADO_IA_MODIFICADA.equals(imputacion.getIdEstado())) {
                    if (imputacion.getIdProyecto() == 0 && managerEmpleado != null && !managerAvisado.get()) {
                        managerAvisado.set(true);
                        emailService.emailAvisoManagerRtIARechazadaEditada(
                                SecurityUtils.getCurrentUserLogin(),
                                managerEmpleado,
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



                /*****************************************************************
                 * Se ha añadido el siguiente "else" para poder enviar el email  *
                 * cuando la IA es válida (los anteriores envíos son para los    *
                 * casos en los que se rechaza). En principio solo debe recibir  *
                 * el correo el Responsable Tëcnico, el Manager no.              *
                 *****************************************************************/

                else
                {
                    EmEmpleados responsableTecnico = proyectoRepository.findProyectoById(imputacion.getIdProyecto()).getResponsableTecnico();
                    log.info("Enviando correo a responsable técnico: " + responsableTecnico.getNombre() + ' ' + responsableTecnico.getPrimerApellido());
                    emailService.emailAvisoManagerRtIAEditada(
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

    public void enviarCorreoRRHHyEmpleado(ImputacionActividadDTO imputacionActividadDTO) throws IntranetException {


        AtomicBoolean managerAvisado = new AtomicBoolean(false);

        //Obtengo el mánager del empleado que imputa
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(imputacionActividadDTO.getIdCiaEmpleado())
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

        log.info("Enviando correos a RRHH y Empleado...");

        SimpleDateFormat f = new SimpleDateFormat("dd-MM-yyyy");
        // Obtener el calendario actual
        Calendar calendar = Calendar.getInstance();

        // Establecer el primer día de la semana como lunes
        calendar.setFirstDayOfWeek(Calendar.MONDAY);

        // Obtener el número de día de la semana actual
        int diaSemanaActual = calendar.get(Calendar.DAY_OF_WEEK);

        // Calcular la diferencia de días para llegar al lunes de esta semana
        int diferenciaDias = diaSemanaActual - Calendar.MONDAY;


        // Establecer el lunes de esta semana
        if (diferenciaDias < 0) {
            // Si es domingo, ajustar la diferencia para obtener el lunes anterior
            diferenciaDias = 7 + diferenciaDias;
        }
        // Restar la diferencia de días al calendario actual para obtener el lunes de esta semana
        calendar.add(Calendar.DAY_OF_MONTH, -diferenciaDias);
        // Obtener el objeto Date correspondiente al lunes de esta semana
        java.util.Date lunesDeEstaSemana =  calendar.getTime();

        String fechaAcutalString = f.format(lunesDeEstaSemana);
        String fechaInicoString = f.format(imputacionActividadDTO.getFechaInicio());
        //Recorro los proyectos para realizar el envío de correos
        for (ImputacionDTO imputacion : imputacionActividadDTO.getImputaciones()) {

            try {
                //Si la imputación se encuentra modificada
                if(!fechaInicoString.equals(fechaAcutalString)) {

                    if (Constants.ESTADO_IA_MODIFICADA.equals(imputacion.getIdEstado())) {
                            managerAvisado.set(true);
                            emailService.emailAvisoRRHHRtIARechazadaEditada(
                                    empleado.getEmail().split("@")[0],
                                    proyectoRepository.findProyectoById(imputacion.getIdProyecto()),
                                    imputacionActividadDTO.getFechaInicio().toString(),
                                    imputacionActividadDTO.getFechaFin().toString(),
                                    empleado);

                    }



                    /*****************************************************************
                     * Se ha añadido el siguiente "else" para poder enviar el email  *
                     * cuando la IA es válida (los anteriores envíos son para los    *
                     * casos en los que se rechaza). En principio solo debe recibir  *
                     * el correo el Responsable Tëcnico, el Manager no.              *
                     *****************************************************************/

                    else
                    {
                        emailService.emailAvisoRRHHRtIAEditada(
                                empleado.getEmail().split("@")[0],
                                proyectosRepository.findProyectoById(imputacion.getIdProyecto()),
                                imputacionActividadDTO.getFechaInicio().toString(),
                                imputacionActividadDTO.getFechaFin().toString(),
                                empleado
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
            IaImputacionesProyectos nuevaImputacionProyecto = null;
            //Se recorren las imputaciones de largo plazo
            for (int i = 0; i < imputacionActividadDTO.getImputaciones().size(); i++) {
                nuevaImputacionProyecto = new IaImputacionesProyectos();
                boolean exists = false;
                //Se recorren los proyectos ya imputados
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
//        Date fechaPuntero = fechaInicio;

        int dia = 0;
        boolean diaNoEspecial = false;
        boolean diaFuture = false;
        boolean diaFestivo = false;

        //Se formatea la fecha para que al compararlas utilizando equals solo tenga en cuenta día, mes y año
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        Date fechaPuntero = Date.valueOf(formato.format(fechaInicio));
        Date fechaInicioLargoPlazoF =
                fechaInicioLargoPlazo != null ? Date.valueOf(formato.format(fechaInicioLargoPlazo)) : null;
        Date fechaFinLargoPlazoF =
                fechaFinLargoPlazo != null ? Date.valueOf(formato.format(fechaFinLargoPlazo)) : null;

        while (fechaPuntero.before(fechaLimite) && dia < 7) {

            Boolean condition1 = fechaInicioLargoPlazoF != null && (fechaPuntero.equals(fechaInicioLargoPlazoF) || fechaPuntero.after(fechaInicioLargoPlazoF));
            Boolean condition2 = fechaInicioLargoPlazoF == null && fechaFinLargoPlazo == null;
            Boolean condition3 = fechaFinLargoPlazoF != null && (fechaPuntero.before(fechaFinLargoPlazoF) || fechaPuntero.equals(fechaFinLargoPlazoF));

            if (condition1 || condition2 || condition3) {

                boolean encontradoEnCalendario = false;

                for (CaCalendarios calendario : calendarios) {
                    if (fechaPuntero.equals(calendario.getFechaCalendario())) {
                        encontradoEnCalendario = true;
                        if (FUTURE_DAY_ID.equals(calendario.getIdTipoDia())) {
                            diaFuture = true;
                        } else if (PUBLIC_HOLIDAY_DAY_ID.equals(calendario.getIdTipoDia())) {
                            diaFestivo = true;
                        }
                        break;
                    }
                }

                if (!encontradoEnCalendario) {
                    diaNoEspecial = true; // No se encontró en el calendario, marcar como no especial.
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

            Boolean condition1 = fechaInicioLargoPlazoF != null && (fechaPuntero.equals(fechaInicioLargoPlazoF) || fechaPuntero.after(fechaInicioLargoPlazoF));
            Boolean condition2 = fechaInicioLargoPlazoF == null && fechaFinLargoPlazo == null;
            Boolean condition3 = fechaFinLargoPlazoF != null && (fechaPuntero.before(fechaFinLargoPlazoF) || fechaPuntero.equals(fechaFinLargoPlazoF));

            // día dentro del rango de Largo Plazo
            if (condition1 || condition2 || condition3) {
                if (diaNoEspecial) {
                    IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fechaPuntero);
                    imputacionesDia.setIdImputacionProyecto(idImputacionProyecto);

                    if (calendarios.isEmpty()) {
                        imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(dia));
                    } else {
                        // Buscar el calendario correspondiente a la fechaPuntero
                        CaCalendarios calendarioCorrespondiente = null;
                        for (CaCalendarios calendario : calendarios) {
                            if (fechaPuntero.equals(calendario.getFechaCalendario())) {
                                calendarioCorrespondiente = calendario;
                                break;
                            }
                        }

                        if (calendarioCorrespondiente != null &&
                                (FUTURE_DAY_ID.equals(calendarioCorrespondiente.getIdTipoDia()) || PUBLIC_HOLIDAY_DAY_ID.equals(calendarioCorrespondiente.getIdTipoDia()))) {
                            // Día future o festivo
                            imputacionesDia.setHorasImputadas(0.0f);
                        } else {
                            // Día no especial o sin entrada en el calendario
                            imputacionesDia.setHorasImputadas(imputacionActividadDTO.getImputaciones().get(i).getHoras().get(dia));
                        }
                    }
                    imputacionesHorasRepository.save(imputacionesDia);
                }

                if (i == 0 && diaFuture && !diasFuture.contains(fechaPuntero)) {
                    IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fechaPuntero);
                    imputacionesDia.setIdImputacionProyecto(idImputacionProyectoDiaFuture);

                    if (calendarios.isEmpty()) {
                        imputacionesDia.setHorasImputadas(0.0f);
                    } else {
                        // Buscar el calendario correspondiente a la fechaPuntero
                        CaCalendarios calendarioCorrespondiente = null;
                        for (CaCalendarios calendario : calendarios) {
                            if (fechaPuntero.equals(calendario.getFechaCalendario())) {
                                calendarioCorrespondiente = calendario;
                                break;
                            }
                        }

                        if (calendarioCorrespondiente != null && FUTURE_DAY_ID.equals(calendarioCorrespondiente.getIdTipoDia())) {
                            imputacionesDia.setHorasImputadas(calendarioCorrespondiente.getTipoJornada().getHoras().floatValue());
                            diasFuture.add(fechaPuntero);
                        } else {
                            imputacionesDia.setHorasImputadas(0.0f);
                        }
                    }

                    imputacionesHorasRepository.save(imputacionesDia);
                }

                if (i == 0 && diaFestivo && !diasFestivo.contains(fechaPuntero)) {
                    IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fechaPuntero);
                    imputacionesDia.setIdImputacionProyecto(idImputacionProyectoDiaFestivo);

                    if (calendarios.isEmpty()) {
                        imputacionesDia.setHorasImputadas(0.0f);
                    } else {
                        // Buscar el calendario correspondiente a la fechaPuntero
                        CaCalendarios calendarioCorrespondiente = null;
                        for (CaCalendarios calendario : calendarios) {
                            if (fechaPuntero.equals(calendario.getFechaCalendario())) {
                                calendarioCorrespondiente = calendario;
                                break;
                            }
                        }

                        if (calendarioCorrespondiente != null && PUBLIC_HOLIDAY_DAY_ID.equals(calendarioCorrespondiente.getIdTipoDia())) {
                            imputacionesDia.setHorasImputadas(calendarioCorrespondiente.getTipoJornada().getHoras().floatValue());
                            diasFestivo.add(fechaPuntero);
                        } else {
                            imputacionesDia.setHorasImputadas(0.0f);
                        }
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

    private void modificarIASemanaLargoPlazo(int i, IaPeriodoImputaciones periodoImputaciones, IaImputacionesProyectos nuevaImputacionProyecto,
                                             ImputacionActividadDTO imputacionActividadDTO, Date fechaInicio, Date fechaLimite,
                                             Date fechaInicioLargoPlazo, Date fechaFinLargoPlazo, List<CaCalendarios> calendarios) throws IntranetException {

        //Se formatea la fecha para que al compararlas utilizando equals solo tenga en cuenta día, mes y año
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        Date fechaPuntero = Date.valueOf(formato.format(fechaInicio));
        Date fechaLimiteF = Date.valueOf(formato.format(fechaLimite));
        Date fechaInicioLargoPlazoF =
                fechaInicioLargoPlazo != null ? Date.valueOf(formato.format(fechaInicioLargoPlazo)) : null;
        Date fechaFinLargoPlazoF =
                fechaFinLargoPlazo != null ? Date.valueOf(formato.format(fechaFinLargoPlazo)) : null;

        // Actualizar estado del periodo de imputaciones
        periodoImputacionesRepository.updateIdEstado(periodoImputaciones.getIdPeriodoImputacion(), ID_ESTADO_VALIDADO);
        imputacionesProyectosRepository.updateTipoActividad(nuevaImputacionProyecto.getIdImputacionProyecto(),
                imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad(), ID_ESTADO_VALIDADO);

        // Obtener la lista de imputaciones
        List<IaImputacionesHoras> listaImputaciones = imputacionesHorasRepository.obtenerHorasImputadasPorImputacionProyecto(
                nuevaImputacionProyecto.getIdImputacionProyecto());

        // Validar que la lista no esté vacía
        if (listaImputaciones == null || listaImputaciones.isEmpty()) {
            throw new IntranetException("No hay imputaciones de horas asociadas al proyecto: " + nuevaImputacionProyecto.getIdImputacionProyecto());
        }

        int dia = 0;

        // Bucle para procesar días de lunes a viernes
        while (fechaPuntero.before(fechaLimiteF) && dia < listaImputaciones.size()) {
            // Obtener las horas imputadas para el día
            Float horasImputadas = imputacionActividadDTO.getImputaciones().get(i).getHoras().get(dia);

            Boolean condition1 = fechaInicioLargoPlazoF != null && (fechaPuntero.equals(fechaInicioLargoPlazoF) || fechaPuntero.after(fechaInicioLargoPlazoF));
            Boolean condition2 = fechaInicioLargoPlazoF == null && fechaFinLargoPlazo == null;
            Boolean condition3 = fechaFinLargoPlazoF != null && (fechaPuntero.before(fechaFinLargoPlazoF) || fechaPuntero.equals(fechaFinLargoPlazoF));

            boolean esProyecto = !nuevaImputacionProyecto.getIdProyecto().equals(0) &&
                    !(nuevaImputacionProyecto.getTipoActividad().getIdTipoActividad().equals(13)
                            || nuevaImputacionProyecto.getTipoActividad().getIdTipoActividad().equals(2));
            boolean diaFuture = nuevaImputacionProyecto.getIdProyecto().equals(0) &&
                    nuevaImputacionProyecto.getTipoActividad().getIdTipoActividad().equals(13);
            boolean diaFestivo = nuevaImputacionProyecto.getIdProyecto().equals(0) &&
                    nuevaImputacionProyecto.getTipoActividad().getIdTipoActividad().equals(2);

            // Día dentro del rango de Largo Plazo
            if (condition1 || condition2 || condition3) {
                // Buscar el calendario correspondiente a la fechaPuntero
                CaCalendarios calendarioCorrespondiente = null;
                for (CaCalendarios calendario : calendarios) {
                    if (fechaPuntero.equals(calendario.getFechaCalendario())) {
                        calendarioCorrespondiente = calendario;
                        break;
                    }
                }

                if (calendarioCorrespondiente != null) {
                    // Verificar si el día es festivo o futuro
                    boolean esDiaFestivo = Objects.equals(calendarioCorrespondiente.getIdTipoDia(), PUBLIC_HOLIDAY_DAY_ID);
                    boolean esDiaFuturo = Objects.equals(calendarioCorrespondiente.getIdTipoDia(), FUTURE_DAY_ID);

                    if (esDiaFestivo || esDiaFuturo) {
                        // Si es un proyecto y cae en un festivo/future, poner a 0.0f
                        if (esProyecto) {
                            horasImputadas = 0.0f; // Proyectos a 0.0f
                        } else {
                            // Para días festivos o futuros, mantener las horas del calendario
                            if (diaFuture && esDiaFuturo){
                                horasImputadas = calendarioCorrespondiente.getTipoJornada().getHoras().floatValue();
                            } else if (diaFestivo && esDiaFestivo) {
                                horasImputadas = calendarioCorrespondiente.getTipoJornada().getHoras().floatValue();
                            }else {
                                horasImputadas = 0.0f; // Proyectos a 0.0f
                            }
                        }
                    } else {
                        // Si no es ni festivo ni futuro, usar las horas originales del proyecto
                        horasImputadas = imputacionActividadDTO.getImputaciones().get(i).getHoras().get(dia);
                    }
                } else {
                    // Si no hay calendario para este día, usar las horas del proyecto
                    horasImputadas = imputacionActividadDTO.getImputaciones().get(i).getHoras().get(dia);
                }
            }

            if (dia >= 0 && dia < listaImputaciones.size()) {
                imputacionesHorasRepository.actualizarHorasImputadas(listaImputaciones.get(dia).getIdImputacion(), horasImputadas,
                        new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());
            } else {
                throw new IntranetException("Índice fuera de rango: " + dia + " para listaImputaciones de tamaño: " + listaImputaciones.size());
            }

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
        setPeriodoImputacion(ID_ESTADO_VALIDADO, ldFechaInicioLargoPlazo, initialDayOfWeek, idCiaEmpleado,
                                    imputaciones, idEstadoPrimeraSemana, fechaInicioLargoPlazo);
        // FIN Primera semana

        List<ImputacionDTO> imputacionIntermediaDTOList = new ArrayList<>();
        // De la segunda a la penúltima semana:

        //Comprueba si ldFechaInicioLargoPlazo contiene el primer día del mes y establece un valor según dicha condición
        LocalDate startDate =
                (ldFechaInicioLargoPlazo.with(DayOfWeek.MONDAY)
                        .isEqual(ldFechaInicioLargoPlazo.withDayOfMonth(1).with(DayOfWeek.MONDAY)))
                        ? ldFechaInicioLargoPlazo.with(DayOfWeek.MONDAY).plusWeeks(1) // Empieza en la semana siguiente
                        : ldFechaInicioLargoPlazo.with(DayOfWeek.MONDAY); // Empieza en la semana actual

        LocalDate endDate = ldFechaFinLargoPlazo.with(DayOfWeek.MONDAY); // La última semana será procesada fuera del bucle

        // Bucle para semanas intermedias
        for (LocalDate date = startDate; date.isBefore(endDate); date = date.plusWeeks(1)) {

            List<ImputacionDTO> imputacionDTOList = new ArrayList<>();

            Date domingo = Date.valueOf(date.plusDays(6));
            Date viernes = Date.valueOf(date.plusDays(4));
            Date jueves = Date.valueOf(date.plusDays(3));
            Date miercoles = Date.valueOf(date.plusDays(2));
            Date martes = Date.valueOf(date.plusDays(1));
            Date lunes = Date.valueOf(date.plusDays(0));

            IaPeriodoImputaciones periodoImputacion = periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, lunes, domingo);

            Integer idPeriodoImputacion = (periodoImputacion != null) ? periodoImputacion.getIdPeriodoImputacion() : null;

            /********************************************************************************************************
             * Modificación: se pasa "fechaInicioLargoPlazo" en el cuarto parámetro, que corresponde a              *
             * "Date fechaInicioLargoPlazo". Se estaba pasando "fechaFinLargoPlazo", algo que provocaba que no se   *
             * guardasen en BBDD nada más que la primera y última semana del mes imputado.                          *
             ********************************************************************************************************/

            semanaIntermedia(idEstadoUltimaSemana, idCiaEmpleado, imputaciones, fechaInicioLargoPlazo/*fechaFinLargoPlazo*/,
                    lunes, martes, miercoles, jueves, viernes, domingo,
                    imputacionIntermediaDTOList, idPeriodoImputacion);

            ImputacionActividadDTO imputacionActividadDTO =
                    new ImputacionActividadDTO(idCiaEmpleado, Date.valueOf(date), Date.valueOf(date.plusDays(6)), ID_ESTADO_VALIDADO, imputacionDTOList);

            saveIASemanaLargoPlazo(imputacionActividadDTO, null, null);
        }
        // FIN De la segunda a la penúltima semana

        // Última semana:
        setPeriodoImputacion(ID_ESTADO_COMPLETADO, ldFechaFinLargoPlazo, finalDayOfWeek,
                                idCiaEmpleado, imputaciones, idEstadoUltimaSemana, fechaFinLargoPlazo);
        // FIN Última semana

        return true;
    }

    private void setPeriodoImputacion(int idEstado, LocalDate ldFechaLargoPlazo, int DayOfWeek, Integer idCiaEmpleado,
                                      List<ActividadLargoPlazoDTO> imputaciones, int idEstadoSemana, Date fechaLargoPlazo) throws IntranetException {
        Date lunes = Date.valueOf(ldFechaLargoPlazo.plusDays((long) 1 - DayOfWeek));
        Date martes = Date.valueOf(ldFechaLargoPlazo.plusDays((long) 2 - DayOfWeek));
        Date miercoles = Date.valueOf(ldFechaLargoPlazo.plusDays((long) 3 - DayOfWeek));
        Date jueves = Date.valueOf(ldFechaLargoPlazo.plusDays((long) 4 - DayOfWeek));
        Date viernes = Date.valueOf(ldFechaLargoPlazo.plusDays((long) 5 - DayOfWeek));
        Date sabado = Date.valueOf(ldFechaLargoPlazo.plusDays((long) 6 - DayOfWeek));
        Date domingo = Date.valueOf(ldFechaLargoPlazo.plusDays((long) 7 - DayOfWeek));

        // Obtener el primer y último día del mes
        LocalDate primerDiaMes = ldFechaLargoPlazo.withDayOfMonth(1); // Primer día del mes

        // Verificar si el primer o último día del mes está dentro de la semana
        boolean contienePrimerDiaMes = !primerDiaMes.isBefore(lunes.toLocalDate()) && !primerDiaMes.isAfter(domingo.toLocalDate());

        List<ImputacionDTO> imputacionDTOList = new ArrayList<>();

        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        Date lunesDate = Date.valueOf(formato.format(lunes));
        Date domingoDate = Date.valueOf(formato.format(domingo));

        IaPeriodoImputaciones periodoImputacion;
        periodoImputacion =
                periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, lunesDate, domingoDate);
        Integer idPeriodoImputacion = null;

        if (null != periodoImputacion) {
            idPeriodoImputacion = periodoImputacion.getIdPeriodoImputacion();
            List<IaImputacionesProyectos> proyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputacion(idPeriodoImputacion);

            if (!proyectos.isEmpty()) {
                imputaciones.forEach(imputacion ->
                        proyectos.forEach(proyecto -> {

                            Integer idImputacionProyecto = proyecto.getIdImputacionProyecto();

                            List<Float> horasProyecto = imputacionesHorasRepository.obtenerNumeroHorasImputadasPorImputacionProyectoAsc(idImputacionProyecto);
                            List<Integer> posHorasImputadas = new ArrayList<>();

                            Integer idProyecto = proyecto.getIdProyecto();
                            Integer idTipoActividad = proyecto.getIdTipoActividad();
                            // Si el proyecto-actividad de los ya imputados no coinciden con los de Largo Plazo, se añaden a primeraImputacionDTOList
                            if (!Objects.equals(idProyecto, imputacion.getIdProyecto()) || !Objects.equals(idTipoActividad, imputacion.getIdTipoActividad())) {

                                ImputacionDTO imputacionDTO = new ImputacionDTO(idProyecto,
                                        idTipoActividad, idEstado, idImputacionProyecto, horasProyecto, posHorasImputadas);
                                imputacionDTOList.add(imputacionDTO);
                            }
                        })
                );
            }
        }

        // Lógica para determinar si es primera o última semana
        if (idEstado == ID_ESTADO_VALIDADO && contienePrimerDiaMes) {
            primeraSemana(idEstadoSemana, idCiaEmpleado, imputaciones, fechaLargoPlazo, lunes, martes,
                    miercoles, jueves, viernes, sabado, domingo, imputacionDTOList, idPeriodoImputacion);
        } else if (idEstado == ID_ESTADO_COMPLETADO) {
            ultimaSemana(idEstadoSemana, idCiaEmpleado, imputaciones, fechaLargoPlazo, domingo, sabado,
                    viernes, jueves, miercoles, martes, lunes, imputacionDTOList, idPeriodoImputacion);
        }

    }

    private void semanaIntermedia(int idEstado, Integer idCiaEmpleado, List<ActividadLargoPlazoDTO> imputaciones, Date fechaInicioLargoPlazo,
                                  Date lunes, Date martes, Date miercoles, Date jueves, Date viernes, Date domingo,
                                  List<ImputacionDTO> primeraImputacionDTOList, Integer idPrimerPeriodoImputacion) throws IntranetException {

        List<ImputacionDTO> primeraImputacionDTOLista = new ArrayList<>();

        imputaciones.forEach(imputacion -> {

            List<Float> horasImpPrimerPeriodo = new ArrayList<>();
            List<Integer> posHorasImputadas = new ArrayList<>();

            Pair<Boolean, Float> primerLunes = setHorasDiaSemana(lunes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, lunes));
            Float horasPrimerLunes = primerLunes.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerLunes);

            Pair<Boolean, Float> primerMartes = setHorasDiaSemana(martes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, martes));
            Float horasPrimerMartes = primerMartes.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerMartes);

            Pair<Boolean, Float> primerMiercoles = setHorasDiaSemana(miercoles, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, miercoles));
            Float horasPrimerMiercoles = primerMiercoles.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerMiercoles);

            Pair<Boolean, Float> primerJueves = setHorasDiaSemana(jueves, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, jueves));
            Float horasPrimerJueves = primerJueves.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerJueves);

            Pair<Boolean, Float> primerViernes = setHorasDiaSemana(viernes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, viernes));
            Float horasPrimerViernes = primerViernes.getSecond();
            horasImpPrimerPeriodo.add(horasPrimerViernes);

            horasImpPrimerPeriodo.add(0.0f); // horas del primer sábado seteadas a 0
            horasImpPrimerPeriodo.add(0.0f); // horas del primer domingo seteadas a 0

            ImputacionDTO primeraImputacionDTO = new ImputacionDTO(imputacion.getIdProyecto(),
                    imputacion.getIdTipoActividad(), idEstado, null, horasImpPrimerPeriodo, posHorasImputadas);

            primeraImputacionDTOList.add(primeraImputacionDTO);

            /******************************************************************************************************************
             * Modificación: para evitar que se guarden varias veces las imputaciones, únicamente se coge la                  *
             * última añadida a la lista "primeraImputacionDTOList". Otra solución sería limpiar "primeraImputacionDTOLista"  *
             * antes de guardar, ya que se queda con la última imputación guardada y por eso empieza a guardar dos, tres...   *
             * veces cada imputación a partir de la segunda que se realice.                                                   *
             ******************************************************************************************************************/

            primeraImputacionDTOLista.add(primeraImputacionDTOList.get(primeraImputacionDTOList.size()-1));
        });

        ImputacionActividadDTO primeraImputacionActividadDTO =
                new ImputacionActividadDTO(idCiaEmpleado, lunes, domingo, idEstado, /*primeraImputacionDTOList*/primeraImputacionDTOLista);

        //La fechaFinLArgoPlazo va a null para que no la tenga en cuenta a la hora de insertar las horas
        saveIASemanaLargoPlazo(primeraImputacionActividadDTO, fechaInicioLargoPlazo, null);
    }


    private void primeraSemana(int idEstado, Integer idCiaEmpleado, List<ActividadLargoPlazoDTO> imputaciones, Date fechaInicioLargoPlazo,
                               Date iniLunes, Date iniMartes, Date iniMiercoles, Date iniJueves, Date iniViernes, Date iniSabado, Date iniDomingo,
                               List<ImputacionDTO> primeraImputacionDTOList, Integer idPrimerPeriodoImputacion) throws IntranetException {

        /*************************************************************************************************************************************
         * Modificación: se ha utilizado la clase "Calendar" para identificar a que día de la semana corresponde el día uno del mes, una     *
         * vez realizada la identificación del día uno del mes, se pasa al guardado de horas según el caso. Esta modificación se ha          *
         * realizado debido a que la primera semana del mes estaba siendo guardada en BBDD como una semana normal trabajada al completo      *
         * sin diferenciar que días debían tener cero horas y que días las horas trabajadas.                                                 *
         *************************************************************************************************************************************/

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(iniLunes);
        int monday = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.setTime(iniMartes);
        int tuesday = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.setTime(iniMiercoles);
        int wednesday = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.setTime(iniJueves);
        int thursday = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.setTime(iniViernes);
        int friday = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.setTime(iniSabado);
        int saturday = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.setTime(iniDomingo);
        int sunday = calendar.get(Calendar.DAY_OF_MONTH);

        imputaciones.forEach(imputacion -> {

            List<Float> horasImpPrimerPeriodo = new ArrayList<>();
            List<Integer> posHorasImputadas = new ArrayList<>();

            if((monday != 1)&&(saturday != 1)&&(sunday != 1)){ // ---> 1 - El día uno del mes es cualquier día entre martes y viernes, ambos inclusive.
                if(tuesday==1){
                    Float horasPrimerLunes = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerLunes);
                    Pair<Boolean, Float> primerMartes = setHorasDiaSemana(iniMartes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniMartes));
                    Float horasPrimerMartes = primerMartes.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerMartes);
                    Pair<Boolean, Float> primerMiercoles = setHorasDiaSemana(iniMiercoles, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniMiercoles));
                    Float horasPrimerMiercoles = primerMiercoles.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerMiercoles);
                    Pair<Boolean, Float> primerJueves = setHorasDiaSemana(iniJueves, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniJueves));
                    Float horasPrimerJueves = primerJueves.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerJueves);
                    Pair<Boolean, Float> primerViernes = setHorasDiaSemana(iniViernes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniViernes));
                    Float horasPrimerViernes = primerViernes.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerViernes);
                    horasImpPrimerPeriodo.add(0.0f); // Sabado
                    horasImpPrimerPeriodo.add(0.0f); // Domingo

                }else if(wednesday==1){
                    Float horasPrimerLunes = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerLunes);
                    Float horasPrimerMartes = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerMartes);
                    Pair<Boolean, Float> primerMiercoles = setHorasDiaSemana(iniMiercoles, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniMiercoles));
                    Float horasPrimerMiercoles = primerMiercoles.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerMiercoles);
                    Pair<Boolean, Float> primerJueves = setHorasDiaSemana(iniJueves, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniJueves));
                    Float horasPrimerJueves = primerJueves.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerJueves);
                    Pair<Boolean, Float> primerViernes = setHorasDiaSemana(iniViernes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniViernes));
                    Float horasPrimerViernes = primerViernes.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerViernes);
                    horasImpPrimerPeriodo.add(0.0f); // Sabado
                    horasImpPrimerPeriodo.add(0.0f); // Domingo

                }else if(thursday==1){
                    Float horasPrimerLunes = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerLunes);
                    Float horasPrimerMartes = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerMartes);
                    Float horasPrimerMiercoles = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerMiercoles);
                    Pair<Boolean, Float> primerJueves = setHorasDiaSemana(iniJueves, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniJueves));
                    Float horasPrimerJueves = primerJueves.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerJueves);
                    Pair<Boolean, Float> primerViernes = setHorasDiaSemana(iniViernes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniViernes));
                    Float horasPrimerViernes = primerViernes.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerViernes);
                    horasImpPrimerPeriodo.add(0.0f); // Sabado
                    horasImpPrimerPeriodo.add(0.0f); // Domingo

                }else if(friday==1){
                    Float horasPrimerLunes = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerLunes);
                    Float horasPrimerMartes = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerMartes);
                    Float horasPrimerMiercoles = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerMiercoles);
                    Float horasPrimerJueves = 0.0f;
                    horasImpPrimerPeriodo.add(horasPrimerJueves);
                    Pair<Boolean, Float> primerViernes = setHorasDiaSemana(iniViernes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniViernes));
                    Float horasPrimerViernes = primerViernes.getSecond();
                    horasImpPrimerPeriodo.add(horasPrimerViernes);
                    horasImpPrimerPeriodo.add(0.0f); // Sabado
                    horasImpPrimerPeriodo.add(0.0f); // Domingo
                }
            }
            else if(saturday == 1 || sunday == 1){ // ---> 2 - El día uno del mes es sábado o domingo.
                Float horasPrimerLunes = 0.0f;
                horasImpPrimerPeriodo.add(horasPrimerLunes);

                Float horasPrimerMartes = 0.0f;
                horasImpPrimerPeriodo.add(horasPrimerMartes);

                Float horasPrimerMiercoles = 0.0f;
                horasImpPrimerPeriodo.add(horasPrimerMiercoles);

                Float horasPrimerJueves = 0.0f;
                horasImpPrimerPeriodo.add(horasPrimerJueves);

                Float horasPrimerViernes = 0.0f;
                horasImpPrimerPeriodo.add(horasPrimerViernes);

                horasImpPrimerPeriodo.add(0.0f); // horas del primer sábado seteadas a 0
                horasImpPrimerPeriodo.add(0.0f); // horas del primer domingo seteadas a 0
            }
            else { // ---> 3 - El día uno del mes es lunes.
                Pair<Boolean, Float> primerLunes = setHorasDiaSemana(iniLunes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniLunes));
                Float horasPrimerLunes = primerLunes.getSecond();
                horasImpPrimerPeriodo.add(horasPrimerLunes);

                Pair<Boolean, Float> primerMartes = setHorasDiaSemana(iniMartes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniMartes));
                Float horasPrimerMartes = primerMartes.getSecond();
                horasImpPrimerPeriodo.add(horasPrimerMartes);

                Pair<Boolean, Float> primerMiercoles = setHorasDiaSemana(iniMiercoles, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniMiercoles));
                Float horasPrimerMiercoles = primerMiercoles.getSecond();
                horasImpPrimerPeriodo.add(horasPrimerMiercoles);

                Pair<Boolean, Float> primerJueves = setHorasDiaSemana(iniJueves, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniJueves));
                Float horasPrimerJueves = primerJueves.getSecond();
                horasImpPrimerPeriodo.add(horasPrimerJueves);

                Pair<Boolean, Float> primerViernes = setHorasDiaSemana(iniViernes, idPrimerPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idPrimerPeriodoImputacion, imputacion, iniViernes));
                Float horasPrimerViernes = primerViernes.getSecond();
                horasImpPrimerPeriodo.add(horasPrimerViernes);

                horasImpPrimerPeriodo.add(0.0f); // horas del primer sábado seteadas a 0
                horasImpPrimerPeriodo.add(0.0f); // horas del primer domingo seteadas a 0

            }
            ImputacionDTO primeraImputacionDTO = new ImputacionDTO(imputacion.getIdProyecto(),
                    imputacion.getIdTipoActividad(), idEstado, null, horasImpPrimerPeriodo, posHorasImputadas);

            primeraImputacionDTOList.add(primeraImputacionDTO);
        });

        ImputacionActividadDTO primeraImputacionActividadDTO =
                new ImputacionActividadDTO(idCiaEmpleado, iniLunes, iniDomingo, idEstado, primeraImputacionDTOList);

        saveIASemanaLargoPlazo(primeraImputacionActividadDTO, fechaInicioLargoPlazo, null);
    }

    private void ultimaSemana(int idEstado, Integer idCiaEmpleado, List<ActividadLargoPlazoDTO> imputaciones, Date fechaFinLargoPlazo,
                              Date ultDomingo, Date ultSabado, Date ultViernes, Date ultJueves, Date ultMiercoles, Date ultMartes,
                              Date ultLunes, List<ImputacionDTO> ultimaImputacionDTOList, Integer idUltimoPeriodoImputacion) throws IntranetException {

        imputaciones.forEach(imputacion -> {
            List<Float> horasImpUltimoPeriodo = new ArrayList<>();
            List<Integer> posHorasImputadas = new ArrayList<>();

            Pair<Boolean, Float> ultimoLunes = setHorasDiaSemana(ultLunes, idUltimoPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idUltimoPeriodoImputacion, imputacion, ultLunes));
            Float horasUltimoLunes = ultimoLunes.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoLunes);

            Pair<Boolean, Float> ultimoMartes = setHorasDiaSemana(ultMartes, idUltimoPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idUltimoPeriodoImputacion, imputacion, ultMartes));
            Float horasUltimoMartes = ultimoMartes.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoMartes);

            Pair<Boolean, Float> ultimoMiercoles = setHorasDiaSemana(ultMiercoles, idUltimoPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idUltimoPeriodoImputacion, imputacion, ultMiercoles));
            Float horasUltimoMiercoles = ultimoMiercoles.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoMiercoles);

            Pair<Boolean, Float> ultimoJueves = setHorasDiaSemana(ultJueves, idUltimoPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idUltimoPeriodoImputacion, imputacion, ultJueves));
            Float horasUltimoJueves = ultimoJueves.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoJueves);

            Pair<Boolean, Float> ultimoViernes = setHorasDiaSemana(ultViernes, idUltimoPeriodoImputacion, imputacion, sobreescribirHoras(idCiaEmpleado, idUltimoPeriodoImputacion, imputacion, ultViernes));
            Float horasUltimoViernes = ultimoViernes.getSecond();
            horasImpUltimoPeriodo.add(horasUltimoViernes);

            horasImpUltimoPeriodo.add(0.0f); // horas del primer sábado seteadas a 0
            horasImpUltimoPeriodo.add(0.0f); // horas del primer domingo seteadas a 0


            ImputacionDTO ultimaImputacionDTO = new ImputacionDTO(imputacion.getIdProyecto(),
                    imputacion.getIdTipoActividad(), idEstado, null, horasImpUltimoPeriodo, posHorasImputadas);

            ultimaImputacionDTOList.add(ultimaImputacionDTO);
        });

        ImputacionActividadDTO ultimaImputacionActividadDTO =
                new ImputacionActividadDTO(idCiaEmpleado, ultLunes, ultDomingo, idEstado, ultimaImputacionDTOList);

        saveIASemanaLargoPlazo(ultimaImputacionActividadDTO, null, fechaFinLargoPlazo);
    }

    private boolean sobreescribirHoras(Integer idCiaEmpleado, Integer idPeriodoImputacion, ActividadLargoPlazoDTO imputacion, Date dia) {

        //Si existe el periodo se comprueba si se puede sobreescribir
        if (null != idPeriodoImputacion) {
            Integer idImputacionProyecto = imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(idPeriodoImputacion,
                    imputacion.getIdProyecto(), imputacion.getIdTipoActividad());

            //Si existe la imputación al proyecto se comprueba si se puede sobreescibir
            if (null != idImputacionProyecto) {
                Float horasImp = imputacionesHorasRepository.obtenerTotalHorasImputadasPorImputacionProyectoFechaImputacion(dia, idImputacionProyecto);
                Integer idCiaEmpleadoQueHaImputado = imputacionesHorasRepository.obtenerEmpleadoQueHaImputado(dia, idImputacionProyecto);

                //El empleado que ha imputado es el mismo propietario de la ia, pero ha imputado x horas distintas de 0 -> No se puede sobreescribir
                if (idCiaEmpleadoQueHaImputado != null && (idCiaEmpleadoQueHaImputado.equals(idCiaEmpleado) && (horasImp != 0.0f))) {
                    return false;
                }
            }
        }
        return true;
    }

    private Pair<Boolean, Float> setHorasDiaSemana(Date dia, Integer idPeriodoImputacion, ActividadLargoPlazoDTO imputacion, boolean sobreescribir) {

        Float horas = 0.0f;

        if (sobreescribir) {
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
                if (periodoImputacion.getEmpleado() != null) {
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

        /************************************************************************************************
         * Modificación: se ha añadido una limitación para que no muestre un mes más del solicitado     *
         * en el desplegable (línea 1766 a línea 1769).                                                 *
         ************************************************************************************************/

        LocalDate mes = fechaInicio.toLocalDate();
        LocalDate mesSiguiente;
        LocalDate ffin = fechaFin.toLocalDate();

        List<LocalDate> mesesConsultar = new ArrayList<>();
        mesesConsultar.add(mes);

        for (int i = calculateMonthsDifference(fechaInicio, fechaFin); i > 0; i--) {

            mesSiguiente = mes.plusMonths(1);
            mes = mesSiguiente;

            if(!mesSiguiente.equals(ffin))
            {
                mesesConsultar.add(mesSiguiente);
            }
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

        /***********************************************************************************
         * Modificación: se ha añadido el primer caso, ya que no existía la casuística     *
         * de seleccionar empleado/s, manager/s y proyecto, y también                      *
         * el segundo caso, que corresponde a seleccionar empleado/s y manager/s.          *
         * También se han creado las nuevas consultas.                                     *
         ***********************************************************************************/

        if(!idManagerList.isEmpty() && !idEmpleadoList.isEmpty() && !idProyectoList.isEmpty()){
            ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdsManagerIdsEmployeeIdsProyects(idManagerList, idEmpleadoList,
                    fechaInicio, fechaFin, idProyectoList);
        } else if(!idManagerList.isEmpty() && !idEmpleadoList.isEmpty()){
            ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdsManagerIdsEmployee(idManagerList, idEmpleadoList,
                    fechaInicio, fechaFin);
        } else if (!idManagerList.isEmpty()) {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdsManager(idManagerList, fechaInicio, fechaFin);
        } else if (!idRTList.isEmpty()) {
            ias = imputacionesProyectosRepository.getIAsByIdsRT(idRTList, fechaInicio, fechaFin);
        } else if (!idUnidadEjecucionList.isEmpty()) {
            ias = imputacionesProyectosRepository.getIAsByExecutionUnit(idUnidadEjecucionList, fechaInicio, fechaFin);
        } else if (idEmpleadoList.isEmpty() && idProyectoList.isEmpty()) {
            idEmpleadoList = empleadosRepository.getAllIdCiaEmpleadoActive();
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
        } else if (!idProyectoList.isEmpty() && idEmpleadoList.isEmpty()) {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProjectAdmin(fechaInicio, fechaFin, idProyectoList);
        } else if (!idEmpleadoList.isEmpty() && !idProyectoList.isEmpty()) {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProject(idEmpleadoList, fechaInicio, fechaFin, idProyectoList);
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

            horasImp = imputacionesHorasRepository.obtenerHorasImputadas(fechaInicio, fechaFin, imp.getIdImputacionProyecto());
            fechaImputacion = imputacionesHorasRepository.obtenerFechasIaImputacionesHoras
                                                                (fechaInicio, fechaFin, imp.getIdImputacionProyecto());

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
            log.info("Estoy en metodo getMap antes de llegar al if y el valor de imp.getProyecto().getIdUnidadEjecucion() es " + imp.getProyecto().getIdUnidadEjecucion());
            String nombreUE;
            if (imp.getProyecto().getIdUnidadEjecucion() == null) {
                log.info("Estoy en metodo getMap dentro del if ");
                nombreUE = NOMBRE_UE;
            }
            else {
                log.info("Estoy en metodo getMap dentro del else y");
                nombreUE = imp.getProyecto().getUnidadEjecucion().getNombre();
            }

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
    public List<EstadoValidacionManagerDTO> getValidationsManagers(Date fechaInicio, Date fechaFin, List<Integer> idsManagers) throws IntranetException {


        Set<EmManager> managersList = periodoImputacionesRepository.getManagersStatusValidations(fechaInicio, fechaFin, idsManagers);
        List<EstadoValidacionManagerDTO> listaManager = new ArrayList<>();
        //creamos el manager
        for (EmManager manager : managersList) {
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
     * @param periodo  periodo a comprobar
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
     * Exportación excel de los estados de las validaciones de RT y managers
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

    @Override
    public void checkAndNotifyMissingIAs(List<EmEmpleados> empleados, Date fechaInicio, Date fechaFin) {

        final long t0 = System.currentTimeMillis();

        log.info("[IAS][CRON] START checkAndNotifyMissingIAs empleados.size={} fechaInicio={} fechaFin={}",
                (empleados == null ? "null" : empleados.size()),
                (fechaInicio == null ? "null" : fechaInicio),
                (fechaFin == null ? "null" : fechaFin));

        if (empleados == null || empleados.isEmpty()) {
            log.warn("[IAS][CRON] END early: lista empleados vacía o null");
            return;
        }
        if (fechaInicio == null || fechaFin == null) {
            log.error("[IAS][CRON] END early: fechaInicio/fechaFin null -> fechaInicio={} fechaFin={}", fechaInicio, fechaFin);
            return;
        }

        final LocalDate rangoIni = new java.sql.Date(fechaInicio.getTime()).toLocalDate();
        final LocalDate rangoFin = new java.sql.Date(fechaFin.getTime()).toLocalDate();

        int processed = 0;
        int skippedNoCalendars = 0;
        int notified = 0;
        int errors = 0;

        for (EmEmpleados empleado : empleados) {
            processed++;

            Integer idCiaEmpleado = null;
            long tEmp = System.currentTimeMillis();

            try {
                if (empleado == null) {
                    log.warn("[IAS][CRON] empleado null en la lista (index desconocido). Se omite.");
                    continue;
                }

                idCiaEmpleado = empleado.getIdCiaEmpleado();
                log.debug("[IAS][CRON][EMP:{}] START rango={}..{} horasSemanales={} idManager={} email={}",
                        idCiaEmpleado,
                        fechaInicio, fechaFin,
                        empleado.getHorasSemanales(),
                        empleado.getIdCiaManager(),
                        empleado.getEmail());

                // 1) Eventos especiales de calendario en el rango
                log.debug("[IAS][CRON][EMP:{}] (1) getCalendarsByEmployeeAndDates -> calling...", idCiaEmpleado);
                List<CaCalendarios> calendarios = calendarioService.getCalendarsByEmployeeAndDates(
                        idCiaEmpleado, fechaInicio, fechaFin
                );
                log.debug("[IAS][CRON][EMP:{}] (1) getCalendarsByEmployeeAndDates -> returned size={}",
                        idCiaEmpleado, (calendarios == null ? "null" : calendarios.size()));

                Map<LocalDate, CaCalendarios> eventoPorDia = new HashMap<>();
                if (calendarios != null && !calendarios.isEmpty()) {
                    for (CaCalendarios c : calendarios) {
                        if (c == null || c.getFechaCalendario() == null) {
                            continue;
                        }
                        eventoPorDia.put(c.getFechaCalendario().toLocalDate(), c);
                    }
                } else {
                    skippedNoCalendars++;
                }

                // 2) Horas diarias estándar del empleado
                float horasDiariasEmpleado = 0f;
                if (empleado.getHorasSemanales() != null) {
                    horasDiariasEmpleado = empleado.getHorasSemanales().floatValue() / 5f;
                }
                log.debug("[IAS][CRON][EMP:{}] (2) horasDiariasEmpleado={}", idCiaEmpleado, horasDiariasEmpleado);

                // 3) Horas imputadas por día en el rango
                log.debug("[IAS][CRON][EMP:{}] (3) sumHorasEmpleadoGroupByFecha -> calling...", idCiaEmpleado);
                Map<LocalDate, Float> imputadoPorDia = new HashMap<>();
                List<Object[]> rows = imputacionesHorasRepository.sumHorasEmpleadoGroupByFecha(
                        idCiaEmpleado, fechaInicio, fechaFin
                );
                log.debug("[IAS][CRON][EMP:{}] (3) sumHorasEmpleadoGroupByFecha -> rows.size={}",
                        idCiaEmpleado, (rows == null ? "null" : rows.size()));

                if (rows != null) {
                    int i = 0;
                    for (Object[] r : rows) {
                        i++;

                        if (r == null || r.length < 2) {
                            log.warn("[IAS][CRON][EMP:{}] (3) row inválida (null o length<2) en idx={} -> {}",
                                    idCiaEmpleado, i, r);
                            continue;
                        }

                        Object fObj = r[0];
                        Object v = r[1];

                        if (fObj == null) {
                            log.warn("[IAS][CRON][EMP:{}] (3) row con fecha null en idx={} -> v={}",
                                    idCiaEmpleado, i, v);
                            continue;
                        }

                        java.sql.Date d;
                        try {
                            d = (java.sql.Date) fObj;
                        } catch (ClassCastException cce) {
                            log.error("[IAS][CRON][EMP:{}] (3) NO se pudo castear r[0] a java.sql.Date. class={} value={}",
                                    idCiaEmpleado, fObj.getClass().getName(), fObj, cce);
                            throw cce;
                        }

                        float total;
                        try {
                            if (v == null) {
                                total = 0f;
                            } else if (v instanceof BigDecimal) {
                                total = ((BigDecimal) v).floatValue();
                            } else if (v instanceof Double) {
                                total = ((Double) v).floatValue();
                            } else if (v instanceof Float) {
                                total = (Float) v;
                            } else if (v instanceof Number) {
                                total = ((Number) v).floatValue();
                            } else {
                                total = Float.parseFloat(v.toString());
                            }
                        } catch (Exception parseEx) {
                            log.error("[IAS][CRON][EMP:{}] (3) Error convirtiendo horas. class={} value={}",
                                    idCiaEmpleado, (v == null ? "null" : v.getClass().getName()), v, parseEx);
                            throw parseEx;
                        }

                        imputadoPorDia.put(d.toLocalDate(), total);
                        log.trace("[IAS][CRON][EMP:{}] (3) imputadoPorDia put {} -> {}",
                                idCiaEmpleado, d.toLocalDate(), total);
                    }
                }

                log.debug("[IAS][CRON][EMP:{}] (3) imputadoPorDia.size={}", idCiaEmpleado, imputadoPorDia.size());

                // 4) Acumulación semanal de horas esperadas e imputadas
                Map<LocalDate, Float> esperadoPorSemana = new LinkedHashMap<>();
                Map<LocalDate, Float> imputadoPorSemana = new LinkedHashMap<>();

                int laborablesCount = 0;
                int noLaborablesCount = 0;

                LocalDate inicioReal = rangoIni.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate dia = inicioReal;
                while (!dia.isAfter(rangoFin)) {

                    boolean weekend = (dia.getDayOfWeek().getValue() == 6 || dia.getDayOfWeek().getValue() == 7);
                    if (weekend) {
                        noLaborablesCount++;
                        log.trace("[IAS][CRON][EMP:{}] (4) Skip weekend: fecha={}", idCiaEmpleado, dia);
                        dia = dia.plusDays(1);
                        continue;
                    }

                    CaCalendarios evento = eventoPorDia.get(dia);

                    // Si es día especial por tipoDia (festivo, future, etc) => NO laborable
                    Integer tipoDia = (evento != null ? evento.getIdTipoDia() : null);
                    if (tipoDia != null) {
                        noLaborablesCount++;
                        log.trace("[IAS][CRON][EMP:{}] (4) Skip dia especial: fecha={} tipoDia={}", idCiaEmpleado, dia, tipoDia);
                        dia = dia.plusDays(1);
                        continue;
                    }

                    laborablesCount++;

                    float horasTipoJornada = 0f;
                    if (evento != null && evento.getTipoJornada() != null && evento.getTipoJornada().getHoras() != null) {
                        try {
                            horasTipoJornada = Float.parseFloat(evento.getTipoJornada().getHoras().toString());
                        } catch (Exception ex) {
                            log.error("[IAS][CRON][EMP:{}] (4) Error parseando horasTipoJornada. fecha={} horasObj={}",
                                    idCiaEmpleado, dia, evento.getTipoJornada().getHoras(), ex);
                            throw ex;
                        }
                    } else {
                        log.trace("[IAS][CRON][EMP:{}] (4) sin tipoJornada/horas para fecha={} (evento={})",
                                idCiaEmpleado, dia, (evento == null ? "null" : "present"));
                    }

                    float esperado;
                    if (horasTipoJornada > 0f) {
                        esperado = (horasDiariasEmpleado > 0f)
                                ? Math.min(horasDiariasEmpleado, horasTipoJornada)
                                : horasTipoJornada;
                    } else {
                        esperado = horasDiariasEmpleado;
                    }

                    float imputado = imputadoPorDia.getOrDefault(dia, 0f);

                    log.trace("[IAS][CRON][EMP:{}] (4) fecha={} tipoDia={} horasDiariasEmp={} horasTipoJornada={} esperado={} imputado={}",
                            idCiaEmpleado, dia, tipoDia, horasDiariasEmpleado, horasTipoJornada, esperado, imputado);

                    // Acumulación por semana (lunes-domingo)
                    if (esperado > 0f) {
                        LocalDate inicioSemana = dia.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));

                        esperadoPorSemana.merge(inicioSemana, esperado, Float::sum);
                        imputadoPorSemana.merge(inicioSemana, imputado, Float::sum);

                        log.trace("[IAS][CRON][EMP:{}] (4) acumulación semana={} esperadoSemana={} imputadoSemana={}",
                                idCiaEmpleado,
                                inicioSemana,
                                esperadoPorSemana.get(inicioSemana),
                                imputadoPorSemana.get(inicioSemana));
                    }

                    dia = dia.plusDays(1);
                }

                // 5) Detectar semanas incompletas
                List<IaSemanaIncompletaDTO> semanasIncompletas = new ArrayList<>();

                for (Map.Entry<LocalDate, Float> entry : esperadoPorSemana.entrySet()) {
                    LocalDate inicioSemanaNatural = entry.getKey();
                    LocalDate finSemanaNatural = inicioSemanaNatural.plusDays(6);

                    LocalDate inicioSemanaMostrada = inicioSemanaNatural.isBefore(rangoIni)
                            ? rangoIni
                            : inicioSemanaNatural;

                    LocalDate finSemanaMostrada = finSemanaNatural.isAfter(rangoFin)
                            ? rangoFin
                            : finSemanaNatural;

                    float esperadoSemana = entry.getValue();
                    float imputadoSemana = imputadoPorSemana.getOrDefault(inicioSemanaNatural, 0f);

                    if (imputadoSemana + 0.01f < esperadoSemana) {
                        IaSemanaIncompletaDTO dto = new IaSemanaIncompletaDTO();
                        dto.setFechaInicioSemana(inicioSemanaMostrada);
                        dto.setFechaFinSemana(finSemanaMostrada);
                        dto.setHorasEsperadas(esperadoSemana);
                        dto.setHorasImputadas(imputadoSemana);
                        dto.setHorasFaltantes(esperadoSemana - imputadoSemana);
                        semanasIncompletas.add(dto);

                        log.debug("[IAS][CRON][EMP:{}] (5) SEMANA INCOMPLETA detectada semanaNatural={}..{} semanaMostrada={}..{} falta={} (esperado={} imputado={})",
                                idCiaEmpleado,
                                inicioSemanaNatural,
                                finSemanaNatural,
                                inicioSemanaMostrada,
                                finSemanaMostrada,
                                (esperadoSemana - imputadoSemana),
                                esperadoSemana,
                                imputadoSemana);
                    }
                }

                log.info("[IAS][CRON][EMP:{}] Resumen: eventosEspecialesEnBBDD={} laborables={} noLaborables={} semanasIncompletas={}",
                        idCiaEmpleado, eventoPorDia.size(), laborablesCount, noLaborablesCount, semanasIncompletas.size());

                // 6) Si hay semanas incompletas, enviar correo a empleado con CC al manager
                if (!semanasIncompletas.isEmpty()) {
                    EmEmpleados manager = null;

                    if (empleado.getIdCiaManager() != null) {
                        log.debug("[IAS][CRON][EMP:{}] (6) Buscando manager id={}", idCiaEmpleado, empleado.getIdCiaManager());
                        manager = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaManager()).orElse(null);
                    } else {
                        log.debug("[IAS][CRON][EMP:{}] (6) empleado sin manager", idCiaEmpleado);
                    }

                    log.info("[IAS][CRON][EMP:{}] (6) Enviando email. to={} cc(manager)={} semanasIncompletas.size={} rango={}..{}",
                            idCiaEmpleado,
                            empleado.getEmail(),
                            (manager == null ? "null" : manager.getEmail()),
                            semanasIncompletas.size(),
                            fechaInicio, fechaFin);

                    emailService.cronAvisoImputacionesMesAnteriorPendientes(
                            IasConstants.CRON_AVISO_IMPUTACION_FIN_MES,
                            empleado,
                            manager,
                            fechaInicio.toString(),
                            fechaFin.toString(),
                            semanasIncompletas
                    );

                    notified++;
                    log.info("[IAS][CRON][EMP:{}] (6) Email enviado OK", idCiaEmpleado);
                } else {
                    log.debug("[IAS][CRON][EMP:{}] END sin semanas incompletas (no email). elapsed={}ms",
                            idCiaEmpleado, (System.currentTimeMillis() - tEmp));
                }

            } catch (MessagingException e) {
                errors++;
                log.error("[IAS][CRON][EMP:{}] ERROR MessagingException enviando correo: {}",
                        idCiaEmpleado, e.getMessage(), e);
            } catch (Exception e) {
                errors++;
                log.error("[IAS][CRON][EMP:{}] ERROR Exception en check empleado. fechaInicio={} fechaFin={} msg={}",
                        idCiaEmpleado, fechaInicio, fechaFin, e.getMessage(), e);
            } finally {
                log.debug("[IAS][CRON][EMP:{}] FINALLY elapsed={}ms",
                        idCiaEmpleado, (System.currentTimeMillis() - tEmp));
            }
        }

        log.info("[IAS][CRON] END checkAndNotifyMissingIAs processed={} skippedNoCalendars={} notified={} errors={} elapsed={}ms",
                processed, skippedNoCalendars, notified, errors, (System.currentTimeMillis() - t0));
    }
}
