package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_COMPROMISOS")
@Data
public class CtCompromisos {

    @Id
    @Column(name = "idCompromiso", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCompromiso;

    @Type(type = "string")
    @Column(name = "nombre", length = 30, nullable = false)
    private String nombre;

    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;
}