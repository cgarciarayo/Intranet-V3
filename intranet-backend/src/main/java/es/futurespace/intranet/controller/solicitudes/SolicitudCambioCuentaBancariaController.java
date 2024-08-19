package es.futurespace.intranet.controller.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.CuentaBancariaService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;


/**
 * Controller que recibe las peticiones de solicitud de cambio de cuenta bancaria
 */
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

    /**
     * GET /api/Solicitudes/SolicitudCambioCuentaBancaria/mostrarCuentaBancariaEmpleado
     * Metodo para mostrar la cuenta bancaria almacenada en base de datos de un empleado en el panel
     * de solicitud de cambio de cuenta bancaria
     */
    @GetMapping(value =ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAEMPLEADO_PATH)
    public String showCuentaBancaria(@RequestParam(required = false) Integer idCiaEmpleado) throws IntranetException {

        EmEmpleados empleadoLogeado = empleadosService.obtenerEmpleadoAutenticado();

        try {
            log.info(LogConstants.LOG_GET_CUENTABANCARIA, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET,idCiaEmpleado);

            String encriptadaBBDD;
            String encriptadaFront;

            if (idCiaEmpleado != null) {
                EmEmpleados empleadoConsultado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
                encriptadaBBDD = empleadoConsultado.getCuentaBancaria();
            } else {
                encriptadaBBDD = empleadoLogeado.getCuentaBancaria();
            }

            if (encriptadaBBDD == null || encriptadaBBDD.isEmpty()) {
                encriptadaFront = ""; // Si no tiene cuenta almacenada en bbdd lo enviamos vacio (esto hace que no se muestre)
            } else {
                String cuentaDesencriptadaBBDD = cuentaBancariaService.desencriptarCuentaBancariaBBDD(encriptadaBBDD);
                encriptadaFront = cuentaBancariaService.encriptarCuentaBancariaFront(cuentaDesencriptadaBBDD);
            }

            return encriptadaFront;
        } catch (IntranetException e) {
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

    /**
     * POST /api/Solicitudes/SolicitudCambioCuentaBancariaService/actualizarCuentaBancariaEmpleado
     * Metodo para actualizar el número de cuenta bancaria de un empleado (Solicitud de cambio de cuenta bancaria)
     *
     * @param nCuenta Que el usuario quiere utilizar como nuevo número de cuenta.
     *                El número de cuenta debe estar cifrado con el algoritmo de cifrado utilizado en front
     *                y que corresponde con el algoritmo de la clase java CryptographyUtils
     */
    @PostMapping(value = ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH)
    @Transactional
    public ResponseEntity<String> updateCuentaBancaria(@RequestBody String nCuenta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_UPDATE_CUENTABANCARIA, userLoggedIn, RequestMethod.POST);
            cuentaBancariaService.updateCuentaBancaria(nCuenta);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }
}