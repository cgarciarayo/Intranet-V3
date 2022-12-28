package es.futurespace.intranet.controller.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.oficinas.OficinasService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
public class OficinasController {

    private static final Logger log = LogManager.getLogger(OficinasController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";

    @Autowired
    private OficinasService oficinasService;

    @GetMapping(value = ApiConstants.OFICINASCONTROLLER_OBTENERTODAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtOficinas>> getAllOffices(String vistaOrigen)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_GETALL_OFICINAS, userLoggedIn, RequestMethod.GET, vistaOrigen);

        try {
            List<CtOficinas> oficinas = oficinasService.getAllOffices(vistaOrigen);
            return new ResponseEntity<>(oficinas, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    @GetMapping(value = ApiConstants.OFICINASCONTROLLER_OBTENERID_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtOficinas> getOfficeById(@RequestParam Integer idOficina)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_GET_OFICINASBYID, userLoggedIn, RequestMethod.GET, idOficina);

        try {
            CtOficinas oficina = oficinasService.getOfficeById(idOficina);
            return new ResponseEntity<>(oficina, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }
}
