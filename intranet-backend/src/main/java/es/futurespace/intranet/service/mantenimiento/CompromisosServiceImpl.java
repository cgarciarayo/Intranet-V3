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

@Service
public class CompromisosServiceImpl implements CompromisosService{

    private static final Logger log = FsLogManager.getLogger(CompromisosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private CompromisoRepository compromisoRepository;


    @Override
    public List<CtCompromisos> getAllCompromisos(String userLoggedIn) throws IntranetException {
        try {
            CompromisosOnStartupCache compromisosCache = CompromisosOnStartupCache.getInstance();

            List<CtCompromisos> allCompromisos = compromisosCache.getAllCompromiso();
            log.debug("[{}] allCompromisos.size = {}", userLoggedIn, allCompromisos.size());
            if (allCompromisos == null){
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND);
            }
            return allCompromisos;
        } catch(Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw  e;
        }
    }


    @Override
    public List<CtCompromisos> getCompromisosActiveList(String trid) throws IntranetException{
        try{
            List<CtCompromisos> compromisosActivosList = compromisoRepository.searchActives();
            log.debug("[{}] compromisosActivosList.size = {}", trid, compromisosActivosList.size());

            return compromisosActivosList;

        } catch (Exception e){
            log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
            throw  e;
        }
    }

    @Override
    public CtCompromisos createCompromiso(CtCompromisos compromiso, String userLoggedIn) throws Exception {
        try {
           CompromisosOnStartupCache compromisosCache = CompromisosOnStartupCache.getInstance();

            log.debug("[{}] {}", userLoggedIn, compromiso);
            // validacion
            String nombre = compromiso.getNombre();
            validateNombre(nombre, userLoggedIn);
            log.debug("[{}] Buscando compromiso con nombre=[{}]", userLoggedIn, nombre);
            if (compromisosCache.getCompromisoByDesc(nombre) != null) {
                log.error("[{}] compromiso con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        userLoggedIn, nombre, compromiso.getIdCompromiso(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_ALREADY_EXISTS);
            }
            compromiso = compromisoRepository.save(compromiso);
            compromisosCache.reconfigure();

            log.debug("[{}] CtCompromisos = {}", userLoggedIn, compromiso);
            return compromiso;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtCompromisos updateCompromiso(CtCompromisos compromiso, String userLoggedIn) throws Exception {
        try {
            CompromisosOnStartupCache compromisosCache = CompromisosOnStartupCache.getInstance();

            log.debug("[{}] {}", userLoggedIn, compromiso);
            validateNombre(compromiso.getNombre(), userLoggedIn);
            CtCompromisos result = compromisosCache.getCompromisoById(compromiso.getIdCompromiso());
            if (result == null) {
                log.error("[{}] Trying to update non existent CtCompromisos. Throwing {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }
            log.debug("[{}] Actualizando compromiso con id[{}]", userLoggedIn, compromiso.getIdCompromiso());

            if(!compromiso.getNombre().equals(result.getNombre())){
                result.setNombre(compromiso.getNombre());
            }

            //insertamos última fecha de modificación y el usuario que la está realizando
            result.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

            compromiso = compromisoRepository.save(result);
            compromisosCache.reconfigure();

            log.debug("[{}] CtCompromisos = {}", userLoggedIn, compromiso);
            return compromiso;
        } catch (Exception e) {
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtCompromisos bajaCompromiso(Integer idCompromiso, String userLoggedIn) throws Exception {
        try{
            //validación
            CompromisosOnStartupCache compromisosCache = CompromisosOnStartupCache.getInstance();
            CtCompromisos deleteCompromiso = compromisosCache.getCompromisoById(idCompromiso);
            if (deleteCompromiso == null) {
                log.error("[{}] Intentando dar de baja una CtCompromisos con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idCompromiso, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND);
            }
            log.debug("[{}] Dando de baja CtCompromisos con id[{}]", userLoggedIn, idCompromiso);

            deleteCompromiso.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            deleteCompromiso.setFechaBaja(new Date(System.currentTimeMillis()));
            deleteCompromiso = compromisoRepository.saveAndFlush(deleteCompromiso);
            compromisosCache.reconfigure();
            log.debug("[{}] CtCompromisos con id[{}] dada de baja. idCiaUsuarioBaja=[{}], fBaja=[{}]", userLoggedIn,
                    idCompromiso, deleteCompromiso.getIdCiaUsuarioBaja(), deleteCompromiso.getFechaBaja());
            return deleteCompromiso;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }




    @Override
    public CtCompromisos getCompromiso(Integer idCompromiso, String userLoggedIn) throws IntranetException{
        try {
            CompromisosOnStartupCache compromisosCache = CompromisosOnStartupCache.getInstance();
            //validacion
            validateId(idCompromiso, userLoggedIn);
            CtCompromisos compromisos = compromisosCache.getCompromisoById(idCompromiso);
            log.debug("[{}] compromiso = ", compromisos);
            if(compromisos == null){
                log.error("[{}] compromiso con id[{}] = null. Lanzando {}", userLoggedIn, idCompromiso,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND);
            }
            return compromisos;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }



    public void validateNombre(String nombre, String trid) throws IntranetException{
        log.debug("[{}] Validando nombre [{}]",trid, nombre);
        if (nombre == null) {
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", trid,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
    }

    public void validateId(Integer idCompromiso, String userLoggedIn) throws IntranetException{
        log.debug("[{}] Validando id [{}]",userLoggedIn, idCompromiso);
        if(idCompromiso == null){
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_COMMITMENT);
        }
    }
}
