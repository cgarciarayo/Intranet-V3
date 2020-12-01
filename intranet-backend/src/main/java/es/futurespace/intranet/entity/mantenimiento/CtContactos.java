package es.futurespace.intranet.entity.mantenimiento;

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
	
	@Column(name="nombre",length = 30)
	@Type(type = "string")
	private String nombre;
	
	@Column(name="apellido1",length = 60)
	@Type(type = "string")
	private String apellido1;
	
	@Column(name="apellido2",length = 60)
	@Type(type = "string")
	private String apellido2;
	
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
	
	@Column(name="provincia",length = 15)
	@Type(type = "string")
	private String provincia;
	
	@Column(name="pais",length = 20)
	@Type(type = "string")
	private String pais;
	
	@Column(name="codigoPostal",length = 5)
	@Type(type = "string")
	private String codigoPostal;

	@ManyToOne
	@JoinColumn(name="idCliente", nullable = false)
	private Cliente cliente;

	@Column(name="fechaAlta", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
    private java.util.Date fechAlta;
	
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

	public CtContactos(){}

	public CtContactos(Integer idContacto, String nombre, String apellido1, String apellido2, String email, String dpto, String telefono1,
					   String telf2, String cargo, String direccion, String localidad, String provincia, String pais,
					   String codigoPostal, Cliente cliente, Date fechAlta, Integer idCiaUsuarioAlta, Date fechaModi,
					   Integer idCiaUsuarioModi) {
		super();
		this.idContacto = idContacto;
		this.nombre = nombre;
		this.apellido1 = apellido1;
		this.apellido2 = apellido2;
		this.email = email;
		this.departamento = dpto;
		this.telefono1 = telefono1;
		this.telefono2 = telf2;
		this.cargo = cargo;
		this.direccion = direccion;
		this.localidad = localidad;
		this.provincia = provincia;
		this.pais = pais;
		this.codigoPostal = codigoPostal;
		this.cliente = cliente;
		this.fechAlta = fechAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi = fechaModi;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
	}

	public CtContactos(Integer idContacto) {
		this.idContacto = idContacto;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof CtContactos)) return false;
		CtContactos ctContactos = (CtContactos) o;
		return getIdContacto().equals(ctContactos.getIdContacto()) &&
				Objects.equals(getNombre(), ctContactos.getNombre()) &&
				Objects.equals(getApellido1(), ctContactos.getApellido1()) &&
				Objects.equals(getApellido2(), ctContactos.getApellido2()) &&
				Objects.equals(getEmail(), ctContactos.getEmail()) &&
				Objects.equals(getDepartamento(), ctContactos.getDepartamento()) &&
				Objects.equals(getTelefono1(), ctContactos.getTelefono1()) &&
				Objects.equals(getTelefono2(), ctContactos.getTelefono2()) &&
				Objects.equals(getCargo(), ctContactos.getCargo()) &&
				Objects.equals(getDireccion(), ctContactos.getDireccion()) &&
				Objects.equals(getLocalidad(), ctContactos.getLocalidad()) &&
				Objects.equals(getProvincia(), ctContactos.getProvincia()) &&
				Objects.equals(getPais(), ctContactos.getPais()) &&
				Objects.equals(codigoPostal, ctContactos.codigoPostal) &&
				getCliente().equals(ctContactos.getCliente()) &&
				Objects.equals(getFechAlta(), ctContactos.getFechAlta()) &&
				Objects.equals(getIdCiaUsuarioAlta(), ctContactos.getIdCiaUsuarioAlta()) &&
				Objects.equals(getFechaModi(), ctContactos.getFechaModi()) &&
				Objects.equals(getIdCiaUsuarioModi(), ctContactos.getIdCiaUsuarioModi());
	}

	@Override
	public int hashCode() {
		return Objects.hash(getIdContacto(), getNombre(), getApellido1(), getApellido2(), getEmail(), getDepartamento(), getTelefono1(), getTelefono2(), getCargo(), getDireccion(), getLocalidad(), getProvincia(), getPais(), codigoPostal, getCliente(), getFechAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi());
	}

	public CtContactos(String nombre, String apellido1, String apellido2, String email, String dpto, String telefono1,
					   String telf2, String cargo, String direccion, String localidad, String provincia, String pais,
					   String codigoPostal, Cliente cliente, Date fechAlta, Integer idCiaUsuarioAlta, Date fechaModi,
					   Integer idCiaUsuarioModi) {
		super();
		this.nombre = nombre;
		this.apellido1 = apellido1;
		this.apellido2 = apellido2;
		this.email = email;
		this.departamento = dpto;
		this.telefono1 = telefono1;
		this.telefono2 = telf2;
		this.cargo = cargo;
		this.direccion = direccion;
		this.localidad = localidad;
		this.provincia = provincia;
		this.pais = pais;
		this.codigoPostal = codigoPostal;
		this.cliente = cliente;
		this.fechAlta = fechAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi = fechaModi;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
	}

	public Integer getIdContacto() {
		return idContacto;
	}

	public void setIdContacto(Integer id) {
		this.idContacto = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellido1() {
		return apellido1;
	}

	public void setApellido1(String ape1) {
		this.apellido1 = ape1;
	}

	public String getApellido2() {
		return apellido2;
	}

	public void setApellido2(String ape2) {
		this.apellido2 = ape2;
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

	public void setDepartamento(String dpto) {
		this.departamento = dpto;
	}

	public String getTelefono1() {
		return telefono1;
	}

	public void setTelefono1(String telf1) {
		this.telefono1 = telf1;
	}

	public String getTelefono2() {
		return telefono2;
	}

	public void setTelefono2(String telf2) {
		this.telefono2 = telf2;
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

	public String getProvincia() {
		return provincia;
	}

	public void setProvincia(String provincia) {
		this.provincia = provincia;
	}

	public String getPais() {
		return pais;
	}

	public void setPais(String pais) {
		this.pais = pais;
	}

	public String getcCodigoPostal() {
		return codigoPostal;
	}

	public void setcCodigoPostal(String cPostal) {
		this.codigoPostal = cPostal;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente empresa) {
		this.cliente = empresa;
	}

	public java.util.Date getFechAlta() {
		return fechAlta;
	}

	public void setFechAlta(Date fechAlta) {
		this.fechAlta = fechAlta;
	}

	public Integer getIdCiaUsuarioAlta() {
		return idCiaUsuarioAlta;
	}

	public void setIdCiaUsuarioAlta(Integer usuAlta) {
		this.idCiaUsuarioAlta = usuAlta;
	}

	public java.util.Date getFechaModi() {
		return fechaModi;
	}

	public void setFechaModi(Date fmodi) {
		this.fechaModi = fmodi;
	}

	public Integer getIdCiaUsuarioModi() {
		return idCiaUsuarioModi;
	}

	public void setIdCiaUsuarioModi(Integer usuModi) {
		this.idCiaUsuarioModi = usuModi;
	}

	@Override
	public String toString() {
		return "CtContactos{" +
				"id=" + idContacto +
				", nombre='" + nombre + '\'' +
				", apellido1='" + apellido1 + '\'' +
				", apellido2='" + apellido2 + '\'' +
				", email='" + email + '\'' +
				", departamento='" + departamento + '\'' +
				", telefono1='" + telefono1 + '\'' +
				", telefono2='" + telefono2 + '\'' +
				", cargo='" + cargo + '\'' +
				", direccion='" + direccion + '\'' +
				", localidad='" + localidad + '\'' +
				", provincia='" + provincia + '\'' +
				", pais='" + pais + '\'' +
				", codigoPostal='" + codigoPostal + '\'' +
				", cliente=" + cliente +
				", fechAlta=" + fechAlta +
				", idCiaUsuAlta=" + idCiaUsuarioAlta +
				", fmodi=" + fechaModi +
				", idCiaUsuModi=" + idCiaUsuarioModi +
				'}';
	}
}
