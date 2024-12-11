package es.futurespace.intranet.entity.fichajes;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "AC_TARJETAS")
@Data
public class AcTarjetas {

    @Id
    @Column(name = "idTarjeta")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTarjeta;

    @Column(name = "tarjeta", nullable = false, unique = true)
    private String tarjeta;

    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @Column(name = "idUsuario")
    private Integer idUsuario;

    @Column(name = "tipoTarjeta", nullable = false)
    private Integer tipoTarjeta;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    @Column(name = "accesoCPD", nullable = false)
    private Boolean accesoCPD;

    @Column(name = "accesoAlmacen", nullable = false)
    private Boolean accesoAlmacen;

    @Column(name = "procedencia", nullable = false)
    private String procedencia;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAltaTarjeta")
    private Date fechaAltaTarjeta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaBajaTarjeta")
    private Date fechaBajaTarjeta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;
}