package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;

@Entity
@Table(name = "CT_LINEAS_NEGOCIO")
@Data
public class CtLineasNegocio {

    @Id
    @Column(name = "idLineasNegocio", length = 5, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idLineaNegocio;

    @Type(type = "string")
    @Column(name = "lineaNegocio", length = 50, nullable = false)
    private String lineaNegocio;

    @Type(type = "int")
    @Column(name = "idUnidadEjecucion", length = 5, nullable = false)
    private Integer idUnidadEjecucion;

    @Type(type = "boolean")
    @Column(name = "activo", length = 1, nullable = false)
    private Boolean activo;
}