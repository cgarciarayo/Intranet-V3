package es.futurespace.intranet.dto.solicitudes;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.sql.Date;

@Data
@NoArgsConstructor
public class DomicilioDTO {

    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idDomicilio;
    @NotNull(message = LogConstants.LOG_VALIDATEIDCIAEMPLEADO)
    private Integer idCiaEmpleado;
    @NotBlank

    private String direccion;
    @NotBlank
    private String codigoPostal;

    private Date fechaInicio;

    private Date fechaFin;
    @NotNull
    private Integer idPais;
    private Integer idProvincia;
    @NotNull
    private Integer idTipoDomicilio;
    @NotBlank
    private String localidad;

    public DomicilioDTO(Integer idDomicilio, Integer idCiaEmpleado, String direccion, String codigoPostal,
                        Date fechaInicio, Date fechaFin, Integer idPais, Integer idProvincia, Integer idTipoDomicilio,
                        String localidad) {

        this.idDomicilio = idDomicilio;
        this.idCiaEmpleado = idCiaEmpleado;
        this.direccion = direccion;
        this.codigoPostal = codigoPostal;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idPais = idPais;
        this.idProvincia = idProvincia;
        this.idTipoDomicilio = idTipoDomicilio;
        this.localidad = localidad;
    }
}
