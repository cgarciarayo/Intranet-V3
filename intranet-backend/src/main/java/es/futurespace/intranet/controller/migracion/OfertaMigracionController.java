package es.futurespace.intranet.controller.migracion;


import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.migracion.LineaNegocioMigracionService;
import es.futurespace.intranet.service.migracion.OfertaMigracionService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import jakarta.websocket.server.PathParam;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.print.attribute.standard.Media;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Controlador utilizado para la migración de las ofertas al dataverso.
 * Maneja las peticiones relacionadas con operaciones CRUD sobre la tabla PR_OFERTAS
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class OfertaMigracionController {

    private final OfertaMigracionService ofertaMigracionService;

    @Autowired
    public OfertaMigracionController(OfertaMigracionService ofertaMigracionService) {
        this.ofertaMigracionService = ofertaMigracionService;
    }

    //---------------------LECTURA---------------------

    /**
     * Responde a las peticiones de búsqueda de oftertas
     * @return una serie de líneas de negocio estructuradas en páginas
     */
    @GetMapping(path = "/migracion/ofertas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrOfertas>> getOfertas(Pageable p){
        Page<PrOfertas> ofertas = ofertaMigracionService.findAll(p);
        return new ResponseEntity<>(ofertas, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/ofertas/byFecha", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> getByFecha(@RequestParam(required = false)  @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaModi,
                                                      @RequestParam(required = false)  @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaAlta){
        List<PrOfertas> ofertas = ofertaMigracionService.findByFecha(fechaModi, fechaAlta);
        return new ResponseEntity<>(ofertas, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/ofertas/byProyecto", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> getByProyecto(@RequestParam Integer idProyecto){
        List<PrOfertas> ofertas = ofertaMigracionService.findByProyecto(idProyecto);
        return new ResponseEntity<>(ofertas, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/ofertas/byResponsable", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> getByResponsable(@RequestParam Integer idResponsable){
        List<PrOfertas> ofertas = ofertaMigracionService.findByResponsable(idResponsable);
        return new ResponseEntity<>(ofertas, HttpStatus.OK);
    }

    @GetMapping(path = "/migracion/ofertas/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrOfertas> getOferta(@PathVariable Integer id) throws IntranetException {
        PrOfertas oferta = ofertaMigracionService.findById(id);
        return new ResponseEntity<>(oferta, HttpStatus.OK);
    }

    @GetMapping("migracion/ofertas/fechaIdAlta")
    public ResponseEntity<List<PrOfertas>> getOfertasByFechaIdAlta(@RequestParam Integer id, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha) throws IntranetException {
        List<PrOfertas> respuesta = this.ofertaMigracionService.findByFechaAltaAndIdCiaUsuarioAlta(fecha, id);
        return new ResponseEntity<>(respuesta, HttpStatus.OK);
    }

    @GetMapping("migracion/ofertas/fechaIdModi")
    public ResponseEntity<List<PrOfertas>> getOfertasByFechaIdModi(@RequestParam Integer id, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha) throws IntranetException {
        List<PrOfertas> respuesta = this.ofertaMigracionService.findByFechaModiAndIdCiaUsuarioModi(fecha, id);
        return new ResponseEntity<>(respuesta, HttpStatus.OK);
    }



    //---------------------ESCRITURA---------------------

    @PostMapping(path = "/migracion/ofertas", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrOfertas> createOferta(@RequestBody PrOfertas oferta) throws IntranetException {
        Integer userAlta = SecurityUtils.getCurrentUserUidCia();
        PrOfertas nuevaOferta = ofertaMigracionService.create(oferta, userAlta);
        return new ResponseEntity<>(nuevaOferta, HttpStatus.CREATED);
    }

    @PutMapping(path = "/migracion/ofertas/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrOfertas> updateOferta(@RequestBody PrOfertas oferta, @PathVariable Integer id) throws IntranetException {
        Integer userModi = SecurityUtils.getCurrentUserUidCia();
        PrOfertas nuevaOferta = ofertaMigracionService.update(oferta, id, userModi);
        return  new ResponseEntity<>(nuevaOferta, HttpStatus.OK);
    }

    @PutMapping("/migracion/ofertas/porFechaIdAlta")
    public ResponseEntity<List<PrOfertas>> updateByFechaIdAlta(@RequestParam Integer id,  @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha, @RequestBody PrOfertas ofertas) throws IntranetException{
        Integer userModi = SecurityUtils.getCurrentUserUidCia();
        List<PrOfertas> respuesta = this.ofertaMigracionService.updateByIdAndFecha(userModi, id, fecha, ofertas);
        return new ResponseEntity<>(respuesta, HttpStatus.OK);
    }

    @PatchMapping(path = "/migracion/ofertas/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrOfertas> updateOferta(@RequestBody Map<String, Object> updates, @PathVariable Integer id) throws IntranetException, JsonMappingException {
        Integer userModi = SecurityUtils.getCurrentUserUidCia();
        PrOfertas nuevaOferta = ofertaMigracionService.patch(updates, id, userModi);
        return new ResponseEntity<>(nuevaOferta, HttpStatus.OK);
    }


}
