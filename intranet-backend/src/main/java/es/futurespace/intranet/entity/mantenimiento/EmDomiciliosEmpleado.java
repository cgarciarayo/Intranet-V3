package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import lombok.Data;

import javax.persistence.*;
import java.sql.Date;

@Entity
@Table(name = "EM_DOMICILIOS_EMPLEADO")
@Data
public class EmDomiciliosEmpleado {

    @Id
    @Column(name = "idDomicilio", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idDomicilio;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @ManyToOne
    @JoinColumn(name = "idPais", referencedColumnName = "idPais", insertable = false, updatable = false)
    private CtPaises pais;

    @Column(name = "idPais", nullable = false)
    private Integer idPais;

    @ManyToOne
    @JoinColumn(name = "idProvincia", referencedColumnName = "idProvincia", insertable = false, updatable = false)
    private CtProvincias provincia;

    @Column(name = "idProvincia", nullable = false)
    private Integer idProvincia;

    @Column(name = "localidad", length = 20, nullable = false)
    private String localidad;

    @Column(name = "codigoPostal", length = 32, nullable = false)
    private String codigoPostal;

    @Column(name = "direccion", nullable = false)
    private String direccion;

    @Column(name = "fechaInicio")
    private java.sql.Date fechaInicio;

    @Column(name = "fechaFin")
    private java.sql.Date fechaFin;

    @ManyToOne
    @JoinColumn(name = "idTipoDomicilio", nullable = false, insertable = false, updatable = false)
    private CtTiposDomicilio domicilio;

    @Column(name = "idTipoDomicilio", nullable = false)
    private Integer idTipoDomicilio;

    @Column(name = "fechaAlta", nullable = false)
    private java.sql.Date fechaAlta;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioAlta", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados usuarioAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.sql.Date fechaModi;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioModi", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados usuarioModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    public EmDomiciliosEmpleado() {
    }

    public EmDomiciliosEmpleado(Integer idCiaEmpleado, Integer idPais, Integer idProvincia, String localidad, String codigoPostal, String direccion, Date fechaInicio, Date fechaFin, Integer idTipoDomicilio, Date fechaAlta, Integer idCiaUsuarioAlta) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.idPais = idPais;
        this.idProvincia = idProvincia;
        this.localidad = localidad;
        this.codigoPostal = codigoPostal;
        this.direccion = direccion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idTipoDomicilio = idTipoDomicilio;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }
}
