package es.futurespace.intranet.controller.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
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

    private final CuentaBancariaService cuentaBancariaService;
    private final EmpleadosService empleadosService;

    public SolicitudCambioCuentaBancariaController(CuentaBancariaService cuentaBancariaService,
                                                   EmpleadosService empleadosService) {
        this.cuentaBancariaService = cuentaBancariaService;
        this.empleadosService = empleadosService;
    }

    @GetMapping(value = ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAEMPLEADO_PATH)
    public String getCuentaBancaria() throws IntranetException {
        EmEmpleados empleadoLogeado = empleadosService.obtenerEmpleadoAutenticado();
        try {
            return empleadoLogeado.getCuentaBancaria();
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAFROMEMPLEADO_PATH)
    public String getCuentaBancariaFromEmpleado(@RequestParam Integer idEmpleado) throws IntranetException {
        EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idEmpleado);
        try {
            return empleado.getCuentaBancaria();
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PostMapping(value = ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH)
    @Transactional
    public ResponseEntity<String> updateCuentaBancaria(@RequestBody Map<String, String> requestEncrypted) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String encryptedAccountData = requestEncrypted.get("encryptedAccount");

        try {
            log.info("Actualizar cuenta bancaria con datos cifrados");
            cuentaBancariaService.updateCuentaBancaria(encryptedAccountData);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_ENCRYPT);
        }
    }
}