package es.futurespace.intranet.controller.proyectos;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.dto.proyectos.PrEquiposTrabajoApiDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoApiService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(ApiConstants.EQUIPOS_API)
@CrossOrigin
@Log4j2
public class EquipoTrabajoApiController {
    private final EquiposTrabajoApiService equiposTrabajoApiService;

    public EquipoTrabajoApiController(EquiposTrabajoApiService equiposTrabajoApiService) {
        this.equiposTrabajoApiService = equiposTrabajoApiService;
    }

    //Todas los equipos
    @GetMapping(ApiConstants.EQUIPOS_API_ALL)
    public Page<PrEquiposTrabajoApiDTO> findAll(Integer page, Integer size, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return this.equiposTrabajoApiService.findAll(page, size);
    }

    //El equipo con el id correspondiente
    @GetMapping(ApiConstants.EQUIPOS_API_ID)
    public PrEquiposTrabajo findByIdEquipo(@RequestParam Integer idEquipo, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByIdEquipoTrabajo(idEquipo);
    }

    //El equipo con el id correspondiente
    @GetMapping(ApiConstants.EQUIPOS_API_IDCIAEMPLEADO)
    public Page<PrEquiposTrabajoApiDTO> findByIdCiaEmpleado(Integer page, Integer size,@RequestParam Integer idCiaEmpleado, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByIdCiaEmpleado(idCiaEmpleado, page, size);
    }

    //El equipo con el id correspondiente
    @GetMapping(ApiConstants.EQUIPOS_API_IDPROYECTO)
    public Page<PrEquiposTrabajoApiDTO> findByIdProyecto(Integer page, Integer size,@RequestParam Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByIdProyecto(idProyecto, page, size);
    }

    //Los equipos con la fecha y el Id de alta
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAALTA_IDALTA)
    public Page<PrEquiposTrabajoApiDTO> findByIdFechaAlta(Integer page, Integer size, @RequestParam Integer idAlta, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaAltaAndIdAlta(fecha, idAlta, page, size);
    }

    //Los equipos con la fecha y el Id de modificacion
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAMODI_IDMODI)
    public Page<PrEquiposTrabajoApiDTO> findByIdFechaModi(Integer page, Integer size, @RequestParam Integer idModi, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaModiAndIdModi(fecha, idModi, page, size);
    }

    //Los equipos con la fecha de modificacion
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAMODI)
    public Page<PrEquiposTrabajoApiDTO> findByFechaModi(Integer page, Integer size, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaModi(fecha, page, size);
    }

    //Los equipos con la fecha de modificacion
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAALTA)
    public Page<PrEquiposTrabajoApiDTO> findByFechaAlta(Integer page, Integer size, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaAlta(fecha, page, size);
    }

    //Los equipos con la fecha de alta posterior
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAALTA_POSTERIOR)
    public Page<PrEquiposTrabajoApiDTO> findByFechaAltaPosterior(Integer page, Integer size, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaAltaPosterior(fecha, page, size);
    }

    //Los equipos con la fecha de alta previa
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAALTA_PREVIA)
    public Page<PrEquiposTrabajoApiDTO> findByFechaAltaPrevia(Integer page, Integer size, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaAltaPrevia(fecha, page, size);
    }

    //Los equipos con la fecha de modificacion posterior
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAMODI_POSTERIOR)
    public Page<PrEquiposTrabajoApiDTO> findByFechaModiPosterior(Integer page, Integer size, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaModiPosterior(fecha, page, size);
    }

    //Los equipos con la fecha de modificacion pvia
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAMODI_PREVIA)
    public Page<PrEquiposTrabajoApiDTO> findByFechaModiPrevia(Integer page, Integer size, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaModiPrevia(fecha, page, size);
    }

    //Los equipos con la fecha de fin
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAFIN)
    public Page<PrEquiposTrabajoApiDTO> findByFechaFin(Integer page, Integer size, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaFin(fecha, page, size);
    }

    //Los equipos con la fecha de fin previa
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAFIN_PREVIA)
    public Page<PrEquiposTrabajoApiDTO> findByFechaFinPrevia(Integer page, Integer size, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaFinPrevia(fecha, page, size);
    }

    //Los equipos con la fecha de fin
    @GetMapping(ApiConstants.EQUIPOS_API_FECHAFIN_POSTERIOR)
    public Page<PrEquiposTrabajoApiDTO> findByFechaFinPosterior(Integer page, Integer size, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        return this.equiposTrabajoApiService.findByFechaFinPosterior(fecha, page, size);
    }

    //Escritura
    @PostMapping("/GuardarEquipo")
    public ResponseEntity<PrEquiposTrabajo> saveEquipo(@RequestBody PrEquiposTrabajo prEquiposTrabajo, @RequestParam Integer userLogged) throws IntranetException{
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();

        if(!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }


        return this.equiposTrabajoApiService.publicarEquipoTrabajo(prEquiposTrabajo, userLogged);
    }

    @PatchMapping(path = "/modificarEquipo/{id}")
    public ResponseEntity<PrEquiposTrabajo> updateEquipo(@RequestBody Map<String, Object> updates, @PathVariable Integer id) throws IntranetException, JsonMappingException {
        Integer userModi = SecurityUtils.getCurrentUserUidCia();

        return this.equiposTrabajoApiService.patch(updates, id, userModi);
    }

    @PutMapping("/modificarPorFechaId")
    public Page<PrEquiposTrabajoApiDTO> updatePorIdYFecha(@RequestBody PrEquiposTrabajo prEquiposTrabajo, @RequestParam Integer id, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestParam Integer userLogged)throws IntranetException{
        Integer userModi = SecurityUtils.getCurrentUserUidCia();
        return this.equiposTrabajoApiService.updatePorIdYFecha(prEquiposTrabajo,id,fecha,userLogged);
    }

}
