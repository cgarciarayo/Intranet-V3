package es.futurespace.intranet.controller.ia;


import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.ia.IaImputacionesHorasService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.IMPUTACIONESHORASCONTROLLER_PATH)
public class IaImputacionesHorasController {

    private static final Logger log = LogManager.getLogger(IaImputacionesHorasController.class);

    private final IaImputacionesHorasService imputacionesHorasService;

    @Autowired
    public IaImputacionesHorasController(IaImputacionesHorasService imputacionesHorasService) {
        this.imputacionesHorasService = imputacionesHorasService;
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.USER + "')")
    @GetMapping(value = ApiConstants.IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<ImputacionesEmpleadoDTO>> getAll(@RequestParam Integer idCiaEmpleado,
                                                         @RequestParam Date fechaInicio,
                                                         @RequestParam Date fechaFin,
                                                         @RequestParam(required = false) List<Integer> idProyecto,
                                                         @RequestParam(required = false) List<Integer> idUnidadEjecucion) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        checkCurrentUserIsLogged(userLoggedIn);

        try {
            List<ImputacionesEmpleadoDTO> ias = imputacionesHorasService.searchIasEmployee(idCiaEmpleado, fechaInicio, fechaFin, idProyecto, idUnidadEjecucion);
            return new ResponseEntity<>(ias, httpStatus);

        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(ImputacionesEmpleadoDTO.class, idCiaEmpleado);
        } finally {
            log.info(LogConstants.LOG_FINALLY_RESPONSE_IAIMPUTACIONESHORAS, userLoggedIn, httpStatus);
        }
    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de las consultas de imputaciones por un empleado
     *
     * @param idCiaEmpleado     id del empleado logueado que quiere hacer la consulta
     * @param fechaInicio       fecha de inicio de la consulta
     * @param fechaFin          fecha de fin de la consulta
     * @param idProyecto        id del proyecto sobre el que quiere hacer la consulta
     * @param idUnidadEjecucion id de la unidad de ejecución sobre la que quiere hacer la consulta
     * @param response          El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_JEFE_PROYECTO') " +
            "OR hasRole('ROLE_MANAGER') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_VALIDADOR')")
    @PostMapping(value = ApiConstants.IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsEmpleadoExcel(@RequestParam Integer idCiaEmpleado,
                                                    @RequestParam Date fechaInicio,
                                                    @RequestParam Date fechaFin,
                                                    @RequestParam(required = false) List<Integer> idProyecto,
                                                    @RequestParam(required = false) List<Integer> idUnidadEjecucion,
                                                    HttpServletResponse response) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            return imputacionesHorasService.getIAConsultaEmpleadoExcel(idCiaEmpleado, fechaInicio, fechaFin, idProyecto, idUnidadEjecucion, response, userLogged);
        } catch (IntranetException e) {
            throw new IntranetException(ModelAndView.class);
        } finally {
            log.info(LogConstants.LOG_FINALLY_RESPONSE_IAIMPUTACIONESHORAS, userLogged, httpStatus);
        }
    }

    private void checkCurrentUserIsLogged(String userLoggedIn) throws IntranetException {
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }
}
