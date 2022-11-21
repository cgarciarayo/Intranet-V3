package es.futurespace.intranet.entity.proyectos;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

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
