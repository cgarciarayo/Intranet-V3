package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@Data
@Table(name="CT_CONTACTOS")
public class CtContactos {
	@Id
	@Column(name="idContacto",length = 6)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idContacto;
	
	@Column(name="nombre",length = 30, nullable = false)
	@Type(type = "string")
	private String nombre;
	
	@Column(name="primerApellido",length = 40)
	@Type(type = "string")
	private String primerApellido;
	
	@Column(name="segundoApellido",length = 40)
	@Type(type = "string")
	private String segundoApellido;
	
	@Column(name="email",length = 40)
	@Type(type = "string")
	private String email;
	
	@Column(name="departamento",length = 25)
	@Type(type = "string")
	private String departamento;
	
	@Column(name="telefono1",length = 12)
	@Type(type = "string")
	private String telefono1;
	
	@Column(name="telefono2",length = 12)
	@Type(type = "string")
	private String telefono2;
	
	@Column(name="cargo",length = 100)
	@Type(type = "string")
	private String cargo;
	
	@Column(name="direccion",length = 40)
	@Type(type = "string")
	private String direccion;
	
	@Column(name="localidad",length = 30)
	@Type(type = "string")
	private String localidad;

	@Column(name = "idProvincia")
	private Integer idProvincia;

	@ManyToOne
	@JoinColumn(name="idProvincia", referencedColumnName = "idProvincia", insertable = false, updatable = false)
	private CtProvincias provincia;

	@Column(name = "idPais")
	private Integer idPais;

	@ManyToOne
	@JoinColumn(name="idPais", referencedColumnName = "idPais", insertable = false, updatable = false)
	private CtPaises pais;
	
	@Column(name="codigoPostal",length = 5)
	@Type(type = "string")
	private String codigoPostal;

	@Column(name = "idCliente")
	private Integer idCliente;

	@ManyToOne
	@JoinColumn(name="idCliente", referencedColumnName = "idCliente", insertable = false, updatable = false)
	private ClClientes cliente;

	@Column(name="fechaAlta",nullable = false,insertable = false,updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
    private java.util.Date fechaAlta;
	
	@NotNull
	@Column(name="idCiaUsuarioAlta",nullable = false)
	@Type(type = "integer")
	private Integer idCiaUsuarioAlta;

	@Column(name="fechaModi",insertable = false,updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
    private java.util.Date fechaModi;
	
	@Column(name="idCiaUsuarioModi", length = 4)
	@Type(type = "integer")
	private Integer idCiaUsuarioModi;
}
