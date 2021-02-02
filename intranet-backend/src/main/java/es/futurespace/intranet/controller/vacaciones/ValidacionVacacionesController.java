package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.cache.onstartup.TipoActividadOnStartupCache;
import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.ia.ImputacionHoras;
import es.futurespace.intranet.entity.ia.PeriodoImputacion;
import es.futurespace.intranet.entity.ia.ProyectoImputadoPK;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.entity.vacaciones.EmVacacionesAdmin;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.vacaciones.ValidacionVacacionesService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.definitions.MailConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api")
public class ValidacionVacacionesController {

    private static final Logger log = LogManager.getLogger(ValidacionVacacionesController.class);
    private static final String ENTITY_NAME = "EmPeticionesVacaciones";
    private static final String URI_BASE = "/api/validacionVacaciones/";

    @Autowired
    private ValidacionVacacionesService validacionVacacionesService;

    @GetMapping(value = "/vacaciones/validacion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmPeticionesVacaciones>> getHollidaysToValidate() {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - HollidaysToValidate", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            //findIdsCiaEmpleadoManagerByIdCiaManager
            List<Integer> idsCiaManagers = new ArrayList<>();
            idsCiaManagers.add(SecurityUtils.getCurrentUserUidCia());
/*
            List<Integer> empleados = validacionVacacionesService.getHollidaysToValidate(idsCiaManagers);

            List<EmPeticionesVacaciones> result = validacionVacacionesService.getHollidaysToValidate(empleados);
*/

            List<EmPeticionesVacaciones> result = new ArrayList<>();
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
                    .body(result);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    @PutMapping(value = "/vacaciones/aceptar/{idSolicitudVacaciones}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmPeticionesVacaciones> setHollidaysToAcept(@PathVariable Integer idPeticionesVacaciones) {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - HollidaysToValidate", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            Integer idEstadoVacaciones = 18;
            String descripcion = "";
            EmPeticionesVacaciones peticionesVacacionesAceptadas = new EmPeticionesVacaciones();
                    validacionVacacionesService.setHollidaysToAcept(idEstadoVacaciones, descripcion, SecurityUtils.getCurrentUserUidCia(), idPeticionesVacaciones);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME,
                            peticionesVacacionesAceptadas.getIdEstadoVacaciones().toString()))
                    .body(peticionesVacacionesAceptadas);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

}
