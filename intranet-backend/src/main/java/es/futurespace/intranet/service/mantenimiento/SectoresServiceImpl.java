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
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.*;

@Service
public class SectoresServiceImpl implements SectoresService {

    private static final Logger log = FsLogManager.getLogger(SectoresServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final SectoresRepository sectoresRepository;

    @Autowired
    public SectoresServiceImpl(SectoresRepository sectoresRepository) {
        this.sectoresRepository = sectoresRepository;
    }

    /**
     * Método que devuelve una lista con todos los sectores. El parámetro booleano que define
     * si se devuelven todos los sectores o solo los activos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @param filterActive parámetro booleano que define si se devuelven t0dos
     *                     los sectores o solo los activos
     * @return la lista de sectores con status 200 (OK)
     */
    @Override
    public List<CtSectores> getAllSectores(String userLoggedIn, boolean filterActive) {
        try {
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            List<CtSectores> ctSectoresList = sectoresCache.getAllSectores(filterActive);
            return ctSectoresList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que devuelve el sector que tenga como id el pasado como parámetro
     *
     * @param idSector     id del sector a devolver
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el sector con el id pasado y status 200 (OK)
     * @throws IntranetException en caso de que el sector sea null
     */
    @Override
    public CtSectores getSector(Integer idSector, String userLoggedIn) throws IntranetException {
        try {
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            //Validamos el id
            validateIdSector(idSector, userLoggedIn);
            CtSectores ctSectores = sectoresCache.getSectoresById(idSector);
            if (ctSectores == null) {
                log.error("[{}] ctSectores con id[{}] = null. Lanzando {}", userLoggedIn, idSector,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.SECTOR_NOT_FOUND);
            }
            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que crea un nuevo sector dado de alta en la base de datos
     *
     * @param ctSectores   sector que se va a insertar en la base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el sector insertadi con status 200 (OK)
     * @throws Exception si no se puede crear el sector (nombre nulo o ya existe)
     */
    @Override
    public CtSectores createSector(CtSectores ctSectores, String userLoggedIn) throws Exception {
        try {
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            String nombre = ctSectores.getNombre();
            //validación
            validateNameSector(nombre, userLoggedIn);
            validateNameSectorNotExists(sectoresCache, nombre, userLoggedIn);
            //añadimos el usuario creación al objeto
            ctSectores.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            ctSectores = sectoresRepository.save(ctSectores);
            sectoresCache.reconfigure();

            log.info(LOG_INFO + " - created sector with nombre:{}",
                    userLoggedIn,
                    RequestMethod.POST,
                    nombre);

            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un Sector
     *
     * @param ctSectores   Sector modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el sector modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o ya existe)
     */
    @Override
    public CtSectores updateSector(CtSectores ctSectores, String userLoggedIn) throws Exception {
        try {
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            Integer idSector = ctSectores.getIdSector();
            String nombre = ctSectores.getNombre();
            CtSectores result = sectoresCache.getSectoresById(ctSectores.getIdSector());
            if (result == null) {
                throw new IntranetException(ErroresEnum.SECTOR_NOT_FOUND_TO_UPDATE);
            }
            //validacion
            validateIdSector(idSector, userLoggedIn);
            validateNameSector(nombre, userLoggedIn);
            validateNameSectorNotExists(sectoresCache, nombre, userLoggedIn);
            //setteamos el id del usuario de modificación
            ctSectores.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            sectoresRepository.updateSector(
                    ctSectores.getIdSector(),
                    ctSectores.getNombre(),
                    ctSectores.getIdCiaUsuarioModi());
            sectoresCache.reconfigure();

            log.info(LOG_INFO + " - updated sector with idSector:{}",
                    userLoggedIn,
                    RequestMethod.POST,
                    idSector);

            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para dar de baja un Sector  sin borrarlo de la base de datos
     *
     * @param idSector     id del sector al que se quiere dar de baja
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

            validateIdSector(idSector, userLoggedIn);
            ctSectores.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            ctSectores.setFechaBaja(new Date(System.currentTimeMillis()));

            sectoresRepository.dischargeSector(
                    ctSectores.getIdSector(),
                    ctSectores.getFechaBaja(),
                    ctSectores.getIdCiaUsuarioBaja());
            sectoresCache.reconfigure();

            log.info(LOG_INFO + " - deleted sector with idSector:{}",
                    userLoggedIn,
                    RequestMethod.POST,
                    idSector);

            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para validar que el nombre de un sector no sea nulo
     *
     * @param nombre       nombre de un sector
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    private void validateNameSector(String nombre, String userLoggedIn) throws IntranetException {
        if (nombre == null) {
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.SECTOR_NAME_NULL);
        }
        if (nombre.length() >= 50) {
            log.error("[{}] sector con nombre[{}] demasiado largo. Nombre no puede conetener mas de 50 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), nombre, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    /**
     * Método para validar que el id de un sector no sea nulo
     *
     * @param idSector     id del sector
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateIdSector(Integer idSector, String userLoggedIn) throws IntranetException {
        if (idSector == null) {
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_SECTOR);
        }
    }

    /**
     * Método para validar si el nombre de un sector que se va a modificar ya existe en un sector no dado de baja
     *
     * @param sectoresCache lista con todos los sectores en caché
     * @param nombre        nombre del sector
     * @param userLoggedIn  usuario persistido en sesión (usuario logeado)
     * @throws IntranetException SECTOR_ALREADY_EXISTS
     */
    private void validateNameSectorNotExists(SectoresOnStartupCache sectoresCache, String nombre, String userLoggedIn) throws IntranetException {
        CtSectores ctSectores = sectoresCache.getSectoresByName(nombre);
        if (ctSectores != null && ctSectores.getFechaBaja() == null) {
            log.error("[{}] sector con nombre[{}] ya existe. Lanzando {}",
                    userLoggedIn, nombre, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.SECTOR_ALREADY_EXISTS);
        }
    }
}
