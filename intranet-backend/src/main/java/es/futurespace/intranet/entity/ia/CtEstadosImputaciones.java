package es.futurespace.intranet.entity.ia;

import lombok.Data;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Data
@Table(name = "CT_ESTADOS_IMPUTACIONES")
public class CtEstadosImputaciones {

    @Id
    @Column(name = "idEstadoImputacion", nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idEstadoImputacion;

    @Column(name = "nombre")
    private String nombre;


}
