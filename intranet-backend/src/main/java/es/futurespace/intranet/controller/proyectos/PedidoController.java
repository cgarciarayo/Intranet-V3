package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.PedidosProyectoService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Controller para gestionar los Pedidos de un Proyecto
 */
@RestController
@RequestMapping("/api/pedido")
public class PedidoController {

    private final Logger log = FsLogManager.getLogger(PedidoController.class);
    private static final String RESPONSE = "[{}] Response {}";

    @Autowired
    private PedidosProyectoService pedidosProyectoService;

    /**
     * Método que obtiene el pedido cuyo identificador se pasa por parámetro
     * @param idPedido identificador del pedido que se quiere obtener
     * @return ResponseEntity con status 200 (OK) y body con pedido
     *         ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = "/get/{idPedido}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "')")
    public ResponseEntity<PrPedidos> getPedido(@NotNull @PathVariable Integer idPedido) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getPedido", userLoggedIn, RequestMethod.GET);
        PrPedidos prPedidos;
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try{
            prPedidos = pedidosProyectoService.getPedido(idPedido, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(prPedidos,HttpStatus.OK);
        } catch(Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para obtener los pedidos asociados a un Proyecto dado
     * @param idProyecto identificador del proyecto del cual se quieren obtener los pedidos asociados
     * @return ResponseEntity con status 200 (OK) y body con la lista de pedidos
     *         ResponseEntity con status 500 (Internal Server Error)
     */
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "')")
    @GetMapping(value = "/getAll",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrPedidos>> getAllPedidos(@NotNull @RequestParam("idProyecto") Integer idProyecto) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getAllPedidos", userLoggedIn, RequestMethod.GET);
        List<PrPedidos> prPedidos;
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try{
            prPedidos = pedidosProyectoService.getAllPedidos(idProyecto, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(prPedidos,HttpStatus.OK);
        } catch(Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, userLoggedIn, httpStatus);
        }
    }

}
