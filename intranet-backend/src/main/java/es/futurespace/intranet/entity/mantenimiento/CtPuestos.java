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

    @Column(name = "conRentabilidad")
    private Boolean conRentabilidad; //TODO: Not nullable en bbdd

    @Column(name = "periodo")
    private Integer periodo;

    @Column(name = "fechaAlta")
    private Date fechaAlta; //TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta; //TODO: Not nullable en bbdd

    @Column(name = "fechaModi")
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