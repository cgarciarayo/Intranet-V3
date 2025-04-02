package es.futurespace.intranet.dto.mantenimiento;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class DomicilioEmpleadoEmailDTO {

    private String pais;

    private String codigoPostal;

    private String provincia;

    private String localidad;

    private String nombreVia;

    private String tipoVia;

    private String escalera;

    private String piso;

    private String puerta;

    private String bloque;

    private String FechaInicio;

    private String FechaFin;

    public DomicilioEmpleadoEmailDTO(){};
}
