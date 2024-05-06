package es.futurespace.intranet.entity.fichajes;

import lombok.Data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Date;

/**
 * Entidad de la tabla AC_MANTENIMIENTO_FICHAJES con sus campos correspondientes fechaRegistro y descripción
 * Contiene los registros de volcado de fichajes o de cálculo de horas totales
 */
@Entity
@Table(name = "AC_MANTENIMIENTO_FICHAJES")
@Data
public class AcMantenimientoFichajes {

    @Id
    @Column(name = "idMantenimientoFichajes", nullable = false)
    private Integer idMantenimientoFichajes;

    @Column(name = "fechaRegistro", nullable = false)
    private Date fechaRegistro;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;
}
