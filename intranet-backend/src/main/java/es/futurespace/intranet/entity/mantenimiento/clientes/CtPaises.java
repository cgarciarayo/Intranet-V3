package es.futurespace.intranet.entity.mantenimiento.clientes;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;

@Entity
@Table(name = "CT_PAISES")
@Data
public class CtPaises {

    @Id
    @Type(type = "integer")
    @Column(name = "idPais", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPais;

    @Type(type = "string")
    @Column(name = "nombre", length = 100,nullable = false)
    private String nombre;

    @Type(type = "string")
    @Column(name = "abreviatura", length = 3,nullable = false)
    private String abreviatura;
}