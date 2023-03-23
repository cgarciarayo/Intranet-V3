package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.io.Serializable;

@Data
public class IaImputacionesHorasDTO implements Serializable {

    private Integer idImputacionesHoras;

    private Float horas;
}
