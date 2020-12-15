package es.futurespace.intranet.service.proyectos;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.proyectos.Pedido;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * Interfaz que implementa los metodos para el control de los ficheros de pedido desde el panel de proyecto
 * */
public interface PedidosProyectoService {

    /**
     *  Metodo para el control de los pedidos al guardar o editar el proyecto
     * */
    void controlPedidos(PanelProyectoDTO proyectoDTO) throws Exception;

    /**
     * Generalización de guardar un pedido.
     * @param pedidoGuardado Pedido que se desee guardar
     */
    void saveAndFlush(Pedido pedidoGuardado) throws Exception;

    /**
     *  Meotodo que comprueba si el usuario logeado puede subir pedido
     * @param idProyecto - id del proyecto
     * @return - devuelve si tiene permisos o no
     */
    Boolean puedeSubirPedido(Integer idProyecto);

    /**
     * Metodo que devuelve el pedido para un proyecto
     * @param id - id del proyecto
     * @return - Devuelve un bean PedidoDTO
     */
    ResponseEntity<PedidoDTO> getPedido(Long id);

    /**
     * <pre><b>GET  /getAll</b> :Obtener todos los pedidos de un proyecto</pre>
     * @return ResponseEntity<List<PedidoDTO>>(pedidoList, HttpStatus.OK) si todos pedidos recuperados tienen
     * el formato adecuado
     * ResponseEntity<>(pedidoDTOList, HttpStatus.PARTIAL_CONTENT) si algun pedido recuperado,
     * no tienen el formato adecuado, se devolverán solo los correctos.
     * @param idPro Long id del proyecto del que se quieran obtener sus pedidos
     */
    ResponseEntity<List<PedidoDTO>> getAllPedidos(Long idPro);

    /**
     * Devuelve una lista de ids de proyectos que contienen pedidos
     * */
    List<Long> tienePedidos();

    /**
     * Guardar el fichero del pedido en la maquina
     * */
    ResponseEntity<Void> savePedido(HttpServletRequest request,
                                    HttpServletResponse response);
    /**
     * Metodo para actualizar el fichero de pedido en la maquina
     * */
    ResponseEntity<Void> updatePedido(HttpServletRequest request,
                                      HttpServletResponse response);


}
