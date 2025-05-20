package es.futurespace.intranet.controller.rentabilidad;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.dto.rentabilidad.RtEjecucionesRentApiDTO;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.rentabilidad.EjecucionesRentApiService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(ApiConstants.EJECUCIONES_API)
@CrossOrigin
@Log4j2
public class EjecucionesRentApiController {
    private final EjecucionesRentApiService ejecucionesRentApiService;

    public EjecucionesRentApiController(EjecucionesRentApiService ejecucionesRentApiService) {
        this.ejecucionesRentApiService = ejecucionesRentApiService;
    }

    //Todas las ejecuciones
    @GetMapping(ApiConstants.EJECUCIONES_API_ALL)
    public List<RtEjecucionesRentApiDTO>getAllEjecuciones(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return this.ejecucionesRentApiService.getAllEjecuciones();
    }

    //Todas las ejecuciones con opción de paginado
    @GetMapping(ApiConstants.EJECUCIONES_API_ALL_PAGE)
    public Page<RtEjecucionesRentApiDTO>getAllEjecucionesPage(Integer page, Integer size, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getAllEjecucionesPageable(page, size);
    }

    //La ejecucion con el id correspondiente
    @GetMapping(ApiConstants.EJECUCIONES_API_ID)
    public RtEjecucionesRent getEjecucionById(@RequestParam Integer idEjecucion, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionById(idEjecucion);
    }

    //La ejecucion con el id de proyecto
    @GetMapping(ApiConstants.EJECUCIONES_API_IDPROYECTO)
    public List<RtEjecucionesRentApiDTO> getEjecucionByIdProyecto(@RequestParam Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByIdProyecto(idProyecto);
    }

    //La ejecucion con el id de tipo rentabilidad
    @GetMapping(ApiConstants.EJECUCIONES_API_IDRENTABILIDAD)
    public Page<RtEjecucionesRentApiDTO> getEjecucionByIdRentabilidad(Integer page, Integer size, @RequestParam Integer idRentabilidad, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByIdRentabilidad(page, size, idRentabilidad);
    }

    //La ejecucion con el id cia alta
    @GetMapping(ApiConstants.EJECUCIONES_API_IDCIAALTA)
    public List<RtEjecucionesRentApiDTO> getEjecucionByIdCiaAlta(@RequestParam Integer idCiaAlta, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByIdCiaAlta(idCiaAlta);
    }

    //La ejecucion con el id cia modi
    @GetMapping(ApiConstants.EJECUCIONES_API_IDCIAMODI)
    public List<RtEjecucionesRentApiDTO> getEjecucionByIdCiaModi(@RequestParam Integer idCiaModi, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByIdCiaModi(idCiaModi);
    }

    //La ejecucion con la fecha de alta
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAALTA)
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaAlta(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaAlta(fecha);
    }

    //La ejecucion con la fecha de modi
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAMODI)
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaModi(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaModi(fecha);
    }

    //La ejecucion con la fecha de alta
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAALTA_POSTERIOR)
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPosterior(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaAltaPosterior(fecha);
    }

    //La ejecucion con la fecha de modi
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAMODI_POSTERIOR)
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPosterior(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaModiPosterior(fecha);
    }

    //La ejecucion con la fecha de alta
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAALTA_PREVIA)
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPrevia(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaAltaPrevia(fecha);
    }

    //La ejecucion con la fecha de modi
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAMODI_PREVIA)
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPrevia(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaModiPrevia(fecha);
    }

    //Escritura
    @PostMapping("/GuardarEjecucion")
    public ResponseEntity<String> publicarEjecucion(@RequestBody RtEjecucionesRent rtEjecucionesRent, @RequestParam Integer userLogged) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }


        return this.ejecucionesRentApiService.publicarEjecucion(rtEjecucionesRent, userLogged);
    }

    @PatchMapping(path = "/migracion/ofertas/{id}")
    public ResponseEntity<String> updateOferta(@RequestBody Map<String, Object> updates, @PathVariable Integer id) throws IntranetException, JsonMappingException {
        Integer userModi = SecurityUtils.getCurrentUserUidCia();
        RtEjecucionesRent rtEjecucionesRent = this.ejecucionesRentApiService.patch(updates, id, userModi);
        return new ResponseEntity<>("Modificación realizada", HttpStatus.OK);
    }

}
