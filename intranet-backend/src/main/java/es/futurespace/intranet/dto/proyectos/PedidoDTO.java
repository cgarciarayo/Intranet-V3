package es.futurespace.intranet.dto.proyectos;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class PedidoDTO {

    @NotNull
    private Integer idPedido;
    @NotNull
    private Integer idProyecto;


    public Integer getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(Integer idPedido) {
        this.idPedido = idPedido;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }
}
