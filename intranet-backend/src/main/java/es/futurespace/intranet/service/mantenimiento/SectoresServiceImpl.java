package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.SectoresOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.SectoresRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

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
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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
                log.error(LogConstants.LOG_CTSECTORES_IDNULL, userLoggedIn, idSector,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.SECTOR_NOT_FOUND);
            }
            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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

            log.info(LOG_INFO + LogConstants.LOG_INFO_CREATE_SECTOR,
                    userLoggedIn,
                    RequestMethod.POST,
                    nombre);

            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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

            log.info(LOG_INFO + LogConstants.LOG_INFO_UPDATE_SECTOR,
                    userLoggedIn,
                    RequestMethod.POST,
                    idSector);

            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtSectores altaSector(CtSectores ctSectores, String userLoggedIn) throws IntranetException {
        try {
            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, ctSectores);
            SectoresOnStartupCache sectoresCache = SectoresOnStartupCache.getInstance();
            Integer idSector = ctSectores.getIdSector();
            String nombre = ctSectores.getNombre();
            CtSectores result = sectoresCache.getSectoresById(ctSectores.getIdSector());
            if (result == null) {
                throw new IntranetException(ErroresEnum.SECTOR_NOT_FOUND_TO_UPDATE);
            }
            CtSectores oldCtSectores = sectoresRepository.findById(ctSectores.getIdSector()).get();

            if(ctSectores != null){
                log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, ctSectores);
                validateIdSector(idSector, userLoggedIn);
                validateNameSector(nombre, userLoggedIn);
                validateNameSectorNotExists(sectoresCache, nombre, userLoggedIn);
                log.debug(LogConstants.LOG_UPDATE_ID_SECTOR, userLoggedIn, ctSectores.getIdSector());


                //actualizamos fecha de alta y de baja y el usuario que la está realizando
                oldCtSectores.setFechaBaja(null);
                oldCtSectores.setIdCiaUsuarioBaja(null);
                oldCtSectores.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldCtSectores.setFechaAlta(new Date(System.currentTimeMillis()));
                sectoresRepository.save(oldCtSectores);

                log.debug(LogConstants.LOG_CT_SECTORES_ALTA, userLoggedIn, ctSectores, ctSectores.getIdCiaUsuarioAlta(), ctSectores.getFechaAlta());
                return oldCtSectores;
            }else{
                log.error(LogConstants.LOG_CT_SECTORES_NOT_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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
                log.error(LogConstants.LOG_TRY_BAJA_SECTORES,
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

            log.info(LOG_INFO + LogConstants.LOG_INFO_DELETE_SECTOR,
                    userLoggedIn,
                    RequestMethod.POST,
                    idSector);

            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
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
            log.error(LogConstants.LOG_NOMBRE_NOT_ESPECIFICADO, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.SECTOR_NAME_NULL);
        }
        if (nombre.length() >= 50) {
            log.error(LogConstants.LOG_SECTOR_NOMBRE_LESS,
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
            log.error(LogConstants.LOG_ID_LESS, userLoggedIn,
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
            log.error(LogConstants.LOG_SECTOR_NOMBRE_EXIST,
                    userLoggedIn, nombre, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.SECTOR_ALREADY_EXISTS);
        }
    }
}
