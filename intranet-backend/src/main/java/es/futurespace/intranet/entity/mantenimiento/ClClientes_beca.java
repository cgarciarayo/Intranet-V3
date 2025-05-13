package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "CL_CLIENTES")
@Data
public class ClClientes_beca {

    @Id
    @Column(name = "idCliente")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCliente;

    @NotNull
    @Column(name= "nombre", length = 100, unique = true)
    private String nombre;

    @NotNull
    @Column(name="cif", length = 9, unique = true)
    private String cif;

    @Column(name="direccion", length = 100)
    private String direccion;

    @Column(name="localidad", length = 30)
    private String localidad;

    @Column(name="codigoPostal", length = 5)
    private String codigoPostal;

    @ManyToOne
    @JoinColumn(name="provincia")
    private CtProvincias provincia;

    @NotNull
    @ManyToOne
    @JoinColumn(name="pais")
    private CtPaises pais;

    @NotNull
    @Column(name = "telefono1", length = 13)
    private String telefono1;

    @NotNull
    @Column(name = "telefono2", length = 13)
    private String telefono2;

    @NotNull
    @Column(name = "web", length = 100)
    private String web;

    @ManyToOne
    @JoinColumn(name = "idTipoCliente")
    private CtTiposCliente tiposCliente;

    @ManyToOne
    @JoinColumn(name = "idSector")
    private CtSectores idSector;

    @Column(name = "idCiaEmpleadoTamSdm")
    private Integer idCiaEmpleadoTamSdm;


    @Column(name = "exCliente")
    private Boolean exCliente;

    @NotNull
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta")
    private LocalDateTime fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi",insertable = false,updatable = false)
    private LocalDateTime fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

}
