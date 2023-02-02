package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.IAuthenticationFacade;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.CryptographyUtils;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

/**
 * Esta clase contiene los metodos para la gestion de las operaciones relacionadas con la cuenta bancaria del empleado.
 * Implementa la interfaz CuentaBancariaService.
 */
@Service
public class CuentaBancariaServiceImpl implements CuentaBancariaService {

    private static final Logger log = FsLogManager.getLogger(CuentaBancariaServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final IAuthenticationFacade principal;

    private final EmpleadosRepository empleadosRepository;

    private final EmailService emailService;

    @Autowired
    public CuentaBancariaServiceImpl(IAuthenticationFacade principal, EmailService emailService, EmpleadosRepository empleadosRepository) {
        this.principal = principal;
        this.emailService = emailService;
        this.empleadosRepository = empleadosRepository;
    }

    /**
     * Metodo para actualizar el numero de cuenta de un empleado.
     * NOTA: La cuenta bancaria viene encriptada desde el Front
     *
     * @param nCuentaEncriptadaFront - Numero de Cuenta del empleado.
     * @return número de cuenta encriptado
     */
    public String updateCuentaBancaria(String nCuentaEncriptadaFront) throws Exception {
        EmEmpleados empleadoLogeado = empleadosRepository.findByIdCiaEmpleado(principal.getLoggedIdCia())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        ;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            String nCuenta = desencriptarCuentaBancariaFront(nCuentaEncriptadaFront);
            String nCuentaEncriptadoBBDD = encriptarCuentaBancariaBBDD(nCuenta);
            empleadosRepository.updateCuenta(empleadoLogeado.getIdCiaEmpleado(), nCuentaEncriptadoBBDD);

            // Mandamos el email a rrhh de actualizacion de cuenta bancaria
            emailService.solicitudCambioCuentaBancaria(userLoggedIn, empleadoLogeado);

            log.info(LOG_INFO + LogConstants.LOG_INFO_UPDATE_CUENTABAN +
                            LogConstants.LOG_INFO_UPDATE_EMPLOYEES,
                    userLoggedIn,
                    RequestMethod.POST);

            return nCuentaEncriptadoBBDD;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /////////////// Metodos para el cifrado y descifrado del numero de cuenta en bbdd /////////////////////////////////

    /**
     * Aplica la encriptación AES a la cadena de texto usando la clave indicada.
     * Utilizado para el encriptado del numero de cuenta bancaria  antes de su guardado en bbdd
     *
     * @param datos Cadena a encriptarCuentaBancariaBBDD.
     * @return Información encriptada.
     */
    public String encriptarCuentaBancariaBBDD(String datos) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String encriptado = "";

        try {
            SecretKeySpec secretKey = this.crearClaveCifradoBBDD();
            Cipher cipher = Cipher.getInstance(Constants.CIFRADO_BYTES);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] datosEncriptar = datos.getBytes(StandardCharsets.UTF_8);
            byte[] bytesEncriptados = cipher.doFinal(datosEncriptar);
            encriptado = Base64.getEncoder().encodeToString(bytesEncriptados);

            log.info(LOG_INFO + LogConstants.LOG_INFO_ENCRYPT_CUENTABAN,
                    userLoggedIn,
                    RequestMethod.POST);

            return encriptado;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE + LogConstants.LOG_ERROR_ENCRYPT_CUENTABAN, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG + LogConstants.LOG_ERROR_ENCRYPT_CUENTABAN, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(ErroresEnum.ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_ENCRYPT);
        }
    }

    /**
     * Desencripta la cadena de texto indicada usando la clave de encriptación.
     * Utilizado para el desencriptado del numero de cuenta bancaria  al recuperarlo de base de de datos
     *
     * @param datosEncriptados Datos encriptados.
     * @return Información desencriptada.
     */
    public String desencriptarCuentaBancariaBBDD(String datosEncriptados) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String datos = "";
        try {
            SecretKeySpec secretKey = this.crearClaveCifradoBBDD();
            Cipher cipher = Cipher.getInstance(Constants.CIFRADO_BYTES);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] bytesEncriptados = Base64.getDecoder().decode(datosEncriptados);
            byte[] datosDesencriptados = cipher.doFinal(bytesEncriptados);
            datos = new String(datosDesencriptados);

            log.info(LOG_INFO + LogConstants.LOG_INFO_DESENCRYPT_CUENTABAN,
                    userLoggedIn,
                    RequestMethod.POST);

            return datos;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE + LogConstants.LOG_ERROR_DESENCRYPT_CUENTABAN, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG + LogConstants.LOG_ERROR_DESENCRYPT_CUENTABAN, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(ErroresEnum.ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_DENCRYPT);
        }
    }

    /**
     * Crea la clave de encriptacion usada internamente.
     * Utilizado para el encriptado/desencriptado del numero de cuenta bancaria  al recuperarlo/guardar en base de de datos
     *
     * @return Clave de encriptacion.
     */
    private SecretKeySpec crearClaveCifradoBBDD() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        SecretKeySpec secretKey = null;

        try {
            byte[] claveEncriptacion = Constants.KEY_CIFRADO_BBDD.getBytes(StandardCharsets.UTF_8);
            MessageDigest sha = MessageDigest.getInstance(Constants.CIFRADO_BYTES2);
            claveEncriptacion = sha.digest(claveEncriptacion);
            claveEncriptacion = Arrays.copyOf(claveEncriptacion, 16);
            secretKey = new SecretKeySpec(claveEncriptacion, Constants.CIFRADO_BYTES);
            log.info(LOG_INFO + LogConstants.LOG_INFO_CREATE_CLAVE,
                    userLoggedIn,
                    RequestMethod.POST);

            return secretKey;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE + LogConstants.LOG_ERROR_CREATE_CLAVE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG + LogConstants.LOG_ERROR_CREATE_CLAVE, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(ErroresEnum.ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_CREATE_ENCRYPT_KEY);
        }
    }

    /////////////// Métodos para el manejo de la cuenta bancaria cifrada (cifra y descifra con los algortimos para /////
    /////////////// devolver la cuenta o guardar la cuenta en bbdd                                                //////

    /**
     * Aplica la encriptación al número de cuenta bancaria que vamos a mandar al front.
     * Recibe un número de cuenta plano sin cifrar
     *
     * @param nCuenta número de cuenta plano
     * @return Información encriptada con el algoritmo que encripta para enviar la información sensible al front.
     */
    public String encriptarCuentaBancariaFront(String nCuenta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            // Encriptamos la cuenta con el algoritmo  que se utiliza en front
            CryptographyUtils crypto = new CryptographyUtils();
            String cuentaEncriptadaFront = crypto.encrypt(CryptographyUtils.SALT, CryptographyUtils.IV, CryptographyUtils.PASSWORD, CryptographyUtils.ITERATION_COUNT_FRONT, CryptographyUtils.KEY_SIZE_FRONT, nCuenta);

            log.info(LOG_INFO + LogConstants.LOG_INFO_CREATE_CLAVE,
                    userLoggedIn,
                    RequestMethod.POST);

            return cuentaEncriptadaFront;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE + LogConstants.LOG_ERROR_CREATE_CLAVE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG + LogConstants.LOG_ERROR_CREATE_CLAVE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Desencripta la información de la cuenta bancaria que viene del front (encriptada en front)
     * Recibe un número de cuenta cifrado del front
     * Utilizado para el encriptado del numero de cuenta bancaria  antes de su guardado en bbdd
     *
     * @param nCuentaCifrado número de cuenta plano
     * @return Información encriptada con el algoritmo que encripta el número de cuenta para guardarlo en base de datos.
     */
    public String desencriptarCuentaBancariaFront(String nCuentaCifrado) throws Exception {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            // Desencriptamos la Cuenta cifrada con el algoritmo utilizado en front
            CryptographyUtils crypto = new CryptographyUtils();
            String desencriptadaFront = crypto.decrypt(CryptographyUtils.SALT, CryptographyUtils.IV, CryptographyUtils.PASSWORD, CryptographyUtils.ITERATION_COUNT_FRONT, CryptographyUtils.KEY_SIZE_FRONT, nCuentaCifrado);

            log.info(LOG_INFO + LogConstants.LOG_INFO_ENCRYPT_CUENTABAN_FRONT,
                    userLoggedIn,
                    RequestMethod.POST);

            return desencriptadaFront;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE + LogConstants.LOG_ERROR_CREATE_CLAVE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG + LogConstants.LOG_ERROR_CREATE_CLAVE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Validamos el número de cuenta bancaria
     *
     * @param nCuenta Número de cuenta a validar
     */
    public void validarCuentaBancaria(String nCuenta) throws IntranetException {
        log.info(LogConstants.LOG_VALID_CUENTABAN, SecurityUtils.getCurrentUserLogin());
        try {
            nCuenta = desencriptarCuentaBancariaFront(nCuenta);
        } catch (Exception e) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_CIPHER);
        }
        if (nCuenta == null) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_NULL);
        }
        if (!isIbanValid(nCuenta)) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_GENERAL);
        }
        if (nCuenta.equals("")) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_EMPTY);
        }
        if (nCuenta.length() != 24) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_GENERAL);
        }
        String countryCode = nCuenta.substring(0, 2);
        if (!countryCode.equals("ES")) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_GENERAL);
        }
        String controlDigit = nCuenta.substring(2, 4);
        if (controlDigit.trim().length() != 2) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_GENERAL);
        }
        String bankCode = nCuenta.substring(4, 8);
        if (bankCode.trim().length() != 4) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_GENERAL);
        }
        String bankOfficeCode = nCuenta.substring(8, 12);
        if (bankOfficeCode.trim().length() != 4) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_GENERAL);
        }
        String bankControlDigit = nCuenta.substring(12, 14);
        if (bankControlDigit.trim().length() != 2) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_GENERAL);
        }
        String bankAccountNumber = nCuenta.substring(14, 24);
        if (bankAccountNumber.trim().length() != 10) {
            throw new IntranetException(ErroresEnum.ERROR_BANK_ACCOUNT_VALIDATION_GENERAL);
        }
    }

    /**
     * Método para validar que el contenido del iban es correcto
     *
     * @param iban - iban a validar
     * @return boolean que indica si es valido o no
     */
    private boolean isIbanValid(String iban) {
        int accountSize = 24;
        long ibanMax = 999999999;
        long ibanModule = 97;
        String trimmed = iban.trim();
        if (trimmed.length() != accountSize) {
            return false;
        }
        String reformat = trimmed.substring(4) + trimmed.substring(0, 4);
        long total = 0;
        for (int i = 0; i < reformat.length(); i++) {

            int charValue = Character.getNumericValue(reformat.charAt(i));

            if (charValue < 0 || charValue > 35) {
                return false;
            }

            total = (charValue > 9 ? total * 100 : total * 10) + charValue;

            if (total > ibanMax) {
                total = (total % ibanModule);
            }
        }
        return (total % ibanModule) == 1;
    }


}
