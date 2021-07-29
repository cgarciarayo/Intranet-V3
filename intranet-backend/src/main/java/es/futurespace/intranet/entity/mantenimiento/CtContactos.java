package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CT_CONTACTOS")
public class CtContactos {
	@Id
	@Column(name="idContacto",length = 6)
	@Type(type = "integer")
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

	@ManyToOne
	@JoinColumn(name="idProvincia")
	private CtProvincias provincia;

	@ManyToOne
	@JoinColumn(name="idPais")
	private CtPaises pais;
	
	@Column(name="codigoPostal",length = 5)
	@Type(type = "string")
	private String codigoPostal;

	@ManyToOne
	@JoinColumn(name="idCliente", nullable = false)
	private ClClientes cliente;

	@Column(name="fechaAlta")
	@Temporal(TemporalType.TIMESTAMP)
    private java.util.Date fechaAlta;
	
	@NotNull
	@Column(name="idCiaUsuarioAlta",length = 4,nullable = false)
	@Type(type = "integer")
	private Integer idCiaUsuarioAlta;

	@Column(name="fechaModi")
	@Temporal(TemporalType.TIMESTAMP)
    private java.util.Date fechaModi;
	
	@Column(name="idCiaUsuarioModi", length = 4)
	@Type(type = "integer")
	private Integer idCiaUsuarioModi;

	public Integer getIdContacto() {
		return idContacto;
	}

	public void setIdContacto(Integer idContacto) {
		this.idContacto = idContacto;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getPrimerApellido() {
		return primerApellido;
	}

	public void setPrimerApellido(String apellido1) {
		this.primerApellido = apellido1;
	}

	public String getSegundoApellido() {
		return segundoApellido;
	}

	public void setSegundoApellido(String apellido2) {
		this.segundoApellido = apellido2;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getDepartamento() {
		return departamento;
	}

	public void setDepartamento(String departamento) {
		this.departamento = departamento;
	}

	public String getTelefono1() {
		return telefono1;
	}

	public void setTelefono1(String telefono1) {
		this.telefono1 = telefono1;
	}

	public String getTelefono2() {
		return telefono2;
	}

	public void setTelefono2(String telefono2) {
		this.telefono2 = telefono2;
	}

	public String getCargo() {
		return cargo;
	}

	public void setCargo(String cargo) {
		this.cargo = cargo;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getLocalidad() {
		return localidad;
	}

	public void setLocalidad(String localidad) {
		this.localidad = localidad;
	}

	public CtProvincias getProvincia() {
		return provincia;
	}

	public void setProvincia(CtProvincias provincia) {
		this.provincia = provincia;
	}

	public CtPaises getPais() {
		return pais;
	}

	public void setPais(CtPaises pais) {
		this.pais = pais;
	}

	public String getCodigoPostal() {
		return codigoPostal;
	}

	public void setCodigoPostal(String codigoPostal) {
		this.codigoPostal = codigoPostal;
	}

	public ClClientes getCliente() {
		return cliente;
	}

	public void setCliente(ClClientes cliente) {
		this.cliente = cliente;
	}

	public Date getFechaAlta() {
		return fechaAlta;
	}

	public void setFechaAlta(Date fechaAlta) {
		this.fechaAlta = fechaAlta;
	}

	public Integer getIdCiaUsuarioAlta() {
		return idCiaUsuarioAlta;
	}

	public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
	}

	public Date getFechaModi() {
		return fechaModi;
	}

	public void setFechaModi(Date fechaModi) {
		this.fechaModi = fechaModi;
	}

	public Integer getIdCiaUsuarioModi() {
		return idCiaUsuarioModi;
	}

	public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
		this.idCiaUsuarioModi = idCiaUsuarioModi;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		CtContactos that = (CtContactos) o;
		return Objects.equals(idContacto, that.idContacto) && Objects.equals(nombre, that.nombre) && Objects.equals(primerApellido, that.primerApellido) && Objects.equals(segundoApellido, that.segundoApellido) && Objects.equals(email, that.email) && Objects.equals(departamento, that.departamento) && Objects.equals(telefono1, that.telefono1) && Objects.equals(telefono2, that.telefono2) && Objects.equals(cargo, that.cargo) && Objects.equals(direccion, that.direccion) && Objects.equals(localidad, that.localidad) && Objects.equals(provincia, that.provincia) && Objects.equals(pais, that.pais) && Objects.equals(codigoPostal, that.codigoPostal) && Objects.equals(cliente, that.cliente) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idContacto, nombre, primerApellido, segundoApellido, email, departamento, telefono1, telefono2, cargo, direccion, localidad, provincia, pais, codigoPostal, cliente, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi);
	}

	@Override
	public String toString() {
		return "CtContactos{" +
				"idContacto=" + idContacto +
				", nombre='" + nombre + '\'' +
				", apellido1='" + primerApellido + '\'' +
				", apellido2='" + segundoApellido + '\'' +
				", email='" + email + '\'' +
				", departamento='" + departamento + '\'' +
				", telefono1='" + telefono1 + '\'' +
				", telefono2='" + telefono2 + '\'' +
				", cargo='" + cargo + '\'' +
				", direccion='" + direccion + '\'' +
				", localidad='" + localidad + '\'' +
				", provincia=" + provincia +
				", pais=" + pais +
				", codigoPostal='" + codigoPostal + '\'' +
				", cliente=" + cliente +
				", fechaAlta=" + fechaAlta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
				", fechaModi=" + fechaModi +
				", idCiaUsuarioModi=" + idCiaUsuarioModi +
				'}';
	}
}
