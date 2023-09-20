package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;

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
}