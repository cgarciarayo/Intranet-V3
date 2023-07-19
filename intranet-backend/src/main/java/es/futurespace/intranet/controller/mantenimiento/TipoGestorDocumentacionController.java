package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TipoGestorDocumentacionService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class TipoGestorDocumentacionController {

    private final TipoGestorDocumentacionService tipoGestorDocumentacionService;

    @Autowired
    public TipoGestorDocumentacionController(TipoGestorDocumentacionService tipoGestorDocumentacionService) {
        this.tipoGestorDocumentacionService = tipoGestorDocumentacionService;
    }

    /**
     * GET /tipoGestorDocumentacion : Devuelve todos los tipos de gestores de documentación.
     *
     * @return - ResponseEntity con status 200 (OK) y body con una lista de tipos de gestores de documentación,
     * - ResponseEntity con status 400 (Bad Request) si tipoGestorDocumentacion no es válido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no está loggeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @GetMapping(value = ApiConstants.TIPOGESTORDOCUMENTACIONCONTROLLER_OBTENERTIPOGESTORDOCUMENTACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposGestorDocumentacion>> getAllTiposGestorDocumentacion() throws IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);
        try {
            log.info(LogConstants.LOG_GET_ALLTIPOGESTORDOCUMENTACION, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);
            List<CtTiposGestorDocumentacion> tiposGestorDocumentacionList = tipoGestorDocumentacionService.getAllTipoGestorDocumentacion();
            return ResponseEntity.ok().headers(HeaderUtil.createAlert(Constants.TIPOGESTORDOCUMENTACION_ENTITY_NAME))
                    .body(tiposGestorDocumentacionList);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogin, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}