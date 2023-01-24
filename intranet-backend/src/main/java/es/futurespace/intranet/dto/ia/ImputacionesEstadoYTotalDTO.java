package es.futurespace.intranet.dto.ia;

import lombok.Data;

@Data
public class ImputacionesEstadoYTotalDTO {

    private String estado;

    private Float totalHoras;

    public ImputacionesEstadoYTotalDTO() {
        this.estado = "Pendiente";
        this.totalHoras = (float) 0;
    }

    public ImputacionesEstadoYTotalDTO(String estado, Float totalHoras) {
        this.estado = estado;
        this.totalHoras = totalHoras;
    }
}
