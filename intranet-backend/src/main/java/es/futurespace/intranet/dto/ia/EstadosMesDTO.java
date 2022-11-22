package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.util.List;

@Data
public class EstadosMesDTO {

    private String month;

    private List<String> estados;

    private List<Float> totalHoras;
}