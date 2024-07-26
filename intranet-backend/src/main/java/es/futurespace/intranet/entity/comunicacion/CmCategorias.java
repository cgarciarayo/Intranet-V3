package es.futurespace.intranet.entity.comunicacion;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "CM_CATEGORIAS", schema = "INTRANET_V3")
@Data
public class CmCategorias {
    @Id
    @Column(name = "id", length = 5, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre", length = 30, nullable = false)
    private String nombre;
}
