package es.futurespace.intranet.controller.mantenimiento;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.dto.mantenimiento.PLEquipoDeTrabajoDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.VistaPLEquipoDeTrabajoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class VistaPLEquipoDeTrabajoController {
    private final VistaPLEquipoDeTrabajoService vistaPLEquipoDeTrabajoService;

    public VistaPLEquipoDeTrabajoController(VistaPLEquipoDeTrabajoService vistaPLEquipoDeTrabajoService) {
        this.vistaPLEquipoDeTrabajoService = vistaPLEquipoDeTrabajoService;
    }

    /**
     * GET /api/plEmpleadosEquipo/getAllPlEquiposDeTrabajoEmpleado
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return ResponseEntity con status 200 (OK) y body con la lista de equipos de trabajo
     *         ResponseEntity con status 400 (Bad Request)
     *         ResponseEntity con status 500 (Internal Server Error)
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.VISTAPLEQUIPOSDETRABAJOCONTROLLER_OBTENERPLEQUIPOSDETRABAJOEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PLEquipoDeTrabajoDTO>> getAllPLEquiposDeTrabajoEmpleado(@RequestParam Integer idCiaEmpleado, @RequestParam(required = false) java.sql.Date fechaInicio, @RequestParam(required = false) java.sql.Date fechaFin) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            return new ResponseEntity<>(vistaPLEquipoDeTrabajoService.getAllPLEquiposDeTrabajoEmpleado(idCiaEmpleado,fechaInicio,fechaFin), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * POST /api/plEmpleadosEquipo/exportarEquipo
     * Método POST que recibe la información del equipo de trabajo para exportarlo a un archivo Excel.
     * @param equipoTrabajoJson
     * @param response
     * @return Objeto ModelAndView
     * @throws IntranetException
     */
    @PostMapping(value = ApiConstants.VISTAPLEQUIPOSDETRABAJOCONTROLLER_EXPORTARPLEQUIPOSDETRABAJOEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getPLEquipoTrabajoExcel(@RequestBody List<Object> equipoTrabajoJson, HttpServletResponse response) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        List<PLEquipoDeTrabajoDTO> equipoTrabajo = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        for (Object empleadoEquipoTrabajo: equipoTrabajoJson)
        {
            equipoTrabajo.add(mapper.convertValue(empleadoEquipoTrabajo, PLEquipoDeTrabajoDTO.class));
        }

        try {
            ModelAndView modelAndView = vistaPLEquipoDeTrabajoService.getPLEquipoTrabajoExcel(equipoTrabajo, response);
            modelAndView.setStatus(HttpStatus.OK);

            return modelAndView;

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
