package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_ESTADOS_OFERTA")
@Data
public class CtEstadosOferta {

    @Id
    @Column(name = "idEstadoOferta")
    @Type(type = "integer")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoOferta;

    @Column(name = "nombre", length = 50, nullable = false)
    @Type(type = "string")
    private String nombre; //TODO: Not nullable en bbdd

    @Column(name = "fechaAlta")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta; //TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioAlta", length = 11, nullable = false)
    @Type(type = "integer")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 11)
    @Type(type = "integer")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja", length = 11)
    @Type(type = "integer")
    private Integer idCiaUsuarioBaja;
}

