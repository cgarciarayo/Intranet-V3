package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "CT_PUESTOS")
@Data
public class CtPuestos implements Serializable {

    @Id
    @Column(name = "idPuesto")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPuesto;

    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

    @Column(name = "conRentabilidad",nullable = false)
    private Boolean conRentabilidad;

    @Column(name = "periodo")
    private Integer periodo;

    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi",nullable = false,updatable = false,insertable = false)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "costeHora", precision = 12, scale = 3)
    private Double costeHora;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;
}