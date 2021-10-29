package es.futurespace.intranet.entity.mantenimiento;


import javax.persistence.*;
import java.util.Objects;

/**
 * An authority (a security role) used by Spring Security.
 */
@Entity
@Table(name = "CT_ROLES")
public class CtRoles {

    @Id
    @Column(name="idRol")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idRol;


    @Column(name="nombre")
    private String nombre;
    
    public CtRoles() {

    }

    public CtRoles(String nombre) {
    	this.nombre = nombre;
	}

    public CtRoles(Integer idRol, String nombre) {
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
        CtRoles ctRoles = (CtRoles) o;
        return Objects.equals(idRol, ctRoles.idRol) &&
                Objects.equals(nombre, ctRoles.nombre);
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
