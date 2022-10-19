package es.futurespace.intranet.service.proyectos;
import es.futurespace.intranet.dto.proyectos.PedidoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;

public interface PedidosProyectoService {

    // Método que realiza el control de pedidos de un proyecto para guardar, modificar y/o eliminar
    void controlPedidos(List<PedidoDTO> pedidosNuevos, List<PedidoDTO> pedidosModificados,
                        List<Integer> pedidosEliminados, Integer idProyecto) throws Exception;
    // Método para guardar los pedidos correspondientes a un proyecto
    void savePedido(List<PedidoDTO> savePedidosDTO, Integer idProyecto, String userLoggedin) throws Exception;

    // Método para controlar los errores producidos en los métodos relativos a Pedidos
    void controlErrores(String userLoggedIn, Integer idProyecto) throws Exception;

    //Método para dar de alta pedidos
    PrPedidos createPedido(PrPedidos pedido, String userLoggedIn) throws Exception;

    //Método para dar de alta multiples pedidos
    List<PrPedidos> createPedidos(List<PrPedidos> pedidosList, String userLoggedIn) throws Exception;

    // Método para actualizar los pedidos relativos a un proyecto
    PrPedidos updatePedido(PrPedidos pedido, String userLoggedIn) throws Exception;

    // Método para borrar los pedidos a eliminar
    void deleteAllPedidos(List<Integer> listaIds, String userLoggedIn) throws Exception;

    // Método para eliminar un pedido
    void deletePedido(int idPedido, String userLoggedIn) throws Exception;

    // Método para eliminar una lista de pedidos de la BBDD
    void deletePedidos(List<Integer> idPedidosList, String userLoggedIn) throws Exception;

    // Generalización de guardar un pedido
    void saveAndFlush(PrPedidos prPedidosGuardado) throws Exception;

    // Método para comprobar que el usuario logeado tiene autorización para subir pedidos
    boolean tieneAutorizacionParaSubirPedido(EmEmpleados empleadoPeticion, Integer idProyecto);

    // Método que devuelve el pedido para un proyecto
    PrPedidos getPedido(Integer id, String userLoggedIn);

    // Devuelve todos los pedidos de un proyecto
    List<PrPedidos> getAllPedidos(Integer idProyecto, String userLoggedIn);

    // Método que devuelve el path adaptado al pedido
    String parseUrl(PrPedidos pedido);

    // Sube un fichero a un determinado directorio
    String subidaNombreFicheroGuardado(MultipartFile multipartFile) throws IOException ;

    // Descarga un fichero de un determinado directorio
    Resource descargaFicheroGuardadPorNombre(String nombreFichero) throws IOException;
}
