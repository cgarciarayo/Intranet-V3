package es.futurespace.intranet.dto.proyectos;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PedidoDTO {

    @NotNull
    private Integer idPedido;

    @NotNull
    private Integer idProyecto;

}
