package es.futurespace.intranet.entity.proyectos;

import lombok.Data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_TIPOS_GESTOR_DOCUMENTAL")
@Data
public class CtTiposGestorDocumental {

    @Id
    @Column(name = "IdTipoGestorDocumental")
    private Integer id;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;
}
