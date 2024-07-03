package es.futurespace.intranet.dto.mantenimiento;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.sql.Date;
import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LineasNegocioDTO {

    private Integer idLineaNegocio;

    private String lineaNegocio;

    private Boolean activo;

    private Integer idUnidadEjecucion;

    private String unidadEjecucion;

    private Integer idCiaUsuarioAlta;

    private Object fechaAlta;

    private Object fechaBaja;

    private Integer idCiaUsuarioModi;

    private Integer idCiaUsuarioBaja;

}
