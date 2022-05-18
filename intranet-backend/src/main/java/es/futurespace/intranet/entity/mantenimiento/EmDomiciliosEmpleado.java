package es.futurespace.intranet.entity.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;

@Entity
@Table(name = "EM_DOMICILIOS_EMPLEADO")
public class EmDomiciliosEmpleado {

    @Id
    @Column(name = "idDomicilio", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idDomicilio;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false,updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @ManyToOne
    @JoinColumn(name= "idPais", referencedColumnName = "idPais", insertable = false,updatable = false)
    private CtPaises pais;

    @Column(name = "idPais", nullable = false)
    private Integer idPais;

    @ManyToOne
    @JoinColumn(name= "idProvincia", referencedColumnName = "idProvincia", insertable = false,updatable = false)
    private CtProvincias provincia;

    @Column(name = "idProvincia", nullable = false)
    private Integer idProvincia;

    @Column(name = "localidad",length = 20, nullable = false)
    private String localidad;

    @Column(name = "codigoPostal",length = 32, nullable = false)
    private String codigoPostal;

    @Column(name = "direccion", nullable = false)
    private String direccion;

    @Column(name = "fechaInicio")
    private java.sql.Date fechaInicio;

    @Column(name = "fechaFin")
    private java.sql.Date fechaFin;

    @ManyToOne
    @JoinColumn(name = "idTipoDomicilio", nullable = false, insertable = false,updatable = false)
    private CtTiposDomicilio domicilio;

    @Column(name = "idTipoDomicilio", nullable = false)
    private Integer idTipoDomicilio;

    @Column(name = "fechaAlta", nullable = false)
    private java.sql.Date fechaAlta;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioAlta", referencedColumnName = "idCiaEmpleado", insertable = false,updatable = false)
    private EmEmpleados usuarioAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.sql.Date fechaModi;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioModi", referencedColumnName = "idCiaEmpleado", insertable = false,updatable = false)
    private EmEmpleados usuarioModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    /** Contructor por defecto **/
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

    /** Getter y Setter **/
    public Integer getIdDomicilio() {
        return idDomicilio;
    }

    public void setIdDomicilio(Integer idDomicilio) {
        this.idDomicilio = idDomicilio;
    }

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public CtPaises getPais() {
        return pais;
    }

    public void setPais(CtPaises pais) {
        this.pais = pais;
    }

    public Integer getIdPais() {
        return idPais;
    }

    public void setIdPais(Integer idPais) {
        this.idPais = idPais;
    }

    public CtProvincias getProvincia() {
        return provincia;
    }

    public void setProvincia(CtProvincias provincia) {
        this.provincia = provincia;
    }

    public Integer getIdProvincia() {
        return idProvincia;
    }

    public void setIdProvincia(Integer idProvincia) {
        this.idProvincia = idProvincia;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public CtTiposDomicilio getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(CtTiposDomicilio domicilio) {
        this.domicilio = domicilio;
    }

    public Integer getIdTipoDomicilio() {
        return idTipoDomicilio;
    }

    public void setIdTipoDomicilio(Integer idTipoDomicilio) {
        this.idTipoDomicilio = idTipoDomicilio;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public EmEmpleados getUsuarioAlta() {
        return usuarioAlta;
    }

    public void setUsuarioAlta(EmEmpleados usuarioAlta) {
        this.usuarioAlta = usuarioAlta;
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

    public EmEmpleados getUsuarioModi() {
        return usuarioModi;
    }

    public void setUsuarioModi(EmEmpleados usuarioModi) {
        this.usuarioModi = usuarioModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    /** equals y hashCode **/

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmDomiciliosEmpleado that = (EmDomiciliosEmpleado) o;
        return Objects.equals(idDomicilio, that.idDomicilio) && Objects.equals(empleado, that.empleado) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(pais, that.pais) && Objects.equals(idPais, that.idPais) && Objects.equals(provincia, that.provincia) && Objects.equals(idProvincia, that.idProvincia) && Objects.equals(localidad, that.localidad) && Objects.equals(codigoPostal, that.codigoPostal) && Objects.equals(direccion, that.direccion) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(domicilio, that.domicilio) && Objects.equals(idTipoDomicilio, that.idTipoDomicilio) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(usuarioAlta, that.usuarioAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(usuarioModi, that.usuarioModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idDomicilio, empleado, idCiaEmpleado, pais, idPais, provincia, idProvincia, localidad, codigoPostal, direccion, fechaInicio, fechaFin, domicilio, idTipoDomicilio, fechaAlta, usuarioAlta, idCiaUsuarioAlta, fechaModi, usuarioModi, idCiaUsuarioModi);
    }
}
