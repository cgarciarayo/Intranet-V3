package es.futurespace.intranet.entity.mantenimiento;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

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

    @Column(name = "idCiaUsuarioAlta", length = 11, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaAlta", nullable = false, insertable = false,updatable = false)
    private LocalDateTime fechaAlta;

    @Column(name = "fechaBaja", nullable = false, insertable = false,updatable = false)
    private Date fechaBaja;

    @Column(name = "fechaModi", nullable = false, insertable = false,updatable = false)
    private LocalDateTime fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 11, nullable = false)
    private Integer idCiaUsuarioModi;

    @Column(name = "idCiaUsuarioBaja", length = 11, nullable = false)
    private Integer idCiaUsuarioBaja;

}