package es.futurespace.intranet.dto.proyectos;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ClienteLimitedDTO {

    Integer idCliente;

    String nombre;

    String cif;

    String pais;

    public ClienteLimitedDTO(Integer idCliente, String nombre, String cif, String pais) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.cif = cif;
        this.pais = pais;
    }
}
