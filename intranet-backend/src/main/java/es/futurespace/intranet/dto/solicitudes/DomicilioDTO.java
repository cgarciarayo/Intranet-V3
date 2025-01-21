package es.futurespace.intranet.dto.solicitudes;

import es.futurespace.intranet.utils.constants.LogConstants;
import jakarta.persistence.Column;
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

    private String nombreVia;

    private String tipoVia;

    private Integer escalera;

    private Integer piso;

    private String puerta;

    private String bloque;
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

    public DomicilioDTO(Integer idDomicilio, Integer idCiaEmpleado, String codigoPostal,
                        Date fechaInicio, Date fechaFin, Integer idPais, Integer idProvincia, Integer idTipoDomicilio,
                        String localidad) {

        this.idDomicilio = idDomicilio;
        this.idCiaEmpleado = idCiaEmpleado;
        this.codigoPostal = codigoPostal;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idPais = idPais;
        this.idProvincia = idProvincia;
        this.idTipoDomicilio = idTipoDomicilio;
        this.localidad = localidad;
    }

    public DomicilioDTO(Integer idDomicilio, Integer idCiaEmpleado,  String nombreVia, String tipoVia, Integer escalera, Integer piso, String puerta, String bloque, String codigoPostal, Date fechaInicio, Date fechaFin, Integer idPais, Integer idProvincia, Integer idTipoDomicilio, String localidad) {
        this.idDomicilio = idDomicilio;
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombreVia = nombreVia;
        this.tipoVia = tipoVia;
        this.escalera = escalera;
        this.piso = piso;
        this.puerta = puerta;
        this.bloque = bloque;
        this.codigoPostal = codigoPostal;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idPais = idPais;
        this.idProvincia = idProvincia;
        this.idTipoDomicilio = idTipoDomicilio;
        this.localidad = localidad;
    }
}
