package es.futurespace.intranet.entity.ia;

import lombok.Data;

import jakarta.persistence.*;

@Entity
@Table(name = "CT_ESTADOS_IMPUTACIONES")
@Data
public class CtEstadosImputaciones {

    @Id
    @Column(name = "idEstadoImputacion", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoImputacion;

    @Column(name = "nombre",nullable = false)
    private String nombre;
}
