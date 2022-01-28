package es.futurespace.intranet.controller.ia;


import es.futurespace.intranet.dto.ia.ImputacionesHorasDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.ia.IaImputacionesHorasService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Date;
import java.text.ParseException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class IaImputacionesHorasController {

    private static final Logger log = LogManager.getLogger(IaImputacionesHorasController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";
    private static final String ENTITY_NAME_IMPUTACIONES = "IA_IMPUTACIONES_HORAS";

    @Autowired
    private IaImputacionesHorasService IaImputacionesHorasService;

    @GetMapping(value = "/ia/informes/empleado",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<IaImputacionesHoras>> getAll(@RequestParam Integer idCiaEmpleado,
                          @RequestParam Date fechaInicio,
                          @RequestParam Date fechaFin,
                          @RequestParam (required = false) List<Integer> idProyecto,
                          @RequestParam (required = false) List<Integer> idUnidadEjecucion) throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            List<IaImputacionesHoras> ias = IaImputacionesHorasService.searchIasEmployee(idCiaEmpleado,fechaInicio,fechaFin,idProyecto,idUnidadEjecucion);
            return new ResponseEntity<>(ias,httpStatus);

        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);

        }finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /** prueba DTO **/
    /**
    @GetMapping(value = "/ia/informes/dto",produces = MediaType.APPLICATION_JSON_VALUE)
    List<ImputacionesHorasDTO> getIAdto(@RequestParam Integer idCiaEmpleado,
                                         @RequestParam Date fechaInicio,
                                         @RequestParam Date fechaFin,
                                         @RequestParam (required = false) List<Integer> idProyecto,
                                         @RequestParam (required = false) List<Integer> idUnidadEjecucion) throws ParseException {

        List<ImputacionesHorasDTO> iasDTO = IaImputacionesHorasService.searchIAs(idCiaEmpleado,fechaInicio,fechaFin,idProyecto,idUnidadEjecucion);

        return iasDTO;

    }
**/
}
