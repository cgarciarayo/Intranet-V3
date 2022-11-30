package es.futurespace.intranet.entity.mantenimiento.clientes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;

@Entity
@Data
@Table(name="CT_PAISES")
@JsonIgnoreProperties(ignoreUnknown = true)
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

	public CtPaises() {
	}

	public CtPaises(String nombre) {
		this.nombre = nombre;
	}
}