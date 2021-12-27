package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.OfertasService;
import es.futurespace.intranet.utils.definitions.IntranetGlobalDefinitions;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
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

    /**
     * PUT /bajaOfertas: Pone fechaBaja a unas ofertas determinadas
     * @return el ResponseEntity con estado 200 (OK) y en el body la oferta actualizada,
     * o con estado 500 (Internal Server Error)
     */
    @PutMapping(value = "/bajaOferta",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> setBajaOferta(@RequestBody Integer idOferta) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try{
            log.info("[{}] {} - Dar de baja ofertas con id: [{}]", userLoggedIn, RequestMethod.PUT, idOferta);
            httpStatus = HttpStatus.OK;
            Date fechaActual = new Date(System.currentTimeMillis());
            Integer ofertaDadaDeBaja = ofertasService.bajaOferta(idOferta, fechaActual, userLoggedIn);
            return new ResponseEntity<>(ofertaDadaDeBaja, httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * POST /crearOfertas: Pone fechaBaja a unas ofertas determinadas
     * @return el ResponseEntity con estado 200 (OK) y en el body la oferta actualizada,
     * o con estado 500 (Internal Server Error)
     */
    @PostMapping(value = "/crearOferta",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> altaOfertas(@RequestBody PrOfertas oferta) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            log.debug(IntranetGlobalDefinitions.OFERTASRESOURCE_ERROR_LOGIN_DEFAULT);
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        try{
            log.info("[{}] {} - Dar de alta ofertas: [{}]", userLoggedIn, RequestMethod.PUT, oferta);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(ofertasService.altaOferta(oferta, userLoggedIn), httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * PUT /editarOferta: Actualiza la información de una oferta concreta
     * @return el ResponseEntity con estado 200 (OK) y en el body la oferta actualizada,
     * o con estado 500 (Internal Server Error)
     */
    @PutMapping(value = "/editarOferta",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrOfertas> updateOferta(@RequestBody PrOfertas oferta) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try{
            log.info("[{}] {} - Editar oferta con id: [{}]", userLoggedIn, RequestMethod.PUT, oferta.getIdOferta());
            httpStatus = HttpStatus.OK;
            PrOfertas ofertaUpdate = ofertasService.editarOferta(oferta, userLoggedIn);
            return new ResponseEntity<>(ofertaUpdate, httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * GET /getOfertaVacia:  obtiene una lista con los ids de proyectos que tienen ofertas
     * @return el ResponseEntity con estado 200 (OK) y en el body la oferta vacía,
     * o con estado 500 (Internal Server Error)
     */
    @GetMapping(value = "/getOfertaVacia",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrOfertas> getOfertaVacia() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try{
            log.info("[{}] {} - Devolver Oferta vacía", userLoggedIn, RequestMethod.GET);
            PrOfertas newOffer = new PrOfertas();
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(newOffer, httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }


}