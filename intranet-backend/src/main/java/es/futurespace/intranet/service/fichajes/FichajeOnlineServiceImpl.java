package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesMesesDTO;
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
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.hibernate.boot.model.source.spi.EmbeddableMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import es.futurespace.intranet.utils.ValidationService;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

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

    private final EmpleadosService empleadosService;

    @Autowired
    public FichajeOnlineServiceImpl(AcFichajesRepository acFichajesRepository,
                                    AcHorasTotalesRepository acHorasTotalesRepository,
                                    ConsultaFichajesExcelView consultaFichajesExcelView, EmpleadosService empleadosService){
        this.acFichajesRepository = acFichajesRepository;
        this.acHorasTotalesRepository= acHorasTotalesRepository;
        this.consultaFichajesExcelView = consultaFichajesExcelView;
        this.empleadosService = empleadosService;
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
                return acFichajes;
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
                return null;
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
        return acFichajesRepository.getDatabaseCurrentTimestamp();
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
        if(!idList.isEmpty()){
            for(Integer id : idList){
                log.info("[{}] Poniendo fichajes de id {}", userLogin, id);
                result.put(id, acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, id));
            }
        }else{
            List<EmEmpleados> empleadosList = empleadosService.getAllEmployees(true, "fichajes");

            for(EmEmpleados e : empleadosList){
                log.info("[{}] Poniendo fichajes de id {}", userLogin, e.getIdCiaEmpleado());
                result.put(e.getIdCiaEmpleado(), acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, e.getIdCiaEmpleado()));
            }

        }

        return result;
    }

    @Override
    public Map<Integer, List<AcFichajesHorasTotales>> getAllHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin,
                                                                                      List<Integer> idList, String userLogin) throws IntranetException{
        Map<Integer, List<AcFichajesHorasTotales>> result = new HashMap<>();
        validateParameters(fechaInicio, fechaFin, idList);
        for(Integer id : idList){
            log.info("[{}] Poniendo Horas Totales de id {}", userLogin, id);
            result.put(id, acHorasTotalesRepository.getHorasTotalesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, id));
        }
        return result;
    }

    //CAMBIOS LUIS

    @Override
    public Map<Integer, AcFichajesHorasTotalesDTO> getTodasHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin,
                                                                                     List<Integer> idList, String userLogin) throws IntranetException {

        Map<Integer, AcFichajesHorasTotalesDTO> result = new HashMap<>();

        validateParameters(fechaInicio, fechaFin, idList);

        for(Integer idCiaEmpleado : idList){
            log.info("[{}] Poniendo Horas Totales de id {}", userLogin, idCiaEmpleado);
            List<AcFichajesHorasTotales> tiemposDia = acHorasTotalesRepository.getHorasTotalesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, idCiaEmpleado);
            AcFichajesHorasTotalesDTO resultValue = new AcFichajesHorasTotalesDTO(idCiaEmpleado, calculateTiempoTotal(tiemposDia), calculateTiempoMes(tiemposDia), tiemposDia);
            result.put(idCiaEmpleado, resultValue);
        }


        return result;
    }

    @Override
    public Map<Integer, Integer> getHorasTotalesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException {
        Map<Integer, Integer> result = new HashMap<>();
        validateParameters(fechaInicio, fechaFin, idList);

        for(Integer idCiaEmpleado : idList){
            log.info("[{}] Poniendo Horas Totales de id {}", userLogin, idCiaEmpleado);
            result.put(idCiaEmpleado, calculateTiempoTotal(acHorasTotalesRepository.getHorasTotalesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, idCiaEmpleado)));
        }

        return result;
    }

    @Override
    public Map<Integer, List<AcFichajesHorasTotalesMesesDTO>> getHorasMesByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException {
        Map<Integer, List<AcFichajesHorasTotalesMesesDTO>> result = new HashMap<>();
        validateParameters(fechaInicio, fechaFin, idList);

        for(Integer idCiaEmpleado : idList){
            log.info("[{}] Poniendo Horas Mes de id {}", userLogin, idCiaEmpleado);
            result.put(idCiaEmpleado, calculateTiempoMes(acHorasTotalesRepository.getHorasTotalesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, idCiaEmpleado)));
        }

        return result;
    }

    @Override
    public Map<Integer, List<AcFichajesHorasTotales>> getHorasDiaByFechasAndId(Date fechaInicio, Date fechaFin, List<Integer> idList, String userLogin) throws IntranetException {
        Map<Integer, List<AcFichajesHorasTotales>> result = new HashMap<>();
        validateParameters(fechaInicio, fechaFin, idList);

        for(Integer idCiaEmpleado : idList){
            log.info("[{}] Poniendo Horas Día de id {}", userLogin, idCiaEmpleado);
            result.put(idCiaEmpleado, acHorasTotalesRepository.getHorasTotalesByFechasAndIdCiaEmpleado(fechaInicio, fechaFin, idCiaEmpleado));
        }

        return result;
    }

    private Integer calculateTiempoTotal(List<AcFichajesHorasTotales> tiemposDia){
        Integer result = 0;
        for(AcFichajesHorasTotales dia : tiemposDia){
            result += dia.getTiempoTotal();
        }
        return result;
    }

    private List<AcFichajesHorasTotalesMesesDTO> calculateTiempoMes(List<AcFichajesHorasTotales> tiemposDia){
        List<AcFichajesHorasTotalesMesesDTO> result = new ArrayList<>();
        Integer tiempoMes = 0;
        LocalDate diaInicio = LocalDate.MIN;
        
        for(AcFichajesHorasTotales dia : tiemposDia){
            java.sql.Date dateActual = dia.getFechaJornada();
            LocalDate diaActual = dateActual.toLocalDate();
            if((diaActual.getMonthValue() == diaInicio.getMonthValue()) && (diaActual.getYear()==diaInicio.getYear())){
                tiempoMes += dia.getTiempoTotal();
            }
            else {
                if(diaInicio.equals(LocalDate.MIN)){
                    diaInicio = dateActual.toLocalDate();
                    tiempoMes += dia.getTiempoTotal();
                }
                else{
                    result.add(new AcFichajesHorasTotalesMesesDTO(diaInicio.format(DateTimeFormatter.ofPattern("MM - yyyy")), tiempoMes));
                    tiempoMes = dia.getTiempoTotal();
                    diaInicio = dateActual.toLocalDate();
                }
            }
        }
        result.add(new AcFichajesHorasTotalesMesesDTO(diaInicio.format(DateTimeFormatter.ofPattern("MM - yyyy")), tiempoMes));
        return result;
    }


    //CAMBIOS LUIS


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
       // Map<Integer, List<AcFichajes>> result = new HashMap<>();
//        if(fichajesPorEmpleado.isEmpty()){
//            List<EmEmpleados> empleadosList = empleadosService.getAllEmployees(true, "fichajes");
//            for(EmEmpleados e : empleadosList){
//                result.put(e.getIdCiaEmpleado(), acFichajesRepository.getFichajesByFechasAndIdCiaEmpleado(fichajesPorEmpleado.get("horaFichaje"), fechaFin, e.getIdCiaEmpleado()));
//            }
//        }


        Map<String, Object> mapaAuxiliar = new HashMap<>();
        mapaAuxiliar.put("contenido", fichajesPorEmpleado);
        response.setHeader("Content-Disposition", "attachment; filename=\"fichajesPorEmpleado.xls\"");
        return new ModelAndView(consultaFichajesExcelView, mapaAuxiliar);
    }

    private void validateParameters(Date fechaInicio, Date fechaFin, List<Integer> idList) throws IntranetException{

        if(fechaFin == null || fechaInicio == null){
            //log.error("[{}] Start date cannot be after end date: startDate {}; endDate {}. Throwing {}",
              //      userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_SERCH_PARAMETERS);
        }
        if(ValidationService.isDateAfterOrEqualToday(fechaInicio)){
//            log.error("[{}] Start date cannot be after end date: startDate {}; endDate {}. Throwing {}",
//                    userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_ACTUAL);
        }
        if(ValidationService.isDate1AfterDate2(fechaInicio, fechaFin)){
//            log.error("[{}] Start date cannot be after end date: startDate {}; endDate {}. Throwing {}",
//                    userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL);
        }
        if(idList!=null && ValidationService.hasRepeatedElements(idList)){
//            log.error("[{}] Start date cannot be after end date: startDate {}; endDate {}. Throwing {}",
//                    userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.REPEATED_EMPLOYEES_IDS);
        }

    }
}
