package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoDesarrolloOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoDesarrolloRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TipoDesarrolloServiceImpl implements TipoDesarrolloService {

    private static final Logger log = FsLogManager.getLogger(TipoDesarrolloServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    TipoDesarrolloRepository tipoDesarrolloRepository;

    /**
     * getAllTipoDesarrollo: Devuelve una lista con todos los tipos de desarrollo
     * @param
     * @return List<CtTiposDesarrollo> Lista con todos los tipos de desarrollo
     * @throws Exception InternalServerError
     */
    @Override
    public List<CtTiposDesarrollo> getAllTipoDesarrollo(){

        try {
            TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = TipoDesarrolloOnStartupCache.getInstance();
            List<CtTiposDesarrollo> tipoDesarrolloList = tipoDesarrolloOnStartupCache.getAllTipoDesarrollo();

            log.debug("[{}] tipoDesarrolloList.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrolloList.size());
            if (log.isTraceEnabled()) {
                tipoDesarrolloList.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }

            return tipoDesarrolloList;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * getAllTipoDesarrolloFiltereActive: Devuelve una lista con todos los tipos de desarrollo activos
     * @param
     * @return List<CtTiposDesarrollo> Lista con los tipos de desarrollo con el campo fechaBaja!=null
     * @throws Exception InternalServerError,
     */
    @Override
    public List<CtTiposDesarrollo> getAllTipoDesarrolloFiltereActive() {
        try {
            TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = TipoDesarrolloOnStartupCache.getInstance();
            List<CtTiposDesarrollo> tipoDesarrolloList = tipoDesarrolloOnStartupCache.getAllTipoDesarrolloFilterActive();

            log.debug("[{}] tipoDesarrolloList.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrolloList.size());
            if (log.isTraceEnabled()) {
                tipoDesarrolloList.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }

            return tipoDesarrolloList;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * getTipoDesarrolloById: Devuelve el tipo de desarrollo con el idTipoDesarrollo asociado
     * @param idTipoDesarrollo Id del tipo de desarrollo a buscar
     * @return CtTiposDesarrollo Objeto tipo de desarrollo encontrado con el idTipoDesarrollo asociado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND
     */
    @Override
    public CtTiposDesarrollo getTipoDesarrolloById(Integer idTipoDesarrollo) throws IntranetException {
        try {
            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
            tipoDesarrollo.setIdTipoDesarrollo(idTipoDesarrollo);
            validateIdTipoDesarrollo(tipoDesarrollo);

            CtTiposDesarrollo tipoDesarrolloObtenido = tipoDesarrolloCache.getTipoDesarrolloById(idTipoDesarrollo);

            log.debug("[{}] tipoDesarrollo = ", tipoDesarrolloObtenido);
            if (tipoDesarrolloObtenido == null) {
                log.error("[{}] tipoDesarrollo con id[{}] = null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        idTipoDesarrollo,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return tipoDesarrolloObtenido;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }
    /**
     * getTipoDesarrolloByName: Devuelve el tipo de desarrollo con el nombre asociado
     * @param nombre Nombre del tipo de desarrollo a buscar
     * @return CtTiposDesarrollo Objeto tipo de desarrollo encontrado con el nombre asociado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo getTipoDesarrolloByName(String nombre) throws IntranetException {
        try {
            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
            tipoDesarrollo.setNombre(nombre);
            validateNombreTipoDesarrollo(tipoDesarrollo);

            CtTiposDesarrollo tipoDesarrolloObtenido = tipoDesarrolloCache.getTipoDesarrolloByName(nombre);

            log.debug("[{}] tipoDesarrollo = ", tipoDesarrolloObtenido);
            if (tipoDesarrolloObtenido == null) {
                log.error("[{}] tipoDesarrollo con nombre[{}] = null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        nombre,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return tipoDesarrolloObtenido;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * createTipoDesarrollo: Crea un tipo de desarrollo con el tipoDesarrollo de entrada
     * @param tipoDesarrollo objeto tipo de desarrollo a crear
     * @return CtTiposDesarrollo objeto tipo de desarrollo creado
     * @throws IntranetException TIPO_DESARROLLO_ALREADY_EXIST, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo createTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), tipoDesarrollo);

            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            validateNombreTipoDesarrollo(tipoDesarrollo);

            CtTiposDesarrollo tipoDesarrolloNew = new CtTiposDesarrollo();
            CtTiposDesarrollo tipoDesarrolloAux = tipoDesarrolloCache.getTipoDesarrolloByName(tipoDesarrollo.getNombre());
            CtTiposDesarrollo tipoDesarrolloCreated = null;

            /* Check if tipoDesarrollo already exist*/
            if (tipoDesarrolloAux == null) {

                // set the params for tipoDesarrolloNew
                tipoDesarrolloNew.setNombre(tipoDesarrollo.getNombre());
                tipoDesarrolloNew.setIdCiaUsuarioAlta(tipoDesarrollo.getIdCiaUsuarioAlta());

                tipoDesarrolloRepository.save(tipoDesarrolloNew);

                tipoDesarrolloCache.reconfigure();

                tipoDesarrolloCreated = tipoDesarrolloCache.getTipoDesarrolloByName(tipoDesarrollo.getNombre());

            } else {
                log.error("[{}] tipo de desarrollo con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        tipoDesarrolloAux.getNombre(),
                        tipoDesarrolloAux.getIdTipoDesarrollo(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_ALREADY_EXIST.getValue());
            }

            return tipoDesarrolloCreated;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), e.getStackTrace() /*Utilities.printStackTrace(e)*/);
            throw e;
        }
    }

    /**
     * updateTipoDesarrollo: Actualiza un tipo de desarrollo con el tipoDesarrollo de entrada
     * @param tipoDesarrollo Obeto asociado a un tipo de desarrollo
     * @return CtTiposDesarrollo Objeto tipo de desarrollo actualizado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, ID_TIPO_DESARROLLO_NULL, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo updateTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), tipoDesarrollo);

            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateIdTipoDesarrollo(tipoDesarrollo);
            validateNombreTipoDesarrollo(tipoDesarrollo);

            CtTiposDesarrollo tipoDesarrolloAux = tipoDesarrolloCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo());
            CtTiposDesarrollo tipoDesarrolloUpdated = null;

            /* Check if tipoDesarrolloAux exist*/
            if (tipoDesarrolloAux != null) {

                // set the params for tipoDesarrolloAux
                tipoDesarrolloAux.setNombre(tipoDesarrollo.getNombre());
                tipoDesarrolloAux.setIdCiaUsuarioModi(tipoDesarrollo.getIdCiaUsuarioModi());

                tipoDesarrolloRepository.save(tipoDesarrolloAux);

                tipoDesarrolloCache.reconfigure();

                tipoDesarrolloUpdated = tipoDesarrolloCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo());

            } else {
                log.error("[{}] tipo de desarrollo con nombre[{}] no existe. id[{}] no encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        tipoDesarrollo.getNombre(),
                        tipoDesarrollo.getIdTipoDesarrollo(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return tipoDesarrolloUpdated;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * dischargeTipodesarrollo: Da de baja un tipo de desarrollo con el tipoDesarrollo de entrada
     * @param tipoDesarrollo Objeto asociado a un tipo de desarrollo
     * @return CtTiposDesarrollo Objeto tipo de desarrollo con fecha de baja actualizada
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, ID_TIPO_DESARROLLO_NULL
     */
    @Override
    public CtTiposDesarrollo dischargeTipodesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), tipoDesarrollo);

            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateIdTipoDesarrollo(tipoDesarrollo);

            CtTiposDesarrollo tipoDesarrolloAux = tipoDesarrolloCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo());
            CtTiposDesarrollo tipoDesarrolloDischarged = null;

            /* Check if tipoDesarrolloAux exist */
            if (tipoDesarrolloAux != null) {

                // set the params for tipoDesarrolloAux
                tipoDesarrolloAux.setIdCiaUsuarioBaja(tipoDesarrollo.getIdCiaUsuarioBaja());
                tipoDesarrolloAux.setFechaBaja(new Date(System.currentTimeMillis()));

                tipoDesarrolloRepository.save(tipoDesarrolloAux);

                tipoDesarrolloCache.reconfigure();

                tipoDesarrolloDischarged = tipoDesarrolloCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo());

            } else {
                log.error("[{}] tipo de desarrollo con nombre[{}] no existe. id[{}] no encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        tipoDesarrollo.getNombre(),
                        tipoDesarrollo.getIdTipoDesarrollo(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return tipoDesarrolloDischarged;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }



    }

    /**
     * validateNombreTipoDesarrollo: Comprueba que el nombre de tipoDesarrollo es valido
     * @param tipoDesarrollo Objeto tipo desarrollo a validar
     * @return
     * @throws IntranetException NAME_NULL
     */
    private void validateNombreTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException{
        if(tipoDesarrollo.getNombre() == null){
            log.error("[{}] tipo de desarrollo con nombre[{}] no existe. nombre no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrollo.getNombre(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
    }

    /**
     * validateIdTipoDesarrollo: Comprueba que el id de tipoDesarrollo es valido
     * @param tipoDesarrollo Objeto tipo desarrollo a validar
     * @return
     * @throws IntranetException ID_TIPO_DESARROLLO_NULL
     */
    private void validateIdTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        if (tipoDesarrollo.getIdTipoDesarrollo() == null) {
            log.error("[{}] tipo de desarrollo con nombre[{}] no existe. id no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrollo.getNombre(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_TIPO_DESARROLLO_NULL);
        }
    }
}
