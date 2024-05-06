package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import jakarta.persistence.*;

@Entity
@Table(name = "CT_TIPOS_GESTOR_DOCUMENTAL")
@Data
public class CtTiposGestorDocumentacion {

    @Id
    @Column(name = "idTipoGestorDocumental", length = 11)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoGestorDocumental;

    @Column(name = "descripcion", length = 20, nullable = false)
    private String descripcion;
}