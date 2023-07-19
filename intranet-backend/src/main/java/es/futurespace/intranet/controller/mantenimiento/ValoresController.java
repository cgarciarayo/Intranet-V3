package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.ValoresService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller para gestionar los Valores
 */
@Controller
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class ValoresController {

    private final ValoresService valoresService;

    @Autowired
    public ValoresController(ValoresService valoresService) {
        this.valoresService = valoresService;
    }

    /**
     * POST /valores
     * Método que crea un nuevo valor
     *
     * @param valores Parámetro con toda la información necesaria para crear el valor
     * @return guarda un valor en base de datos
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.VALORESCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtValores> createValores(@RequestBody CtValores valores) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_CREATE_VALORES,userLoggedIn,RequestMethod.POST,valores.getClave());
            return ResponseEntity.ok(valoresService.createValores(valores));
        }catch (IntranetException e){
            log.error(e.getMessage());
            throw e;
        }
    }

    /**
     * GET  /compromiso : Devuelve todos los estados
     * Metodo que devuelve los valores activos o totales en funcion del parametro de entrada
     *
     * @param filtroActivo Boolean indicativo de si se filtra por compromisos activos (true) o todos (false)
     * @return una lista con todas los valores de la tabla CM_VALORES
     */
    @GetMapping(value = ApiConstants.VALORESCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtValores>> getAllValores(@RequestParam boolean filtroActivo) throws IntranetException {
        return ResponseEntity.ok(filtroActivo ? valoresService.getValoresFilteredActive() : valoresService.getAllValores());
    }

    /**
     * PUT  /valores
     * Metodo que actualiza el valor pasado por parametro
     *
     * @param valores el valor a actualizar
     * @return ResponseEntity con status 200 (OK) y body del valor actualizado
     * ResponseEntity con status 400 (Bad Request) si el valor no es valido
     * ResponseEntity con status 500 (Internal Server Error) si el valor no se pudo actualizar
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.VALORESCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtValores> updateValores(@RequestBody CtValores valores) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_UPDATE_VALORES,userLoggedIn,RequestMethod.PUT,valores.getIdValor());
            return ResponseEntity.ok(valoresService.updateValores(valores));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET  /valores/:id
     * Metodo que devuelve un valor a partir del id
     *
     * @param idValores id  del valor
     * @return ResponseEntity con status 200 (OK) y body con el valor
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.VALORESCONTROLLER_OBTENERVALORESID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtValores> getValores(@PathVariable Integer idValores) throws IntranetException {
        return ResponseEntity.ok(valoresService.findValoresByIdValores(idValores));
    }
}