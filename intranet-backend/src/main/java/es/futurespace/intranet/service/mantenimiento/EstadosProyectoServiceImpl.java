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
            List<CtEstadosProyecto> ctEstadosProyectoList = estadosProyectoCache.getAllEstadosProyecto(filterActive);
            log.debug("[{}] CtEstadosProyectoList.size = {}", userLoggedIn, ctEstadosProyectoList.size());
            if(log.isTraceEnabled()){
                ctEstadosProyectoList.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
            }
            return ctEstadosProyectoList;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que crea un nuevo estadosProyecto dado de alta en la base de datos
     * @param ctEstadosProyecto estadosProyecto que se va a insertar en la base de datos
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return el estadosProyecto insertadi con status 200 (OK)
     * @throws Exception si no se puede crear el estadosProyecto (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto createEstadosProyecto(CtEstadosProyecto ctEstadosProyecto, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {}", userLoggedIn, ctEstadosProyecto);
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            String nombre = ctEstadosProyecto.getNombre();
            //validacion
            validateNameEstadosProyecto(nombre, userLoggedIn);
            validateNameEstadosProyectoNotExists(estadosProyectoCache, nombre, userLoggedIn);
            log.debug("[{}] Buscando CtEstadosProyecto con nombre =[{}]", userLoggedIn, nombre);
            //añadimos el usuario creación al objeto
            ctEstadosProyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            ctEstadosProyecto = estadosProyectoRepository.save(ctEstadosProyecto);
            log.debug("[{}] CtEstadosProyecto = {}",userLoggedIn, ctEstadosProyecto);
            estadosProyectoCache.reconfigure();

            return ctEstadosProyecto;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un estadosProyecto
     * @param ctEstadosProyecto estadosProyecto modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el estadosProyecto modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto updateEstadosProyecto(CtEstadosProyecto ctEstadosProyecto, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {}", userLoggedIn, ctEstadosProyecto);
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            Integer idEstadosProyecto = ctEstadosProyecto.getIdEstadosProyecto();
            String nombre = ctEstadosProyecto.getNombre();
            CtEstadosProyecto result = estadosProyectoCache.getEstadosProyectoById(ctEstadosProyecto.getIdEstadosProyecto());
            if (result == null) {
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND_TO_UPDATE);
            }
            //validacion
            validateIdEstadosProyecto(idEstadosProyecto, userLoggedIn);
            validateNameEstadosProyecto(nombre, userLoggedIn);
            validateNameEstadosProyectoNotExists(estadosProyectoCache, nombre, userLoggedIn);
            log.debug("[{}] Actualizando CtEstadosProyecto con id[{}]", userLoggedIn, ctEstadosProyecto.getIdEstadosProyecto());

            //setteamos el id del usuario de modificación
            ctEstadosProyecto.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            estadosProyectoRepository.updateEstadosProyecto(
                    ctEstadosProyecto.getIdEstadosProyecto(),
                    ctEstadosProyecto.getNombre(),
                    ctEstadosProyecto.getIdCiaUsuarioBaja());
            log.debug("[{}] CtEstadosProyecto = {}",userLoggedIn, ctEstadosProyecto);
            estadosProyectoCache.reconfigure();

            return ctEstadosProyecto;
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
            CtEstadosProyecto ctEstadosProyecto = estadosProyectoCache.getEstadosProyectoById(idEstadosProyecto);
            if (ctEstadosProyecto == null) {
                log.error("[{}] Intentando dar de baja un EstadosProyecto con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idEstadosProyecto, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND);
            }
            log.debug("[{}] Dando de baja estadosProyecto con id[{}]", userLoggedIn, idEstadosProyecto);

            validateIdEstadosProyecto(idEstadosProyecto, userLoggedIn);
            ctEstadosProyecto.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            ctEstadosProyecto.setFechaBaja(new Date(System.currentTimeMillis()));
            estadosProyectoRepository.dischargeEstadosProyecto(
                    ctEstadosProyecto.getIdEstadosProyecto(),
                    ctEstadosProyecto.getFechaBaja(),
                    ctEstadosProyecto.getIdCiaUsuarioBaja());
            log.debug("[{}] estadosProyecto con id[{}] dado de baja. Usuario_baja=[{}], fBaja=[{}]",
                    userLoggedIn, idEstadosProyecto, ctEstadosProyecto.getIdCiaUsuarioModi(), ctEstadosProyecto.getFechaBaja());
            estadosProyectoCache.reconfigure();

            return ctEstadosProyecto;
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
   private void validateNameEstadosProyecto(String nombre, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando nombre [{}]",userLoggedIn, nombre);
        if(nombre == null){
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NAME_NULL);
        }
        if(nombre.length() >= 50){
            log.error("[{}] EstadosProyecto con nombre[{}] demasiado largo. Nombre no puede conetener mas de 50 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), nombre, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    /**
     * Método para validar que el id de un estadosProyecto no sea nulo
     * @param idEstadosProyecto id del estadosProyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateIdEstadosProyecto(Integer idEstadosProyecto, String userLoggedIn) throws IntranetException{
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
     * @param nombre nombre del estadosProyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException
     */
    private void validateNameEstadosProyectoNotExists(EstadosProyectoOnStartupCache estadosProyectoCache, String nombre,
                                   String userLoggedIn) throws IntranetException {
        CtEstadosProyecto ctEstadosProyecto = estadosProyectoCache.getEstadosProyectoByName(nombre);
        if(ctEstadosProyecto != null && ctEstadosProyecto.getFechaBaja() == null){
            log.error("[{}] estadosProyecto con nombre[{}] ya existe. Lanzando {}",
                    userLoggedIn, nombre, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_ALREADY_EXISTS);
        }
    }
}
