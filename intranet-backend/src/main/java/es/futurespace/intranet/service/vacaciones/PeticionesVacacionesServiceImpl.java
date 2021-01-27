package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.cache.onstartup.CalendarioOnStartUpCache;
import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.repository.vacaciones.PeticionesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

/**
 * Servicio de la Interfaz PeticionesVacacionesService
 */
@Service
public class PeticionesVacacionesServiceImpl implements PeticionesVacacionesService{

    private static final Logger log = FsLogManager.getLogger(PeticionesVacacionesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private PeticionesVacacionesRepository peticionesVacacionesRepository;

    /**
     * Metodo que devuelve todas las peticiones de vacaciones del año en curso
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return peticionesVacacionesList lista de las peticiones de vacaciones
     */
    @Override
    public List<EmPeticionesVacaciones> getAllRequestHollidayCurrentYear(String userLoggedIn) {
        try{
            Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();
            LocalDate date = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy");
            String year = date.format(formatter);
            List<EmPeticionesVacaciones> peticionesVacacionesList = peticionesVacacionesRepository.findRequestHollidayCurrentYear(idCiaEmpleado, year);
            log.debug("[{}] peticionesVacacionesList.size = {}", userLoggedIn, peticionesVacacionesList.size());
            if(log.isTraceEnabled()){
                peticionesVacacionesList.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
            }
            return peticionesVacacionesList;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que devuelve todos los dias del calendrio que hay en bbdd
     * @param userLoggedIn usuario persistido en sesión (usuario loggeado)
     * @param idOficina id de la oficina que se tiene que traer los dias (1=Madrid, 2=Cuenca)
     * @return un DTO con la lista de jornadas y la lista de dias especiales
     */
    @Override
    public CalendarioDTO getCalendario(String userLoggedIn, Integer idOficina){
        CalendarioDTO calendarioDTO = new CalendarioDTO();
        try{
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            if (idOficina == 1){
                List<ClCalendario> clJornadasMadrid = calendarioCache.getJornadasMadrid();
                List<ClCalendario> clDiasEspecialesMadrid = calendarioCache.getDiasMadrid();
                log.debug("[{}] clJornadasMadrid.size = {}", userLoggedIn, clJornadasMadrid.size());
                calendarioDTO.setListaJornadas(clJornadasMadrid);
                calendarioDTO.setListaDias(clDiasEspecialesMadrid);
            }
            else if (idOficina == 2){
                List<ClCalendario> clJornadasCuenca = calendarioCache.getJornadasCuenca();
                List<ClCalendario> clDiasEspecialesCuenca = calendarioCache.getDiasCuenca();
                log.debug("[{}] clJornadasCuenca.size = {}", userLoggedIn, clJornadasCuenca.size());
                calendarioDTO.setListaJornadas(clJornadasCuenca);
                calendarioDTO.setListaDias(clDiasEspecialesCuenca);
            }
            return calendarioDTO;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<EmPeticionesVacaciones> saveHollidayRequests(List<EmPeticionesVacaciones> hollidayRequestsList) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("[{}] save HollidayRequests", userLoggedIn);

        try {

            /* Repeat operations for every holliday day requested */
            EmPeticionesVacaciones requestAux;
            for(int i=0; i<hollidayRequestsList.size(); i++){

                requestAux = hollidayRequestsList.get(i);

                /* Setting params */
                requestAux.setIdCiaUsuarioAlta(userUidCia);
                requestAux.setIdCiaEmpleado(userUidCia);
                requestAux.setIdEstadoVacaciones(10);

                /* Validate requested day */
                validateRequest(requestAux);

                /* Save day requested*/
                peticionesVacacionesRepository.save(requestAux);
            }
            return peticionesVacacionesRepository.findByIdCiaEmpleado(userUidCia);
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<EmPeticionesVacaciones> getUserHollidayRequests(Integer idCiaEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getUserHollidayRequests", userLoggedIn);

        try {
            return peticionesVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public EmPeticionesVacaciones deleteHollidayRequest(Integer idPeticionesVacaciones) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] deleteHollidayRequest", userLoggedIn);

        try {
            EmPeticionesVacaciones deletedHollidayRequest = peticionesVacacionesRepository.getOne(idPeticionesVacaciones);
            peticionesVacacionesRepository.deleteById(idPeticionesVacaciones);
            return deletedHollidayRequest;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    private void validateRequest (EmPeticionesVacaciones request){

    }
}
