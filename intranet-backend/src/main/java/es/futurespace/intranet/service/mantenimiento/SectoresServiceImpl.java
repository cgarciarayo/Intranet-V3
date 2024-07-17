package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.SectoresRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;
import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;

@Service
@Log4j2
public class SectoresServiceImpl implements SectoresService {

    private final SectoresRepository sectoresRepository;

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
            if (filterActive) {
                return sectoresRepository.findAllActive();
            } else {
                return sectoresRepository.findAll();
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
    public CtSectores getSector(Integer idSector, String userLoggedIn)  {
        return sectoresRepository.findById(idSector).get();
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
    public CtSectores createSector(CtSectores ctSectores, String userLoggedIn) throws IntranetException {
        try {

            String nombre = ctSectores.getNombre();
            //Se comprueba que no exista uno con el mismo nombre
            if(sectoresRepository.existsByNombreAndFechaBajaNull(ctSectores.getNombre())){
                throw new IntranetException(ErroresEnum.SECTOR_ALREADY_EXISTS);
            }
            if(sectoresRepository.existsByNombreAndFechaBajaNotNull(ctSectores.getNombre())){
                CtSectores sectorExistente = sectoresRepository.findByNombre(ctSectores.getNombre());
                sectoresRepository.dischargeSector(sectorExistente.getIdSector(),null,null);
                ctSectores.setIdSector(sectorExistente.getIdSector());
                ctSectores.setIdCiaUsuarioModi(sectorExistente.getIdCiaUsuarioModi());
            }
            else {
                //añadimos el usuario creación al objeto
                ctSectores.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                ctSectores = sectoresRepository.save(ctSectores);

                log.info(LOG_INFO + LogConstants.LOG_INFO_CREATE_SECTOR,
                        userLoggedIn,
                        RequestMethod.POST, userLoggedIn,
                        nombre);
            }
            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
    public CtSectores updateSector(CtSectores ctSectores, String userLoggedIn) throws IntranetException {
        try {
            if (sectoresRepository.existsByNombreAndDifferentId(ctSectores.getNombre(), ctSectores.getIdSector())) {
                throw new IntranetException(ErroresEnum.SECTOR_ALREADY_EXISTS);
            }
            ctSectores.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            sectoresRepository.save(ctSectores);
            log.info(LOG_INFO + LogConstants.LOG_INFO_UPDATE_SECTOR,
                    userLoggedIn,
                    RequestMethod.PUT, userLoggedIn,
                    ctSectores.getIdSector());
            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /*public CtSectores updateSector(CtSectores ctSectores, String userLoggedIn) throws IntranetException {
        try {

            //setteamos el id del usuario de modificación
            ctSectores.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            sectoresRepository.updateSector(
                    ctSectores.getIdSector(),
                    ctSectores.getNombre(),
                    ctSectores.getIdCiaUsuarioModi());


            log.info(LOG_INFO + LogConstants.LOG_INFO_UPDATE_SECTOR,
                    userLoggedIn,
                    RequestMethod.POST,userLoggedIn,
                    ctSectores.getIdSector());

            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }*/

    @Override
    public CtSectores activarSector(CtSectores ctSectores, String userLoggedIn) throws IntranetException {
        try {
            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, ctSectores);

            Integer idSector = ctSectores.getIdSector();
            String nombre = ctSectores.getNombre();

            CtSectores oldCtSectores = sectoresRepository.findById(ctSectores.getIdSector()).get();

            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, ctSectores);
            validateIdSector(idSector, userLoggedIn);
            validateNameSector(nombre, userLoggedIn);

            log.debug(LogConstants.LOG_UPDATE_ID_SECTOR, userLoggedIn, ctSectores.getIdSector());


            //actualizamos fecha de baja y el usuario que la está realizando
            oldCtSectores.setFechaBaja(null);
            oldCtSectores.setIdCiaUsuarioBaja(null);
            oldCtSectores.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            oldCtSectores = sectoresRepository.save(oldCtSectores);

            return oldCtSectores;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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
    public CtSectores bajaSector(Integer idSector, String userLoggedIn) throws IntranetException {
        try {
            CtSectores ctSectores = sectoresRepository.findById(idSector).get();

            validateIdSector(idSector, userLoggedIn);
            ctSectores.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            ctSectores.setFechaBaja(new Date(System.currentTimeMillis()));

            sectoresRepository.dischargeSector(
                    ctSectores.getIdSector(),
                    ctSectores.getFechaBaja(),
                    ctSectores.getIdCiaUsuarioBaja());


            log.info(LOG_INFO + LogConstants.LOG_INFO_DELETE_SECTOR,
                    userLoggedIn,
                    RequestMethod.POST,userLoggedIn,
                    idSector);

            return ctSectores;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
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


}
