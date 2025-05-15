package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.rentabilidad.EjecucionesRentApiService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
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
    public List<RtEjecucionesRent>getAllEjecuciones(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return this.ejecucionesRentApiService.getAllEjecuciones();
    }

    //Todas las ejecuciones con opción de paginado
    @GetMapping(ApiConstants.EJECUCIONES_API_ALL_PAGE)
    public List<RtEjecucionesRent>getAllEjecucionesPage(Pageable pageable, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        Page<RtEjecucionesRent> ejecuciones = this.ejecucionesRentApiService.getAllEjecucionesPageable(pageable);
        return this.ejecucionesRentApiService.getAllEjecuciones();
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
    public List<RtEjecucionesRent> getEjecucionByIdProyecto(@RequestParam Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByIdProyecto(idProyecto);
    }

    //La ejecucion con el id de tipo rentabilidad
    @GetMapping(ApiConstants.EJECUCIONES_API_IDRENTABILIDAD)
    public List<RtEjecucionesRent> getEjecucionByIdRentabilidad(@RequestParam Integer idRentabilidad, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByIdRentabilidad(idRentabilidad);
    }

    //La ejecucion con el id cia alta
    @GetMapping(ApiConstants.EJECUCIONES_API_IDCIAALTA)
    public List<RtEjecucionesRent> getEjecucionByIdCiaAlta(@RequestParam Integer idCiaAlta, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByIdCiaAlta(idCiaAlta);
    }

    //La ejecucion con el id cia modi
    @GetMapping(ApiConstants.EJECUCIONES_API_IDCIAMODI)
    public List<RtEjecucionesRent> getEjecucionByIdCiaModi(@RequestParam Integer idCiaModi, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByIdCiaModi(idCiaModi);
    }

    //La ejecucion con la fecha de alta
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAALTA)
    public List<RtEjecucionesRent> getEjecucionByFechaAlta(@RequestParam Integer anio, @RequestParam Integer mes, @RequestParam Integer dia, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaAlta(anio, mes, dia);
    }

    //La ejecucion con la fecha de modi
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAMODI)
    public List<RtEjecucionesRent> getEjecucionByFechaModi(@RequestParam Integer anio, @RequestParam Integer mes, @RequestParam Integer dia, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaModi(anio, mes, dia);
    }

    //La ejecucion con la fecha de alta
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAALTA_POSTERIOR)
    public List<RtEjecucionesRent> getEjecucionByFechaAltaPosterior(@RequestParam Integer anio, @RequestParam Integer mes, @RequestParam Integer dia, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaAltaPosterior(anio, mes, dia);
    }

    //La ejecucion con la fecha de modi
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAMODI_POSTERIOR)
    public List<RtEjecucionesRent> getEjecucionByFechaModiPosterior(@RequestParam Integer anio, @RequestParam Integer mes, @RequestParam Integer dia, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaModiPosterior(anio, mes, dia);
    }

    //La ejecucion con la fecha de alta
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAALTA_PREVIA)
    public List<RtEjecucionesRent> getEjecucionByFechaAltaPrevia(@RequestParam Integer anio, @RequestParam Integer mes, @RequestParam Integer dia, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaAltaPrevia(anio, mes, dia);
    }

    //La ejecucion con la fecha de modi
    @GetMapping(ApiConstants.EJECUCIONES_API_FECHAMODI_PREVIA)
    public List<RtEjecucionesRent> getEjecucionByFechaModiPrevia(@RequestParam Integer anio, @RequestParam Integer mes, @RequestParam Integer dia, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.ejecucionesRentApiService.getEjecucionByFechaModiPrevia(anio, mes, dia);
    }
}
