package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CalendarioOnStartUpCache;
import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.entity.vacaciones.EmVacacionesAdmin;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.CalendarioRepository;
import es.futurespace.intranet.repository.vacaciones.EmVacacionesAdminRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class CalendarioServiceImpl implements CalendarioService{

    private static final Logger log = FsLogManager.getLogger(CalendarioServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private CalendarioRepository calendarioRepository;

    @Autowired
    private EmVacacionesAdminRepository emVacacionesAdminRepository;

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
    public List<ClCalendario> createDia(List<ClCalendario> dias, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {} {}", userLoggedIn, dias, dias.size());
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            for (int i=0 ; i<dias.size() ; i++) {
                //añadimos el usuario creación al objeto y lo insertamos
                dias.get(i).setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                //Validacion
                validateDia(dias.get(i), userLoggedIn);
                log.info("{}", dias);
                calendarioRepository.save(dias.get(i));
            }
            log.debug("[{}] {} Calendario", userLoggedIn, dias);
            calendarioCache.reconfigure();
            return dias;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public ClCalendario createJornada(ClCalendario calendario, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {}", userLoggedIn, calendario);
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            //Validacion
            validateDia(calendario, userLoggedIn);
            //añadimos el usuario creación al objeto y lo insertamos
            calendario.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            log.info("{}", calendario);
            calendario = calendarioRepository.save(calendario);
            log.debug("[{}] {} Calendario", userLoggedIn, calendario);
            calendarioCache.reconfigure();
            return calendario;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    // Metodo hecho por dfblanco, hay que cambiarlo para que llame a la cache y esas cosas
    @Override
    public Integer getDiasFutureEnIntervalo(java.sql.Date fechaInicio, java.sql.Date fechaFin, Integer procedencia) throws IntranetException {
        return calendarioRepository.getDiasEnUnIntervalo(fechaInicio, fechaFin, procedencia);
    }

    @Override
    public EmVacacionesAdmin createCaducidad(EmVacacionesAdmin fechaCaducidad, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {} {}", userLoggedIn, fechaCaducidad);
            validateCaducidad(fechaCaducidad, userLoggedIn);
            emVacacionesAdminRepository.save(fechaCaducidad);
            return fechaCaducidad;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public ClCalendario updateDay(ClCalendario clCalendario, String userLoggedIn) throws Exception {
        return null;
    }

    @Override
    public List<Integer> eliminarDias(List<Integer> idDias, String userLoggedIn) throws Exception {
        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            ClCalendario diaEliminado;
            for (int i = 0; i < idDias.size(); i++) {
                log.info("{}", idDias.get(i));
                diaEliminado = calendarioCache.getDiasById(idDias.get(i));
                validateDia(diaEliminado, userLoggedIn);
                diaEliminado.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
                calendarioRepository.save(diaEliminado);
                calendarioRepository.deleteDia(diaEliminado.getIdCalendario());
                log.debug("[{}] Dia con id[{}] elimiado. Usuario_baja=[{}], fBaja=[{}]",
                        userLoggedIn, idDias.get(i), diaEliminado.getIdCiaUsuarioModi(), diaEliminado.getFechaModi());
            }
            calendarioCache.reconfigure();
            return idDias;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

//    /**
//     * Método para validar que una jornada no sea nula
//     * @param calendario
//     * @param userLoggedIn
//     */
//    private void validateJornada(ClCalendario calendario, String userLoggedIn) throws IntranetException{
//        log.debug("Validando jornada [{}] [{}]",calendario, userLoggedIn);
//        Date fechaInicio = calendario.getFechaInicio();
//        Date fechaFin = calendario.getFechaFin();
//        String nombre = calendario.getNombre();
//        Integer idOficina = calendario.getIdOficina();
//        if(fechaInicio == null || fechaFin == null || nombre == null || idOficina == null){
//            log.error("[{}] Fecha con campo null. Lanzando {}", userLoggedIn,
//                    IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.INVALID_DAY);
//        }
//    }

    /**
     * Método para validar que una jornada no sea nula
     * @param dia
     * @param userLoggedIn
     */
    private void validateDia(ClCalendario dia, String userLoggedIn) throws IntranetException{
        log.debug("Validando dia [{}] [{}]",dia, userLoggedIn);
        Date fechaInicio = dia.getFechaInicio();
        Date fechaFin = dia.getFechaFin();
        String nombre = dia.getNombre();
        Integer idOficina = dia.getIdOficina();
        if(fechaInicio == null || fechaFin == null || nombre == null || idOficina == null){
            log.error("[{}] Fecha con campo null. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DAY);
        }
    }

    private void validateCaducidad(EmVacacionesAdmin caducidad, String userLoggedIn) throws IntranetException{
        log.debug("Validando dia [{}] [{}]",caducidad, userLoggedIn);
        String descripcion = caducidad.getDescripcion();
        Integer diasVacaciones = caducidad.getNumVacaciones();
        Date fechaCaducidad = caducidad.getFechaCaducidad();
        if(descripcion == null || diasVacaciones == null || fechaCaducidad == null){
            log.error("[{}] Fecha con campo null. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DAY);
        }
    }
}
