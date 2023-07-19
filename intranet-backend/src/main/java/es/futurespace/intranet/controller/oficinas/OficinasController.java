package es.futurespace.intranet.controller.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.oficinas.OficinasService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
public class OficinasController {

    private final OficinasService oficinasService;

    @Autowired
    public OficinasController(OficinasService oficinasService) {
        this.oficinasService = oficinasService;
    }

    @GetMapping(value = ApiConstants.OFICINASCONTROLLER_OBTENERTODAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtOficinas>> getAllOffices(String vistaOrigen)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_GETALL_OFICINAS, userLoggedIn, RequestMethod.GET, vistaOrigen);
            List<CtOficinas> oficinas = oficinasService.getAllOffices(vistaOrigen);
            return new ResponseEntity<>(oficinas, HttpStatus.OK);
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
