package es.futurespace.intranet.service.mantenimiento;
import es.futurespace.intranet.entity.mantenimiento.Contacto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ContactoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactosServiceImpl implements ContactosService {

    private static final Logger log = FsLogManager.getLogger(ContactosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    private ContactoRepository contactoRepository;


    @Override
    public List<Contacto> getAllContactos() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getAll Contactos", userLoggedIn);
        try {
            return contactoRepository.findAll();
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public Contacto getContacto(long id) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] get Contacto", userLoggedIn);
        try {
            validateId(id);
            Contacto contacto = contactoRepository.getOne(id);
            if(contacto == null){
                log.error("[{}] Contacto con id[{}] = null. Lanzando {}", userLoggedIn, id,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CONTACTOS_NOT_FOUND);
            }
            return contacto;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public Contacto createContacto(Contacto contacto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] createContacto", userLoggedIn);
        try {
            validateContacto(contacto);
            Contacto result = contactoRepository.save(contacto);
            if(contacto == null){
                log.error("[{}] Contactos con id[{}] = null. Lanzando {}", userLoggedIn,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CONTACTOS_NOT_FOUND);
            }
            return contacto;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public Contacto updateContacto(Contacto contacto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] updateContacto", userLoggedIn);
        try {
            validateContacto(contacto);
            Contacto result = contactoRepository.save(contacto);
            if(result == null){
                log.error("[{}] Contacto con id[{}] = null. Lanzando {}", userLoggedIn,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CONTACTOS_NOT_FOUND);
            }
            return contacto;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public void borrarContacto(long id) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] updateContacto", userLoggedIn);
        try {
            validateId(id);
            contactoRepository.deleteById(id);
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    private void validateId(long id){

    }
    private void validateContacto(Contacto contacto){

    }

}
