package es.futurespace.intranet.entity.fichajes;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

/**
 * Entidad de la tabla AC_FICHAJES_EXTERNOS con sus campos correspondientes (idFichajeExterno, idUsuario, tipoFichaje
 * idProcedencia, tarjeta, horaFichaje)
 */
@Entity
@Table(name = "AC_FICHAJES_EXTERNOS")
@Data
public class AcFichajesExternos {

    @Id
    @Column(name = "idFichajeExterno", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idFichajeExterno;

    @Column(name = "idUsuario", nullable = false, length = 4)
    private Integer idUsuario; //Revisar si necesita referencias a Usuario

    @OneToOne
    @JoinColumn(name = "tipoFichaje", nullable = false,
            referencedColumnName = "tipoFichaje")
    private AcTipoFichaje acTipoFichaje;

    @Column(name = "tarjeta", length = 45, nullable = false)
    private String tarjeta;

    @OneToOne
    @JoinColumn(name = "idProcedencia", nullable = false,
            referencedColumnName = "idProcedencia")
    private AcTipoProcedencia acTipoProcedencia;

    @Column(name = "horaFichaje",insertable = false,nullable = false)
    private Date horaFichaje;
}
