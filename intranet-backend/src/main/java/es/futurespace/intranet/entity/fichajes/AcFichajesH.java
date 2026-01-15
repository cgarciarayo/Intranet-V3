package es.futurespace.intranet.entity.fichajes;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "AC_FICHAJES_H")
@Getter
@Setter
public class AcFichajesH {

    /** PK autogenerada de la tabla de histórico */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idHistorico")
    private Long idHistorico;

    /** Id del fichaje original (AC_FICHAJES.idFichaje) */
    @Column(name = "idFichaje", nullable = false)
    private Integer idFichaje;

    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @Column(name = "tipoFichaje")
    private Integer tipoFichaje;

    @Column(name = "idProcedencia")
    private Integer idProcedencia;

    @Column(name = "horaFichaje")
    @Temporal(TemporalType.TIMESTAMP)
    private Date horaFichaje;

    @Column(name = "tarjeta")
    private String tarjeta;

    @Column(name = "observaciones")
    private String observaciones;

    @Column(name = "fechaAltaUsuario")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAltaUsuario;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModiUsuario")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModiUsuario;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

}