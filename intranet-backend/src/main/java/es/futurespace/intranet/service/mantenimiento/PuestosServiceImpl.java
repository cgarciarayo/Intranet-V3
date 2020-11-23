package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class PuestosServiceImpl implements PuestosService {

    private static final Logger log = FsLogManager.getLogger(PuestosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private PuestosRepository puestosRepository;

    /**
     * Método que obtiene una lista con todos los puestos de la Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de CtPuestos
     */
    @Override
    public List<CtPuestos> getAllPuestos(String userLoggedIn) {
        try {
            PuestosOnStartupCache PuestosCache = PuestosOnStartupCache.getInstance();
            List<CtPuestos> puestosList = PuestosCache.getAllPuestos();
            log.debug("[{}] puestosList.size = {}", userLoggedIn, puestosList.size());
            if(log.isTraceEnabled()){
                puestosList.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
            }
            return puestosList;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que obtiene un puesto en función del id pasado por parámetro
     * @param idPuesto id del puesto que se quiere obtener
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el puesto
     */
    @Override
    public CtPuestos getPuestos(Integer idPuesto, String userLoggedIn) throws IntranetException{
        try {
            PuestosOnStartupCache PuestosCache = PuestosOnStartupCache.getInstance();
            //validacion
            validateId(idPuesto, userLoggedIn);
            CtPuestos puestos = PuestosCache.getPuestosById(idPuesto);
            log.debug("[{}] puestos = ", puestos);
            if(puestos == null){
                log.error("[{}] puestos con id[{}] = null. Lanzando {}", userLoggedIn, idPuesto,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND);
            }
            return puestos;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para dar de alta un nuevo puesto
     * @param puestos Puesto que se va a insertar en Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto que se da de alta
     * @throws Exception en el caso de que no se pueda dar de alta (descripción o costeHora nulos, o ya
     * exista el puesto)
     */
    @Override
    public CtPuestos createPuestos(CtPuestos puestos, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {}", userLoggedIn, puestos);
            PuestosOnStartupCache PuestosCache = PuestosOnStartupCache.getInstance();
            //validacion
            String description = puestos.getNombre();
            BigDecimal costPerHour = puestos.getCosteHora();
            validateDescription(description, userLoggedIn);
            log.debug("[{}] Buscando puestos con descripcion=[{}]", userLoggedIn, description);
            if (PuestosCache.getPuestosByDesc(description) != null){
                log.error("[{}] puesto con descripcion[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        userLoggedIn, description, puestos.getIdPuesto(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PUESTO_ALREADY_EXISTS);
            }
            //añadimos usuario y fecha de creación al objeto
            puestos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            // puestos.setAbreviatura("");

            puestos = puestosRepository.save(puestos);
            log.debug("[{}] CtPuestos = {}",userLoggedIn, puestos);
            PuestosCache.reconfigure();

            return puestos;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar un Puesto
     * @param puestos Puesto modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto modificado
     * @throws Exception en el caso de que no se pueda modificar (descripción o costeHora nulos, o ya
     * exista la descripción)
     */
    @Override
    public CtPuestos updatePuestos(CtPuestos puestos, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {}", userLoggedIn, puestos);
            PuestosOnStartupCache PuestosCache = PuestosOnStartupCache.getInstance();
            int idPuesto = puestos.getIdPuesto();
            String description = puestos.getNombre();
            String abreviatura = puestos.getAbreviatura();
            CtPuestos result = PuestosCache.getPuestosById(puestos.getIdPuesto());
            if (result == null) {
                throw new IntranetException(ErroresEnum.PUESTO_NOT_FOUND_TO_UPDATE);
            }
            //validacion
            validateDescription(description, userLoggedIn);
            validateDescriptionExists(PuestosCache, idPuesto, description, abreviatura, userLoggedIn);
            log.debug("[{}] Actualizando puestos con id[{}]", userLoggedIn, puestos.getIdPuesto());

            Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
            puestos.setIdCiaUsuarioModi(usuarioModificacion);
            puestos = puestosRepository.save(puestos);
            log.debug("[{}] CtPuestos = {}",userLoggedIn, puestos);

            PuestosCache.reconfigure();

            return puestos;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para dar de baja un Puesto
     * @param idPuesto id del puesto al que se quiere dar de baja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un puesto porque no exista
     */
    @Override
    public CtPuestos bajaPuestos(Integer idPuesto, String userLoggedIn) throws Exception {
        try {
            PuestosOnStartupCache PuestosCache = PuestosOnStartupCache.getInstance();
            CtPuestos puestos = PuestosCache.getPuestosById(idPuesto);
            if (puestos == null) {
                log.error("[{}] Intentando dar de baja un CtPuestos con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idPuesto, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND);
            }
            log.debug("[{}] Dando de baja CtPuestos con id[{}]", userLoggedIn, idPuesto);


            puestos.setFechaBaja(new Date(System.currentTimeMillis()));
            puestos.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            puestosRepository.save(puestos);
            log.debug("[{}] CtPuestos con id[{}] dada de baja. Usuario_modificacion=[{}], fBaja=[{}]",
                    userLoggedIn, idPuesto, puestos.getIdCiaUsuarioModi(), puestos.getFechaBaja());

            PuestosCache.reconfigure();

            return puestos;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para validar que la descripción de un puesto no sea nula
     * @param description descripción de un puesto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si la descripción es nula
     */
    @Override
    public void validateDescription(String description, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando descripcion [{}]",userLoggedIn, description);
        if(description == null){
            log.error("[{}] El campo descripcion no esta especificado. Lanzando {}", userLoggedIn, 
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
    }

    /**
     * Método para validar que el id de un puesto no sea nulo
     * @param idPuesto id del puesto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    @Override
    public void validateId(Integer idPuesto, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando id [{}]",userLoggedIn, idPuesto);
        if(idPuesto == null){
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn, 
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_PUESTOS);
        }
    }

    /**
     * Método para validar si la descripción de un puesto que se va a modificar ya existe en un puesto no dado de baja
     * @param PuestosCache lista con todos los puestos en caché
     * @param idPuesto id del puesto
     * @param nombre descripción del puesto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException
     */
    @Override
    public void validateDescriptionExists(PuestosOnStartupCache PuestosCache, int idPuesto, String nombre,
                                          String abreviatura, String userLoggedIn) throws IntranetException {
        CtPuestos puestos = PuestosCache.getPuestosByDesc(nombre);
        if(puestos != null && descriptionExists(puestos, nombre, abreviatura, idPuesto)){
            log.error("[{}] puesto con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                    userLoggedIn, nombre, idPuesto, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PUESTO_ALREADY_EXISTS);
        }
    }

    /**
     * Metodo para recuperar todos los puestos activos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return
     * @throws IntranetException
     */
    @Override
    public List<CtPuestos> getPuestosActivosList(String userLoggedIn) throws IntranetException {
        try{
            List<CtPuestos> puestosActiveList = puestosRepository.searchActives();
            log.debug("[{}] unidadEjecucionActiveList.size = {}", userLoggedIn, puestosActiveList.size());
            return puestosActiveList;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw  e;
        }
    }

    /**
     * Método que define si una descripción es válida
     * @param puestos el puesto que se quiere comprobar
     * @param nombre la nueva descripción del puesto
     * @param idPuesto id del puesto
     * @return true si la descripción existe para un puesto no dado de baja
     */
    private static boolean descriptionExists(CtPuestos puestos, String nombre, String abreviatura, int idPuesto){
        return puestos.getNombre().equals(nombre) && puestos.getFechaBaja() == null &&
                puestos.getAbreviatura().equals(abreviatura) && !puestos.getIdPuesto().equals(idPuesto);
    }

}
