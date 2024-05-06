package es.futurespace.intranet.entity.vacaciones;

import lombok.Data;
import org.hibernate.annotations.Type;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "CT_ESTADOS_VACACIONES")
@Data
public class CtEstadosVacaciones implements Serializable {

    @Id
    @Column(name = "idEstadoVacaciones", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoVacaciones;

    @Column(name = "estado", length = 20)
    
    private String estado;

    @Column(name = "descripcion", length = 60)
    
    private String descripcion;
}
