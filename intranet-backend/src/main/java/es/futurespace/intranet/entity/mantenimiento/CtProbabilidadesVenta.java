package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_PROBABILIDADES_VENTA")
@Data
public class CtProbabilidadesVenta {

    @Id
    @Column(name = "idProbabilidadesVenta")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idProbabilidadesVenta;

    @Column(name = "probabilidad", nullable = false)
    private Integer probabilidad;

    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi",nullable = false,insertable = false,updatable = false)
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    //@Type(type = "string")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;
}
