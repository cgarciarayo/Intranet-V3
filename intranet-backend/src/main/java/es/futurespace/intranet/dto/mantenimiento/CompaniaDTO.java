package es.futurespace.intranet.dto.mantenimiento;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class CompaniaDTO {

    Integer idCompania;
    String nombre;
    String cif;
    String pais;


    public CompaniaDTO() {
    }

    public CompaniaDTO(Integer idCompania, String nombre) {
        this.idCompania = idCompania;
        this.nombre = nombre;
    }
}
