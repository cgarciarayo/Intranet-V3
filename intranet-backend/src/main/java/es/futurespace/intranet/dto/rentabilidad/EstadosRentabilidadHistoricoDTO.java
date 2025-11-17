package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

@Data
public class EstadosRentabilidadHistoricoDTO {
    private String valorOferta;
    private String rentabilidadInicial;
    private String fechaModi;
    private String idCiaUsuarioModi;
    private String fechaAlta;
    private String idCiaUsuarioAlta;

}
