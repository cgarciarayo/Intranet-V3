package es.futurespace.intranet.dto.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Esta clase es un DTO para el panel de Gestion de Proyectos > Proyectos (lista de proyectos)
 */
@Data
@NoArgsConstructor
public class GestionProyectosDTO {

    private PrProyectos proyecto;

    boolean tieneEquipoTrabajo;

    boolean tieneOferta;

    boolean tienePedido;

    List<String> estadoOferta;

    String urlUltimaOferta;

    String uriUltimoPedido;

    String idUltimaOferta;

    String idUltimoPedido;

    List<EmEmpleados> empleados;

    public GestionProyectosDTO(PrProyectos proyecto, boolean equipoTrabajo, boolean tieneOferta, boolean tienePedido, List<String> estadoOferta,String urlUltimaOferta, String uriUltimoPedido,
                               String idUltimaOferta, String idUltimoPedido,List<EmEmpleados> empleados) {
        this.proyecto = proyecto;
        this.tieneEquipoTrabajo = equipoTrabajo;
        this.tieneOferta = tieneOferta;
        this.tienePedido = tienePedido;
        this.estadoOferta=estadoOferta;
        this.urlUltimaOferta = urlUltimaOferta;
        this.uriUltimoPedido = uriUltimoPedido;
        this.idUltimaOferta=idUltimaOferta;
        this.idUltimoPedido=idUltimoPedido;
        this.empleados = empleados;
    }

    public GestionProyectosDTO(PrProyectos proyecto, boolean equipoTrabajo, boolean tieneOferta, boolean tienePedido, List<String> estadoOferta,String urlUltimaOferta, String uriUltimoPedido) {
        this.proyecto = proyecto;
        this.tieneEquipoTrabajo = equipoTrabajo;
        this.tieneOferta = tieneOferta;
        this.tienePedido = tienePedido;
        this.estadoOferta=estadoOferta;
        this.urlUltimaOferta = urlUltimaOferta;
        this.uriUltimoPedido = uriUltimoPedido;
    }
}
