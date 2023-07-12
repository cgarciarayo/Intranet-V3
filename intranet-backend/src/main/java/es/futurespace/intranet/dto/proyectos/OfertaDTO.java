package es.futurespace.intranet.dto.proyectos;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OfertaDTO {

    @NotNull
    private Integer idOferta;
    @NotNull
    private Integer numeroOferta;
    @NotNull
    private Integer numeroVersion;
    @NotNull
    private Integer numeroRevision;
    @NotNull
    private Integer idEstadoOferta;
    @NotNull
    private Integer idResponsableComercial;
    @NotNull
    private Integer idProyecto;
    @NotBlank
    private String autor;
}
