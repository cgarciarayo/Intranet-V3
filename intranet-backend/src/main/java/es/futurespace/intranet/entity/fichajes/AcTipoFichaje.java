package es.futurespace.intranet.entity.fichajes;


import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Objects;

/**
 * Entidad de la tabla AC_TIPO_FICHAJE con sus campos correspondientes tipoFichaje y nombre
 * Contiene los posibles tipos de fichaje de un empleado, la tabla se auto administra por BD
 */

@Entity
@Table(name = "AC_TIPO_FICHAJE")

public class AcTipoFichaje {

    @Id
    @Column(name = "tipoFichaje", length = 1, nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer tipoFichaje;

    @Column(name = "nombre", length = 15, nullable = false)
    @Type(type = "string")
    private String nombre;

    public AcTipoFichaje() {
    }

    public AcTipoFichaje (int tipoFichaje){
        this.tipoFichaje = tipoFichaje;
    }

    public AcTipoFichaje(Integer tipoFichaje, String nombre) {
        this.tipoFichaje = tipoFichaje;
        this.nombre = nombre;
    }

    public Integer getTipoFichaje() {
        return tipoFichaje;
    }

    public void setTipoFichaje(Integer tipoFichaje) {
        this.tipoFichaje = tipoFichaje;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AcTipoFichaje)) return false;
        AcTipoFichaje that = (AcTipoFichaje) o;
        return Objects.equals(getTipoFichaje(), that.getTipoFichaje()) && Objects.equals(getNombre(), that.getNombre());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTipoFichaje(), getNombre());
    }

    @Override
    public String toString() {
        return "AcTipoFichaje{" +
                "tipoFichaje=" + tipoFichaje +
                ", nombre='" + nombre + '\'' +
                '}';
    }
}
