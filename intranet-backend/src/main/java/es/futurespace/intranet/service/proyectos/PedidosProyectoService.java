package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface PedidosProyectoService {

    //Método para dar de alta pedidos
    PrPedidos createPedido(PedidoDTO pedido, MultipartFile file, String userLoggedIn) throws IntranetException;

    //Método para dar de alta multiples pedidos
    List<PrPedidos> createPedidos(List<PrPedidos> pedidosList, String userLoggedIn) throws IntranetException;

    // Método para actualizar los pedidos relativos a un proyecto
    void updatePedido(PedidoDTO pedido, MultipartFile file, String userLoggedIn) throws IntranetException;

    // Método para activar los pedidos relativos a un proyecto
    void activarPedido(int idPedido, String userLoggedIn) throws IntranetException;

    // Método para eliminar un pedido
    void deletePedido(Integer idPedido, String userLoggedIn) throws IntranetException;

    // Método para eliminar una lista de pedidos de la BBDD
    void deletePedidos(List<Integer> idPedidosList, String userLoggedIn) throws IntranetException;

    // Método que devuelve el pedido para un proyecto
    PrPedidos getPedido(Integer id, String userLoggedIn);

    // Devuelve todos los pedidos de un proyecto
    List<PrPedidos> getAllPedidos(Integer idProyecto, String userLoggedIn);

    // Método que devuelve el path adaptado al pedido
    String parseUrl(PrPedidos pedido);

    // Sube un fichero a un determinado directorio
    String subidaNombreFicheroGuardado(MultipartFile multipartFile) throws IOException;

    // Descarga un fichero de un determinado directorio
    Resource descargaFicheroPedido(Integer idPedido,  String userLoggedIn) throws IntranetException;
}
