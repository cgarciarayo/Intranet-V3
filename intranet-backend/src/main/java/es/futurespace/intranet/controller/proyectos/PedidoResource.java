package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.service.proyectos.PedidosProyectoService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 *
 */
@Controller
@RequestMapping("/api/pedido")
@CrossOrigin
public class PedidoResource {

    private final Logger log = FsLogManager.getLogger(PedidoResource.class);

    @Autowired
    private PedidosProyectoService pedidosProyectoService;

    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "')")
    @RequestMapping(method = RequestMethod.GET,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> get() {
        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.get");
        return new ResponseEntity<>(HttpStatus.CHECKPOINT);//103
    }


    @RequestMapping(value = "/getAccess",
            method = RequestMethod.GET,
            produces = MediaType.ALL_VALUE)
    @ResponseBody
    public Boolean puedeSubirPedido(@NotNull @RequestParam("idPro") Integer idProyecto){
        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.puedeSubirPedido");
      return pedidosProyectoService.puedeSubirPedido(idProyecto);
    }

    /**
     * <pre><b>GET  /{id}</b> :Obtene un pedido por la id</pre>
     * @return ResponseEntity<PedidoDTO>(pedidoList, HttpStatus.OK) si todos pedidos recuperados tienen
     * el formato adecuado
     * ResponseEntity<>(pedidoDTOList, HttpStatus.PARTIAL_CONTENT) si algun pedido recuperado,
     * no tienen el formato adecuado, se devolverán solo los correctos.
     * @param id Long id del pedido que se quiera obtener
     */
    @RequestMapping(value = "/{id}",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "')")
    public ResponseEntity<PedidoDTO> getPedido(@NotNull @PathVariable Long id) {
      return pedidosProyectoService.getPedido(id);
    }

    /**
     * <pre><b>GET  /getAll</b> :Obtener todos los pedidos de un proyecto</pre>
     * @return ResponseEntity<List<PedidoDTO>>(pedidoList, HttpStatus.OK) si todos pedidos recuperados tienen
     * el formato adecuado
     * ResponseEntity<>(pedidoDTOList, HttpStatus.PARTIAL_CONTENT) si algun pedido recuperado,
     * no tienen el formato adecuado, se devolverán solo los correctos.
     * @param idPro Long id del proyecto del que se quieran obtener sus pedidos
     */
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "')")
    @RequestMapping(value = "/getAll",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PedidoDTO>> getAllPedidos(@NotNull @RequestParam("idPro") Long idPro) {
      return pedidosProyectoService.getAllPedidos(idPro);
    }

    /**Responde si un proyecto tiene algún pedido
     */
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "')")
    @RequestMapping(value = "/hasPedidos",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Long>> tienePedidos() {
        log.info("es.futurespace.intranet.controller.GestionProyectos.PedidoResource.tienePedidos");
       return new ResponseEntity<>( pedidosProyectoService.tienePedidos(),HttpStatus.OK);
    }

    /**
     * <pre><b>POST  /save</b> :Guarda un pedido.
     * <i>URL: /api/pedido/save</i></pre>
     * @return <p>200, si se ha guardado correctamente</p>
     * <p>400, si no se encuentra algún objeto necesario</p>
     * <p>401, si el empleado que trata de subir el fichero del pedido no es es responsable comercial o admin</p>
     * <p>403, si el empleado que trata de subir el fichero del pedido está dado de baja en la empresa</p>
     * <p>406, si el proyecto indicado no está activo o no admite pedidos</p>
     * <p>409, si se ha encontrado algun error durante el guardado;</p>
     * <p>412, si el proyecto no admite pedidos por estár caducado</p>
     * <p>500, EOC</p>
     */
    @RequestMapping(value = "/save", headers = ("content-type=multipart/form-data;boundary=gc0p4Jq0M2Yt08jU534c0p"),
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
    public ResponseEntity<Void> savePedido(HttpServletRequest request,
                                           HttpServletResponse response) {
     return pedidosProyectoService.savePedido(request, response);
    }

    /**
     * <pre><b>PUT  /update</b> :Actualiza un pedido.
     * <i>URL: /api/pedido/update</i></pre>
     *
     * @return @return <p>200, si se ha guardado correctamente</p>
     * <p>400, si no se encuentra algún objeto necesario</p>
     * <p>403, si el empleado que trata de subir el fichero del pedido está dado de baja en la empresa</p>
     * <p>409, si se ha encontrado algun error durante el guardado</p>
     */
    @RequestMapping(value = "/update", headers = ("content-type=multipart/form-data;boundary=gc0p4Jq0M2Yt08jU534c0p"),
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.DIRECTOR + "')")
    public ResponseEntity<Void> updatePedido(HttpServletRequest request,
                                             HttpServletResponse response) {
        return pedidosProyectoService.updatePedido(request,response);
    }

}
