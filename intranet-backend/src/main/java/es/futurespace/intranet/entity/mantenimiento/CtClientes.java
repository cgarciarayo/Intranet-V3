package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.sql.Date;

@Entity
@Table(name="PR_CLIENTES")
public class CtClientes {

	@Id
	@Type(type = "long")
	@Column(name = "ID_CLIENTE", nullable = false)
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;

	@Type(type = "string")
	@Column(name = "TX_NOMBRE", length = 100, nullable = false)
    private String descripcion;

	@Type(type = "string")
	@Column(name = "TX_CIF", length = 9)
    private String cif;

	@Type(type = "string")
	@Column(name = "TX_DIRECCION", length = 100)
    private String direccion;

	@Type(type = "string")
	@Column(name = "TX_LOCALIDAD", length = 30)
    private String localidad;

	@Type(type = "string")
	@Column(name = "TX_CPOSTAL", length = 5)
    private String cPostal;

	@Type(type = "string")
	@Column(name = "TX_PROVINCIA", length = 30, nullable = false)
    private String provincia;

	@Type(type = "string")
	@Column(name = "TX_PAIS", length = 20, nullable = false)
    private String pais;

	@Type(type = "string")
	@Column(name = "TX_TELEFONO1", length = 12)
    private String telefonoUno;

	@Type(type = "string")
	@Column(name = "TX_TELEFONO2", length = 12)
    private String telefonoDos;

	@Type(type = "string")
	@Column(name = "TX_FAX", length = 12)
    private String fax;

	@Type(type = "string")
	@Column(name = "TX_AREA", length = 20)
    private String area;

	@Type(type = "string")
	@Column(name = "TX_WEB", length = 100)
    private String web;
    
    //Tipo Empresa
	@ManyToOne
	@JoinColumn(name="ID_TIPOCLI")
    private CtTipoCliente tipoCliente;

    //Tipo subsector
	@ManyToOne
	@JoinColumn(name="ID_SUBSECTOR")
    private CtSectores sectores;

	@Type(type = "character")
	@Column(name = "BEXCLIENTE", length = 1)
    private Character ex;

//	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name="F_ALTA", nullable = false)
    private Date fechaAlta;

	@NotNull
	@Type(type="string")
	@Column(name="TX_USUALTA", length = 30)
	private String usuAlta;

//	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name="F_MODI")
	@LastModifiedDate
	private Date fechaMod;

	@Type(type="string")
	@Column(name="TX_USUMODI", length = 12)
	@LastModifiedBy
	private String usuMod;

	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name="F_BAJA")
	private Date fechaBaja;

	@ManyToOne
	@JoinColumn(name = "ID_EMPLEADO_TAM")
	@Type(type = "integer")
	private Empleado empleadoTAM;

	public CtClientes(){}
	
	public CtClientes(Long id, String descripcion, String cif, String direccion, String localidad, String cPostal, String provincia,
					  String pais, String telefonoUno, String telefonoDos, String fax, String area, String web, CtTipoCliente tipoCliente,
					  CtSectores ctSectores, Character ex, Date fechaAlta, String usuAlta, Date fechaMod, String usuMod, Date fechaBaja){
	this.id = id;
		this.descripcion = descripcion;
		this.cif = cif;
		this.direccion = direccion;
		this.localidad = localidad;
		this.cPostal = cPostal;
		this.provincia = provincia;
		this.pais = pais;
		this.telefonoUno = telefonoUno;
		this.telefonoDos = telefonoDos;
		this.fax = fax;
		this.area = area;
		this.web = web;
		this.tipoCliente = tipoCliente;
		this.sectores = sectores;
		this.ex = ex;
		this.fechaAlta = fechaAlta;
		this.usuAlta = usuAlta;
		this.fechaMod = fechaMod;
		this.usuMod = usuMod;
		this.fechaBaja = fechaBaja;
	}

	public CtClientes(String descripcion, String cif, String direccion, String localidad, String cPostal, String provincia,
					  String pais, String telefonoUno, String telefonoDos, String fax, String area, String web, CtTipoCliente tipoCliente,
					  CtSectores sectores, Character ex, Date fechaAlta, String usuAlta, Date fechaMod, String usuMod, Date fechaBaja){
		this.descripcion = descripcion;
		this.cif = cif;
		this.direccion = direccion;
		this.localidad = localidad;
		this.cPostal = cPostal;
		this.provincia = provincia;
		this.pais = pais;
		this.telefonoUno = telefonoUno;
		this.telefonoDos = telefonoDos;
		this.fax = fax;
		this.area = area;
		this.web = web;
		this.tipoCliente = tipoCliente;
		this.sectores = sectores;
		this.ex = ex;
		this.fechaAlta = fechaAlta;
		this.usuAlta = usuAlta;
		this.fechaMod = fechaMod;
		this.usuMod = usuMod;
		this.fechaBaja = fechaBaja;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getCif() {
		return cif;
	}

	public void setCif(String cif) {
		this.cif = cif;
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

	public String getcPostal() {
		return cPostal;
	}

	public void setcPostal(String cPostal) {
		this.cPostal = cPostal;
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

	public String getTelefonoUno() {
		return telefonoUno;
	}

	public void setTelefonoUno(String telefonoUno) {
		this.telefonoUno = telefonoUno;
	}

	public String getTelefonoDos() {
		return telefonoDos;
	}

	public void setTelefonoDos(String telefonoDos) {
		this.telefonoDos = telefonoDos;
	}

	public String getFax() {
		return fax;
	}

	public void setFax(String fax) {
		this.fax = fax;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getWeb() {
		return web;
	}

	public void setWeb(String web) {
		this.web = web;
	}

	public CtTipoCliente getTipoCliente() {
		return tipoCliente;
	}

	public void setTipoCliente(CtTipoCliente tipoCliente) {
		this.tipoCliente = tipoCliente;
	}

	public CtSectores getSubSector() {
		return sectores;
	}

	public void setSubSector(CtSectores ctSectores) {
		this.sectores = ctSectores;
	}

	public Character getEx() {
		return ex;
	}

	public void setEx(Character ex) {
		this.ex = ex;
	}

	public Date getFechaAlta() {
		return fechaAlta;
	}

	public void setFechaAlta(Date fechaAlta) {
		this.fechaAlta = fechaAlta;
	}

	public String getUsuAlta() {
		return usuAlta;
	}

	public void setUsuAlta(String usuAlta) {
		this.usuAlta = usuAlta;
	}

	public Date getFechaMod() {
		return fechaMod;
	}

	public void setFechaMod(Date fechaMod) {
		this.fechaMod = fechaMod;
	}

	public String getUsuMod() {
		return usuMod;
	}

	public void setUsuMod(String usuMod) {
		this.usuMod = usuMod;
	}

	public Date getFechaBaja() {
		return fechaBaja;
	}

	public void setFechaBaja(Date fechaBaja) {
		this.fechaBaja = fechaBaja;
	}
	
	@PrePersist
    public void prePersist() {
        this.fechaAlta = new Date(System.currentTimeMillis());
    }
	
	@PreUpdate
    public void preUpdate() {
        this.fechaMod = new Date(System.currentTimeMillis());
    }

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((area == null) ? 0 : area.hashCode());
		result = prime * result + ((cPostal == null) ? 0 : cPostal.hashCode());
		result = prime * result + ((cif == null) ? 0 : cif.hashCode());
		result = prime * result + ((descripcion == null) ? 0 : descripcion.hashCode());
		result = prime * result + ((direccion == null) ? 0 : direccion.hashCode());
		result = prime * result + ((ex == null) ? 0 : ex.hashCode());
		result = prime * result + ((fax == null) ? 0 : fax.hashCode());
		result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
		result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
		result = prime * result + ((fechaMod == null) ? 0 : fechaMod.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((localidad == null) ? 0 : localidad.hashCode());
		result = prime * result + ((pais == null) ? 0 : pais.hashCode());
		result = prime * result + ((provincia == null) ? 0 : provincia.hashCode());
		result = prime * result + ((sectores == null) ? 0 : sectores.hashCode());
		result = prime * result + ((telefonoDos == null) ? 0 : telefonoDos.hashCode());
		result = prime * result + ((telefonoUno == null) ? 0 : telefonoUno.hashCode());
		result = prime * result + ((tipoCliente == null) ? 0 : tipoCliente.hashCode());
		result = prime * result + ((usuAlta == null) ? 0 : usuAlta.hashCode());
		result = prime * result + ((usuMod == null) ? 0 : usuMod.hashCode());
		result = prime * result + ((web == null) ? 0 : web.hashCode());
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
		CtClientes other = (CtClientes) obj;
		if (area == null) {
			if (other.area != null)
				return false;
		} else if (!area.equals(other.area))
			return false;
		if (cPostal == null) {
			if (other.cPostal != null)
				return false;
		} else if (!cPostal.equals(other.cPostal))
			return false;
		if (cif == null) {
			if (other.cif != null)
				return false;
		} else if (!cif.equals(other.cif))
			return false;
		if (descripcion == null) {
			if (other.descripcion != null)
				return false;
		} else if (!descripcion.equals(other.descripcion))
			return false;
		if (direccion == null) {
			if (other.direccion != null)
				return false;
		} else if (!direccion.equals(other.direccion))
			return false;
		if (ex == null) {
			if (other.ex != null)
				return false;
		} else if (!ex.equals(other.ex))
			return false;
		if (fax == null) {
			if (other.fax != null)
				return false;
		} else if (!fax.equals(other.fax))
			return false;
		if (fechaAlta == null) {
			if (other.fechaAlta != null)
				return false;
		} else if (!fechaAlta.equals(other.fechaAlta))
			return false;
		if (fechaBaja == null) {
			if (other.fechaBaja != null)
				return false;
		} else if (!fechaBaja.equals(other.fechaBaja))
			return false;
		if (fechaMod == null) {
			if (other.fechaMod != null)
				return false;
		} else if (!fechaMod.equals(other.fechaMod))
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
		if (sectores == null) {
			if (other.sectores != null)
				return false;
		} else if (!sectores.equals(other.sectores))
			return false;
		if (telefonoDos == null) {
			if (other.telefonoDos != null)
				return false;
		} else if (!telefonoDos.equals(other.telefonoDos))
			return false;
		if (telefonoUno == null) {
			if (other.telefonoUno != null)
				return false;
		} else if (!telefonoUno.equals(other.telefonoUno))
			return false;
		if (tipoCliente == null) {
			if (other.tipoCliente != null)
				return false;
		} else if (!tipoCliente.equals(other.tipoCliente))
			return false;
		if (usuAlta == null) {
			if (other.usuAlta != null)
				return false;
		} else if (!usuAlta.equals(other.usuAlta))
			return false;
		if (usuMod == null) {
			if (other.usuMod != null)
				return false;
		} else if (!usuMod.equals(other.usuMod))
			return false;
		if (web == null) {
			if (other.web != null)
				return false;
		} else if (!web.equals(other.web))
			return false;
		return true;
	}

	public Empleado getEmpleadoTAM() {
		return empleadoTAM;
	}

	public void setEmpleadoTAM(Empleado empleadoTAM) {
		this.empleadoTAM = empleadoTAM;
	}

	@Override
	public String toString() {
		return "CtClientes{" +
				"id=" + id +
				", descripcion='" + descripcion + '\'' +
				", cif='" + cif + '\'' +
				", direccion='" + direccion + '\'' +
				", localidad='" + localidad + '\'' +
				", cPostal='" + cPostal + '\'' +
				", provincia='" + provincia + '\'' +
				", pais='" + pais + '\'' +
				", telefonoUno='" + telefonoUno + '\'' +
				", telefonoDos='" + telefonoDos + '\'' +
				", fax='" + fax + '\'' +
				", area='" + area + '\'' +
				", web='" + web + '\'' +
				", tipoCliente=" + tipoCliente +
				", ctSectores=" + sectores +
				", ex=" + ex +
				", fechaAlta=" + fechaAlta +
				", usuAlta='" + usuAlta + '\'' +
				", fechaMod=" + fechaMod +
				", usuMod='" + usuMod + '\'' +
				", fechaBaja=" + fechaBaja +
				", empleadoTAM=" + empleadoTAM +
				'}';
	}
}