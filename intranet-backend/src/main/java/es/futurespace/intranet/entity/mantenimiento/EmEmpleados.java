package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.oficinas.CtOficinas;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.*;

@Entity
@Table(name = "EM_EMPLEADOS")
public class EmEmpleados implements Serializable {

	@Id
	@Column(name = "idEmpleado", nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer idEmpleado;

	@Column(name = "idCiaEmpleado", nullable = false)
	private Integer idCiaEmpleado;

	@Column(name = "idCiaManager")
	private Integer idCiaManager;

	@Column(name = "nombre", nullable = false)
	private String nombre;

	@Column(name = "primerApellido", nullable = false)
	private String primerApellido;

	@Column(name = "segundoApellido")
	private String segundoApellido;

	@Column(name = "email")
	private String email;

	@Column(name = "idPuesto")
	private Integer idPuesto;

	@Column(name = "horasSemanales")
	private BigDecimal horasSemanales;

	@Column(name = "fechaAltaCia")
	private Date fechaAltaCia;

	@Column(name = "fechaBajaCia")
	private Date fechaBajaCia;

	@Column(name = "diasVacacionesPasado")
	private Integer diasVacacionesPasado;

	@Column(name = "diasVacaciones")
	private Integer diasVacaciones;

	@Column(name = "diasVacacionesFuturo")
	private Integer diasVacacionesFuturo;

	@Column(name = "diasVacacionesTotales")
	private Integer diasVacacionesTotal;

	@Column(name = "cuentaBancaria")
	private String cuentaBancaria;

	@Column(name = "idOficina")
	private Integer idOficina;

	@Column(name = "tarjeta")
	private String tarjeta;

	@Column(name = "excluidoNotificaciones")
	private boolean excluidoNotificaciones;

	@Column(name = "fechaAlta")
	private java.util.Date fechaAlta;

	@Column(name = "idCiaUsuarioAlta", nullable = false)
	private Integer idCiaUsuarioAlta;

	@Column(name = "fechaModi")
	private java.util.Date fechaModi;

	@Column(name = "idCiaUsuarioModi")
	private Integer idCiaUsuarioModi;

	@Column(name = "fechaBaja")
	private java.util.Date fechaBaja;

	@Column(name = "idCiaUsuarioBaja")
	private Integer idCiaUsuarioBaja;

	@ManyToOne
	@JoinColumn(name= "idOficina", nullable = false,
			referencedColumnName = "idOficina", insertable = false, updatable = false)
	private CtOficinas oficina;

	@ManyToOne
	@JoinColumn(name= "idPuesto", nullable = false,
			referencedColumnName = "idPuesto", insertable = false, updatable = false)
	private CtPuestos puesto;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(
			name = "EM_ROLES_EMPLEADO",
			joinColumns = {@JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado")},
			inverseJoinColumns = {@JoinColumn(name = "idRol", referencedColumnName = "idRol")})
	private final List<Authority> authorities = new ArrayList<>();

	public EmEmpleados(){}

	public EmEmpleados(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email) {
		this.idCiaEmpleado = idCiaEmpleado;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
	}

	public Integer getIdEmpleado() {
		return idEmpleado;
	}

	public void setIdEmpleado(Integer idEmpleado) {
		this.idEmpleado = idEmpleado;
	}

	public Integer getIdCiaEmpleado() {
		return idCiaEmpleado;
	}

	public void setIdCiaEmpleado(Integer idCiaEmpleado) {
		this.idCiaEmpleado = idCiaEmpleado;
	}

	public Integer getIdCiaManager() {
		return idCiaManager;
	}

	public void setIdCiaManager(Integer idCiaManager) {
		this.idCiaManager = idCiaManager;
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

	public void setPrimerApellido(String primerApellido) {
		this.primerApellido = primerApellido;
	}

	public String getSegundoApellido() {
		return segundoApellido;
	}

	public void setSegundoApellido(String segundoApellido) {
		this.segundoApellido = segundoApellido;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Integer getIdPuesto() {
		return idPuesto;
	}

	public void setIdPuesto(Integer idPuesto) {
		this.idPuesto = idPuesto;
	}

	public BigDecimal getHorasSemanales() {
		return horasSemanales;
	}

	public void setHorasSemanales(BigDecimal horasSemanales) {
		this.horasSemanales = horasSemanales;
	}

	public Date getFechaAltaCia() {
		return fechaAltaCia;
	}

	public void setFechaAltaCia(Date fechaAltaCia) {
		this.fechaAltaCia = fechaAltaCia;
	}

	public Date getFechaBajaCia() {
		return fechaBajaCia;
	}

	public void setFechaBajaCia(Date fechaBajaCia) {
		this.fechaBajaCia = fechaBajaCia;
	}

	public Integer getDiasVacacionesPasado() {
		return diasVacacionesPasado;
	}

	public void setDiasVacacionesPasado(Integer diasVacacionesPasado) {
		this.diasVacacionesPasado = diasVacacionesPasado;
	}

	public Integer getDiasVacaciones() {
		return diasVacaciones;
	}

	public void setDiasVacaciones(Integer diasVacaciones) {
		this.diasVacaciones = diasVacaciones;
	}

	public Integer getDiasVacacionesFuturo() {
		return diasVacacionesFuturo;
	}

	public void setDiasVacacionesFuturo(Integer diasVacacionesFuturo) {
		this.diasVacacionesFuturo = diasVacacionesFuturo;
	}

	public Integer getDiasVacacionesTotal() {
		return diasVacacionesTotal;
	}

	public void setDiasVacacionesTotal(Integer diasVacacionesTotal) {
		this.diasVacacionesTotal = diasVacacionesTotal;
	}

	public String getCuentaBancaria() {
		return cuentaBancaria;
	}

	public void setCuentaBancaria(String cuentaBancaria) {
		this.cuentaBancaria = cuentaBancaria;
	}

	public Integer getIdOficina() {
		return idOficina;
	}

	public void setIdOficina(Integer idOficina) {
		this.idOficina = idOficina;
	}

	public String getTarjeta() {
		return tarjeta;
	}

	public void setTarjeta(String tarjeta) {
		this.tarjeta = tarjeta;
	}

	public boolean isExcluidoNotificaciones() {
		return excluidoNotificaciones;
	}

	public void setExcluidoNotificaciones(boolean excluidoNotificaciones) {
		this.excluidoNotificaciones = excluidoNotificaciones;
	}

	public java.util.Date getFechaAlta() {
		return fechaAlta;
	}

	public Integer getIdCiaUsuarioAlta() {
		return idCiaUsuarioAlta;
	}

	public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
	}

	public java.util.Date getFechaModi() {
		return fechaModi;
	}

	public Integer getIdCiaUsuarioModi() {
		return idCiaUsuarioModi;
	}

	public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
		this.idCiaUsuarioModi = idCiaUsuarioModi;
	}

	public java.util.Date getFechaBaja() {
		return fechaBaja;
	}

	public void setFechaBaja(java.util.Date fechaBaja) {
		this.fechaBaja = fechaBaja;
	}

	public Integer getIdCiaUsuarioBaja() {
		return idCiaUsuarioBaja;
	}

	public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	public CtOficinas getOficina() {
		return oficina;
	}

	public void setOficina(CtOficinas oficina) {
		this.oficina = oficina;
	}

	public CtPuestos getPuesto() {
		return puesto;
	}

	public void setPuesto(CtPuestos puesto) {
		this.puesto = puesto;
	}

	public List<Authority> getAuthorities() {
		return authorities;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		EmEmpleados empleados = (EmEmpleados) o;
		return excluidoNotificaciones == empleados.excluidoNotificaciones
				&& Objects.equals(idEmpleado, empleados.idEmpleado)
				&& Objects.equals(idCiaEmpleado, empleados.idCiaEmpleado)
				&& Objects.equals(idCiaManager, empleados.idCiaManager)
				&& Objects.equals(nombre, empleados.nombre)
				&& Objects.equals(primerApellido, empleados.primerApellido)
				&& Objects.equals(segundoApellido, empleados.segundoApellido)
				&& Objects.equals(email, empleados.email)
				&& Objects.equals(idPuesto, empleados.idPuesto)
				&& Objects.equals(horasSemanales, empleados.horasSemanales)
				&& Objects.equals(fechaAltaCia, empleados.fechaAltaCia)
				&& Objects.equals(fechaBajaCia, empleados.fechaBajaCia)
				&& Objects.equals(diasVacacionesPasado, empleados.diasVacacionesPasado)
				&& Objects.equals(diasVacaciones, empleados.diasVacaciones)
				&& Objects.equals(diasVacacionesFuturo, empleados.diasVacacionesFuturo)
				&& Objects.equals(diasVacacionesTotal, empleados.diasVacacionesTotal)
				&& Objects.equals(cuentaBancaria, empleados.cuentaBancaria)
				&& Objects.equals(idOficina, empleados.idOficina)
				&& Objects.equals(tarjeta, empleados.tarjeta)
				&& Objects.equals(fechaAlta, empleados.fechaAlta)
				&& Objects.equals(idCiaUsuarioAlta, empleados.idCiaUsuarioAlta)
				&& Objects.equals(fechaModi, empleados.fechaModi)
				&& Objects.equals(idCiaUsuarioModi, empleados.idCiaUsuarioModi)
				&& Objects.equals(fechaBaja, empleados.fechaBaja)
				&& Objects.equals(idCiaUsuarioBaja, empleados.idCiaUsuarioBaja)
				&& Objects.equals(oficina, empleados.oficina)
				&& Objects.equals(puesto, empleados.puesto)
				&& Objects.equals(authorities, empleados.authorities);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idEmpleado, idCiaEmpleado, idCiaManager, nombre, primerApellido, segundoApellido, email,
				idPuesto, horasSemanales, fechaAltaCia, fechaBajaCia, diasVacacionesPasado, diasVacaciones,
				diasVacacionesFuturo, diasVacacionesTotal, cuentaBancaria, idOficina, tarjeta, excluidoNotificaciones,
				fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja, oficina, puesto,
				authorities);
	}

	@Override
	public String toString() {
		return "EmEmpleados{" +
				"idEmpleado=" + idEmpleado +
				", idCiaEmpleado=" + idCiaEmpleado +
				", idCiaManager=" + idCiaManager +
				", nombre='" + nombre + '\'' +
				", primerApellido='" + primerApellido + '\'' +
				", segundoApellido='" + segundoApellido + '\'' +
				", email='" + email + '\'' +
				", idPuesto=" + idPuesto +
				", horasSemanales=" + horasSemanales +
				", fechaAltaCia=" + fechaAltaCia +
				", fechaBajaCia=" + fechaBajaCia +
				", diasVacacionesPasado=" + diasVacacionesPasado +
				", diasVacaciones=" + diasVacaciones +
				", diasVacacionesFuturo=" + diasVacacionesFuturo +
				", diasVacacionesTotal=" + diasVacacionesTotal +
				", cuentaBancaria='" + cuentaBancaria + '\'' +
				", idOficina=" + idOficina +
				", tarjeta='" + tarjeta + '\'' +
				", excluidoNotificaciones=" + excluidoNotificaciones +
				", fechaAlta=" + fechaAlta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
				", fechaModi=" + fechaModi +
				", idCiaUsuarioModi=" + idCiaUsuarioModi +
				", fechaBaja=" + fechaBaja +
				", idCiaUsuarioBaja=" + idCiaUsuarioBaja +
				", oficina=" + oficina +
				", puesto=" + puesto +
				", authorities=" + authorities +
				'}';
	}
}
