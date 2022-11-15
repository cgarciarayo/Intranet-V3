package es.futurespace.intranet.entity.mantenimiento.clientes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name="CT_PAISES")
public class CtPaises {

	@Id
	@Type(type = "integer")
	@Column(name = "idPais", nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer idPais;

	@Type(type = "string")
	@Column(name = "nombre", length = 100)
    private String nombre;

	@Type(type = "string")
	@Column(name = "abreviatura", length = 3)
	private String abreviatura;

	public Integer getIdPais() {
		return idPais;
	}

	public String getNombre() {
		return nombre;
	}

	public String getAbreviatura() {
		return abreviatura;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		CtPaises ctPaises = (CtPaises) o;
		return idPais.equals(ctPaises.idPais) && Objects.equals(nombre, ctPaises.nombre) && Objects.equals(abreviatura, ctPaises.abreviatura);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idPais, nombre, abreviatura);
	}

	@Override
	public String toString() {
		return "CtPaises{" +
				"idPais=" + idPais +
				", nombre='" + nombre + '\'' +
				", abreviatura='" + abreviatura + '\'' +
				'}';
	}
}