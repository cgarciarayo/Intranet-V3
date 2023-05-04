package es.futurespace.intranet.entity.mantenimiento.clientes;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;

@Entity
@Table(name = "CT_PROVINCIAS")
@Data
public class CtProvincias {

    @Id
    @Type(type = "integer")
    @Column(name = "idProvincia", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idProvincia;

    @Type(type = "string")
    @Column(name = "nombre", length = 100)
    private String nombre; //TODO: Not nullable en bbdd
}