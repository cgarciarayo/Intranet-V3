package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name = "CT_UNIDADES_EJECUCION")
public class CtUnidadesEjecucion {

	@Id
	@Column(name="idUnidadEjecucion", length = 5, nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer id;

	@Type(type = "string")
	@Column(name="nombre", length = 60, nullable = false)
	private String nombre;

	@Column(name = "idCiaDirector", length = 4, nullable = false)
	private Integer idCiaDirector;

	@Column(name = "idCiaPM")
	private Integer idCiaPM;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaAlta", nullable = false)
	private Date fechaAlta;

	@Column(name="idCiaUsuarioAlta",length = 4, nullable = false)
	private Integer idCiaUsuarioAlta;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaModi")
	private Date fechaModi;

	@Column(name="idCiaUsuarioModi", length = 4)
	private Integer idCiaUsuarioModi;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaBaja")
	private Date fechaBaja;

	@Column(name="idCiaUsuarioBaja", length = 4)
	private Integer idCiaUsuarioBaja;

	@Transient
	private String nombreResponsable;

	public CtUnidadesEjecucion(){}

	public CtUnidadesEjecucion(Integer id, String nombre, Integer idCiaDirector, Integer idCiaPM, Integer idCiaUsuarioAlta,
							   Integer idCiaUsuarioModi, Timestamp fechaBaja, Integer idCiaUsuarioBaja){
		this.id = id;
		this.nombre = nombre;
		this.idCiaDirector = idCiaDirector;
		this.idCiaPM = idCiaPM;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	public CtUnidadesEjecucion(String nombre, Integer idCiaDirector, Integer idCiaPM){
		this.nombre = nombre;
		this.idCiaDirector = idCiaDirector;
		this.idCiaPM = idCiaPM;
	}

	public CtUnidadesEjecucion(String nombre, Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi, Timestamp fechaBaja, Integer idCiaUsuarioBaja){
		this.nombre = nombre;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	public CtUnidadesEjecucion(CtUnidadesEjecucion unidadEjecucion) {
		this.id = unidadEjecucion.id;
		this.nombre = unidadEjecucion.nombre;
		this.idCiaDirector = unidadEjecucion.idCiaDirector;
		this.idCiaPM = unidadEjecucion.idCiaPM;
		this.idCiaUsuarioAlta = unidadEjecucion.idCiaUsuarioAlta;
		this.idCiaUsuarioModi = unidadEjecucion.idCiaUsuarioModi;
		this.fechaBaja = unidadEjecucion.fechaBaja;
		this.idCiaUsuarioBaja = unidadEjecucion.idCiaUsuarioBaja;

	}

	public CtUnidadesEjecucion(UnidadesEjecucionDTO unidadesEjecucionDTO){
		this.id = unidadesEjecucionDTO.getId();
		this.nombre = unidadesEjecucionDTO.getNombre();
		this.idCiaDirector = unidadesEjecucionDTO.getIdCiaDirector();
		this.idCiaPM = unidadesEjecucionDTO.getEmpleadoPM().getIdEmpleadoCia();
		this.fechaBaja = unidadesEjecucionDTO.getFechaBaja();
	}

	//Exclusivamente para que no pete InformeProductividadResource, habrá que retocarlo
    public CtUnidadesEjecucion(Integer parseLong, String txSeccion) {
		this.id = parseLong;
		this.nombre = txSeccion;
    }

    public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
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

	public String getNombreResponsable() {
		return nombreResponsable;
	}

	public void setNombreResponsable(String nombreResponsable) {
		this.nombreResponsable = nombreResponsable;
	}

	public Integer getIdCiaDirector() {
		return idCiaDirector;
	}

	public void setIdCiaDirector(Integer idCiaDirector) {
		this.idCiaDirector = idCiaDirector;
	}

	public Integer getIdCiaPM() {
		return idCiaPM;
	}

	public void setIdCiaPM(Integer idCiaPM) {
		this.idCiaPM = idCiaPM;
	}

	public Integer getIdCiaUsuarioBaja() {
		return idCiaUsuarioBaja;
	}

	public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}


	@PrePersist
	public void prePersist(){
		Timestamp d = new Timestamp(System.currentTimeMillis());
		this.fechaAlta = d;
	}
	@PreUpdate
	public void preUpdate(){
		Timestamp d = new Timestamp(System.currentTimeMillis());
		this.fechaModi = d;
	}

	@PreRemove
	public  void preRemove(){
		Timestamp d = new Timestamp(System.currentTimeMillis());
		this.fechaBaja = d;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		CtUnidadesEjecucion that = (CtUnidadesEjecucion) o;
		return id == that.id &&
				idCiaDirector == that.idCiaDirector &&
				idCiaPM == that.idCiaPM &&
				idCiaUsuarioAlta == that.idCiaUsuarioAlta &&
				idCiaUsuarioModi == that.idCiaUsuarioModi &&
				idCiaUsuarioBaja == that.idCiaUsuarioBaja &&
				Objects.equals(nombre, that.nombre) &&
				Objects.equals(fechaAlta, that.fechaAlta) &&
				Objects.equals(fechaModi, that.fechaModi) &&
				Objects.equals(fechaBaja, that.fechaBaja) &&
				Objects.equals(nombreResponsable, that.nombreResponsable);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, nombre, idCiaDirector, idCiaPM, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja, nombreResponsable);
	}

	@Override
	public String toString() {
		return "CtUnidadesEjecucion [id=" + id + ", nombre=" + nombre + ", fechaAlta=" + fechaAlta + ", idCiaUsuarioAlta="
				+ idCiaUsuarioAlta + ", fechaModi=" + fechaModi + ", idCiaUsuarioModi=" + idCiaUsuarioModi + ", fechaBaja=" + fechaBaja
				+ ", idCiaUsuarioBaja=" + idCiaUsuarioBaja+ "]";
	}
}