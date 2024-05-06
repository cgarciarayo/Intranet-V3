package es.futurespace.intranet.dto.ia;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.sql.Date;
import java.util.List;

@Data
@NoArgsConstructor
public class ImputacionActividadDTO {

    @NotNull
    private Integer idCiaEmpleado;

    private Date fechaInicio;

    private Date fechaFin;
    @NotNull
    private Integer idEstado;

    private List<ImputacionDTO> imputaciones;

    public ImputacionActividadDTO(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Integer idEstado, List<ImputacionDTO> imputaciones) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idEstado = idEstado;
        this.imputaciones = imputaciones;
    }
}
