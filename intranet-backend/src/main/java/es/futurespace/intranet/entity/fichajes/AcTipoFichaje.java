package es.futurespace.intranet.entity.fichajes;


import lombok.Data;

import jakarta.persistence.*;

/**
 * Entidad de la tabla AC_TIPO_FICHAJE con sus campos correspondientes tipoFichaje y nombre
 * Contiene los posibles tipos de fichaje de un empleado, la tabla se auto administra por BD
 */
@Entity
@Table(name = "AC_TIPO_FICHAJE")
@Data
public class AcTipoFichaje {

    @Id
    @Column(name = "tipoFichaje", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer tipoFichaje;

    @Column(name = "nombre", length = 15, nullable = false)
    private String nombre;
}
