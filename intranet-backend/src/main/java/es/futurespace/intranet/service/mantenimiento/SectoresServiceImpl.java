package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.SectoresOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.SectoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class SectoresServiceImpl implements SectoresService{

    private static final Logger log = FsLogManager.getLogger(SectoresServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private SectoresRepository sectoresRepository;

    /**
     * método que devuelve una lista con todos los sectores. El parametro booleano que define
     * si se devuelven todos los sectores o solo los activos
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @param filterActive parametro booleano que define si se devuelven todos
     *                     los sectores o solo los activos
     * @return la lista de sectores con status 200 (OK)
     */
    @Override
    public List<CtSectores> getAllSectores(String userLoggedIn, boolean filterActive){
        try{
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            List<CtSectores> ctSectoresList = sectoresCache.getAllSectores(filterActive);
            log.debug("[{}] ctSectoresList.size = {}", userLoggedIn, ctSectoresList.size());
            if(log.isTraceEnabled()){
                ctSectoresList.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
            }
            return ctSectoresList;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * metodo que devuelve el sector que tenga como id el pasado como parámetro
     * @param idSector id del sector a devovler
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return el sector con el id pasado y status 200 (OK)
     * @throws IntranetException en caso de que el sector sea null
     */
    @Override
    public CtSectores getSector(Integer idSector, String userLoggedIn) throws IntranetException {
        try{
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            //Validamos el id
            validateId(idSector, userLoggedIn);
            CtSectores ctSectores = sectoresCache.getSectoresById(idSector);
            log.debug("[{}] ctSectores", ctSectores);
            if(ctSectores == null){
                log.error("[{}] ctSectores con id[{}] = null. Lanzando {}", userLoggedIn, idSector,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.SECTOR_NOT_FOUND);
            }
            return ctSectores;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que crea un nuevo sector dado de alta en la base de datos
     * @param ctSectores sector que se va a insertar en la base de datos
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return el sector insertadi con status 200 (OK)
     * @throws Exception si no se puede crear el sector (nombre nulo o ya existe)
     */
    @Override
    public CtSectores createSector(CtSectores ctSectores, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {}", userLoggedIn, ctSectores);
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            //validacion
            String nombre = ctSectores.getNombre();
            validateName(nombre, userLoggedIn);
            log.debug("[{}] Buscando ctSectores con nombre =[{}]", userLoggedIn, nombre);
            if (sectoresCache.getSectoresByName(nombre) != null && sectoresCache.getSectoresByName(nombre).getFechaBaja() == null ){
                //if (sectoresCache.getSectoresByName(nombre).getFechaBaja() != null ){
                    log.error("[{}] sector activo con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        userLoggedIn, nombre, ctSectores.getIdSector(), IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.SECTOR_ALREADY_EXISTS);
                //}
            }
            //añadimos el usuario creación al objeto
            ctSectores.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            ctSectores = sectoresRepository.save(ctSectores);
            log.debug("[{}] CtSectores = {}",userLoggedIn, ctSectores);
            sectoresCache.reconfigure();

            return ctSectores;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un Sector
     * @param ctSectores Sector modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el sector modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o ya existe)
     */
    @Override
    public CtSectores updateSector(CtSectores ctSectores, String userLoggedIn) throws Exception {
        try {
            log.debug("[{}] {}", userLoggedIn, ctSectores);
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            Integer idSector = ctSectores.getIdSector();
            String nombre = ctSectores.getNombre();
            Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
            CtSectores result = sectoresCache.getSectoresById(ctSectores.getIdSector());
            if (result == null) {
                throw new IntranetException(ErroresEnum.SECTOR_NOT_FOUND_TO_UPDATE);
            }
            //validacion
            validateName(nombre, userLoggedIn);
            validateNameExists(sectoresCache, idSector, nombre, userLoggedIn);
            log.debug("[{}] Actualizando ctSectores con id[{}]", userLoggedIn, ctSectores.getIdSector());

            ctSectores.setIdCiaUsuarioModi(usuarioModificacion);
            ctSectores = sectoresRepository.save(ctSectores);
            log.debug("[{}] CtSectores = {}",userLoggedIn, ctSectores);
            sectoresCache.reconfigure();

            return ctSectores;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para dar de baja un Sector  sin borrarlo de la base de datos
     * @param idSector id del sector al que se quiere dar de baja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el sector dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un sector porque no exista
     */
    @Override
    public CtSectores bajaSector(Integer idSector, String userLoggedIn) throws Exception {
        try {
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            CtSectores ctSectores = sectoresCache.getSectoresById(idSector);
            if (ctSectores == null) {
                log.error("[{}] Intentando dar de baja un Sector con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idSector, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.SECTOR_NOT_FOUND);
            }
            log.debug("[{}] Dando de baja Sector con id[{}]", userLoggedIn, idSector);

            ctSectores.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            ctSectores.setFechaBaja(new Date(System.currentTimeMillis()));
            sectoresRepository.save(ctSectores);
            log.debug("[{}] Sector con id[{}] dado de baja. Usuario_baja=[{}], fBaja=[{}]",
                    userLoggedIn, idSector, ctSectores.getIdCiaUsuarioModi(), ctSectores.getFechaBaja());
            sectoresCache.reconfigure();

            return ctSectores;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para validar que el nombre de un sector no sea nulo
     * @param nombre nombre de un sector
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    @Override
    public void validateName(String nombre, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando nombre [{}]",userLoggedIn, nombre);
        if(nombre == null){
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.SECTOR_NAME_NULL);
        }
    }

    /**
     * Método para validar que el id de un sector no sea nulo
     * @param idSector id del sector
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    @Override
    public void validateId(Integer idSector, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando id [{}]",userLoggedIn, idSector);
        if(idSector == null){
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_SECTOR);
        }
    }

    /**
     * Método para validar si el nombre de un sector que se va a modificar ya existe en un sector no dado de baja
     * @param sectoresCache lista con todos los sectores en caché
     * @param idSector id del sector
     * @param nombre nombre del sector
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException
     */
    @Override
    public void validateNameExists(SectoresOnStartupCache sectoresCache , Integer idSector, String nombre,
                                          String userLoggedIn) throws IntranetException {
        CtSectores ctSectores = sectoresCache.getSectoresByName(nombre);
        if(ctSectores != null && nameExists(ctSectores, nombre, idSector)){
            log.error("[{}] sector con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                    userLoggedIn, nombre, idSector, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.SECTOR_ALREADY_EXISTS);
        }
    }

    /**
     * Método que define si un nombre es válido
     * @param ctSectores el sector que se quiere comprobar
     * @param nombre el nuevo nombre del sector
     * @param idSector id del sector
     * @return true si el nombre existe para un sector no dado de baja
     */
    private static boolean nameExists(CtSectores ctSectores, String nombre, Integer idSector){
        return ctSectores.getNombre().equals(nombre) && ctSectores.getFechaBaja() == null &&
                !ctSectores.getIdSector().equals(idSector);
    }
}
