package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_TIPOS_PROYECTO")
@Data
public class CtTiposProyecto {

    @Id
    @Column(name = "idTipoProyecto")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoProyecto;

    @Column(name = "nombre", nullable = false, length = 50)
    @Type(type = "string")
    private String nombre;

    @Column(name = "fechaAlta")
    private Date fechaAlta;//TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;//TODO: Not nullable en bbdd

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;
}
