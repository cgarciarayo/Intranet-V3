package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;


@Entity
@Data
@Table(name = "CT_PUESTOS")
public class CtPuestos implements Serializable {

	@Id
    @Column(name = "idPuesto")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPuesto;

    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

	@Column(name = "conRentabilidad")
	private boolean conRentabilidad;

	@Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

	@Column(name = "costeHora", precision = 12, scale = 3)
	private BigDecimal costeHora;

	@Column(name="idCiaUsuarioBaja")
	private Integer idCiaUsuarioBaja;


	public boolean getConRentabilidad() {
		return conRentabilidad;
	}

	public void setConRentabilidad(boolean conRentabilidad) {
		this.conRentabilidad = conRentabilidad;
	}


}