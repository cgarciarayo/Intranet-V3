package es.futurespace.intranet.entity;


import javax.persistence.*;
import java.util.Objects;

/**
 * An authority (a security role) used by Spring Security.
 */
@Entity
@Table(name = "CT_ROLES")
public class Authority {

    @Id
    @Column(name="idRol")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idRol;


    @Column(name="nombre")
    private String nombre;
    
    public Authority() {

    }

    public Authority(String nombre) {
    	this.nombre = nombre;
	}

    public Authority(Integer idRol, String nombre) {
        this.idRol = idRol;
        this.nombre = nombre;
    }

	public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getIdRol() {
        return idRol;
    }

    public void setIdRol(Integer idRol) {
        this.idRol = idRol;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Authority authority = (Authority) o;
        return Objects.equals(idRol, authority.idRol) &&
                Objects.equals(nombre, authority.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRol, nombre);
    }

    @Override
    public String toString() {
        return "Authority{" +
                "idRol=" + idRol +
                ", nombre='" + nombre + '\'' +
                '}';
    }
}
