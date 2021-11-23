package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.OfertasService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/api/ofertas")
@CrossOrigin
public class OfertasController {

    private final Logger log = FsLogManager.getLogger(OfertasController.class);

    @Autowired
    private OfertasService ofertasService;

    /**
     * GET  /ofertaProyecto/:id : obtiene todas las ofertas del proyecto con id "id" .
     * @param idProyecto el identificador del proyecto
     * @return el ResponseEntity con estado 200 (OK) y en el body la lista de ofertas, o con estado 500 (Internal Server Error)
     */
    @GetMapping(value = "/ofertaProyecto/{idProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> getOfertaOfId(@PathVariable Integer idProyecto) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            log.info("[{}] {} - ofertas del proyecto [{}]", userLoggedIn, RequestMethod.GET, idProyecto);
            List<PrOfertas> ofertas = ofertasService.findByProyecto(idProyecto, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(ofertas, httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * GET /getIdsProyectosWithOfertas:  obtiene una lista con los ids de proyectos que tienen ofertas
     * @return el ResponseEntity con estado 200 (OK) y en el body la lista de ids de proyectos con ofertas,
     * o con estado 500 (Internal Server Error)
     */
    @GetMapping(value = "/getIdsProyectosWithOfertas",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Long>> getIdsProyectosWithOfertas() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try{
            log.info("[{}] {} - proyectos con ofertas", userLoggedIn, RequestMethod.GET);
            List<Long> idsProyectos = ofertasService.getOfertasProyectoIdOnly(userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(idsProyectos, httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * GET /getOfertasByIdProyecto/{idProyecto}: Devuelve la lista de oferta de un proyecto
     * @param idProyecto id del proyecto
     * @return el ResponseEntity con estado 200 (OK) y en el body la lista de ofertas del proyecto con id "idProyecto",
     * o con estado 500 (Internal Server Error)
     */
    @GetMapping(value = "/getOfertasByIdProyecto/{idProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> getOfertasByIdProyecto(@PathVariable Integer idProyecto){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try{
            log.info("[{}] {} - getOfertasByIdProyecto del proyecto: [{}]", userLoggedIn, RequestMethod.GET, idProyecto);
            List<PrOfertas> ofertas = ofertasService.findByProyecto(idProyecto, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(ofertas, httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }


}