package es.futurespace.intranet.entity.oficinas;

import lombok.Data;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "CT_OFICINAS")
@Data
public class CtOficinas implements Serializable {

    @Id
    @Column(name = "IdOficina", length = 2, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idOficina;

    @Column(name = "nombre", length = 20, nullable = false)
    private String nombre;
}
