package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CalendarioOnStartUpCache;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.entity.mantenimiento.calendario.CtTiposDia;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.TiposJornadasRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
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

import static es.futurespace.intranet.utils.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_ERROR_RESPONSE;

@Service
public class CalendarioServiceImpl implements CalendarioService{

    private static final Logger log = FsLogManager.getLogger(CalendarioServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private static final Integer ID_OFICINA_MADRID = 1;
    private static final Integer ID_OFICINA_CUENCA = 2;
    private static final Integer ID_DIA_FUTURE = 1;
    private static final String NOMBRE_JORNADA_NORMAL = "Jornada Normal";
    private static final String NOMBRE_JORNADA_INTENSIVA = "Jornada Intensiva";
    private static final String NOMBRE_JORNADA_REDUCIDA = "Jornada Reducida";


    private final CalendarioRepository calendarioRepository;
    private final TiposJornadasRepository tiposJornadasRepository;
    private final CalendarioVacacionesRepository calendarioVacacionesRepository;

    @Autowired
    public CalendarioServiceImpl(CalendarioRepository calendarioRepository,
                                 TiposJornadasRepository tiposJornadasRepository,
                                 CalendarioVacacionesRepository vacacionesDatosGeneralesRepository) {
        this.calendarioRepository = calendarioRepository;
        this.tiposJornadasRepository = tiposJornadasRepository;
        this.calendarioVacacionesRepository = vacacionesDatosGeneralesRepository;
    }


    /**
     * Devuelve una lista de objetos calendario correspondientes a la oficina y al año especificados
     * @param idOffice identificador de la oficina
     * @param year año del que se quiere obtener el calendario
     * @return List<CaCalendarios> lista de objetos calendario correspondientes al año y la oficina
     * @throws IntranetException INVALID_OFFICE, INVALID_YEAR
     */
    @Override
    public List<CaCalendarios> getCalendarByIdOfficeAndYear(Integer idOffice, Integer year) throws IntranetException {
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info("[{}] Getting calendar of the office with id {} for the year {}", userLoggedIn, idOffice, year);

        try{
            // Validaciones
            validateIdOffice(idOffice, userLoggedIn);
            validateYear(year, userLoggedIn);

            return calendarioCache.findCalendarByOfficeAndYear(idOffice, year);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw  e;
        }
    }

    /**
     * Devuelve una lista con los tipos de jornada correspondientes a la oficina y el periodo de su aplicacion
     * @param idOffice identificador de la oficina
     * @param year periodo en el que se aplica el tipo de jornada
     * @return List<CaTiposJornadas>
     * @throws IntranetException INVALID_OFFICE, INVALID_YEAR
     */
    public List<CaTiposJornadas> getWorkdayTypesByIdOfficeAndYear (Integer idOffice, Integer year) throws IntranetException{
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info("[{}] Getting workday types of the office with id {} for the year {}", userLoggedIn, idOffice, year);

        try{
            // Validaciones
            validateIdOffice(idOffice, userLoggedIn);
            validateYear(year, userLoggedIn);

            return calendarioCache.findWorkdayTypesByIdOfficeAndYear(idOffice, year);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw  e;
        }
    }

    /**
     * Devuelve el objeto de tipo CaCalendariosVacaciones correspondiente al id de oficina y el año de entrada
     * @param idOffice identificador de la oficina
     * @param year año
     * @return CaCalendariosVacaciones objeto correspondiente al idOffice y al year
     * @throws IntranetException INVALID_OFFICE, INVALID_YEAR
     */
    @Override
    public CaCalendariosVacaciones getVacationDataByIdOfficeAndYear(Integer idOffice, Integer year) throws IntranetException {
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info("[{}] Getting vacation data of the office with id {} for the year {}", userLoggedIn, idOffice, year);

        try{
            // Validaciones
            validateIdOffice(idOffice, userLoggedIn);
            validateYear(year, userLoggedIn);

            return calendarioCache.findVacationCalendarByYear(year);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw  e;
        }
    }

    /**
     * Crea un nuevo tipo de jornada o en caso de existir dicho tipo de jornada para la oficina y el año
     * especificados, actualiza las horas de dicho tipo de jornada existente
     * @param tipoJornada Objeto tipo de jornada a guardar/actualizar horas
     * @return Objeto tipo de jornada actualizado/creado
     * @throws IntranetException INVALID_WORKDAY_TYPE, INVALID_YEAR, INVALID_OFFICE si no se pudo validar tipoJornada
     */
    @Override
    public CaTiposJornadas saveOrUpdateWorkdayType(CaTiposJornadas tipoJornada) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        CaTiposJornadas result;
        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();

            validateWorkdayType(tipoJornada, userLoggedIn);

            CaTiposJornadas tipoJornadaAux = tiposJornadasRepository.findWorkdayTypesByIdOfficeYearName(
                    tipoJornada.getNombre(), tipoJornada.getIdOficina(), tipoJornada.getPeriodoAplicacion());

            if(tipoJornadaAux == null){
                tipoJornadaAux = new CaTiposJornadas();
                tipoJornadaAux.setNombre(tipoJornada.getNombre());
                tipoJornadaAux.setHoras(tipoJornada.getHoras().setScale(2, RoundingMode.DOWN));
                tipoJornadaAux.setPeriodoAplicacion(tipoJornada.getPeriodoAplicacion());
                tipoJornadaAux.setIdOficina(tipoJornada.getIdOficina());
                tipoJornadaAux.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                log.info("[{}] Saving workday type: {}", userLoggedIn, tipoJornadaAux);

                result = tiposJornadasRepository.save(tipoJornadaAux);

                log.info("[{}] Workday type saved successfully. Returning {}", userLoggedIn, result);
            }
            else{
                tipoJornadaAux.setHoras(tipoJornada.getHoras().setScale(2, RoundingMode.DOWN));
                tipoJornadaAux.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                log.info("[{}] Updating workday type: {}", userLoggedIn, tipoJornadaAux);

                tiposJornadasRepository.updateHoursById(
                        tipoJornadaAux.getIdTipoJornada(),
                        tipoJornadaAux.getHoras(),
                        tipoJornadaAux.getIdCiaUsuarioModi());

                result = tiposJornadasRepository.getOne(tipoJornadaAux.getIdTipoJornada());

                log.info("[{}] Workday type updated successfully. Returning {}", userLoggedIn, result);
            }

            calendarioCache.reconfigure();

            return result;
        }
        catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Guarda o actualiza la fecha de caducidad y los dias de vacaciones en caso de que la operación sea valida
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
            if (datosVacaciones == null || datosVacaciones.getPeriodoAplicacion() == null){
                log.error("[{}] Vacation data is null or has non nullable params null. Throwing {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NULL_ENTITY);
            }

            CaCalendariosVacaciones datosVacacionesAux = calendarioCache.findVacationCalendarByYear(
                    datosVacaciones.getPeriodoAplicacion());

            validateVacationData(datosVacaciones, datosVacacionesAux, userLoggedIn);

            if(datosVacaciones.getDiasVacaciones() != null || datosVacaciones.getFechaCaducidad() != null) {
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
                        calendarioVacacionesRepository.updateVacationDaysByYear(
                                datosVacaciones.getPeriodoAplicacion(),
                                datosVacaciones.getDiasVacaciones());
                    }
                    if (datosVacaciones.getDiasVacaciones() != null) {
                        calendarioVacacionesRepository.updateExpirationDateByYear(
                                datosVacaciones.getPeriodoAplicacion(),
                                datosVacaciones.getFechaCaducidad());
                    }

                    log.info("[{}] Vacation data updated successfully", userLoggedIn);
                }

                calendarioCache.reconfigure();
            }
            else{
                log.info("[{}] No vacation data to update from {}", userLoggedIn, datosVacaciones);
            }

            return calendarioCache.findVacationCalendarByYear(datosVacaciones.getPeriodoAplicacion());
        }
        catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    // TODO vfernandez: Terminar metodo, esta es solo una implementacion muy basica
    /**
     * Guarda o actualiza los dias de calendario con los eventos contenidos en la lista calendariosList
     * @param calendariosList lista con los nuevos eventos a guardar/actualizar
     * @throws IntranetException si falla la validacion
     */
    @Override
    public void saveOrUpdateCalendar(List<CaCalendarios> calendariosList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            CaCalendarios calendarioAux;
            CaTiposJornadas tipoJornadaAux;
            CtTiposDia  tipoDiaAux;
            for (CaCalendarios calendarioItem : calendariosList){
                log.info("[{}] Saving calendar event: {}", userLoggedIn, calendarioItem);

                //validateCalendarItem(calendarioItem, userLoggedIn);

                tipoJornadaAux = calendarioItem.getTipoDia() != null ?
                        calendarioCache.findWorkdayType(
                                calendarioItem.getTipoJornada().getIdOficina(),
                                calendarioItem.getFechaCalendario()) :
                        calendarioCache.findWorkdayType(calendarioItem.getTipoJornada().getIdOficina(),
                                calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                                calendarioItem.getTipoJornada().getNombre());

                tipoDiaAux = calendarioItem.getTipoDia() != null ?
                        calendarioCache.findDayTypeByName(calendarioItem.getTipoDia().getNombre()) :
                        new CtTiposDia();

                calendarioAux = new CaCalendarios();
                calendarioAux.setFechaCalendario(calendarioItem.getFechaCalendario());
                calendarioAux.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                calendarioAux.setIdTipoDia(tipoDiaAux.getIdTipoDia());
                calendarioAux.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                calendarioRepository.saveAndFlush(calendarioAux);

            }
            calendarioCache.reconfigure();
        }
        catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    // TODO vfernandez: Terminar metodo, esta es solo una implementacion muy basica
    /**
     * Borra de los eventos contenidos en la lista calendariosList de la BD de calendario
     * Si se borra un dia especial, permanece en el registro la jornada de ese dia
     * Si se borra una jornada, se queda por defecto la jornada normal
     * @param calendariosList List<CaCalendarios> lista de eventos a borrar
     * @throws IntranetException falla la validación o no se borro nada
     */
    @Override
    public void deleteCalendar(List<CaCalendarios> calendariosList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            for (CaCalendarios calendarioItem : calendariosList){
                log.info("[{}] Deleting calendar event: {}", userLoggedIn, calendarioItem);

                validateCalendarItem(calendarioItem, userLoggedIn);
                calendarioRepository.delete(calendarioItem);
            }
            calendarioCache.reconfigure();
        }
        catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve la fecha de caducidad para los dias de vacaciones que se encuentra activa para el año en curso
     * @return java.sql.Date, si no, devuelve null
     */
    @Override
    public Date getActiveExpirationDate(){
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
        CaCalendariosVacaciones calendarioVacaciones = calendarioCache.findVacationCalendarByYear(LocalDate.now().getYear());
        return calendarioVacaciones != null ? calendarioVacaciones.getFechaCaducidad() : null;
    }

    /**
     * Devuelve los dias laborales (dias que son jornada laboral) entre dos fechas y de una oficina concreta
     * @param fechaInicio fecha donde empezar a contar los dias (puede ser o no ser jornada)
     * @param fechaFin fecha donde termina de contar los dias (puede ser o no ser jornada)
     * @param idOficina id de la oficia en la que buscar las jornadas
     * @return List<LocalDate> lista de fechas que son jornada y están entre fechaInicio y fechaFin
     * @throws IntranetException INVALID_DATES, INVALID_ID_OFFICE
     */
    @Override
    public List<java.sql.Date> getWorkdaysBetweenDates(Date fechaInicio, Date fechaFin, Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<java.sql.Date> resultDays = new ArrayList<>();

        try {
            log.info("[{}] Getting workdays between {} and {}", userLoggedIn, fechaInicio, fechaFin);
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            validateIdOffice(idOficina, userLoggedIn);
            validateDates(fechaInicio, fechaFin, userLoggedIn);
            List<CaCalendarios> calendarioList = calendarioCache.findCalendarByOfficeAndYear(idOficina, fechaInicio.toLocalDate().getYear()) ;

            LocalDate fechaPuntero = fechaInicio.toLocalDate();
            boolean isWorkday = true;
            boolean isWeekend;
            boolean isSpecialDay;
            LocalDate fechaCalendario;

            while (fechaPuntero.isBefore(fechaFin.toLocalDate()) || fechaPuntero.isEqual(fechaFin.toLocalDate())){

                for(int i=0; i<calendarioList.size() && isWorkday; i++){
                    fechaCalendario = calendarioList.get(i).getFechaCalendario().toLocalDate();

                    isWeekend = fechaPuntero.getDayOfWeek().getValue() == 6
                            || fechaPuntero.getDayOfWeek().getValue() == 7;

                    isSpecialDay = fechaPuntero.isEqual(fechaCalendario)
                            && calendarioList.get(i).getIdTipoDia() != null;

                    isWorkday = !isWeekend && !isSpecialDay;
                }
                if(isWorkday){
                    resultDays.add(java.sql.Date.valueOf(fechaPuntero));
                }

                fechaPuntero = fechaPuntero.plusDays(1);
            }

            log.info("[{}] Obtained {} workdays between {} and {}", userLoggedIn, resultDays.size(), fechaInicio, fechaFin);
            return resultDays;
        }
        catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve los dias Future de una oficina entre dos fechas
     * @param fechaInicio fecha de inicio de búsqueda
     * @param fechaFin fecha de fin de búsqueda
     * @param idOficina id de la oficia en la que buscar los dias future
     * @return List<java.sql.Date> lista de fechas que son dias future y están entre fechaInicio y fechaFin
     * @throws IntranetException Si el id de oficina no existe o es erróneo
     */
    @Override
    public List<java.sql.Date> getFutureDaysBetweenDates(Date fechaInicio, Date fechaFin, Integer idOficina) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<java.sql.Date> resultDays = new ArrayList<>();

        try{
            log.info("[{}] Getting Future days of the office with id {} between {} and {}",
                    userLoggedIn, idOficina, fechaInicio, fechaFin);
            validateIdOffice(idOficina, userLoggedIn);

            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            List<CaCalendarios> calendarioList = calendarioCache.findCalendarByOfficeAndYear(idOficina, fechaInicio.toLocalDate().getYear()) ;

            LocalDate fechaPuntero = fechaInicio.toLocalDate();
            boolean isFutureDay = false;
            LocalDate fechaCalendario;

            while (fechaPuntero.isBefore(fechaFin.toLocalDate()) || fechaPuntero.isEqual(fechaFin.toLocalDate())){

                for(int i=0; i<calendarioList.size() && !isFutureDay; i++){
                    fechaCalendario = calendarioList.get(i).getFechaCalendario().toLocalDate();

                    isFutureDay = fechaPuntero.isEqual(fechaCalendario)
                            && ID_DIA_FUTURE.equals(calendarioList.get(i).getIdTipoDia());

                }
                if(isFutureDay){
                    resultDays.add(java.sql.Date.valueOf(fechaPuntero));
                }

                fechaPuntero = fechaPuntero.plusDays(1);
            }

            return resultDays;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw  e;
        }
    }

    //////////////////////////////////////////// MÉTODOS PRIVADOS //////////////////////////////////////////////////////
    private void validateCalendarItem(CaCalendarios calendarioItem, String userLoggedIn) throws IntranetException {
        CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();

        // Comprobamos los campos no nulos
        if (calendarioItem == null || calendarioItem.getTipoJornada() == null
                || calendarioItem.getFechaCalendario() == null){
            log.error("[{}] Calendar item is null or has non nullable params null. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NULL_ENTITY);
        }

        // Comprobamos que la jornada asociada al objeto calendario existe
        CaTiposJornadas jornadaAux = calendarioCache.findWorkdayType(
                calendarioItem.getTipoJornada().getIdOficina(),
                calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                calendarioItem.getTipoJornada().getNombre());

        if(jornadaAux == null){
            log.error("[{}] Workday type of the calendar item do not exist. workday type: {}. Throwing {}", userLoggedIn,
                    calendarioItem.getTipoJornada(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }
    }

    /**
     * Comprueba que un objeto CaCalendariosVacaciones es valido para su guardado/actualizacion. Para ellos se deben
     * cumplir las siguientes condiciones sobre sus parametros:
     * periodoAplicacion: no puede ser nulo
     * diasVacaciones:
     *  - Debe ser un entero entre [0-99]
     *  - En caso de diferir con los diasVacaciones ya guardados, el periodoAplicacion debe ser mayor que el año actual
     * fechaCaducidad:
     *  - Debe ser posterior a la fecha actual
     *  - En caso de existir fechaCaducidad ya guardada para el periodoAplicacion. La fecha actual debe ser anterior a
     *      la fechaCadudicad ya guardada
     * @param datosVacacionesNew Objeto con datos de vacaciones nuevos o actualizados
     * @param userLoggedIn Usuario que invoca el método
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
        if(diasVacacionesNew != null){
            if(diasVacacionesNew<0 || diasVacacionesNew>99){
                log.error("[{}] Number of vacation days must be an integer between [0-99] current is {}. Throwing {}",
                        userLoggedIn, datosVacacionesNew.getDiasVacaciones(),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_VACATION_DAYS);
            }
            if(!diasVacacionesNew.equals(diasVacacionesOld) && periodoAplicacion <= LocalDate.now().getYear()){
                log.error("[{}] Cannot update vacation days for the year {} once the date {} has past. Throwing {}",
                        userLoggedIn, periodoAplicacion,
                        LocalDate.of(periodoAplicacion,1,1),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.OUT_OF_DATE_OPERATION);
            }
        }

        /* Comprobamos la fecha de caducidad */
        if(fechaCaducidadNew != null){
            if(LocalDate.now().isAfter(fechaCaducidadNew.toLocalDate())){
                log.error("[{}] Cannot set expiration date to a past date. Expiration date: {}, Current Date {}. Throwing {}",
                        userLoggedIn, fechaCaducidadNew.toLocalDate(), LocalDate.now(),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.OUT_OF_DATE_OPERATION);
            }
            if(fechaCaducidadOld != null && LocalDate.now().isAfter(fechaCaducidadOld.toLocalDate())){
                log.error("[{}] Cannot update expiration date when current expiration date has past.  " +
                                "Current expiration date: {}, Current Date {}. Throwing {}",
                        userLoggedIn, fechaCaducidadOld.toLocalDate(), LocalDate.now(),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.OUT_OF_DATE_OPERATION);
            }

        }
    }

    /**
     * Comprueba que tipoJornada sea valido:
     *  - No debe ser nulo
     *  - Debe tener un nombre valido
     *  - Debe tener un numero de horas valido (0-24)
     *  - Debe tener un id de oficina valido
     *  - Debe tener un periodo de application valido
     * @param tipoJornada Objeto CaTiposJornada a validar
     * @param userLoggedIn usuario que invoca el método
     * @throws IntranetException INVALID_WORKDAY_TYPE, INVALID_YEAR, INVALID_OFFICE si no cumple alguno de los requisitos
     */
    private void validateWorkdayType(CaTiposJornadas tipoJornada, String userLoggedIn) throws IntranetException {
        if (tipoJornada == null){
            log.error("[{}] Workday type is null. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }
        if(tipoJornada.getHoras() == null
                || BigDecimal.ZERO.compareTo(tipoJornada.getHoras()) > 0
                || new BigDecimal(24).compareTo(tipoJornada.getHoras()) < 0){
            log.error("[{}] Workday hours must be between 0 and 24, current is {}. Throwing {}", userLoggedIn,
                    tipoJornada.getHoras(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }
        if(!NOMBRE_JORNADA_INTENSIVA.equals(tipoJornada.getNombre())
                && !NOMBRE_JORNADA_NORMAL.equals(tipoJornada.getNombre())
                && !NOMBRE_JORNADA_REDUCIDA.equals(tipoJornada.getNombre())){
            log.error("[{}] Invalid workday name \"{}\". Throwing {}", userLoggedIn,
                    tipoJornada.getNombre(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }
        validateIdOffice(tipoJornada.getIdOficina(), userLoggedIn);
        validateYear(tipoJornada.getPeriodoAplicacion(), userLoggedIn);
    }

    /**
     * Valida que un año sea valido, debe ser un entero no nulo comprendido entre los valores de la clase Year
     * @param year año a comprobar
     * @param userLoggedIn usuario que invoca el método
     * @throws IntranetException si el año es nulo o no esta dentro del rango
     */
    private void validateYear(Integer year, String userLoggedIn) throws IntranetException {
        if (year == null){
            log.error("[{}] Year parameter is null. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_YEAR);
        }
        if (!(2018 <= year && year <= Year.MAX_VALUE)){
            log.error("[{}] Invalid year {}. Throwing {}", userLoggedIn, year,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_YEAR);
        }
    }

    /**
     * Valida que el id de oficina sea valido, es decir, que no sea nulo y que exista oficina con ese id
     * @param idOficina id de la oficina
     * @param userLoggedIn usuario que invoca el método
     * @throws IntranetException si el id es nulo o no existe
     */
    private void validateIdOffice(Integer idOficina, String userLoggedIn) throws IntranetException {
        if (idOficina == null){
            log.error("[{}] Office id is null. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_OFFICE);
        }
        if (!ID_OFICINA_MADRID.equals(idOficina)
                && !ID_OFICINA_CUENCA.equals(idOficina)){
            log.error("[{}] Office id not found. Throwing {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_OFFICE);
        }
    }

    /**
     * Valida que las fechas inicio y fin no estén cambiadas
     * @param fechaInicio fecha Inicial (debe ser menor o igual que la final)
     * @param fechaFin fecha final (debe ser mayor o igual que la inicial)
     * @param userLoggedIn usuario que invoca el método
     * @throws IntranetException INVALID_DATES
     */
    private void validateDates(Date fechaInicio, Date fechaFin, String userLoggedIn) throws IntranetException {
        if(fechaInicio.getTime() > fechaFin.getTime()){
            log.error("[{}] Start date cannot be after end date: startDate {}; endDate {}. Throwing {}",
                    userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DATES);
        }
    }


}
