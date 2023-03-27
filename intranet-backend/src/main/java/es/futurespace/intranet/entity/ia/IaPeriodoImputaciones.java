package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "IA_PERIODO_IMPUTACIONES")
@Data
@NoArgsConstructor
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
    private java.sql.Date fechaInicio;

    @Column(name = "fechaFin", nullable = false)
    private java.sql.Date fechaFin;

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
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaModi")
    private Date fechaModi;

    /**
     * Instancia un nuevo objeto de tipo IaPeriodoImputaciones con los siguientes parámetros:
     *
     * @param idPeriodoImputacion el id del periodo de imputación
     * @param estadoImputacion    el estado de imputación
     */
    public IaPeriodoImputaciones(Integer idPeriodoImputacion, CtEstadosImputaciones estadoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.estadoImputacion = estadoImputacion;
    }
}
