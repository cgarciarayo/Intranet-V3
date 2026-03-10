package es.futurespace.intranet.entity.fichajes;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "AC_FICHAJES_HORAS_TOTALES_H")
@Getter
@Setter
public class AcFichajesHorasTotalesH {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idHistorico")
    private Long idHistorico;

    @Column(name = "idFichajeHorasTotales", nullable = false)
    private Integer idFichajeHorasTotales;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaJornada", nullable = false)
    private Date fechaJornada;

    @Column(name = "tiempoTotal", nullable = false)
    private Integer tiempoTotal;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @Column(name = "descansoManual")
    private Integer descansoManual;

    @Column(name = "descansoObservaciones", length = 500)
    private String descansoObservaciones;
}
