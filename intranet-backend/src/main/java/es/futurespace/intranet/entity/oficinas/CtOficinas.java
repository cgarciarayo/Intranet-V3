package es.futurespace.intranet.entity.oficinas;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "CT_OFICINAS")
public class CtOficinas implements Serializable {

    @Id
    @Column(name = "IdOficina", length = 2, nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idOficina;

    @Column(name = "nombre", length = 20, nullable = false)
    private String nombre;

    public Integer getIdOficina() {
        return idOficina;
    }

    public String getNombre() {
        return nombre;
    }

    public void setIdOficina(Integer idOficina) {
        this.idOficina = idOficina;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CtOficinas ctOficinas = (CtOficinas) o;
        return idOficina.equals(ctOficinas.idOficina) &&
                nombre.equals(ctOficinas.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idOficina, nombre);
    }

    @Override
    public String toString() {
        return "CtOficinas{" +
                "idOficina=" + idOficina +
                ", nombre='" + nombre + '\'' +
                '}';
    }
}
