package es.futurespace.intranet.dto.mantenimiento;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class ApiCtEstadosOfertaDTO {
    String nombre;

    Date fechaAlta;
    
    Integer idCiaUsuarioAlta;

    Date fechaModi;

    Integer idCiaUsuarioModi;

    Date fechaBaja;

    Integer idCiaUsuarioBaja;
}
