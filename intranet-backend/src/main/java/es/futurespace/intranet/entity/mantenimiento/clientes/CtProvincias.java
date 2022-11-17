package es.futurespace.intranet.entity.mantenimiento.clientes;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Data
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

}