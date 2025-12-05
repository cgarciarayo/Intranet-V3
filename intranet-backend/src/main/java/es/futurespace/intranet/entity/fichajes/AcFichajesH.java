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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idFichajeH") // AJUSTA al nombre real de la PK en la tabla histórica
    private Long idFichajeH;

    @Column(name = "idFichaje")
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