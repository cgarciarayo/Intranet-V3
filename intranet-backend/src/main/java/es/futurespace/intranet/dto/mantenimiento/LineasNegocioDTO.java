package es.futurespace.intranet.dto.mantenimiento;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LineasNegocioDTO {

    @Getter @Setter private Integer idLineasNegocio;

    @Getter @Setter private String lineaNegocio;

    @Getter @Setter private Boolean activo;

    @Getter @Setter private Integer idUnidadEjecucion;

    @Getter @Setter private String unidadEjecucion;

}
