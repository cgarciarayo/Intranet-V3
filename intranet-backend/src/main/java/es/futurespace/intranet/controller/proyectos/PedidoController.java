package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.service.proyectos.PedidosProyectoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamSource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletContext;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;

/**
 * Controller para gestionar los Pedidos de un Proyecto
 */
@RestController
@RequestMapping(ApiConstants.PEDIDOCONTROLLER_PATH)
@CrossOrigin
public class PedidoController {

    private final Logger log = FsLogManager.getLogger(PedidoController.class);


    @Autowired
    private ServletContext servletContext;

    private final PedidosProyectoService pedidosProyectoService;

    @Autowired
    public PedidoController(PedidosProyectoService pedidosProyectoService) {
        this.pedidosProyectoService = pedidosProyectoService;
    }

    /**
     * Método que obtiene el pedido cuyo identificador se pasa por parámetro
     *
     * @param idPedido identificador del pedido que se quiere obtener
     * @return ResponseEntity con status 200 (OK) y body con pedido
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.PEDIDOCONTROLLER_OBTENERID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "," + AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "')")
    public ResponseEntity<PrPedidos> getPedido(@NotNull @PathVariable Integer idPedido) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_PEDIDO, userLoggedIn, RequestMethod.GET);
        PrPedidos prPedidos;
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            prPedidos = pedidosProyectoService.getPedido(idPedido, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(prPedidos, HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para obtener los pedidos asociados a un Proyecto dado
     *
     * @param idProyecto identificador del proyecto del cual se quieren obtener los pedidos asociados
     * @return ResponseEntity con status 200 (OK) y body con la lista de pedidos
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "," + AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "')")
    @GetMapping(value = ApiConstants.PEDIDOCONTROLLER_OBTENERTODOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrPedidos>> getAllPedidos(@NotNull @RequestParam("idProyecto") Integer idProyecto) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_ALLPEDIDO, userLoggedIn, RequestMethod.GET);
        List<PrPedidos> prPedidos;
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            prPedidos = pedidosProyectoService.getAllPedidos(idProyecto, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(prPedidos, HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * PUT /bajaPedido: Pone fechaBaja a un pedido determinado
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body el pedido actualizado,
     * o con estado 500 (Internal Server Error)
     */
    @PutMapping(value = ApiConstants.PEDIDOCONTROLLER_ACTUALIZARFECHABAJA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> setBajaPedido(@RequestParam("idPedido") Integer idPedido) {
        //public ResponseEntity<Integer> setBajaPedido(@RequestBody Integer idPedido) {             // El que funciona ahora mismo
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_DELETE_PEDIDOID, userLoggedIn, RequestMethod.PUT, idPedido);
            httpStatus = HttpStatus.OK;
            pedidosProyectoService.deletePedido(idPedido, userLoggedIn);
            return new ResponseEntity<>(idPedido, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @PutMapping(value = ApiConstants.PEDIDOCONTROLLER_ACTUALIZARFECHABAJALIST_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> setBajaPedidos(@RequestBody List<Integer> idPedidosList) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_DELETE_PEDIDOSLISTA, userLoggedIn, RequestMethod.PUT, idPedidosList);
            httpStatus = HttpStatus.OK;
            pedidosProyectoService.deletePedidos(idPedidosList, userLoggedIn);
            return new ResponseEntity<>(idPedidosList, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * POST /crearPedido: Da de alta un pedido
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body el pedido creado,
     * o con estado 500 (Internal Server Error)
     */
    @PostMapping(value = ApiConstants.PEDIDOCONTROLLER_CREAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrPedidos> createPedido(@RequestBody PrPedidos pedido) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        try {
            log.info(LogConstants.LOG_CREATE_PEDIDO, userLoggedIn, RequestMethod.POST);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(pedidosProyectoService.createPedido(pedido, userLoggedIn), httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * POST /altaPedido: Guarda un pedido cuando se da de alta un pedido desde el bloque
     * de Documentacion/Alta pedido de la aplicación.
     *
     * @return
     */
    @PostMapping(value = ApiConstants.PEDIDOCONTROLLER_GUARDAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> altaPedido(@RequestParam("file") MultipartFile multipartFile) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            if (!multipartFile.isEmpty()) {
                // Se obtiene la extensión del archivo adjunto al pedido
                String extension = multipartFile.getOriginalFilename().split("\\.")[1];
                if (!extension.equals("pdf") && !extension.equals("docx") && !extension.equals("xlsx"))
                    return ResponseEntity.status(500).body(null);
            }
            log.info(LogConstants.LOG_CREATE_NEWPEDIDO, userLoggedIn, RequestMethod.POST, multipartFile.getOriginalFilename());
            httpStatus = HttpStatus.OK;
            String nombreFichero = pedidosProyectoService.subidaNombreFicheroGuardado(multipartFile);
            return new ResponseEntity<>(String.format(Constants.FICHERO_GUARDADO_CORRECTAMENTE,
                    nombreFichero), httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET - Se obtiene un fichero a partir del directorio local para descargarlo desde el front
     *
     * @param urlFichero
     * @return
     * @throws IOException
     */
    @GetMapping(value = ApiConstants.PEDIDOCONTROLLER_EXPORTAR_PATH)
    public ResponseEntity<InputStreamSource> descargaPedido(@RequestParam String urlFichero) throws IOException {
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        Resource resource = null;
        try {
            resource = pedidosProyectoService.descargaFicheroGuardadPorNombre(urlFichero);
            httpStatus = HttpStatus.OK;

        } catch (IOException e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }

        if (resource == null) {
            httpStatus = HttpStatus.NOT_FOUND;
            return new ResponseEntity<>(httpStatus);
        }
        // Se obtiene el tipo de archivo que se va a descargar
        String mineType;
        if (urlFichero.endsWith(".xlsx")) {                            // Si el fichero es un excel se introduce el tipo de archivo (Excel de 2007 en adelante)
            mineType = Constants.MINE_TYPE_OFFICE_SHEET ;
        } else if (urlFichero.endsWith(".docx")) {                      // Si el fichero es de tipo .docx, .ppt,...
            mineType = Constants.MINE_TYPEMSWORD;
        } else if (urlFichero.endsWith(".pdf")) {                       // Para los ficheros con .pdf
            mineType = this.servletContext.getMimeType(urlFichero);
        } else {
            // Formato de archivo incorrecto incorrecto
            return ResponseEntity.status(500).body(null);
        }

        MediaType mediaType = MediaType.parseMediaType(mineType);

        // Se crean las cabeceras HTTP para que el front sepa de que tipo es el fichero que esta retornando, nombre, etc...
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + resource.getFilename());
        headers.add(Constants.DOWNLOAD_FILE_NAME, resource.getFilename());

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(mediaType)
                .contentLength(resource.contentLength())
                .body(resource);
    }

    @PostMapping(value = ApiConstants.PEDIDOCONTROLLER_CREARLIST_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrPedidos>> altaPedidos(@RequestBody List<PrPedidos> pedidosList) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        try {
            log.info(LogConstants.LOG_CREATE_PEDIDO, userLoggedIn, RequestMethod.PUT);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(pedidosProyectoService.createPedidos(pedidosList, userLoggedIn), httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * PUT /editarPedido: Actualiza la información de una pedido concreta
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body la pedido actualizada,
     * o con estado 500 (Internal Server Error)
     */
    @PutMapping(value = ApiConstants.PEDIDOCONTROLLER_ACTUALIZAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrPedidos> updatePedido(@RequestBody PrPedidos pedido) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_UPDATE_PEDIDOID, userLoggedIn, RequestMethod.PUT, pedido.getId());
            httpStatus = HttpStatus.OK;
            PrPedidos pedidoUpdate = pedidosProyectoService.updatePedido(pedido, userLoggedIn);
            return new ResponseEntity<>(pedidoUpdate, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET /getPedidovacio:  devuelve un pedido vacio
     *
     * @return el ResponseEntity con estado 200 (OK) y en el body el Pedido vacío,
     * o con estado 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.PEDIDOCONTROLLER_OBTENERVACIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrPedidos> getPedidoVacio() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            log.info(LogConstants.LOG_GET_DEVOLVERPEDIDOVACIO, userLoggedIn, RequestMethod.GET);
            PrPedidos newOrder = new PrPedidos();
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(newOrder, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

}
