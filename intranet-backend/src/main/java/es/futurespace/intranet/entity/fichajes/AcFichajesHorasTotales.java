package es.futurespace.intranet.entity.fichajes;


import lombok.Data;

import javax.persistence.*;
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

    @Column(name = "tiempoTotal", nullable = false)
    private Integer tiempoTotal; //TODO: Nullable en bbdd

    @Column(name = "estado", nullable = false, length = 15)
    private String estado; //TODO: Nullable en bbdd
}
