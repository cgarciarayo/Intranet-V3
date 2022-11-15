package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.oficinas.CtOficinas;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

	@Column(name = "vacacionesPasadoNoCaducan")
	private boolean vacacionesPasadoNoCaducan;

	@Column(name = "diasVacacionesPresente")
	private Integer diasVacacionesPresente;

	@Column(name = "diasVacacionesFuturo")
	private Integer diasVacacionesFuturo;

	@Column(name = "diasSobreesfuerzo")
	private Integer diasSobreesfuerzo;

	@Column(name = "diasVacacionesTotales")
	private Integer diasVacacionesTotal;

	@Column(name = "cuentaBancaria")
	private String cuentaBancaria;

	@Column(name = "idOficina")
	private Integer idOficina;

	@Column(name = "tarjeta")
	private String tarjeta;

	@Column(name = "accesoCPD")
	private boolean accesoCPD;

	@Column(name = "accesoAlmacen")
	private boolean accesoAlmacen;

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

	@ManyToOne
	@JoinColumn(name= "idCiaManager", nullable = false,
			referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
	private EmEmpleados manager;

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
	private List<CtRoles> roles = new ArrayList<>();

	public EmEmpleados(){}

	public EmEmpleados(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email) {
		this.idCiaEmpleado = idCiaEmpleado;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
	}

  public EmEmpleados(Integer idEmpleado, Integer idCiaEmpleado,Integer idCiaManager, String nombre, String primerApellido, String segundoApellido, String email) {
      this.idEmpleado = idEmpleado;
      this.idCiaEmpleado = idCiaEmpleado;
      this.idCiaManager = idCiaManager;
      this.nombre = nombre;
      this.primerApellido = primerApellido;
      this.segundoApellido = segundoApellido;
      this.email = email;
  }

	public EmEmpleados(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, CtOficinas oficina, CtPuestos puesto) {
		this.idCiaEmpleado = idCiaEmpleado;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
		this.oficina = oficina;
		this.puesto = puesto;
	}

    public EmEmpleados(Integer idEmpleado, Integer idCiaEmpleado, Integer idCiaManager, String nombre, String primerApellido, String segundoApellido, String email, Integer idPuesto, BigDecimal horasSemanales, java.util.Date fechaAltaCia, java.util.Date fechaBajaCia, Integer diasVacacionesPasado, boolean vacacionesPasadoNoCaducan, Integer diasVacacionesPresente, Integer diasVacacionesFuturo, Integer idOficina, String tarjeta, boolean accesoCPD, boolean accesoAlmacen, boolean excluidoNotificaciones) {
        this.idEmpleado = idEmpleado;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idCiaManager = idCiaManager;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.idPuesto = idPuesto;
        this.horasSemanales = horasSemanales;
        this.fechaAltaCia = fechaAltaCia != null ? new Date(fechaAltaCia.getTime()) : null;
        this.fechaBajaCia = fechaBajaCia != null ? new Date(fechaBajaCia.getTime()) : null;
        this.diasVacacionesPasado = diasVacacionesPasado;
        this.vacacionesPasadoNoCaducan = vacacionesPasadoNoCaducan;
        this.diasVacacionesPresente = diasVacacionesPresente;
        this.diasVacacionesFuturo = diasVacacionesFuturo;
        this.idOficina = idOficina;
        this.tarjeta = tarjeta;
        this.accesoCPD = accesoCPD;
        this.accesoAlmacen = accesoAlmacen;
        this.excluidoNotificaciones = excluidoNotificaciones;

    }

	public EmEmpleados(String nombre, String primerApellido, String segundoApellido) {
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
	}

	// TODO: cambiar nombre a método
	public static EmEmpleados getEmpleadoLimited(EmEmpleados empleado) {
		Integer idCiaEmpleadoAux = empleado.getIdCiaEmpleado();
		String nombreAux = empleado.getNombre();
		String primerApellidoAux = empleado.getPrimerApellido();
		String segundoApellidoAux = empleado.getSegundoApellido();
		String emailAux = empleado.getEmail();
		return new EmEmpleados(idCiaEmpleadoAux, nombreAux, primerApellidoAux, segundoApellidoAux,emailAux);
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

	public boolean isVacacionesPasadoNoCaducan() {
		return vacacionesPasadoNoCaducan;
	}

	public void setVacacionesPasadoNoCaducan(boolean vacacionesPasadoNoCaducan) {
		this.vacacionesPasadoNoCaducan = vacacionesPasadoNoCaducan;
	}

	public Integer getDiasVacacionesPresente() {
		return diasVacacionesPresente;
	}

	public void setDiasVacacionesPresente(Integer diasVacacionesPresente) {
		this.diasVacacionesPresente = diasVacacionesPresente;
	}

	public Integer getDiasVacacionesFuturo() {
		return diasVacacionesFuturo;
	}

	public void setDiasVacacionesFuturo(Integer diasVacacionesFuturo) {
		this.diasVacacionesFuturo = diasVacacionesFuturo;
	}

	public Integer getDiasSobreesfuerzo() {
		return diasSobreesfuerzo;
	}

	public void setDiasSobreesfuerzo(Integer diasSobreesfuerzo) {
		this.diasSobreesfuerzo = diasSobreesfuerzo;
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

	public boolean isAccesoCPD() {
		return accesoCPD;
	}

	public void setAccesoCPD(boolean accesoCPD) {
		this.accesoCPD = accesoCPD;
	}

	public boolean isAccesoAlmacen() {
		return accesoAlmacen;
	}

	public void setAccesoAlmacen(boolean accesoAlmacen) {
		this.accesoAlmacen = accesoAlmacen;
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

	public void setFechaAlta(java.util.Date fechaAlta) {
		this.fechaAlta = fechaAlta;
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

	public void setFechaModi(java.util.Date fechaModi) {
		this.fechaModi = fechaModi;
	}

	public Integer getIdCiaUsuarioModi() {
		return idCiaUsuarioModi;
	}

	public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
		this.idCiaUsuarioModi = idCiaUsuarioModi;
	}

	public EmEmpleados getManager() {
		return manager;
	}

	public void setManager(EmEmpleados manager) {
		this.manager = manager;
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

	public List<CtRoles> getRoles() {
		return roles;
	}

	public void setRoles(List<CtRoles> roles) {
		this.roles = roles;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		EmEmpleados empleados = (EmEmpleados) o;
		return isVacacionesPasadoNoCaducan() == empleados.isVacacionesPasadoNoCaducan() && isAccesoCPD() == empleados.isAccesoCPD() && isAccesoAlmacen() == empleados.isAccesoAlmacen() && isExcluidoNotificaciones() == empleados.isExcluidoNotificaciones() && Objects.equals(getIdEmpleado(), empleados.getIdEmpleado()) && Objects.equals(getIdCiaEmpleado(), empleados.getIdCiaEmpleado()) && Objects.equals(getIdCiaManager(), empleados.getIdCiaManager()) && Objects.equals(getNombre(), empleados.getNombre()) && Objects.equals(getPrimerApellido(), empleados.getPrimerApellido()) && Objects.equals(getSegundoApellido(), empleados.getSegundoApellido()) && Objects.equals(getEmail(), empleados.getEmail()) && Objects.equals(getIdPuesto(), empleados.getIdPuesto()) && Objects.equals(getHorasSemanales(), empleados.getHorasSemanales()) && Objects.equals(getFechaAltaCia(), empleados.getFechaAltaCia()) && Objects.equals(getFechaBajaCia(), empleados.getFechaBajaCia()) && Objects.equals(getDiasVacacionesPasado(), empleados.getDiasVacacionesPasado()) && Objects.equals(getDiasVacacionesPresente(), empleados.getDiasVacacionesPresente()) && Objects.equals(getDiasVacacionesFuturo(), empleados.getDiasVacacionesFuturo()) && Objects.equals(getDiasSobreesfuerzo(), empleados.getDiasSobreesfuerzo()) && Objects.equals(getDiasVacacionesTotal(), empleados.getDiasVacacionesTotal()) && Objects.equals(getCuentaBancaria(), empleados.getCuentaBancaria()) && Objects.equals(getIdOficina(), empleados.getIdOficina()) && Objects.equals(getTarjeta(), empleados.getTarjeta()) && Objects.equals(getFechaAlta(), empleados.getFechaAlta()) && Objects.equals(getIdCiaUsuarioAlta(), empleados.getIdCiaUsuarioAlta()) && Objects.equals(getFechaModi(), empleados.getFechaModi()) && Objects.equals(getIdCiaUsuarioModi(), empleados.getIdCiaUsuarioModi()) && Objects.equals(getManager(), empleados.getManager()) && Objects.equals(getOficina(), empleados.getOficina()) && Objects.equals(getPuesto(), empleados.getPuesto()) && Objects.equals(getRoles(), empleados.getRoles());
	}

	@Override
	public int hashCode() {
		return Objects.hash(getIdEmpleado(), getIdCiaEmpleado(), getIdCiaManager(), getNombre(), getPrimerApellido(), getSegundoApellido(), getEmail(), getIdPuesto(), getHorasSemanales(), getFechaAltaCia(), getFechaBajaCia(), getDiasVacacionesPasado(), isVacacionesPasadoNoCaducan(), getDiasVacacionesPresente(), getDiasVacacionesFuturo(), getDiasSobreesfuerzo(), getDiasVacacionesTotal(), getCuentaBancaria(), getIdOficina(), getTarjeta(), isAccesoCPD(), isAccesoAlmacen(), isExcluidoNotificaciones(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi(), getManager(), getOficina(), getPuesto(), getRoles());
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
				", vacacionesPasadoNoCaducan=" + vacacionesPasadoNoCaducan +
				", diasVacacionesPresente=" + diasVacacionesPresente +
				", diasVacacionesFuturo=" + diasVacacionesFuturo +
				", diasSobreesfuerzo=" + diasSobreesfuerzo +
				", diasVacacionesTotal=" + diasVacacionesTotal +
				", cuentaBancaria='" + cuentaBancaria + '\'' +
				", idOficina=" + idOficina +
				", tarjeta='" + tarjeta + '\'' +
				", accesoCPD=" + accesoCPD +
				", accesoAlmacen=" + accesoAlmacen +
				", excluidoNotificaciones=" + excluidoNotificaciones +
				", fechaAlta=" + fechaAlta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
				", fechaModi=" + fechaModi +
				", idCiaUsuarioModi=" + idCiaUsuarioModi +
				", manager=" + manager +
				", oficina=" + oficina +
				", puesto=" + puesto +
				", roles=" + roles +
				'}';
	}
}
