package es.futurespace.intranet.entity.fichajes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Objects;


/**
 * Entidad de la tabla AC_TIPO_PROCEDENCIA con sus campos correspondientes idProcedencia y nombre
 * Contiene las posibles procedencias de un empleado, la tabla se auto administra por BD
 */

@Entity
@Table(name = "AC_TIPO_PROCEDENCIA")

public class AcTipoProcedencia {

    @Id
    @Column(name = "IdProcedencia", length = 1, nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idProcedencia;

    @Column(name = "nombre", length = 15, nullable = false)
    @Type(type = "string")
    private String nombre;

    public AcTipoProcedencia() {
    }

    public AcTipoProcedencia(Integer idProcedencia){
        this.idProcedencia = idProcedencia;
    }
    public AcTipoProcedencia(Integer idProcedencia, String nombre) {
        this.idProcedencia = idProcedencia;
        this.nombre = nombre;
    }

    public Integer getIdOficina() {
        return idProcedencia;
    }

    public void setIdOficina(Integer idOficina) {
        this.idProcedencia = idOficina;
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
        if (!(o instanceof AcTipoProcedencia)) return false;
        AcTipoProcedencia that = (AcTipoProcedencia) o;
        return getIdOficina().equals(that.getIdOficina()) && getNombre().equals(that.getNombre());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdOficina(), getNombre());
    }

    @Override
    public String toString() {
        return "AcTipoProcedencia{" +
                "idOficina=" + idProcedencia +
                ", nombre='" + nombre + '\'' +
                '}';
    }
}
