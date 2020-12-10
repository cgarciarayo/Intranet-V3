package es.futurespace.intranet.entity.mantenimiento;

import com.fasterxml.jackson.annotation.JsonIgnore;
import es.futurespace.intranet.entity.Authority;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A Empleado.
 */
@Entity
@Table(name = "EM_EMPLEADOS")
public class Empleado implements Serializable {

	@Id
	@Type(type = "long")
	@Column(name = "ID_EMPLEADO", nullable = false)
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Type(type = "integer")
	@Column(name = "ID_EMPLEADO_CIA", nullable = false)
	private Integer idEmpleadoCia;

	@ManyToOne
	@JoinColumn(name = "ID_EMPLEADO_MA")
	@Type(type = "integer")
	private Empleado empleadoResponsable;

	@Type(type = "string")
	@Column(name = "TX_NOMBRE", length = 30, nullable = false)
	private String nombre;

	@Type(type = "string")
	@Column(name = "TX_APELLIDO1", length = 40, nullable = false)
	private String primerApellido;

	@Type(type = "string")
	@Column(name = "TX_APELLIDO2", length = 40, nullable = false)
	private String segundoApellido;

	@Type(type = "string")
	@Column(name = "TX_EMAIL", length = 40)
	private String email;

	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "F_ALTA_CIA")
	private Date fechaAltaCia;

	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "F_BAJA_CIA")
	private Date fechaBajaCia;

	@Type(type = "big_decimal")
	@Column(name = "N_HORASCTTO", precision = 5, scale = 2)
	private BigDecimal horasContrato;

	@OneToOne
	@JoinColumn(name = "ID_PUESTO")
	@Type(type = "integer")
	private CtPuestos puestos;

	// Auditing
	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "F_ALTA", nullable = false)
	private java.util.Date fechaAlta;

	@Type(type = "string")
	@Column(name = "TX_USUALTA", length = 30, nullable = false)
	private String usuarioAlta;

	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "F_MODI")
	private java.util.Date fechaModificacion;

	@Type(type = "string")
	@Column(name = "TX_USUMODI", length = 30)
	private String usuarioModificacion;

	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "F_BAJA")
	private Date fechaBaja;

	@Type(type = "string")
	@Column(name = "TX_NUM_TARJETA", length = 45)
	private String numTarjeta;

	@Type(type = "int")
	@Column(name = "N_VACFUTURO")
	private Integer numVacacionesFuturas;

	@Type(type = "int")
	@Column(name = "N_VACPASADO")
	private Integer numVacacionesPasadas;

	@Type(type = "int")
	@Column(name = "N_VACPRESENTE")
	private Integer numVacacionesPresentes;

	@Type(type = "string")
	@Column(name= "numeroCuentaBancaria", length = 50)
	private  String numeroCuentaBancaria;

	@Type(type = "string")
	@Column(name="TX_PROCEDENCIA",length = 15)
	private String txProcedencia;

	@Type(type = "org.hibernate.type.NumericBooleanType")
	@Column(name="EXCLUIDO_NOTIFICACIONES",length = 15)
	private boolean excluirAlarmas;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(
			name = "EM_ROLES_EMPLEADO",
			joinColumns = {@JoinColumn(name = "idCiaEmpleado", referencedColumnName = "ID_EMPLEADO_CIA")},
			inverseJoinColumns = {@JoinColumn(name = "idRol", referencedColumnName = "idRol")})
	private List<Authority> authorities = new ArrayList<>();

	public Empleado() {
	}
	
//	public Empleado(Empleado empleado) {
//		this.id = empleado.id;
//		this.idEmpleadoCia = empleado.idEmpleadoCia;
//		this.nombre = empleado.nombre;
//		this.primerApellido = empleado.primerApellido;
//		this.segundoApellido = empleado.segundoApellido;
//		this.email = empleado.email;
//		this.fechaAltaCia = empleado.fechaAltaCia;
//		this.fechaBajaCia = empleado.fechaBajaCia;
//		this.horasContrato = empleado.horasContrato;
//		this.usuarioAlta = empleado.usuarioAlta;
//		this.usuarioModificacion = empleado.usuarioModificacion;
//		this.puestos = empleado.puestos;
//		this.numTarjeta = empleado.numTarjeta;
//		this.numVacacionesPresentes = empleado.numVacacionesPresentes;
//		this.numVacacionesPasadas = empleado.numVacacionesPasadas;
//		this.numVacacionesFuturas = empleado.numVacacionesFuturas;
//		this.numeroCuentaBancaria = empleado.numeroCuentaBancaria;
//		this.txProcedencia=empleado.txProcedencia;
//		this.authorities = empleado.authorities;
//	}

	public Empleado(Empleado empleado) {
		this.idEmpleadoCia = empleado.idEmpleadoCia;
		this.nombre = empleado.nombre;
		this.primerApellido = empleado.primerApellido;
		this.segundoApellido = empleado.segundoApellido;
		this.authorities = empleado.authorities;
	}

	public Empleado(Long id, Integer idEmpleadoCia, Empleado empleadoResponsable, String nombre, String primerApellido,
					String segundoApellido, String email, Date fechaAltaCia, Date fechaBajaCia, BigDecimal horasContrato,
					CtPuestos puestos, String usuarioAlta, String usuarioModificacion, Date fechaBaja, String numTarjeta,
					int numVacacionesPresentes, int numVacacionesPasadas, int numVacacionesFuturas, String numeroCuentaBancaria,
					String txProcedencia, List<Authority> authorities) {
		super();
		this.id = id;
		this.idEmpleadoCia = idEmpleadoCia;
		this.empleadoResponsable = empleadoResponsable;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
		this.fechaAltaCia = fechaAltaCia;
		this.fechaBajaCia = fechaBajaCia;
		this.horasContrato = horasContrato;
		this.puestos = puestos;
		this.usuarioAlta = usuarioAlta;
		this.usuarioModificacion = usuarioModificacion;
		this.fechaBaja = fechaBaja;
		this.numTarjeta = numTarjeta;
		this.numVacacionesPresentes = numVacacionesPresentes;
		this.numVacacionesPasadas = numVacacionesPasadas;
		this.numVacacionesFuturas = numVacacionesFuturas;
		this.numeroCuentaBancaria = numeroCuentaBancaria;
		this.txProcedencia=txProcedencia;
		this.authorities = authorities;
	}

	public Empleado(Integer idEmpleadoCia, Empleado empleadoResponsable, String nombre, String primerApellido,
					String segundoApellido, String email, Date fechaAltaCia, Date fechaBajaCia, BigDecimal horasContrato,
					CtPuestos puestos, String usuarioAlta, String usuarioModificacion, Date fechaBaja,
					String numTarjeta, int numVacacionesPresentes, int numVacacionesPasadas, int numVacacionesFuturas,
					String numeroCuentaBancaria, String txProcedencia, List<Authority> authorities) {
		super();
		this.idEmpleadoCia = idEmpleadoCia;
		this.empleadoResponsable = empleadoResponsable;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
		this.fechaAltaCia = fechaAltaCia;
		this.fechaBajaCia = fechaBajaCia;
		this.horasContrato = horasContrato;
		this.puestos = puestos;
		this.usuarioAlta = usuarioAlta;
		this.fechaModificacion = fechaModificacion;
		this.usuarioModificacion = usuarioModificacion;
		this.fechaBaja = fechaBaja;
		this.numTarjeta = numTarjeta;
		this.numVacacionesPresentes = numVacacionesPresentes;
		this.numVacacionesPasadas = numVacacionesPasadas;
		this.numVacacionesFuturas = numVacacionesFuturas;
		this.numeroCuentaBancaria = numeroCuentaBancaria;
		this.txProcedencia=txProcedencia;
		this.authorities = authorities;
		}

	public Empleado(Long id, Integer idEmpleadoCia, Empleado empleadoResponsable, String nombre, String primerApellido,
					String segundoApellido, String email, Date fechaAltaCia, Date fechaBajaCia, BigDecimal horasContrato,
					CtPuestos puestos, String usuarioAlta,
					Date fechaModificacion, String usuarioModificacion, Date fechaBaja, String numTarjeta,
					Integer numVacacionesFuturas, Integer numVacacionesPasadas, Integer numVacacionesPresentes,
					String numeroCuentaBancaria, String txProcedencia, boolean excluirAlarmas, List<Authority> authorities) {
		this.id = id;
		this.idEmpleadoCia = idEmpleadoCia;
		this.empleadoResponsable = empleadoResponsable;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
		this.fechaAltaCia = fechaAltaCia;
		this.fechaBajaCia = fechaBajaCia;
		this.horasContrato = horasContrato;
		this.puestos = puestos;
		this.usuarioAlta = usuarioAlta;
		this.fechaModificacion = fechaModificacion;
		this.usuarioModificacion = usuarioModificacion;
		this.fechaBaja = fechaBaja;
		this.numTarjeta = numTarjeta;
		this.numVacacionesFuturas = numVacacionesFuturas;
		this.numVacacionesPasadas = numVacacionesPasadas;
		this.numVacacionesPresentes = numVacacionesPresentes;
		this.numeroCuentaBancaria = numeroCuentaBancaria;
		this.txProcedencia = txProcedencia;
		this.excluirAlarmas = excluirAlarmas;
		this.authorities = authorities;
	}

	public Empleado(Integer idEmpleadoCia, String nombre, String primerApellido, String segundoApellido, String email) {
		this.idEmpleadoCia = idEmpleadoCia;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
	}

	public Empleado(Integer idEmpleadoCia, String nombre, String primerApellido, String segundoApellido, String email, List<Authority> authorities) {
		this.idEmpleadoCia = idEmpleadoCia;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
		this.authorities = authorities;
	}

	public Empleado(Integer idEmpleadoCia, String nombre, String primerApellido, String segundoApellido, List<Authority> authorities) {
		this.idEmpleadoCia = idEmpleadoCia;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.authorities = authorities;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Integer getIdEmpleadoCia() {
		return idEmpleadoCia;
	}

	public void setIdEmpleadoCia(Integer idEmpleadoCia) {
		this.idEmpleadoCia = idEmpleadoCia;
	}

	public Empleado getEmpleadoResponsable() {
		return empleadoResponsable;
	}

	public void setEmpleadoResponsable(Empleado empleadoResponsable) {
		this.empleadoResponsable = empleadoResponsable;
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

	public Date getFechaAltaCia() {
		return fechaAltaCia;
	}

	public void setFechaAltaCia(Date fechaAltaComp) {
		this.fechaAltaCia = fechaAltaComp;
	}

	public Date getFechaBajaCia() {
		return fechaBajaCia;
	}

	public void setFechaBajaCia(Date fechaBajaComp) {
		this.fechaBajaCia = fechaBajaComp;
	}

	public BigDecimal getHorasContrato() {
		return horasContrato;
	}

	public void setHorasContrato(BigDecimal horasContrato) {
		this.horasContrato = horasContrato;
	}

	public CtPuestos getPuestos() {
		return puestos;
	}

	public void setPuestos(CtPuestos puestos) {
		this.puestos = puestos;
	}

	public java.util.Date getFechaAlta() {
		return fechaAlta;
	}

	public String getUsuarioAlta() {
		return usuarioAlta;
	}

	public void setUsuarioAlta(String usuarioAlta) {
		this.usuarioAlta = usuarioAlta;
	}

	public java.util.Date getFechaModificacion() {
		return fechaModificacion;
	}

	public void setFechaModificacion(Date fechaModificacion) {
		this.fechaModificacion = fechaModificacion;
	}

	public String getUsuarioModificacion() {
		return usuarioModificacion;
	}

	public void setUsuarioModificacion(String usuarioModificacion) {
		this.usuarioModificacion = usuarioModificacion;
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
		this.fechaModificacion = new Date(System.currentTimeMillis());
	}

	public String getNumTarjeta() {
		return numTarjeta;
	}

	public void setNumTarjeta(String numTarjeta) {
		this.numTarjeta = numTarjeta;
	}

	public Integer getNumVacacionesFuturas() {
		return numVacacionesFuturas;
	}

	public void setNumVacacionesFuturas(Integer numVacacionesFuturas) {
		this.numVacacionesFuturas = numVacacionesFuturas;
	}

	public Integer getNumVacacionesPasadas() {
		return numVacacionesPasadas;
	}

	public void setNumVacacionesPasadas(Integer numVacacionesPasadas) {
		this.numVacacionesPasadas = numVacacionesPasadas;
	}

	public Integer getNumVacacionesPresentes() {
		return numVacacionesPresentes;
	}

	public void setNumVacacionesPresentes(Integer numVacacionesPresentes) {
		this.numVacacionesPresentes = numVacacionesPresentes;
	}

	public String getNumeroCuentaBancaria(){ return numeroCuentaBancaria;}

	public void setNumeroCuentaBancaria(String numeroCuentaBancaria){this.numeroCuentaBancaria = numeroCuentaBancaria;}

	public  String getTxProcedencia (){	return this.txProcedencia;}

	public void setTxProcedencia(String txProcedencia){this.txProcedencia=txProcedencia;}

	public List<Authority> getAuthorities() {
		return authorities;
	}

	public void setAuthorities(List<Authority> authorities) {
		this.authorities = authorities;
	}

	public Boolean hasAuthority(Authority authority) {
		return authorities.contains(authority);
	}


	public boolean isExcluirAlarmas() {
		return excluirAlarmas;
	}

	public void setExcluirAlarmas(boolean excluirAlarmas) {
		this.excluirAlarmas = excluirAlarmas;
	}

	@Override
	public String toString() {
		return "Empleado{" +
				"id=" + id +
				", idEmpleadoCia=" + idEmpleadoCia +
				", empleadoResponsable=" + empleadoResponsable +
				", nombre='" + nombre + '\'' +
				", primerApellido='" + primerApellido + '\'' +
				", segundoApellido='" + segundoApellido + '\'' +
				", email='" + email + '\'' +
				", fechaAltaCia=" + fechaAltaCia +
				", fechaBajaCia=" + fechaBajaCia +
				", horasContrato=" + horasContrato +
				", puestos=" + puestos +
				", fechaAlta=" + fechaAlta +
				", usuarioAlta='" + usuarioAlta + '\'' +
				", fechaModificacion=" + fechaModificacion +
				", usuarioModificacion='" + usuarioModificacion + '\'' +
				", fechaBaja=" + fechaBaja +
				", numTarjeta='" + numTarjeta + '\'' +
				", numVacacionesFuturas='" + numVacacionesFuturas + '\'' +
				", numVacacionesPasadas='" + numVacacionesPasadas + '\'' +
				", numVacacionesPresentes='" + numVacacionesPresentes + '\'' +
				", numeroCuentaBancaria='" + numeroCuentaBancaria + '\'' +
				", txProcedencia='" + txProcedencia + '\'' +
				", excluirAlarmas=" + excluirAlarmas +
				", authorities=" + authorities +
				'}';
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((email == null) ? 0 : email.hashCode());
		result = prime * result + ((empleadoResponsable == null) ? 0 : empleadoResponsable.hashCode());
		result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
		result = prime * result + ((fechaAltaCia == null) ? 0 : fechaAltaCia.hashCode());
		result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
		result = prime * result + ((fechaBajaCia == null) ? 0 : fechaBajaCia.hashCode());
		result = prime * result + ((fechaModificacion == null) ? 0 : fechaModificacion.hashCode());
		result = prime * result + ((horasContrato == null) ? 0 : horasContrato.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((idEmpleadoCia == null) ? 0 : idEmpleadoCia.hashCode());
		result = prime * result + ((nombre == null) ? 0 : nombre.hashCode());
		result = prime * result + ((primerApellido == null) ? 0 : primerApellido.hashCode());
		result = prime * result + ((segundoApellido == null) ? 0 : segundoApellido.hashCode());
		result = prime * result + ((puestos == null) ? 0 : puestos.hashCode());
		result = prime * result + ((usuarioAlta == null) ? 0 : usuarioAlta.hashCode());
		result = prime * result + ((usuarioModificacion == null) ? 0 : usuarioModificacion.hashCode());
		result = prime * result + ((numTarjeta == null) ? 0 : numTarjeta.hashCode());
		result = prime * result + ((numVacacionesFuturas == null) ? 0 : numVacacionesFuturas.hashCode());
		result = prime * result + ((numVacacionesPasadas == null) ? 0 : numVacacionesPasadas.hashCode());
		result = prime * result + ((numVacacionesPresentes == null) ? 0 : numVacacionesPresentes.hashCode());
		result = prime * result + ((numeroCuentaBancaria == null) ? 0 : numeroCuentaBancaria.hashCode());
		result = prime * result + ((txProcedencia == null) ? 0 : txProcedencia.hashCode());
		result = prime * result + ((authorities == null) ? 0 : authorities.hashCode());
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
		Empleado other = (Empleado) obj;
		if (email == null) {
			if (other.email != null)
				return false;
		} else if (!email.equals(other.email))
			return false;
		if (empleadoResponsable == null) {
			if (other.empleadoResponsable != null)
				return false;
		} else if (!empleadoResponsable.equals(other.empleadoResponsable))
			return false;
		if (numVacacionesFuturas == null) {
			if (other.numVacacionesFuturas != null)
				return false;
		} else if (!numVacacionesFuturas.equals(other.numVacacionesFuturas))
			return false;
		if (numVacacionesPasadas == null) {
			if (other.numVacacionesPasadas != null)
				return false;
		} else if (!numVacacionesPasadas.equals(other.numVacacionesPasadas))
			return false;
		if (numVacacionesPresentes == null) {
			if (other.numVacacionesPresentes != null)
				return false;
		} else if (!numVacacionesPresentes.equals(other.numVacacionesPresentes))
			return false;
		if (fechaAlta == null) {
			if (other.fechaAlta != null)
				return false;
		} else if (!fechaAlta.equals(other.fechaAlta))
			return false;
		if (fechaAltaCia == null) {
			if (other.fechaAltaCia != null)
				return false;
		} else if (!fechaAltaCia.equals(other.fechaAltaCia))
			return false;
		if (fechaBaja == null) {
			if (other.fechaBaja != null)
				return false;
		} else if (!fechaBaja.equals(other.fechaBaja))
			return false;
		if (fechaBajaCia == null) {
			if (other.fechaBajaCia != null)
				return false;
		} else if (!fechaBajaCia.equals(other.fechaBajaCia))
			return false;
		if (fechaModificacion == null) {
			if (other.fechaModificacion != null)
				return false;
		} else if (!fechaModificacion.equals(other.fechaModificacion))
			return false;
		if (horasContrato == null) {
			if (other.horasContrato != null)
				return false;
		} else if (!horasContrato.equals(other.horasContrato))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (idEmpleadoCia == null) {
			if (other.idEmpleadoCia != null)
				return false;
		} else if (!idEmpleadoCia.equals(other.idEmpleadoCia))
			return false;
		if (nombre == null) {
			if (other.nombre != null)
				return false;
		} else if (!nombre.equals(other.nombre))
			return false;
		if (primerApellido == null) {
			if (other.primerApellido != null)
				return false;
		} else if (!primerApellido.equals(other.primerApellido))
			return false;
		if (segundoApellido == null) {
			if (other.segundoApellido != null)
				return false;
		} else if (!segundoApellido.equals(other.segundoApellido))
			return false;
		if (puestos == null) {
			if (other.puestos != null)
				return false;
		} else if (!puestos.equals(other.puestos))
			return false;
		if (usuarioAlta == null) {
			if (other.usuarioAlta != null)
				return false;
		} else if (!usuarioAlta.equals(other.usuarioAlta))
			return false;
		if (usuarioModificacion == null) {
			if (other.usuarioModificacion != null)
				return false;
		} else if (!usuarioModificacion.equals(other.usuarioModificacion))
			return false;
		if (numTarjeta == null) {
			if (other.numTarjeta != null)
				return false;
		} else if (!numTarjeta.equals(other.numTarjeta))
			return false;
		if (numeroCuentaBancaria == null) {
			if (other.numeroCuentaBancaria != null)
				return false;
		} else if (!numeroCuentaBancaria.equals(other.numeroCuentaBancaria))
			return false;

		if (txProcedencia == null) {
			if (other.txProcedencia != null)
				return false;
		} else if (!txProcedencia.equals(other.txProcedencia))
			return false;

		if (authorities == null) {
			if (other.authorities != null)
				return false;
		} else if (!authorities.equals(other.authorities))
			return false;

		return true;
	}
}
