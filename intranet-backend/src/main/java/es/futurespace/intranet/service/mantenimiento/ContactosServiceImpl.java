package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Cliente;
import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.ClienteRepository;
import es.futurespace.intranet.repository.mantenimiento.ContactosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Esta clase contiene los metodos para la gestion de las operaciones relacionadas con los contactos.
 * Implementa la interfaz ContactosService.
 */
@Service
public class ContactosServiceImpl implements ContactosService {

    private static final Logger log = FsLogManager.getLogger(ContactosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    @Autowired
    private ContactosRepository contactosRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    /**
     * Método que obtiene una lista con todos los Contactos de la Base de Datos
     * @return La lista de Contactos
     * @throws IntranetException en el caso de que se produzca un error o no se encuente el CtContactos
     */
    public List<CtContactos> getAllContactos() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getAll Contactos", userLoggedIn);
        try {
            return contactosRepository.findAll();
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] get CtContactos", userLoggedIn);
        try {
            validateIdContacto(id);
            Optional<CtContactos> contacto = contactosRepository.findById(id);
            if(contacto == null){
                log.error("[{}] CtContactos con id[{}] = null. Lanzando {}", userLoggedIn, id,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CONTACTOS_NOT_FOUND);
            }
            return contacto.orElseGet(null);
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] createContacto", userLoggedIn);
        try {
            // Validamos que el contacto tiene un cliente asociado (obligatorio)
            if(ctContactos.getCliente() == null){
                log.error("[{}] CtContactos. Lanzando {}", userLoggedIn,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CONTACTOS_NOT_FOUND);
            }
            if(ctContactos.getCliente().getId() == null){
                log.error("[{}] CtContactos. Lanzando {}", userLoggedIn,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.CONTACTOS_NOT_FOUND);
            }

            // Seteamos el usuario de alta y guardamos
            ctContactos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            CtContactos result = contactosRepository.save(ctContactos);
            return result;
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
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
        log.info("[{}] updateContacto", userLoggedIn);
        try {
            // Validamos el contacto
            validateContacto(ctContactos);

            // Seteamos los campos para actualizar el contacto
            ctContactos.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

            contactosRepository.updateContacto(
                    ctContactos.getIdContacto(),
                    ctContactos.getNombre(),ctContactos.getApellido1(),
                    ctContactos.getApellido2(),ctContactos.getEmail(),ctContactos.getDepartamento(),
                    ctContactos.getTelefono1(),ctContactos.getTelefono2(),ctContactos.getCargo(),
                    ctContactos.getDireccion(),ctContactos.getLocalidad(),ctContactos.getProvincia(),
                    ctContactos.getPais(),ctContactos.getCodigoPostal(),ctContactos.getCliente(),
                    ctContactos.getIdCiaUsuarioAlta(), ctContactos.getIdCiaUsuarioModi());
            Optional<CtContactos> contactoReturn = contactosRepository.findById(ctContactos.getIdContacto());
            return contactoReturn.orElseGet(CtContactos::new);
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para eliminar Contactos
     * @param idContacto id del contacto al que se quiere dar de baja
     * @param idCliente usuario persistido en sesión (usuario logeado)
     * @throws IntranetException en el caso de que se produzca un error o validacion
     * @return
     */
    @Transactional
    public int deleteContacto(Integer idContacto, long idCliente) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] updateContacto", userLoggedIn);
        int numeroBorrados=0;
        try {
            log.info("[{}] Se va a eliminar definitivamente el contacto con idContacto {} y idCliente {}", userLoggedIn, idContacto, idCliente);
            validateIdContacto(idContacto);
            validateIdCliente(idCliente);
            numeroBorrados=contactosRepository.removeContactoByIdAndCliente(idContacto,idCliente);
            contactosRepository.removeContactoByIdAndClienteHistoric(idContacto,idCliente);
        } catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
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
        log.debug("[{}] Validando id de contacto [{}]",userLoggedIn, idContacto);
        if(idContacto == null || idContacto < 0){
            log.error("[{}] El campo id no puede ser null o menor que 0. Lanzando {}", userLoggedIn,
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
        log.info("[{}] Validando id de Cliente [{}]",userLoggedIn, idCliente);
        if(idCliente < 0){
            log.error("[{}] El campo id no puede ser null o menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CONTACTO);
        }
    }
    /**
     *  Metodo para validar los Ids de CtContactos
     * @param ctContactos -  CtContactos
     * @throws IntranetException Si no pasa la validacion se lanza la excepcion
     */
    private void validateContacto(CtContactos ctContactos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Validando CtContactos [{}]",userLoggedIn, ctContactos);
        if(ctContactos.getIdContacto() == null){
            log.error("[{}] El campo id de ctContactos no puede ser null o menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CONTACTO);
        }
        if(ctContactos.getIdContacto() < 0){
            log.error("[{}] El campo id de ctContactos no puede ser null o menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CONTACTO);
        }
        if(ctContactos.getCliente() == null){
            log.error("[{}] El campo id de cliente no puede ser null o menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CLIENTE_ONCONTACTO);
        }
        if(ctContactos.getCliente().getId() == null){
            log.error("[{}] El campo id de cliente no puede ser null o menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_CLIENTE_ONCONTACTO);
        }

        validateLengthsContacto(ctContactos);
    }
    /**
     *  Metodo para validar el tamaño de CtContactos
     * @param ctContactos -  CtContactos
     * @throws IntranetException Si no pasa la validacion se lanza la excepcion
     */
    private void validateLengthsContacto(CtContactos ctContactos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] validate Length Contacto [{}]",userLoggedIn, ctContactos);
        if((ctContactos.getNombre() != null)){
            if((ctContactos.getNombre().length()>30)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getApellido1() != null)){
            if((ctContactos.getApellido1().length()>60)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getApellido2() != null)){
            if((ctContactos.getApellido2().length()>60)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getEmail() != null)){
            if((ctContactos.getEmail().length()>40)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getDepartamento() != null)){
            if((ctContactos.getDepartamento().length()>25)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getTelefono1() != null)){
            if((ctContactos.getTelefono1().length()>12)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getTelefono2() != null)){
            if((ctContactos.getTelefono2().length()>12)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getCargo() != null)){
            if((ctContactos.getCargo().length()>100)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getDireccion() != null)){
            if((ctContactos.getDireccion().length()>40)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getLocalidad() != null)){
            if((ctContactos.getLocalidad().length()>30)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getProvincia() != null)){
            if((ctContactos.getProvincia().length()>15)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getPais() != null)){
            if((ctContactos.getPais().length()>20)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
        if((ctContactos.getCodigoPostal() != null)){
            if((ctContactos.getCodigoPostal().length()>5)) {
                log.error("[{}] El campo excede el tamaño maximo establecido. Lanzando {}", userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
            }
        }
    }

}
