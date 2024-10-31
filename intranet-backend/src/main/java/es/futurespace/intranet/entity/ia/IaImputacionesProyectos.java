package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "IA_IMPUTACIONES_PROYECTO")
@Data
@NoArgsConstructor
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

    @Setter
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

    @Column(name = "fechaAlta", nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaModi",insertable = false,updatable = false)
    private Date fechaModi;

    /**
     * Instancia un nuevo objeto de tipo IaImputacionesProyectos con los siguientes parámetros:
     *
     * @param idImputacionProyecto el id de imputación del proyecto
     * @param idProyecto           el id del proyecto
     * @param idTipoActividad      el id del tipo de actividad
     * @param estadoImputacion     el estado de imputación
     */
    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idProyecto, Integer idTipoActividad, CtEstadosImputaciones estadoImputacion) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idProyecto = idProyecto;
        this.idTipoActividad = idTipoActividad;
        this.estadoImputacion = estadoImputacion;
    }

    /**
     * Instancia un nuevo objeto de tipo IaImputacionesProyectos con los siguientes parámetros:
     *
     * @param idImputacionProyecto el id de imputación del proyecto
     * @param idProyecto           el id del proyecto
     * @param tipoActividad        el tipo de actividad
     * @param estadoImputacion     el estado de imputación
     */
    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idProyecto, CtTiposActividad tipoActividad, CtEstadosImputaciones estadoImputacion) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idProyecto = idProyecto;
        this.tipoActividad = tipoActividad;
        this.estadoImputacion = estadoImputacion;
    }

    public void setProyectoId(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }
}
