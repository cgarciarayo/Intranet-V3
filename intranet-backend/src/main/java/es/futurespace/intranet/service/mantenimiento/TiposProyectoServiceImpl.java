package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.cache.onstartup.TipoProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.TipoProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;

@Service
public class TiposProyectoServiceImpl implements TiposProyectoService {


    private static final Logger log = FsLogManager.getLogger(TiposProyectoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String STRING_DEFAULT_DEBUG = "[{}] {}";

    private final TipoProyectoRepository tipoProyectoRepository;

    @Autowired
    public TiposProyectoServiceImpl(TipoProyectoRepository tipoProyectoRepository) {
        this.tipoProyectoRepository = tipoProyectoRepository;
    }

    /**
     * Método que obtiene una lista con todos los tipos de proyecto de la Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipos de proyectos
     */
    @Override
    public List<CtTiposProyecto> getAllTipoProyectos(String userLoggedIn, boolean soloActivos) {
        try {
            TipoProyectoOnStartupCache tipoProyectoOnStartupCache = TipoProyectoOnStartupCache.getInstance();
            List<CtTiposProyecto> ctTiposProyectoList = tipoProyectoOnStartupCache.getAllTipoProyecto(soloActivos);
            log.debug("[{}] ctTiposProyectoList.size = {}", userLoggedIn, ctTiposProyectoList.size());
            if(log.isTraceEnabled()){
                ctTiposProyectoList.forEach(e -> log.trace(STRING_DEFAULT_DEBUG, userLoggedIn, e));
            }
            return ctTiposProyectoList;
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que obtiene un tipos de proyecto en función del id pasado por parámetro
     * @param idTipoProyecto id del tipos de proyecto que se quiere obtener
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el tipos de proyecto
     */
    @Override
    public CtTiposProyecto getTipoProyectos(Integer idTipoProyecto, String userLoggedIn) throws IntranetException{
            TipoProyectoOnStartupCache tipoProyectoOnStartupCache = TipoProyectoOnStartupCache.getInstance();
            //validacion
            validateId(idTipoProyecto, userLoggedIn);
            CtTiposProyecto ctTiposProyecto = tipoProyectoOnStartupCache.getTipoProyectoById(idTipoProyecto);
            log.debug("[{}] tipo proyectos = ", ctTiposProyecto);
            if(ctTiposProyecto == null){
                log.error("[{}] tipos de proyectos con id[{}] = null. Lanzando {}", userLoggedIn, idTipoProyecto,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND);
            }
            return ctTiposProyecto;

    }

    /**
     * Método para dar de alta un nuevo tipos de proyecto
     * @param ctTiposProyecto tipos de proyecto que se va a insertar en Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto que se da de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta (nombre nulo, o ya
     * exista el tipos de proyecto)
     */
    @Override
    public CtTiposProyecto createTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException {

            log.debug(STRING_DEFAULT_DEBUG, userLoggedIn, ctTiposProyecto);
            TipoProyectoOnStartupCache tipoProyectoOnStartupCache = TipoProyectoOnStartupCache.getInstance();
            //validation of the name given
            String nombre = ctTiposProyecto.getNombre();
            validateNombre(nombre, userLoggedIn);
            log.debug("[{}] Buscando tipos de proyectos con nombre=[{}]", userLoggedIn, nombre);
            // if the tupe already exists in the cache we throw an exception
            CtTiposProyecto ctTiposProyectoAux = tipoProyectoOnStartupCache.getTipoProyectoByNombre(nombre);
            if ( ctTiposProyectoAux != null && ctTiposProyectoAux.getFechaBaja() == null){
                log.error("[{}] tipo proyecto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        userLoggedIn, nombre, ctTiposProyecto.getIdTipoProyecto(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS);
            }
            //We add the id of the user and a dummy date, to let the new register be inserted
            ctTiposProyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            // we save the new type in the repository and reconfigure the cache to have the new type in it
            ctTiposProyecto = tipoProyectoRepository.save(ctTiposProyecto);
            log.debug("[{}] Tipo Proyecto = {}",userLoggedIn, ctTiposProyecto);
            tipoProyectoOnStartupCache.reconfigure();

            return ctTiposProyecto;

    }

    /**
     * Método para actualizar un tipos de proyecto
     * @param ctTiposProyecto tipos de proyecto modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto modificado
     * @throws IntranetException en el caso de que no se pueda modificar (nombre  o ya
     * existe el nombre)
     */
    @Override
    public CtTiposProyecto updateTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException
    {

            log.debug(STRING_DEFAULT_DEBUG, userLoggedIn, ctTiposProyecto);
            TipoProyectoOnStartupCache tipoProyectoOnStartupCache = TipoProyectoOnStartupCache.getInstance();
            int idTipoProyecto = ctTiposProyecto.getIdTipoProyecto();
            String nombre = ctTiposProyecto.getNombre();
            CtTiposProyecto result = tipoProyectoOnStartupCache.getTipoProyectoById(idTipoProyecto);
            // If the project doesnt exists we throw an exception
            if (result == null) {
                throw new IntranetException(ErroresEnum.PROJECT_NOT_FOUND_TO_UPDATE);
            }
            //If there is a project type with the same name already, we throw an exception
            CtTiposProyecto ctTiposProyectoAux = tipoProyectoOnStartupCache.getTipoProyectoByNombre(nombre);
            if ( ctTiposProyectoAux != null && ctTiposProyectoAux.getFechaBaja() == null){
                log.error("[{}] tipo proyecto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        userLoggedIn, nombre, ctTiposProyecto.getIdTipoProyecto(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS);
            }
            //Validation of the name
            validateNombre(nombre, userLoggedIn);
            validateNombreExists(tipoProyectoOnStartupCache, idTipoProyecto, nombre, userLoggedIn);
            log.debug("[{}] Actualizando Tipo de Proyecto con id[{}]", userLoggedIn, ctTiposProyecto.getIdTipoProyecto());

            // We set the id cia of the user who modified this type
            Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
            ctTiposProyecto.setIdCiaUsuarioModi(usuarioModificacion);
            //We save the modified type
            tipoProyectoRepository.updateTipoProyecto(
                    ctTiposProyecto.getIdTipoProyecto(),
                    ctTiposProyecto.getNombre(),
                    ctTiposProyecto.getIdCiaUsuarioModi()
            );
            log.debug("[{}] Tipo de Proyecto = {}",userLoggedIn, ctTiposProyecto);

            // We reset the cacha to have the modified
            tipoProyectoOnStartupCache.reconfigure();

            return tipoProyectoOnStartupCache.getTipoProyectoById(ctTiposProyecto.getIdTipoProyecto());

    }

    /**
     * Método para dar de baja un tipo de proyecto
     * @param idTipoProyecto id del tipo de proyecto al que se quiere dar de baja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipo de proyecto dado de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja un tipo de proyecto porque no exista
     */
    @Override
    public CtTiposProyecto bajaTipoProyectos(Integer idTipoProyecto, String userLoggedIn) throws IntranetException {
            TipoProyectoOnStartupCache tipoProyectoOnStartupCache = TipoProyectoOnStartupCache.getInstance();
            CtTiposProyecto ctTiposProyecto = tipoProyectoOnStartupCache.getTipoProyectoById(idTipoProyecto);
            if (ctTiposProyecto == null) {
                log.error("[{}] Intentando dar de baja un Tipo Proyecto con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idTipoProyecto, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND);
            }
            log.debug("[{}] Dando de baja Tipo Proyecto con id[{}]", userLoggedIn, idTipoProyecto);



            ctTiposProyecto.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            ctTiposProyecto.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            tipoProyectoRepository.dischargeTipoProyecto(
                    ctTiposProyecto.getIdTipoProyecto(),
                    ctTiposProyecto.getFechaBaja(),
                    ctTiposProyecto.getIdCiaUsuarioBaja()
            );
            log.debug("[{}] tipos de proyectos con id[{}] dada de baja. Usuario_modificacion=[{}]",
                    userLoggedIn, idTipoProyecto, ctTiposProyecto.getIdCiaUsuarioModi());
            tipoProyectoOnStartupCache.reconfigure();

            return ctTiposProyecto;

    }

    /**
     * Método para validar que la nombre de un tipo de proyecto no sea nulo
     * @param nombre nombre de un tipo de proyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    private void validateNombre(String nombre, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando nombre [{}]",userLoggedIn, nombre);
        if(nombre == null){
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_NOMBRE_NULL);
        }
        else if(nombre.length() > 50){
            log.error("[{}] El campo nombre supera la longitud maxima. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }


    /**
     * Método para validar que el id de un tipo de proyecto no sea nulo
     * @param idTipoProyecto id del tipo de proyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateId(Integer idTipoProyecto, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando id [{}]",userLoggedIn, idTipoProyecto);
        if(idTipoProyecto == null || idTipoProyecto < 0){
            log.error("[{}] El campo id no puede ser null o menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_PROJECT_TYPE);
        }
    }

    /**
     * Método para validar si el nombre de un tipo de proyecto que se va a modificar ya existe en un tipo de proyecto no dado de baja
     * @param tipoProyectosCache lista con todos los tipos de proyectos en caché
     * @param idTipoProyecto id del tipo de proyecto
     * @param nombre nombre del tipo de proyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre ya existe
     */
    private void validateNombreExists(TipoProyectoOnStartupCache tipoProyectosCache, int idTipoProyecto, String nombre,
                                     String userLoggedIn) throws IntranetException{
        CtTiposProyecto ctTiposProyecto = tipoProyectosCache.getTipoProyectoByNombre(nombre);
        if(ctTiposProyecto != null && nombreExists(ctTiposProyecto, nombre, idTipoProyecto)){
            log.error("[{}] tipo de proyecto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                    userLoggedIn, nombre, idTipoProyecto, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS);
        }
    }

    /**
     * Método que define si una nombre es válida
     * @param ctTiposProyecto el tipo de proyecto que se quiere comprobar
     * @param nombre el nuevo del tipo de proyecto
     * @param idTipoProyecto id del tipo de proyecto
     * @return true si el nombre existe para un tipo de proyecto no dado de baja
     */
    private static boolean nombreExists(CtTiposProyecto ctTiposProyecto, String nombre, int idTipoProyecto){
        return ctTiposProyecto.getNombre().equals(nombre) && ctTiposProyecto.getFechaBaja() == null &&
                !ctTiposProyecto.getIdTipoProyecto().equals(idTipoProyecto);
    }

}
