package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.CryptographyUtils;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.HashMap;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;

@Service
@Log4j2
public class CuentaBancariaServiceImpl implements CuentaBancariaService {

    private final AuthenticationFacade principal;
    private final EmpleadosRepository empleadosRepository;
    private final EmailService emailService;
    private static final String SALT = "ca70e17a698096cfb42047926713dd62";
    private static final String IV = "a145525c53eafb0258999612b13d9d3e";

    public CuentaBancariaServiceImpl(AuthenticationFacade principal, EmailService emailService, EmpleadosRepository empleadosRepository) {
        this.principal = principal;
        this.emailService = emailService;
        this.empleadosRepository = empleadosRepository;
    }

    @Override
    public void updateCuentaBancaria(String nCuentaEncriptadaFront, String saltBase64, String ivBase64) throws IntranetException {
        EmEmpleados empleadoLogeado = empleadosRepository.findByIdCiaEmpleado(principal.getLoggedIdCia())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("Guardar los datos de banco.");
            empleadosRepository.updateCuenta(empleadoLogeado.getIdCiaEmpleado(), nCuentaEncriptadaFront, saltBase64, ivBase64);
            emailService.solicitudCambioCuentaBancaria(userLoggedIn, empleadoLogeado);
            log.info("Cuenta bancaria actualizada correctamente en la base de datos.");
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_ENCRYPT);
        }
    }

    @Override
    public String desencriptarCuentaBancaria(String nCuentaCifrado, String saltBase64, String ivBase64) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            String desencriptadaFront = CryptographyUtils.decrypt(nCuentaCifrado, saltBase64, ivBase64);

            log.info(LOG_INFO + LogConstants.LOG_INFO_ENCRYPT_CUENTABAN_FRONT,
                    userLoggedIn,
                    RequestMethod.POST, userLoggedIn);

            return desencriptadaFront;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE + LogConstants.LOG_ERROR_CREATE_CLAVE, userLoggedIn, RequestMethod.POST, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public String desencriptarCuentaBancariaBBDD(String datosEncriptados, String saltBase64, String ivBase64) throws IntranetException {
        return desencriptarCuentaBancaria(datosEncriptados, saltBase64, ivBase64);
    }

    @Override
    public String encriptarCuentaBancariaBBDD(String datos, String saltBase64, String ivBase64) throws IntranetException {
        return CryptographyUtils.encrypt(datos, saltBase64, ivBase64);
    }

    @Override
    public Map<String, String> encriptarCuentaBancariaFront(String nCuenta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            String salt = SALT;
            String iv = IV;
            String cuentaEncriptadaFront = CryptographyUtils.encrypt(nCuenta, salt, iv);

            log.info(LOG_INFO + LogConstants.LOG_INFO_CREATE_CLAVE,
                    userLoggedIn,
                    RequestMethod.POST, userLoggedIn);

            Map<String, String> result = new HashMap<>();
            result.put("encrypted", cuentaEncriptadaFront);
            result.put("salt", salt);
            result.put("iv", iv);

            return result;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE + LogConstants.LOG_ERROR_CREATE_CLAVE, userLoggedIn, RequestMethod.POST, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
