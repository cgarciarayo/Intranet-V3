package es.futurespace.intranet.dto.rentabilidad;

import java.time.LocalDateTime;

public interface RentabilidadHistorico {
    Float getValorOferta();
    Float getRentInicial();
    LocalDateTime getFechaModi();
    Integer getIdCiaUsuarioModi();
    Integer getIdCiaUsuarioAlta();
    LocalDateTime getFechaAlta();

}
