package es.futurespace.intranet.controller.mantenimiento;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.dto.mantenimiento.EquipoDeTrabajoEmpleadoDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.VistaEquipoDeTrabajoService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import org.springframework.web.servlet.ModelAndView;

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

   @GetMapping (value = ApiConstants.VISTAEQUIPOSDETRABAJOCONTROLLER_OBTENEREQUIPOSDETRABAJOEMPLEADO_PATH,
    produces = MediaType.APPLICATION_JSON_VALUE)
   public ResponseEntity<List<EquipoDeTrabajoEmpleadoDTO>> getAllEquiposDeTrabajoEmpleado(@RequestParam Integer idCiaEmpleado, @RequestParam(required = false) java.sql.Date fechaInicio, @RequestParam(required = false) java.sql.Date fechaFin) throws IntranetException {
       String userLoggedIn = SecurityUtils.getCurrentUserLogin();

       try {
           //log.info(LogConstants.LOG_CHECK_LAST_PAUSE, userLoggedIn, RequestMethod.GET);

           return new ResponseEntity<>(vistaEquiposDeTrabajoService.getAllEquiposDeTrabajoEmpleado(idCiaEmpleado,fechaInicio,fechaFin), HttpStatus.OK);
       } catch (IntranetException e) {
           log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
           throw e;
       }
   }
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
}
