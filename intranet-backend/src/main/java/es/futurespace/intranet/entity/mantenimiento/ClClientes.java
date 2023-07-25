package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Entity
@Table(name = "CL_CLIENTES")
@Data
public class ClClientes {

    @Id
    @Type(type = "integer")
    @Column(name = "idCliente", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCliente;

    @NotNull
    @Type(type = "string")
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Type(type = "string")
    @Column(name="email",length = 40)
    private String email;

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
    @JoinColumn(name = "provincia")
    private CtProvincias provincia;

    @ManyToOne
    @JoinColumn(name = "pais")
    private CtPaises pais;

    @Type(type = "string")
    @Column(name = "telefono1", length = 12)
    private String telefono1;

    @Type(type = "string")
    @Column(name = "telefono2", length = 12)
    private String telefono2;

    @Type(type = "string")
    @Column(name = "web", length = 100)
    private String web;

    @ManyToOne
    @JoinColumn(name = "idTipoCliente")
    private CtTiposCliente tipoCliente;

    @ManyToOne
    @JoinColumn(name = "idSector")
    private CtSectores sector;

    @Column(name = "idCiaEmpleadoTamSdm")
    private Integer idCiaEmpleadoTamSdm;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleadoTamSdm", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoTAM;

    @Type(type = "boolean")
    @Column(name = "exCliente")
    private Boolean exCliente;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @NotNull
    @Type(type = "integer")
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi",insertable = false,updatable = false)
    private Date fechaModi;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;


}
