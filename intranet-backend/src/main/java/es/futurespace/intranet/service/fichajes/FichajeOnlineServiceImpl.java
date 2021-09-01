package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.entity.fichajes.AcTipoFichaje;
import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.excel.ConsultaFichajesExcelView;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import es.futurespace.intranet.utils.ValidationService;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

import static es.futurespace.intranet.utils.Constants.*;

/**
 * Esta clase contiene los métodos para la gestión de las operaciones relacionadas con los fichajes
 * online. Implementa la interfaz FichajeOnlineService.
 */

@Service
public class FichajeOnlineServiceImpl implements FichajeOnlineService {

    private static final Logger log = FsLogManager.getLogger(FichajeOnlineServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final AcFichajesRepository acFichajesRepository;

    private final AcHorasTotalesRepository acHorasTotalesRepository;

    private final ConsultaFichajesExcelView consultaFichajesExcelView;

    private final Environment env;

    @Autowired
    public FichajeOnlineServiceImpl (AcFichajesRepository acFichajesRepository,
                                     AcHorasTotalesRepository acHorasTotalesRepository,
                                     ConsultaFichajesExcelView consultaFichajesExcelView,
                                     Environment env){
        this.acFichajesRepository = acFichajesRepository;
        this.acHorasTotalesRepository= acHorasTotalesRepository;
        this.consultaFichajesExcelView = consultaFichajesExcelView;
        this.env = env;
    }



    /**
     * Método para dar de alta una fichaje de cualquiera de los 3 tipos (conexión, desconexión y pausa)
     * @param empleado que está haciendo el fichaje
     * @param connectionType tipo de fichaje
     * @return el accessFichaje que se da de alta
     * @throws IntranetException cuando se intenta hacer un fichaje con el mismo estado que el del último registro
     */
    public AcFichajes setNewFichajeOnline (EmEmpleados empleado, String connectionType) throws IntranetException {
        AcFichajes acFichajes = new AcFichajes();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        acFichajes.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
        acFichajes.setTarjeta(empleado.getTarjeta());
        acFichajes.setAcTipoProcedencia(new AcTipoProcedencia(ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia()));

        if (connectionType.equals(TipoFichajesEnum.CONEXION.getNombreTipoFichajes())) {
            acFichajes.setAcTipoFichaje(new AcTipoFichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje()));
        } else if (connectionType.equals(TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes())) {
            acFichajes.setAcTipoFichaje(new AcTipoFichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()));
        } else if (connectionType.equals(TipoFichajesEnum.PAUSA.getNombreTipoFichajes())) {
            acFichajes.setAcTipoFichaje(new AcTipoFichaje(TipoFichajesEnum.PAUSA.getIdTipoFichaje()));
        }else {
            log.error("Unrecognized check out type");
            throw new IntranetException(ErroresEnum.CHECK_OUT_UNRECOGNIZED);
        }

        try{
            AcFichajes lastAcFichaje = acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(
                    empleado.getIdCiaEmpleado(), ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia());
            if (lastAcFichaje==null){
                acFichajesRepository.save(acFichajes);
            }
            //Si el último fichaje también es de conexión, se considera que ha habido un error, no se pueden realizar
            //2 conexiones consecutivas
            if(connectionType.equals(TipoFichajesEnum.CONEXION.getNombreTipoFichajes()) &&
                    lastAcFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje())
            {
                log.error("[{}] Employee with idCia:{} is already connected",
                        userLoggedIn , empleado.getIdCiaEmpleado());
                throw new IntranetException(ErroresEnum.ALREADY_CONNECTED_ERROR);

            }else if (connectionType.equals(TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes())  &&
                    lastAcFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje())
            {
                log.error("[{}] Employee with idCia:{} is already disconnected",
                        userLoggedIn , empleado.getIdCiaEmpleado());
                throw new IntranetException(ErroresEnum.ALREADY_DISCONNECTED_ERROR);

            }else if (connectionType.equals(TipoFichajesEnum.PAUSA.getNombreTipoFichajes())  &&
                    lastAcFichaje.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.PAUSA.getIdTipoFichaje())
            {
                log.error("[{}] Employee with idCia:{} is already paused",
                        userLoggedIn , empleado.getIdCiaEmpleado());
                throw new IntranetException(ErroresEnum.ALREADY_PAUSED_ERROR);

            } else{
                acFichajesRepository.save(acFichajes);
            }
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, empleado,e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, empleado,Utilities.printStackTrace(e));
            throw e;
        }

        return acFichajes;
    }



    /**
     * Método para obtener la ultima conexion del empleado
     * @param empleado empleado del que se quieren obtener los datos
     * @return el accessFichaje que se necesita para obtener el tiempo de la ultima conexion
     */

    public AcFichajes getLastConnexion(EmEmpleados empleado, Integer idProcedencia){
        AcFichajes lastFichaje;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting last check out of employee with idCia: {}"
                , userLoggedIn, empleado.getIdCiaEmpleado());
        try{
            lastFichaje = acFichajesRepository.getLastAcFichajesByIdCiaEmpleadoAndIdProcedencia(empleado.getIdCiaEmpleado(),
                    idProcedencia);
            if (lastFichaje == null){
                String user = empleado.getEmail();
                user = user.substring(0,empleado.getEmail().indexOf('@'));
                log.info("[{}] - No previous online check out, first connection",user);
            }
            log.debug("Fecha y hora ultima conexion: {}", lastFichaje.getHoraFichaje());
            return lastFichaje;

        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para obtener el último registro de fichajes en función del empleado, el idProcedencia y el tipo
     * de fichaje
     * @param empleado empleado sobre el que se quiere consultar los fichajes
     * @param idProcedencia id del lugar en el que se ha hecho el fichaje
     * @param idCheckOutType id del tipo de fichaje
     * @return String en formato YYYY-MM-DD hh:mm:ss con la fecha y hora del registro mas reciente que cumple los
     *          criterios de búsqueda
     */
    public Date getLastConnectionDateByType(EmEmpleados empleado, Integer idProcedencia, Integer idCheckOutType) {
        AcFichajes lastFichaje;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting check out of employee with idCia: {}"
                , userLoggedIn, empleado.getIdCiaEmpleado());
        try{
            lastFichaje = acFichajesRepository.getLastAcFichajesByIdCiaAndIdProcedenciaAndIdTipoFichaje(
                    empleado.getIdCiaEmpleado(), idProcedencia, idCheckOutType);
            if (lastFichaje == null){
                String user = empleado.getEmail();
                user = user.substring(0,empleado.getEmail().indexOf('@'));
                log.info("[{}] - No previous online check out, first connection",user);
            }
            return lastFichaje.getHoraFichaje();
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Consulta para obtener la hora y fecha actual del servidor de la base de datos como un String (al usar un string
     * no se ve afectado por los datos de zonas horarias)
     * @return String en formato YYYY-MM-DD hh:mm:ss
     */

    public Date getDatabaseCurrentTimestamp(){
        Date currentTime = acFichajesRepository.getDatabaseCurrentTimestamp();
        Date currentServerTime = new Date();
        log.debug("Fecha y hora actual base de datos: {}", currentTime);
        log.debug("Zona horaria actual: {}",TimeZone.getDefault());
        log.debug("Hora actual: {}", currentServerTime);
        log.debug("URL BBDD: {}",env.getProperty("spring.datasource.url"));
        return currentTime;
    }

    /**
     * Método para obtener registros con las pausas del empleado en el dia actual
     * @param id idCia del empelado del que se van a consultar las pausas
     * @return la lista con las fechas como un String de las pausas y conexiones del dia actual en formato
     *          YYYY-MM-DD hh:mm:ss
     */

    public List<Date> getTimesPause(Integer id){

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getTimesPause", userLoggedIn);

        List<Date> fichajesPausa = new ArrayList<>();
        List<AcFichajes>fichajesList;

        AcFichajes fichajePausa = new AcFichajes();

        int idProcedencia = 0;

        boolean fichajeAnteriorPausa = false;

        try{
            fichajesList = acFichajesRepository.getFichajesOnDate(id, idProcedencia);
            if(!fichajesList.isEmpty()) {
                for(AcFichajes fichajes: fichajesList ){
                    if(fichajes.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.PAUSA.getIdTipoFichaje()
                            && !fichajeAnteriorPausa){
                        fichajePausa = fichajes;
                        fichajeAnteriorPausa = true;
                    }
                    if(fichajeAnteriorPausa){
                        if(fichajes.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.CONEXION.getIdTipoFichaje()){
                            fichajesPausa.add(fichajePausa.getHoraFichaje());
                            fichajesPausa.add(fichajes.getHoraFichaje());
                            fichajeAnteriorPausa = false;
                        }
                        if(fichajes.getAcTipoFichaje().getTipoFichaje() == TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()){
                            fichajeAnteriorPausa = false;
                        }
                    }

                }
            }
        }catch (Exception e){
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
     * @param fechaInicio Fecha de Inicio en el intervalo
     * @param fechaFin Fecha de Fin en el intervalo
     * @param idList Lista de los ids
     * @param userLogin El usuario loggeado
     * @return Un mapa que relaciona ids con su lista de fichajes
     * @throws IntranetException Si Alguna de las validaciones falla
     */
    @Override
    public Map<Integer, List<AcFichajes>> getAllFichajesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException{
        Map<Integer, List<AcFichajes>> result = new HashMap<>();
        validateParameters(fechaInicio, fechaFin, idList);
        for(Integer id : idList){
            log.info("[{}] Poniendo fichajes de id {}", userLogin, id);
            result.put(id, acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, id));
        }
        return result;
    }

    @Override
    public Map<Integer, List<AcFichajesHorasTotales>> getAllHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException{
        Map<Integer, List<AcFichajesHorasTotales>> result = new HashMap<>();
        validateParameters(fechaInicio, fechaFin, idList);
        for(Integer id : idList){
            log.info("[{}] Poniendo Horas Totales de id {}", userLogin, id);
            result.put(id, acHorasTotalesRepository.getHorasTotalesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, id));
        }
        return result;
    }

    // TODO estos cambios aún están en desarrollo
    //Cambios Luis
    @Override
    public void getHorasTotales(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException{
        Map<Integer, List<AcFichajesHorasTotales>> result = new HashMap<>();
        validateParameters(fechaInicio, fechaFin, idList);
        log.info("EMPIEZO");
        for(Integer idCia : idList){
            //result.put(id, calculateTotalHours(fechaInicio, fechaFin, id));
            calculateTotalHours(fechaInicio, fechaFin, idCia);
        }
        log.info("TERMINO");
    }

    private List<AcFichajesHorasTotales> calculateTotalHours(Date fechaInicio, Date fechaFin, Integer idCia){
        List<AcFichajes> fichajesList = acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, idCia);

        Map <Long, Integer> fMiliTipo = new TreeMap<>();
        for(AcFichajes fichaje : fichajesList){
            fMiliTipo.put(fichaje.getHoraFichaje().getTime(), fichaje.getAcTipoFichaje().getTipoFichaje());
        }
        return iterateDays(fMiliTipo, idCia);
    }

    /**
     * Método que recorre los días desde fechaInicio hasta fechaFin para encontrar las acciones de fichaje
     * (Acciones de fichaje: CONEXION - 0, DESCONEXION - 1, PAUSA - 2)
     */
    private List<AcFichajesHorasTotales> iterateDays (Map <Long, Integer> map, Integer idCia){
        //recorro el mapa viendo las keys (dias)
        //entro a un dia y compruebo que:
        //      - Primer registro == Conexión
        //      - Si hay pausa --> no cuento tiempo
        //      - Último registro == Desconexión
        List<AcFichajesHorasTotales> result = new ArrayList<>();

        SimpleDateFormat ldtFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        boolean newDay = true;
        LocalDateTime ldtStart = null;
        Set<Long> keys = map.keySet();
        int signState = 0; // -1 - Erroneo, 0 - Conectado, 1 - Desconectado, 2 - Pausa (sin usar)
        long timeWorked = 0L;
        long startWorkingDay = 0L;
        long endWorkingDay;

        // recorro cada registro, puede ser del mismo dia o de otro distinto
        for (Long key : keys) {
            // convierto el objeto key de tipo long (tiempo en milisegundos) en un objeto de tipo localdatetime
            // formateando el formato de la fecha predefinida en Date
            LocalDateTime ldt = LocalDateTime.parse(ldtFormat.format(new Date(key)));

            if (ldtStart == null || (ldtStart.getDayOfYear() != ldt.getDayOfYear() || ldtStart.getYear() != ldt.getYear())) { // si no es el mismo dia --> nuevo dia
                if(map.get(key) == 0) {
                    startWorkingDay = key; //Inicio de jornada
                    ldtStart = ldt;

                    // Evaluar valores y si el fichaje es válido
                    if(signState == 1) {
                        result.add(new AcFichajesHorasTotales(0,new Date(key), idCia, (int) timeWorked, "valido"));
                    }
                    // si el estado del fichaje es conectado quiere decir que la jornada ha terminado sin desconexion -> No valido
                    else if (signState == 0){
                        result.add(new AcFichajesHorasTotales(0,new Date(key), idCia, 0, "no valido"));
                    }
                    // si el estado del fichaje es -1 quiere decir que el fichaje de esa jornada es incongruente
                    else if (signState == -1){
                        result.add(new AcFichajesHorasTotales(0,new Date(key), idCia, 0, "incongruente"));
                    }
                    timeWorked = 0;
                    signState = 0;

                }
                else {
                    signState = -1;
                }
            }
            else {
                // si es el mismo dia --> evaluar pausas, reconexiones y desconexiones
                // compruebo si ha realizado una reconexión y establezco de nuevo el inicio de la jornada
                if(map.get(key)==0 && signState!=-1){
                    if(signState==0){
                        signState = -1;
                    }
                    else {
                        startWorkingDay = key;
                        signState = 0;
                    }
                }
                // compruebo si se ha realizado una desconexión o una pausa y calculo el tiempo de la jornada
                else if((map.get(key)==1 || map.get(key)==2) && signState != -1){
                    if(signState == 1){
                        signState = -1;
                    }
                    else {
                        endWorkingDay = key;
                        timeWorked = timeWorked + (endWorkingDay - startWorkingDay);
                        signState = 1;
                    }
                }
            }
        }
        return result;
    }

/*
        if(newDay){
            if(map.get(key) == 0) {
                startWorkingDay = key; //Inicio de jornada
                newDay = false;
                ldtStart = ldt;
            }
            else System.out.println("DEBUG: FICHAJE ERRONEO");
        }
        else {
            // compruebo si se ha cambiado de dia
            if (!ldtStart.equals(ldt)) { // si no es el mismo dia --> nuevo dia
                newDay = true;
            }
            else{ // si es el mismo dia --> evaluar pausas, reconexiones y desconexiones
                // compruebo si ha realizado una reconexión y establezco de nuevo el inicio de la jornada
                if(map.get(key)==0){
                    startWorkingDay = key;
                }
                // compruebo si se ha realizado una desconexión y calculo el tiempo de la jornada
                else if(map.get(key)==1){
                    endWorkingDay = key;
                    timeWorked = calculateTimeDay(startWorkingDay, endWorkingDay, timeWorked);
                }
                // compruebo si se ha realizado una pausa y calculo el tiempo hasta la pausa
                else if(map.get(key)==2){
                    endWorkingDay = key;
                    timeWorked = calculateTimeDay(startWorkingDay, endWorkingDay, timeWorked);
                }

            }
        }
*/
    // Fin de cambios Luis

    //TODO: Crear un ExcelView
    @Override
    public ModelAndView getHorasTotalesExcel(Map<Integer, List<AcFichajesHorasTotales>> fichajesPorEmpleado, HttpServletResponse response){
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        mapaAuxiliar.put("contenido", fichajesPorEmpleado);
        response.setHeader("Content-Disposition", "attachment; filename=\"fichajesPorEmpleado.xls\"");
        return new ModelAndView(consultaFichajesExcelView, mapaAuxiliar);
    }

    /**
     * Metodo que devuelve un Excel de las tablas vistas en front
     * @param fichajesPorEmpleado El mapa de fichajes por empleado que convertir a excel
     * @param response El response donde se metera el excel
     * @return El ModelAndView del excel
     */
    @Override
    public ModelAndView getConsultaExcel(Map<Integer, List<AcFichajes>> fichajesPorEmpleado, HttpServletResponse response){
        Map<String, Object> mapaAuxiliar = new HashMap<>();
        mapaAuxiliar.put("contenido", fichajesPorEmpleado);
        response.setHeader("Content-Disposition", "attachment; filename=\"fichajesPorEmpleado.xls\"");
        return new ModelAndView(consultaFichajesExcelView, mapaAuxiliar);
    }

    private void validateParameters(Date fechaInicio, Date fechaFin, List<Integer> idList) throws IntranetException{
        if(fechaFin == null || fechaInicio == null || idList == null)
            throw new IntranetException(ErroresEnum.INVALID_SERCH_PARAMETERS);
        if(ValidationService.isDateAfterOrEqualToday(fechaInicio))
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_ACTUAL);
        if(ValidationService.isDate1AfterDate2(fechaInicio, fechaFin))
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL);
        if(ValidationService.hasRepeatedElements(idList))
            throw new IntranetException(ErroresEnum.REPEATED_EMPLOYEES_IDS);
    }
}
