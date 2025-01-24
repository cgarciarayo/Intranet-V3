package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import lombok.Data;

import jakarta.persistence.*;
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

    @Column(name = "nombreVia",length = 70, nullable = false)
    private String nombreVia;

    @Column(name = "tipoVia", length = 20, nullable = false)
    private String tipoVia;

    @Column(name = "escalera", nullable = false)
    private String escalera;

    @Column(name = "piso", nullable = false)
    private String piso;

    @Column(name = "puerta", length = 10,  nullable = false)
    private String puerta;

    @Column(name = "bloque", length = 20,  nullable = false)
    private String bloque;

    @Column(name = "fechaInicio")
    private Date fechaInicio;

    @Column(name = "fechaFin")
    private Date fechaFin;

    @ManyToOne
    @JoinColumn(name = "idTipoDomicilio", nullable = false, insertable = false, updatable = false)
    private CtTiposDomicilio domicilio;

    @Column(name = "idTipoDomicilio", nullable = false)
    private Integer idTipoDomicilio;

    @Column(name = "fechaAlta", nullable = false)
    private Date fechaAlta;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioAlta", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados usuarioAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioModi", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados usuarioModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;
}
