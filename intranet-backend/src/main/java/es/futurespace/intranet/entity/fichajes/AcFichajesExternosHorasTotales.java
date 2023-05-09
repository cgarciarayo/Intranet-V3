package es.futurespace.intranet.entity.fichajes;

import lombok.Data;

import javax.persistence.*;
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

    @Column(name = "tiempoTotal", nullable = false)
    private Integer tiempoTotal; //TODO: nullable en bbdd

    @Column(name = "estado", nullable = false, length = 15)
    private String estado; //TODO: nullable en bbdd
}
