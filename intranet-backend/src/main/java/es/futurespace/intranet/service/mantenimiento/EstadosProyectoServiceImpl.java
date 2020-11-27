package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.EstadosProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EstadosProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class EstadosProyectoServiceImpl implements EstadosProyectoService {

    private static final Logger log = FsLogManager.getLogger(EstadosProyectoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private EstadosProyectoRepository estadosProyectoRepository;

    /**
     * método que devuelve una lista con todos los estadosProyecto. El parametro booleano que define
     * si se devuelven todos los estadosProyecto o solo los activos
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @param filterActive parametro booleano que define si se devuelven todos
     *                     los estadosProyecto o solo los activos
     * @return la lista de estadosProyecto con status 200 (OK)
     */
    @Override
    public List<CtEstadosProyecto> getAllEstadosProyecto(String userLoggedIn, boolean filterActive){
        try{
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            List<CtEstadosProyecto> CtEstadosProyectoList = estadosProyectoCache.getAllEstadosProyecto(filterActive);
            log.debug("[{}] CtEstadosProyectoList.size = {}", userLoggedIn, CtEstadosProyectoList.size());
            if(log.isTraceEnabled()){
                CtEstadosProyectoList.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
            }
            return CtEstadosProyectoList;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * metodo que devuelve el estadosProyecto que tenga como id el pasado como parámetro
     * @param idEstadosProyecto id del estadosProyecto a devovler
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return el estadosProyecto con el id pasado y status 200 (OK)
     * @throws IntranetException en caso de que el estadosProyecto sea null
     */
/*
    @Override
    public CtEstadosProyecto getEstadosProyecto(Integer idEstadosProyecto, String userLoggedIn) throws IntranetException {
        try{
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            //Validamos el id
            validateId(idEstadosProyecto, userLoggedIn);
            CtEstadosProyecto CtEstadosProyecto = estadosProyectoCache.getEstadosProyectoById(idEstadosProyecto);
            log.debug("[{}] CtEstadosProyecto", CtEstadosProyecto);
            if(CtEstadosProyecto == null){
                log.error("[{}] CtEstadosProyecto con id[{}] = null. Lanzando {}", userLoggedIn, idEstadosProyecto,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND);
            }
            return CtEstadosProyecto;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
*/
    /**
     * Metodo que crea un nuevo estadosProyecto dado de alta en la base de datos
     * @param CtEstadosProyecto estadosProyecto que se va a insertar en la base de datos
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return el estadosProyecto insertadi con status 200 (OK)
     * @throws Exception si no se puede crear el estadosProyecto (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto createEstadosProyecto(CtEstadosProyecto CtEstadosProyecto, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {}", userLoggedIn, CtEstadosProyecto);
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            //validacion
            String nombre = CtEstadosProyecto.getNombre();
            validateName(nombre, userLoggedIn);
            log.debug("[{}] Buscando CtEstadosProyecto con nombre =[{}]", userLoggedIn, nombre);
            if (estadosProyectoCache.getEstadosProyectoByName(nombre) != null && estadosProyectoCache.getEstadosProyectoByName(nombre).getFechaBaja() == null ){
                log.error("[{}] estadosProyecto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        userLoggedIn, nombre, CtEstadosProyecto.getIdEstadosProyecto(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_ALREADY_EXISTS);
            }
            //añadimos el usuario creación al objeto
            CtEstadosProyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            CtEstadosProyecto = estadosProyectoRepository.save(CtEstadosProyecto);
            log.debug("[{}] CtEstadosProyecto = {}",userLoggedIn, CtEstadosProyecto);
            estadosProyectoCache.reconfigure();

            return CtEstadosProyecto;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un estadosProyecto
     * @param CtEstadosProyecto estadosProyecto modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el estadosProyecto modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto updateEstadosProyecto(CtEstadosProyecto CtEstadosProyecto, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {}", userLoggedIn, CtEstadosProyecto);
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            Integer idEstadosProyecto = CtEstadosProyecto.getIdEstadosProyecto();
            String nombre = CtEstadosProyecto.getNombre();
            Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
            CtEstadosProyecto result = estadosProyectoCache.getEstadosProyectoById(CtEstadosProyecto.getIdEstadosProyecto());
            if (result == null) {
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND_TO_UPDATE);
            }
            //validacion
            validateName(nombre, userLoggedIn);
            validateNameExists(estadosProyectoCache, idEstadosProyecto, nombre, userLoggedIn);
            log.debug("[{}] Actualizando CtEstadosProyecto con id[{}]", userLoggedIn, CtEstadosProyecto.getIdEstadosProyecto());

            CtEstadosProyecto.setIdCiaUsuarioModi(usuarioModificacion);
            CtEstadosProyecto = estadosProyectoRepository.save(CtEstadosProyecto);
            log.debug("[{}] CtEstadosProyecto = {}",userLoggedIn, CtEstadosProyecto);
            estadosProyectoCache.reconfigure();

            return CtEstadosProyecto;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para dar de baja un estadosProyecto  sin borrarlo de la base de datos
     * @param idEstadosProyecto id del estadosProyecto al que se quiere dar de baja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el estadosProyecto dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un estadosProyecto porque no exista
     */
    @Override
    public CtEstadosProyecto bajaEstadosProyecto(Integer idEstadosProyecto, String userLoggedIn) throws Exception {
        try {
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            CtEstadosProyecto CtEstadosProyecto = estadosProyectoCache.getEstadosProyectoById(idEstadosProyecto);
            if (CtEstadosProyecto == null) {
                log.error("[{}] Intentando dar de baja un EstadosProyecto con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idEstadosProyecto, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND);
            }
            log.debug("[{}] Dando de baja estadosProyecto con id[{}]", userLoggedIn, idEstadosProyecto);

            CtEstadosProyecto.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            CtEstadosProyecto.setFechaBaja(new Date(System.currentTimeMillis()));
            estadosProyectoRepository.save(CtEstadosProyecto);
            log.debug("[{}] estadosProyecto con id[{}] dado de baja. Usuario_baja=[{}], fBaja=[{}]",
                    userLoggedIn, idEstadosProyecto, CtEstadosProyecto.getIdCiaUsuarioModi(), CtEstadosProyecto.getFechaBaja());
            estadosProyectoCache.reconfigure();

            return CtEstadosProyecto;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para validar que el nombre de un estadosProyecto no sea nulo
     * @param nombre nombre de un estadosProyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    @Override
    public void validateName(String nombre, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando nombre [{}]",userLoggedIn, nombre);
        if(nombre == null){
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NAME_NULL);
        }
    }

    /**
     * Método para validar que el id de un estadosProyecto no sea nulo
     * @param idEstadosProyecto id del estadosProyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    @Override
    public void validateId(Integer idEstadosProyecto, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando id [{}]",userLoggedIn, idEstadosProyecto);
        if(idEstadosProyecto == null){
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_ESTADOS_PROYECTO);
        }
    }

    /**
     * Método para validar si el nombre de un estadosProyecto que se va a modificar ya existe en un estadosProyecto no dado de baja
     * @param estadosProyectoCache lista con todos los estadosProyecto en caché
     * @param idEstadosProyecto id del estadosProyecto
     * @param nombre nombre del estadosProyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException
     */
    @Override
    public void validateNameExists(EstadosProyectoOnStartupCache estadosProyectoCache , Integer idEstadosProyecto, String nombre,
                                   String userLoggedIn) throws IntranetException {
        CtEstadosProyecto CtEstadosProyecto = estadosProyectoCache.getEstadosProyectoByName(nombre);
        if(CtEstadosProyecto != null && nameExists(CtEstadosProyecto, nombre, idEstadosProyecto)){
            log.error("[{}] estadosProyecto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                    userLoggedIn, nombre, idEstadosProyecto, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_ALREADY_EXISTS);
        }
    }

    /**
     * Método que define si un nombre es válido
     * @param CtEstadosProyecto el estadosProyecto que se quiere comprobar
     * @param nombre el nuevo nombre del estadosProyecto
     * @param idEstadosProyecto id del estadosProyecto
     * @return true si el nombre existe para un estadosProyecto no dado de baja
     */
    private static boolean nameExists(CtEstadosProyecto CtEstadosProyecto, String nombre, Integer idEstadosProyecto){
        return CtEstadosProyecto.getNombre().equals(nombre) && CtEstadosProyecto.getFechaBaja() == null &&
                !CtEstadosProyecto.getIdEstadosProyecto().equals(idEstadosProyecto);
    }
}
