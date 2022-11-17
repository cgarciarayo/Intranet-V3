package es.futurespace.intranet.entity.mantenimiento.calendario;

import lombok.Data;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Data
@Table(name="CT_TIPOS_DIA")
public class CtTiposDia {

    @Id
    @Column(name = "idTipoDia", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoDia;

    @Column(name = "nombre", nullable = false)
    private String nombre;

}
