package es.futurespace.intranet.dto.solicitudes;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class DomicilioDTO {

    private Integer idDomicilio;

    private Integer idCiaEmpleado;

    private String direccion;

    private String codigoPostal;

    private Date fechaInicio;

    private Date fechaFin;

    private Integer idPais;

    private Integer idProvincia;

    private Integer idTipoDomicilio;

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
