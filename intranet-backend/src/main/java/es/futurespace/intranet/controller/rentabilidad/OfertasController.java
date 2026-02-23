package es.futurespace.intranet.controller.rentabilidad;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.dto.proyectos.OfertaDTO;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.proyectos.OfertasService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.io.InputStreamSource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;
import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.*;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;


@Controller
@RequestMapping(ApiConstants.OFERTASCONTROLLER_PATH)
@Log4j2
public class OfertasController {

    private final OfertasService ofertasService;


    public OfertasController(OfertasService ofertasService) {
        this.ofertasService = ofertasService;
    }

    /**
     * GET  /ofertaProyecto/:id : obtiene todas las ofertas del proyecto con id "id" .
     *
     * @param idProyecto el identificador del proyecto
     * @return el ResponseEntity con estado 200 (OK) y en el body la lista de ofertas, o con estado 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.OFERTASCONTROLLER_OBTENERTODASOFERTASPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> getOfertaOfId(@NotNull @PathVariable Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_GET_OFERTASPROYECTO, userLoggedIn, RequestMethod.GET, idProyecto);
            List<PrOfertas> ofertas = ofertasService.findByProyecto(idProyecto, userLoggedIn);
            return new ResponseEntity<>(ofertas, HttpStatus.OK);
        } catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /getIdsProyectosWithOfertas:  obtiene una lista con los ids de proyectos que tienen ofertas
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body la lista de ids de proyectos con ofertas,
     * o con estado 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Long>> getIdsProyectosWithOfertas() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_GET_PROYECTOSCONOFERTA, userLoggedIn, RequestMethod.GET);
        List<Long> idsProyectos = ofertasService.getOfertasProyectoIdOnly(userLoggedIn);
        return new ResponseEntity<>(idsProyectos, HttpStatus.OK);
    }

    /**
     * GET /getOfertasByIdProyecto/{idProyecto}: Devuelve la lista de oferta de un proyecto
     *
     * @param idProyecto id del proyecto
     * @return el ResponseEntity con estado 200 (OK) y en el body la lista de ofertas del proyecto con id "idProyecto",
     * o con estado 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> getOfertasByIdProyecto(@PathVariable Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_GET_OFERTASBYIDPROYECTO, userLoggedIn, RequestMethod.GET, idProyecto);
            List<PrOfertas> ofertas = ofertasService.findByProyecto(idProyecto, userLoggedIn);
            return new ResponseEntity<>(ofertas, HttpStatus.OK);
        } catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT /bajaOfertas: Pone fechaBaja a unas ofertas determinadas
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body la oferta dada de baja,
     * o con estado 500 (Internal Server Error)
     */
    @PutMapping(value = ApiConstants.OFERTASCONTROLLER_ACTUALIZARFECHABAJA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> setBajaOferta(@RequestParam("idOferta") Integer idOferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_DELETE_OFERTASBYID, userLoggedIn, RequestMethod.PUT, idOferta);
            Integer ofertaDadaDeBaja = ofertasService.bajaOferta(idOferta,userLoggedIn);

            return new ResponseEntity<>(ofertaDadaDeBaja, HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * POST /crearOfertas: Da de alta una oferta
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body la oferta creada,
     * o con estado 500 (Internal Server Error)
     */
    @PostMapping(value = ApiConstants.OFERTASCONTROLLER_CREAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrOfertas> altaOfertas(@RequestParam("ofertaDTO") String oferta,
                                                 @RequestParam MultipartFile file) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            ObjectMapper mapper = new ObjectMapper();
            OfertaDTO ofertaDTO = mapper.readValue(oferta, OfertaDTO.class);
            log.debug(LogConstants.LOG_CREATE_OFERTAS, userLoggedIn, RequestMethod.PUT, oferta);
            return new ResponseEntity<>(ofertasService.altaOferta(ofertaDTO, file, userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e){
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * PUT /editarOferta: Actualiza la información de una oferta concreta
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body la oferta actualizada,
     * o con estado 500 (Internal Server Error)
     */
    @PutMapping(value = ApiConstants.OFERTASCONTROLLER_ACTUALIZAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> updateOferta(@RequestParam("ofertaDTO") String oferta,
                                                  @RequestParam(required = false) MultipartFile file) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            ObjectMapper mapper = new ObjectMapper();
            OfertaDTO ofertaDTO = mapper.readValue(oferta, OfertaDTO.class);
            log.info(LogConstants.LOG_UPDATE_OFERTASBYID, userLoggedIn, RequestMethod.PUT, ofertaDTO.getIdOferta());
            ofertasService.editarOferta(ofertaDTO, file, userLoggedIn);
            return new ResponseEntity<>(1, HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * PUT /activarOferta: Pone fechaBaja a una oferta determinada
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body el oferta activada,
     * o con estado 500 (Internal Server Error)
     */
    @PutMapping(value = ApiConstants.OFERTASCONTROLLER_ACTIVAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> activarOferta(@RequestParam Integer idOferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_ACTIVAR_OFERTAID, userLoggedIn, RequestMethod.PUT, idOferta);
            ofertasService.activarOferta(idOferta, userLoggedIn);
            return new ResponseEntity<>(idOferta, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /getOfertaVacia:  obtiene una lista con los ids de proyectos que tienen ofertas
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body la oferta vacía,
     * o con estado 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.OFERTASCONTROLLER_OBTENERVACIAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrOfertas> getOfertaVacia() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_OBTENER_OFERTASVACIAS, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(new PrOfertas(), HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }


    /**
     * GET - Se obtiene un fichero a partir del id de oferta para descargarlo desde el front
     * @param idOferta id de la oferta
     * @return fichero de la oferta
     * @throws IntranetException si ocurre algún error
     */
    @GetMapping(value = ApiConstants.OFERTASCONTROLLER_DESCARGAR_PATH)
    public ResponseEntity<InputStreamSource> descargaOferta(@RequestParam Integer idOferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Resource resource = ofertasService.descargaFicheroDeOferta(idOferta, SecurityUtils.getCurrentUserLogin());

        // Se obtiene el tipo de archivo que se va a descargar
        String filename = resource.getFilename();
        if (filename==null){
            throw new IntranetException(FILE_READ_ERROR);
        }
        MediaType mediaType;
        if (filename.endsWith(".xlsx")) {
            // Si el fichero es un excel se introduce el tipo de archivo (Excel de 2007 en adelante)
            mediaType = MediaType.parseMediaType(MINE_TYPE_OFFICE_SHEET_OFERTAS);
        } else if (filename.endsWith(".xls")){                       // Para los ficheros .xls
            mediaType = MediaType.parseMediaType(MINE_TYPE_OFFICE_SHEET_OLD_OFERTAS);
        } else if (filename.endsWith(".docx") || filename.endsWith(".doc")) { // Si el fichero es de tipo .docx o .doc
            mediaType = MediaType.parseMediaType(MINE_TYPEMSWORD_OFERTAS);
        } else if (filename.endsWith(".pdf")) {                       // Para los ficheros .pdf
            mediaType = MediaType.APPLICATION_PDF;
        } else if (filename.endsWith(".zip")) {                       // Para los ficheros .zip
            mediaType = MediaType.parseMediaType(MINE_TYPE_ZIP_OFERTAS);
        } else if (filename.endsWith(".txt")) {                       // Para los ficheros .txt
            mediaType = MediaType.parseMediaType(MINE_TYPE_TXT_OFERTAS);
        } else if(filename.endsWith(".pptx")){                        // Para los ficheros .pptx
            mediaType = MediaType.parseMediaType(MINE_TYPE_OFFICE_PPTX_OFERTAS);
        } else if(filename.endsWith(".ppt")){                         // Para los ficheros .ppt
            mediaType = MediaType.parseMediaType(MINE_TYPE_OFFICE_PPT_OFERTAS);
        }else {
            // Formato de archivo incorrecto incorrecto
            throw new IntranetException(ErroresEnum.INVALID_FILE_EXTENSION);
        }

        log.info("-------------> TIPO DE ARCHIVO A DESCARGAR: " + mediaType.toString());

        // Se crean las cabeceras HTTP para que el front sepa de qué tipo es el fichero que esta retornando, nombre, etc...
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + resource.getFilename());
        headers.add(Constants.DOWNLOAD_FILE_NAME_OFERTAS, resource.getFilename());
        try{
            log.error(LogConstants.LOG_DESCARGAR_OFERTA,userLoggedIn,RequestMethod.GET,idOferta);
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(mediaType)
                    .contentLength(resource.contentLength())
                    .body(resource);
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(FILE_SIZE_PROBLEM);
        }

    }
}
