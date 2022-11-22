package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.util.List;

@Data
public class ImputacionesMesDTO {

    private String month;

    private Integer year;

    private List<ImputacionesEstadoYTotalDTO> imputaciones;
}
