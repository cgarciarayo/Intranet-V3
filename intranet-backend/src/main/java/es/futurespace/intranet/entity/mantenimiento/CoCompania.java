package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CO_COMPANIA")
public class CoCompania {
    @Id
    @Type(type = "integer")
    @Column(name = "IdCompania", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer IdCompania;

    @NotNull
    @Type(type = "string")
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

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
    @JoinColumn(name= "provincia")
    private CtProvincias provincia;

    @ManyToOne
    @JoinColumn(name= "pais")
    private CtPaises pais;

    @Type(type = "string")
    @Column(name = "telefono1", length = 12)
    private String telefono1;

    @Type(type = "string")
    @Column(name = "telefono2", length = 12)
    private String telefono2;

    @Type(type = "string")
    @Column(name = "fax", length = 12)
    private String fax;

    @Type(type = "string")
    @Column(name = "web", length = 100)
    private String web;

    @ManyToOne
    @JoinColumn(name= "idSector")
    private CtSectores sector;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaAlta")
    private Date fechaAlta;

    @NotNull
    @Type(type="integer")
    @Column(name="idCiaUsuarioAlta", length = 4, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaModi")
    private Date fechaModi;

    @Type(type="integer")
    @Column(name="idCiaUsuarioModi", length = 4)
    private Integer idCiaUsuarioModi;


    public CoCompania(Integer idCompania, String nombre, String cif, String direccion, String localidad, String codigoPostal, CtProvincias provincia, CtPaises pais, String telefono1, String telefono2, String fax, String web, CtSectores sector, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi, Integer idCiaUsuarioModi) {
        IdCompania = idCompania;
        this.nombre = nombre;
        this.cif = cif;
        this.direccion = direccion;
        this.localidad = localidad;
        this.codigoPostal = codigoPostal;
        this.provincia = provincia;
        this.pais = pais;
        this.telefono1 = telefono1;
        this.telefono2 = telefono2;
        this.fax = fax;
        this.web = web;
        this.sector = sector;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public CoCompania() {
    }

    public Integer getIdCompania() {
        return IdCompania;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCif() {
        return cif;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getLocalidad() {
        return localidad;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public CtProvincias getProvincia() {
        return provincia;
    }

    public CtPaises getPais() {
        return pais;
    }

    public String getTelefono1() {
        return telefono1;
    }

    public String getTelefono2() {
        return telefono2;
    }

    public String getFax() {
        return fax;
    }

    public String getWeb() {
        return web;
    }

    public CtSectores getSector() {
        return sector;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCompania(Integer idCompania) {
        IdCompania = idCompania;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCif(String cif) {
        this.cif = cif;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public void setProvincia(CtProvincias provincia) {
        this.provincia = provincia;
    }

    public void setPais(CtPaises pais) {
        this.pais = pais;
    }

    public void setTelefono1(String telefono1) {
        this.telefono1 = telefono1;
    }

    public void setTelefono2(String telefono2) {
        this.telefono2 = telefono2;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public void setWeb(String web) {
        this.web = web;
    }

    public void setSector(CtSectores sector) {
        this.sector = sector;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    @Override
    public String toString() {
        return "CoCompania{" +
                "IdCompania=" + IdCompania +
                ", nombre='" + nombre + '\'' +
                ", cif='" + cif + '\'' +
                ", direccion='" + direccion + '\'' +
                ", localidad='" + localidad + '\'' +
                ", codigoPostal='" + codigoPostal + '\'' +
                ", provincia=" + provincia +
                ", pais=" + pais +
                ", telefono1='" + telefono1 + '\'' +
                ", telefono2='" + telefono2 + '\'' +
                ", fax='" + fax + '\'' +
                ", web='" + web + '\'' +
                ", sector=" + sector +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CoCompania that = (CoCompania) o;
        return Objects.equals(IdCompania, that.IdCompania) && Objects.equals(nombre, that.nombre) && Objects.equals(cif, that.cif) && Objects.equals(direccion, that.direccion) && Objects.equals(localidad, that.localidad) && Objects.equals(codigoPostal, that.codigoPostal) && Objects.equals(provincia, that.provincia) && Objects.equals(pais, that.pais) && Objects.equals(telefono1, that.telefono1) && Objects.equals(telefono2, that.telefono2) && Objects.equals(fax, that.fax) && Objects.equals(web, that.web) && Objects.equals(sector, that.sector) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(IdCompania, nombre, cif, direccion, localidad, codigoPostal, provincia, pais, telefono1, telefono2, fax, web, sector, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi);
    }
}
