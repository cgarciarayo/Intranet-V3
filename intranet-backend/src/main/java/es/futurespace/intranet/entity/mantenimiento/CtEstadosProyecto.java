package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_ESTADOS_PROYECTO")
@Data
public class CtEstadosProyecto {

    @Id
    @Type(type = "integer")
    @Column(name = "idEstadoProyecto", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoProyecto;

    @Type(type = "string")
    @Column(name = "nombre", length = 50,nullable = false)
    private String nombre;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta",nullable = false,updatable = false,insertable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi",nullable = false,insertable = false,updatable = false)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;
}
