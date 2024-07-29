package es.futurespace.intranet.service.mantenimiento;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.CryptographyUtils;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class CuentaBancariaServiceImpl implements CuentaBancariaService {

    private final AuthenticationFacade principal;
    private final EmpleadosRepository empleadosRepository;
    private final EmailService emailService;

    public CuentaBancariaServiceImpl(AuthenticationFacade principal, EmailService emailService, EmpleadosRepository empleadosRepository) {
        this.principal = principal;
        this.emailService = emailService;
        this.empleadosRepository = empleadosRepository;
    }

    @Override
    public void updateCuentaBancaria(String encryptedAccount) throws IntranetException {
        EmEmpleados empleadoLogeado = empleadosRepository.findByIdCiaEmpleado(principal.getLoggedIdCia())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        empleadoLogeado.setCuentaBancaria(encryptedAccount);
        empleadosRepository.save(empleadoLogeado);
    }

    @Override
    public Map<String, String> encriptarCuentaBancaria(String nCuenta) throws IntranetException {
        try {
            return CryptographyUtils.encrypt(nCuenta);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public String desencriptarCuentaBancaria(String encryptedAccountData) throws IntranetException {
        try {
            Map<String, String> accountData = parseEncryptedAccountData(encryptedAccountData);
            return CryptographyUtils.decrypt(accountData.get("encryptedAccount"), accountData.get("salt"), accountData.get("iv"));
        } catch (Exception e) {
            throw new IntranetException(ErroresEnum.ERROR_DECRYPTING_ACCOUNT, e);
        }
    }

    private Map<String, String> parseEncryptedAccountData(String encryptedData) {
        return new Gson().fromJson(encryptedData, new TypeToken<HashMap<String, String>>(){}.getType());
    }
}
