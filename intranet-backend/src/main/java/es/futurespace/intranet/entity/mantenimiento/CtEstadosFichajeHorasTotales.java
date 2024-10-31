package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import jakarta.persistence.*;

@Entity
@Table(name = "CT_ESTADOS_FICHAJES_HORAS_TOTALES")
@Data
public class CtEstadosFichajeHorasTotales {

    @Id
    @Column(name = "idEstadoFichaje")
    
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoFichaje;

    @Column(name = "nombre", length = 15, nullable = false)
    
    private String nombre;
}
