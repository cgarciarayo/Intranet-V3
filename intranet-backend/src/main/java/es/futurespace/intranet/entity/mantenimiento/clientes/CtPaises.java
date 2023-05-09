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
    @Column(name = "nombre", length = 100)
    private String nombre; //TODO: Not nullable en bbdd

    @Type(type = "string")
    @Column(name = "abreviatura", length = 3)
    private String abreviatura; //TODO: Not nullable en bbdd
}