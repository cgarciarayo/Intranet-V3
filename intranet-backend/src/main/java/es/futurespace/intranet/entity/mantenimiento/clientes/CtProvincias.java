package es.futurespace.intranet.entity.mantenimiento.clientes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name="CT_PROVINCIAS")
public class CtProvincias {

	@Id
	@Type(type = "integer")
	@Column(name = "idProvincia", nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer idProvincia;

	@Type(type = "string")
	@Column(name = "nombre", length = 100)
    private String nombre;

	public Integer getIdProvincia() {
		return idProvincia;
	}

	public String getNombre() {
		return nombre;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		CtProvincias that = (CtProvincias) o;
		return idProvincia.equals(that.idProvincia) && Objects.equals(nombre, that.nombre);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idProvincia, nombre);
	}

	@Override
	public String toString() {
		return "CtProvincias{" +
				"idProvincia=" + idProvincia +
				", nombre='" + nombre + '\'' +
				'}';
	}
}