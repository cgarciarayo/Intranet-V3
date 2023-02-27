package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.proyectos.OfertasService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamSource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletContext;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping(ApiConstants.OFERTASCONTROLLER_PATH)
@Log4j2
public class OfertasController {

    private final OfertasService ofertasService;

    private final ServletContext servletContext;

    @Autowired
    public OfertasController(OfertasService ofertasService, ServletContext servletContext) {
        this.ofertasService = ofertasService;
        this.servletContext = servletContext;
    }

    /**
     * GET  /ofertaProyecto/:id : obtiene todas las ofertas del proyecto con id "id" .
     *
     * @param idProyecto el identificador del proyecto
     * @return el ResponseEntity con estado 200 (OK) y en el body la lista de ofertas, o con estado 500 (Internal Server Error)
     */

    @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.RRHH_ADMIN + "," + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "," + AuthoritiesConstants.PROJECT_LEADER + "," + AuthoritiesConstants.DIRECTOR + "')")
    @GetMapping(value = ApiConstants.OFERTASCONTROLLER_OBTENERTODASOFERTASPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> getOfertaOfId(@NotNull @PathVariable Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_OFERTASPROYECTO, userLoggedIn, RequestMethod.GET, idProyecto);
            List<PrOfertas> ofertas = ofertasService.findByProyecto(idProyecto, userLoggedIn);
            return new ResponseEntity<>(ofertas, HttpStatus.OK);
        } catch (IntranetException e){
            log.info(e);
            throw e;
        }
    }

    /**
     * GET /getIdsProyectosWithOfertas:  obtiene una lista con los ids de proyectos que tienen ofertas
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body la lista de ids de proyectos con ofertas,
     * o con estado 500 (Internal Server Error)
     */
    @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.RRHH_ADMIN + "," + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "," + AuthoritiesConstants.PROJECT_LEADER + "," + AuthoritiesConstants.DIRECTOR + "')")

    @GetMapping(value = ApiConstants.OFERTASCONTROLLER_OBTENERIDSPROYECTOSOFERTAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Long>> getIdsProyectosWithOfertas() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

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
    @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.RRHH_ADMIN + "," + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "," + AuthoritiesConstants.PROJECT_LEADER + "," + AuthoritiesConstants.DIRECTOR + "')")
    @GetMapping(value = ApiConstants.OFERTASCONTROLLER_OBTENEROFERTASPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> getOfertasByIdProyecto(@PathVariable Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_OFERTASBYIDPROYECTO, userLoggedIn, RequestMethod.GET, idProyecto);
            List<PrOfertas> ofertas = ofertasService.findByProyecto(idProyecto, userLoggedIn);
            return new ResponseEntity<>(ofertas, HttpStatus.OK);
        } catch (IntranetException e){
            log.info(e);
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
    public ResponseEntity<Integer> setBajaOferta(@RequestBody Integer idOferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_OFERTASBYID, userLoggedIn, RequestMethod.PUT, idOferta);
            Date fechaActual = new Date(System.currentTimeMillis());
            Integer ofertaDadaDeBaja = ofertasService.bajaOferta(idOferta, fechaActual, userLoggedIn);
            return new ResponseEntity<>(ofertaDadaDeBaja, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(e);
        }
    }/*
    @PutMapping(value = ApiConstants.OFERTASCONTROLLER_ACTUALIZARFECHABAJA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> setBajaOferta(@RequestParam("idOferta") Integer idOferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_OFERTASBYID, userLoggedIn, RequestMethod.PUT, idOferta);
            ofertasService.bajaOferta(idOferta, userLoggedIn);
            return new ResponseEntity<>(idOferta, HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        }
    }*/

    /**
     * POST /crearOfertas: Da de alta una oferta
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body la oferta creada,
     * o con estado 500 (Internal Server Error)
     */
    @PostMapping(value = ApiConstants.OFERTASCONTROLLER_CREAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrOfertas>> altaOfertas(@RequestBody PrOfertas oferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREATE_OFERTAS, userLoggedIn, RequestMethod.PUT, oferta);
            return new ResponseEntity<>(ofertasService.altaOferta(oferta, userLoggedIn), HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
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
    public ResponseEntity<PrOfertas> updateOferta(@RequestBody PrOfertas oferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_OFERTASBYID, userLoggedIn, RequestMethod.PUT, oferta.getIdOferta());
            PrOfertas ofertaUpdate = ofertasService.editarOferta(oferta, userLoggedIn);
            return new ResponseEntity<>(ofertaUpdate, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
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
    public ResponseEntity<Integer> activarOferta(@RequestParam("idOferta") Integer idOferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACTIVAR_OFERTAID, userLoggedIn, RequestMethod.PUT, idOferta);
            ofertasService.activarOferta(idOferta, userLoggedIn);
            return new ResponseEntity<>(idOferta, HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_OBTENER_OFERTASVACIAS, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(new PrOfertas(), HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(e);
        }
    }

    /**
     * POST /altaOferta: Guarda una oferta adjunta cuando se da de alta una oferta desde el bloque
     * de Documentacion/Alta oferta de la aplicación.
     *
     * @return
     */
    @PostMapping(value = ApiConstants.OFERTASCONTROLLER_GUARDAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> altaOferta(@RequestParam("file") MultipartFile multipartFile) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            if (!multipartFile.isEmpty()) {
                // Se obtiene la extensión del archivo adjunto a la oferta
                String extension = multipartFile.getOriginalFilename().split("\\.")[1];
                if (!extension.equals("pdf") && !extension.equals("docx") && !extension.equals("xlsx"))
                    return ResponseEntity.status(500).body(null);
            }
            log.info(LogConstants.LOG_CREATE_NUEVAOFERTA, userLoggedIn, RequestMethod.POST, multipartFile.getOriginalFilename());
            String nombreFichero = ofertasService.subidaNombreFicheroGuardado(multipartFile);
            return new ResponseEntity<>(String.format(Constants.FICHERO_GUARDADO_CORRECTAMENTE_OFERTAS,
                    nombreFichero), HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(e);
        }
    }

    /**
     * GET - Se obtiene un fichero a partir del directorio local para descargarlo desde el front
     *
     * TODO: LLEVAR LOGICA A LA CAPA DE SERVICIO
     *
     * @param urlFichero url del fichero
     * @return fichero
     * @throws IOException excepcion
     */
    @GetMapping(value = ApiConstants.OFERTASCONTROLLER_DESCARGAR_PATH)
    public ResponseEntity<InputStreamSource> descargaOferta(@RequestParam String urlFichero) throws IOException, IntranetException {

        Resource resource;
        try {
            resource = ofertasService.descargaFicheroGuardadPorNombre(urlFichero);
        } catch(NoSuchFileException e){
            log.error(e);
            throw new IntranetException(ErroresEnum.FILE_NOT_FOUND);
        } catch (IOException e) {
            log.error(e);
            throw new IntranetException(IntranetException.class, urlFichero);
        }

        if (resource == null) {
            throw new IntranetException(ErroresEnum.FILE_NOT_FOUND);
        }

        // Se obtiene el tipo de archivo que se va a descargar
        String mineType;
        if (urlFichero.endsWith(".xlsx")) {                            // Si el fichero es un excel se introduce el tipo de archivo (Excel de 2007 en adelante)
            mineType = Constants.MINE_TYPE_OFFICE_SHEET_OFERTAS;
        } else if (urlFichero.endsWith(".docx")) {                      // Si el fichero es de tipo .docx, .ppt,...
            mineType = Constants.MINE_TYPEMSWORD_OFERTAS;
        } else if (urlFichero.endsWith(".pdf")) {                       // Para los ficheros con .pdf
            mineType = this.servletContext.getMimeType(urlFichero);
        } else {
            // Formato de archivo incorrecto incorrecto
            throw new IntranetException(ErroresEnum.INVALID_FILE_EXTENSION);
        }

        MediaType mediaType = MediaType.parseMediaType(mineType);

        // Se crean las cabeceras HTTP para que el front sepa de que tipo es el fichero que esta retornando, nombre, etc...
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + resource.getFilename());
        headers.add(Constants.DOWNLOAD_FILE_NAME_OFERTAS, resource.getFilename());

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(mediaType)
                .contentLength(resource.contentLength())
                .body(resource);
    }
}