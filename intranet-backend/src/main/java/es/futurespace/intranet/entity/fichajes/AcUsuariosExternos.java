package es.futurespace.intranet.entity.fichajes;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "AC_USUARIOS_EXTERNOS")
@Data
public class AcUsuariosExternos {

    @Id
    @Column(name = "idUsuario")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idUsuario;

    @Column(name = "descripcion", length = 50, nullable = false)
    private String descripcion;

    @Column(name = "tarjeta", length = 45, nullable = false)
    private String tarjeta;

    @Column(name = "tipo", length = 45, nullable = false)
    private String tipo; //TODO: Nullable en bbdd

    @Column(name = "procedencia", length = 15, nullable = false)
    private String procedencia; //TODO: Nullable en bbdd

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta")
    private Date fechaAlta; //TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioAlta", length = 11, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 11)
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja", length = 11)
    private Integer idCiaUsuarioBaja;
}
