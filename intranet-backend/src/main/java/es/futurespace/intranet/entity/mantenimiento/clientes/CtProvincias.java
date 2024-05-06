package es.futurespace.intranet.entity.mantenimiento.clientes;

import lombok.Data;
import org.hibernate.annotations.Type;

import jakarta.persistence.*;

@Entity
@Table(name = "CT_PROVINCIAS")
@Data
public class CtProvincias {

    @Id
    
    @Column(name = "idProvincia", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idProvincia;

    
    @Column(name = "nombre", length = 100,nullable = false)
    private String nombre;
}