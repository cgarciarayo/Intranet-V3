package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CalendarioOnStartUpCache;
import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.entity.vacaciones.VcVacacionesDatosGenerales;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.CalendarioRepository;
import es.futurespace.intranet.repository.vacaciones.VcVacacionesDatosGeneralesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.definitions.IntranetGlobalDefinitions;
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

    private static final int Madrid = 1;
    private static final int Cuenca = 2;

    @Autowired
    private CalendarioRepository calendarioRepository;

    @Autowired
    private VcVacacionesDatosGeneralesRepository emVacacionesAdminRepository;

    /**
     * Metodo para traer los datos del calendario en función de la oficina
     * @param idOficina id de la oficia de la cual se traen los datos
     * @param userLoggedIn usuario persistido en sesión
     * @return un DTO con  la lista de jornadas y dias en bbdd
     * @throws IntranetException si el idOficina es null
     */
    @Override
    public CalendarioDTO getCalendario(Integer idOficina, String userLoggedIn) throws IntranetException {
        CalendarioDTO calendarioDTO = new CalendarioDTO();
        try{
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            validateIdOficina(idOficina, userLoggedIn);
            if (idOficina == Madrid){
                List<ClCalendario> clJornadasMadrid = calendarioCache.getJornadasMadrid();
                List<ClCalendario> clDiasEspecialesMadrid = calendarioCache.getDiasMadrid();
                log.debug("[{}] clJornadasMadrid.size = {}", userLoggedIn, clJornadasMadrid.size());
                calendarioDTO.setListaJornadas(clJornadasMadrid);
                calendarioDTO.setListaDias(clDiasEspecialesMadrid);
            }
            else if (idOficina == Cuenca){
                List<ClCalendario> clJornadasCuenca = calendarioCache.getJornadasCuenca();
                List<ClCalendario> clDiasEspecialesCuenca = calendarioCache.getDiasCuenca();
                log.debug("[{}] clJornadasCuenca.size = {}", userLoggedIn, clJornadasCuenca.size());
                calendarioDTO.setListaJornadas(clJornadasCuenca);
                calendarioDTO.setListaDias(clDiasEspecialesCuenca);
            }
            return calendarioDTO;
        } catch (Exception e){
            log.error("{} {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("{} - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que crea inserta nuevos dias en el calendario
     * @param dias lista de objetos calendario con los datos de los dias que sevan a inaertar
     * @param userLoggedIn usuario persistido en sesión
     * @return la lista de dias guardados correctamente
     * @throws IntranetException si algun día no es válido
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
     * Metodo que inserta una nueva jornada en el calendario y elimina las jornadas
     * que queden dentro de su intervalo de fechas en caso de haberlas
     * @param jornada objeto calenario con los datos de la jornada que se va crear
     * @param userLoggedIn usuario persisitdo en sesión
     * @return la nueva jornada insertada en el calendario
     * @throws IntranetException si la jornada no es válida
     */
    @Override
    public ClCalendario createJornada(ClCalendario jornada, String userLoggedIn) throws IntranetException {
        try {
            log.debug("[{}] {}", userLoggedIn, jornada);
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            List<Integer> jornadasEnIntervalo = calendarioRepository.getIdsJornadasEnIntervalo(jornada.getFechaInicio(), jornada.getFechaFin(), jornada.getIdOficina());
            eliminarDias(jornadasEnIntervalo, userLoggedIn);
            //Validacion
            validateDia(jornada, userLoggedIn);
            //añadimos el usuario creación al objeto y lo insertamos
            jornada.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            log.info("{}", jornada);
            jornada = calendarioRepository.save(jornada);
            log.debug("[{}] {} Calendario", userLoggedIn, jornada);
            calendarioCache.reconfigure();
            return jornada;
        } catch (Exception e) {
            log.error("{} {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("{} - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para obtener el numero de dias de tipo future en un intervalo de fechas
     * @param fechaInicio fecha de inicio del intervalo
     * @param fechaFin fecha de fin del intervalo
     * @param idOficina oficina de idOficina
     * @return número de días en un  intervalo
     */
    // TODO: Metodo hecho por dfblanco, hay que cambiarlo para que llame a la cache y esas cosas
    @Override
    public Integer getDiasFutureEnIntervalo(Date fechaInicio, Date fechaFin, Integer idOficina) {
        return calendarioRepository.countDiasEnUnIntervalo(fechaInicio, fechaFin, idOficina);
    }

    /**
     * Devuelve la fecha de caducidad de las vacaciones de la oficina dada por su id
     * @param idOficina identificador de la oficina
     * @return java.util.Date Fecha de caducidad de las vacaciones asociadas a la oficina
     * @throws IntranetException INVALID_OFFICE
     */
    @Override
    public java.sql.Date getFechaCaducidad(Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            validateIdOficina(idOficina,userLoggedIn);
            return calendarioRepository.getFechaCaducidad(idOficina);
        }
        catch (Exception e){
            log.error("{} {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("{} - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve los dias laborales (dias que son jornada laboral) entre dos fechas y de una oficina concreta
     * @param fechaInicio fecha donde empezar a contar los dias (puede ser o no ser jornada)
     * @param fechaFin fecha donde termina de contar los dias (puede ser o no ser jornada)
     * @param idOficina id de la oficia en la que buscar las jorndadas
     * @return List<LocalDate> lista de fechas que son jornada y estan entre fechaInicio y fechaFin
     * @throws IntranetException Si el id de oficina no existe o es erroneo
     */
    @Override
    public List<LocalDate> getWorkdaysBetweenDates(Date fechaInicio, Date fechaFin, Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<LocalDate> resultDays = new ArrayList<>();

        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            validateIdOficina(idOficina, userLoggedIn);
            List<ClCalendario> diasJornadaList;

            switch (idOficina) {
                case Madrid:
                    diasJornadaList = calendarioCache.getJornadasMadrid();
                    break;
                case Cuenca:
                    diasJornadaList = calendarioCache.getJornadasCuenca();
                    break;
                default:
                    log.error("[{}] Id de oficina no existe. Lanzando {}", userLoggedIn,
                            IntranetInvalidParamException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.INVALID_OFFICE);
            }

            // Se puede reducir la complejidad de esta busqueda
            LocalDate fechaPuntero;
            for(ClCalendario jornada : diasJornadaList){

                fechaPuntero = jornada.getFechaInicio().toLocalDate();

                // FechaInicioJornada <= FechaPuntero <= FechaFinJornada
                while(jornada.getFechaInicio().getTime() <= java.sql.Date.valueOf(fechaPuntero).getTime() &&
                        jornada.getFechaFin().getTime() >= java.sql.Date.valueOf(fechaPuntero).getTime()){

                    if(fechaInicio.getTime() <= java.sql.Date.valueOf(fechaPuntero).getTime() &&
                    fechaFin.getTime() >= java.sql.Date.valueOf(fechaPuntero).getTime()){
                        resultDays.add(LocalDate.from(fechaPuntero));
                    }
                    fechaPuntero = fechaPuntero.plusDays(1);
                }
            }

            return resultDays;

        } catch (Exception e) {
            log.error("{} {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("{} - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método para crear una nueva fecha de caducidad
     * @param fechaCaducidad objeto de tipo VcVacacionesDatosGenerales con los datos de la fecha de caducidad
     * @param userLoggedIn usuario persistido en sesión
     * @return el objeto VcVacacionesDatosGenerales con la nueva fecha de caducidad insertada en bbdd
     * @throws IntranetException si la fecha de caducidad no es válida
     */
    @Override
    public VcVacacionesDatosGenerales createCaducidad(VcVacacionesDatosGenerales fechaCaducidad, String userLoggedIn) throws IntranetException {
        try {
            log.debug("[{}] {}", userLoggedIn, fechaCaducidad);
            validateCaducidad(fechaCaducidad, userLoggedIn);
            emVacacionesAdminRepository.save(fechaCaducidad);
            return fechaCaducidad;
        } catch (Exception e) {
            log.error("{} {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("{} - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que crea una nueva Jornada y actualiza la que había anteriormente para que no coincidan sus fechas
     * @param jornadas objeto ClCalendario con las jornadas nueva y las que hay que actualizar
     * @param userLoggedIn usuario persistido en sesión
     * @return la nueva jornada creada
     * @throws IntranetException si alguna de las jornadas no es válida
     */
    @Override
    public ClCalendario updateJornada(List<ClCalendario> jornadas, String userLoggedIn) throws IntranetException {
        try{
            log.debug("{}", jornadas);
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            //El primer elemento del array jornadasPrevias contiene la nueva jornada que se quiere crear
            ClCalendario nuevaJornada = jornadas.get(0);
            validateDia(nuevaJornada, userLoggedIn);
            //El segundo elemento de jornadasPrevias contiene la jornada que había anteriormente y se va a modificar
            ClCalendario jornadaModificada1 = calendarioCache.getDiasById(jornadas.get(1).getIdCalendario());
            validateDia(jornadaModificada1, userLoggedIn);
            //nuevas fechas para modificar las jornadas
            LocalDate fechaInicioMasUno = nuevaJornada.getFechaInicio().toLocalDate().plusDays(1);
            LocalDate fechaInicioMenosUno = nuevaJornada.getFechaInicio().toLocalDate().minusDays(1);
            LocalDate fechaFinMasUno = nuevaJornada.getFechaFin().toLocalDate().plusDays(1);
            //situación en la que se han de modificar dos jornadas (la jornada anterior se divide en dos)
            if (jornadas.size() == 3){
                //si hay un terecer elemento en la lista tenemos que crear una tercera jornada que será posterior a las otras dos
                ClCalendario jornadaModificada2 = calendarioCache.getDiasById(jornadas.get(2).getIdCalendario());
                validateDia(jornadaModificada2, userLoggedIn);
                //comprobamos que jornada es anterior o si hay que modificar dos veces la misma
                if (jornadaModificada1.getIdCalendario().equals(jornadaModificada2.getIdCalendario())){
                    nuevaJornadaAuxiliar(fechaFinMasUno, jornadaModificada2);
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada1);
                }
                else if (jornadaModificada1.getFechaFin().before(jornadaModificada2.getFechaInicio())){
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada1);
                    modificarFechaInicio(fechaFinMasUno, jornadaModificada2);
                }
                else if (jornadaModificada1.getFechaInicio().after(jornadaModificada2.getFechaFin())){
                    modificarFechaInicio(fechaFinMasUno, jornadaModificada1);
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada2);
                }
            }
            //solo se modifica una jornada
            else {
                if (nuevaJornada.getFechaInicio().equals(nuevaJornada.getFechaFin())){
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada1);
                    nuevaJornadaAuxiliar(fechaInicioMasUno, jornadaModificada1);
                }
                else if (jornadaModificada1.getFechaInicio().before(nuevaJornada.getFechaInicio()))
                    modificarFechaFin(fechaInicioMenosUno, jornadaModificada1);
                else if (jornadaModificada1.getFechaInicio().after(nuevaJornada.getFechaInicio()))
                    modificarFechaInicio(fechaFinMasUno, jornadaModificada1);
            }
            //eliminamos cualqiuer jornada que quede dentro de la nueva jornada
            List<Integer> jornadasAEliminar = calendarioRepository.getIdsJornadasEnIntervalo(nuevaJornada.getFechaInicio(), nuevaJornada.getFechaFin(), nuevaJornada.getIdOficina());
            for (Integer idJornada : jornadasAEliminar) {
                calendarioRepository.deleteDia(idJornada);
            }
            //creamos la nueva jornada
            validateDia(nuevaJornada, userLoggedIn);
            nuevaJornada.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            ClCalendario jornadaGuardada = calendarioRepository.save(nuevaJornada);
            calendarioCache.reconfigure();
            return jornadaGuardada;
        } catch (Exception e){
            log.error("{} {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("{} - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método auxiliar para modificar la fecha fin de una jornada
     * @param nuevaFechaFin nueva fecha fin que se va a settear
     * @param jornadaModificada jornada de la cual se va a modificar la fecha fin
     */
    private void modificarFechaFin(LocalDate nuevaFechaFin, ClCalendario jornadaModificada) {
        try {
            jornadaModificada.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            calendarioRepository.updateJornada(
                    jornadaModificada.getIdCalendario(),
                    jornadaModificada.getFechaInicio(),
                    Date.valueOf(nuevaFechaFin),
                    jornadaModificada.getIdCiaUsuarioModi());
        } catch (Exception e) {
            log.error("{} : {}", e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("{}", Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método auxiliar para modificar la fecha inicio de una jornada
     * @param nuevaFechaInicio nueva fecha de inicio de la jornada
     * @param jornadaModificada jornada que se va a modificar
     */
    private void modificarFechaInicio(LocalDate nuevaFechaInicio, ClCalendario jornadaModificada) {
        try {
            jornadaModificada.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            calendarioRepository.updateJornada(
                    jornadaModificada.getIdCalendario(),
                    Date.valueOf(nuevaFechaInicio),
                    jornadaModificada.getFechaFin(),
                    jornadaModificada.getIdCiaUsuarioModi());
        } catch (Exception e) {
            log.error(" {} : {}", e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("{}", Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método auxiliar para crear un asegunda jornada al actualizar una jornada
     * @param nuevaFecha nueva fecha con la que se va a modificar la fecha fin de la jornadaModificada
     * @param jornadaModificada jornada que se va a modificar en bbdd
     * @throws IntranetException si la jornada no es válida
     */
    private void nuevaJornadaAuxiliar(LocalDate nuevaFecha, ClCalendario jornadaModificada) throws IntranetException {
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
            validateDia(nuevaJornada2, SecurityUtils.getCurrentUserLogin());
            calendarioRepository.save(nuevaJornada2);
        } catch (Exception e) {
            log.error(" {} : {}", e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("{}", Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para eliminar dias del calendario
     * @param idDias id de los días que se van al eliminar
     * @param userLoggedIn usuario persistido en sesión
     * @return la lista de ids de los días eliminados
     * @throws IntranetException si el día eliminado no es válido
     */
    @Override
    public List<Integer> eliminarDias(List<Integer> idDias, String userLoggedIn) throws IntranetException {
        try {
            CalendarioOnStartUpCache calendarioCache = CalendarioOnStartUpCache.getInstance();
            ClCalendario diaEliminado;
            for (Integer idDia : idDias) {
                log.info("{}", idDia);
                diaEliminado = calendarioCache.getDiasById(idDia);
                validateDia(diaEliminado, userLoggedIn);
                diaEliminado.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
                calendarioRepository.save(diaEliminado);
                calendarioRepository.deleteDia(diaEliminado.getIdCalendario());
                log.debug("[{}] Dia con id[{}] elimiado. Usuario_baja=[{}], fBaja=[{}]",
                        userLoggedIn, idDia, diaEliminado.getIdCiaUsuarioModi(), diaEliminado.getFechaModi());
            }
            calendarioCache.reconfigure();
            return idDias;
        } catch (Exception e){
            log.error("{} {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para validar que una dia/jornada no sea nul@
     * @param dia dia/jornada que se desea validar
     * @param userLoggedIn usuario persistido en sesión
     */
    private void validateDia(ClCalendario dia, String userLoggedIn) throws IntranetException{
        log.debug("Validando dia [{}] [{}]",dia, userLoggedIn);
        if(dia==null){
            log.error("[{}] Fecha con campo null. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DAY);
        }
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
     * Método para validar que la fecha de caducidad es válida
     * @param caducidad objeto EmVacacionesAmdin con los datos de la nuieva fecha de faducidad
     * @param userLoggedIn usuario persistido en sesión
     * @throws IntranetException si la fecha de caducidad no es válida
     */
    private void validateCaducidad(VcVacacionesDatosGenerales caducidad, String userLoggedIn) throws IntranetException{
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
            log.error("[{}] Id de oficina null. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_OFFICE);
        }
    }
}
