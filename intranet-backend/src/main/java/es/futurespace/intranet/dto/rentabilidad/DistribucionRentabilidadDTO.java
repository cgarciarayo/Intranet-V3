package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

import java.util.List;

@Data
public class DistribucionRentabilidadDTO {

    private Integer code;
    private String name;
    private String unitExecution;
    private String developmentType;
    private String client;
    private String fechaInicio;
    private String fechaFin;
    private String fechaGarantia;
    private List<MesEjecucionDTO> months;
}