package es.futurespace.intranet.entity.fichajes;


import es.futurespace.intranet.entity.mantenimiento.CtEstadosFichajeHorasTotales;
import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "AC_FICHAJES_HORAS_TOTALES")
@Data
public class AcFichajesHorasTotales {

    @Id
    @Column(name = "idFichajeHorasTotales", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idFichajeHorasTotales;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @Column(name = "fechaJornada", nullable = false)
    private Date fechaJornada;

    @Column(name = "tiempoTotal")
    private Integer tiempoTotal;

    @ManyToOne
    @JoinColumn(name = "estado",
            referencedColumnName = "idEstadoFichaje", insertable = false, updatable = false)
    private CtEstadosFichajeHorasTotales estado;

    @Column(name = "estado", length = 1)
    private Integer idEstado;

    @Column(name = "descansoManual")
    private Integer descansoManual;

    @Column(name = "descansoObservaciones", length = 500)
    private String descansoObservaciones;

}
