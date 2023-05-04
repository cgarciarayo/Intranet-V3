package es.futurespace.intranet.entity.fichajes;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "AC_TARJETAS")
@Data
public class AcTarjetas {

    @Id
    @Column(name = "idTarjeta")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTarjeta;

    @Column(name = "tarjeta", length = 50, nullable = false)
    private String tarjeta;

    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @Column(name = "idUsuario")
    private Integer idUsuario;

    @Column(name = "tipoTarjeta", length = 50, nullable = false)
    private String tipoTarjeta;

    @Column(name = "descripcion", length = 100, nullable = false)
    private String descripcion;

    @Column(name = "accesoCPD")
    private Boolean accesoCPD; //TODO: Not nullable en bbdd

    @Column(name = "accesoAlmacen")
    private Boolean accesoAlmacen; //TODO: Not nullable en bbdd

    @Column(name = "procedencia", length = 15, nullable = false)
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

    @Column(name = "idCiaUsuarioAlta", length = 11, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 11)
    private Integer idCiaUsuarioModi;
}
