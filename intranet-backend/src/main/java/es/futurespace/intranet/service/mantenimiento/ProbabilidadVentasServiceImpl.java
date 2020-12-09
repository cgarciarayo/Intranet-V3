package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.ProbabilidadVentasOnStartupCache;
import es.futurespace.intranet.cache.onstartup.TipoProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadVentas;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.ProbabilidadVentasRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ProbabilidadVentasServiceImpl implements ProbabilidadVentasService {
    @Autowired
    private ProbabilidadVentasRepository probabilidadVentasRepository;

    private static final Logger log = FsLogManager.getLogger(ProbabilidadVentasServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String STRING_DEFAULT_DEBUG = "[{}] {}";
    private static final String STRING_DEFAULT_ERROR = "[{}] {} : {}";
    private static final String STRING_DEFAULT_ERROR_LOG = "[{}] - {}";


    /**
     * Método que obtiene una lista con todos los tipos de proyecto de la Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipos de proyectos
     */
    @Override
    public List<CtProbabilidadVentas> getAllProbabilidadVentas(String userLoggedIn, boolean soloActivos) {
        try {
            ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = ProbabilidadVentasOnStartupCache.getInstance();
            List<CtProbabilidadVentas> ctProbabilidadVentasList = probabilidadVentasOnStartupCache.getAllProbabilidadVentas(soloActivos);
            log.debug("[{}] ctProbabilidadVentasList.size = {}", userLoggedIn, ctProbabilidadVentasList.size());
            if(log.isTraceEnabled()){
                ctProbabilidadVentasList.forEach(e -> log.trace(STRING_DEFAULT_DEBUG, userLoggedIn, e));
            }
            return ctProbabilidadVentasList;
        } catch (Exception e){
            log.error(STRING_DEFAULT_ERROR, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(STRING_DEFAULT_ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que obtiene un tipos de proyecto en función del id pasado por parámetro
     * @param idProbabilidadVentas id del tipos de proyecto que se quiere obtener
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el tipos de proyecto
     */
    @Override
    public CtProbabilidadVentas getProbabilidadVentas(String userLoggedIn, Integer idProbabilidadVentas) throws IntranetException{
        try {
            ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = ProbabilidadVentasOnStartupCache.getInstance();
            //validacion
            validateId(userLoggedIn, idProbabilidadVentas);
            CtProbabilidadVentas ctProbabilidadVentas = probabilidadVentasOnStartupCache.getProbabilidadVentasById(idProbabilidadVentas);
            log.debug("[{}] probabilidad ventas = ", ctProbabilidadVentas);
            if(ctProbabilidadVentas == null){
                log.error("[{}] probabilidad ventas con id[{}] = null. Lanzando {}", userLoggedIn, idProbabilidadVentas,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND);
            }
            return ctProbabilidadVentas;
        } catch (Exception e){
            log.error(STRING_DEFAULT_ERROR, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(STRING_DEFAULT_ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Método para dar de alta un nuevo tipos de proyecto
     *
     * @param ctProbabilidadVentas
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto que se da de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta (nombre nulo, o ya
     * exista el tipos de proyecto)
     */
    @Override
    public CtProbabilidadVentas createProbabilidadVentas(String userLoggedIn, CtProbabilidadVentas ctProbabilidadVentas) throws IntranetException {
            log.debug(STRING_DEFAULT_DEBUG, userLoggedIn, ctProbabilidadVentas);
            ProbabilidadVentasOnStartupCache probabilidadVentasOnStartUpCache = ProbabilidadVentasOnStartupCache.getInstance();
            //validation of the name given
            Integer probabilidad = ctProbabilidadVentas.getProbabilidad();
            validateProbabilidad(userLoggedIn, probabilidad);
            // We cant add another probability with the same number
            CtProbabilidadVentas ctProbabilidadVentasAux = probabilidadVentasOnStartUpCache.getProbabilidadVentasByProbabilidad(probabilidad);
            if (ctProbabilidadVentasAux != null && ctProbabilidadVentasAux.getFechaBaja() == null){
                log.error("[{}] probabilidad venta con probabilidad[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        userLoggedIn, probabilidad, ctProbabilidadVentas.getIdProbabilidadVentas(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_ALREADY_EXISTS);
            }

            //We add the id of the user and a dummy date, to let the new register be inserted
            ctProbabilidadVentas.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            // we save the new type in the repository and reconfigure the cache to have the new type in it
            ctProbabilidadVentas = probabilidadVentasRepository.save(ctProbabilidadVentas);
            log.debug("[{}] Probabilidad Ventas = {}",userLoggedIn, ctProbabilidadVentas);
            probabilidadVentasOnStartUpCache.reconfigure();

            return ctProbabilidadVentas;

    }

    /**
     * Método para actualizar un tipos de proyecto
     * @param ctProbabilidadVentas tipos de proyecto modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto modificado
     * @throws IntranetException en el caso de que no se pueda modificar (nombre  o ya
     * existe el nombre)
     */
    @Override
    public CtProbabilidadVentas updateProbabilidadVentas(String userLoggedIn, CtProbabilidadVentas ctProbabilidadVentas) throws IntranetException
    {
            log.debug(STRING_DEFAULT_DEBUG, userLoggedIn, ctProbabilidadVentas);
            ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = ProbabilidadVentasOnStartupCache.getInstance();
            Integer idProbabilidadVentas = ctProbabilidadVentas.getIdProbabilidadVentas();
            Integer probabilidad = ctProbabilidadVentas.getProbabilidad();
            CtProbabilidadVentas result = probabilidadVentasOnStartupCache.getProbabilidadVentasById(idProbabilidadVentas);
            // If the project doesnt exists we throw an exception
            if (result == null) {
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND_TO_UPDATE);
            }
            //If there is another register with the same probability throw an exception
            CtProbabilidadVentas ctProbabilidadVentasAux = probabilidadVentasOnStartupCache.getProbabilidadVentasByProbabilidad(probabilidad);
            if (ctProbabilidadVentasAux != null && ctProbabilidadVentasAux.getFechaBaja() == null){
                log.error("[{}] probabilidad venta con probabilidad[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        userLoggedIn, probabilidad, ctProbabilidadVentas.getIdProbabilidadVentas(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_ALREADY_EXISTS);
            }

            //Validation of the name
            validateProbabilidad(userLoggedIn, probabilidad);

            log.debug("[{}] Actualizando Probabilidad Ventas con id[{}]", userLoggedIn, ctProbabilidadVentas.getIdProbabilidadVentas());

            // We set the id cia of the user who modified this type
            Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
            ctProbabilidadVentas.setIdCiaUsuarioModi(usuarioModificacion);
            //We save the modified type
            probabilidadVentasRepository.updateProbabilidadVentas(
                    ctProbabilidadVentas.getIdProbabilidadVentas(),
                    ctProbabilidadVentas.getProbabilidad(),
                    ctProbabilidadVentas.getIdCiaUsuarioModi()
            );
            log.debug("[{}] Tipo de Proyecto = {}", userLoggedIn, ctProbabilidadVentas);

            // We reset the cacha to have the modified
            probabilidadVentasOnStartupCache.reconfigure();

            return probabilidadVentasOnStartupCache.getProbabilidadVentasById(ctProbabilidadVentas.getIdProbabilidadVentas());
    }

    /**
     * Método para dar de baja un tipo de proyecto
     * @param idProbabilidadVentas id del tipo de proyecto al que se quiere dar de baja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipo de proyecto dado de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja un tipo de proyecto porque no exista
     */
    @Override
    public CtProbabilidadVentas bajaProbabilidadVentas(String userLoggedIn, Integer idProbabilidadVentas) throws IntranetException {
            ProbabilidadVentasOnStartupCache probabilidadVentasOnStartupCache = ProbabilidadVentasOnStartupCache.getInstance();
            CtProbabilidadVentas ctProbabilidadVentas = probabilidadVentasOnStartupCache.getProbabilidadVentasById(idProbabilidadVentas);
            if (ctProbabilidadVentas == null) {
                log.error("[{}] Intentando dar de baja un Tipo Proyecto con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idProbabilidadVentas, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND);
            }
            log.debug("[{}] Dando de baja Probabilidad Ventas con id[{}]", userLoggedIn, idProbabilidadVentas);



            ctProbabilidadVentas.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            ctProbabilidadVentas.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            ctProbabilidadVentas.setFechaBaja(new Date(System.currentTimeMillis()));
            probabilidadVentasRepository.dischargeProbabilidadVentas(
                    ctProbabilidadVentas.getIdProbabilidadVentas(),
                    ctProbabilidadVentas.getFechaBaja(),
                    ctProbabilidadVentas.getIdCiaUsuarioBaja()
            );
            log.debug("[{}] probabilidad ventas con id[{}] dada de baja. Usuario_modificacion=[{}]",
                    userLoggedIn, idProbabilidadVentas, ctProbabilidadVentas.getIdCiaUsuarioModi());
            probabilidadVentasOnStartupCache.reconfigure();

            return ctProbabilidadVentas;
    }

    /**
     * Método para validar que la nombre de un tipo de proyecto no sea nulo
     * @param probabilidad nombre de un tipo de proyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    private void validateProbabilidad(String userLoggedIn, Integer probabilidad) throws IntranetException{
        log.debug("[{}] Validando probabilidad [{}]",userLoggedIn, probabilidad);
        if(probabilidad == null){
            log.error("[{}] El campo probabilidad no esta especificado. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_PROBABILITY_NULL);
        }
        else if(probabilidad > 100){
            log.error("[{}] El campo probabilidad esta por encima de 100. Lanzando {}", userLoggedIn,
                    IntranetException.class.getSimpleName());
            throw new IntranetException((ErroresEnum.PROBABILIDAD_VENTAS_PROBABILITY_EXCEEDED));
        }
    }


    /**
     * Método para validar que el id de un tipo de proyecto no sea nulo
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @param idProbabilidadVentas id del tipo de proyecto
     * @throws IntranetException si el id no existe
     */
    private void validateId(String userLoggedIn, Integer idProbabilidadVentas) throws IntranetException{
        log.debug("[{}] Validando id [{}]",userLoggedIn, idProbabilidadVentas);
        if(idProbabilidadVentas == null || idProbabilidadVentas < 0){
            log.error("[{}] El campo id no puede ser null o menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_PROBABILIDAD_VENTAS);
        }
    }


}
