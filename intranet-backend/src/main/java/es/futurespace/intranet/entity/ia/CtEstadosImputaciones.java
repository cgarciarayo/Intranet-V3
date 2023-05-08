package es.futurespace.intranet.entity.ia;

import lombok.Data;

import javax.persistence.*;

@Entity
@Table(name = "CT_ESTADOS_IMPUTACIONES")
@Data
public class CtEstadosImputaciones {

    @Id
    @Column(name = "idEstadoImputacion", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoImputacion;

    @Column(name = "nombre")
    private String nombre; //TODO: Not nullable en bbdd
}
