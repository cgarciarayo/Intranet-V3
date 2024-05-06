package es.futurespace.intranet.entity.ia;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "IA_IMPUTACIONES_HORAS")
@Data
@NoArgsConstructor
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

    @Column(name = "fechaAlta", nullable = false, insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi",insertable = false,updatable = false)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    public IaImputacionesHoras(Integer idImputacion, Integer idImputacionProyecto, Float horasImputadas) {
        this.idImputacion = idImputacion;
        this.idImputacionProyecto = idImputacionProyecto;
        this.horasImputadas = horasImputadas;
    }
}
