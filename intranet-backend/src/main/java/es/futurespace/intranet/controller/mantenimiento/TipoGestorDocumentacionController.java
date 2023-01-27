package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TipoGestorDocumentacionService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;

@RestController
@RequestMapping(ApiConstants.API_PATH)
public class TipoGestorDocumentacionController {
    private static final Logger log = LogManager.getLogger(TipoGestorDocumentacionController.class);

    private final TipoGestorDocumentacionService tipoGestorDocumentacionService;

    @Autowired
    public TipoGestorDocumentacionController(TipoGestorDocumentacionService tipoGestorDocumentacionService) {
        this.tipoGestorDocumentacionService = tipoGestorDocumentacionService;
    }

    /**
     * GET  /tipoGestorDocumentacion : Devuelve todos los tipos de gestores de documentacion.
     *
     * @return - ResponseEntity con status 200 (OK) y body con una lista de tipos de gestores de documentacion,
     * - ResponseEntity con status 400 (Bad Request) si tipoGestorDocumentacion no es valido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @GetMapping(value = ApiConstants.TIPOGESTORDOCUMENTACIONCONTROLLER_OBTENERTIPOGESTORDOCUMENTACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposGestorDocumentacion>> getAllTiposGestorDocumentacion() throws IntranetException {
        try {
            log.info(LogConstants.LOG_GET_ALLTIPOGESTORDOCUMENTACION, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            checkCurrentUserIsLogged(userLogin);
            List<CtTiposGestorDocumentacion> tiposGestorDocumentacionList = tipoGestorDocumentacionService.getAllTipoGestorDocumentacion();
            return ResponseEntity.ok().headers(HeaderUtil.createAlert(Constants.TIPOGESTORDOCUMENTACION_ENTITY_NAME)).body(tiposGestorDocumentacionList);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtTiposGestorDocumentacion.class);
        } finally {
            log.info(FINALLY_RESPONSE, SecurityUtils.getCurrentUserLogin(), HttpStatus.OK);
        }
    }


    private void checkCurrentUserIsLogged(String userLoggedIn) throws IntranetException {
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }
}