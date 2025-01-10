package es.futurespace.intranet.dto.mantenimiento;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class DomicilioEmpleadoEmailDTO {
    String direccion;
    String pais;
    String codigoPostal;
    String provincia;
    String localidad;

    public DomicilioEmpleadoEmailDTO(String direccion, String pais, String codigoPostal, String provincia, String localidad) {
        this.direccion = direccion;
        this.pais = pais;
        this.codigoPostal = codigoPostal;
        this.provincia = provincia;
        this.localidad = localidad;
    }
    public DomicilioEmpleadoEmailDTO(){};
}
