package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_SECTORES")
@Data
public class CtSectores {

    @Id
    @Type(type = "integer")
    @Column(name = "idSector", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSector;

    @Type(type = "string")
    @Column(name = "nombre", length = 50)
    private String nombre;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta")
    private Date fechaAlta; //TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta; //TODO: Not nullable en bbdd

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
