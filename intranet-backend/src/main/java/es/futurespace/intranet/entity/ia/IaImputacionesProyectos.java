package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Entity
@Data
@Table(name = "IA_IMPUTACIONES_PROYECTO")
public class IaImputacionesProyectos implements Serializable {

    @Id
    @Column(name = "idImputacionProyecto", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idImputacionProyecto;


    @Column(name = "idPeriodoImputacion", nullable = false)
    private Integer idPeriodoImputacion;

    @ManyToOne
    @JoinColumn(name = "idPeriodoImputacion", referencedColumnName = "idPeriodoImputacion", insertable = false, updatable = false)
    private IaPeriodoImputaciones periodoImputacion;

    @Column(name = "idProyecto", nullable = false)
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name = "idProyecto", referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column(name = "idTipoActividad", nullable = false)
    private Integer idTipoActividad;

    @ManyToOne
    @JoinColumn(name = "idTipoActividad", referencedColumnName = "idTipoActividad", insertable = false, updatable = false)
    private CtTiposActividad tipoActividad;

    @Column(name = "idEstadoImputacion", nullable = false)
    private Integer idEstadoImputacion;

    @ManyToOne
    @JoinColumn(name = "idEstadoImputacion", referencedColumnName = "idEstadoImputacion", insertable = false, updatable = false)
    private CtEstadosImputaciones estadoImputacion;

    @Column(name = "observaciones")
    private String observaciones;

    @Column(name = "idCiaValidador")
    private Integer idCiaValidador;

    @ManyToOne
    @JoinColumn(name = "idCiaValidador", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados validador;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaAlta", nullable = false)
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;


    /**
     * contructor por defecto
     **/
    public IaImputacionesProyectos() {

    }

    public IaImputacionesProyectos(Integer idImputacionProyecto, PrProyectos proyecto, CtTiposActividad tipoActividad, CtEstadosImputaciones estadoImputacion) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.proyecto = proyecto;
        this.tipoActividad = tipoActividad;
        this.estadoImputacion = estadoImputacion;
    }

    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idProyecto, Integer idTipoActividad, CtEstadosImputaciones estadoImputacion) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idProyecto = idProyecto;
        this.idTipoActividad = idTipoActividad;
        this.estadoImputacion = estadoImputacion;
    }

    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idProyecto, CtTiposActividad tipoActividad, CtEstadosImputaciones estadoImputacion) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idProyecto = idProyecto;
        this.tipoActividad = tipoActividad;
        this.estadoImputacion = estadoImputacion;
    }

    /**
     * contructor con parametros
     **/
    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idPeriodoImputacion, IaPeriodoImputaciones periodoImputacion, Integer idProyecto, PrProyectos proyecto, Integer idTipoActividad, CtTiposActividad tipoActividad, Integer idEstadoImputacion, CtEstadosImputaciones estadoImputacion, String observaciones, Integer idCiaValidador, EmEmpleados validador, Integer idCiaUsuarioAlta, Date fechaAlta, Integer idCiaUsuarioModi, Date fechaModi) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.periodoImputacion = periodoImputacion;
        this.idProyecto = idProyecto;
        this.proyecto = proyecto;
        this.idTipoActividad = idTipoActividad;
        this.tipoActividad = tipoActividad;
        this.idEstadoImputacion = idEstadoImputacion;
        this.estadoImputacion = estadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
        this.validador = validador;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaModi = fechaModi;
    }

    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idPeriodoImputacion, IaPeriodoImputaciones periodoImputacion,
       Integer idProyecto, PrProyectos proyecto, Integer idTipoActividad, CtTiposActividad tipoActividad, Integer idEstadoImputacion,
       CtEstadosImputaciones estadoImputacion, String observaciones, Integer idCiaValidador) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.periodoImputacion = periodoImputacion;
        this.idProyecto = idProyecto;
        this.proyecto = proyecto;
        this.idTipoActividad = idTipoActividad;
        this.tipoActividad = tipoActividad;
        this.idEstadoImputacion = idEstadoImputacion;
        this.estadoImputacion = estadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
    }
}