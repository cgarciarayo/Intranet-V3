package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="PR_CLIENTES")
public class CtClientes {

	@Id
	@Type(type = "integer")
	@Column(name = "idCliente", nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer idCliente;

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

	@NotNull
	@Type(type = "string")
	@Column(name = "TX_PROVINCIA", length = 30, nullable = false)
    private String provincia;

	@NotNull
	@Type(type = "string")
	@Column(name = "TX_PAIS", length = 20, nullable = false)
    private String pais;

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
	@Column(name = "area", length = 20)
    private String area;

	@Type(type = "string")
	@Column(name = "web", length = 100)
    private String web;
    
	@ManyToOne
	@JoinColumn(name="tipoCliente")
    private CtTipoCliente tipoCliente;

	@ManyToOne
	@JoinColumn(name="sector")
    private CtSectores sector;

	@ManyToOne
	@JoinColumn(name = "empleadoTAM")
	private Empleado empleadoTAM;

	@Type(type = "boolean")
	@Column(name = "exCliente")
	private Boolean exCliente;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaAlta")
    private Date fechaAlta;

	@NotNull
	@Type(type="string")
	@Column(name="idCiaUsuarioAlta", length = 4, nullable = false)
	private Integer idCiaUsuarioAlta;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaModi")
	private Date fechaModi;

	@Type(type="integer")
	@Column(name="idCiaUsuarioModi", length = 4)
	private Integer idCiaUsuarioModi;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaBaja")
	private Date fechaBaja;

	@Type(type="integer")
	@Column(name="idCiaUsuarioBaja", length = 4)
	private Integer idCiaUsuarioBaja;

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

	public CtSectores getSector() {
		return sector;
	}

	public void setSector(CtSectores sector) {
		this.sector = sector;
	}

	public Empleado getEmpleadoTAM() {
		return empleadoTAM;
	}

	public void setEmpleadoTAM(Empleado idCiaEmpleadoTAM) {
		this.empleadoTAM = idCiaEmpleadoTAM;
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

	public Date getFechaBaja() {
		return fechaBaja;
	}

	public void setFechaBaja(Date fechaBaja) {
		this.fechaBaja = fechaBaja;
	}

	public Integer getIdCiaUsuarioBaja() {
		return idCiaUsuarioBaja;
	}

	public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		CtClientes that = (CtClientes) o;
		return idCliente.equals(that.idCliente) && nombre.equals(that.nombre) && Objects.equals(cif, that.cif) && Objects.equals(direccion, that.direccion) && Objects.equals(localidad, that.localidad) && Objects.equals(codigoPostal, that.codigoPostal) && provincia.equals(that.provincia) && pais.equals(that.pais) && Objects.equals(telefono1, that.telefono1) && Objects.equals(telefono2, that.telefono2) && Objects.equals(fax, that.fax) && Objects.equals(area, that.area) && Objects.equals(web, that.web) && Objects.equals(tipoCliente, that.tipoCliente) && Objects.equals(sector, that.sector) && Objects.equals(empleadoTAM, that.empleadoTAM) && Objects.equals(exCliente, that.exCliente) && Objects.equals(fechaAlta, that.fechaAlta) && idCiaUsuarioAlta.equals(that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) && Objects.equals(fechaBaja, that.fechaBaja) && Objects.equals(idCiaUsuarioBaja, that.idCiaUsuarioBaja);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idCliente, nombre, cif, direccion, localidad, codigoPostal, provincia, pais, telefono1, telefono2, fax, area, web, tipoCliente, sector, empleadoTAM, exCliente, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja);
	}

	@Override
	public String toString() {
		return "CtClientes{" +
				"idCliente=" + idCliente +
				", nombre='" + nombre + '\'' +
				", cif='" + cif + '\'' +
				", direccion='" + direccion + '\'' +
				", localidad='" + localidad + '\'' +
				", codigoPostal='" + codigoPostal + '\'' +
				", provincia='" + provincia + '\'' +
				", pais='" + pais + '\'' +
				", telefono1='" + telefono1 + '\'' +
				", telefono2='" + telefono2 + '\'' +
				", fax='" + fax + '\'' +
				", area='" + area + '\'' +
				", web='" + web + '\'' +
				", tipoCliente=" + tipoCliente +
				", sector=" + sector +
				", idCiaEmpleadoTAM=" + empleadoTAM +
				", exCliente=" + exCliente +
				", fechaAlta=" + fechaAlta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
				", fechaModi=" + fechaModi +
				", idCiaUsuarioModi=" + idCiaUsuarioModi +
				", fechaBaja=" + fechaBaja +
				", idCiaUsuarioBaja=" + idCiaUsuarioBaja +
				'}';
	}
}