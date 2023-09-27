package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;

@Entity
@Table(name = "CT_ESTADOS_FICHAJES_HORAS_TOTALES")
@Data
public class CtEstadosFichajeHorasTotales {

    @Id
    @Column(name = "idEstadoFichaje")
    @Type(type = "integer")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoFichaje;

    @Column(name = "nombre", length = 15, nullable = false)
    @Type(type = "string")
    private String nombre;
}
