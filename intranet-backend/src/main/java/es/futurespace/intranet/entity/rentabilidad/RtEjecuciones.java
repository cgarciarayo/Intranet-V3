package es.futurespace.intranet.entity.rentabilidad;


import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;


@Entity
@Data
@Table(name="RT_EJECUCIONES")

public class RtEjecuciones {

    @Id
    @Column(name = "idEjecucion")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEjecucion;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @OneToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "idProyecto",insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column(name = "idTipoCalculoRentabilidad")
    private Integer idTipoCalculoRentabilidad;

    @ManyToOne
    @JoinColumn(name="idTipoCalculoRentabilidad",
            referencedColumnName = "idTipoCalculoRentabilidad",insertable = false,updatable = false)
    private CtTipoCalculoRentabilidad tipoCalculoRentabilidad;

    @Column(name = "mes")
    private java.sql.Date mes;

    @Column(name = "valor", scale = 9,precision = 2)
    private Double valor;

    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    /**Constructor por defecto**/
    public RtEjecuciones() {
    }
    /**Constructor con parámetros**/
    public RtEjecuciones(Integer idEjecucion, Integer idProyecto, PrProyectos proyecto,
                         Integer idTipoCalculoRentabilidad, CtTipoCalculoRentabilidad tipoCalculoRentabilidad,
                         java.sql.Date mes, Double valor, Date fechaAlta, Integer idCiaUsuarioAlta,
                         Date fechaModi, Integer idCiaUsuarioModi) {
        this.idEjecucion = idEjecucion;
        this.idProyecto = idProyecto;
        this.proyecto = proyecto;
        this.idTipoCalculoRentabilidad = idTipoCalculoRentabilidad;
        this.tipoCalculoRentabilidad = tipoCalculoRentabilidad;
        this.mes = mes;
        this.valor = valor;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

}