package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.ia.IaImputacionesProyectosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class IaImputacionesProyectosController {
    private final IaImputacionesProyectosService imputacionesProyectosService;

    @Autowired
    public IaImputacionesProyectosController(IaImputacionesProyectosService imputacionesProyectosService) {
        this.imputacionesProyectosService = imputacionesProyectosService;
    }

    /**
     * Comprueba si existen imputaciones asociadas a un proyecto padre específico.
     * Utiliza el ID del proyecto padre como parámetro para realizar la consulta.
     * Si se encuentran imputaciones asociadas, retorna verdadero; de lo contrario, falso.
     * Este método es útil para validar antes de realizar operaciones que dependan de la
     * presencia o ausencia de imputaciones en proyectos padres.
     *
     * @param idProyectoPadre El ID del proyecto padre para verificar las imputaciones asociadas.
     * @return ResponseEntity con valor booleano: true si existen imputaciones, false si no.
     * @throws IntranetException en caso de cualquier error durante la ejecución.
     */
    /* IMPUTACIONESPROYECTOSCONTROLLER_PATH */
    @GetMapping(value = "/imputacionesProyectos/existen/{idProyectoPadre}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> existImputacionesByProyectoPadre(@PathVariable Integer idProyectoPadre) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        boolean exists = imputacionesProyectosService.existsByProyectoPadre(idProyectoPadre);
        return ResponseEntity.ok(exists);
    }
}