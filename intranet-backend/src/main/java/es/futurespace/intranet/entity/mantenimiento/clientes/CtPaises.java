package es.futurespace.intranet.entity.mantenimiento.clientes;

import lombok.Data;
import org.hibernate.annotations.Type;

import jakarta.persistence.*;

@Entity
@Table(name = "CT_PAISES")
@Data
public class CtPaises {

    @Id
    
    @Column(name = "idPais", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPais;

    
    @Column(name = "nombre", length = 100,nullable = false)
    private String nombre;

    
    @Column(name = "abreviatura", length = 3,nullable = false)
    private String abreviatura;
}