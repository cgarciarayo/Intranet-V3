package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.ProbabilidadesVentaOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.ProbabilidadesVentaRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

@Service
public class ProbabilidadesVentaServiceImpl implements ProbabilidadesVentaService {
    @Autowired
    private ProbabilidadesVentaRepository probabilidadesVentaRepository;

    private static final Logger log = FsLogManager.getLogger(ProbabilidadesVentaServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    /**
     * Método que obtiene una lista con todos los tipos de proyecto de la Base de Datos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipos de proyectos
     */
    @Override
    public List<CtProbabilidadesVenta> getAllProbabilidadesVenta(String userLoggedIn, boolean soloActivos) {
        try {
            ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = ProbabilidadesVentaOnStartupCache.getInstance();
            List<CtProbabilidadesVenta> ctProbabilidadesVentaList = probabilidadesVentaOnStartupCache.getAllProbabilidadesVenta(soloActivos);

            return ctProbabilidadesVentaList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que obtiene un tipos de proyecto en función del id pasado por parámetro
     *
     * @param idProbabilidadesVenta id del tipos de proyecto que se quiere obtener
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el tipos de proyecto
     */
    @Override
    public CtProbabilidadesVenta getProbabilidadesVenta(String userLoggedIn, Integer idProbabilidadesVenta) throws IntranetException {
        try {
            ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = ProbabilidadesVentaOnStartupCache.getInstance();
            //validacion
            validateId(userLoggedIn, idProbabilidadesVenta);
            CtProbabilidadesVenta ctProbabilidadesVenta = probabilidadesVentaOnStartupCache.getProbabilidadesVentaById(idProbabilidadesVenta);

            if (ctProbabilidadesVenta == null) {
                log.error(LogConstants.LOG_PROBVENTA_IDNULL, userLoggedIn, idProbabilidadesVenta,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND);
            }

            return ctProbabilidadesVenta;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Método para dar de alta un nuevo tipos de proyecto
     *
     * @param ctProbabilidadesVenta
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto que se da de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta (nombre nulo, o ya
     *                           exista el tipos de proyecto)
     */
    @Override
    public CtProbabilidadesVenta createProbabilidadesVenta(String userLoggedIn, CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {

        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartUpCache = ProbabilidadesVentaOnStartupCache.getInstance();

        try {
            //validation of the name given
            Integer probabilidad = ctProbabilidadesVenta.getProbabilidad();
            validateProbabilidad(userLoggedIn, probabilidad);
            // We cant add another probability with the same number
            CtProbabilidadesVenta ctProbabilidadesVentaAux = probabilidadesVentaOnStartUpCache.getProbabilidadesVentaByProbabilidad(probabilidad);
            if (ctProbabilidadesVentaAux != null && ctProbabilidadesVentaAux.getFechaBaja() == null) {
                log.error(LogConstants.LOG_PROBVENTA_PROBEXIST,
                        userLoggedIn, probabilidad, ctProbabilidadesVenta.getIdProbabilidadesVenta(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_ALREADY_EXISTS);
            }

            //We add the id of the user and a dummy date, to let the new register be inserted
            ctProbabilidadesVenta.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            // we save the new type in the repository and reconfigure the cache to have the new type in it
            ctProbabilidadesVenta = probabilidadesVentaRepository.save(ctProbabilidadesVenta);

            probabilidadesVentaOnStartUpCache.reconfigure();

            log.info(LOG_INFO + LogConstants.LOG_INFO_CREATE_PROB,
                    userLoggedIn,
                    RequestMethod.POST);

            return ctProbabilidadesVenta;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar un tipos de proyecto
     *
     * @param ctProbabilidadesVenta tipos de proyecto modificado para actualizar en Base de datos
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto modificado
     * @throws IntranetException en el caso de que no se pueda modificar (nombre  o ya
     *                           existe el nombre)
     */
    @Override
    public CtProbabilidadesVenta updateProbabilidadesVenta(String userLoggedIn, CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {
        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = ProbabilidadesVentaOnStartupCache.getInstance();
        Integer idProbabilidadesVenta = ctProbabilidadesVenta.getIdProbabilidadesVenta();
        Integer probabilidad = ctProbabilidadesVenta.getProbabilidad();
        CtProbabilidadesVenta result = probabilidadesVentaOnStartupCache.getProbabilidadesVentaById(idProbabilidadesVenta);

        try {

            // If the project doesnt exists we throw an exception
            if (result == null) {
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND_TO_UPDATE);
            }
            //If there is another register with the same probability throw an exception
            CtProbabilidadesVenta ctProbabilidadesVentaAux = probabilidadesVentaOnStartupCache.getProbabilidadesVentaByProbabilidad(probabilidad);
            if (ctProbabilidadesVentaAux != null && ctProbabilidadesVentaAux.getFechaBaja() == null) {
                log.error(LogConstants.LOG_PROBVENTA_PROBEXIST,
                        userLoggedIn, probabilidad, ctProbabilidadesVenta.getIdProbabilidadesVenta(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_ALREADY_EXISTS);
            }

            //Validation of the name
            validateProbabilidad(userLoggedIn, probabilidad);

            // We set the id cia of the user who modified this type
            Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
            ctProbabilidadesVenta.setIdCiaUsuarioModi(usuarioModificacion);
            //We save the modified type
            probabilidadesVentaRepository.updateProbabilidadesVenta(
                    ctProbabilidadesVenta.getIdProbabilidadesVenta(),
                    ctProbabilidadesVenta.getProbabilidad(),
                    ctProbabilidadesVenta.getIdCiaUsuarioModi()
            );

            // We reset the cacha to have the modified
            probabilidadesVentaOnStartupCache.reconfigure();

            log.info(LOG_INFO + LogConstants.LOG_INFO_UPDATE_PROB,
                    userLoggedIn,
                    RequestMethod.POST);

            return probabilidadesVentaOnStartupCache.getProbabilidadesVentaById(ctProbabilidadesVenta.getIdProbabilidadesVenta());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtProbabilidadesVenta altaProbabilidadesVenta(CtProbabilidadesVenta ctProbabilidadesVenta, String userLoggedIn) throws IntranetException {
        try {
            ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = ProbabilidadesVentaOnStartupCache.getInstance();
            Integer idProbabilidadesVenta = ctProbabilidadesVenta.getIdProbabilidadesVenta();
            Integer probabilidad = ctProbabilidadesVenta.getProbabilidad();
            CtProbabilidadesVenta result = probabilidadesVentaOnStartupCache.getProbabilidadesVentaById(idProbabilidadesVenta);

            if (result == null) {
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND_TO_UPDATE);
            }

            CtProbabilidadesVenta oldCtProbabilidadesVenta = probabilidadesVentaRepository.findById(ctProbabilidadesVenta.getIdProbabilidadesVenta()).get();

            if(ctProbabilidadesVenta != null){
                log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, ctProbabilidadesVenta);
                validateProbabilidad(userLoggedIn, probabilidad);
                log.debug(LogConstants.LOG_UPDATE_ID_PROB_VENTAS, userLoggedIn, ctProbabilidadesVenta.getIdProbabilidadesVenta());


                //actualizamos fecha de alta y de baja y el usuario que la está realizando
                oldCtProbabilidadesVenta.setFechaBaja(null);
                oldCtProbabilidadesVenta.setIdCiaUsuarioBaja(null);
                oldCtProbabilidadesVenta.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldCtProbabilidadesVenta.setFechaAlta(new Date(System.currentTimeMillis()));
                probabilidadesVentaRepository.save(oldCtProbabilidadesVenta);

                log.debug(LogConstants.LOG_CT_PROB_VENTAS_ALTA, userLoggedIn, ctProbabilidadesVenta, ctProbabilidadesVenta.getIdCiaUsuarioAlta(), ctProbabilidadesVenta.getFechaAlta());
                return oldCtProbabilidadesVenta;
            }else{
                log.error(LogConstants.LOG_CT_PROB_VENTAS_NOT_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }



        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para dar de baja un tipo de proyecto
     *
     * @param idProbabilidadesVenta id del tipo de proyecto al que se quiere dar de baja
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @return el tipo de proyecto dado de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja un tipo de proyecto porque no exista
     */
    @Override
    public CtProbabilidadesVenta bajaProbabilidadesVenta(String userLoggedIn, Integer idProbabilidadesVenta) throws IntranetException {

        ProbabilidadesVentaOnStartupCache probabilidadesVentaOnStartupCache = ProbabilidadesVentaOnStartupCache.getInstance();
        CtProbabilidadesVenta ctProbabilidadesVenta = probabilidadesVentaOnStartupCache.getProbabilidadesVentaById(idProbabilidadesVenta);
        try {
            if (ctProbabilidadesVenta == null) {
                log.error(LogConstants.LOG_TRY_BAJA_TIPOPROYECTO,
                        userLoggedIn, idProbabilidadesVenta, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND);
            }

            ctProbabilidadesVenta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            ctProbabilidadesVenta.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            ctProbabilidadesVenta.setFechaBaja(new Date(System.currentTimeMillis()));
            probabilidadesVentaRepository.dischargeProbabilidadesVenta(
                    ctProbabilidadesVenta.getIdProbabilidadesVenta(),
                    ctProbabilidadesVenta.getFechaBaja(),
                    ctProbabilidadesVenta.getIdCiaUsuarioBaja()
            );

            probabilidadesVentaOnStartupCache.reconfigure();

            log.info(LOG_INFO + LogConstants.LOG_INFO_DISCHARGE_PROB,
                    userLoggedIn,
                    RequestMethod.POST);

            return ctProbabilidadesVenta;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    /**
     * Método para validar que la probabilidad de un tipo de proyecto no sea nulo
     *
     * @param probabilidad nombre de un tipo de proyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    private void validateProbabilidad(String userLoggedIn, Integer probabilidad) throws IntranetException {

        if (probabilidad == null) {
            log.error(LogConstants.LOG_PROB_NOT_ESPECIFICADO, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_PROBABILITY_NULL);
        } else if (probabilidad > 100) {
            log.error(LogConstants.LOG_PROB_MORE, userLoggedIn,
                    IntranetException.class.getSimpleName());
            throw new IntranetException((ErroresEnum.PROBABILIDAD_VENTAS_PROBABILITY_EXCEEDED));
        }
    }

    /**
     * Método para validar que el id de un tipo de proyecto no sea nulo
     *
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @param idProbabilidadesVenta id del tipo de proyecto
     * @throws IntranetException si el id no existe
     */
    private void validateId(String userLoggedIn, Integer idProbabilidadesVenta) throws IntranetException {

        if (idProbabilidadesVenta == null || idProbabilidadesVenta < 0) {
            log.error(LogConstants.LOG_ID_NOT_NULL, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_PROBABILIDAD_VENTAS);
        }
    }


}
