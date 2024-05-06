package es.futurespace.intranet.entity.fichajes;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

/**
 * Entidad de la tabla ACCESS_FICHAJES_ERRONEOS con sus campos correspondientes
 */
@Entity
@Table(name = "AC_FICHAJES_ERRONEOS")
@Data
public class AcFichajesErroneos {

    @Id
    @Column(name = "idFichajeErroneo", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idFichajeErroneo;

    @Column(name = "idUsuario", nullable = false, length = 11)
    private Integer idUsuario;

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

    @Column(name = "horaFichaje")
    private Date horaFichaje;
}