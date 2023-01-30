package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.EstadosProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EstadosProyectoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.ERROR_LOG;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.EstadosProyectoEnum.*;

@Service
public class EstadosProyectoServiceImpl implements EstadosProyectoService {

    private static final Logger log = FsLogManager.getLogger(EstadosProyectoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();


    private final EstadosProyectoRepository estadosProyectoRepository;

    @Autowired
    public EstadosProyectoServiceImpl(EstadosProyectoRepository estadosProyectoRepository) {
        this.estadosProyectoRepository = estadosProyectoRepository;
    }

    /**
     * método que devuelve una lista con todos los estadosProyecto. El parametro booleano que define
     * si se devuelven todos los estadosProyecto o solo los activos
     *
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @param filterActive parametro booleano que define si se devuelven todos los estadosProyecto o solo los activos
     * @return la lista de estadosProyecto con status 200 (OK)
     */
    @Override
    public List<CtEstadosProyecto> getAllEstadosProyecto(String userLoggedIn, boolean filterActive) {
        try {
            List<CtEstadosProyecto> ctEstadosProyectoList = null;

            if(filterActive){
                ctEstadosProyectoList = estadosProyectoRepository.findAllEstadosProyectoActivos();
            }else{
                ctEstadosProyectoList = estadosProyectoRepository.findAll();
            }


            return ctEstadosProyectoList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que devuelve una lista con los estados de proyecto que corresponden a un proyecto activo o a cualquier
     * proyecto
     *
     * @param userLoggedIn usuario que está realizando la operación
     * @param filterActive booleano para indicar si se quieren solo los estados para proyectos activos (true) o los
     *                     estados para todos los proyectos (false).
     * @return la lista de estadosProyecto
     */
    @Override
    public List<CtEstadosProyecto> getEstadosProyectoForActiveProjectsOrAllProjects(String userLoggedIn, boolean filterActive) {
        List<CtEstadosProyecto> estadosProyectoList = new ArrayList<>();
        try {
            estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(PROPUESTA.getIdEstadoProyecto()));
            estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(PEDIDO.getIdEstadoProyecto()));
            estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(ACUERDO.getIdEstadoProyecto()));
            if (!filterActive) {
                estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(FINALIZADO.getIdEstadoProyecto()));
                estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(CIERRE.getIdEstadoProyecto()));
                estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(PERDIDA.getIdEstadoProyecto()));
            }
            return estadosProyectoList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que crea un nuevo estadosProyecto dado de alta en la base de datos
     *
     * @param ctEstadosProyecto estadosProyecto que se va a insertar en la base de datos
     * @param userLoggedIn      usuario persistido en sesion (usuario logeado)
     * @return el estadosProyecto insertadi con status 200 (OK)
     * @throws Exception si no se puede crear el estadosProyecto (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto createEstadosProyecto(CtEstadosProyecto ctEstadosProyecto, String userLoggedIn) throws Exception {
        try {

            Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();
            log.debug("[{}] {}", userLoggedIn, ctEstadosProyecto);

            validateNameEstadosProyecto(ctEstadosProyecto.getNombre(), userLoggedIn);

            CtEstadosProyecto estadosProyecto = null;
            log.debug(LogConstants.LOG_ESTADOPROYECTO_SEARCH, userLoggedIn, ctEstadosProyecto.getNombre());
            estadosProyecto = estadosProyectoRepository.findByNombre(ctEstadosProyecto.getNombre());


            if (estadosProyecto != null) {

                if (estadosProyecto.getFechaBaja() != null || estadosProyecto.getIdCiaUsuarioBaja() != null) {
                    log.debug(LogConstants.LOG_DEBUG_CREATE_ESTADOPROYECTO);
                    estadosProyecto.setFechaBaja(null);
                    estadosProyecto.setIdCiaUsuarioBaja(null);
                } else {
                    log.error(LogConstants.LOG_ESTADOPROYECTO_EXIST, userLoggedIn, estadosProyecto.getNombre(), estadosProyecto.getIdEstadoProyecto(), IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.COMMITMENT_ALREADY_EXISTS);
                }
                estadosProyecto.setIdCiaUsuarioAlta(idCiaEmpleado);
                estadosProyectoRepository.recreateProject(estadosProyecto.getIdEstadoProyecto());
            } else {
                ctEstadosProyecto.setIdCiaUsuarioAlta(idCiaEmpleado);
                ctEstadosProyecto.setFechaAlta(new Date(System.currentTimeMillis()));
                estadosProyectoRepository.save(ctEstadosProyecto);
            }

            ctEstadosProyecto = estadosProyectoRepository.findByNombre(ctEstadosProyecto.getNombre());


            log.debug(LogConstants.LOG_CTESTADOPROYECTO, userLoggedIn, ctEstadosProyecto);
            return ctEstadosProyecto;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un estadosProyecto
     *
     * @param estadosProyecto estadosProyecto modificado para actualizar en Base de datos
     * @param userLoggedIn      usuario persistido en sesión (usuario logeado)
     * @return el estadosProyecto modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto updateEstadosProyecto(CtEstadosProyecto estadosProyecto, String userLoggedIn) throws Exception {

        try {


            CtEstadosProyecto oldEstadosProyecto = estadosProyectoRepository.findByNombre(estadosProyecto.getNombre());

            if(oldEstadosProyecto != null){
                log.debug("[{}] {}", userLoggedIn, estadosProyecto);

                validateidEstadoProyecto(estadosProyecto.getIdEstadoProyecto(), userLoggedIn);
                validateNameEstadosProyecto(estadosProyecto.getNombre(), userLoggedIn);

                //Comprobación de que el nuevo nombre no existiese anteriormente
                CtEstadosProyecto existeConOtroNombre = null;
                existeConOtroNombre = estadosProyectoRepository.findByNombre(estadosProyecto.getNombre());

                if(existeConOtroNombre != null){
                    log.error(LogConstants.LOG_ESTADOS_NOMBRE_EXIST, userLoggedIn, estadosProyecto.getNombre(), estadosProyecto.getIdEstadoProyecto(), IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_ALREADY_EXISTS);
                }

                if(!estadosProyecto.getNombre().equals(oldEstadosProyecto.getNombre())){
                    oldEstadosProyecto.setNombre(estadosProyecto.getNombre());
                }

               //insertamos última fecha de modificación y el usuario que la está realizando
                oldEstadosProyecto.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                estadosProyectoRepository.updateEstadosProyecto(oldEstadosProyecto.getIdEstadoProyecto(), estadosProyecto.getNombre(),
                        estadosProyecto.getIdCiaUsuarioModi());

            }else{
                log.error(LogConstants.LOG_UPDATE_CTESTADOPROYECTO, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND_TO_UPDATE);
            }

            CtEstadosProyecto estadosProyectoReturn = estadosProyectoRepository.findById(oldEstadosProyecto.getIdEstadoProyecto()).get();

            log.debug(LogConstants.LOG_CTESTADOPROYECTO, userLoggedIn, oldEstadosProyecto);

            return estadosProyectoReturn;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtEstadosProyecto altaEstadosProyecto(CtEstadosProyecto estadoProyecto, String userLoggedIn) throws IntranetException {
        try {

            CtEstadosProyecto oldEstadoProyecto = estadosProyectoRepository.findById(estadoProyecto.getIdEstadoProyecto()).get();

            if(estadoProyecto != null){
                log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, estadoProyecto);
                validateidEstadoProyecto(estadoProyecto.getIdEstadoProyecto(), userLoggedIn);
                validateNameEstadosProyecto(estadoProyecto.getNombre(), userLoggedIn);
                log.debug(LogConstants.LOG_UPDATE_ID_ESTADOS_PROYECTO, userLoggedIn, estadoProyecto.getIdEstadoProyecto());


                //actualizamos fecha de alta y de baja y el usuario que la está realizando
                oldEstadoProyecto.setFechaBaja(null);
                oldEstadoProyecto.setIdCiaUsuarioBaja(null);
                oldEstadoProyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldEstadoProyecto.setFechaAlta(new Date(System.currentTimeMillis()));
                estadosProyectoRepository.save(oldEstadoProyecto);

                log.debug(LogConstants.LOG_CT_ESTADOS_PROYECTO_ALTA, userLoggedIn, estadoProyecto, estadoProyecto.getIdCiaUsuarioAlta(), estadoProyecto.getFechaAlta());
                return oldEstadoProyecto;
            }else{
                log.error(LogConstants.LOG_CT_ESTADOS_PROYECTO_NOT_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }



        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
    /**
     * Método para dar de baja un estadosProyecto  sin borrarlo de la base de datos
     *
     * @param idEstadoProyecto id del estadosProyecto al que se quiere dar de baja
     * @param userLoggedIn     usuario persistido en sesión (usuario logeado)
     * @return el estadosProyecto dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un estadosProyecto porque no exista
     */
    @Override
    public CtEstadosProyecto bajaEstadosProyecto(Integer idEstadoProyecto, String userLoggedIn) throws Exception {
        try {

            CtEstadosProyecto estadosProyecto = estadosProyectoRepository.findById(idEstadoProyecto).get();

            if (estadosProyecto == null) {
                log.error(LogConstants.LOG_TRY_BAJA_CTESTADOPROYECTO, userLoggedIn, idEstadoProyecto, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND);
            }

            log.debug(LogConstants.LOG_BAJA_CTESTADOPROYECTO2, userLoggedIn, idEstadoProyecto);

            estadosProyecto.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            estadosProyecto.setFechaBaja(new Date(System.currentTimeMillis()));
            estadosProyectoRepository.save(estadosProyecto);

            log.debug(LogConstants.LOG_BAJA_CTESTADOPROYECTO, userLoggedIn, idEstadoProyecto,
                    estadosProyecto.getIdCiaUsuarioBaja(), estadosProyecto.getFechaBaja());
            return estadosProyecto;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para validar que el nombre de un estadosProyecto no sea nulo
     *
     * @param nombre       nombre de un estadosProyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    private void validateNameEstadosProyecto(String nombre, String userLoggedIn) throws IntranetException {
        if (nombre == null) {
            log.error(LogConstants.LOG_NOMBRE_NOT_ESPECIFICADO, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NAME_NULL);
        }
        if (nombre.length() >= 50) {
            log.error(LogConstants.LOG_CTESTADOPROYECTO_LESS,
                    SecurityUtils.getCurrentUserLogin(), nombre, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    /**
     * Método para validar que el id de un estadosProyecto no sea nulo
     *
     * @param idEstadoProyecto id del estadosProyecto
     * @param userLoggedIn     usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateidEstadoProyecto(Integer idEstadoProyecto, String userLoggedIn) throws IntranetException {
        if (idEstadoProyecto == null) {
            log.error(LogConstants.LOG_ID_LESS, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_ESTADOS_PROYECTO);
        }
    }

    /**
     * Método para validar si el nombre de un estadosProyecto que se va a modificar ya existe en un estadosProyecto no dado de baja
     *
     * @param estadosProyectoCache lista con todos los estadosProyecto en caché
     * @param nombre               nombre del estadosProyecto
     * @param userLoggedIn         usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el estadoProyecto ya existe
     */
    private void validateNameEstadosProyectoNotExists(EstadosProyectoOnStartupCache estadosProyectoCache, String nombre,
                                                      String userLoggedIn) throws IntranetException {
        CtEstadosProyecto ctEstadosProyecto = estadosProyectoCache.getEstadosProyectoByName(nombre);
        if (ctEstadosProyecto != null && ctEstadosProyecto.getFechaBaja() == null) {
            log.error(LogConstants.LOG_CTESTADOPROYECTO_EXIST,
                    userLoggedIn, nombre, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_ALREADY_EXISTS);
        }
    }
}
