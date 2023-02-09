package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.UbicacionesService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class UbicacionesController {

    private final UbicacionesService ubicacionesService;

    @Autowired
    public UbicacionesController(UbicacionesService ubicacionesService) {
        this.ubicacionesService = ubicacionesService;
    }

    /**
     * GET  /clientes/ubicaciones: Devuelve DTO con listas de paises y provincias.
     *
     * @return - ResponseEntity con status 201 (Created) y body con DTO de paises y provincias,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el DTO
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.UBICACIONESCONTROLLER_OBTENERUBICACIONES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UbicacionesDTO> getUbicaciones() throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLogin);

        try {
            log.info(LogConstants.LOG_GET_ALLUBICACIONES, userLogin, RequestMethod.GET);

            UbicacionesDTO ubicaciones = ubicacionesService.getUbicaciones();

            return ResponseEntity.ok().headers(HeaderUtil.createAlert(UbicacionesDTO.class.getName())).body(ubicaciones);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }
}
