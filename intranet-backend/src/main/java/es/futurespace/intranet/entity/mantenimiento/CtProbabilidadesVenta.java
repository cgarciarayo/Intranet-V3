package es.futurespace.intranet.entity.mantenimiento;


import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Data
@Table(name="CT_PROBABILIDADES_VENTA")
public class CtProbabilidadesVenta {
    @Id
    @Column(name="idProbabilidadesVenta")
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idProbabilidadesVenta;

    @Column(name="probabilidad", nullable = false)
    private Integer probabilidad;

    @Column(name="fechaAlta")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta;

    @Column(name="idCiaUsuarioAlta", nullable = false)

    private Integer idCiaUsuarioAlta;

    @Column(name="fechaModi")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Column(name="idCiaUsuarioModi")
    //@Type(type = "string")
    private Integer idCiaUsuarioModi;

    @Column(name="fechaBaja")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaBaja;

    @Column(name="idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    public CtProbabilidadesVenta(){}

    public CtProbabilidadesVenta(CtProbabilidadesVenta ctTiposProyecto) {
        this.idProbabilidadesVenta = ctTiposProyecto.idProbabilidadesVenta;
        this.probabilidad = ctTiposProyecto.probabilidad;
        this.fechaAlta = ctTiposProyecto.fechaAlta;
        this.idCiaUsuarioAlta = ctTiposProyecto.idCiaUsuarioAlta;
        this.fechaModi = ctTiposProyecto.fechaModi;
        this.idCiaUsuarioModi = ctTiposProyecto.idCiaUsuarioModi;
        this.fechaBaja = ctTiposProyecto.fechaBaja;
        this.idCiaUsuarioBaja = ctTiposProyecto.idCiaUsuarioBaja;
    }

}
