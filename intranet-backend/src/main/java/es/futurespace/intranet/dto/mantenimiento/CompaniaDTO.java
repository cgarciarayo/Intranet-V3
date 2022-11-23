package es.futurespace.intranet.dto.mantenimiento;

import lombok.Data;

@Data
public class CompaniaDTO {

    Integer idCompania;
    String nombre;
    String cif;
    String pais;
    String sector;

    public CompaniaDTO() {
    }

    public CompaniaDTO(Integer idCompania, String nombre, String cif, String pais, String sector) {
        this.idCompania = idCompania;
        this.nombre = nombre;
        this.cif = cif;
        this.pais = pais;
        this.sector = sector;
    }
}
