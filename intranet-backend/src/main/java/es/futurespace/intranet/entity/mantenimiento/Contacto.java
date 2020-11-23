package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.sql.Date;

@Entity
@Table(name="PR_CONTACTOS")
public class Contacto {
	@Id
	@Column(name="ID_CONTACTO")
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Type(type="long")
    private Long id;
	
	@Column(name="TX_NOMBRE")
	private String nombre;
	
	@Column(name="TX_APELLIDO1")
	private String apellido1;
	
	@Column(name="TX_APELLIDO2")
	private String apellido2;
	
	@Column(name="TX_EMAIL")
	private String email;
	
	@Column(name="TX_DPTO")
	private String departamento;
	
	@Column(name="TX_TELEFONO1")
	private String telefono1;
	
	@Column(name="TX_TELEFONO2")
	private String telefono2;
	
	@Column(name="TX_CARGO")
	private String cargo;
	
	@Column(name="TX_DIRECCION")
	private String direccion;
	
	@Column(name="TX_LOCALIDAD")
	private String localidad;
	
	@Column(name="TX_PROVINCIA")
	private String provincia;
	
	@Column(name="TX_PAIS")
	private String pais;
	
	@Column(name="TX_CPOSTAL")
	private String codigoPostal;
	
	@NotNull
	@ManyToOne
	@JoinColumn(name="ID_EMPRESA")
	private Cliente cliente;
	
	@ManyToOne
	@JoinColumn(name="ID_CONTACTO_RES")
	private Contacto contactoResponsable;
	
	@NotNull
//	@Temporal (TemporalType.DATE)
	@Column(name="F_ALTA")
    private Date fechAlta;
	
	@NotNull
	@Column(name="TX_USUALTA")
	private String usuAlta;
	
	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name="F_MODI")
    private Date fmodi;
	
	@Column(name="TX_USUMODI")
	private String usuModi;
	
	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name="F_BAJA")
    private Date fBaja;
	public Contacto(){}

	public Contacto(Long id, String nombre, String apellido1, String apellido2, String email, String dpto, String telefono1,
					String telf2, String cargo, String direccion, String localidad, String provincia, String pais,
					String codigoPostal, Cliente cliente, Contacto contactoResponsable, Date fechAlta, String usuAlta, Date fmodi,
					String usuModi, Date fBaja) {
		super();
		this.id = id;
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
		this.contactoResponsable = contactoResponsable;
		this.fechAlta = fechAlta;
		this.usuAlta = usuAlta;
		this.fmodi = fmodi;
		this.usuModi = usuModi;
		this.fBaja = fBaja;
	}

	public Contacto(String nombre, String apellido1, String apellido2, String email, String dpto, String telefono1,
					String telf2, String cargo, String direccion, String localidad, String provincia, String pais,
					String codigoPostal, Cliente cliente, Contacto contactoResponsable, Date fechAlta, String usuAlta, Date fmodi,
					String usuModi, Date fBaja) {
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
		this.contactoResponsable = contactoResponsable;
		this.fechAlta = fechAlta;
		this.usuAlta = usuAlta;
		this.fmodi = fmodi;
		this.usuModi = usuModi;
		this.fBaja = fBaja;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public Contacto getContactoResponsable() {
		return contactoResponsable;
	}

	public void setContactoResponsable(Contacto contactoRes) {
		this.contactoResponsable = contactoRes;
	}

	public Date getFechAlta() {
		return fechAlta;
	}

	public void setFechAlta(Date fechAlta) {
		this.fechAlta = fechAlta;
	}

	public String getUsuAlta() {
		return usuAlta;
	}

	public void setUsuAlta(String usuAlta) {
		this.usuAlta = usuAlta;
	}

	public Date getFmodi() {
		return fmodi;
	}

	public void setFmodi(Date fmodi) {
		this.fmodi = fmodi;
	}

	public String getUsuModi() {
		return usuModi;
	}

	public void setUsuModi(String usuModi) {
		this.usuModi = usuModi;
	}

	public Date getfBaja() {
		return fBaja;
	}

	public void setfBaja(Date fBaja) {
		this.fBaja = fBaja;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((apellido1 == null) ? 0 : apellido1.hashCode());
		result = prime * result + ((apellido2 == null) ? 0 : apellido2.hashCode());
		result = prime * result + ((codigoPostal == null) ? 0 : codigoPostal.hashCode());
		result = prime * result + ((cargo == null) ? 0 : cargo.hashCode());
		result = prime * result + ((contactoResponsable == null) ? 0 : contactoResponsable.hashCode());
		result = prime * result + ((direccion == null) ? 0 : direccion.hashCode());
		result = prime * result + ((departamento == null) ? 0 : departamento.hashCode());
		result = prime * result + ((email == null) ? 0 : email.hashCode());
		result = prime * result + ((cliente == null) ? 0 : cliente.hashCode());
		result = prime * result + ((fBaja == null) ? 0 : fBaja.hashCode());
		result = prime * result + ((fechAlta == null) ? 0 : fechAlta.hashCode());
		result = prime * result + ((fmodi == null) ? 0 : fmodi.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((localidad == null) ? 0 : localidad.hashCode());
		result = prime * result + ((nombre == null) ? 0 : nombre.hashCode());
		result = prime * result + ((pais == null) ? 0 : pais.hashCode());
		result = prime * result + ((provincia == null) ? 0 : provincia.hashCode());
		result = prime * result + ((telefono1 == null) ? 0 : telefono1.hashCode());
		result = prime * result + ((telefono2 == null) ? 0 : telefono2.hashCode());
		result = prime * result + ((usuAlta == null) ? 0 : usuAlta.hashCode());
		result = prime * result + ((usuModi == null) ? 0 : usuModi.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Contacto other = (Contacto) obj;
		if (apellido1 == null) {
			if (other.apellido1 != null)
				return false;
		} else if (!apellido1.equals(other.apellido1))
			return false;
		if (apellido2 == null) {
			if (other.apellido2 != null)
				return false;
		} else if (!apellido2.equals(other.apellido2))
			return false;
		if (codigoPostal == null) {
			if (other.codigoPostal != null)
				return false;
		} else if (!codigoPostal.equals(other.codigoPostal))
			return false;
		if (cargo == null) {
			if (other.cargo != null)
				return false;
		} else if (!cargo.equals(other.cargo))
			return false;
		if (contactoResponsable == null) {
			if (other.contactoResponsable != null)
				return false;
		} else if (!contactoResponsable.equals(other.contactoResponsable))
			return false;
		if (direccion == null) {
			if (other.direccion != null)
				return false;
		} else if (!direccion.equals(other.direccion))
			return false;
		if (departamento == null) {
			if (other.departamento != null)
				return false;
		} else if (!departamento.equals(other.departamento))
			return false;
		if (email == null) {
			if (other.email != null)
				return false;
		} else if (!email.equals(other.email))
			return false;
		if (cliente == null) {
			if (other.cliente != null)
				return false;
		} else if (!cliente.equals(other.cliente))
			return false;
		if (fBaja == null) {
			if (other.fBaja != null)
				return false;
		} else if (!fBaja.equals(other.fBaja))
			return false;
		if (fechAlta == null) {
			if (other.fechAlta != null)
				return false;
		} else if (!fechAlta.equals(other.fechAlta))
			return false;
		if (fmodi == null) {
			if (other.fmodi != null)
				return false;
		} else if (!fmodi.equals(other.fmodi))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (localidad == null) {
			if (other.localidad != null)
				return false;
		} else if (!localidad.equals(other.localidad))
			return false;
		if (nombre == null) {
			if (other.nombre != null)
				return false;
		} else if (!nombre.equals(other.nombre))
			return false;
		if (pais == null) {
			if (other.pais != null)
				return false;
		} else if (!pais.equals(other.pais))
			return false;
		if (provincia == null) {
			if (other.provincia != null)
				return false;
		} else if (!provincia.equals(other.provincia))
			return false;
		if (telefono1 == null) {
			if (other.telefono1 != null)
				return false;
		} else if (!telefono1.equals(other.telefono1))
			return false;
		if (telefono2 == null) {
			if (other.telefono2 != null)
				return false;
		} else if (!telefono2.equals(other.telefono2))
			return false;
		if (usuAlta == null) {
			if (other.usuAlta != null)
				return false;
		} else if (!usuAlta.equals(other.usuAlta))
			return false;
		if (usuModi == null) {
			if (other.usuModi != null)
				return false;
		} else if (!usuModi.equals(other.usuModi))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Contacto [id=" + id + ", nombre=" + nombre + " ]";
	}

}
