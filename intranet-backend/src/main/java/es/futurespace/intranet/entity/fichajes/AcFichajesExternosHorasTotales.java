package es.futurespace.intranet.entity.fichajes;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosFichajeHorasTotales;
import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "AC_FICHAJES_EXTERNOS_HORAS_TOTALES")
@Data
public class AcFichajesExternosHorasTotales {

    @Id
    @Column(name = "idFichajeExternoHorasTotales", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idFichajeExternoHorasTotales;

    @Column(name = "fecha", nullable = false)
    private Date fecha;

    @Column(name = "idUsuario", nullable = false)
    private Integer idUsuario;

    @Column(name = "tiempoTotal")
    private Integer tiempoTotal;

    @ManyToOne
    @JoinColumn(name = "estado",
            referencedColumnName = "idEstadoFichaje", insertable = false, updatable = false)
    private CtEstadosFichajeHorasTotales estado;

    @Column(name = "estado", length = 1)
    private Integer idEstado;
}
