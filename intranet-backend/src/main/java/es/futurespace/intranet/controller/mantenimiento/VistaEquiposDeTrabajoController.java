package es.futurespace.intranet.controller.mantenimiento;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.dto.mantenimiento.EquipoDeTrabajoEmpleadoDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.VistaEquipoDeTrabajoService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class VistaEquiposDeTrabajoController {

    private final VistaEquipoDeTrabajoService vistaEquiposDeTrabajoService;

    public VistaEquiposDeTrabajoController(VistaEquipoDeTrabajoService vistaEquiposDeTrabajoService) {
        this.vistaEquiposDeTrabajoService = vistaEquiposDeTrabajoService;
    }

    /**
     * GET /api/empleadosEquipo/getAllEquiposDeTrabajoEmpleado
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado
     * @return ResponseEntity con status 200 (OK) y body con la lista de equipos de trabajo
     *         ResponseEntity con status 400 (Bad Request)
     *         ResponseEntity con status 500 (Internal Server Error)
     */
   @GetMapping (value = ApiConstants.VISTAEQUIPOSDETRABAJOCONTROLLER_OBTENEREQUIPOSDETRABAJOEMPLEADO_PATH,
    produces = MediaType.APPLICATION_JSON_VALUE)
   public ResponseEntity<List<EquipoDeTrabajoEmpleadoDTO>> getAllEquiposDeTrabajoEmpleado(@RequestParam Integer idCiaEmpleado, @RequestParam(required = false) java.sql.Date fechaInicio, @RequestParam(required = false) java.sql.Date fechaFin, @RequestParam Boolean filterActive) throws IntranetException {
       String userLoggedIn = SecurityUtils.getCurrentUserLogin();
       try {
           return new ResponseEntity<>(vistaEquiposDeTrabajoService.getAllEquiposDeTrabajoEmpleado(idCiaEmpleado,fechaInicio,fechaFin,filterActive), HttpStatus.OK);
       } catch (IntranetException e) {
           log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
           throw e;
       }
   }

    /**
     * POST /api/empleadosEquipo/exportarEquipo
     * Método POST que recibe la información del equipo de trabajo para exportarlo a un archivo Excel.
     * @return Objeto ModelAndView
     */
    @PostMapping(value = ApiConstants.VISTAEQUIPOSDETRABAJOCONTROLLER_EXPORTAREQUIPOSDETRABAJOEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getExportarEquipoTrabajoExcel(@RequestBody List<Object> equipoTrabajoJson, HttpServletResponse response) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        List<EquipoDeTrabajoEmpleadoDTO> equipoTrabajo = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        for (Object empleadoEquipoTrabajo: equipoTrabajoJson)
        {
            equipoTrabajo.add(mapper.convertValue(empleadoEquipoTrabajo, EquipoDeTrabajoEmpleadoDTO.class));
        }

        try {
            ModelAndView modelAndView = vistaEquiposDeTrabajoService.getEquipoTrabajoExcel(equipoTrabajo, response);
            modelAndView.setStatus(HttpStatus.OK);

            return modelAndView;

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(path = "/equiposTrabajo/byFechaAltaOrModi/{fecha}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrEquiposTrabajo>> getEquiposTrabajoByFecha(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        List<PrEquiposTrabajo> equipos = vistaEquiposDeTrabajoService.getEquiposTrabajoByFechaAltaOrModiActive(fecha);
        return new ResponseEntity<>(equipos, HttpStatus.OK);
    }


}
