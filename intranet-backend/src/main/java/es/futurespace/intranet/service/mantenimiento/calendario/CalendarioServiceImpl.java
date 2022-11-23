package es.futurespace.intranet.service.mantenimiento.calendario;

import es.futurespace.intranet.cache.onstartup.CalendarioOnStartUpCache;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.entity.mantenimiento.calendario.CtTiposDia;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.TiposJornadasRepository;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;

@Service
public class CalendarioServiceImpl implements CalendarioService {

    private static final Logger log = FsLogManager.getLogger(CalendarioServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private static final Integer ID_OFICINA_MADRID = 1;
    private static final Integer ID_OFICINA_CUENCA = 2;
    private static final Integer ID_DIA_FUTURE = 1;
    private static final String NOMBRE_JORNADA_NORMAL = "Jornada Normal";
    private static final String NOMBRE_JORNADA_INTENSIVA = "Jornada Intensiva";
    private static final String NOMBRE_JORNADA_REDUCIDA = "Jornada Reducida";

    private static final String NOMBRE_DIA_FUTURE = "Dia Future";
    private static final String NOMBRE_DIA_FESTIVO = "Dia Festivo";


    private final CalendarioRepository calendarioRepository;
    private final TiposJornadasRepository tiposJornadasRepository;
    private final CalendarioVacacionesRepository calendarioVacacionesRepository;
    private final PeriodosVacacionesRepository periodosVacacionesRepository;


    @Autowired
    public CalendarioServiceImpl(CalendarioRepository calendarioRepository,
                                 TiposJornadasRepository tiposJornadasRepository,
                                 CalendarioVacacionesRepository vacacionesDatosGeneralesRepository,
                                 PeriodosVacacionesRepository periodosVacacionesRepository) {
        this.calendarioRepository = calendarioRepository;
        this.tiposJornadasRepository = tiposJornadasRepository;
        this.calendarioVacacionesRepository = vacacionesDatosGeneralesRepository;
        this.periodosVacacionesRepository = periodosVacacionesRepository;
    }


    /**
     * Devuelve una lista de objetos calendario correspondientes a la oficina y al año especificados
     *
     * @param idOffice identificador de la oficina
     * @param year     año del que se quiere obtener el calendario
     * @return List<CaCalendarios> lista de objetos calendario correspondientes al año y la oficina
     * @throws IntranetException INVALID_OFFICE, INVALID_YEAR
     */
    @Override
    public List<CaCalendarios> getCalendarByIdOfficeAndYear(Integer idOffice, Integer year) throws IntranetException {
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info("[{}] Getting calendar of the office with id {} for the year {}", userLoggedIn, idOffice, year);

        try {
            // Validaciones
            validateIdOffice(idOffice, userLoggedIn);
            validateYear(year, userLoggedIn);

            return calendarioCache.findCalendarByOfficeAndYear(idOffice, year);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve una lista con los tipos de jornada correspondientes a la oficina y el periodo de su aplicacion
     *
     * @param idOffice identificador de la oficina
     * @param year     periodo en el que se aplica el tipo de jornada
     * @return List<CaTiposJornadas>
     * @throws IntranetException INVALID_OFFICE, INVALID_YEAR
     */
    public List<CaTiposJornadas> getWorkdayTypesByIdOfficeAndYear(Integer idOffice, Integer year) throws IntranetException {
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info("[{}] Getting workday types of the office with id {} for the year {}", userLoggedIn, idOffice, year);

        try {
            // Validaciones
            validateIdOffice(idOffice, userLoggedIn);
            validateYear(year, userLoggedIn);

            return calendarioCache.findWorkdayTypesByIdOfficeAndYear(idOffice, year);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve el objeto de tipo CaCalendariosVacaciones correspondiente al id de oficina y el año de entrada
     *
     * @param idOffice identificador de la oficina
     * @param year     año
     * @return CaCalendariosVacaciones objeto correspondiente al idOffice y al year
     * @throws IntranetException INVALID_OFFICE, INVALID_YEAR
     */
    @Override
    public CaCalendariosVacaciones getVacationDataByIdOfficeAndYear(Integer idOffice, Integer year) throws IntranetException {
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info("[{}] Getting vacation data of the office with id {} for the year {}", userLoggedIn, idOffice, year);

        try {
            // Validaciones
            validateIdOffice(idOffice, userLoggedIn);
            validateYear(year, userLoggedIn);

            return calendarioCache.findVacationCalendarByYear(year);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Crea o actualiza los tipos de jornada de la lista de entrada
     *
     * @param tipoJornadasList lista con los tipos de jornada a crear/actualizar
     * @return List<CaTiposJornadas> lista con los tipos de jornada actualizados/creados
     * @throws IntranetException INVALID_WORKDAY_TYPE, INVALID_YEAR, INVALID_OFFICE si no se pudo validar tipoJornada
     */
    @Override
    public List<CaTiposJornadas> saveOrUpdateWorkdayTypes(List<CaTiposJornadas> tipoJornadasList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            List<CaTiposJornadas> resultList = new ArrayList<>();

            for (CaTiposJornadas tipoJornada : tipoJornadasList) {
                validateWorkdayType(tipoJornada, userLoggedIn);

                CaTiposJornadas tipoJornadaAux = calendarioCache.findWorkdayTypeByIdOfficeYearAndName(
                        tipoJornada.getIdOficina(), tipoJornada.getPeriodoAplicacion(), tipoJornada.getNombre());

                if (tipoJornadaAux == null) {
                    tipoJornadaAux = new CaTiposJornadas();
                    tipoJornadaAux.setNombre(tipoJornada.getNombre());
                    tipoJornadaAux.setHoras(tipoJornada.getHoras().setScale(2, RoundingMode.DOWN));
                    tipoJornadaAux.setPeriodoAplicacion(tipoJornada.getPeriodoAplicacion());
                    tipoJornadaAux.setIdOficina(tipoJornada.getIdOficina());
                    tipoJornadaAux.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                    log.info("[{}] Saving workday type: {}", userLoggedIn, tipoJornadaAux);

                    resultList.add(tiposJornadasRepository.saveAndFlush(tipoJornadaAux));

                    log.info("[{}] Workday type saved successfully. Returning {}", userLoggedIn, resultList.get(resultList.size() - 1));
                } else {
                    tipoJornadaAux.setHoras(tipoJornada.getHoras().setScale(2, RoundingMode.DOWN));
                    tipoJornadaAux.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                    log.info("[{}] Updating workday type: {}", userLoggedIn, tipoJornadaAux);

                    tiposJornadasRepository.updateHoursById(
                            tipoJornadaAux.getIdTipoJornada(),
                            tipoJornadaAux.getHoras(),
                            tipoJornadaAux.getIdCiaUsuarioModi());

                    resultList.add(tipoJornadaAux);

                    log.info("[{}] Workday type updated successfully. Returning {}", userLoggedIn, tipoJornadaAux);
                }
            }

            calendarioCache.reconfigure();

            return resultList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Guarda o actualiza la fecha de caducidad y los dias de vacaciones en caso de que la operación sea valida
     *
     * @param datosVacaciones Objeto CaCalendariosVacaciones con los datos de fecha de caducidad y dias de vacaciones
     * @return CaCalendariosVacaciones nuevo objeto creado/actualizado
     * @throws IntranetException NULL_ENTITY, INVALID_EXPIRATION_DATE, INVALID_VACATION_DAYS, OUT_OF_DATE_OPERATION
     */
    @Override
    public CaCalendariosVacaciones saveOrUpdateVacationData(CaCalendariosVacaciones datosVacaciones) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();

            /* Comprobamos si el objeto es null */
            if (datosVacaciones == null || datosVacaciones.getPeriodoAplicacion() == null) {
                log.error("[{}] Vacation data is null or has non nullable params null. Throwing {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_VACATION_DATA);
            }

            CaCalendariosVacaciones datosVacacionesAux = calendarioCache.findVacationCalendarByYear(
                    datosVacaciones.getPeriodoAplicacion());

            validateVacationData(datosVacaciones, datosVacacionesAux, userLoggedIn);

            if (datosVacaciones.getDiasVacaciones() != null || datosVacaciones.getFechaCaducidad() != null) {
                if (datosVacacionesAux == null) {
                    datosVacacionesAux = new CaCalendariosVacaciones();
                    datosVacacionesAux.setPeriodoAplicacion(datosVacaciones.getPeriodoAplicacion());
                    datosVacacionesAux.setDiasVacaciones(datosVacaciones.getDiasVacaciones());
                    datosVacacionesAux.setFechaCaducidad(datosVacaciones.getFechaCaducidad());

                    log.info("[{}] Saving vacation data: {}", userLoggedIn, datosVacacionesAux);

                    calendarioVacacionesRepository.saveAndFlush(datosVacacionesAux);

                    log.info("[{}] Workday type saved successfully", userLoggedIn);
                } else {
                    log.info("[{}] Updating vacation data. Old: {}, New: {}",
                            userLoggedIn, datosVacacionesAux, datosVacaciones);

                    if (datosVacaciones.getDiasVacaciones() != null) {
                        datosVacacionesAux.setDiasVacaciones(datosVacaciones.getDiasVacaciones());
                        calendarioVacacionesRepository.updateVacationDaysByYear(
                                datosVacaciones.getPeriodoAplicacion(),
                                datosVacaciones.getDiasVacaciones());
                    }
                    if (datosVacaciones.getFechaCaducidad() != null) {
                        datosVacacionesAux.setFechaCaducidad(datosVacaciones.getFechaCaducidad());
                        calendarioVacacionesRepository.updateExpirationDateByYear(
                                datosVacaciones.getPeriodoAplicacion(),
                                datosVacaciones.getFechaCaducidad());
                    }

                    log.info("[{}] Vacation data updated successfully", userLoggedIn);
                }

                calendarioCache.reconfigure();
            } else {
                log.info("[{}] No vacation data to update from {}", userLoggedIn, datosVacaciones);
            }

            return datosVacacionesAux;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Guarda o actualiza los dias de calendario con los eventos contenidos en la lista calendariosList
     * Por cada elemenot de la lista List<CaCalendarios> se pueden realizar 4 operaciones:
     * - Si se va a guardar/actualizar tipoDia: el tipo jornada correspondiente sera el que exista en BD,
     * el que venga en el objeto nuevo se ignora
     * - Si se va a guardar/actualizar tipo jornada: se mantendrá el tipo de dia almacenado en BD correspondiente
     * a esa fecha de calendario
     *
     * @param calendariosList lista con los nuevos eventos a guardar/actualizar
     * @return List<CaCalendarios> lista con los objetos de calendario guardados
     * @throws IntranetException si falla la validación
     */
    @Override
    public List<CaCalendarios> saveOrUpdateCalendar(List<CaCalendarios> calendariosList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            CaCalendarios calendarioOld;
            CaCalendarios calendarioAux;
            CaTiposJornadas tipoJornadaAux;
            CtTiposDia tipoDiaAux;
            List<CaCalendarios> resultList = new ArrayList<>();

            log.info("[{}] Saving/Updating {} calendar events: {}", userLoggedIn, calendariosList.size(), calendariosList);

            for (CaCalendarios calendarioItem : calendariosList) {

                // Validamos cada odbjeto de calendario por separado
                validateCalendarItem(calendarioItem, userLoggedIn);

                // Inicializamos objetos auxilires
                calendarioOld = calendarioCache.findCalendarByOfficeAndDate(
                        calendarioItem.getTipoJornada().getIdOficina(),
                        calendarioItem.getFechaCalendario());

                calendarioAux = new CaCalendarios();

                // Establecemos los parametros del objeto de calendario que se va a guardar / actualizar
                if (calendarioItem.getTipoDia() != null) { // Se esta guardando un dia especial
                    tipoDiaAux = calendarioCache.findDayTypeByName(calendarioItem.getTipoDia().getNombre());
                    tipoJornadaAux = calendarioCache.findWorkdayTypeOfDate(
                            calendarioItem.getTipoJornada().getIdOficina(),
                            calendarioItem.getFechaCalendario());

                    calendarioAux.setTipoJornada(tipoJornadaAux);
                    calendarioAux.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                    calendarioAux.setTipoDia(tipoDiaAux);
                    calendarioAux.setIdTipoDia(tipoDiaAux.getIdTipoDia());
                } else {                                       // Se esta guardando jornada
                    tipoJornadaAux = calendarioCache.findWorkdayTypeByIdOfficeYearAndName(
                            calendarioItem.getTipoJornada().getIdOficina(),
                            calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                            calendarioItem.getTipoJornada().getNombre());
                    tipoDiaAux = calendarioOld != null ? calendarioOld.getTipoDia() : null;

                    calendarioAux.setTipoJornada(tipoJornadaAux);
                    calendarioAux.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                    calendarioAux.setTipoDia(tipoDiaAux);
                    calendarioAux.setIdTipoDia(tipoDiaAux != null ? tipoDiaAux.getIdTipoDia() : null);
                }
                calendarioAux.setFechaCalendario(calendarioItem.getFechaCalendario());

                // Guardamos el objeto de calendario si NO existe en BD
                if (calendarioOld == null) {
                    calendarioAux.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    log.info("[{}] Saving calendar: {}", userLoggedIn, calendarioAux);
                    calendarioRepository.saveAndFlush(calendarioAux);

                }
                // Actualizamos el objeto de calendario si existe en BD
                else {
                    calendarioAux.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
                    log.info("[{}] Updating calendar. Old:{}, New:{}", userLoggedIn, calendarioAux, calendarioItem);
                    calendarioRepository.updateByDate(calendarioAux.getFechaCalendario(),
                            calendarioAux.getIdTipoDia(),
                            calendarioAux.getIdTipoJornada(),
                            calendarioAux.getIdCiaUsuarioModi());

                }
                resultList.add(calendarioAux);
            }
            calendarioCache.reconfigure();
            return resultList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Borra de los eventos contenidos en la lista calendariosList de la BD de calendario
     * Si se borra un dia especial, permanece en el registro la jornada de ese dia
     * Si se borra una jornada, se queda por defecto la jornada normal
     *
     * @param calendariosList List<CaCalendarios> lista de eventos a borrar
     * @return List<CaCalendarios> lista de objetos calendario a los que se les han borrado los eventos especificados
     * @throws IntranetException falla la validación o no se borro nada
     */
    @Override
    public List<CaCalendarios> deleteCalendar(List<CaCalendarios> calendariosList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            List<CaCalendarios> resultList = new ArrayList<>();
            CaCalendarios calendarioOld;
            CaTiposJornadas tipoJornadaAux;

            for (CaCalendarios calendarioItem : calendariosList) {
                validateCalendarItem(calendarioItem, userLoggedIn);

                calendarioOld = calendarioCache.findCalendarByOfficeAndDate(
                        calendarioItem.getTipoJornada().getIdOficina(),
                        calendarioItem.getFechaCalendario());

                // Solo se borran eventos de objetos calendario que esten guardados
                if (calendarioOld != null) {
                    log.info("[{}] Deleting calendar event: {}", userLoggedIn, calendarioItem);

                    if (calendarioItem.getTipoDia() != null) {   // Se esta borrando un dia especial
                        calendarioOld.setIdTipoDia(null);
                        calendarioOld.setTipoDia(null);
                    } else {                                       // Se esta borrando jornada especial
                        tipoJornadaAux = calendarioCache.findWorkdayTypeByIdOfficeYearAndName(
                                calendarioItem.getTipoJornada().getIdOficina(),
                                calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                                NOMBRE_JORNADA_NORMAL);

                        calendarioOld.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                        calendarioOld.setTipoJornada(tipoJornadaAux);
                    }

                    calendarioRepository.updateByDate(calendarioOld.getFechaCalendario(),
                            calendarioOld.getIdTipoDia(),
                            calendarioOld.getIdTipoJornada(),
                            userUidCia);

                    resultList.add(calendarioOld);
                }
            }
            calendarioCache.reconfigure();
            return resultList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve la fecha de caducidad para los dias de vacaciones que se encuentra activa para el año en curso
     *
     * @return java.sql.Date, si no, devuelve null
     */
    @Override
    public Date getActiveExpirationDate() {
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
        CaCalendariosVacaciones calendarioVacaciones = calendarioCache.findVacationCalendarByYear(LocalDate.now().getYear());
        return calendarioVacaciones != null ? calendarioVacaciones.getFechaCaducidad() : null;
    }

    /**
     * Devuelve el objeto calenario asociado a la fecha y la oficina dados
     *
     * @param fecha     fecha del objeto calendar
     * @param idOficina idOficina del objeto calendario
     * @return CaCalendario si existe tal objeto, null en otro caso
     */
    @Override
    public CaCalendarios getCalendarByDate(Date fecha, Integer idOficina) {
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
        return calendarioCache.findCalendarByOfficeAndDate(idOficina, fecha);
    }

    /**
     * Devuelve una lista de objetos calendario de la oficina y dentro de un rango de fechas especificados
     *
     * @param idCiaEmpleado identificador del empleado
     * @param fechaInicio   fecha del inicio del rango de fechas
     * @param fechaFin      fecha del fin del rango de fechas
     * @return List<CaCalendarios> lista de objetos calendario correspondientes
     * @throws IntranetException INVALID_OFFICE, INVALID_DATES
     */
    @Override
    public List<CaCalendarios> getCalendarsByEmployeeAndDates(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting calendars of the employee with id {} for the dates {}", userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate());
        Integer userIdOffice = SecurityUtils.getCurrentUser().getIdOficina();

        try {
            // Validaciones
            validateIdOffice(userIdOffice, userLoggedIn);
            validateDates(fechaInicio, fechaFin, userLoggedIn);

            return calendarioRepository.getCalendarsByOfficeAndPeriod(userIdOffice, fechaInicio, fechaFin);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve los dias laborales (dias que son jornada laboral) entre dos fechas y de una oficina concreta
     *
     * @param fechaInicio fecha donde empezar a contar los dias (puede ser o no ser jornada)
     * @param fechaFin    fecha donde termina de contar los dias (puede ser o no ser jornada)
     * @param idOficina   id de la oficia en la que buscar las jornadas
     * @return List<LocalDate> lista de fechas que son jornada y están entre fechaInicio y fechaFin
     * @throws IntranetException INVALID_ID_OFFICE
     */
    @Override
    public List<java.sql.Date> getWorkdaysBetweenDates(Date fechaInicio, Date fechaFin, Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<java.sql.Date> resultDays = new ArrayList<>();

        try {
            log.info("[{}] Getting workdays between {} and {}", userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            validateIdOffice(idOficina, userLoggedIn);
            List<CaCalendarios> calendarioList = calendarioCache.findCalendarByOfficeAndYear(idOficina, fechaInicio.toLocalDate().getYear());

            LocalDate fechaPuntero = fechaInicio.toLocalDate();
            boolean isWeekend;
            boolean isSpecialDay;
            LocalDate fechaCalendario;

            while (!fechaPuntero.isAfter(fechaFin.toLocalDate())) {
                isSpecialDay = false;

                for (int i = 0; i < calendarioList.size() && !isSpecialDay; i++) {
                    fechaCalendario = calendarioList.get(i).getFechaCalendario().toLocalDate();

                    isSpecialDay = fechaPuntero.isEqual(fechaCalendario)
                            && calendarioList.get(i).getIdTipoDia() != null;
                }

                isWeekend = fechaPuntero.getDayOfWeek().getValue() == 6
                        || fechaPuntero.getDayOfWeek().getValue() == 7;

                if (!isWeekend && !isSpecialDay) {
                    resultDays.add(java.sql.Date.valueOf(fechaPuntero));
                }

                fechaPuntero = fechaPuntero.plusDays(1);
            }

            log.info("[{}] Obtained {} workdays between {} and {}", userLoggedIn, resultDays.size(), fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            return resultDays;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve los dias Future de una oficina entre dos fechas
     *
     * @param fechaInicio fecha de inicio de búsqueda
     * @param fechaFin    fecha de fin de búsqueda
     * @param idOficina   id de la oficia en la que buscar los dias future
     * @return List<java.sql.Date> lista de fechas que son dias future y están entre fechaInicio y fechaFin
     * @throws IntranetException Si el id de oficina no existe o es erróneo
     */
    @Override
    public List<java.sql.Date> getFutureDaysBetweenDates(Date fechaInicio, Date fechaFin, Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<java.sql.Date> resultDays = new ArrayList<>();

        try {
            log.info("[{}] Getting Future days of the office with id {} between {} and {}",
                    userLoggedIn, idOficina, fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            validateIdOffice(idOficina, userLoggedIn);
            validateDates(fechaInicio, fechaFin, userLoggedIn);

            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            List<CaCalendarios> calendarioList = calendarioCache.findCalendarByOfficeAndYear(idOficina, fechaInicio.toLocalDate().getYear());

            LocalDate fechaPuntero = fechaInicio.toLocalDate();
            boolean isFutureDay;
            LocalDate fechaCalendario;

            while (fechaPuntero.isBefore(fechaFin.toLocalDate()) || fechaPuntero.isEqual(fechaFin.toLocalDate())) {
                isFutureDay = false;

                for (int i = 0; i < calendarioList.size() && !isFutureDay; i++) {
                    fechaCalendario = calendarioList.get(i).getFechaCalendario().toLocalDate();

                    isFutureDay = fechaPuntero.isEqual(fechaCalendario)
                            && ID_DIA_FUTURE.equals(calendarioList.get(i).getIdTipoDia());
                }
                if (isFutureDay) {
                    resultDays.add(java.sql.Date.valueOf(fechaPuntero));
                }

                fechaPuntero = fechaPuntero.plusDays(1);
            }

            log.info("[{}] Obtained {} Future days between {} and {}", userLoggedIn, resultDays.size(), fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            return resultDays;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve los dias laborables de una oficina entre dos fechas, teniendo en cuenta los días de vacaciones solicitados por el empleado loggeado
     *
     * @param fechaInicio fecha de inicio de búsqueda
     * @param fechaFin    fecha de fin de búsqueda
     * @param idOficina   id de la oficia en la que buscar los dias future
     * @return List<java.sql.Date> lista de fechas que son dias future y están entre fechaInicio y fechaFin
     * @throws IntranetException Si el id de oficina no existe o es erróneo
     */
    public Integer findWorkingDaysBetweenDates(Date fechaInicio, Date fechaFin, Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        validateIdOffice(idOficina, userLoggedIn);
        validateDates(fechaInicio, fechaFin, userLoggedIn);

        int diasVacaciones = 0;


        try {
            Integer workingDays = calendarioRepository.findWorkingDaysBetweenDates(fechaInicio, fechaFin);

            //Busco si el empleado tiene días de vacaciones solicitados para extender la fecha límite
            List<VcPeriodosVacaciones> periodosVacaciones = periodosVacacionesRepository.findPeticionesByDateAndByEmployees(userUidCia, fechaInicio, fechaFin);

            for (VcPeriodosVacaciones periodo : periodosVacaciones) {
                long diff = periodo.getFechaFin().getTime() - periodo.getFechaInicio().getTime();
                int diasPeriodo = (int) TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS) + 1;

                diasVacaciones += diasPeriodo;

            }

            log.info("[{}] Obtained {} Festive or future days between {} and {}", userLoggedIn, workingDays, fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            return workingDays - diasVacaciones;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    //////////////////////////////////////////// MÉTODOS PRIVADOS //////////////////////////////////////////////////////

    /**
     * Comprueba los campos de un objeto CaCalendarios. El objeto es valido si:
     * Si NO tiene tipo de dia:
     * - El tipo de jornada debe estar guardado en BD
     * Si tiene tipo de dia:
     * - El tipo de dia debe estar guardado en BD
     *
     * @param calendarioItem objeto CaCalendario a validar
     * @param userLoggedIn   usuario que llama al método
     * @throws IntranetException INVALID_CALENDAR_ITEM
     */
    private void validateCalendarItem(CaCalendarios calendarioItem, String userLoggedIn) throws IntranetException {
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();

        // Comprobamos los campos no nulos
        if (calendarioItem == null || calendarioItem.getTipoJornada() == null
                || calendarioItem.getTipoJornada().getIdOficina() == null || calendarioItem.getFechaCalendario() == null) {
            log.error("[{}] Calendar item is null or has non nullable params null. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_CALENDAR_ITEM);
        }

        // Comprobamos que la jornada asociada al objeto calendario existe
        CaTiposJornadas jornadaAux = calendarioCache.findWorkdayTypeByIdOfficeYearAndName(
                calendarioItem.getTipoJornada().getIdOficina(),
                calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                calendarioItem.getTipoJornada().getNombre());

        if (jornadaAux == null) {
            CtTiposDia ctTipoDia = new CtTiposDia();
            if (calendarioItem.getIdTipoDia().intValue() == 1) {
                ctTipoDia = calendarioCache.findDayTypeByName(NOMBRE_DIA_FUTURE);
                calendarioItem.setTipoDia(ctTipoDia);
            } else if (calendarioItem.getIdTipoDia().intValue() == 2) {
                ctTipoDia = calendarioCache.findDayTypeByName(NOMBRE_DIA_FESTIVO);
                calendarioItem.setTipoDia(ctTipoDia);
            }
        }

        if (calendarioItem.getTipoDia() == null && jornadaAux == null) {
            log.error("[{}] Workday type of the calendar item do not exist. workday type: {}. Throwing {}", userLoggedIn,
                    calendarioItem.getTipoJornada(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_CALENDAR_ITEM);
        }

        // Si el objeto tiene un tipo de dia asociado, comprobamos que este exista
        if (calendarioItem.getTipoDia() != null) {
            CtTiposDia tipoDiaAux = calendarioCache.findDayTypeByName(calendarioItem.getTipoDia().getNombre());
            if (tipoDiaAux == null) {
                log.error("[{}] Day type of the calendar item do not exist. day type: {}. Throwing {}", userLoggedIn,
                        calendarioItem.getTipoDia(),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_CALENDAR_ITEM);
            }
        }
    }

    /**
     * Comprueba que un objeto CaCalendariosVacaciones es valido para su guardado/actualizacion. Para ellos se deben
     * cumplir las siguientes condiciones sobre sus parametros:
     * periodoAplicacion: no puede ser nulo
     * diasVacaciones:
     * - Debe ser un entero entre [0-99]
     * - En caso de diferir con los diasVacaciones ya guardados, el periodoAplicacion debe ser mayor que el año actual
     * fechaCaducidad:
     * - Debe ser posterior a la fecha actual
     * - En caso de existir fechaCaducidad ya guardada para el periodoAplicacion. Esta no debe ser anterior a la fecha
     * actual
     *
     * @param datosVacacionesNew Objeto con datos de vacaciones nuevos o actualizados
     * @param userLoggedIn       Usuario que invoca el método
     * @throws IntranetException NULL_ENTITY, INVALID_EXPIRATION_DATE, INVALID_VACATION_DAYS, OUT_OF_DATE_OPERATION
     */
    private void validateVacationData(CaCalendariosVacaciones datosVacacionesNew, CaCalendariosVacaciones datosVacacionesOld,
                                      String userLoggedIn) throws IntranetException {

        Integer periodoAplicacion = datosVacacionesNew.getPeriodoAplicacion();
        java.sql.Date fechaCaducidadNew = datosVacacionesNew.getFechaCaducidad();
        Integer diasVacacionesNew = datosVacacionesNew.getDiasVacaciones();
        java.sql.Date fechaCaducidadOld = datosVacacionesOld != null ? datosVacacionesOld.getFechaCaducidad() : null;
        Integer diasVacacionesOld = datosVacacionesOld != null ? datosVacacionesOld.getDiasVacaciones() : null;

        /* Comprobamos los dias de vacaciones */
        if (diasVacacionesNew != null) {
            if (diasVacacionesNew < 0 || diasVacacionesNew > 99) {
                log.error("[{}] Number of vacation days must be an integer between [0-99] current is {}. Throwing {}",
                        userLoggedIn, datosVacacionesNew.getDiasVacaciones(),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_VACATION_DAYS);
            }
            if (diasVacacionesOld != null && !diasVacacionesNew.equals(diasVacacionesOld)
                    && periodoAplicacion <= LocalDate.now().getYear()) {
                log.error("[{}] Cannot update vacation days for the year {} once the date {} has past. Throwing {}",
                        userLoggedIn, periodoAplicacion,
                        LocalDate.of(periodoAplicacion, 1, 1),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.UPDATING_VACATION_DAYS_OUT_OF_PERIOD);
            }
        }

        /* Comprobamos la fecha de caducidad */
        if (fechaCaducidadNew != null) {
            if (LocalDate.now().isAfter(fechaCaducidadNew.toLocalDate())) {
                log.error("[{}] Cannot set expiration date to a past date. New expiration date: {}, Current Date {}. Throwing {}",
                        userLoggedIn, fechaCaducidadNew.toLocalDate(), LocalDate.now(),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.UPDATING_EXPIRATION_DATE_OUT_OF_PERIOD);
            }
            if (fechaCaducidadOld != null && LocalDate.now().isAfter(fechaCaducidadOld.toLocalDate())) {
                log.error("[{}] Cannot update expiration date when current expiration date has past. " +
                                "Current expiration date: {}, Current Date {}. Throwing {}",
                        userLoggedIn, fechaCaducidadOld.toLocalDate(), LocalDate.now(),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.UPDATING_EXPIRATION_DATE_OUT_OF_PERIOD);
            }

        }
    }

    /**
     * Comprueba que tipoJornada sea valido para su guardado/actualización:
     * - No debe ser nulo
     * - Debe tener un nombre valido
     * - Debe tener un numero de horas valido (0-24)
     * - Debe tener un id de oficina valido
     * - Debe tener un periodo de application valido
     *
     * @param tipoJornada  Objeto CaTiposJornada a validar
     * @param userLoggedIn usuario que invoca el método
     * @throws IntranetException INVALID_WORKDAY_TYPE, INVALID_YEAR, INVALID_OFFICE si no cumple alguno de los requisitos
     */
    private void validateWorkdayType(CaTiposJornadas tipoJornada, String userLoggedIn) throws IntranetException {
        if (tipoJornada == null) {
            log.error("[{}] Workday type is null. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();

        CaTiposJornadas tiposJornadaOld = calendarioCache.findWorkdayTypeByIdOfficeYearAndName(
                tipoJornada.getIdOficina(), tipoJornada.getPeriodoAplicacion(), tipoJornada.getNombre());

        if (tipoJornada.getHoras() == null
                || BigDecimal.ZERO.compareTo(tipoJornada.getHoras()) > 0
                || new BigDecimal(24).compareTo(tipoJornada.getHoras()) < 0) {
            log.error("[{}] Workday hours must be between 0 and 24, given is {}. Throwing {}", userLoggedIn,
                    tipoJornada.getHoras(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }
        if (!NOMBRE_JORNADA_INTENSIVA.equals(tipoJornada.getNombre())
                && !NOMBRE_JORNADA_NORMAL.equals(tipoJornada.getNombre())
                && !NOMBRE_JORNADA_REDUCIDA.equals(tipoJornada.getNombre())) {
            log.error("[{}] Invalid workday name \"{}\". Throwing {}", userLoggedIn,
                    tipoJornada.getNombre(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }
        validateIdOffice(tipoJornada.getIdOficina(), userLoggedIn);
        validateYear(tipoJornada.getPeriodoAplicacion(), userLoggedIn);

        if (tiposJornadaOld != null && LocalDate.now().getYear() > tipoJornada.getPeriodoAplicacion()) {
            log.error("[{}] Year parameter must be equal or after current year, given is {}. Throwing {}",
                    userLoggedIn, tipoJornada.getPeriodoAplicacion(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.UPDATING_WORKDAY_HOURS_OUT_OF_PERIOD);
        }
    }

    /**
     * Valida que un año sea valido, debe ser un entero no nulo comprendido entre los valores de la clase Year
     *
     * @param year         año a comprobar
     * @param userLoggedIn usuario que invoca el método
     * @throws IntranetException si el año es nulo o no esta dentro del rango
     */
    private void validateYear(Integer year, String userLoggedIn) throws IntranetException {
        if (year == null) {
            log.error("[{}] Year parameter is null. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_YEAR);
        }
        if (!(2018 <= year && year <= Year.MAX_VALUE)) {
            log.error("[{}] Year parameter must be after 2018, given is {}. Throwing {}",
                    userLoggedIn, year,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_YEAR);
        }
    }

    /**
     * Valida que el id de oficina sea valido, es decir, que no sea nulo y que exista oficina con ese id
     *
     * @param idOficina    id de la oficina
     * @param userLoggedIn usuario que invoca el método
     * @throws IntranetException si el id es nulo o no existe
     */
    private void validateIdOffice(Integer idOficina, String userLoggedIn) throws IntranetException {
        if (idOficina == null) {
            log.error("[{}] Office id is null. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_OFFICE);
        }
        if (!ID_OFICINA_MADRID.equals(idOficina) && !ID_OFICINA_CUENCA.equals(idOficina)) {
            log.error("[{}] Office id not found. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_OFFICE);
        }
    }

    /**
     * Valida que las fechas inicio y fin no estén cambiadas
     *
     * @param fechaInicio  fecha Inicial (debe ser menor o igual que la final)
     * @param fechaFin     fecha final (debe ser mayor o igual que la inicial)
     * @param userLoggedIn usuario que invoca el método
     * @throws IntranetException INVALID_DATES
     */
    private void validateDates(Date fechaInicio, Date fechaFin, String userLoggedIn) throws IntranetException {
        if (fechaInicio.getTime() > fechaFin.getTime()) {
            log.error("[{}] Start date cannot be after end date: startDate {}; endDate {}. Throwing {}",
                    userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DATES);
        }
    }


}
