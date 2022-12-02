package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.CompromisosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.CompromisoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;

/**
 * Clase que implementa interfaz CompromisosService para la gestion de operaciones relativas a Compromisos
 */
@Service
public class CompromisosServiceImpl implements CompromisosService {

    private static final Logger log = FsLogManager.getLogger(CompromisosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final CompromisoRepository compromisoRepository;

    @Autowired
    public CompromisosServiceImpl(CompromisoRepository compromisoRepository) {
        this.compromisoRepository = compromisoRepository;
    }

    /**
     * Metodo que obtiene todos los compromisos existentes
     *
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos CtCompromisos con los compromisos existentes
     * @throws IntranetException excepcion si no se encuentra ningun compromiso
     */
    @Override
    public List<CtCompromisos> getAllCompromisos(String userLoggedIn) throws IntranetException {
        try {
            CompromisosOnStartupCache compromisosCache = CompromisosOnStartupCache.getInstance();

            List<CtCompromisos> allCompromisos = compromisosCache.getAllCompromiso();
            log.debug("[{}] allCompromisos.size = {}", userLoggedIn, allCompromisos != null ? allCompromisos.size() : 0);
            if (allCompromisos == null) {
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND);
            }
            return allCompromisos;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene todos los compromisos activos
     *
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos CtCompromisos con los compromisos activos
     */
    @Override
    public List<CtCompromisos> getCompromisosActiveList(String userLoggedIn) {
        try {
            List<CtCompromisos> compromisosActivosList = compromisoRepository.searchActives();
            log.debug("[{}] compromisosActivosList.size = {}", userLoggedIn, compromisosActivosList.size());

            return compromisosActivosList;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que da de alta un compromiso
     *
     * @param compromiso   objeto CtCompromisos con la informacion del compromiso a dar de alta
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtCompromiso creado
     * @throws IntranetException si ya existe un compromiso con el mismo nombre al dar el alta el compromiso
     */
    @Override
    public CtCompromisos createCompromiso(CtCompromisos compromiso, String userLoggedIn) throws IntranetException {
        try {
            Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();

            log.debug("[{}] {}", userLoggedIn, compromiso);
            // validacion

            validateNombre(compromiso.getNombre(), userLoggedIn);

            CtCompromisos ctCompromisos = null;
            log.debug("[{}] Buscando compromiso con nombre=[{}]", userLoggedIn, compromiso.getNombre());
            ctCompromisos = compromisoRepository.findCtCompromisosByNombre(compromiso.getNombre());


            if (ctCompromisos != null) {

                if (ctCompromisos.getFechaBaja() != null || ctCompromisos.getIdCiaUsuarioBaja() != null) {
                    log.debug("Creando compromiso");
                    ctCompromisos.setFechaBaja(null);
                    ctCompromisos.setIdCiaUsuarioBaja(null);
                } else {
                    log.error("[{}] compromiso con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}", userLoggedIn, compromiso.getNombre(), compromiso.getIdCompromiso(), IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.COMMITMENT_ALREADY_EXISTS);
                }
                ctCompromisos.setIdCiaUsuarioAlta(idCiaEmpleado);
                compromisoRepository.save(ctCompromisos);
            } else {
                compromiso.setIdCiaUsuarioAlta(idCiaEmpleado);
                compromiso.setFechaAlta(new Date(System.currentTimeMillis()));
                compromisoRepository.save(compromiso);
            }

            compromiso = compromisoRepository.findCtCompromisosByNombre(ctCompromisos.getNombre());


            log.debug("[{}] CtCompromisos = {}", userLoggedIn, compromiso);
            return compromiso;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que actualiza un compromiso
     *
     * @param compromiso   objeto CtCompromisos con la información del compromiso a actualizar
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtCompromiso actualizado
     * @throws IntranetException si no se encuentra el compromiso a actualizar
     */
    @Override
    public CtCompromisos updateCompromiso(CtCompromisos compromiso, String userLoggedIn) throws IntranetException {
        try {

            CtCompromisos oldCompromiso = compromisoRepository.findById(compromiso.getIdCompromiso()).get();

            if(compromiso != null){
                log.debug("[{}] {}", userLoggedIn, compromiso);
                validateNombre(compromiso.getNombre(), userLoggedIn);

                log.debug("[{}] Actualizando compromiso con id[{}]", userLoggedIn, compromiso.getIdCompromiso());

                //Comprobar que el nuevo nombre no existiese anteriormente
                CtCompromisos existeConOtroNombre = null;
                existeConOtroNombre = compromisoRepository.findCtCompromisosByNombre(compromiso.getNombre());

                if(existeConOtroNombre != null){
                    log.error("[{}] compromiso con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}", userLoggedIn, compromiso.getNombre(), compromiso.getIdCompromiso(), IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.COMMITMENT_ALREADY_EXISTS);
                }

                //Comprobar que sea distinto que el nuevo
                if (!compromiso.getNombre().equals(oldCompromiso.getNombre())) {
                    oldCompromiso.setNombre(compromiso.getNombre());
                }


                //insertamos última fecha de modificación y el usuario que la está realizando
                oldCompromiso.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                compromisoRepository.updateCompromisos(oldCompromiso.getIdCompromiso(),
                        oldCompromiso.getNombre(), oldCompromiso.getIdCiaUsuarioModi());

            }else{
                log.error("[{}] Trying to update non existent CtCompromisos. Throwing {}", userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }

           CtCompromisos compromisoReturn = compromisoRepository.findById(oldCompromiso.getIdCompromiso()).get();

            log.debug("[{}] CtCompromisos = {}", userLoggedIn, compromiso);

            return  compromisoReturn;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que da de baja de manera logica un compromiso
     *
     * @param idCompromiso id del compromiso a dar de baja
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtCompromiso dado de baja
     * @throws IntranetException si no se encuentra el compromiso
     */
    @Override
    public CtCompromisos bajaCompromiso(Integer idCompromiso, String userLoggedIn) throws IntranetException {
        try {
            //validación
            CtCompromisos compromiso = compromisoRepository.findById(idCompromiso).get();

            if (compromiso == null) {
                log.error("[{}] Intentando dar de baja una CtCompromisos con id[{}] no existente. Lanzando {}", userLoggedIn, idCompromiso, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND);
            }
            log.debug("[{}] Dando de baja CtCompromisos con id[{}]", userLoggedIn, idCompromiso);

            compromiso.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            compromiso.setFechaBaja(new Date(System.currentTimeMillis()));
            compromisoRepository.save(compromiso);

            log.debug("[{}] CtCompromisos con id[{}] dada de baja. idCiaUsuarioBaja=[{}], fBaja=[{}]", userLoggedIn, idCompromiso, compromiso.getIdCiaUsuarioBaja(), compromiso.getFechaBaja());
            return compromiso;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    /**
     * Metodo que obtiene un compromiso a partir de su id
     *
     * @param idCompromiso id del compromiso a buscar
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtCompromiso con la informacion del compromiso encontrado
     * @throws IntranetException si no se encuentra el compromiso a partir del id
     */
    @Override
    public CtCompromisos getCompromiso(Integer idCompromiso, String userLoggedIn) throws IntranetException {
        try {
            CompromisosOnStartupCache compromisosCache = CompromisosOnStartupCache.getInstance();
            //validacion
            validateId(idCompromiso, userLoggedIn);
            CtCompromisos compromisos = compromisosCache.getCompromisoById(idCompromiso);
            log.debug("[{}] compromiso = ", compromisos);
            if (compromisos == null) {
                log.error("[{}] compromiso con id[{}] = null. Lanzando {}", userLoggedIn, idCompromiso, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND);
            }
            return compromisos;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    /**
     * Metodo auxiliar que valida que el nombre a asignar no este vacio y no supere la longitud maxima
     *
     * @param nombre       nombre del compromiso deseado
     * @param userLoggedIn usuario logado
     * @throws IntranetException excepcion si el nombre es nulo o supera la longitud maxima establecida
     */
    public void validateNombre(String nombre, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando nombre [{}]", userLoggedIn, nombre);
        if (nombre == null) {
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if (nombre.length() > 30) {
            log.error("[{}] El campo nombre supera la longitud maxima establecida. Lanzando {}", userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    /**
     * Metodo auxiliar que valida el campo id del compromiso
     *
     * @param idCompromiso id del compromiso a validar
     * @param userLoggedIn usuario logado
     * @throws IntranetException excepcion si
     */
    public void validateId(Integer idCompromiso, String userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando id [{}]", userLoggedIn, idCompromiso);
        if (idCompromiso == null || idCompromiso < 0) {
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_COMMITMENT);
        }
    }
}
