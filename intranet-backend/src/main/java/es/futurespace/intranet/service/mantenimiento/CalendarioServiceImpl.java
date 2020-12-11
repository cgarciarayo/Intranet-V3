package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CalendarioOnStartUpCache;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.CalendarioRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class CalendarioServiceImpl implements CalendarioService{

    private static final Logger log = FsLogManager.getLogger(SectoresServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private CalendarioRepository calendarioRepository;

    @Override
    public List<ClCalendario> getDaysCalendar(String userLoggedIn, Integer idOficina){
        try{
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            List<ClCalendario> clCalendario = null;
            if (idOficina == 1){
                List<ClCalendario> clCalendarioMadrid = calendarioCache.getDiasMadrid();
                log.debug("[{}] clCalendario.size = {}", userLoggedIn, clCalendarioMadrid.size());
                clCalendario = clCalendarioMadrid;
            }
            else if (idOficina == 2){
                List<ClCalendario> clCalendarioCuenca = calendarioCache.getDiasCuenca();
                log.debug("[{}] clCalendario.size = {}", userLoggedIn, clCalendarioCuenca.size());
                clCalendario = clCalendarioCuenca;
            }
            return clCalendario;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public ClCalendario createDay(ClCalendario clCalendario, String userLoggedIn) throws Exception {
        return null;
    }

    @Override
    public ClCalendario updateDay(ClCalendario clCalendario, String userLoggedIn) throws Exception {
        return null;
    }

    @Override
    public ClCalendario dischargeDay(ClCalendario clCalendario, String userLoggedIn) throws Exception {
        return null;
    }

    /**
     * Método para validar que una jornada no sea nula
     * @param fechaInicio
     * @param fechaFin
     * @param userLoggedIn
     */
    private void validateDay(Date fechaInicio, Date fechaFin, String nombre, Integer idOficina, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando jornada [{}] [{}] [{}] [{}]",fechaInicio, fechaFin, nombre, idOficina, userLoggedIn);
        if(fechaInicio == null || fechaFin == null || nombre == null || idOficina == null){
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DAY);
        }
    }
}
