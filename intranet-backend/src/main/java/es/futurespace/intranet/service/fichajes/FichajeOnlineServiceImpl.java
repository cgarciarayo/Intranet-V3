package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.excel.ConsultaFichajesExcelView;
import es.futurespace.intranet.excel.ConsultaHorasTotalesExcelView;
import es.futurespace.intranet.excel.DesgloseMensualExcelView;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.AcFichajesErroneosRepository;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.ValidationService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.*;

import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;

/**
 * Esta clase contiene los métodos para la gestión de las operaciones relacionadas con los fichajes
 * online. Implementa la interfaz FichajeOnlineService.
 */

@Service
public class FichajeOnlineServiceImpl implements FichajeOnlineService {

    private static final Logger log = FsLogManager.getLogger(FichajeOnlineServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private static final String PATRON_FECHA = "LLL-yyyy";
    private static final String FICHAJES_LITERAL = "fichajes";
    private static final String CONTENIDO_LITERAL = "contenido";
    private static final String CONTENT_DISPOSITION = "Content-Disposition";

    private final AcFichajesRepository acFichajesRepository;
    private final AcFichajesErroneosRepository acFichajesErroneosRepository;

    private final AcHorasTotalesRepository acHorasTotalesRepository;

    private final ConsultaFichajesExcelView consultaFichajesExcelView;

    private final ConsultaHorasTotalesExcelView consultaHorasTotalesExcelView;

    private final DesgloseMensualExcelView desgloseMensualExcelView;

    private final EmpleadosService empleadosService;

    @Autowired
    public FichajeOnlineServiceImpl(AcFichajesRepository acFichajesRepository,
                                    AcFichajesErroneosRepository acFichajesErroneosRepository, AcHorasTotalesRepository acHorasTotalesRepository,
                                    ConsultaFichajesExcelView consultaFichajesExcelView, ConsultaHorasTotalesExcelView consultaHorasTotalesExcelView,
                                    DesgloseMensualExcelView desgloseMensualExcelView, EmpleadosService empleadosService) {
        this.acFichajesRepository = acFichajesRepository;
        this.acFichajesErroneosRepository = acFichajesErroneosRepository;
        this.acHorasTotalesRepository = acHorasTotalesRepository;
        this.consultaFichajesExcelView = consultaFichajesExcelView;
        this.consultaHorasTotalesExcelView = consultaHorasTotalesExcelView;
        this.desgloseMensualExcelView = desgloseMensualExcelView;
        this.empleadosService = empleadosService;
    }


    /**
     * Método para dar de alta una fichaje de cualquiera de los 3 tipos (conexión, desconexión y pausa)
     *
     * @param empleado       que está haciendo el fichaje
     * @param connectionType tipo de fichaje
     * @return el accessFichaje que se da de alta
     * @throws IntranetException cuando se intenta hacer un fichaje con el mismo estado que el del último registro
     */
    public AcFichajes setNewFichajeOnline(EmEmpleados empleado, String connectionType) throws IntranetException {
        AcFichajes acFichajes = new AcFichajes();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        acFichajes.setIdCiaEmpleado(empleado.getIdCiaEmpleado());

        AcTipoProcedencia acTipoProcedencia = new AcTipoProcedencia();
        acTipoProcedencia.setIdProcedencia(ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia());
        acFichajes.setAcTipoProcedencia(acTipoProcedencia);

        AcTipoFichaje acTipoFichaje = new AcTipoFichaje();
        if (connectionType.equals(TipoFichajesEnum.CONEXION.getNombreTipoFichajes())) {
            acTipoFichaje.setTipoFichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje());
        } else if (connectionType.equals(TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes())) {
            acTipoFichaje.setTipoFichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje());
        } else if (connectionType.equals(TipoFichajesEnum.PAUSA.getNombreTipoFichajes())) {
            acTipoFichaje.setTipoFichaje(TipoFichajesEnum.PAUSA.getIdTipoFichaje());
        } else {
            log.error("Unrecognized check out type");
            throw new IntranetException(ErroresEnum.CHECK_OUT_UNRECOGNIZED);
        }
        acFichajes.setAcTipoFichaje(acTipoFichaje);

        try {
            AcFichajes lastAcFichaje = acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(
                    empleado.getIdCiaEmpleado(), ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia());
            if (lastAcFichaje == null) {
                acFichajesRepository.save(acFichajes);
                return acFichajes;
            }
            //Si el último fichaje también es de conexión, se considera que ha habido un error, no se pueden realizar
            //2 conexiones consecutivas
            if (connectionType.equals(TipoFichajesEnum.CONEXION.getNombreTipoFichajes()) &&
                    lastAcFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()) {
                log.error("[{}] Employee with idCia:{} is already connected",
                        userLoggedIn, empleado.getIdCiaEmpleado());
                throw new IntranetException(ErroresEnum.ALREADY_CONNECTED_ERROR);

            } else if (connectionType.equals(TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes()) &&
                    lastAcFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()) {
                log.error("[{}] Employee with idCia:{} is already disconnected",
                        userLoggedIn, empleado.getIdCiaEmpleado());
                throw new IntranetException(ErroresEnum.ALREADY_DISCONNECTED_ERROR);

            } else if (connectionType.equals(TipoFichajesEnum.PAUSA.getNombreTipoFichajes()) &&
                    lastAcFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.PAUSA.getIdTipoFichaje()) {
                log.error("[{}] Employee with idCia:{} is already paused",
                        userLoggedIn, empleado.getIdCiaEmpleado());
                throw new IntranetException(ErroresEnum.ALREADY_PAUSED_ERROR);

            } else {
                acFichajesRepository.save(acFichajes);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, empleado, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, empleado, Utilities.printStackTrace(e));
            throw e;
        }

        return acFichajes;
    }


    /**
     * Método para obtener la ultima conexión del empleado
     *
     * @param empleado empleado del que se quieren obtener los datos
     * @return el accessFichaje que se necesita para obtener el tiempo de la ultima conexion
     */

    public AcFichajes getLastConnexion(EmEmpleados empleado, Integer idProcedencia) {
        AcFichajes lastFichaje;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting last check out of employee with idCia: {}"
                , userLoggedIn, empleado.getIdCiaEmpleado());
        try {
            lastFichaje = acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(empleado.getIdCiaEmpleado(),
                    idProcedencia);
            if (lastFichaje == null) {
                String user = empleado.getEmail();
                user = user.substring(0, empleado.getEmail().indexOf('@'));
                log.info("[{}] - No previous online check out, first connection", user);
                return null;
            }

            return lastFichaje;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para obtener el último registro de fichajes en función del empleado, el idProcedencia y el tipo
     * de fichaje
     *
     * @param empleado       empleado sobre el que se quiere consultar los fichajes
     * @param idProcedencia  id del lugar en el que se ha hecho el fichaje
     * @param idCheckOutType id del tipo de fichaje
     * @return String en formato YYYY-MM-DD hh:mm:ss con la fecha y hora del registro mas reciente que cumple los
     * criterios de búsqueda
     */
    public Date getLastConnectionDateByType(EmEmpleados empleado, Integer idProcedencia, Integer idCheckOutType) {
        AcFichajes lastFichaje;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting check out of employee with idCia: {}"
                , userLoggedIn, empleado.getIdCiaEmpleado());
        try {
            lastFichaje = acFichajesRepository.getLastAcFichajesByIdCiaAndIdProcedenciaAndIdTipoFichaje(
                    empleado.getIdCiaEmpleado(), idProcedencia, idCheckOutType);
            if (lastFichaje == null) {
                String user = empleado.getEmail();
                user = user.substring(0, empleado.getEmail().indexOf('@'));
                log.info("[{}] - No previous online check out, first connection", user);
                return null;
            }
            if (lastFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()) {
                AcFichajes fichajeConexionAfterDesconexion = acFichajesRepository.getFirstFichajeOfPeriod(
                        empleado.getIdCiaEmpleado(), idProcedencia);
                if (fichajeConexionAfterDesconexion != null) {
                    lastFichaje = fichajeConexionAfterDesconexion;
                }
            }
            return lastFichaje.getHoraFichaje();
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Consulta para obtener la hora y fecha actual del servidor de la base de datos como un String (al usar un string
     * no se ve afectado por los datos de zonas horarias)
     *
     * @return String en formato YYYY-MM-DD hh:mm:ss
     */

    public Date getDatabaseCurrentTimestamp() {
        return acFichajesRepository.getDatabaseCurrentTimestamp();
    }

    /**
     * Método para obtener registros con las pausas del empleado en el dia actual
     *
     * @param id idCia del empelado del que se van a consultar las pausas
     * @return la lista con las fechas como un String de las pausas y conexiones del dia actual en formato
     * YYYY-MM-DD hh:mm:ss
     */

    public List<Date> getTimesPause(Integer id) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getTimesPause", userLoggedIn);

        List<Date> fichajesPausa = new ArrayList<>();
        List<AcFichajes> fichajesList;

        AcFichajes fichajePausa = new AcFichajes();

        int idProcedencia = 0;

        boolean fichajeAnteriorPausa = false;

        try {
            fichajesList = acFichajesRepository.getFichajesOnDate(id, idProcedencia);
            if (!fichajesList.isEmpty()) {
                for (AcFichajes fichajes : fichajesList) {
                    if (fichajes.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.PAUSA.getIdTipoFichaje()
                            && !fichajeAnteriorPausa) {
                        fichajePausa = fichajes;
                        fichajeAnteriorPausa = true;
                    }
                    if (fichajeAnteriorPausa) {
                        if (fichajes.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()) {
                            fichajesPausa.add(fichajePausa.getHoraFichaje());
                            fichajesPausa.add(fichajes.getHoraFichaje());
                            fichajeAnteriorPausa = false;
                        }
                        if (fichajes.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()) {
                            fichajeAnteriorPausa = false;
                        }
                    }

                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return fichajesPausa;
    }

    /*SERVICIOS DE CONSULTA FICHAJES*/

    /**
     * Metodo que recibidos una fecha de inicio, de fin y una lista de ids de empleados, devuelve un mapa que relaciona
     * empleados con sus fichajes en ese rango de fechas
     *
     * @param fechaInicio Fecha de Inicio en el intervalo
     * @param fechaFin    Fecha de Fin en el intervalo
     * @param idList      Lista de los ids
     * @param userLogin   El usuario loggeado
     * @return Un mapa que relaciona ids con su lista de fichajes
     * @throws IntranetException Si Alguna de las validaciones falla
     */
    @Override
    public List<Pair<Pair<Integer, String>, List<AcFichajes>>> getAllFichajesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException {
        List<Pair<Pair<Integer, String>, List<AcFichajes>>> result = new ArrayList<>();
        Pair<Integer, String> key;
        validateList(idList);
        validateDatesParameters(fechaInicio, fechaFin);
        if (!idList.isEmpty()) {
            for (Integer id : idList) {
                log.info("[{}] Poniendo fichajes de id {}", userLogin, id);
                EmEmpleados emp = empleadosService.findEmpleadoByIdCia(id);
                key = Pair.of(emp.getIdCiaEmpleado(), emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido());
                result.add(Pair.of(key, acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, id)));
            }
        } else {
            List<EmEmpleados> empleadosList = empleadosService.getAllEmployees(true, FICHAJES_LITERAL);

            for (EmEmpleados e : empleadosList) {
                log.info("[{}] Poniendo fichajes de id {}", userLogin, e.getIdCiaEmpleado());
                key = Pair.of(e.getIdCiaEmpleado(), e.getNombre() + " " + e.getPrimerApellido() + " " + e.getSegundoApellido());
                result.add(Pair.of(key, acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, e.getIdCiaEmpleado())));
            }

        }

        return result;
    }

    /**
     * Metodo que recibidos una fecha de inicio y de fin devuelve una lista con todos los fichajes erróneos de ese periodo de tiempo
     *
     * @param fechaInicio Fecha de Inicio en el intervalo
     * @param fechaFin    Fecha de Fin en el intervalo
     * @param userLogin   El usuario loggeado
     * @return Una lista con los fichajes erróneos
     * @throws IntranetException Si Alguna de las validaciones falla
     */
    @Override
    @Transactional
    public List<AcFichajesErroneos> getAllFichajesErroneosByFechas(Date fechaInicio, Date fechaFin, String userLogin) throws IntranetException {
        List<AcFichajesErroneos> list;
        validateDatesParameters(fechaInicio, fechaFin);
        list = acFichajesErroneosRepository.getFichajesErroneosByFechas(fechaInicio, fechaFin);

        return list;
    }

    @Override
    public List<AcFichajesHorasTotalesDTO> getAllHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, Boolean desglose, String userLogin) throws IntranetException {
        validateList(idList);
        validateDatesParameters(fechaInicio, fechaFin);
        List<AcFichajesHorasTotalesDTO> result = new ArrayList<>();
        List<AcFichajesHorasTotales> acFichajesHorasTotalesList = null;

        List<EmEmpleados> empleadosList = idList.isEmpty() ? empleadosService.getAllEmployees(true, FICHAJES_LITERAL) : empleadosService.findEmpleadosByIdsCia(idList);
        for (EmEmpleados e : empleadosList) {
            Integer idCiaEmpleado = e.getIdCiaEmpleado();
            String fullName = e.getNombre() + " " + e.getPrimerApellido() + " " + e.getSegundoApellido();
            log.info("[{}] Poniendo Horas Totales de id {}", userLogin, idCiaEmpleado);

            if (Boolean.FALSE.equals(desglose)) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(fechaInicio);
                cal.set(Calendar.DATE, cal.getActualMinimum(Calendar.DATE));
                fechaInicio = cal.getTime();
                cal.setTime(fechaFin);
                cal.set(Calendar.DATE, cal.getActualMaximum(Calendar.DATE));
                fechaFin = cal.getTime();
                acFichajesHorasTotalesList = acHorasTotalesRepository.getHorasTotalesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, idCiaEmpleado);
                AcFichajesHorasTotalesDTO acFichajesHorasTotalesDTO = new AcFichajesHorasTotalesDTO();
                acFichajesHorasTotalesDTO.setIdCiaEmpleado(idCiaEmpleado);
                acFichajesHorasTotalesDTO.setTiempoTotal(calculateTiempoTotal(acFichajesHorasTotalesList));
                acFichajesHorasTotalesDTO.setTiempoMes(calculateTiempoMes(fechaInicio, fechaFin, acFichajesHorasTotalesList));
                acFichajesHorasTotalesDTO.setFechaInicio(fechaInicio);
                acFichajesHorasTotalesDTO.setFechaFin(fechaFin);
                acFichajesHorasTotalesDTO.setNombreCompleto(fullName);
                result.add(acFichajesHorasTotalesDTO);
            } else {
                acFichajesHorasTotalesList = acHorasTotalesRepository.getHorasTotalesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, idCiaEmpleado);
                AcFichajesHorasTotalesDTO acFichajesHorasTotalesDTO = new AcFichajesHorasTotalesDTO();
                acFichajesHorasTotalesDTO.setIdCiaEmpleado(idCiaEmpleado);
                acFichajesHorasTotalesDTO.setTiempoTotal(calculateTiempoTotal(acFichajesHorasTotalesList));
                acFichajesHorasTotalesDTO.setTiempoDia(acFichajesHorasTotalesList);
                acFichajesHorasTotalesDTO.setFechaInicio(fechaInicio);
                acFichajesHorasTotalesDTO.setFechaFin(fechaFin);
                acFichajesHorasTotalesDTO.setNombreCompleto(fullName);
                result.add(acFichajesHorasTotalesDTO);
            }
        }
        return result;
    }

    private Integer calculateTiempoTotal(List<AcFichajesHorasTotales> tiemposDia) {
        return tiemposDia.stream().mapToInt(AcFichajesHorasTotales::getTiempoTotal).sum();
    }

    private List<Pair<String, Integer>> calculateTiempoMes(Date fechaInicio, Date fechaFin, List<AcFichajesHorasTotales> fichajesHorasList) {
        List<Pair<String, Integer>> result = new ArrayList<>();
        SimpleDateFormat format = new SimpleDateFormat(PATRON_FECHA);
        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaInicio);
        cal.set(Calendar.DATE, cal.getActualMaximum(Calendar.DATE));
        Date fechaFinAux = cal.getTime();
        do {
            Date finalFechaInicio = fechaInicio;
            Date finalFechaFinAux = fechaFinAux;
            Integer horasDiasAlMes = fichajesHorasList.stream().filter(d -> !d.getFechaJornada().before(finalFechaInicio) && !d.getFechaJornada().after(finalFechaFinAux)).mapToInt(AcFichajesHorasTotales::getTiempoTotal).sum();
            result.add(Pair.of(format.format(cal.getTime()).toUpperCase(), horasDiasAlMes));
            cal.add(Calendar.MONTH, 1);
            cal.set(Calendar.DATE, cal.getActualMinimum(Calendar.DATE));
            fechaInicio = cal.getTime();
            cal.set(Calendar.DATE, cal.getActualMaximum(Calendar.DATE));
            fechaFinAux = cal.getTime();
        } while (fechaInicio.before(fechaFin));

        return result;
    }

    @Override
    public ModelAndView getHorasTotalesExcel(List<Integer> idList, Date fechaInicio, Date fechaFin, Boolean desglose, HttpServletResponse response, String userLogged) {
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        List<Integer> auxIdList = new ArrayList<>();

        if (idList.isEmpty()) {
            List<EmEmpleados> empleadosList = empleadosService.getAllEmployees(true, FICHAJES_LITERAL);
            for (EmEmpleados e : empleadosList) {
                auxIdList.add(e.getIdCiaEmpleado());
            }
            idList = auxIdList;
        }
        try {
            List<AcFichajesHorasTotalesDTO> listaHorasTotales = getAllHorasTotalesByFechasAndId(fechaInicio, fechaFin, idList, desglose, userLogged);

            for (AcFichajesHorasTotalesDTO acFichajesHorasTotalesDTO : listaHorasTotales) {
                acFichajesHorasTotalesDTO.setFechaInicio(fechaInicio);
                acFichajesHorasTotalesDTO.setFechaFin(fechaFin);
                EmEmpleados e = empleadosService.findEmpleadoByIdCia(acFichajesHorasTotalesDTO.getIdCiaEmpleado());
                acFichajesHorasTotalesDTO.setNombreCompleto(e.getNombre() + " " + e.getPrimerApellido() + " " + e.getSegundoApellido());
            }
            mapaAuxiliar.put(CONTENIDO_LITERAL, listaHorasTotales);
        } catch (IntranetException e) {
            e.printStackTrace();
        }
        if (Boolean.TRUE.equals(desglose)) {
            response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"ConsultaHorasTotales.xlsx\"");
            return new ModelAndView(consultaHorasTotalesExcelView, mapaAuxiliar);
        } else {
            response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"DesgloseMensual.xlsx\"");
            return new ModelAndView(desgloseMensualExcelView, mapaAuxiliar);
        }
    }

    /**
     * Metodo que devuelve un Excel de las tablas vistas en front
     *
     * @param fichajesPorEmpleado El mapa de fichajes por empleado que convertir a excel
     * @param fechaInicio         Fecha de inicio para la busqueda
     * @param fechaFin            Fecha de fin para la busqueda
     * @param response            El response donde se metera el excel
     * @return El ModelAndView del excel
     */
    @Override
    public ModelAndView getConsultaExcel(List<Pair<Pair<Integer, String>, List<AcFichajes>>> fichajesPorEmpleado, Date fechaInicio, Date fechaFin, HttpServletResponse response) {
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        List<Date> listaFechas = new ArrayList<>();
        listaFechas.add(fechaInicio);
        listaFechas.add(fechaFin);
        if (fichajesPorEmpleado.isEmpty()) {
            List<EmEmpleados> empleadosList = empleadosService.getAllEmployees(true, FICHAJES_LITERAL);

            mapaAuxiliar.put(CONTENIDO_LITERAL, empleadosList);
        } else {
            mapaAuxiliar.put(CONTENIDO_LITERAL, fichajesPorEmpleado);
        }
        mapaAuxiliar.put("fechas", listaFechas);
        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"fichajesPorEmpleado.xlsx\"");
        return new ModelAndView(consultaFichajesExcelView, mapaAuxiliar);
    }

    private void validateList(List<Integer> idList) throws IntranetException {

        if (idList != null && ValidationService.hasRepeatedElements(idList)) {
            log.error("The list has repeated items. Throwing {}", IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.REPEATED_EMPLOYEES_IDS);
        }

    }

    private void validateDatesParameters(Date fechaInicio, Date fechaFin) throws IntranetException {

        if (fechaFin == null || fechaInicio == null) {
            log.error("Date can't be null: startDate {}; endDate {}. Throwing {}",
                    fechaInicio, fechaFin, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_SERCH_PARAMETERS);
        }
        if (ValidationService.isDateAfterOrEqualToday(fechaInicio)) {
            log.error("Start date cannot be after or equal end date: startDate {}; endDate {}. Throwing {}", fechaInicio, fechaFin, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_ACTUAL);
        }
        if (ValidationService.isDate1AfterDate2(fechaInicio, fechaFin)) {
            log.error("Start date cannot be after end date: startDate {}; endDate {}. Throwing {}", fechaInicio, fechaFin, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL);
        }

    }
}
