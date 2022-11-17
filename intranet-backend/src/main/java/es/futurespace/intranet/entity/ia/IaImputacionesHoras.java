package es.futurespace.intranet.entity.ia;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Entity
@Data
@Table(name = "IA_IMPUTACIONES_HORAS")
public class IaImputacionesHoras implements Serializable {

    @Id
    @Column(name = "idImputacion", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idImputacion;

    @ManyToOne
    @JoinColumn(name = "idImputacionProyecto", referencedColumnName = "idImputacionProyecto", insertable = false, updatable = false)
    private IaImputacionesProyectos imputacionProyecto;

    @Column(name = "idImputacionProyecto", nullable = false)
    private Integer idImputacionProyecto;

    @Column(name = "fechaImputacion", nullable = false)
    private java.sql.Date fechaImputacion;

    @Column(name = "horasImputadas", nullable = false)
    private Float horasImputadas;

    @Column(name = "fechaAlta", nullable = false)
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;


    public IaImputacionesHoras() {
    }

    public IaImputacionesHoras(Integer idImputacion, Float horasImputadas) {
        this.idImputacion = idImputacion;
        this.horasImputadas = horasImputadas;
    }

    public IaImputacionesHoras(Integer idImputacion, Integer idImputacionProyecto, Float horasImputadas) {
        this.idImputacion = idImputacion;
        this.idImputacionProyecto = idImputacionProyecto;
        this.horasImputadas = horasImputadas;
    }

    public IaImputacionesHoras(Integer idImputacion, IaImputacionesProyectos imputacionProyecto, Integer idImputacionProyecto,
                   java.sql.Date fechaImputacion, Float horasImputadas, Integer idPeriodoImputacion) {
        this.idImputacion = idImputacion;
        this.imputacionProyecto = imputacionProyecto;
        this.idImputacionProyecto = idImputacionProyecto;
        this.fechaImputacion = fechaImputacion;
        this.horasImputadas = horasImputadas;
    }


}
