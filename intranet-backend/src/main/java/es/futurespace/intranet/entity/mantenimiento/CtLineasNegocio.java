package es.futurespace.intranet.entity.mantenimiento;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "CT_LINEAS_NEGOCIO")
@Data
public class CtLineasNegocio {

    @Id
    @Column(name = "idLineasNegocio", length = 5, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idLineaNegocio;

    
    @Column(name = "lineaNegocio", length = 50, nullable = false)
    private String lineaNegocio;

    @Column(name = "idUnidadEjecucion", length = 5, nullable = false)
    private Integer idUnidadEjecucion;

    @Column(name = "activo", length = 1, nullable = false)
    private Boolean activo;
}