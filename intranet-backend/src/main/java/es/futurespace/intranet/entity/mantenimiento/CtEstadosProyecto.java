package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Data
@Table(name = "CT_ESTADOS_PROYECTO")
public class CtEstadosProyecto {

    @Id
    @Type(type = "integer")
    @Column(name = "idEstadoProyecto", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoProyecto;

    @Type(type = "string")
    @Column(name = "nombre", length = 50)
    private String nombre;

     @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    public CtEstadosProyecto() { }

    public CtEstadosProyecto(Integer idEstadoProyecto, String nombre, Date fechaAlta, Integer idCiaUsuarioAlta,
                             Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
        super();
        this.idEstadoProyecto = idEstadoProyecto;
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public CtEstadosProyecto(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta,
                      Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
        super();
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public CtEstadosProyecto(CtEstadosProyecto ctEstadosProyecto) {
        this.idEstadoProyecto = ctEstadosProyecto.idEstadoProyecto;
        this.nombre = ctEstadosProyecto.nombre;
        this.fechaAlta = ctEstadosProyecto.fechaAlta;
        this.idCiaUsuarioAlta = ctEstadosProyecto.idCiaUsuarioAlta;
        this.fechaModi = ctEstadosProyecto.fechaModi;
        this.idCiaUsuarioModi = ctEstadosProyecto.idCiaUsuarioModi;
        this.fechaBaja = ctEstadosProyecto.fechaBaja;
        this.idCiaUsuarioBaja = ctEstadosProyecto.idCiaUsuarioBaja;
    }

    public CtEstadosProyecto(Integer idEstadoProyecto, String nombre){
        this.idEstadoProyecto = idEstadoProyecto;
        this.nombre = nombre;
    }


}
