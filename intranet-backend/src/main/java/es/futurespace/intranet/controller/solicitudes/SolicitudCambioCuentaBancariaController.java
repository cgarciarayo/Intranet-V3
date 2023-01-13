package es.futurespace.intranet.controller.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.CuentaBancariaService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;


/**
 * Controller que recibe las peticiones de solicitud de cambio de cuenta bancaria
 */
@RestController
@RequestMapping(ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_PATH)
public class SolicitudCambioCuentaBancariaController {

    private static final Logger log = FsLogManager.getLogger(SolicitudCambioCuentaBancariaController.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    private final CuentaBancariaService cuentaBancariaService;

    private final EmpleadosService empleadosService;

    @Autowired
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
    @RequestMapping(value =ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_MOSTRARCUENTAEMPLEADO_PATH,
            method = RequestMethod.GET)
    public String showCuentaBancaria(@RequestParam(required = false) Integer idCiaEmpleado) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String encriptadaBBDD;
        String encriptadaFront;

        checkCurrentUserIsLogged(empleadoLogeado);
        log.info(LogConstants.LOG_GET_CUENTABANCARIA,
                SecurityUtils.getCurrentUserLogin(),
                RequestMethod.GET);
        try {
            if (idCiaEmpleado != null) {
                EmEmpleados empleadoConsultado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
                encriptadaBBDD = empleadoConsultado.getCuentaBancaria();
            } else {
                encriptadaBBDD = empleadoLogeado.getCuentaBancaria();
            }
            if (encriptadaBBDD == null || encriptadaBBDD.equals("")) {
                encriptadaFront = ""; // Si no tiene cuenta almacenada en bbdd lo enviamos vacio (esto hace que no se muestre)
            } else {
                String cuentaDesencriptadaBBDD = cuentaBancariaService.desencriptarCuentaBancariaBBDD(encriptadaBBDD);
                encriptadaFront = cuentaBancariaService.encriptarCuentaBancariaFront(cuentaDesencriptadaBBDD);
            }
            return encriptadaFront;

        } catch (Exception e) {
            throw new IntranetException(SolicitudCambioCuentaBancariaController.class, idCiaEmpleado);
        } finally {
            log.info(FINALLY_RESPONSE, SecurityUtils.getCurrentUserLogin(), httpStatus);
        }
    }

    /**
     * POST /api/Solicitudes/SolicitudCambioCuentaBancariaService/actualizarCuentaBancariaEmpleado
     * Metodo para actualizar el numero de cuenta bancaria de un empleado (Solicitud de cambio de cuenta bancaria)
     *
     * @param nCuenta que el usuario quiere utilizar como nuevo número de cuenta.
     *                El numero de cuenta debe estar cifrado con el algoritmo de cifrado utilizado en front
     *                y que corresponde con el algoritmo de la clase java CryptographyUtils
     * @return
     */
    @RequestMapping(value = ApiConstants.SOLICITUDCAMBIOCUENTABANCARIACONTROLLER_ACTUALIZARCUENTAEMPLEADO_PATH,
            method = RequestMethod.POST)
    @Transactional
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')")
    public ResponseEntity<?> updateCuentaBancaria(@RequestBody String nCuenta) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        checkCurrentUserIsLogged(userLoggedIn);

        log.info(LogConstants.LOG_UPDATE_CUENTABANCARIA, SecurityUtils.getCurrentUserLogin(), RequestMethod.POST);

        try {
            // llamamos al servicio de actualizacion de cuenta bancaria
            cuentaBancariaService.updateCuentaBancaria(nCuenta);
        } catch (IntranetException e) {

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            throw new IntranetException(SolicitudCambioCuentaBancariaController.class, nCuenta);
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    private void checkCurrentUserIsLogged(EmEmpleados empleados) throws IntranetException {
        if (empleados == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }

    private void checkCurrentUserIsLogged(String userLoggedIn) throws IntranetException {
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }

}
