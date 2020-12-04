package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name = "CT_PUESTOS")
public class CtPuestos implements Serializable {

	@Id
    @Column(name = "idPuesto")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPuesto;

	@Type(type = "string")
    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

	@Type(type = "string")
    @Column(name = "abreviatura", length = 4)
    private String abreviatura;

    @Column(name = "fechaAlta", nullable = true)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

	@Type(type = "big_decimal")
	@Column(name = "costeHora", precision = 12, scale = 3)
	private BigDecimal costeHora;

	@Column(name="idCiaUsuarioBaja")
	private Integer idCiaUsuarioBaja;

	public void setIdPuesto(Integer idPuesto) {
		this.idPuesto = idPuesto;
	}

	public Integer getIdPuesto() {
		return idPuesto;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(String abreviatura) {
		this.abreviatura = abreviatura;
	}

	public Date getFechaAlta() {
		return fechaAlta;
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
		CtPuestos ctPuestos = (CtPuestos) o;
		return Objects.equals(idPuesto, ctPuestos.idPuesto) &&
				Objects.equals(nombre, ctPuestos.nombre) &&
				Objects.equals(abreviatura, ctPuestos.abreviatura) &&
				Objects.equals(fechaAlta, ctPuestos.fechaAlta) &&
				Objects.equals(idCiaUsuarioAlta, ctPuestos.idCiaUsuarioAlta) &&
				Objects.equals(fechaModi, ctPuestos.fechaModi) &&
				Objects.equals(idCiaUsuarioModi, ctPuestos.idCiaUsuarioModi) &&
				Objects.equals(fechaBaja, ctPuestos.fechaBaja) &&
				Objects.equals(costeHora, ctPuestos.costeHora) &&
				Objects.equals(idCiaUsuarioBaja, ctPuestos.idCiaUsuarioBaja);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idPuesto, nombre, abreviatura, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, costeHora, idCiaUsuarioBaja);
	}


	public BigDecimal getCosteHora() {
		return costeHora;
	}

	public void setCosteHora(BigDecimal costeHora) {
		this.costeHora = costeHora;
	}


	@Override
	public String toString() {
		return "CtPuestos{" +
				"id=" + idPuesto +
				", nombre='" + nombre + '\'' +
				", abreviatura='" + abreviatura + '\'' +
				", idCiaUsuarioAlta='" + idCiaUsuarioAlta + '\'' +
				", idCiaUsuarioModi='" + idCiaUsuarioModi + '\'' +
				", fechaBaja=" + fechaBaja +
				", idCiaUsuarioBaja='" + idCiaUsuarioBaja + '\'' +
				", costeHora=" + costeHora +
				'}';
	}

}