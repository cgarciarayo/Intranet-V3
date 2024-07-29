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
    public Map<String, String> showCuentaBancaria(@RequestParam(required = false) Integer idCiaEmpleado) throws IntranetException {
        EmEmpleados empleadoLogeado = empleadosService.obtenerEmpleadoAutenticado();

        try {
            log.info(LogConstants.LOG_GET_CUENTABANCARIA, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET, idCiaEmpleado);

            String encriptadaBBDD;
            String saltBase64;
            String ivBase64;

            if (idCiaEmpleado != null) {
                EmEmpleados empleadoConsultado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
                encriptadaBBDD = empleadoConsultado.getCuentaBancaria();
                saltBase64 = empleadoConsultado.getSalt();
                ivBase64 = empleadoConsultado.getIv();
            } else {
                encriptadaBBDD = empleadoLogeado.getCuentaBancaria();
                saltBase64 = empleadoLogeado.getSalt();
                ivBase64 = empleadoLogeado.getIv();
            }

            log.info("Mostrar del número de la cuenta: {} salt: {} iv: {}", encriptadaBBDD, saltBase64, ivBase64);

            if (encriptadaBBDD == null || encriptadaBBDD.isEmpty()) {
                return Map.of("encrypted", "", "salt", "", "iv", "");
            } else {
                String cuentaDesencriptadaBBDD = cuentaBancariaService.desencriptarCuentaBancariaBBDD(encriptadaBBDD, saltBase64, ivBase64);
                return cuentaBancariaService.encriptarCuentaBancariaFront(cuentaDesencriptadaBBDD);
            }
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PostMapping(value = ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH)
    @Transactional
    public ResponseEntity<String> updateCuentaBancaria(@RequestBody Map<String, String> request) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String nCuentaEncriptadaFront = request.get("encrypted");
        String saltBase64 = request.get("salt");
        String ivBase64 = request.get("iv");

        try {
            log.info("Actualizar cuenta bancaria: {} salt: {} iv:{}", nCuentaEncriptadaFront, saltBase64, ivBase64);
            cuentaBancariaService.updateCuentaBancaria(nCuentaEncriptadaFront, saltBase64, ivBase64);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.ERROR_EMPLOY_UPDATE_BANK_ACCOUNT_ENCRYPT);
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }
}