package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.ContactosRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.LogConstants.ERROR_LOG;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

/**
 * Esta clase contiene los metodos para la gestion de las operaciones relacionadas con los contactos.
 * Implementa la interfaz ContactosService.
 */
@Service
public class ContactosServiceImpl implements ContactosService {

    private static final Logger log = FsLogManager.getLogger(ContactosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final  ContactosRepository contactosRepository;
    private final ClienteRepository clienteRepository;


    @Autowired
    public ContactosServiceImpl(ContactosRepository contactosRepository, ClienteRepository clienteRepository) {
        this.contactosRepository = contactosRepository;
        this.clienteRepository = clienteRepository;
    }

    /**
     * Método que obtiene una lista con todos los Contactos de la Base de Datos
     * @return La lista de Contactos
     */
    public List<CtContactos> getAllContactos(){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_ALL_CONTACTS, userLoggedIn);
        try {
            return contactosRepository.findAll();
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que obtiene un contacto en función del id pasado por parámetro
     * @return el contacto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el CtContactos
     */
    public CtContactos getContacto(Integer id) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_CT_CONTACTS, userLoggedIn);
        try {
            validateIdContacto(id);
            Optional<CtContactos> contacto = contactosRepository.findById(id);
            if(contacto == null){
                log.error(LogConstants.LOG_CT_CONTACTS_ID, userLoggedIn, id,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CONTACTOS_NOT_FOUND);
            }
            return contacto.orElseGet(null);
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para dar de alta un nuevo ctContactos
     * @param ctContactos ctContactos que se va a insertar en Base de Datos
     * @return el ctContactos que se da de alta
     * @throws IntranetException en el caso de que ocurra un error  o validacion
     */
    @Transactional
    public CtContactos createContacto(CtContactos ctContactos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_CREATE_CONTACT, userLoggedIn);
        try {
            // Validamos que el contacto tiene un cliente asociado (obligatorio)


            if(!clienteRepository.existsById(ctContactos.getIdCliente())){
                log.error(LogConstants.LOG_CT_CONTACTS2, userLoggedIn,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CLIENT_NOT_FOUND);
            }
            if(ctContactos.getCliente().getIdCliente() == null){
                log.error(LogConstants.LOG_CT_CONTACTS2, userLoggedIn,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CONTACTOS_NOT_FOUND);
            }

            //Validacion del contacto
            this.validateContacto(ctContactos, true);

            // Seteamos el usuario de alta y guardamos
            ctContactos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            ctContactos.setIdCliente(ctContactos.getCliente().getIdCliente());

            // Añade fecha de alta del contacto
            ctContactos.setFechaAlta(new Date(System.currentTimeMillis()));

            return contactosRepository.save(ctContactos);
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar un ctContactos
     * @param ctContactos ctContactos modificado para actualizar en Base de datos
     * @return el ctContactos modificado
     * @throws IntranetException en el caso de que se produzca un error o validacion
     */
    @Transactional
    public CtContactos updateContacto(CtContactos ctContactos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_UPDATE_CONTACT, userLoggedIn);

        try {
            // Validamos el contacto
            this.validateContacto(ctContactos, false);

            // Seteamos los campos para actualizar el contacto
            ctContactos.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            ctContactos.setFechaModi(new java.util.Date(System.currentTimeMillis()));
            java.util.Date fechaAlta = ctContactos.getFechaAlta();
            ctContactos.setFechaAlta(new Date(fechaAlta.getTime()));
            contactosRepository.updateContacto(ctContactos.getIdContacto(), ctContactos.getNombre(), ctContactos.getPrimerApellido(), ctContactos.getSegundoApellido(), ctContactos.getEmail(), ctContactos.getDepartamento(), ctContactos.getTelefono1(), ctContactos.getTelefono2(), ctContactos.getCargo(), ctContactos.getDireccion(), ctContactos.getLocalidad(), ctContactos.getProvincia().getIdProvincia(), ctContactos.getPais().getIdPais(), ctContactos.getCodigoPostal(), ctContactos.getCliente().getIdCliente());

            return contactosRepository.getContactoById(ctContactos.getIdContacto());
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para eliminar Contactos
     * @param idContacto id del contacto al que se quiere dar de baja
     * @param idCliente usuario persistido en sesión (usuario logeado)
     * @throws IntranetException en el caso de que se produzca un error o validacion
     */
    @Transactional
    public int deleteContacto(Integer idContacto, Integer idCliente) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_UPDATE_CONTACT, userLoggedIn);
        int numeroBorrados;
        try {
            log.info(LogConstants.LOG_DELETE_ID_CONTACT,
                    userLoggedIn, idContacto, idCliente);
            validateIdContacto(idContacto);
            validateIdCliente(idCliente);
            numeroBorrados=contactosRepository.removeContactoByIdAndCliente(idContacto,idCliente);
            contactosRepository.removeContactoByIdAndClienteHistoric(idContacto,idCliente);
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return numeroBorrados;
    }

    /**
     *  Metodo para validar los Ids de CtContactos
     * @param idContacto - id de CtContactos
     * @throws IntranetException Si no pasa la validacion se lanza la excepcion
     */
    private void validateIdContacto(Integer idContacto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.debug(LogConstants.LOG_VALID_CONTACT,userLoggedIn, idContacto);
        if(idContacto == null || idContacto < 0){
            log.error(LogConstants.LOG_ID_NOT_NULL, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CONTACTO);
        }

    }

    /**
     *  Metodo para validar los Ids de Cliente asociados al CtContactos
     * @param idCliente - id de CtContactos
     * @throws IntranetException Si no pasa la validacion se lanza la excepcion
     */
    private void validateIdCliente(long idCliente) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_VALID_CLIENTE,userLoggedIn, idCliente);
        if(idCliente < 0){
            log.error(LogConstants.LOG_ID_NOT_NULL, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CONTACTO);
        }
    }

    /**
     *  Metodo para validar los Ids de CtContactos
     * @param ctContactos -  CtContactos
     * @throws IntranetException Si no pasa la validacion se lanza la excepcion
     */
    private void validateContacto(CtContactos ctContactos, boolean esNuevo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_VALID_CT_CONTACT,userLoggedIn, ctContactos);

        List<CtContactos> contactoSameEmail = contactosRepository.getCtContactosByEmail(ctContactos.getEmail());
        log.info(contactoSameEmail.size());
        if(!contactoSameEmail.isEmpty() && esNuevo){
            log.error(LogConstants.LOG_EXIST_CONTACT, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CONTACTO_ALREADY_EXISTS);
        }
        if((ctContactos.getIdContacto() == null || ctContactos.getIdContacto() < 0 ) && !esNuevo){
            log.error(LogConstants.LOG_CT_CONTACT_NOTNULL, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CONTACTO);
        }
        if(ctContactos.getCliente() == null){
            log.error(LogConstants.LOG_ID_CLIENTE_NOT_NULL, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CLIENTE_ONCONTACTO);
        }
        this.validateLengthsContacto(ctContactos);
    }

    /**
     *  Metodo para validar el tamaño de CtContactos
     * @param ctContactos -  CtContactos
     * @throws IntranetException Si no pasa la validacion se lanza la excepcion
     */
    private void validateLengthsContacto(CtContactos ctContactos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_VALID_LENGTH_CLIENTE,userLoggedIn, ctContactos);
        if((ctContactos.getNombre() != null)&&(ctContactos.getNombre().length()>30)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getPrimerApellido() != null)&&(ctContactos.getPrimerApellido().length()>60)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getSegundoApellido() != null)&&(ctContactos.getSegundoApellido().length()>60)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getEmail() != null)&&(ctContactos.getEmail().length()>40)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getDepartamento() != null)&&(ctContactos.getDepartamento().length()>25)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getTelefono1() != null)&&(ctContactos.getTelefono1().length()>12)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getTelefono2() != null)&&(ctContactos.getTelefono2().length()>12)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getCargo() != null)&&(ctContactos.getCargo().length()>100)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getDireccion() != null)&&(ctContactos.getDireccion().length()>40)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getLocalidad() != null)&&(ctContactos.getLocalidad().length()>30)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
        if((ctContactos.getCodigoPostal() != null)&&(ctContactos.getCodigoPostal().length()>5)){
            log.error(LogConstants.LOG_DEFAULT_ERROR_LENGTH, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);

        }
    }

}
