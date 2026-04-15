package es.futurespace.intranet.service.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.entity.mantenimiento.calendario.CtTiposDia;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.TiposDiaRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.TiposJornadasRepository;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.CalendarioConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class CalendarioServiceImpl implements CalendarioService {

    private final CalendarioRepository calendarioRepository;
    private final TiposJornadasRepository tiposJornadasRepository;
    private final CalendarioVacacionesRepository calendarioVacacionesRepository;
    private final PeriodosVacacionesRepository periodosVacacionesRepository;
    private final EmpleadosRepository empleadosRepository;

    private final TiposDiaRepository tiposDiaRepository;


    public CalendarioServiceImpl(CalendarioRepository calendarioRepository,
                                 TiposJornadasRepository tiposJornadasRepository,
                                 CalendarioVacacionesRepository vacacionesDatosGeneralesRepository,
                                 PeriodosVacacionesRepository periodosVacacionesRepository,
                                 TiposDiaRepository tiposDiaRepository,
                                 EmpleadosRepository empleadosRepository) {
        this.calendarioRepository = calendarioRepository;
        this.tiposJornadasRepository = tiposJornadasRepository;
        this.calendarioVacacionesRepository = vacacionesDatosGeneralesRepository;
        this.periodosVacacionesRepository = periodosVacacionesRepository;
        this.tiposDiaRepository = tiposDiaRepository;
        this.empleadosRepository = empleadosRepository;
    }


    /**
     * Devuelve una lista de objetos calendario correspondientes a la oficina y al año especificados
     *
     * @param idOffice identificador de la oficina
     * @param year     año del que se quiere obtener el calendario
     * @return List<CaCalendarios> lista de objetos calendario correspondientes al año y la oficina
     */
    @Override
    public List<CaCalendarios> getCalendarByIdOfficeAndYear(Integer idOffice, Integer year) {
        return calendarioRepository.findCalendarByIdOfficeAndYear(idOffice, year);
    }

    /**
     * Devuelve el año más reciente según el tipo de oficina
     *
     * @param idOficina identificador de la oficina
     * @return Integer año más reciente
     */

    public Integer getMaxAplicacionPeriodo(Integer idOficina) {
        return tiposJornadasRepository.getPeriodoAplicacion(idOficina);
    }

    /**
     * Activa el calendario del año y oficina correspondiente
     *
     * @param idOficina identificador de la oficina
     * @param periodoAplicacion año seleccionado
     */

    public Integer activarCalendario(Integer idOficina, Integer periodoAplicacion) {
        calendarioVacacionesRepository.updateActivarCalendarioVacaciones(periodoAplicacion);
        tiposJornadasRepository.updateActivarTiposJornadasByIdOficinaAndPeriodoAplicacion(idOficina,periodoAplicacion);
        return periodoAplicacion;
    }

    /**
     * Desactiva el calendario del año y oficina correspondiente
     *
     * @param idOficina identificador de la oficina
     * @param periodoAplicacion año seleccionado
     */

    public Integer desactivarCalendario(Integer idOficina, Integer periodoAplicacion) {
        tiposJornadasRepository.updateDesactivarTiposJornadasByIdOficinaAndPeriodoAplicacion(idOficina,periodoAplicacion);
        return periodoAplicacion;
    }

    /**
     * Devuelve una lista con los tipos de jornada correspondientes a la oficina y el periodo de su aplicacion
     *
     * @param idOffice identificador de la oficina
     * @param year     periodo en el que se aplica el tipo de jornada
     * @return List<CaTiposJornadas>
     * @throws IntranetException INVALID_OFFICE, INVALID_YEAR
     */
    public List<CaTiposJornadas> getWorkdayTypesByIdOfficeAndYear(Integer idOffice, Integer year) {
        return tiposJornadasRepository.findByIdOfficeAndYear(idOffice, year);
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
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_VACATION_ID_YEAR, userLoggedIn, idOffice, year);

        try {
            // Validaciones
            validateIdOffice(idOffice, userLoggedIn);
            validateYear(year, userLoggedIn);
            CaCalendariosVacaciones calendarioVacaciones = calendarioVacacionesRepository.getCalendariosVacacionesPorAnio(year);

            if(calendarioVacaciones == null){
                calendarioVacaciones = new CaCalendariosVacaciones();
            }
            return calendarioVacaciones;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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

            List<CaTiposJornadas> resultList = new ArrayList<>();

            for (CaTiposJornadas tipoJornada : tipoJornadasList) {
                validateWorkdayType(tipoJornada, userLoggedIn);

                CaTiposJornadas tipoJornadaAux = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                        tipoJornada.getIdOficina(), tipoJornada.getPeriodoAplicacion(), tipoJornada.getNombre());

                if (tipoJornadaAux == null) {
                    tipoJornadaAux = new CaTiposJornadas();
                    tipoJornadaAux.setNombre(tipoJornada.getNombre());
                    tipoJornadaAux.setHoras(tipoJornada.getHoras().setScale(2, RoundingMode.DOWN));
                    tipoJornadaAux.setPeriodoAplicacion(tipoJornada.getPeriodoAplicacion());
                    tipoJornadaAux.setIdOficina(tipoJornada.getIdOficina());
                    tipoJornadaAux.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                    log.info(LogConstants.LOG_SAVE_WORKDAY, userLoggedIn, tipoJornadaAux);

                    resultList.add(tiposJornadasRepository.saveAndFlush(tipoJornadaAux));

                    log.info(LogConstants.LOG_WORKDAY_SUCCESS, userLoggedIn, resultList.get(resultList.size() - 1));
                } else {
                    tipoJornadaAux.setHoras(tipoJornada.getHoras().setScale(2, RoundingMode.DOWN));
                    tipoJornadaAux.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                    log.info(LogConstants.LOG_UPDATE_WORKDAY, userLoggedIn, tipoJornadaAux);

                    tiposJornadasRepository.updateHoursById(
                            tipoJornadaAux.getIdTipoJornada(),
                            tipoJornadaAux.getHoras(),
                            tipoJornadaAux.getIdCiaUsuarioModi());

                    resultList.add(tipoJornadaAux);

                    log.info(LogConstants.LOG_WORKDAY_SUCCESS, userLoggedIn, tipoJornadaAux);
                }
            }


            return resultList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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

            /* Comprobamos si el objeto es null */
            if (datosVacaciones == null || datosVacaciones.getPeriodoAplicacion() == null) {
                log.error(LogConstants.LOG_VACATION_NULL, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_VACATION_DATA);
            }

            CaCalendariosVacaciones datosVacacionesAux = calendarioVacacionesRepository.getCalendariosVacacionesPorAnio(
                    datosVacaciones.getPeriodoAplicacion());

            validateVacationData(datosVacaciones, datosVacacionesAux, userLoggedIn);

            if (datosVacaciones.getDiasVacaciones() != null || datosVacaciones.getFechaCaducidad() != null) {
                if (datosVacacionesAux == null) {
                    datosVacacionesAux = new CaCalendariosVacaciones();
                    datosVacacionesAux.setPeriodoAplicacion(datosVacaciones.getPeriodoAplicacion());
                    datosVacacionesAux.setDiasVacaciones(datosVacaciones.getDiasVacaciones());
                    datosVacacionesAux.setFechaCaducidad(datosVacaciones.getFechaCaducidad());

                    log.info(LogConstants.LOG_SAVE_VACATION, userLoggedIn, datosVacacionesAux);

                    calendarioVacacionesRepository.saveAndFlush(datosVacacionesAux);

                    log.info(LogConstants.LOG_WORKDAY_SUCCESS2, userLoggedIn);
                } else {
                    log.info(LogConstants.LOG_UPDATE_VACATION,
                            userLoggedIn, datosVacacionesAux, datosVacaciones);

                    if (datosVacaciones.getDiasVacaciones() != null) {
                        datosVacacionesAux.setDiasVacaciones(datosVacaciones.getDiasVacaciones());
                        calendarioVacacionesRepository.updateVacationDaysByYear(
                                datosVacaciones.getPeriodoAplicacion(),
                                datosVacaciones.getDiasVacaciones());
                        LocalDate fechaActual = LocalDate.now();
                        if(datosVacaciones.getPeriodoAplicacion() == (fechaActual.getYear() +1)) {
                            this.actualizarDiasVacacionesFuturosEmpleados(datosVacaciones.getDiasVacaciones());
                        }
                    }
                    if (datosVacaciones.getFechaCaducidad() != null) {
                        datosVacacionesAux.setFechaCaducidad(datosVacaciones.getFechaCaducidad());
                        calendarioVacacionesRepository.updateExpirationDateByYear(
                                datosVacaciones.getPeriodoAplicacion(),
                                datosVacaciones.getFechaCaducidad());
                    }

                    log.info(LogConstants.LOG_VACATION_SUCCESS, userLoggedIn);
                }

            } else {
                log.info(LogConstants.LOG_NO_VACATION, userLoggedIn, datosVacaciones);
            }

            return datosVacacionesAux;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    public void actualizarDiasVacacionesFuturosEmpleados (Integer diasVacacionesFuturos){

        List<EmEmpleados> empleadosList = empleadosRepository.getAllActiveEmployeesNoInterns();

        for (EmEmpleados empleado: empleadosList){
            empleado.setDiasVacacionesFuturo(diasVacacionesFuturos);
            empleadosRepository.updateEmployee(empleado.getIdCiaEmpleado(),empleado.getTarjeta(),empleado.isAccesoCPD(),
                    empleado.isAccesoAlmacen(),empleado.getHorasSemanales(),empleado.getFechaAltaCia(),
                    empleado.getFechaBajaCia(),empleado.getNombre(),empleado.getPrimerApellido(),empleado.getSegundoApellido(),
                    empleado.getIdUnidadEjecucion(),empleado.getEmail(),empleado.getIdPuesto(),empleado.getIdOficina(),
                    empleado.isExcluidoNotificaciones(),empleado.getIdCiaManager(),empleado.getDiasVacacionesPasado(),
                    empleado.isVacacionesPasadoNoCaducan(),empleado.getDiasVacacionesPresente(),empleado.getDiasSobreesfuerzo(),
                    empleado.getDiasVacacionesFuturo(),empleado.getDiasVacacionesTotal(),empleado.getIdCiaUsuarioModi());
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

        CaCalendarios calendarioOld = null;
        List<CaCalendarios> calendariosOld;
        CaCalendarios calendarioAux;
        CaTiposJornadas tipoJornadaAux;
        CtTiposDia tipoDiaAux;
        List<CaCalendarios> resultList = new ArrayList<>();

        for (CaCalendarios calendarioItem : calendariosList) {

            CaCalendariosVacaciones calendariosVacacionesOld = calendarioVacacionesRepository.getCalendariosVacacionesPorAnio(calendarioItem.getTipoJornada().getPeriodoAplicacion());
            if (calendariosVacacionesOld == null){
                throw new IntranetException("No hay día de caducidad","CaCalendariosVacaciones","1622","No hay día de caducidad");
            }
            CaTiposJornadas tipoJornada = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                    calendarioItem.getTipoJornada().getIdOficina(),
                    calendariosVacacionesOld.getPeriodoAplicacion(),
                    calendarioItem.getTipoJornada().getNombre()
            );

            calendariosOld = calendarioRepository.findCalendarListByOfficeAndDate(
                    calendarioItem.getTipoJornada().getIdOficina(),
                    calendarioItem.getFechaCalendario());

            if(!calendariosOld.isEmpty()){
                calendarioOld = calendariosOld.get(0);
            }

            calendarioAux = new CaCalendarios();

            // Establecemos los parametros del objeto de calendario que se va a guardar / actualizar
            if (calendarioItem.getIdTipoDia() != null) { // Se esta guardando un dia especial
                tipoDiaAux = tiposDiaRepository.findByIdTipoDia(calendarioItem.getIdTipoDia());
                    if (calendarioOld !=null && calendarioOld.getTipoJornada() !=null){
                        tipoJornadaAux = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                                calendarioItem.getTipoJornada().getIdOficina(),
                                calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                                calendarioOld.getTipoJornada().getNombre());
                    }
                    else{
                        tipoJornadaAux = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                                calendarioItem.getTipoJornada().getIdOficina(),
                                calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                                CalendarioConstants.NOMBRE_JORNADA_NORMAL);
                    }

                calendarioAux.setTipoJornada(tipoJornadaAux);
                calendarioAux.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                calendarioAux.setTipoDia(tipoDiaAux);
                calendarioAux.setIdTipoDia(tipoDiaAux != null ? tipoDiaAux.getIdTipoDia() : null);
            }

            if(calendarioItem.getIdTipoJornada() != null){                                       // Se esta guardando jornada
                tipoJornadaAux = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                        calendarioItem.getTipoJornada().getIdOficina(),
                        calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                        calendarioItem.getTipoJornada().getNombre());
                tipoDiaAux = calendarioOld != null ? calendarioOld.getTipoDia() : null;

                calendarioAux.setTipoJornada(tipoJornadaAux);
                calendarioAux.setIdTipoJornada(tipoJornadaAux != null ? tipoJornadaAux.getIdTipoJornada() : null);
                calendarioAux.setTipoDia(tipoDiaAux);
                calendarioAux.setIdTipoDia(tipoDiaAux != null ? tipoDiaAux.getIdTipoDia() : null);
            }

            else{
                if(calendariosVacacionesOld.getFechaCaducidad() == null){
                    calendariosVacacionesOld.setFechaCaducidad(calendarioItem.getFechaCalendario());
                }
                if (calendarioOld !=null && calendarioOld.getTipoDia() !=null){
                tipoJornadaAux = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                        calendarioItem.getTipoJornada().getIdOficina(),
                        calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                        calendarioOld.getTipoJornada().getNombre());
                calendarioAux.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                }
                if (calendarioOld !=null && Objects.equals(calendarioOld.getTipoJornada().getNombre(), CalendarioConstants.NOMBRE_JORNADA_NORMAL)){
                tipoJornadaAux = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                        calendarioItem.getTipoJornada().getIdOficina(),
                        calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                        CalendarioConstants.NOMBRE_JORNADA_NORMAL);
                calendarioAux.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                }


            }
            calendarioAux.setFechaCalendario(calendarioItem.getFechaCalendario());
            if(tipoJornada != null) {
                calendarioAux.setIdTipoJornada(tipoJornada.getIdTipoJornada());
                if (calendarioOld != null) {
                    calendarioAux.setIdTipoDia(calendarioOld.getIdTipoDia());
                }
            }

            if(!calendariosVacacionesOld.getFechaCaducidad().equals(calendarioItem.getFechaCalendario())) {
                // Guardamos el objeto de calendario si NO existe en BD
                if (calendarioOld == null) {
                    calendarioAux.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                    calendarioRepository.saveAndFlush(calendarioAux);

                }
                // Actualizamos el objeto de calendario si existe en BD
                else {
                    calendarioAux.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
                    calendarioRepository.updateByDate(calendarioAux.getFechaCalendario(),
                            calendarioAux.getIdTipoDia(),
                            calendarioAux.getIdTipoJornada(),
                            calendarioAux.getIdCiaUsuarioModi());
                }
            } else{
                calendarioVacacionesRepository.saveAndFlush(calendariosVacacionesOld);
            }
            resultList.add(calendarioAux);
        }
        return resultList;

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

        try {
            List<CaCalendarios> resultList = new ArrayList<>();
            List<CaCalendarios> calendariosOld;
            CaCalendarios calendarioOld;
            CaTiposJornadas tipoJornadaAux;

            for (CaCalendarios calendarioItem : calendariosList) {
                CaTiposJornadas tipoJornada = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                        calendarioItem.getTipoJornada().getIdOficina(),
                        calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                        calendarioItem.getTipoJornada().getNombre()
                );

                if(tipoJornada != null){
                    calendariosOld = calendarioRepository.findCaCalendariosByFechaCalendarioAndIdTipoJornada(
                            calendarioItem.getFechaCalendario(),
                            tipoJornada.getIdTipoJornada()
                    );
                }else{
                    calendariosOld = calendarioRepository.findCaCalendariosByFechaCalendarioAndIdTipoDia(
                            calendarioItem.getFechaCalendario(),
                            calendarioItem.getIdTipoDia()
                    );
                }

                if(calendariosOld.isEmpty()){
                    throw new IntranetException(ErroresEnum.INVALID_SELECTED_DAYS);
                }
            }

            for (CaCalendarios calendarioItem : calendariosList) {
                CaTiposJornadas tipoJornada = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                  calendarioItem.getTipoJornada().getIdOficina(),
                  calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                        calendarioItem.getTipoJornada().getNombre()
                );

                if(tipoJornada != null){
                    calendariosOld = calendarioRepository.findCaCalendariosByFechaCalendarioAndIdTipoJornada(
                            calendarioItem.getFechaCalendario(),
                            tipoJornada.getIdTipoJornada()
                    );
                }else{
                    calendariosOld = calendarioRepository.findCaCalendariosByFechaCalendarioAndIdTipoDia(
                            calendarioItem.getFechaCalendario(),
                            calendarioItem.getIdTipoDia()
                    );
                }

                if(!calendariosOld.isEmpty()){
                    calendarioOld = calendariosOld.get(0);
                }else{
                    calendarioOld = null;
                }

                CaCalendariosVacaciones datosVacacionesOld = calendarioVacacionesRepository.getCalendariosVacacionesPorAnio(calendarioItem.getTipoJornada().getPeriodoAplicacion());

                // Solo se borran eventos de objetos calendario que esten guardados
                if (calendarioOld != null) {
                    log.info(LogConstants.LOG_DELETE_CALENDAR, userLoggedIn, calendarioItem);

                    if(calendarioItem.getFechaCalendario().equals(datosVacacionesOld.getFechaCaducidad())){
                        datosVacacionesOld.setFechaCaducidad(null);
                        calendarioVacacionesRepository.updateExpirationDateByYear(calendarioItem.getTipoJornada().getPeriodoAplicacion(), null);
                        tipoJornadaAux = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                                calendarioItem.getTipoJornada().getIdOficina(),
                                calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                                CalendarioConstants.NOMBRE_JORNADA_NORMAL);

                        calendarioOld.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                        calendarioOld.setTipoJornada(tipoJornadaAux);
                        calendarioOld.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                        calendarioOld.setTipoJornada(tipoJornadaAux);
                    } else {
                        if (calendarioItem.getIdTipoDia() != null) {
                            calendarioOld.setIdTipoDia(null);
                            calendarioRepository.updateByDate(calendarioOld.getFechaCalendario(),
                                    calendarioOld.getIdTipoDia(),calendarioOld.getIdTipoJornada(),
                                    calendarioOld.getIdCiaUsuarioModi());
                        }else{
                            tipoJornadaAux = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                                    calendarioItem.getTipoJornada().getIdOficina(),
                                    calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                                    CalendarioConstants.NOMBRE_JORNADA_NORMAL);
                            calendarioOld.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                            calendarioRepository.updateByDate(calendarioOld.getFechaCalendario(),
                                    calendarioOld.getIdTipoDia(),calendarioOld.getIdTipoJornada(),
                                    calendarioOld.getIdCiaUsuarioModi());
                        }
                    }
                    resultList.add(calendarioOld);
                } else if(datosVacacionesOld.getFechaCaducidad().equals(calendarioItem.getFechaCalendario())){
                    datosVacacionesOld.setFechaCaducidad(null);
                    calendarioOld=new CaCalendarios();
                    calendarioVacacionesRepository.updateExpirationDateByYear(calendarioItem.getTipoJornada().getPeriodoAplicacion(), null);
                    tipoJornadaAux = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                            calendarioItem.getTipoJornada().getIdOficina(),
                            calendarioItem.getTipoJornada().getPeriodoAplicacion(),
                            CalendarioConstants.NOMBRE_JORNADA_NORMAL);

                    calendarioOld.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                    calendarioOld.setTipoJornada(tipoJornadaAux);
                    calendarioOld.setIdTipoJornada(tipoJornadaAux.getIdTipoJornada());
                    calendarioOld.setTipoJornada(tipoJornadaAux);
                    resultList.add(calendarioOld);
                }
            }
            return resultList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
        CaCalendariosVacaciones calendarioVacaciones = calendarioVacacionesRepository.getCalendariosVacacionesPorAnio(LocalDate.now().getYear());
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
        return calendarioRepository.findCalendarByOfficeAndDate(idOficina, fecha);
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

        // String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String userLoggedIn = SecurityUtils.getCurrentUserLoginOrSystem(); // CRON-safe
        log.info(LogConstants.LOG_CALENDAR_EMPLOYEE, userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate());
        Integer userIdOffice = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND))
                .getIdOficina();

        try {
            // Validaciones
            validateIdOffice(userIdOffice, userLoggedIn);
            validateDates(fechaInicio, fechaFin, userLoggedIn);

            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
            Date fechaInicioF = Date.valueOf(formato.format(fechaInicio));
            Date fechaFinF = Date.valueOf(formato.format(fechaFin));

            List<CaCalendarios> calendarios = calendarioRepository.getCalendarsByOfficeAndPeriod(userIdOffice, fechaInicioF, fechaFinF);

            return calendarios;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
            log.info(LogConstants.LOG_WORKDAYS, userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            validateIdOffice(idOficina, userLoggedIn);
            List<CaCalendarios> calendarioList = calendarioRepository.findCalendarByIdOfficeAndYear(idOficina, fechaInicio.toLocalDate().getYear());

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

            log.info(LogConstants.LOG_WORKDAYS2, userLoggedIn, resultDays.size(), fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            return resultDays;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
            log.info(LogConstants.LOG_FUTURE_DAYS,
                    userLoggedIn, idOficina, fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            validateIdOffice(idOficina, userLoggedIn);
            validateDates(fechaInicio, fechaFin, userLoggedIn);

            List<CaCalendarios> calendarioList = calendarioRepository.findCalendarByIdOfficeAndYear(idOficina, fechaInicio.toLocalDate().getYear());

            LocalDate fechaPuntero = fechaInicio.toLocalDate();
            boolean isFutureDay;
            LocalDate fechaCalendario;

            while (fechaPuntero.isBefore(fechaFin.toLocalDate()) || fechaPuntero.isEqual(fechaFin.toLocalDate())) {
                isFutureDay = false;

                for (int i = 0; i < calendarioList.size() && !isFutureDay; i++) {
                    fechaCalendario = calendarioList.get(i).getFechaCalendario().toLocalDate();

                    isFutureDay = fechaPuntero.isEqual(fechaCalendario)
                            && CalendarioConstants.ID_DIA_FUTURE.equals(calendarioList.get(i).getIdTipoDia());
                }
                if (isFutureDay) {
                    resultDays.add(java.sql.Date.valueOf(fechaPuntero));
                }

                fechaPuntero = fechaPuntero.plusDays(1);
            }

            log.info(LogConstants.LOG_FUTURE_DAYS2, userLoggedIn, resultDays.size(), fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            return resultDays;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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

            log.info(LogConstants.LOG_FESTIVE_DAY, userLoggedIn, workingDays, fechaInicio.toLocalDate(), fechaFin.toLocalDate());
            return workingDays - diasVacaciones;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //////////////////////////////////////////// MÉTODOS PRIVADOS //////////////////////////////////////////////////////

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
                log.error(LogConstants.LOG_VACATION_DAYS,
                        userLoggedIn, datosVacacionesNew.getDiasVacaciones(),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_VACATION_DAYS);
            }
            if (diasVacacionesOld != null && !diasVacacionesNew.equals(diasVacacionesOld)
                    && periodoAplicacion <= LocalDate.now().getYear()) {
                log.error(LogConstants.LOG_NOT_UPDATE_VACATION,
                        userLoggedIn, periodoAplicacion,
                        LocalDate.of(periodoAplicacion, 1, 1),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.UPDATING_VACATION_DAYS_OUT_OF_PERIOD);
            }
        }

        /* Comprobamos la fecha de caducidad */
        if (fechaCaducidadNew != null) {
            if (LocalDate.now().isAfter(fechaCaducidadNew.toLocalDate())) {
                log.error(LogConstants.LOG_NOT_SET_EXPIRATION,
                        userLoggedIn, fechaCaducidadNew.toLocalDate(), LocalDate.now(),
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.UPDATING_EXPIRATION_DATE_OUT_OF_PERIOD);
            }
            if (fechaCaducidadOld != null && LocalDate.now().isAfter(fechaCaducidadOld.toLocalDate())) {
                log.error(LogConstants.LOG_NOT_UPDATE_EXPIRATION,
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
            log.error(LogConstants.LOG_WORKDAY_NULL, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }

        CaTiposJornadas tiposJornadaOld = tiposJornadasRepository.findByIdOficinaAndPeriodoAplicacionAndNombre(
                tipoJornada.getIdOficina(), tipoJornada.getPeriodoAplicacion(), tipoJornada.getNombre());

        if (tipoJornada.getHoras() == null
                || BigDecimal.ZERO.compareTo(tipoJornada.getHoras()) > 0
                || new BigDecimal(24).compareTo(tipoJornada.getHoras()) < 0) {
            log.error(LogConstants.LOG_WORKDAY_HOURS, userLoggedIn,
                    tipoJornada.getHoras(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }
        if (!CalendarioConstants.NOMBRE_JORNADA_ESPECIAL.equals(tipoJornada.getNombre())
                && !CalendarioConstants.NOMBRE_JORNADA_NORMAL.equals(tipoJornada.getNombre())
                && !CalendarioConstants.NOMBRE_JORNADA_REDUCIDA.equals(tipoJornada.getNombre())) {
            log.error(LogConstants.LOG_WORKDAY_INVALID, userLoggedIn,
                    tipoJornada.getNombre(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY_TYPE);
        }
        validateIdOffice(tipoJornada.getIdOficina(), userLoggedIn);
        validateYear(tipoJornada.getPeriodoAplicacion(), userLoggedIn);

        if (tiposJornadaOld != null && LocalDate.now().getYear() > tipoJornada.getPeriodoAplicacion()) {
            log.error(LogConstants.LOG_YEAR_EQUAL,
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
            log.error(LogConstants.LOG_YEAR_NULL, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_YEAR);
        }
        if (!(2018 <= year && year <= Year.MAX_VALUE)) {
            log.error(LogConstants.LOG_YEAR_AFTER,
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
            log.error(LogConstants.LOG_OFFICE_ID_NULL, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_OFFICE);
        }
        if (!CalendarioConstants.ID_OFICINA_MADRID.equals(idOficina) && !CalendarioConstants.ID_OFICINA_CUENCA.equals(idOficina) && !idOficina.equals(0)) {
            log.error(LogConstants.LOG_OFFICE_ID_NOT_FOUND, userLoggedIn,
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
            log.error(LogConstants.LOG_DATE_NOT_AFTER,
                    userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DATES);
        }
    }


    public void deleteCalendariosVacacionesPorAnio(Integer periodoAplicacion) throws IntranetException {
        calendarioVacacionesRepository.deleteCalendariosVacacionesPorAnio(periodoAplicacion);
    }

    public List<java.sql.Date> getWorkdaysBetweenDatesCron(Date fechaInicio, Date fechaFin, Integer idOficina) {
        if (fechaInicio == null || fechaFin == null || idOficina == null) return List.of();

        return calendarioRepository.findWorkdaysBetweenDatesByOffice(
                new java.sql.Date(fechaInicio.getTime()),
                new java.sql.Date(fechaFin.getTime()),
                idOficina
        );
    }
}