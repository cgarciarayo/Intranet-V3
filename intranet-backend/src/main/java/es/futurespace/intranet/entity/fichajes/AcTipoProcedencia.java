package es.futurespace.intranet.entity.fichajes;

import lombok.Data;

import jakarta.persistence.*;

/**
 * Entidad de la tabla AC_TIPO_PROCEDENCIA con sus campos correspondientes idProcedencia y nombre
 * Contiene las posibles procedencias de un empleado, la tabla se auto administra por BD
 */
@Entity
@Table(name = "AC_TIPO_PROCEDENCIA")
@Data
public class AcTipoProcedencia {

    @Id
    @Column(name = "IdProcedencia", length = 1, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idProcedencia;

    @Column(name = "nombre", length = 15, nullable = false)
    private String nombre;
}
