package es.futurespace.intranet.controller.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.CuentaBancariaService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping(ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH)
@Log4j2
public class SolicitudCambioCuentaBancariaController {

    private final AuthenticationFacade authenticationFacade;
    private final CuentaBancariaService cuentaBancariaService;
    private final EmpleadosService empleadosService;
    private final EmailService emailService;
    private final EmpleadosRepository empleadosRepository;

    public SolicitudCambioCuentaBancariaController(AuthenticationFacade authenticationFacade, CuentaBancariaService cuentaBancariaService, EmailService emailService ,
                                                   EmpleadosService empleadosService, EmpleadosRepository empleadosRepository) {
        this.authenticationFacade = authenticationFacade;
        this.empleadosRepository = empleadosRepository;
        this.cuentaBancariaService = cuentaBancariaService;
        this.empleadosService = empleadosService;
        this.emailService = emailService;
    }

    @GetMapping(value = ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAEMPLEADO_PATH)
    public String getCuentaBancaria() throws IntranetException {
        EmEmpleados empleadoLogeado = empleadosService.obtenerEmpleadoAutenticado();
        try {
            String encryptedAccountData = empleadoLogeado.getCuentaBancaria();
            log.info("Devolver el número de la cuenta cifrada: {}", encryptedAccountData);

            return encryptedAccountData;

        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PostMapping(value = ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH)
    @Transactional
    public ResponseEntity<String> updateCuentaBancaria(@RequestBody Map<String, String> requestEncrypted) throws IntranetException {
        EmEmpleados empleadoLogeado = empleadosRepository.findByIdCiaEmpleado(authenticationFacade.getLoggedIdCia())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String encryptedAccountData = requestEncrypted.get("encryptedAccount");

        try {
            cuentaBancariaService.updateCuentaBancaria(encryptedAccountData);
            // Mandamos el email a rrhh de actualizacion de cuenta bancaria
            emailService.solicitudCambioCuentaBancaria(userLoggedIn, empleadoLogeado);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_ENCRYPT);
        }
    }
}