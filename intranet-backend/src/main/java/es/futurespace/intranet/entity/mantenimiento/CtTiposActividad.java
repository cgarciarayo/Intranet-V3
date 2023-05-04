package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

/**
 * Entidad de la tabla CT_TIPOS_ACTIVIDAD con sus columnas correspondientes (idTipoActividad, nombre,fechAlta,
 * idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja)
 */
@Entity
@Table(name = "CT_TIPOS_ACTIVIDAD")
@Data
public class CtTiposActividad {

    @Id
    @Column(name = "idTipoActividad", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoActividad;

    @Type(type = "string")
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "fechaAlta")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta; //TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;//TODO: Not nullable en bbdd

    @Column(name = "fechaModi")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

}
