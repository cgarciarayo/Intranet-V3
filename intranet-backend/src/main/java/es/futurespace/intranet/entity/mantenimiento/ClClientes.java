package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import org.hibernate.annotations.Type;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CL_CLIENTES")
public class ClClientes {

	@Id
	@Type(type = "integer")
	@Column(name = "idCliente", nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer idCliente;

	@NotNull
	@Type(type = "string")
	@Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

	@Type(type = "string")
	@Column(name = "cif", length = 9)
    private String cif;

	@Type(type = "string")
	@Column(name = "direccion", length = 100)
    private String direccion;

	@Type(type = "string")
	@Column(name = "localidad", length = 30)
    private String localidad;

	@Type(type = "string")
	@Column(name = "codigoPostal", length = 5)
    private String codigoPostal;

	@ManyToOne
	@JoinColumn(name= "provincia")
	private CtProvincias provincia;

	@ManyToOne
	@JoinColumn(name= "pais")
	private CtPaises pais;

	@Type(type = "string")
	@Column(name = "telefono1", length = 12)
    private String telefono1;

	@Type(type = "string")
	@Column(name = "telefono2", length = 12)
    private String telefono2;

	@Type(type = "string")
	@Column(name = "fax", length = 12)
    private String fax;

	@Type(type = "string")
	@Column(name = "web", length = 100)
    private String web;

	@ManyToOne
	@JoinColumn(name= "idTipoCliente")
	private CtTiposCliente tipoCliente;

	@ManyToOne
	@JoinColumn(name= "idSector")
	private CtSectores sector;

	@Column(name = "idCiaEmpleadoTamSdm")
	private Integer idCiaEmpleadoTamSdm;

	@ManyToOne
	@JoinColumn(name= "idCiaEmpleadoTamSdm", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
	private EmEmpleados empleadoTAM;

	@Type(type = "boolean")
	@Column(name = "exCliente")
	private Boolean exCliente;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaAlta")
    private Date fechaAlta;

	@NotNull
	@Type(type="integer")
	@Column(name="idCiaUsuarioAlta", length = 4, nullable = false)
	private Integer idCiaUsuarioAlta;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaModi")
	private Date fechaModi;

	@Type(type="integer")
	@Column(name="idCiaUsuarioModi", length = 4)
	private Integer idCiaUsuarioModi;

	public ClClientes(Integer idCliente, String nombre) {
		this.idCliente = idCliente;
		this.nombre = nombre;
	}

  public ClClientes() {

  }

  public ClClientes(Integer idCliente, String nombre, String cif, String direccion, String localidad, String codigoPostal, CtProvincias provincia, CtPaises pais, String telefono1, String telefono2, String fax, String web, CtTiposCliente tipoCliente, CtSectores sector, Integer idCiaEmpleadoTamSdm, EmEmpleados emTAM, Boolean exCliente) {
      this.idCliente = idCliente;
      this.nombre = nombre;
      this.cif = cif;
      this.direccion = direccion;
      this.localidad = localidad;
      this.codigoPostal = codigoPostal;
      this.provincia = provincia;
      this.pais = pais;
      this.telefono1 = telefono1;
      this.telefono2 = telefono2;
      this.fax = fax;
      this.web = web;
      this.tipoCliente = tipoCliente;
      this.sector = sector;
      this.idCiaEmpleadoTamSdm = idCiaEmpleadoTamSdm;
      this.empleadoTAM = emTAM != null ? new EmEmpleados(emTAM.getIdCiaEmpleado(), emTAM.getNombre(), emTAM.getPrimerApellido(), emTAM.getSegundoApellido(), emTAM.getEmail()) : null;
      this.exCliente = exCliente;
  }

    public Integer getIdCliente() {
		return idCliente;
	}

	public void setIdCliente(Integer idCliente) {
		this.idCliente = idCliente;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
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

	public String getCodigoPostal() {
		return codigoPostal;
	}

	public void setCodigoPostal(String codigoPostal) {
		this.codigoPostal = codigoPostal;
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

	public String getFax() {
		return fax;
	}

	public void setFax(String fax) {
		this.fax = fax;
	}

	public String getWeb() {
		return web;
	}

	public void setWeb(String web) {
		this.web = web;
	}

	public CtTiposCliente getTipoCliente() {
		return tipoCliente;
	}

	public void setTipoCliente(CtTiposCliente tipoCliente) {
		this.tipoCliente = tipoCliente;
	}

	public CtSectores getSector() {
		return sector;
	}

	public void setSector(CtSectores sector) {
		this.sector = sector;
	}

	public EmEmpleados getEmpleadoTAM() {
		return empleadoTAM;
	}

	public Integer getIdCiaEmpleadoTamSdm() {
		return idCiaEmpleadoTamSdm;
	}

	public void setIdCiaEmpleadoTamSdm(Integer idCiaEmpleadoTAM) {
		this.idCiaEmpleadoTamSdm = idCiaEmpleadoTAM;
	}

	public void setEmpleadoTAM(EmEmpleados empleadoTAM) {
		this.empleadoTAM = empleadoTAM;
	}

	public Boolean getExCliente() {
		return exCliente;
	}

	public void setExCliente(Boolean exCliente) {
		this.exCliente = exCliente;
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
		ClClientes that = (ClClientes) o;
		return idCliente.equals(that.idCliente) && Objects.equals(nombre, that.nombre) && Objects.equals(cif, that.cif) && Objects.equals(direccion, that.direccion) && Objects.equals(localidad, that.localidad) && Objects.equals(codigoPostal, that.codigoPostal) && Objects.equals(provincia, that.provincia) && Objects.equals(pais, that.pais) && Objects.equals(telefono1, that.telefono1) && Objects.equals(telefono2, that.telefono2) && Objects.equals(fax, that.fax) && Objects.equals(web, that.web) && Objects.equals(tipoCliente, that.tipoCliente) && Objects.equals(sector, that.sector) && Objects.equals(empleadoTAM, that.empleadoTAM) && Objects.equals(exCliente, that.exCliente) && Objects.equals(fechaAlta, that.fechaAlta) && idCiaUsuarioAlta.equals(that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idCliente, nombre, cif, direccion, localidad, codigoPostal, provincia, pais, telefono1, telefono2, fax, web, tipoCliente, sector, empleadoTAM, exCliente, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi);
	}

	@Override
	public String toString() {
		return "ClClientes{" +
				"idCliente=" + idCliente +
				", nombre='" + nombre + '\'' +
				", cif='" + cif + '\'' +
				", direccion='" + direccion + '\'' +
				", localidad='" + localidad + '\'' +
				", codigoPostal='" + codigoPostal + '\'' +
				", provincia=" + provincia +
				", pais=" + pais +
				", telefono1='" + telefono1 + '\'' +
				", telefono2='" + telefono2 + '\'' +
				", fax='" + fax + '\'' +
				", web='" + web + '\'' +
				", tipoCliente=" + tipoCliente +
				", sector=" + sector +
				", empleadoTAM=" + empleadoTAM +
				", exCliente=" + exCliente +
				", fechaAlta=" + fechaAlta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
				", fechaModi=" + fechaModi +
				", idCiaUsuarioModi=" + idCiaUsuarioModi +
				'}';
	}
}