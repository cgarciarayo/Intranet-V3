package es.futurespace.intranet.controller.ia;


import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.ia.IaImputacionesHorasService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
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
@RequestMapping(ApiConstants.IACONTROLLER_PATH)
@Log4j2
public class IaImputacionesHorasController {

    private final IaImputacionesHorasService imputacionesHorasService;

    @Autowired
    public IaImputacionesHorasController(IaImputacionesHorasService imputacionesHorasService) {
        this.imputacionesHorasService = imputacionesHorasService;
    }

    @GetMapping(value = ApiConstants.IMPUTACIONESHORASCONTROLLER_OBTENERIASEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<ImputacionesEmpleadoDTO>> getAll(@RequestParam Integer idCiaEmpleado,
                                                         @RequestParam Date fechaInicio,
                                                         @RequestParam Date fechaFin,
                                                         @RequestParam(required = false) List<Integer> idProyecto,
                                                         @RequestParam(required = false) List<Integer> idUnidadEjecucion) throws IntranetException {
        return new ResponseEntity<>(imputacionesHorasService.searchIasEmployee(idCiaEmpleado, fechaInicio, fechaFin, idProyecto, idUnidadEjecucion), HttpStatus.OK);
    }

    /**
     * Método que devuelve el ModelAndView del Excel de las consultas de imputaciones por un empleado
     *
     * @param idCiaEmpleado     id del empleado logueado que quiere hacer la consulta
     * @param fechaInicio       fecha de inicio de la consulta
     * @param fechaFin          fecha de fin de la consulta
     * @param idProyecto        id del proyecto sobre el que quiere hacer la consulta
     * @param idUnidadEjecucion id de la unidad de ejecución sobre la que quiere hacer la consulta
     * @param response          El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.RRHH_ADMIN + "','"
            + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "','"
            + AuthoritiesConstants.PROJECT_LEADER + "','"
            + AuthoritiesConstants.MANAGER + "','"
            + AuthoritiesConstants.DIRECTOR + "','"
            + AuthoritiesConstants.VALIDADOR + "')")
    @PostMapping(value = ApiConstants.IMPUTACIONESHORASCONTROLLER_EXPORTARIASEMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsEmpleadoExcel(@RequestParam Integer idCiaEmpleado,
                                                    @RequestParam Date fechaInicio,
                                                    @RequestParam Date fechaFin,
                                                    @RequestParam(required = false) List<Integer> idProyecto,
                                                    @RequestParam(required = false) List<Integer> idUnidadEjecucion,
                                                    HttpServletResponse response) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_GET_MWIA,userLogged,RequestMethod.POST,fechaInicio.toLocalDate(),fechaFin.toLocalDate()
                    ,idCiaEmpleado);
            return imputacionesHorasService.getIAConsultaEmpleadoExcel(idCiaEmpleado, fechaInicio, fechaFin, idProyecto, idUnidadEjecucion, response, userLogged);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = "/totalHorasImputadas/{idProyectoPadre}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Double> getTotalHorasImputadasByProyectoPadre(@PathVariable Integer idProyectoPadre) throws IntranetException {
        try {
            double totalHoras = imputacionesHorasService.getTotalHorasImputadasByProyectoPadre(idProyectoPadre);
            return ResponseEntity.ok(totalHoras);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(ErroresEnum.valueOf("Error al obtener el total de horas imputadas por proyecto padre"), e);
        }
    }
}
