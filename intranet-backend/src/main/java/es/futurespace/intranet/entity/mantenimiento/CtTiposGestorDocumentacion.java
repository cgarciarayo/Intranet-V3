package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Data
@Table(name="CT_TIPOS_GESTOR_DOCUMENTAL")
public class CtTiposGestorDocumentacion {

    @Id
    @Column(name = "idTipoGestorDocumental", length = 11)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoGestorDocumental;

    @Column(name = "descripcion", length = 20, nullable = false)
    private String descripcion;

    public CtTiposGestorDocumentacion() {
    }

    public CtTiposGestorDocumentacion(Integer idTipoGestorDocumental, String descripcion) {
        this.idTipoGestorDocumental = idTipoGestorDocumental;
        this.descripcion = descripcion;
    }
}