package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import jakarta.persistence.*;

@Entity
@Table(name = "CT_TIPOS_DOMICILIO")
@Data
public class CtTiposDomicilio {

    @Id
    @Column(name = "idTipoDomicilio", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoDomicilio;

    
    @Column(name = "descripcion", length = 20, nullable = false)
    private String descripcion;
}
