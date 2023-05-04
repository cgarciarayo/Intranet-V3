package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_TIPOS_CLIENTE")
@Data
public class CtTiposCliente {

    @Id
    @Column(name = "idTipoCliente", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Type(type = "integer")
    private Integer idTipoCliente;

    @Column(name = "nombre", nullable = false)
    @Type(type = "string")
    private String nombre; //TODO: Not nullable en bbdd
    //TODO: Not nullable en bbdd
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta", nullable = false)
    private Date fechaAlta = new Date(System.currentTimeMillis());

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;
}
