package es.futurespace.intranet.dto.proyectos;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

@Data
public class OfertaDTO {

    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idOferta;
    @NotNull(message = LogConstants.LOG_ERROR_NUMEROOFERTA)
    private Integer numeroOferta;
    @NotNull(message = LogConstants.LOG_ERROR_NUMEROVERSION)
    private Integer numeroVersion;
    @NotNull(message = LogConstants.LOG_NUMEROREVISION)
    private Integer numeroRevision;
    @NotNull
    private Integer idEstadoOferta;
    @NotNull
    private Integer idResponsableComercial;
    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idProyecto;
    @NotBlank
    @NotNull
    private String autor;
    @NotNull
    private Date fechaModi;
}
