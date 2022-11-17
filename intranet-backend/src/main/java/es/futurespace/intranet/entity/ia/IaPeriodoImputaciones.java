package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Entity
@Data
@Table(name = "IA_PERIODO_IMPUTACIONES")
public class IaPeriodoImputaciones implements Serializable {

    @Id
    @Column(name = "idPeriodoImputacion", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPeriodoImputacion;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @Column(name = "fechaInicio", nullable = false)
    private Date fechaInicio;

    @Column(name = "fechaFin", nullable = false)
    private Date fechaFin;

    @ManyToOne
    @JoinColumn(name = "idEstadoImputacion", referencedColumnName = "idEstadoImputacion", insertable = false, updatable = false)
    private CtEstadosImputaciones estadoImputacion;

    @Column(name = "idEstadoImputacion")
    private Integer idEstadoImputacion;

    @Column(name = "observaciones")
    private String observaciones;

    @ManyToOne
    @JoinColumn(name = "idCiaValidador", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados validador;

    @Column(name = "idCiaValidador")
    private Integer idCiaValidador;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaAlta", nullable = false)
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    public IaPeriodoImputaciones() {
    }

    public IaPeriodoImputaciones(Integer idPeriodoImputacion, CtEstadosImputaciones estadoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.estadoImputacion = estadoImputacion;
    }

    public IaPeriodoImputaciones(Integer idPeriodoImputacion, EmEmpleados empleado, Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, CtEstadosImputaciones estadoImputacion, Integer idEstadoImputacion, String observaciones, Integer idCiaValidador, Integer idCiaUsuarioAlta, java.util.Date fechaAlta, Integer idCiaUsuarioModi, java.util.Date fechaModi) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.empleado = empleado;
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estadoImputacion = estadoImputacion;
        this.idEstadoImputacion = idEstadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaModi = fechaModi;
    }

}
