package es.futurespace.intranet.entity.fichajes;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

/**
 * Entidad de la tabla ACCESS_FICHAJES con sus campos correspondientes (AccessFichajePK (idFichaje, procedencia), idCiaEmpleado
 * puerta, tarjeta, horaFichaje)
 */
@Entity
@Table(name = "AC_FICHAJES")
@Data
public class AcFichajes {

    @Id
    @Column(name = "idFichaje", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idFichaje;

    @Column(name = "idCiaEmpleado", nullable = false, length = 4)
    private Integer idCiaEmpleado;

    @OneToOne
    @JoinColumn(name = "tipoFichaje", nullable = false,
            referencedColumnName = "tipoFichaje")
    private AcTipoFichaje acTipoFichaje;

    @Column(name = "tarjeta", length = 45)
    private String tarjeta;

    @OneToOne
    @JoinColumn(name = "idProcedencia", nullable = false,
            referencedColumnName = "idProcedencia")
    private AcTipoProcedencia acTipoProcedencia;

    // En base de datos se setea la hora automaticamente al insertar y al actualizar
    @Column(name = "horaFichaje", nullable = false)
    private Date horaFichaje;

    @Column(name = "FechaAltaUsuario")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAltaUsuario;

    @Column(name = "IdCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "FechaModiUsuario")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModiUsuario;

    @Column(name = "IdCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "Observaciones", length = 500)
    private String observaciones;
}
