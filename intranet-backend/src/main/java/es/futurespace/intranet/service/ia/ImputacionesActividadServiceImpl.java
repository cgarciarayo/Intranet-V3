package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.*;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.ImputacionesActividadRepository;
import es.futurespace.intranet.repository.ia.ImputacionesDiaRepository;
import es.futurespace.intranet.repository.ia.ImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.TiposActividadRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.ProyectoServiceImpl;
import es.futurespace.intranet.utils.logging.FsLogManager;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.math.BigDecimal;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

import static es.futurespace.intranet.exception.ErroresEnum.UNAUTHORIZED_ROL;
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

    private final ImputacionesActividadRepository imputacionesActividadRepository;
    private final PeriodoImputacionesRepository periodoImputacionesRepository;
    private final ImputacionesProyectosRepository imputacionesProyectosRepository;
    private final ImputacionesDiaRepository imputacionesDiaRepository;
    private final EmpleadosRepository empleadosRepository;
    private final ProyectoRepository proyectosRepository;
    private final CalendarioRepository calendarioRepository;
    private final ProyectoServiceImpl proyectoService;

    @Autowired
    public ImputacionesActividadServiceImpl(EntityManager entityManager, ImputacionesActividadRepository imputacionesActividadRepository, PeriodoImputacionesRepository periodoImputacionesRepository, ImputacionesProyectosRepository imputacionesProyectosRepository, ImputacionesDiaRepository imputacionesDiaRepository, EmpleadosRepository empleadosRepository, ProyectoRepository proyectosRepository, TiposActividadRepository tiposActividadRepository, CalendarioRepository calendarioRepository, ProyectoServiceImpl proyectoService) {
        this.entityManager = entityManager;
        this.imputacionesActividadRepository = imputacionesActividadRepository;
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.imputacionesDiaRepository = imputacionesDiaRepository;
        this.empleadosRepository = empleadosRepository;
        this.proyectosRepository = proyectosRepository;
        this.calendarioRepository = calendarioRepository;
        this.proyectoService = proyectoService;
    }


    public List<Object> getProductivityReportOnDateRange(Date fechaInicio, Date fechaFin,
                                                                    List<Integer> idsCiaEmpleados,
                                                                    List<Integer> idsProyectos,
                                                                    List<Integer> idsUnidadesEjecucion,
                                                                    boolean conActividad,
                                                                    List<Integer> idsTiposActividad){


        InformesProductividadDTO informe = new InformesProductividadDTO();
        List<Object> informes = new ArrayList<>();

        List<IaImputacionesActividad> imputacionesEmpleado = new ArrayList<>();


        List<ImputacionesSemanalesDTO> imputacionesSemanalesEmpleado = new ArrayList<>();

        List<ImputacionesMesDTO> imputacionesMesEmpleado = new ArrayList<>();
        ImputacionesMesDTO imputacionMes = new ImputacionesMesDTO();

        // Calcula cuántos meses hay de diferencia entres las fechas de la consulta
        calculateMonthsDifference(fechaInicio,fechaFin);

        // Obtiene la fecha de inicio de los meses a calcular
        calcularMesesConsultar(fechaInicio);

        // TODO: cambiar a query dinámica ya que se puede filtrar por proyectos y por unidades de ejecución a la vez
        if(!idsUnidadesEjecucion.isEmpty()){
            idsProyectos = proyectosRepository.getActiveProjectsIdOnDateRangeByExecutionsUnitId
                    (fechaInicio,fechaFin,idsUnidadesEjecucion);
        }

        // Obtiene los empleados que  han imputado en el rango de fechas de la consulta
        getEmployeesOrCompanyIdsFromActivityReportsOnDateRange
                (fechaInicio,fechaFin,idsCiaEmpleados,idsProyectos,idsTiposActividad,OBTENER_EMPLEADOS);

        //
        runCalculatedMonths(idsCiaEmpleados, idsProyectos, idsTiposActividad, imputacionesEmpleado,
                            imputacionesSemanalesEmpleado, imputacionMes);

        // Genera el informe por empleado con los datos recogidos y lo añade a lista
        createAndAddInformToList(informe, informes, imputacionesMesEmpleado);

        // Reinicializa las variables utilizadas en el proceso
        resetVariables();

        return informes;
    }

    @Override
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
    }

    public List<List<IaImputacionesDia>> getIARechazada(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin) {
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
    }

    public Boolean saveIA(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Integer idEstado, List<BigDecimal> idProyecto,
                          List<BigDecimal> tipoActividad, List<BigDecimal> idEstadoImputacion, List<BigDecimal> idImputacionProyecto, List<BigDecimal> L, List<BigDecimal> M, List<BigDecimal> X,
                          List<BigDecimal> J, List<BigDecimal> V) {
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
                }
                else {
                    // Si ya existen registros (se está modificando la IA) se actualizan los campos necesarios
                    periodoImputacionesRepository.updateIdEstado(periodoImputaciones.getIdPeriodoImputacion(), idEstado);
                    imputacionesProyectosRepository.updateTipoActividad(imputacionesProyectos.getIdImputacionProyecto(),
                            tipoActividad.get(i).intValueExact(), idEstadoImputacion.get(i).intValueExact());

                    List<IaImputacionesDia> idsImputacion = imputacionesDiaRepository.getImputedHoursByImputacionProyecto(imputacionesProyectos.getIdImputacionProyecto());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(4).getIdImputacion(), L.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(3).getIdImputacion(), M.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(2).getIdImputacion(), X.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(1).getIdImputacion(), J.get(i),
                            new Date(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia());

                    imputacionesDiaRepository.updateHorasImputadas(idsImputacion.get(0).getIdImputacion(), V.get(i),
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
            List<Date> fechasInicio = new ArrayList<>();
            List<Date> fechasInicioFullSize = new ArrayList<>();

            Calendar cal = Calendar.getInstance();
            cal.setTime(fechaInicio);
            int semanaInicio = cal.get(Calendar.WEEK_OF_YEAR);
            cal.setTime(fechaFin);
            int semanaFin = cal.get(Calendar.WEEK_OF_YEAR);
            int semanas = semanaFin - semanaInicio;
            int j = 0;

            EmEmpleados empleado0 = periodoImputaciones.get(0).getEmpleado();
            for (IaPeriodoImputaciones periodoImputacion : periodoImputaciones) {
                if (periodoImputacion.getIdCiaEmpleado().equals(empleado0.getIdCiaEmpleado())) {
                    estados.add(periodoImputacion.getIdEstadoImputacion());
                    fechasInicio.add(periodoImputacion.getFechaInicio());
                } else {
                    j = 0;
                    for (int i = semanaInicio - 1; i < semanas + semanaInicio - 1; i++) {
                        cal.set(Calendar.WEEK_OF_YEAR, i);
                        if (j < fechasInicio.size() && fechasInicio.get(j).equals(this.addOneDay(new Date(cal.getTime().getTime())))) {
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
                    fechasInicio = new ArrayList<>();
                    fechasInicioFullSize = new ArrayList<>();
                }
            }
            j = 0;
            for (int i = semanaInicio - 1; i < semanas + semanaInicio - 1; i++) {
                cal.set(Calendar.WEEK_OF_YEAR, i);
                if (j < fechasInicio.size() && fechasInicio.get(j).equals(this.addOneDay(new Date(cal.getTime().getTime())))) {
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

    private void createAndAddInformToList(InformesProductividadDTO informe, List<Object> informes,
                                          List<ImputacionesMesDTO> imputacionesMesEmpleado) {
        try{
            for(EmEmpleados empleado: empleadosConImputacion){

                for(ImputacionesMesDTO imputacionMesAux: imputacionesMes){

                    if(empleado.getIdCiaEmpleado().equals(imputacionMesAux.getIdCiaEmpleado())){

                        imputacionesMesEmpleado.add(imputacionMesAux);

                    }
                }


                informe.setMesesImputados(imputacionesMesEmpleado);
                informe.setEmpleado(empleado);

                informes.add(informe);

                imputacionesMesEmpleado = new ArrayList<>();
                informe = new InformesProductividadDTO();
            }
        } catch (Exception e){
            log.error("error on create or add inform to list", e);
            throw e;
        }
    }

    private void runCalculatedMonths(List<Integer> idsCiaEmpleados, List<Integer> idsProyectos,
                                     List<Integer> idsTiposActividad, List<IaImputacionesActividad> imputacionesEmpleado,
                                     List<ImputacionesSemanalesDTO> imputacionesSemanalesEmpleado,
                                     ImputacionesMesDTO imputacionMes) {

        // Recorre los meses a calcular
        for(LocalDate mes: mesesConsultar){

            // Almacena el nombre del mes en español
            nombreMes = mes.getMonth().getDisplayName(TextStyle.FULL, new Locale("es","ES"));

            // Calcula la semanas laborales dl mes que está calculando
            calculateMonthWorkWeeks(Date.valueOf(mes));

            // genera el id del mes
            getMonthId(mes);

            runCalculatedWeeks(idsCiaEmpleados, idsProyectos, idsTiposActividad, imputacionesEmpleado);
            semanasConsultar = new ArrayList<>();

            // Fecha de inicio y fin del mes que está calculando
            Date fechaInicioMes = Date.valueOf(mes);
            Date fechaFinMes = Date.valueOf(mes.plusMonths(1).minusDays(1));

             // Obtiene los ids Cia de los empleados que han imputado en el mes que está calculando
            getEmployeesOrCompanyIdsFromActivityReportsOnDateRange(fechaInicioMes,fechaFinMes, idsCiaEmpleados,
                    idsProyectos, idsTiposActividad,OBTENER_IDS_CIA);

            /* Recorre los ids de los empleados que han imputado para el mes que está calculando y les
             asocia las imputaciones semanales de dicho mes
             */
            for(Integer idCiaEmpleado : idsCiaEmpleadosConImputacion){

                for(ImputacionesSemanalesDTO imputacionSemanal: imputacionesSemanales){

                    if (idCiaEmpleado.equals(imputacionSemanal.getIdCiaEmpleado())
                            && imputacionSemanal.getIdMes().equals(idMes)){
                        imputacionesSemanalesEmpleado.add(imputacionSemanal);
                    }
                }


                imputacionMes.setIdMes(idMes);
                imputacionMes.setNombre(nombreMes);
                imputacionMes.setIdCiaEmpleado(idCiaEmpleado);
                imputacionMes.setImputacionesMes(imputacionesSemanalesEmpleado);

                // Añade las imputaciones del mes
                imputacionesMes.add(imputacionMes);

                // Resetea las variables de que almacenan los datos del empleado que había calculado
                imputacionesSemanalesEmpleado = new ArrayList<>();
                imputacionMes = new ImputacionesMesDTO();


            }

            // Resetea las variables del mes
            idMes=0;
            nombreMes="";
        }
    }

    private void runCalculatedWeeks(List<Integer> idsCiaEmpleados, List<Integer> idsProyectos,
                                    List<Integer> idsTiposActividad, List<IaImputacionesActividad> imputacionesEmpleado) {

        List<IaImputacionesActividad> imputacionesActividad;
        List<Integer> idsProyectosImputados;

        try{
            for(String semana: semanasConsultar){

                idSemana++;
                String[] fechas = semana.split("/");

                // TODO: crear la excepción
//                if (null == fechas[0] || null == fechas[1])
//                    throw new IntranetException(ErroresEnum.InvalidDates);

                Date fechaInicioSemana = Date.valueOf(fechas[0]);
                Date fechaFinSemana = Date.valueOf(fechas[1]);



                imputacionesActividad = getActivityReportsOnDateRange
                        (fechaInicioSemana,fechaFinSemana, idsCiaEmpleados, idsProyectos, idsTiposActividad);


                getEmployeesOrCompanyIdsFromActivityReportsOnDateRange
                        (fechaInicioSemana,fechaFinSemana, idsCiaEmpleados, idsProyectos, idsTiposActividad,2);


                for(Integer idCiaEmpleadoConImputacion: idsCiaEmpleadosConImputacion){

                    for(IaImputacionesActividad imputaciones: imputacionesActividad){
                        if (imputaciones.getIdCiaEmpleado().equals(idCiaEmpleadoConImputacion)) {
                            imputacionesEmpleado.add(imputaciones);
                        }
                    }

                    idsProyectosImputados = imputacionesActividadRepository.getImputedProjectsIdsOndateRangeByIdCiaEmpleado
                            (idCiaEmpleadoConImputacion, fechaInicioSemana, fechaFinSemana);


                    calculateTotalHoursPerWeekByProjectId(idCiaEmpleadoConImputacion, idsProyectosImputados,
                                                            imputacionesEmpleado);
                }

                idsCiaEmpleadosConImputacion = new ArrayList<>();
                idSemanaMes = 0;

            }
        } catch (Exception e){
            log.error("error getting weekly calculations", e);
            throw e;
        }
    }

    private void calculateTotalHoursPerWeekByProjectId(Integer idCiaEmpleado,
                                                       List<Integer> idsProyectosImputados,
                                                       List<IaImputacionesActividad> imputacionesSemana){

        ImputacionesSemanalesDTO imputacionSemanal = new ImputacionesSemanalesDTO();
        BigDecimal horasTotales= new BigDecimal(0);
        int contador = 0;

        try{

            for (Integer idProyecto: idsProyectosImputados){

                for(IaImputacionesActividad imputacion: imputacionesSemana){

                    if (imputacion.getIdProyecto().equals(idProyecto)
                            && idCiaEmpleado.equals(imputacion.getIdCiaEmpleado())){

                        horasTotales= horasTotales.add(imputacion.getNumeroHoras());

                        if(contador<1){

                            String nombreUnidadEjecucion="";
                            if(imputacion.getIdProyecto() != 0){
                                nombreUnidadEjecucion = imputacion.getProyecto().getUnidadEjecucion().getNombre();
                            }

                            String idProyectoPadre = "-";
                            if(imputacion.getProyecto().getIdProyectoPadre() != null){
                                idProyectoPadre = (imputacion.getProyecto().getIdProyectoPadre()).toString();
                            }

                            UUID uuid = UUID.randomUUID();

                            imputacionSemanal.setUuid(uuid);
                            imputacionSemanal.setIdSemana(idSemana);
                            imputacionSemanal.setIdMes(idMes);
                            imputacionSemanal.setIdCiaEmpleado(imputacion.getIdCiaEmpleado());
                            imputacionSemanal.setUnidadEjecucion(nombreUnidadEjecucion);
                            imputacionSemanal.setIdProyectoPadre(idProyectoPadre);
                            imputacionSemanal.setIdProyecto(imputacion.getIdProyecto());
                            imputacionSemanal.setProyecto(imputacion.getProyecto().getNombre());
                            imputacionSemanal.setCliente(imputacion.getProyecto().getCliente().getNombre());
                            imputacionSemanal.setActividad(imputacion.getActividad().getNombre());
                            contador++;
                        }
                    }
                }

                imputacionSemanal.setHorasTotalSemana(horasTotales);
                imputacionesSemanales.add(imputacionSemanal);
                imputacionSemanal= new ImputacionesSemanalesDTO();
                horasTotales = new BigDecimal(0);
                contador = 0;
            }
        } catch (Exception e){
            log.error("error calculating total hours per week",e);
            throw e;
        }

    }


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

    private void calculateMonthsDifference(Date fechaInicio, Date fechaFin){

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
        } catch (Exception e) {
            log.error("",e);
        }
    }

    private void calcularMesesConsultar(Date fechaInicio){

        LocalDate mes = fechaInicio.toLocalDate();
        LocalDate mesSiguiente;

        mesesConsultar.add(mes);

        for (int i=mesesDiferencia; i>0;i--){

            mesSiguiente= mes.plusMonths(1);
            mes = mesSiguiente;

            mesesConsultar.add(mesSiguiente);
        }

        log.info("fechas de consulta: {}",mesesConsultar);
    }

    //TODO: Cambiar cálculo de semanas a 7 días
    private void calculateMonthWorkWeeks(Date mesConsulta){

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

        log.info(" calculated weeks per month: {}",semanasConsultar);

    }

    private void getMonthId(LocalDate fechaConsultada){
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyyMM");
        idMes = Integer.parseInt(fechaConsultada.format(formato));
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
            ias = imputacionesActividadRepository.getActivityAllocationRequestByIdsManager(idManagerList, fechaInicio, fechaFin);
        }
        else if (!idRTList.isEmpty()){
            ias = imputacionesActividadRepository.getIAsByIdsRT(idRTList, fechaInicio, fechaFin);
        }
        else if (!idUnidadEjecucionList.isEmpty()){
            ias = imputacionesActividadRepository.getIAsByExecutionUnit(idUnidadEjecucionList, fechaInicio, fechaFin);
        }
        else if(idEmpleadoList.isEmpty()) {
            idEmpleadoList = empleadosRepository.getAllIdCiaEmpleadoActive();
            ias = imputacionesActividadRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
        }
        else {
            ias = imputacionesActividadRepository.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin);
        }

        return getMap(ias, horasJornadas, fechaInicio, fechaFin);

    }
            //// CONSULTA DE ESTADOS DE VALIDACIONES ///////
    /** Consulta el estado de las validaciones de las IAs
     * dependiendo de los parámetros que se le pasen realizará una consulta u otra
     * @Param fechaInicio desde donde empezamos a buscar
     * @Param fechaFin donde terminamos de buscar
     * @Param idManager una lista con los id del empleado para buscar donde es manager
     * @Param idRT una lista con los id del empleado para buscar donde es RT
     * **/
    @Override
    public List<ValidadorDTO> getValidations(Date fechaInicio, Date fechaFin, List<Integer> idManager, List<Integer> idRT) {

        List<ValidadorDTO> listaValidadores = new ArrayList<>();
        if(idManager.isEmpty() && idRT.isEmpty()){
            try{
                List<IaPeriodoImputaciones> ias = periodoImputacionesRepository.getValidationsStatus(fechaInicio, fechaFin);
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
                    }//comprobamos si no existe el validador en la lista para no repetirlo
                    if(listaValidadores.contains(validador) == false) {
                        listaValidadores.add(validador);
                    }
                }

                return listaValidadores;
            }catch (Exception e){
                throw e;
            }
        }else if(idRT.isEmpty()){

            try{
                List<IaPeriodoImputaciones> ias = periodoImputacionesRepository.getValidationStatusWithManager(fechaInicio, fechaFin,idManager);
                /**
                for(IaPeriodoImputaciones periodo : ias){
                    ValidadorDTO validador = new ValidadorDTO();
                    List<PeriodoDTO> listaFechas = new ArrayList<>();
                    validador.setCodEmp(periodo.getValidador().getIdCiaEmpleado());
                    validador.setNombre(periodo.getValidador().getNombre() + periodo.getValidador().getPrimerApellido() + periodo.getValidador().getSegundoApellido());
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
                    listaValidadores.add(validador);
                } **/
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
                    }//comprobamos si no existe el validador en la lista para no repetirlo
                    if(listaValidadores.contains(validador) == false) {
                        listaValidadores.add(validador);
                    }
                }

                return listaValidadores;
            }catch (Exception e){
                throw e;
            }

        }else if(idManager.isEmpty()){

            try{
                List<IaPeriodoImputaciones> ias = periodoImputacionesRepository.getValidationStatusWithRT(fechaInicio, fechaFin, idRT);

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
                    }//comprobamos si no existe el validador en la lista para no repetirlo
                    if(listaValidadores.contains(validador) == false) {
                        listaValidadores.add(validador);
                    }
                }

                return listaValidadores;
            }catch (Exception e){
                throw e;
            }
        }else{

            try{
                List<IaPeriodoImputaciones> ias = periodoImputacionesRepository.getValidationStatusWithRTAndManager(fechaInicio,fechaFin,idManager,idRT);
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
                    }//comprobamos si no existe el validador en la lista para no repetirlo
                    if(listaValidadores.contains(validador) == false) {
                        listaValidadores.add(validador);
                    }
                }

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
     * @return ias, lista de imputaciones de actividad de los empleados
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
            ias = imputacionesActividadRepository.getActivityAllocationRequestQuery(idEmpleadoList, fechaInicio, fechaFin);
        }
        else if (!idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()){
            ias = imputacionesActividadRepository.getActivityAllocationRequestQueryProject(idEmpleadoList, fechaInicio, fechaFin, idProyectoList);
        }
        else if (idProyectoList.isEmpty()){
            ias = imputacionesActividadRepository.getActivityAllocationRequestQueryExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idUnidadEjecucionList);
        }
        else {
            ias = imputacionesActividadRepository.getActivityAllocationRequestQueryProjectAndExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);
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
            ias = imputacionesActividadRepository.getActivityAllocationRequestQuery(idEmpleadoList, fechaInicio, fechaFin);
        }
        else if (!idProyectoList.isEmpty() && idUnidadEjecucionList.isEmpty()){
            ias = imputacionesActividadRepository.getActivityAllocationRequestQueryProject(idEmpleadoList, fechaInicio, fechaFin, idProyectoList);
        }
        else if (idProyectoList.isEmpty()){
            ias = imputacionesActividadRepository.getActivityAllocationRequestQueryExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idUnidadEjecucionList);
        }
        else {
            ias = imputacionesActividadRepository.getActivityAllocationRequestQueryProjectAndExecutionUnit(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);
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

            horasImp = imputacionesActividadRepository.getHorasImputadas(fechaInicio, fechaFin, imp.getIdTipoActividad(), imp.getPeriodoImputacion().getIdCiaEmpleado(), imp.getIdProyecto());
            fechaImputacion = imputacionesActividadRepository.getFechasImputacionByIdImputacionProyecto(fechaInicio, fechaFin, imp.getIdTipoActividad(), imp.getPeriodoImputacion().getIdCiaEmpleado(), imp.getIdProyecto());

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
            log.error("[{}] - User has not manager role or admin role",userLoggedIn);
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

}
