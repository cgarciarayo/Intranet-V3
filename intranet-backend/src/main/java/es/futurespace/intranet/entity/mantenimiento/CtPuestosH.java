package es.futurespace.intranet.entity.mantenimiento;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.io.Serializable;
import java.util.Date;


@Getter//No pongo @Data porque no quiero que haya setters
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "CT_PUESTOS_H")
@Immutable // Esta tabla se rellena con los triggers por lo que solo se usara en modo consulta, ponemos @Inmutable, para evitar inserccion de datos desde back
public class CtPuestosH implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPuestoH")
    private Integer idPuestoH;

    @Column(name = "idPuesto", nullable = false)
    private Integer idPuesto;

    @Column(name = "nombre", nullable = false, length = 60)
    private String nombre;

    @Column(name = "conRentabilidad", nullable = false)
    private Boolean conRentabilidad;

    @Column(name = "fechaInicioAplicacion")
    private Date fechaInicioAplicacion;

    @Column(name = "fechaFinAplicacion")
    private Date fechaFinAplicacion;

    @Column(name = "costeHora", precision = 12)
    private Double costeHora;

    @Column(name = "fechaAlta", nullable = false, updatable = false, insertable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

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

    @Column(name = "fechaBorrado")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaBorrado;
}
