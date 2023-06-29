package es.futurespace.intranet.dto.proyectos;

import lombok.Data;

@Data
public class OfertaDTO {

    private Integer idOferta;

    private Integer numeroOferta;

    private Integer numeroVersion;

    private Integer numeroRevision;

    private Integer idEstadoOferta;

    private Integer idResponsableComercial;

    private Integer idProyecto;

    private String autor;
}
