package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_UNIDADES_EJECUCION")
@Data
public class CtUnidadesEjecucion {

    @Id
    @Column(name = "idUnidadEjecucion", length = 5, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUnidadEjecucion;

    @Type(type = "string")
    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

    @Column(name = "idCiaDirector", length = 11, nullable = false)
    private Integer idCiaDirector;

    @Column(name = "idCiaPM", length = 11)
    private Integer idCiaPM;

    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", length = 11, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 11)
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja", length = 11)
    private Integer idCiaUsuarioBaja;
}