package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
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
import org.springframework.stereotype.Service;
import es.futurespace.intranet.utils.ValidationService;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * Esta clase contiene los métodos para la gestión de las operaciones relacionadas con los fichajes
 * online. Implementa la interfaz FichajeOnlineService.
 */

@Service
public class FichajeOnlineServiceImpl implements FichajeOnlineService {

    private static final Logger log = FsLogManager.getLogger(FichajeOnlineServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private AcFichajesRepository acFichajesRepository;

    @Autowired
    private AcHorasTotalesRepository acHorasTotalesRepository;

    @Autowired
    private ConsultaFichajesExcelView consultaFichajesExcelView;


    /**
     * Método para dar de alta un nuevo fichaje
     * @return el accessFichaje que se da de alta
     */

    public AcFichajes createFichaje (AcFichajes acFichajes)throws IntranetException{

        java.util.Date date = new java.util.Date();

        acFichajes.setHoraFichaje(date);

        try{
            acFichajesRepository.save(acFichajes);
        }catch (Exception e){
            log.error("[{}] {}", e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}]", Utilities.printStackTrace(e));
            throw e;
        }

        return acFichajes;
    }

    /**
     * Método para obtener la ultima conexion del empleado
     * @return el accessFichaje que se necesita para obtener el tiempo de la ultima conexion
     */

    public AcFichajes getLastConnexion(Integer id, Integer idProcedencia){

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getLastConnexion", userLoggedIn);

        AcFichajes acFichajes = new AcFichajes();
        try{
            List<AcFichajes> acFichajesList;
            acFichajesList = acFichajesRepository.getUltimaConexion(id, idProcedencia);
            if(!acFichajesList.isEmpty()){
                acFichajes = acFichajesList.get(0);
            }
        }catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return acFichajes;
    }

    /**
     * Método para obtener la fecha de la conexion ultima
     * @return el accessFichaje que se necesita para obtener el tiempo de la ultima conexion
     */

    public Date getTimeConnexion(Integer id){

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getLastConnexion", userLoggedIn);

        Date horaConexion = new Date();
        List<AcFichajes> fichajesList;
        int idProcedencia = 0;
        int tipoConexion = 0;

        try{
            fichajesList = acFichajesRepository.getHoraConexion(id, idProcedencia, tipoConexion);
            if(!fichajesList.isEmpty()) {
                horaConexion = fichajesList.get(0).getHoraFichaje();
            }
        }catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return horaConexion;
    }

    /**
     * Método para obtener la fecha de la conexion ultima
     * @return el accessFichaje que se necesita para obtener el tiempo de la ultima conexion
     */

    public Date getTimePause(Integer id){

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getTimePause", userLoggedIn);

        Date horaConexion = new Date();
        List<AcFichajes> fichajesList;
        int idProcedencia = 0;
        int tipoConexion = 2;

        try{
            fichajesList = acFichajesRepository.getHoraConexion(id, idProcedencia, tipoConexion);
            if(!fichajesList.isEmpty()) {
                horaConexion = fichajesList.get(0).getHoraFichaje();
            }
        }catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return horaConexion;
    }

    /**
     * Método para obtener las pausas del empleado
     * @return el accessFichaje que se necesita para obtener el tiempo de la ultima conexion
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
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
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
