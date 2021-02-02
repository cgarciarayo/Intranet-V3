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

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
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
     *
     * @param userLoggedIn
     * @param idOficina
     * @return
     * @throws IntranetException
     */
    @Override
    public CalendarioDTO getCalendario(String userLoggedIn, Integer idOficina) throws IntranetException {
        CalendarioDTO calendarioDTO = new CalendarioDTO();
        try{
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            validateIdOficina(idOficina, userLoggedIn);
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

    /**
     *
     * @param dias
     * @param userLoggedIn
     * @return
     * @throws IntranetException
     */
    @Override
    public List<ClCalendario> createDia(List<ClCalendario> dias, String userLoggedIn) throws IntranetException {
        try {
            log.debug("[{}] {} {}", userLoggedIn, dias, dias.size());
            List<ClCalendario> diasGuardados = new ArrayList<>();
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            for (int i=0 ; i<dias.size() ; i++) {
                //añadimos el usuario creación al objeto y lo insertamos
                dias.get(i).setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                //Validacion
                validateDia(dias.get(i), userLoggedIn);
                log.info("{}", dias);
                calendarioRepository.save(dias.get(i));
                diasGuardados.add(dias.get(i));
            }
            log.debug("[{}] {} Calendario", userLoggedIn, dias);
            calendarioCache.reconfigure();
            return diasGuardados;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    /**
     *
     * @param calendario
     * @param userLoggedIn
     * @return
     * @throws IntranetException
     */
    @Override
    public ClCalendario createJornada(ClCalendario calendario, String userLoggedIn) throws IntranetException {
        try {
            log.debug("[{}] {}", userLoggedIn, calendario);
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            List<Integer> jornadasEnIntervalo = calendarioRepository.getIdsJornadasEnIntervalo(calendario.getFechaInicio(), calendario.getFechaFin(), calendario.getIdOficina());
            if (!jornadasEnIntervalo.isEmpty()){
                for (Integer idJornadaEnIntervalo : jornadasEnIntervalo) {
                    calendarioRepository.deleteDia(idJornadaEnIntervalo);
                }
            }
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

    /**
     *
     * @param fechaInicio
     * @param fechaFin
     * @param procedencia
     * @return
     * @throws IntranetException
     */
    // Metodo hecho por dfblanco, hay que cambiarlo para que llame a la cache y esas cosas
    @Override
    public Integer getDiasFutureEnIntervalo(java.sql.Date fechaInicio, java.sql.Date fechaFin, Integer procedencia) throws IntranetException {
        return calendarioRepository.getDiasEnUnIntervalo(fechaInicio, fechaFin, procedencia);
    }

    /**
     *
     * @param fechaCaducidad
     * @param userLoggedIn
     * @return
     * @throws Exception
     */
    @Override
    public EmVacacionesAdmin createCaducidad(EmVacacionesAdmin fechaCaducidad, String userLoggedIn) throws IntranetException {
        try {
            log.debug("[{}] {}", userLoggedIn, fechaCaducidad);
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
    public ClCalendario updateJornada(List<ClCalendario> jornadas, String userLoggedIn) throws IntranetException {
        try{
            log.debug("{}", jornadas);
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            //El primer elemento del array jornadasPrevias contiene la nueva jornada que se quiere crear
            ClCalendario nuevaJornada = jornadas.get(0);
            //El segundo elemento de jornadasPrevias contiene la jornada que había anteriormente y se va a modificar
            ClCalendario jornadaModificada1 = calendarioCache.getDiasById(jornadas.get(1).getIdCalendario());
            validateDia(jornadaModificada1, userLoggedIn);
            //nuevas fechas para modificar las jornadas
            LocalDate fechaInicioMasUno = nuevaJornada.getFechaInicio().toLocalDate().plusDays(1);
            LocalDate fechaInicioMenosUno = nuevaJornada.getFechaInicio().toLocalDate().minusDays(1);
            LocalDate fechaFinMasUno = nuevaJornada.getFechaFin().toLocalDate().plusDays(1);
            LocalDate fechaFinMenosUno = nuevaJornada.getFechaFin().toLocalDate().minusDays(1);
            //situación en la que se han de modificar dos jornadas
            if (jornadas.size() == 3){
                //si hay un terecer elemento en la lista tenemos que crear una tercera jornada que será posterior a las otras dos
                ClCalendario jornadaModificada2 = calendarioCache.getDiasById(jornadas.get(2).getIdCalendario());
                validateDia(jornadaModificada2, userLoggedIn);
                //comprobamos que jornada es anterior o si hay que modificar dos veces la misma
                if (jornadaModificada1.getIdCalendario().equals(jornadaModificada2.getIdCalendario())){
                    nuevaJornadaAuxiliar(fechaFinMasUno, jornadaModificada2, userLoggedIn);
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada1, userLoggedIn);
                }
                else if (jornadaModificada1.getFechaFin().before(jornadaModificada2.getFechaInicio())){
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada1, userLoggedIn);
                    modificarFechaInicio(fechaFinMasUno, jornadaModificada2, userLoggedIn);
                }
                else if (jornadaModificada1.getFechaInicio().after(jornadaModificada2.getFechaFin())){
                    modificarFechaInicio(fechaFinMasUno, jornadaModificada1, userLoggedIn);
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada2, userLoggedIn);
                }
            }
            //solo se modifica una jornada
            else {
                if (nuevaJornada.getFechaInicio().equals(nuevaJornada.getFechaFin())){
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada1, userLoggedIn);
                    nuevaJornadaAuxiliar(fechaInicioMasUno, jornadaModificada1, userLoggedIn);
                }
                else if (jornadaModificada1.getFechaInicio().before(nuevaJornada.getFechaInicio()))
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada1, userLoggedIn);
                else if (jornadaModificada1.getFechaInicio().after(nuevaJornada.getFechaInicio()))
                    modificarFechaInicio(fechaFinMasUno, jornadaModificada1, userLoggedIn);
            }
            //eliminamos cualqiuer jornada que quede dentro de la nueva jornada
            List<Integer> jornadasAEliminar = calendarioRepository.getIdsJornadasEnIntervalo(nuevaJornada.getFechaInicio(), nuevaJornada.getFechaFin(), nuevaJornada.getIdOficina());
            for (Integer idJornada : jornadasAEliminar) {
                calendarioRepository.deleteDia(idJornada);
            }

            //creamos la nueva jornada
            validateDia(nuevaJornada, userLoggedIn);
            nuevaJornada.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            calendarioRepository.save(nuevaJornada);
            calendarioCache.reconfigure();
            return nuevaJornada;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    private void modificarFechaFin(LocalDate nuevaFechaFin, ClCalendario jornadaModificada, String userLoggedIn) throws IntranetException {
        try {
            jornadaModificada.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            calendarioRepository.updateJornada(
                    jornadaModificada.getIdCalendario(),
                    jornadaModificada.getFechaInicio(),
                    Date.valueOf(nuevaFechaFin),
                    jornadaModificada.getIdCiaUsuarioModi());
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
    private void modificarFechaInicio(LocalDate nuevaFechaInicio, ClCalendario jornadaModificada, String userLoggedIn){
        try {
            jornadaModificada.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            calendarioRepository.updateJornada(
                    jornadaModificada.getIdCalendario(),
                    Date.valueOf(nuevaFechaInicio),
                    jornadaModificada.getFechaFin(),
                    jornadaModificada.getIdCiaUsuarioModi());
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     *
     * @param nuevaFecha nueva fecha con la que se va a modificar la fecha fin de la jornadaModificada
     * @param jornadaModificada jornada que se va a modificar en bbdd
     * @param userLoggedIn usuario persistido en la aplicación
     * @throws Exception
     */
    private void nuevaJornadaAuxiliar (LocalDate nuevaFecha, ClCalendario jornadaModificada, String userLoggedIn) throws IntranetException {
        try {
            ClCalendario nuevaJornada2 = new ClCalendario();
            java.sql.Date fecha = new java.sql.Date(System.currentTimeMillis());
            nuevaJornada2.setFechaInicio(Date.valueOf(nuevaFecha));
            nuevaJornada2.setFechaFin(jornadaModificada.getFechaFin());
            nuevaJornada2.setNombre(jornadaModificada.getNombre());
            nuevaJornada2.setIdOficina(jornadaModificada.getIdOficina());
            nuevaJornada2.setNumeroHoras(jornadaModificada.getNumeroHoras());
            nuevaJornada2.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            nuevaJornada2.setFechaModi(fecha);
            nuevaJornada2.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            validateDia(nuevaJornada2, userLoggedIn);
            calendarioRepository.save(nuevaJornada2);
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     *
     * @param idDias
     * @param userLoggedIn
     * @return
     * @throws Exception
     */
    @Override
    public List<Integer> eliminarDias(List<Integer> idDias, String userLoggedIn) throws IntranetException {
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

    /**
     * Método para validar que una dia/jornada no sea nul@
     * @param dia dia/jornada que se desea validar
     * @param userLoggedIn
     */
    private void validateDia(ClCalendario dia, String userLoggedIn) throws IntranetException{
        log.debug("Validando dia [{}] [{}]",dia, userLoggedIn);
        Date fechaInicio = dia.getFechaInicio();
        Date fechaFin = dia.getFechaFin();
        String nombre = dia.getNombre();
        Integer idOficina = dia.getIdOficina();
        BigDecimal numeroHoras = dia.getNumeroHoras();
        if(fechaInicio == null || fechaFin == null || nombre == null || idOficina == null || numeroHoras == null){
            log.error("[{}] Fecha con campo null. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DAY);
        }
    }

    /**
     *
     * @param caducidad
     * @param userLoggedIn
     * @throws IntranetException
     */
    private void validateCaducidad(EmVacacionesAdmin caducidad, String userLoggedIn) throws IntranetException{
        log.debug("Validando dia [{}] [{}]",caducidad, userLoggedIn);
        String descripcion = caducidad.getDescripcion();
        Integer diasVacaciones = caducidad.getNumVacaciones();
        Date fechaCaducidad = caducidad.getFechaCaducidad();
        if(descripcion == null || diasVacaciones == null || fechaCaducidad == null){
            log.error("[{}] Fecha con campo null. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY);
        }
    }

    private void validateIdOficina(Integer idOficina, String userLoggedIn) throws IntranetException {
        if (idOficina == null){
            log.error("[{}] Fecha con campo null. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_WORKDAY);
        }
    }
}
