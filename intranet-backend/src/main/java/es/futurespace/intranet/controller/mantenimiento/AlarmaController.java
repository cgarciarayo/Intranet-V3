package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.alarma.AlarmaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class AlarmaController {

    private final AlarmaService alarmaService;

    /**
     * Constructor del controlador
     *
     * @param alarmaService alarmaService
     */
    public AlarmaController(AlarmaService alarmaService) {
        this.alarmaService = alarmaService;
    }

    /**
     * Método que acepta la petición REST de POST para crear una nueva alarma en la base de datos
     *
     * @param alAlarmas la alarma recibida de front
     * @return Un ResponseEntity con la alarma creada o el error correspondiente
     */
    @PostMapping(value = ApiConstants.ALARMACONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlAlarmas> createAlarm(@RequestBody AlAlarmas alAlarmas) throws IntranetException {
        return ResponseEntity.ok(alarmaService.createAlarma(alAlarmas));
    }

    /**
     * GET  /alarmas : Devuelve todas las alarmas <br>
     *
     * @param filterActive indica si se cogen todas las probabilidades o solo las activas
     * @return ResponseEntity con la lista de todas las probabilidades
     */
    @GetMapping(value = ApiConstants.ALARMACONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AlAlarmas>> getAllAlarmas(@RequestParam boolean filterActive) {
        return ResponseEntity.ok(alarmaService.getAllAlarmas(filterActive));
    }

    /**
     * PUT  /alarmas: Actualizar alarmas <br>
     * Devuelve OK si la actualizacion ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id de la alarma no existe en la BBDD
     *
     * @param alAlarmas alarma existente con datos nuevos
     * @return ResponseEntity con la alarma creado y/o la respuesta pertinente
     */
    @PutMapping(value = ApiConstants.ALARMACONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlAlarmas> updateAlarma(@RequestBody AlAlarmas alAlarmas) throws IntranetException {
        return ResponseEntity.ok().body(alarmaService.updateAlarma(alAlarmas));
    }

    /**
     * GET  /alarmas/:id :Devuelve una alarma dado su id <br>
     * Devuelve un OK con la alarma si este existe <br>
     * Devuelve un NOT_FOUND en caso de no encontrar una alarma con ese id <br>
     *
     * @param idAlarma id de la alarma a encontrar
     * @return ResponseEntity con la alarma y/o la respuesta pertinente
     */
    @GetMapping(value = ApiConstants.ALARMACONTROLLER_OBTENERALARMAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlAlarmas> getAlarma(@PathVariable Integer idAlarma) throws IntranetException {
        return ResponseEntity.ok(alarmaService.getAlarma(idAlarma));
    }

    /**
     * DELETE  /alarmas/:id : actualizar la fecha de baja <br>
     * Devuelve NOT_FOUND si la alarma que se intento dar de baja no existe <br>
     *
     * @param idAlarma id del probabilidad de ventas a dar de baja
     * @return ResponseEntity con la alarma dado de baja y/o la respuesta pertinente
     */
    @DeleteMapping(value = ApiConstants.ALARMACONTROLLER_BORRARALARMAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlAlarmas> deleteAlarma(@PathVariable Integer idAlarma) throws IntranetException {
        return ResponseEntity.ok(alarmaService.deleteAlarma(idAlarma));
    }

    @PutMapping(value = ApiConstants.ALARMACONTROLLER_ACTIVAR_ALARMAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlAlarmas> activarAlarma(@RequestBody AlAlarmas alAlarmas) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_ALARMA_ACTIVE, userLoggedIn, RequestMethod.PUT, alAlarmas.getIdAlarma());

            AlAlarmas retrievedAlarmas = alarmaService.activarAlarma(alAlarmas, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(AlAlarmas.class.getName(),
                    alAlarmas.getIdAlarma().toString())).body(retrievedAlarmas);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}