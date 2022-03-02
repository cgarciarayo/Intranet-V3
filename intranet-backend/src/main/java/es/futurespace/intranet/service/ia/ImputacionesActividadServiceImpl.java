package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.*;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.iaMigracion.EmImputacionesHoras;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.iaMigracion.EmPeriodoImputaciones;
import es.futurespace.intranet.entity.iaMigracion.EmProyectosImputados;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.*;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.TiposActividadRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.ProyectoServiceImpl;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import javafx.util.Pair;
import org.apache.commons.lang3.time.StopWatch;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.tomcat.jni.Local;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.io.*;
import java.math.BigInteger;
import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

import static es.futurespace.intranet.exception.ErroresEnum.UNAUTHORIZED_ROL;
import static es.futurespace.intranet.utils.Constants.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
public class ImputacionesActividadServiceImpl implements ImputacionesActividadService {

    private static final Logger log = LogManager.getLogger(ImputacionesActividadServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private static final String LUNES = "MONDAY";
    private static final String MARTES = "TUESDAY";
    private static final String MIERCOLES = "WEDNESDAY";
    private static final String JUEVES = "THURSDAY";
    private static final String VIERNES = "FRIDAY";
    private static final String SABADO = "SATURDAY";
    private static final String DOMINGO = "SUNDAY";

    private static final Integer OBTENER_EMPLEADOS = 1;
    private static final Integer OBTENER_IDS_CIA = 2;

    private static final Integer FUTURE_SPACE_ID_CIA = 0;




    private int mesesDiferencia = 0;
    private List <LocalDate> mesesConsultar = new ArrayList<>();
    private List <String> semanasConsultar = new ArrayList<>();
    List<ImputacionesSemanalesDTO> imputacionesSemanales = new ArrayList<>();
    List<ImputacionesMesDTO> imputacionesMes = new ArrayList<>();
    List<EmEmpleados> empleadosConImputacion;
    List<Integer> idsCiaEmpleadosConImputacion;
    int idSemana = 0;
    int idMes = 0;
    int idSemanaMes = 0;
    String nombreMes;

    private final EntityManager entityManager;

    private final PeriodoImputacionesRepository periodoImputacionesRepository;
    private final ImputacionesProyectosRepository imputacionesProyectosRepository;
    private final IaImputacionesHorasRepository imputacionesHorasRepository;
    private final EmpleadosRepository empleadosRepository;
    private final ProyectoRepository proyectosRepository;
    private final CalendarioRepository calendarioRepository;
    private final ProyectoServiceImpl proyectoService;
    private final Environment env;

    @Autowired
    public ImputacionesActividadServiceImpl(EntityManager entityManager,
                                            PeriodoImputacionesRepository periodoImputacionesRepository,
                                            ImputacionesProyectosRepository imputacionesProyectosRepository,
                                            IaImputacionesHorasRepository imputacionesHorasRepository,
                                            EmpleadosRepository empleadosRepository,
                                            ProyectoRepository proyectosRepository,
                                            CalendarioRepository calendarioRepository,
                                            ProyectoServiceImpl proyectoService,
                                            Environment env) {
        this.entityManager = entityManager;
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.empleadosRepository = empleadosRepository;
        this.proyectosRepository = proyectosRepository;
        this.calendarioRepository = calendarioRepository;
        this.proyectoService = proyectoService;
        this.env=env;
    }


    public List<InformesProductividadDTO> getProductivityReportOnDateRange(Date fechaInicio, Date fechaFin,
                                                                           List<Integer> idsCiaEmpleados,
                                                                           List<Integer> idsProyectos,
                                                                           List<Integer> idsUnidadesEjecucion,
                                                                           boolean conActividad,
                                                                           List<Integer> idsTiposActividad){

        try {
            // Inicializar variables
            List<InformesProductividadDTO> informes = new ArrayList<>();
            InformesProductividadDTO informe = new InformesProductividadDTO();
            List<ImputacionesMesDTO> imputacionesMes = new ArrayList<>();
            ImputacionesMesDTO imputacionMes = new ImputacionesMesDTO();
            List<ImputacionesSemanalesDTO> imputacionesSemanalesEmpleado = new ArrayList<>();
            Map<Integer, ImputacionesSemanalesDTO> imputacionesSemanalesEmpleadoMap = new HashMap<>();
            ImputacionesSemanalesDTO imputacionesSemanalesDTO = new ImputacionesSemanalesDTO();
            ImputacionesSemanalesDTO imputacionesSemanalesDTOAux;
            List<LocalDate> meses;
            List<String> semanas;
            Integer idSemana;
            List<Integer> periodosImputacion;
            IaPeriodoImputaciones periodoImputacion;
            List<IaImputacionesProyectos> imputacionesProyecto;
            List<ImputacionesEstadoYTotalDTO> imputacionesEstadoYTotalDTO;
            float horas;
            PrProyectos proyecto;

            // Obtener empleados para los que se va a buscar la productividad
            List<Integer> idEmpleados = periodoImputacionesRepository.getEmpleadosWhoImputedOnDateRanged(idsCiaEmpleados, fechaInicio, fechaFin);
            List<EmEmpleados> empleados = empleadosRepository.getAllActiveEmployeesByIdCia(idEmpleados);
            List<IaPeriodoImputaciones> periodoImputaciones =
                    periodoImputacionesRepository.getImputationsOnDateRangeByIdsCiaEmpleado(idEmpleados, fechaInicio, fechaFin);
            // Para cada empleado se construye el DTO y se añade a la lista
            for (EmEmpleados empleado : empleados) {
                informe.setEmpleado(empleado);

                periodosImputacion = periodoImputacionesRepository.getImputationsOnDateRangeByIdCiaEmpleado(empleado.getIdCiaEmpleado(), fechaInicio, fechaFin);

                if (idsProyectos.isEmpty()) {
                    imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByIdsPeriodoImputaciones(periodosImputacion);
                } else {
                    imputacionesProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodosImputacionesAndProjects(periodosImputacion, idsProyectos);
                }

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
                    if (imputacionProyecto.getProyecto().getCliente() == null) {
                        imputacionesSemanalesDTO.setCliente(null);
                    } else {
                        imputacionesSemanalesDTO.setCliente(imputacionProyecto.getProyecto().getCliente().getNombre());
                    }
                    imputacionesSemanalesDTO.setActividad(imputacionProyecto.getTipoActividad().getNombre());

                    imputacionesMes = new ArrayList<>();
                    // Calcula cuántos meses hay de diferencia entres las fechas de la consulta
                    meses = calcularMesesConsultar(fechaInicio, fechaFin);
                    periodoImputacion = periodoImputaciones.stream().filter(periodo -> periodo.getIdPeriodoImputacion().equals(imputacionProyecto.getIdPeriodoImputacion())).findFirst().orElse(null);
                    int nMes = 0;
                    for (LocalDate mes : meses) {
                        imputacionMes.setMonth(mes.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "ES")));
                        imputacionMes.setYear(mes.getYear());

                        semanas = calculateMonthWorkWeeks(Date.valueOf(mes));
                        log.info(semanas);
                        imputacionesEstadoYTotalDTO = new ArrayList<>(semanas.size());
                        for (int i = 0;i<semanas.size();i++) {
                            imputacionesEstadoYTotalDTO.add(i, null);
                        }
                        for (int i = 0; i < semanas.size(); i++) {
                            String[] fechas = semanas.get(i).split("/");
                            Date fechaInicioSemana = Date.valueOf(fechas[0]);
                            if (mes.getMonth().getValue() == periodoImputacion.getFechaInicio().getMonth() + 1 &&
                                    (fechaInicioSemana.equals(periodoImputacion.getFechaInicio()))) {
                                horas = imputacionesHorasRepository.getTotalHoursByImputacionProyecto(imputacionProyecto.getIdImputacionProyecto());
                                imputacionesEstadoYTotalDTO.set(i, new ImputacionesEstadoYTotalDTO(periodoImputacion.getEstadoImputacion().getNombre(), horas));
                            } else if (imputacionesSemanalesEmpleado.stream().filter(imputacion -> imputacion.getIdProyecto().equals(imputacionProyecto.getIdProyecto()) &&
                                    imputacion.getActividad().equals(imputacionProyecto.getTipoActividad().getNombre())).findFirst().orElse(null) != null) {
                                imputacionesEstadoYTotalDTO.set(i,
                                        new ImputacionesEstadoYTotalDTO(periodoImputacion.getEstadoImputacion().getNombre(),
                                                imputacionesSemanalesEmpleado.get(imputacionesSemanalesEmpleado.size() - 1).getimputacionesMes().get(nMes).getImputaciones().get(i).getTotalHoras()));
                            } else {
                                imputacionesEstadoYTotalDTO.set(i, new ImputacionesEstadoYTotalDTO());
                            }
                        }
                        imputacionMes.setImputaciones(imputacionesEstadoYTotalDTO);
                        imputacionesMes.add(imputacionMes);
                        imputacionMes = new ImputacionesMesDTO();
                        nMes++;
                    }
                    imputacionesSemanalesDTO.setimputacionesMes(imputacionesMes);
                    imputacionesSemanalesEmpleado.add(imputacionesSemanalesDTO);
                    imputacionesSemanalesDTO = new ImputacionesSemanalesDTO();
                }
                informe.setImputacionesSemanales(imputacionesSemanalesEmpleado);
                informes.add(informe);
                informe = new InformesProductividadDTO();
            }
            return informes;
        }
        catch (Exception e) {
            log.error(e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<List<IaImputacionesHoras>> getIAPorSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado) {
        try {
            IaPeriodoImputaciones periodoImputaciones =
                    periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin);
            if (null == periodoImputaciones) {
                return new ArrayList<>();
            }
            List<IaImputacionesProyectos> imputacionesProyectos =
                    imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(periodoImputaciones.getIdPeriodoImputacion());
            List<List<IaImputacionesHoras>> imputacionesDias = new ArrayList<>();
            for (IaImputacionesProyectos imputacionProyecto:imputacionesProyectos) {
                imputacionesDias.add(imputacionesHorasRepository.getImputedHoursByImputacionProyecto(imputacionProyecto.getIdImputacionProyecto()));
            }
            return imputacionesDias;
        } catch(Exception e) {
            log.error(e.toString() + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

/*    @Override
    public List<List<IaImputacionesDia>> getIAPorSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado) {
        try {
            List<IaPeriodoImputaciones> periodoImputaciones =
                    periodoImputacionesRepository.getImputedProjectsIdsOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin);
            List<IaImputacionesProyectos> imputacionesProyectos =
                    imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(periodoImputaciones.get(0).getIdPeriodoImputacion());
            List<List<IaImputacionesDia>> imputacionesDias = new ArrayList<>();
            for (IaImputacionesProyectos imputacionProyecto:imputacionesProyectos) {
                //PrProyectos proyecto = proyectosRepository.getProyectoById(imputacionProyecto.getIdProyecto());
                imputacionesDias.add(imputacionesDiaRepository.getImputedHoursByImputacionProyecto(imputacionProyecto.getIdImputacionProyecto()));
            }
            return imputacionesDias;
        } catch(Exception e) {
            log.error(e.toString() + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }*/

    public List<List<IaImputacionesHoras>> getIARechazada(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin) {
        try {
            log.info(fechaInicio);
            log.info(fechaFin);
            IaPeriodoImputaciones periodoImputaciones =
                    periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin);
            List<IaImputacionesProyectos> imputacionesProyectos =
                    imputacionesProyectosRepository.getRejectedIAs(periodoImputaciones.getIdPeriodoImputacion());
            if (imputacionesProyectos.isEmpty()) {
                return new ArrayList<>();
            }
            imputacionesProyectos = imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(periodoImputaciones.getIdPeriodoImputacion());
            List<List<IaImputacionesHoras>> imputacionesDias = new ArrayList<>();
            for (IaImputacionesProyectos imputacionProyecto:imputacionesProyectos) {
                imputacionesDias.add(imputacionesHorasRepository.getImputedHoursByImputacionProyecto(imputacionProyecto.getIdImputacionProyecto()));
            }
            return imputacionesDias;
        } catch(Exception e) {
            log.error(e);
            throw e;
        }
    }

/*    public List<List<IaImputacionesDia>> getIARechazada(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin) {
        try {
            log.info(fechaInicio);
            log.info(fechaFin);
            List<IaPeriodoImputaciones> periodoImputaciones =
                    periodoImputacionesRepository.getImputedProjectsIdsOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin);
            List<IaImputacionesProyectos> imputacionesProyectos =
                    imputacionesProyectosRepository.getRejectedIAs(periodoImputaciones.get(0).getIdPeriodoImputacion());
            if (imputacionesProyectos.isEmpty()) {
                return new ArrayList<>();
            }
            imputacionesProyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(periodoImputaciones.get(0).getIdPeriodoImputacion());
            List<List<IaImputacionesDia>> imputacionesDias = new ArrayList<>();
            for (IaImputacionesProyectos imputacionProyecto:imputacionesProyectos) {
                //PrProyectos proyecto = proyectosRepository.getProyectoById(imputacionProyecto.getIdProyecto());
                imputacionesDias.add(imputacionesDiaRepository.getImputedHoursByImputacionProyecto(imputacionProyecto.getIdImputacionProyecto()));
            }
            return imputacionesDias;
        } catch(Exception e) {
            log.error(e);
            throw e;
        }
    }*/

    public Boolean saveIA(ImputacionActividadDTO imputacionActividadDTO) {
        try {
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
            }
            else {
                periodoImputaciones = periodosImputaciones;
            }

            List<IaImputacionesProyectos> imputacionProyecto =
                    imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(
                            periodoImputaciones.getIdPeriodoImputacion());

            int contadorImputaciones = imputacionProyecto.size() - 1;
            List<Integer> listaImputacionesProyecto = new ArrayList<>();
            for (int i=0; i<imputacionActividadDTO.getImputaciones().size();i++) {
                IaImputacionesProyectos imputacionesProyectos = new IaImputacionesProyectos();
                boolean exists = false;
                for (IaImputacionesProyectos imputacionesProyectosAux : imputacionProyecto) {
                    log.info(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad() + " - " +
                            imputacionActividadDTO.getImputaciones().get(i).getIdProyecto());
                    log.info(imputacionesProyectosAux.getIdTipoActividad() + " - " +
                            imputacionesProyectosAux.getIdProyecto());
                    if (imputacionesProyectosAux.getIdTipoActividad().equals(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad()) &&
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
                    imputacionesProyectos.setProyecto(proyecto);
                    imputacionesProyectos.setIdProyecto(proyecto.getIdProyecto());
                    imputacionesProyectos.setIdTipoActividad(imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad());
                    imputacionesProyectos.setIdEstadoImputacion(imputacionActividadDTO.getImputaciones().get(i).getIdEstado());

                    imputacionesProyectosRepository.save(imputacionesProyectos);

                    contadorImputaciones++; // FIXME

                    // Inserta un registro en iaImputacionesProyectos por cada día laboral de la semana
                    IaImputacionesHoras imputacionesDia = new IaImputacionesHoras();
                    List<IaImputacionesProyectos> imputacionesProyectosAux = imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(imputacionesProyectos.getIdPeriodoImputacion());

                    imputacionesDia.setImputacionProyecto(imputacionesProyectosAux.get(contadorImputaciones));
                    Integer idImputacionesProyecto = imputacionesProyectosAux.get(contadorImputaciones).getIdImputacionProyecto();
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
                }
                else {
                    // Si ya existen registros (se está modificando la IA) se actualizan los campos necesarios
                    periodoImputacionesRepository.updateIdEstado(periodoImputaciones.getIdPeriodoImputacion(), imputacionActividadDTO.getIdEstado());
                    imputacionesProyectosRepository.updateTipoActividad(imputacionesProyectos.getIdImputacionProyecto(),
                            imputacionActividadDTO.getImputaciones().get(i).getIdTipoActividad(), imputacionActividadDTO.getImputaciones().get(i).getIdEstado());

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
        } catch(Exception e) {
            log.error(e.toString() + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

/*    public Boolean saveIA(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Integer idEstado, List<BigDecimal> idProyecto,
                          List<BigDecimal> tipoActividad, List<BigDecimal> idEstadoImputacion, List<BigDecimal> idImputacionProyecto,
                          List<BigDecimal> L, List<BigDecimal> M, List<BigDecimal> X, List<BigDecimal> J, List<BigDecimal> V, List<BigDecimal> S, List<BigDecimal> D) {
        try {
            // Si no hay registros inserta uno nuevo
            List<IaPeriodoImputaciones> periodosImputaciones = periodoImputacionesRepository.getImputedProjectsIdsOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin);
            IaPeriodoImputaciones periodoImputaciones = new IaPeriodoImputaciones();
            if (periodosImputaciones.isEmpty()) {
                // Inserta un registro en iaPeriodoImputaciones con los datos recibidos
                periodoImputaciones.setIdCiaEmpleado(idCiaEmpleado);
                periodoImputaciones.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                periodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
                periodoImputaciones.setFechaInicio(fechaInicio);
                periodoImputaciones.setFechaFin(fechaFin);
                periodoImputaciones.setIdEstadoImputacion(idEstado);
                periodoImputacionesRepository.save(periodoImputaciones);
                periodoImputaciones = periodoImputacionesRepository.getImputedProjectsIdsOnDateRangeByIdCiaEmpleado(idCiaEmpleado, fechaInicio, fechaFin).get(0);
            }
            else {
                periodoImputaciones = periodosImputaciones.get(0);
            }

            List<IaImputacionesProyectos> imputacionProyecto = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(periodoImputaciones.getIdPeriodoImputacion());

            int contadorImputaciones = imputacionProyecto.size() - 1;
            List<Integer> listaImputacionesProyecto = new ArrayList<>();
            for (int i=0; i<idProyecto.size();i++) {
                IaImputacionesProyectos imputacionesProyectos = new IaImputacionesProyectos();
                boolean exists = false;
                for (IaImputacionesProyectos imputacionesProyectosAux : imputacionProyecto) {
                    log.info(tipoActividad.get(i).intValueExact() + " - " + idProyecto.get(i).intValueExact());
                    log.info(imputacionesProyectosAux.getIdTipoActividad() + " - " + imputacionesProyectosAux.getIdProyecto());
                    if (imputacionesProyectosAux.getIdTipoActividad() == tipoActividad.get(i).intValueExact() && imputacionesProyectosAux.getIdProyecto() == idProyecto.get(i).intValueExact()) {
                        exists = true;
                        imputacionesProyectos = imputacionesProyectosAux;
                        listaImputacionesProyecto.add(imputacionesProyectos.getIdImputacionProyecto());
                        break;
                    }
                }
                // Si no hay registros inserta uno nuevo
                if (!exists) {
                    // Inserta un registro en iaImputacionesProyectos con los datos recibidos
                    PrProyectos proyecto = proyectosRepository.getProyectoById(idProyecto.get(i).intValueExact());
                    imputacionesProyectos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesProyectos.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesProyectos.setPeriodoImputacion(periodoImputaciones);
                    imputacionesProyectos.setIdPeriodoImputacion(periodoImputaciones.getIdPeriodoImputacion());
                    imputacionesProyectos.setProyecto(proyecto);
                    imputacionesProyectos.setIdProyecto(proyecto.getIdProyecto());
                    imputacionesProyectos.setIdTipoActividad(tipoActividad.get(i).intValueExact());
                    imputacionesProyectos.setIdEstadoImputacion(idEstadoImputacion.get(i).intValueExact());

                    imputacionesProyectosRepository.save(imputacionesProyectos);

                    contadorImputaciones++;

                    // Inserta un registro en iaImputacionesProyectos por cada día laboral de la semana
                    IaImputacionesDia imputacionesDia = new IaImputacionesDia();
                    List<IaImputacionesProyectos> imputacionesProyectosAux = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(imputacionesProyectos.getIdPeriodoImputacion());

                    imputacionesDia.setImputacionProyecto(imputacionesProyectosAux.get(contadorImputaciones));
                    Integer idImputacionesProyecto = imputacionesProyectosAux.get(contadorImputaciones).getIdImputacionProyecto();
                    listaImputacionesProyecto.add(idImputacionesProyecto);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fechaInicio);
                    imputacionesDia.setHorasImputadas(L.get(i));
                    log.info(imputacionesDia);
                    imputacionesDiaRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesDia();
                    Date fecha = addOneDay(fechaInicio);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(M.get(i));
                    imputacionesDiaRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesDia();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(X.get(i));
                    imputacionesDiaRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesDia();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(J.get(i));
                    imputacionesDiaRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesDia();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(V.get(i));
                    imputacionesDiaRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesDia();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(S.get(i));
                    imputacionesDiaRepository.save(imputacionesDia);

                    imputacionesDia = new IaImputacionesDia();
                    fecha = addOneDay(fecha);
                    imputacionesDia.setImputacionProyecto(imputacionesProyectos);
                    imputacionesDia.setIdImputacionProyecto(idImputacionesProyecto);
                    imputacionesDia.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    imputacionesDia.setFechaAlta(new Date(System.currentTimeMillis()));
                    imputacionesDia.setFechaImputacion(fecha);
                    imputacionesDia.setHorasImputadas(D.get(i));
                    imputacionesDiaRepository.save(imputacionesDia);
                }
                else {
                    // Si ya existen registros (se está modificando la IA) se actualizan los campos necesarios
                    periodoImputacionesRepository.updateIdEstado(periodoImputaciones.getIdPeriodoImputacion(), idEstado);
                    imputacionesProyectosRepository.updateTipoActividad(imputacionesProyectos.getIdImputacionProyecto(),
                            tipoActividad.get(i).intValueExact(), idEstadoImputacion.get(i).intValueExact());

                    List<IaImputacionesDia> idsImputacion = imputacionesDiaRepository.getImputedHoursByImputacionProyecto(imputacionesProyectos.getIdImputacionProyecto());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(6).getIdImputacion(), L.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(5).getIdImputacion(), M.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(4).getIdImputacion(), X.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(3).getIdImputacion(), J.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(2).getIdImputacion(), V.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(1).getIdImputacion(), S.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(0).getIdImputacion(), D.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());
                }
            }
            log.info("Deleted " + imputacionesProyectosRepository.deleteImputaciones(listaImputacionesProyecto, periodoImputaciones.getIdPeriodoImputacion()) + " imputations");
            return true;
        } catch(Exception e) {
            log.error(e.toString() + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }*/

    public Boolean saveIALargoPlazo(ImputacionLargoPlazoDTO imputacionLargoPlazo) {
        try {
            final int ID_ESTADO_VALIDADO = 3;

            Integer idCiaEmpleado = imputacionLargoPlazo.getIdCiaEmpleado();

            Date fechaInicio = imputacionLargoPlazo.getFechaInicio();
            Date fechaFin = imputacionLargoPlazo.getFechaFin();

            int initialDayOfWeek = DayOfWeek.from(fechaInicio.toLocalDate()).getValue();
            int finalDayOfWeek = DayOfWeek.from(fechaFin.toLocalDate()).getValue();

            // Primera semana:
            Date iniLunes = Date.valueOf(fechaInicio.toLocalDate().plusDays(1 - initialDayOfWeek));
            Date iniMartes = Date.valueOf(fechaInicio.toLocalDate().plusDays(2 - initialDayOfWeek));
            Date iniMiercoles = Date.valueOf(fechaInicio.toLocalDate().plusDays(3 - initialDayOfWeek));
            Date iniJueves = Date.valueOf(fechaInicio.toLocalDate().plusDays(4 - initialDayOfWeek));
            Date iniViernes = Date.valueOf(fechaInicio.toLocalDate().plusDays(5 - initialDayOfWeek));
            Date iniSabado = Date.valueOf(fechaInicio.toLocalDate().plusDays(6 - initialDayOfWeek));
            Date iniDomingo = Date.valueOf(fechaInicio.toLocalDate().plusDays(7 - initialDayOfWeek));

            List<ImputacionDTO> primeraImputacionDTOList = new ArrayList<>();

            IaPeriodoImputaciones primerPeriodoImputacion =
                    periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, iniLunes, iniDomingo);
            Integer idPrimerPeriodoImputacion;
            if (null != primerPeriodoImputacion) {
                idPrimerPeriodoImputacion = primerPeriodoImputacion.getIdPeriodoImputacion();
            } else {
                idPrimerPeriodoImputacion = null;
            }

            List<Float> horasImpPrimerPeriodo = new ArrayList<>();

            List<ActividadLargoPlazoDTO> imputaciones = imputacionLargoPlazo.getImputaciones();

            imputaciones.forEach(elemento -> {

                Pair<Boolean, Float> primerLunes = setHorasDiaSemana(fechaInicio, iniLunes, idPrimerPeriodoImputacion, elemento, false);
                Float horasPrimerLunes = primerLunes.getValue();
                horasImpPrimerPeriodo.add(horasPrimerLunes);
                Boolean sobreescribirPrimerMartes = primerLunes.getKey();

                Pair<Boolean, Float> primerMartes = setHorasDiaSemana(fechaInicio, iniMartes, idPrimerPeriodoImputacion, elemento, sobreescribirPrimerMartes);
                Float horasPrimerMartes = primerMartes.getValue();
                horasImpPrimerPeriodo.add(horasPrimerMartes);
                Boolean sobreescribirPrimerMiercoles = primerMartes.getKey();

                Pair<Boolean, Float> primerMiercoles = setHorasDiaSemana(fechaInicio, iniMiercoles, idPrimerPeriodoImputacion, elemento, sobreescribirPrimerMiercoles);
                Float horasPrimerMiercoles = primerMiercoles.getValue();
                horasImpPrimerPeriodo.add(horasPrimerMiercoles);
                Boolean sobreescribirPrimerJueves = primerMiercoles.getKey();

                Pair<Boolean, Float> primerJueves = setHorasDiaSemana(fechaInicio, iniJueves, idPrimerPeriodoImputacion, elemento, sobreescribirPrimerJueves);
                Float horasPrimerJueves = primerJueves.getValue();
                horasImpPrimerPeriodo.add(horasPrimerJueves);
                Boolean sobreescribirPrimerViernes = primerJueves.getKey();

                Pair<Boolean, Float> primerViernes = setHorasDiaSemana(fechaInicio, iniViernes, idPrimerPeriodoImputacion, elemento, sobreescribirPrimerViernes);
                Float horasPrimerViernes = primerViernes.getValue();
                horasImpPrimerPeriodo.add(horasPrimerViernes);
                Boolean sobreescribirPrimerSabado = primerViernes.getKey();

                Pair<Boolean, Float> primerSabado = setHorasDiaSemana(fechaInicio, iniSabado, idPrimerPeriodoImputacion, elemento, sobreescribirPrimerSabado);
                Float horasPrimerSabado = primerSabado.getValue();
                horasImpPrimerPeriodo.add(horasPrimerSabado);
                Boolean sobreescribirPrimerDomingo = primerSabado.getKey();

                Pair<Boolean, Float> primerDomingo = setHorasDiaSemana(fechaInicio, iniDomingo, idPrimerPeriodoImputacion, elemento, sobreescribirPrimerDomingo);
                Float horasPrimerDomingo = primerDomingo.getValue();
                horasImpPrimerPeriodo.add(horasPrimerDomingo);

                ImputacionDTO primeraImputacionDTO = new ImputacionDTO(elemento.getIdProyecto(),
                        elemento.getIdTipoActividad(), ID_ESTADO_VALIDADO, null, horasImpPrimerPeriodo);

                primeraImputacionDTOList.add(primeraImputacionDTO);
            });

            ImputacionActividadDTO primeraImputacionActividadDTO =
                    new ImputacionActividadDTO(idCiaEmpleado, iniLunes, iniDomingo, ID_ESTADO_VALIDADO, primeraImputacionDTOList);

            saveIA(primeraImputacionActividadDTO);
            // FIN Primera semana

            // De la segunda a la penúltima semana:
            for (LocalDate date = fechaInicio.toLocalDate().plusDays(8 - initialDayOfWeek);
                 date.isBefore(fechaFin.toLocalDate().plusDays(1 - finalDayOfWeek)); date = date.plusDays(7)) {

                List<ImputacionDTO> imputacionDTOList = new ArrayList<>();

/*                IaPeriodoImputaciones periodoImputacion =
                        periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, Date.valueOf(date), Date.valueOf(date.plusDays(6)));
                Integer idPeriodoImputacion = periodoImputacion.getIdPeriodoImputacion();*/

                List<Float> horasImp = new ArrayList<>();

                imputaciones.forEach(elemento -> {

                    Float horas = elemento.getHoras();
                    horasImp.add(horas);
                    horasImp.add(horas);
                    horasImp.add(horas);
                    horasImp.add(horas);
                    horasImp.add(horas);
                    horasImp.add(horas);
                    horasImp.add(horas);

                    ImputacionDTO imputacionDTO = new ImputacionDTO(elemento.getIdProyecto(),
                            elemento.getIdTipoActividad(), ID_ESTADO_VALIDADO, null, horasImp);

                    imputacionDTOList.add(imputacionDTO);
                });

                ImputacionActividadDTO imputacionActividadDTO =
                        new ImputacionActividadDTO(idCiaEmpleado, Date.valueOf(date), Date.valueOf(date.plusDays(6)), ID_ESTADO_VALIDADO, imputacionDTOList);

                saveIA(imputacionActividadDTO);
            }
            // FIN De la segunda a la penúltima semana

            // Última semana:
            Date ultDomingo = Date.valueOf(fechaFin.toLocalDate().plusDays(7 - finalDayOfWeek));
            Date ultSabado = Date.valueOf(fechaFin.toLocalDate().plusDays(6 - finalDayOfWeek));
            Date ultViernes = Date.valueOf(fechaFin.toLocalDate().plusDays(5 - finalDayOfWeek));
            Date ultJueves = Date.valueOf(fechaFin.toLocalDate().plusDays(4 - finalDayOfWeek));
            Date ultMiercoles = Date.valueOf(fechaFin.toLocalDate().plusDays(3 - finalDayOfWeek));
            Date ultMartes = Date.valueOf(fechaFin.toLocalDate().plusDays(2 - finalDayOfWeek));
            Date ultLunes = Date.valueOf(fechaFin.toLocalDate().plusDays(1 - finalDayOfWeek));

            List<ImputacionDTO> ultimaImputacionDTOList = new ArrayList<>();

            IaPeriodoImputaciones ultimoPeriodoImputacion =
                    periodoImputacionesRepository.getImputationPeriodOnDateRangeByIdCiaEmpleado(idCiaEmpleado, ultLunes, ultDomingo);
            Integer idUltimoPeriodoImputacion;
            if (null != ultimoPeriodoImputacion) {
                idUltimoPeriodoImputacion = ultimoPeriodoImputacion.getIdPeriodoImputacion();
            } else {
                idUltimoPeriodoImputacion = null;
            }

            List<Float> horasImpUltimoPeriodo = new ArrayList<>();

            imputaciones.forEach(elemento -> {

                Pair<Boolean, Float> ultimoDomingo = setHorasDiaSemana(fechaFin, ultDomingo, idUltimoPeriodoImputacion, elemento, false);
                Float horasUltimoDomingo = ultimoDomingo.getValue();
                horasImpUltimoPeriodo.add(horasUltimoDomingo);
                Boolean sobreescribirUltimoSabado = ultimoDomingo.getKey();

                Pair<Boolean, Float> ultimoSabado = setHorasDiaSemana(fechaFin, ultSabado, idUltimoPeriodoImputacion, elemento, sobreescribirUltimoSabado);
                Float horasUltimoSabado = ultimoSabado.getValue();
                horasImpUltimoPeriodo.add(horasUltimoSabado);
                Boolean sobreescribirUltimoViernes = ultimoSabado.getKey();

                Pair<Boolean, Float> ultimoViernes = setHorasDiaSemana(fechaFin, ultViernes, idUltimoPeriodoImputacion, elemento, sobreescribirUltimoViernes);
                Float horasUltimoViernes = ultimoViernes.getValue();
                horasImpUltimoPeriodo.add(horasUltimoViernes);
                Boolean sobreescribirUltimoJueves = ultimoViernes.getKey();

                Pair<Boolean, Float> ultimoJueves = setHorasDiaSemana(fechaFin, ultJueves, idUltimoPeriodoImputacion, elemento, sobreescribirUltimoJueves);
                Float horasUltimoJueves = ultimoJueves.getValue();
                horasImpUltimoPeriodo.add(horasUltimoJueves);
                Boolean sobreescribirUltimoMiercoles = ultimoJueves.getKey();

                Pair<Boolean, Float> ultimoMiercoles = setHorasDiaSemana(fechaFin, ultMiercoles, idUltimoPeriodoImputacion, elemento, sobreescribirUltimoMiercoles);
                Float horasUltimoMiercoles = ultimoMiercoles.getValue();
                horasImpUltimoPeriodo.add(horasUltimoMiercoles);
                Boolean sobreescribirUltimoMartes = ultimoMiercoles.getKey();

                Pair<Boolean, Float> ultimoMartes = setHorasDiaSemana(fechaFin, ultMartes, idUltimoPeriodoImputacion, elemento, sobreescribirUltimoMartes);
                Float horasUltimoMartes = ultimoMartes.getValue();
                horasImpUltimoPeriodo.add(horasUltimoMartes);
                Boolean sobreescribirUltimoLunes = ultimoMartes.getKey();

                Pair<Boolean, Float> ultimoLunes = setHorasDiaSemana(fechaFin, ultLunes, idUltimoPeriodoImputacion, elemento, sobreescribirUltimoLunes);
                Float horasUltimoLunes = ultimoLunes.getValue();
                horasImpUltimoPeriodo.add(horasUltimoLunes);

                Collections.reverse(horasImpUltimoPeriodo);

                ImputacionDTO ultimaImputacionDTO = new ImputacionDTO(elemento.getIdProyecto(),
                        elemento.getIdTipoActividad(), ID_ESTADO_VALIDADO, null, horasImpUltimoPeriodo);

                ultimaImputacionDTOList.add(ultimaImputacionDTO);
            });

            ImputacionActividadDTO ultimaImputacionActividadDTO =
                    new ImputacionActividadDTO(idCiaEmpleado, ultLunes, ultDomingo, ID_ESTADO_VALIDADO, ultimaImputacionDTOList);

            saveIA(ultimaImputacionActividadDTO);
            // FIN Última semana

            return true;
        } catch(Exception e) {
            log.error(e.toString() + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }

    private Pair<Boolean, Float> setHorasDiaSemana(Date fecha, Date dia, Integer idPeriodoImputacion, ActividadLargoPlazoDTO elemento, boolean sobreescribir) {

        Float horas = null;
        if (fecha.toLocalDate().equals(dia.toLocalDate()) || sobreescribir) {
            sobreescribir = true;
            horas = elemento.getHoras();
            return new Pair<>(sobreescribir, horas);
        } else {

            if (null != idPeriodoImputacion) {
                IaImputacionesProyectos imputacionProyecto = imputacionesProyectosRepository.getImputedProjectByPeriodoImputacionIdProyectoAndActividad(idPeriodoImputacion,
                                elemento.getIdProyecto(), elemento.getIdTipoActividad());
                Integer idImputacionProyecto = imputacionProyecto.getIdImputacionProyecto();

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
            return new Pair<>(sobreescribir, horas);
        }
    }

    /*    public Boolean saveIALargoPlazoPorSemanas(*//*Integer idCiaEmpleado, *//*Date fechaInicio, Date fechaFin, ImputacionActividadDTO imputacionActividadDTO, ImputacionActividadDTO imputacionActividadDTOPrimeraSemana, ImputacionActividadDTO imputacionActividadDTOUltimaSemana*//*, List<Float> M, List<Float> X, List<Float> J, List<Float> V, List<Float> S, List<Float> D*//*) {
        this.saveIALargoPlazo(fechaInicio, fechaFin, imputacionActividadDTOPrimeraSemana);

        this.saveIALargoPlazo(fechaInicio, fechaFin, imputacionActividadDTO);

        this.saveIALargoPlazo(fechaInicio, fechaFin, imputacionActividadDTOUltimaSemana);

        return true;
    }*/

/*    public Boolean saveIALargoPlazo(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Integer idEstado, List<BigDecimal> idProyecto,
                          List<BigDecimal> tipoActividad, List<BigDecimal> idEstadoImputacion, List<BigDecimal> idImputacionProyecto, List<BigDecimal> L, List<BigDecimal> M, List<BigDecimal> X,
                          List<BigDecimal> J, List<BigDecimal> V) {
        try {
            List<BigDecimal> idEstadoImputaciones = new ArrayList<>(tipoActividad.size());

            for (int i=0; i<tipoActividad.size(); i++) {
                idEstadoImputaciones.add(BigDecimal.valueOf(3));
            }

            for (LocalDate date = fechaInicio.toLocalDate(); date.isBefore(fechaFin.toLocalDate()); date = date.plusDays(7)) {
                saveIA(idCiaEmpleado, Date.valueOf(date), Date.valueOf(date.plusDays(4)), 3, idProyecto, tipoActividad, idEstadoImputaciones, idImputacionProyecto, L, M, X, J, V);
            }
            return true;
        } catch(Exception e) {
            log.error(e.toString() + " - " + e.getStackTrace()[0].getLineNumber());
            throw e;
        }
    }*/

    private java.sql.Date addOneDay(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, 1);
        date = new Date(c.getTime().getTime());
        return date;
    }

    private String getNextDate(String  curDate) {
        try {
            final SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd");
            final Date date = (Date) format.parse(curDate);
            final Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.DAY_OF_YEAR, 1);
            return format.format(calendar.getTime());
        }
        catch (ParseException e) {
            log.error(e);
            return null;
        }
    }

    public List<ConsultaEstadoDTO> getEstadosImputacionesEmpleados(Date fechaInicio, Date fechaFin, Integer estado, List<Integer> idEmpleados) {
        try {
            List<Integer> idEstados = new ArrayList<>();
            if (estado == 0) {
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
                    consultaEstado.add(new ConsultaEstadoDTO(empleado0.getIdCiaEmpleado(),
                            empleado0.getNombre(),
                            empleado0.getPrimerApellido(),
                            empleado0.getSegundoApellido(),
                            fechasInicioFullSize,
                            estadosFullSize));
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
            consultaEstado.add(new ConsultaEstadoDTO(empleado0.getIdCiaEmpleado(),
                    empleado0.getNombre(),
                    empleado0.getPrimerApellido(),
                    empleado0.getSegundoApellido(),
                    fechasInicioFullSize,
                    estadosFullSize));
            return consultaEstado;
        } catch(IndexOutOfBoundsException e) {
            return Collections.emptyList();
        } catch(Exception e) {
            log.error(e.toString());
            throw e;
        }
    }

// private void createAndAddInformToList(InformesProductividadDTO informe, List<InformesProductividadDTO> informes,
//                                       List<ImputacionesMesDTO> imputacionesMesEmpleado) {
//     try{
//         for(EmEmpleados empleado: empleadosConImputacion){
//
//             for(ImputacionesMesDTO imputacionMesAux: imputacionesMes){
//
//                 if(empleado.getIdCiaEmpleado().equals(imputacionMesAux.getIdCiaEmpleado())){
//
//                     imputacionesMesEmpleado.add(imputacionMesAux);
//
//                 }
//             }
//
//
//             informe.setMesesImputados(imputacionesMesEmpleado);
//             informe.setEmpleado(empleado);
//
//             informes.add(informe);
//
//             imputacionesMesEmpleado = new ArrayList<>();
//             informe = new InformesProductividadDTO();
//         }
//     } catch (Exception e){
//         log.error("error on create or add inform to list", e);
//         throw e;
//     }
// }

//    private void runCalculatedMonths(List<Integer> idsCiaEmpleados, List<Integer> idsProyectos,
//                                     List<Integer> idsTiposActividad, List<IaImputacionesActividad> imputacionesEmpleado,
//                                     List<ImputacionesSemanalesDTO> imputacionesSemanalesEmpleado,
//                                     ImputacionesMesDTO imputacionMes) {
//
//        // Recorre los meses a calcular
//        for(LocalDate mes: mesesConsultar){
//
//            // Almacena el nombre del mes en español
//            nombreMes = mes.getMonth().getDisplayName(TextStyle.FULL, new Locale("es","ES"));
//
//            // Calcula la semanas laborales dl mes que está calculando
//            calculateMonthWorkWeeks(Date.valueOf(mes));
//
//            // genera el id del mes
//            getMonthId(mes);
//
//            runCalculatedWeeks(idsCiaEmpleados, idsProyectos, idsTiposActividad, imputacionesEmpleado);
//            semanasConsultar = new ArrayList<>();
//
//            // Fecha de inicio y fin del mes que está calculando
//            Date fechaInicioMes = Date.valueOf(mes);
//            Date fechaFinMes = Date.valueOf(mes.plusMonths(1).minusDays(1));
//
//             // Obtiene los ids Cia de los empleados que han imputado en el mes que está calculando
//            getEmployeesOrCompanyIdsFromActivityReportsOnDateRange(fechaInicioMes,fechaFinMes, idsCiaEmpleados,
//                    idsProyectos, idsTiposActividad,OBTENER_IDS_CIA);
//
//            /* Recorre los ids de los empleados que han imputado para el mes que está calculando y les
//             asocia las imputaciones semanales de dicho mes
//             */
//            for(Integer idCiaEmpleado : idsCiaEmpleadosConImputacion){
//
//                for(ImputacionesSemanalesDTO imputacionSemanal: imputacionesSemanales){
//
//                    if (idCiaEmpleado.equals(imputacionSemanal.getIdCiaEmpleado())
//                            && imputacionSemanal.getIdMes().equals(idMes)){
//                        imputacionesSemanalesEmpleado.add(imputacionSemanal);
//                    }
//                }
//
//
//                imputacionMes.setIdMes(idMes);
//                imputacionMes.setNombre(nombreMes);
//                imputacionMes.setIdCiaEmpleado(idCiaEmpleado);
//                imputacionMes.setImputacionesMes(imputacionesSemanalesEmpleado);
//
//                // Añade las imputaciones del mes
//                imputacionesMes.add(imputacionMes);
//
//                // Resetea las variables de que almacenan los datos del empleado que había calculado
//                imputacionesSemanalesEmpleado = new ArrayList<>();
//                imputacionMes = new ImputacionesMesDTO();
//
//
//            }
//
//            // Resetea las variables del mes
//            idMes=0;
//            nombreMes="";
//        }
//    }

//    private void runCalculatedWeeks(List<Integer> idsCiaEmpleados, List<Integer> idsProyectos,
//                                    List<Integer> idsTiposActividad, List<IaImputacionesActividad> imputacionesEmpleado) {
//
//        List<IaImputacionesActividad> imputacionesActividad;
//        List<Integer> idsProyectosImputados;
//
//        try{
//            for(String semana: semanasConsultar){
//
//                idSemana++;
//                String[] fechas = semana.split("/");
//
//                // TODO: crear la excepción
////                if (null == fechas[0] || null == fechas[1])
////                    throw new IntranetException(ErroresEnum.InvalidDates);
//
//                Date fechaInicioSemana = Date.valueOf(fechas[0]);
//                Date fechaFinSemana = Date.valueOf(fechas[1]);
//
//
//
//                imputacionesActividad = getActivityReportsOnDateRange
//                        (fechaInicioSemana,fechaFinSemana, idsCiaEmpleados, idsProyectos, idsTiposActividad);
//
//
//                getEmployeesOrCompanyIdsFromActivityReportsOnDateRange
//                        (fechaInicioSemana,fechaFinSemana, idsCiaEmpleados, idsProyectos, idsTiposActividad,2);
//
//
//                for(Integer idCiaEmpleadoConImputacion: idsCiaEmpleadosConImputacion){
//
//                    for(IaImputacionesActividad imputaciones: imputacionesActividad){
//                        if (imputaciones.getIdCiaEmpleado().equals(idCiaEmpleadoConImputacion)) {
//                            imputacionesEmpleado.add(imputaciones);
//                        }
//                    }
//
//                    //idsProyectosImputados = imputacionesActividadRepository.getImputedProjectsIdsOndateRangeByIdCiaEmpleado
//                    //        (idCiaEmpleadoConImputacion, fechaInicioSemana, fechaFinSemana);
//
//
//                    //calculateTotalHoursPerWeekByProjectId(idCiaEmpleadoConImputacion, idsProyectosImputados,
//                    //                                        imputacionesEmpleado);
//                }
//
//                idsCiaEmpleadosConImputacion = new ArrayList<>();
//                idSemanaMes = 0;
//
//            }
//        } catch (Exception e){
//            log.error("error getting weekly calculations", e);
//            throw e;
//        }
//    }

//    private void calculateTotalHoursPerWeekByProjectId(Integer idCiaEmpleado,
//                                                       List<Integer> idsProyectosImputados,
//                                                       List<IaImputacionesActividad> imputacionesSemana){
//
//        ImputacionesSemanalesDTO imputacionSemanal = new ImputacionesSemanalesDTO();
//        BigDecimal horasTotales= new BigDecimal(0);
//        int contador = 0;
//
//        try{
//
//            for (Integer idProyecto: idsProyectosImputados){
//
//                for(IaImputacionesActividad imputacion: imputacionesSemana){
//
//                    if (imputacion.getIdProyecto().equals(idProyecto)
//                            && idCiaEmpleado.equals(imputacion.getIdCiaEmpleado())){
//
//                        horasTotales= horasTotales.add(imputacion.getNumeroHoras());
//
//                        if(contador<1){
//
//                            String nombreUnidadEjecucion="";
//                            if(imputacion.getIdProyecto() != 0){
//                                nombreUnidadEjecucion = imputacion.getProyecto().getUnidadEjecucion().getNombre();
//                            }
//
//                            String idProyectoPadre = "-";
//                            if(imputacion.getProyecto().getIdProyectoPadre() != null){
//                                idProyectoPadre = (imputacion.getProyecto().getIdProyectoPadre()).toString();
//                            }
//
//                            UUID uuid = UUID.randomUUID();
//
//                            imputacionSemanal.setUuid(uuid);
//                            imputacionSemanal.setIdSemana(idSemana);
//                            imputacionSemanal.setIdMes(idMes);
//                            imputacionSemanal.setIdCiaEmpleado(imputacion.getIdCiaEmpleado());
//                            imputacionSemanal.setUnidadEjecucion(nombreUnidadEjecucion);
//                            //imputacionSemanal.setIdProyectoPadre(idProyectoPadre);
//                            imputacionSemanal.setIdProyecto(imputacion.getIdProyecto());
//                            imputacionSemanal.setProyecto(imputacion.getProyecto().getNombre());
//                            imputacionSemanal.setCliente(imputacion.getProyecto().getCliente().getNombre());
//                            imputacionSemanal.setActividad(imputacion.getActividad().getNombre());
//                            contador++;
//                        }
//                    }
//                }
//
//                //imputacionSemanal.setHorasTotalSemana(horasTotales);
//                imputacionesSemanales.add(imputacionSemanal);
//                imputacionSemanal= new ImputacionesSemanalesDTO();
//                horasTotales = new BigDecimal(0);
//                contador = 0;
//            }
//        } catch (Exception e){
//            log.error("error calculating total hours per week",e);
//            throw e;
//        }
//
//    }


    private void resetVariables() {
        mesesDiferencia = 0;
        mesesConsultar = new ArrayList<>();
        semanasConsultar = new ArrayList<>();
        imputacionesSemanales = new ArrayList<>();
        imputacionesMes = new ArrayList<>();
        empleadosConImputacion = new ArrayList<>();
        idsCiaEmpleadosConImputacion = new ArrayList<>();
        idSemana = 0;
        idMes = 0;
        idSemanaMes = 0;
        nombreMes = "";
    }

    private Integer calculateMonthsDifference(Date fechaInicio, Date fechaFin){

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
            mesesDiferencia = endMes - startMes;

            log.info("Número de meses de diferencia: {}",mesesDiferencia);
            return mesesDiferencia;
        } catch (Exception e) {
            log.error("",e);
            return null;
        }
    }

    private List<LocalDate> calcularMesesConsultar(Date fechaInicio, Date fechaFin){

        LocalDate mes = fechaInicio.toLocalDate();
        LocalDate mesSiguiente;

        mesesConsultar = new ArrayList<>();
        mesesConsultar.add(mes);

        for (int i=calculateMonthsDifference(fechaInicio, fechaFin); i>0;i--){

            mesSiguiente= mes.plusMonths(1);
            mes = mesSiguiente;

            mesesConsultar.add(mesSiguiente);
        }

        log.info("fechas de consulta: {}",mesesConsultar);
        return mesesConsultar;
    }

    //TODO: Cambiar cálculo de semanas a 7 días
    private List<String> calculateMonthWorkWeeks(Date mesConsulta){

        String periodoSemana;
        LocalDate fechaInicioMesConsulta = mesConsulta.toLocalDate();
        LocalDate fechaFinMesConsulta = fechaInicioMesConsulta.plusMonths(1).minusDays(1);

        LocalDate fechaInicioMesLaborable;
        LocalDate fechaFinMesLaborable;

        if( fechaInicioMesConsulta.getDayOfWeek().toString().equals(SABADO)){
            fechaInicioMesLaborable = fechaInicioMesConsulta.plusDays(2);
        } else if(fechaInicioMesConsulta.getDayOfWeek().toString().equals(DOMINGO)){
            fechaInicioMesLaborable = fechaInicioMesConsulta.plusDays(1);
        } else {
            fechaInicioMesLaborable = fechaInicioMesConsulta;
        }

        if(fechaFinMesConsulta.getDayOfWeek().toString().equals(SABADO)){
            fechaFinMesLaborable = fechaFinMesConsulta.minusDays(1);
        } else if( fechaFinMesConsulta.getDayOfWeek().toString().equals(DOMINGO)){
            fechaFinMesLaborable = fechaFinMesConsulta.minusDays(2);
        } else {
            fechaFinMesLaborable = fechaFinMesConsulta;
        }
        int ultimoDiaLaborable = fechaFinMesLaborable.getDayOfMonth();

        LocalDate fechaInicioSemanaLaborable = fechaInicioMesLaborable;
        LocalDate fechaFinSemanaLaborable = fechaInicioSemanaLaborable;

        String diaInicio = fechaInicioSemanaLaborable.getDayOfWeek().toString();

        switch (diaInicio){
            case LUNES:
                fechaFinSemanaLaborable= fechaInicioSemanaLaborable.plusDays(4);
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
                log.error("invalid start week day: {}",diaInicio);
                //TODO: lanzar excepción
                break;

        }

        periodoSemana = fechaInicioSemanaLaborable.toString()+"/"+fechaFinSemanaLaborable;
        semanasConsultar = new ArrayList<>();
        semanasConsultar.add(periodoSemana);

        LocalDate fechaInicioSiguienteSemana;
        LocalDate fechaFinSiguienteSemana;

        for(int i= 0; i< ultimoDiaLaborable;i++){

            fechaInicioSiguienteSemana = fechaFinSemanaLaborable.plusDays(3);

            if(fechaInicioSiguienteSemana.isAfter(fechaFinMesLaborable)){
                fechaInicioSiguienteSemana = fechaFinMesLaborable;
            }

            fechaFinSiguienteSemana = fechaInicioSiguienteSemana.plusDays(4);

            if (fechaFinSiguienteSemana.isAfter(fechaFinMesLaborable)){
                fechaFinSiguienteSemana = fechaFinMesLaborable;
            }

            periodoSemana = fechaInicioSiguienteSemana.toString()+"/"+fechaFinSiguienteSemana.toString();
            semanasConsultar.add(periodoSemana);

            fechaFinSemanaLaborable = fechaFinSiguienteSemana;

            if (fechaFinSiguienteSemana.isEqual(fechaFinMesLaborable)){
                break;
            }
        }
        //log.info(" calculated weeks per month: {}",semanasConsultar);
        return semanasConsultar;
    }

    private Integer getMonthId(LocalDate fechaConsultada){
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyyMM");
        idMes = Integer.parseInt(fechaConsultada.format(formato));
        return idMes;
    }

    //////////////////////////////////////////// Consultas Dinámicas \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\


    private List<IaImputacionesActividad> getActivityReportsOnDateRange(Date fechaInicio, Date fechaFin,
                                                                        List<Integer> idsCiaEmpleados,
                                                                        List<Integer> idsProyectos,
                                                                        List<Integer> idsTiposActividad){

        List<IaImputacionesActividad> imputacionesActividad;

        try {

            StringBuilder queryBuilder = new StringBuilder();

            queryBuilder.append("SELECT * FROM IA_IMPUTACIONES_ACTIVIDAD")
                    .append(" WHERE  fechaActividad  BETWEEN '")
                    .append(fechaInicio)
                    .append("' AND '").append(fechaFin)
                    .append("'");


            if (!idsCiaEmpleados.isEmpty()){

                queryBuilder.append(" AND idCiaEmpleado IN  ").append(idsCiaEmpleados.toString()
                        .replace("[", "(").replace("]", ")"));
            }

            // TODO: Cambiar esta comprobación a '!isEmpty' cuando esté listo el filtro de proyectos
            if (idsProyectos != null)  {

                queryBuilder.append(" AND idProyecto IN  ").append(idsProyectos.toString()
                        .replace("[", "(").replace("]", ")"));
            }

            if (!idsTiposActividad.isEmpty()) {

                queryBuilder.append(" AND idTipoActividad IN  ").append(idsTiposActividad.toString()
                        .replace("[", "(").replace("]", ")"));
            }

            Query query = entityManager.createNativeQuery(queryBuilder.toString(), IaImputacionesActividad.class);
            imputacionesActividad = query.getResultList();

        } catch (Exception e) {
            log.error("CAMBIAR LOG DE ERROR", e);
            throw e;
        }
        return imputacionesActividad;

    }

    private void getEmployeesOrCompanyIdsFromActivityReportsOnDateRange(Date fechaInicio, Date fechaFin,
                                                         List<Integer> idsCiaEmpleados,
                                                         List<Integer> idsProyectos,
                                                         List<Integer> idsTiposActividad,
                                                         Integer tipoQuery){

        StringBuilder queryBuilder = new StringBuilder();

        String obtenerEmpleados = "NEW EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)";
        String obtenerIdsCia = "e.idCiaEmpleado";
        String datosQuery;

        if(tipoQuery== 1){
            datosQuery = obtenerEmpleados;
        } else{
            datosQuery = obtenerIdsCia;
        }

        try {

            queryBuilder.append("SELECT ").append(datosQuery)
                    .append(" FROM EmEmpleados e WHERE e.idCiaEmpleado IN (")
                    .append("SELECT DISTINCT ia.idCiaEmpleado FROM IaImputacionesActividad ia")
                    .append(" WHERE  ia.fechaActividad  BETWEEN '")
                    .append(fechaInicio).append("' AND '").append(fechaFin).append("'");

            if (!idsCiaEmpleados.isEmpty()){
                queryBuilder.append(" AND ia.idCiaEmpleado IN  ").append(idsCiaEmpleados.toString()
                        .replace("[", "(").replace("]", ")"));
            }
            // TODO: Cambiar esta comprobación a '!isEmpty' cuando esté listo el filtro de proyectos
            if (idsProyectos != null){

                queryBuilder.append(" AND ia.idProyecto IN  ").append(idsProyectos.toString()
                        .replace("[", "(").replace("]", ")"));
            }

            if (!idsTiposActividad.isEmpty()){

                queryBuilder.append(" AND ia.idTipoActividad IN  ").append(idsTiposActividad.toString()
                        .replace("[", "(").replace("]", ")"));
            }

            queryBuilder.append(")");

            Query query = entityManager.createQuery(queryBuilder.toString());

            if(tipoQuery == 1){
                empleadosConImputacion = query.getResultList();
            } else {
                idsCiaEmpleadosConImputacion = query.getResultList();
            }

        } catch (Exception e){
            log.error("CAMBIAR LOG DE ERROR 2",e);
            throw e;
        }
    }

    /**
     * Devuelve las imputaciones de los empleados para que sean consultadas por un manager
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     * @param idManagerList lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @return ias, lista de imputaciones de actividad de los empleados
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de manager
     */
    @Override
    public Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryAdmin(List<Integer> idEmpleadoList,
                                                                                  Date fechaInicio,
                                                                                  Date fechaFin,
                                                                                  List<Integer> idManagerList,
                                                                                  List<Integer> idRTList,
                                                                                  List<Integer> idUnidadEjecucionList) throws IntranetException {

        //Se comprueba que se tienen los roles necesarios de director o administrador
        this.checkDirectorOrAdminPermissions();

        List<Float> horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);


        List<IaImputacionesProyectos> ias;

        if (!idManagerList.isEmpty()){
            ias = imputacionesProyectosRepository.getActivityAllocationRequestByIdsManager(idManagerList, fechaInicio, fechaFin);
        }
        else if (!idRTList.isEmpty()){
            ias = imputacionesProyectosRepository.getIAsByIdsRT(idRTList, fechaInicio, fechaFin);
        }
        else if (!idUnidadEjecucionList.isEmpty()){
            ias = imputacionesProyectosRepository.getIAsByExecutionUnit(idUnidadEjecucionList, fechaInicio, fechaFin);
        }
        else if(idEmpleadoList.isEmpty()) {
            idEmpleadoList = empleadosRepository.getAllIdCiaEmpleadoActive();
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
        }
        else {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
        }

        return getMap(ias, horasJornadas, fechaInicio, fechaFin);

    }
                            //// CONSULTA DE ESTADOS DE VALIDACIONES ///////
    public List<ValidadorDTO> builderListValidators(List<IaPeriodoImputaciones> ias, Date fechaInicio, Date fechaFin){
        List<ValidadorDTO> listaValidadores = new ArrayList<>();
        for(IaPeriodoImputaciones periodo : ias){
            ValidadorDTO validador = new ValidadorDTO();
            List<PeriodoDTO> listaFechas = new ArrayList<>();
            validador.setCodEmp(periodo.getValidador().getIdCiaEmpleado());
            validador.setNombre(periodo.getValidador().getNombre()+' '+ periodo.getValidador().getPrimerApellido()+' '+periodo.getValidador().getSegundoApellido());
            validador.setRol(periodo.getValidador().getRoles());
            for(IaPeriodoImputaciones fecha : ias){
                //recorremos los rangos de fechas, si tienen el mismo validador lo agregamos a la lista
                if(fecha.getValidador().getIdCiaEmpleado() == periodo.getValidador().getIdCiaEmpleado()){
                    PeriodoDTO fechaDto = new PeriodoDTO();
                    fechaDto.setFechaInicio(fecha.getFechaInicio());
                    fechaDto.setFechaFin(fecha.getFechaFin());
                    fechaDto.setEstado(fecha.getEstadoImputacion().getNombre());
                    listaFechas.add(fechaDto);
                }
                validador.setPeriodo(listaFechas);
            }
            // creamos el rol de RT para luego compararlo con los roles de validador y saber que es RT
            CtRoles rt = new CtRoles();
            rt.setIdRol(5);
            rt.setNombre("ROLE_JEFE_PROYECTO");
            if(validador.getRol().contains(rt)){
                List<ProjectValidationStatusDTO> listProjectsDTO = new ArrayList<>();
                //agrupamos las imputaciones por id de proyecto los cuales luego usaremos para obtener las fechas de sus periodos
                List<IaImputacionesProyectos> imputacionGroup = imputacionesProyectosRepository.getStatusValidationProyectsGroup(validador.getCodEmp(),fechaInicio,fechaFin);
                //recorremos cada id de proyecto
                for(IaImputacionesProyectos impuPro : imputacionGroup){
                    ProjectValidationStatusDTO projectDTO = new ProjectValidationStatusDTO();
                    projectDTO.setCodigo(impuPro.getIdProyecto());
                    projectDTO.setNombre(impuPro.getProyecto().getNombre());
                    ///hacemos una consulta por cada id de proyecto para obetener los periodos
                    List<IaImputacionesProyectos> periodosDeProyecto = imputacionesProyectosRepository.getStatusValidationPeriodos(impuPro.getIdCiaValidador(),fechaInicio,fechaFin, impuPro.getIdProyecto());
                    List<PeriodoDTO> listaPeriodos = new ArrayList<>();
                    //recorremos todas las fechas recibidas de la consulta
                    for(IaImputacionesProyectos periodos : periodosDeProyecto){

                        PeriodoDTO periodoDTO = new PeriodoDTO();
                        periodoDTO.setFechaInicio(periodos.getPeriodoImputacion().getFechaInicio());
                        periodoDTO.setFechaFin(periodos.getPeriodoImputacion().getFechaFin());
                        periodoDTO.setEstado(periodos.getEstadoImputacion().getNombre());

                        if(listaPeriodos.contains(periodoDTO) == false){
                            listaPeriodos.add(periodoDTO);
                        }
                    }
                    projectDTO.setPeriodos(listaPeriodos);
                    listProjectsDTO.add(projectDTO);
                }
                validador.setProjectsStatus(listProjectsDTO);
            }
            //comprobamos si no existe el validador en la lista para no repetirlo
            if(listaValidadores.contains(validador) == false) {
                listaValidadores.add(validador);
            }
        }

        return listaValidadores;
    }
    /** Consulta el estado de las validaciones de las IAs
     * dependiendo de los parámetros que se le pasen realizará una consulta u otra
     * @Param fechaInicio desde donde empezamos a buscar
     * @Param fechaFin donde terminamos de buscar
     * @Param idManager una lista con los id del empleado para buscar donde es manager
     * @Param idRT una lista con los id del empleado para buscar donde es RT
     * **/
    @Override
    public List<ValidadorDTO> getValidations(Date fechaInicio, Date fechaFin, List<Integer> idManager, List<Integer> idRT) {


        if(idManager.isEmpty() && idRT.isEmpty()){
            try{
                List<IaPeriodoImputaciones> ias = periodoImputacionesRepository.getValidationsStatus(fechaInicio, fechaFin);
                List<ValidadorDTO> listaValidadores = this.builderListValidators(ias, fechaInicio, fechaFin);
                return listaValidadores;
            }catch (Exception e){
                throw e;
            }
        }else if(idRT.isEmpty()){

            try{
                List<IaPeriodoImputaciones> ias = periodoImputacionesRepository.getValidationStatusWithManager(fechaInicio, fechaFin,idManager);
                List<ValidadorDTO> listaValidadores = this.builderListValidators(ias, fechaInicio, fechaFin);
                return listaValidadores;
            }catch (Exception e){
                throw e;
            }

        }else if(idManager.isEmpty()){

            try{
                List<IaPeriodoImputaciones> ias = periodoImputacionesRepository.getValidationStatusWithRT(fechaInicio, fechaFin, idRT);
                List<ValidadorDTO> listaValidadores = this.builderListValidators(ias, fechaInicio, fechaFin);
                return listaValidadores;
            }catch (Exception e){
                throw e;
            }
        }else{

            try{
                List<IaPeriodoImputaciones> ias = periodoImputacionesRepository.getValidationStatusWithRTAndManager(fechaInicio,fechaFin,idManager,idRT);
                List<ValidadorDTO> listaValidadores = this.builderListValidators(ias, fechaInicio, fechaFin);
                return listaValidadores;
            }catch (Exception e){
                throw e;
            }
        }

    }

    /**
     * Devuelve las imputaciones de los empleados para que sean consultadas por un manager
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     * @param idProyectoList lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @return getMap(ias, horasJornadas, fechaInicio, fechaFin), método que te devuelve un mapa con las ias a proyectos y
     * las horas de las jornada entre fechaInicio y fechaFin
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de manager
     */
    @Override
    public Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryManager(List<Integer> idEmpleadoList,
                                                                                                Date fechaInicio,
                                                                                                Date fechaFin,
                                                                                                List<Integer> idProyectoList,
                                                                                                List<Integer> idUnidadEjecucionList)
            throws IntranetException, ParseException {

        //Se comprueba que se tienen los roles necesarios
        this.checkManagerPermissions();

        List<Float> horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);

        List<IaImputacionesProyectos> ias;

        if(idEmpleadoList.isEmpty()){

            EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();

            List<Integer> listIdCiaManager = new ArrayList<>();
            Integer idCiaManager = empleadoLogged.getIdCiaEmpleado(); //Id del manager
            listIdCiaManager.add(idCiaManager);

            idEmpleadoList = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(listIdCiaManager);
        }

        if (idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()){
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQuery(idEmpleadoList, fechaInicio, fechaFin);
        }
        else if (!idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()){
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProject(idEmpleadoList, fechaInicio, fechaFin, idProyectoList);
        }
        else if (idProyectoList.isEmpty()){
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idUnidadEjecucionList);
        }
        else {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProjectAndExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);
        }

        return getMap(ias, horasJornadas, fechaInicio, fechaFin);

    }

    /**
     * Devuelve las imputaciones de los empleados para que sean consultadas por un RT
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     * @param idProyectoList lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @return ias, lista de imputaciones de actividad de los empleados
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de manager
     */
    @Override
    public Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryRT(List<Integer> idEmpleadoList,
                                                                                               Date fechaInicio,
                                                                                               Date fechaFin,
                                                                                               List<Integer> idProyectoList,
                                                                                               List<Integer> idUnidadEjecucionList)
            throws IntranetException {

        //Se comprueba que se tienen los roles necesarios
        this.checkRTPermissions();

        List<Float> horasJornadas = calendarioRepository.findWorkingHoursBetweenDates(fechaInicio, fechaFin);

        List<IaImputacionesProyectos> ias;

        if(idEmpleadoList.isEmpty()){

            EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();

            List<Integer> listIdsProyectos;

            Integer idCiaRT = empleadoLogged.getIdCiaEmpleado(); //Id del RT

            listIdsProyectos = proyectoService.getProjectsIdsByIdRT(idCiaRT);

            idEmpleadoList = proyectoService.getAllEmployeesIdsByProjectsIds(listIdsProyectos);

        }

        // Distintas peticiones en función de los filtros seleccionados
        if (idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()){
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQuery(idEmpleadoList, fechaInicio, fechaFin);
        }
        else if (!idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()){
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProject(idEmpleadoList, fechaInicio, fechaFin, idProyectoList);
        }
        else if (idProyectoList.isEmpty()){
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idUnidadEjecucionList);
        }
        else {
            ias = imputacionesProyectosRepository.getActivityAllocationRequestQueryProjectAndExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);
        }

        return getMap(ias, horasJornadas, fechaInicio, fechaFin);

    }

    private Map<String, List<ImputacionesProyectoDTO>> getMap(List<IaImputacionesProyectos> imputacionesProyectos, List<Float> horasJornadas, Date fechaInicio, Date fechaFin){

        Map<String, List<ImputacionesProyectoDTO>> mapa = new HashMap<>();
        List<Pair<Float,Integer>> horasImputadas;
        List<String> fechaImputacion;
        Float horasTotales;
        EmpleadosIaDTO emp;
        ImputacionesProyectoDTO impDto;
        List<IaImputacionesHoras> horasImp;

        for(IaImputacionesProyectos imp : imputacionesProyectos){
            horasTotales = 0.0f;
            horasImputadas = new ArrayList<>();
            String clave = imp.getIdProyecto().toString();
            mapa.putIfAbsent(clave, new ArrayList<>());

            horasImp = imputacionesHorasRepository.getHorasImputadas(fechaInicio, fechaFin, imp.getIdTipoActividad(), imp.getPeriodoImputacion().getIdCiaEmpleado(), imp.getIdProyecto());
            fechaImputacion = imputacionesHorasRepository.getFechasImputacionByIdImputacionProyecto(fechaInicio, fechaFin, imp.getIdTipoActividad(), imp.getPeriodoImputacion().getIdCiaEmpleado(), imp.getIdProyecto());

            for(IaImputacionesHoras ih : horasImp){
                horasImputadas.add(new Pair(ih.getHorasImputadas(),ih.getImputacionProyecto().getPeriodoImputacion().getIdEstadoImputacion()));
                horasTotales += ih.getHorasImputadas();

            }

            emp = new EmpleadosIaDTO(imp.getPeriodoImputacion().getEmpleado().getIdCiaEmpleado(), imp.getPeriodoImputacion().getEmpleado().getNombre(),
                    imp.getPeriodoImputacion().getEmpleado().getPrimerApellido(), imp.getPeriodoImputacion().getEmpleado().getSegundoApellido(),
                    imp.getPeriodoImputacion().getEmpleado().getPuesto().getNombre(), imp.getPeriodoImputacion().getEmpleado().getOficina().getNombre(),
                    horasImputadas, imp.getTipoActividad().getNombre(), fechaImputacion, horasTotales);


            String nombreUE;
            if(imp.getProyecto().getIdUnidadEjecucion() == null)
                nombreUE = "Ninguna";
            else
                nombreUE = imp.getProyecto().getUnidadEjecucion().getNombre();

            impDto = new ImputacionesProyectoDTO(imp.getIdProyecto(),
                    imp.getProyecto().getCliente().getNombre(), imp.getProyecto().getNombre(),
                    nombreUE, emp, horasJornadas);

            if(!mapa.get(clave).contains(impDto))
                mapa.get(clave).add(impDto);
        }
        return mapa;
    }



    //////////////////////////////////////////////// Checks \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para comprobar si el empleado tiene rol de administrador
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkAdminPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de manager
     * @throws IntranetException cuando no tiene permisos de manager
     */
    private void checkManagerPermissions() throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_MANAGER.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not manager role or admin role ",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de Jefe Proyecto o de administrador
     * @throws IntranetException cuando no tiene permisos ni de Jefe Proyecto ni de administrador
     */
    private void checkRTPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not manager role or admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }
    /**
     * Método para comprobar si el empleado tiene rol de director o de administrador
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkDirectorOrAdminPermissions()throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.error("[{}] - User has not manager role or admin role",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /////////////////////////////////////////Migración////////////////////////////////////////////////////////

    /**
     * Servicio para iniciar la migración de imputaciones de V2. Para la migración se cogen los periodos de imputación
     * de 1 en 1 y para ese periodo se revisan los proyectos imputados y se migran y después las horas imputadas en ese
     * periodo. Este servicio genera un script SQL con los INSERTS necesarios para poder cargar los datos de imputaciones
     * antiguos en las nuevas tablas
     * Para poder ejecutar este servicio, es necesario que el empleado sea ADMINISTRADOR
     * @return 0 si la operación se completa sin excepciones
     * @throws IntranetException cuando el usuario no tiene autorización para iniciar la migración de los datos
     */
    @Override
    public Integer migrarDatosV2() throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();

        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null){
            log.info("[{}] - Employee has not admin role, can not start ias migration",userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }

        log.info("[{}] - Started migration of ias from V2",userLoggedIn);

        userLoggedIn = "FUTURE SPACE";

        long numeroPeriodos;
        try{

            Query query = entityManager.createNativeQuery("SELECT COUNT(*) FROM EM_PERIODO_IMPUTACIONES");

            numeroPeriodos = ((BigInteger)query.getSingleResult()).longValue();


        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

        log.info("[{}] - {} Regiters of ia periods",userLoggedIn,numeroPeriodos);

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
            pw.println("USE INTRANET_V3;");
            pw.println("START TRANSACTION;");

            //Date format para la fecha alta
            String pattern = "yyyy-MM-dd HH:mm:ss";
            DateFormat df = new SimpleDateFormat(pattern);
            StringBuilder queryBuilder;

            st.start();

            //Revisar periodo a periodo
            for (int indexPeriodo=0; indexPeriodo<30000; indexPeriodo++){

                queryBuilder = new StringBuilder();

                log.info("[{}] - Started IA {} of {}",userLoggedIn,indexPeriodo,numeroPeriodos);

                queryPeriodos.setMaxResults(1);
                queryPeriodos.setFirstResult(indexPeriodo);

                //Obtener un periodo, los datos del empleado y rellenar la tabla de IA_PERIODO_IMPUTACION

                periodo = queryPeriodos.getSingleResult();

                try{
                    queryBuilder.append(INSERT_PERIODO_IA).append(periodo.getId().getIdEmpleado())
                            .append(SEPARADOR).append(periodo.getId().getFechaInicio()).append(SEPARADOR)
                            .append(periodo.getId().getFechaFin()).append(SEPARADOR).append(this.getIdEstadoIa(periodo.getEstado()))
                            .append(SEPARADOR).append(Integer.parseInt(periodo.getUsuarioAlta())).append(SEPARADOR)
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
                    this.migrarProyectosImputados(periodo,pw,df,userLoggedIn);
                    //Migrar las horas imputadas
                    this.migrarHorasImputadas(periodo, pw, df, userLoggedIn);

                }catch (Exception e){
                    log.error("[{}] - Imputed period can not be migrated. Employee {}, date {} - {}",
                            userLoggedIn, periodo.getId().getIdEmpleado(),
                            periodo.getId().getFechaInicio(), periodo.getId().getFechaFin());
                    log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                    errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));

                }

                log.debug("[{}] - Period {} - {} ms",userLoggedIn,indexPeriodo,st.getTime());
            }
            pw.println("COMMIT;");

        }
        catch(Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
        }

        try {
            if (null != fichero)
                fichero.close();
            if (null != pw)
                pw.close();
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
        }

        log.debug("[{}] - Total elapsed time - {} ms",userLoggedIn,st.getTime());
        return 0;
    }

    /**
     * Método para migrar los proyectos imputados de un determinado periodo
     * @param periodo el objeto EmPeriodoImputaciones del modelo de v2
     * @param pw el objeto para escribir en el fichero
     * @param df el objeto para dar formato a las fechas de alta
     */
    public void migrarProyectosImputados(EmPeriodoImputaciones periodo, PrintWriter pw, DateFormat df, String userLoggedIn){

        TypedQuery<EmProyectosImputados> queryProyectos = entityManager.createQuery(
                "SELECT e FROM EmProyectosImputados AS e WHERE e.id.idEmpleado = '" + periodo.getId().getIdEmpleado().toString()
                        + "' AND e.id.fechaInicio ='" + periodo.getId().getFechaInicio().toString() + "' AND e.id.fechaFin =' " +
                        periodo.getId().getFechaFin().toString() + "'",EmProyectosImputados.class);

        List<EmProyectosImputados> proyectosImputados;
        //Date format para la fecha alta

        proyectosImputados = queryProyectos.getResultList();
        log.info("[{}] - {} imputed projects",userLoggedIn, proyectosImputados.size());

        List<Integer> tiposActividad;
        TypedQuery<Integer> queryImputacionesHoras;

        StringBuilder queryBuilder = new StringBuilder();
        queryBuilder.append(INSERT_IA_PROYECTO);

        for (EmProyectosImputados proyectoImputado: proyectosImputados) {

            queryImputacionesHoras = entityManager.createQuery(
                "SELECT DISTINCT e.id.idTipoActividad FROM EmImputacionesHoras AS e WHERE e.id.idEmpleado = '" +
                        proyectoImputado.getId().getIdEmpleado().toString() + "' AND e.id.fechaInicio='" +
                        proyectoImputado.getId().getFechaInicio().toString() + "' AND e.id.fechaFin=' " +
                        proyectoImputado.getId().getFechaFin().toString() + "' AND e.id.idProyecto= '" +
                        proyectoImputado.getId().getIdProyecto()+ " '",Integer.class);

            tiposActividad = queryImputacionesHoras.getResultList();


            for (Integer tipoActividad: tiposActividad){

                try{
                    Integer usuarioAlta = Integer.parseInt(proyectoImputado.getUsuarioAlta());
                    queryBuilder.append("((SELECT @idPeriodo)").append(",'")
                            .append(proyectoImputado.getId().getIdProyecto()).append(SEPARADOR)
                            .append(tipoActividad).append(SEPARADOR).append(this.getIdEstadoIa(proyectoImputado.getEstado()))
                            .append("',");

                    if (proyectoImputado.getObservaciones()==null){
                        queryBuilder.append(" NULL,");
                    }else{
                        queryBuilder.append("'").append(proyectoImputado.getObservaciones()).append("',");
                    }

                    if (proyectoImputado.getIdEmpleadoValidador()==null){
                        queryBuilder.append(" NULL,");
                    }else {
                        queryBuilder.append("'").append(proyectoImputado.getIdEmpleadoValidador()).append("',");
                    }
                    queryBuilder.append("'").append(df.format(proyectoImputado.getFechaAlta())).append(SEPARADOR)
                            .append(usuarioAlta).append(SEPARADOR)
                            .append(FUTURE_SPACE_ID_CIA).append(CURRENT_TIMESTAMP).append(",");

                }catch (Exception e){
                    log.error("[{}] - Imputed project can not be migrated. Employee {}, date {} - {}, project {}",
                            userLoggedIn, proyectoImputado.getId().getIdEmpleado(),
                            proyectoImputado.getId().getFechaInicio(), proyectoImputado.getId().getFechaFin(),
                            proyectoImputado.getId().getIdProyecto());
                    log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                    errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));

                }

            }
        }
        if (queryBuilder.toString().length()==INSERT_IA_PROYECTO.length()){
            return;
        }

        queryBuilder.replace(queryBuilder.length()-1,queryBuilder.length(),";");
        pw.println(queryBuilder);

    }

    /**
     * Método para migrar las horas imputadas de un determinado periodo
     * @param periodo el objeto EmPeriodoImputaciones del modelo de v2
     * @param pw el objeto para escribir en el fichero
     * @param df el objeto para dar formato a las fechas de alta
     */
    public void migrarHorasImputadas(EmPeriodoImputaciones periodo, PrintWriter pw, DateFormat df,
                              String userLoggedIn){
        TypedQuery<EmImputacionesHoras> queryHoras = entityManager.createQuery(
                "SELECT e FROM EmImputacionesHoras AS e WHERE e.id.idEmpleado = '" + periodo.getId().getIdEmpleado().toString()
                        + "' AND e.id.fechaInicio ='" + periodo.getId().getFechaInicio().toString() + "' AND e.id.fechaFin =' " +
                        periodo.getId().getFechaFin().toString() + "'",EmImputacionesHoras.class);

        List<EmImputacionesHoras> horasImputadas;

        horasImputadas = queryHoras.getResultList();
        log.info("[{}] - {} imputed hours",userLoggedIn, horasImputadas.size());

        StringBuilder queryBuilder = new StringBuilder();
        queryBuilder.append(INSERT_HORAS_IA);

        for (EmImputacionesHoras imputacionHora: horasImputadas) {

            try {

                Integer usuarioAlta = Integer.parseInt(imputacionHora.getUsuarioAlta());

                queryBuilder.append("((SELECT idImputacionProyecto FROM IA_IMPUTACIONES_PROYECTO WHERE idPeriodoImputacion =")
                .append("(SELECT @idPeriodo) ").append("AND idProyecto =").append(imputacionHora.getId().getIdProyecto())
                .append(" AND idTipoActividad =").append(imputacionHora.getId().getIdTipoActividad()).append("),'")
                .append(imputacionHora.getId().getFechaActividad()).append(SEPARADOR).append(imputacionHora.getNumeroHoras())
                .append(SEPARADOR).append(usuarioAlta).append(SEPARADOR)
                .append(df.format(imputacionHora.getFechaAlta())).append(SEPARADOR).append(FUTURE_SPACE_ID_CIA)
                .append(CURRENT_TIMESTAMP).append(",");


            }catch (Exception e){
                log.error("[{}] - Imputed hours can not be migrated. Employee {}, date {}, project {}, activity {} ",
                        userLoggedIn, imputacionHora.getId().getIdEmpleado(),
                        imputacionHora.getId().getFechaActividad(), imputacionHora.getId().getIdProyecto(),
                        imputacionHora.getId().getIdTipoActividad());
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));

            }

        }
        if (queryBuilder.toString().length()==INSERT_HORAS_IA.length()){
            return;
        }
        queryBuilder.replace(queryBuilder.length()-1,queryBuilder.length(),";");
        pw.println(queryBuilder);

    }

    private Integer getIdEstadoIa(String estado){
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
