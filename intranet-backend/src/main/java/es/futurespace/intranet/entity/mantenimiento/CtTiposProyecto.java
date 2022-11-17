package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Data
@Table(name="CT_TIPOS_PROYECTO")
public class CtTiposProyecto {

    @Id
    @Column(name="idTipoProyecto")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idTipoProyecto;

    @Column(name="nombre", nullable = false, length = 50)
    @Type(type = "string")
    private String nombre;

    @Column(name="fechaAlta")
    private Date fechaAlta;

    @Column(name="idCiaUsuarioAlta", nullable = false)

    private Integer idCiaUsuarioAlta;

    @Column(name="fechaModi")
    private Date fechaModi;

    @Column(name="idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name="fechaBaja")
    private Date fechaBaja;

    @Column(name="idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    public CtTiposProyecto(){
    }


    public CtTiposProyecto(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public CtTiposProyecto(CtTiposProyecto ctTiposProyecto) {
        this.idTipoProyecto = ctTiposProyecto.idTipoProyecto;
        this.nombre = ctTiposProyecto.nombre;
        this.fechaAlta = ctTiposProyecto.fechaAlta;
        this.idCiaUsuarioAlta = ctTiposProyecto.idCiaUsuarioAlta;
        this.fechaModi = ctTiposProyecto.fechaModi;
        this.idCiaUsuarioModi = ctTiposProyecto.idCiaUsuarioModi;
        this.fechaBaja = ctTiposProyecto.fechaBaja;
        this.idCiaUsuarioBaja = ctTiposProyecto.idCiaUsuarioBaja;
    }
}
