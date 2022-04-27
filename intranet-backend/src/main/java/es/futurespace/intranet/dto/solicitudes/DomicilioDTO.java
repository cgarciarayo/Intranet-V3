package es.futurespace.intranet.dto.solicitudes;

import java.sql.Date;
import java.util.Objects;

public class DomicilioDTO {

    private Integer idDomicilio;

    private Integer idCiaEmpleado;

    private String direccion;

    private String codigoPostal;

    private Date fechaInicio;

    private Date fechaFin;

    private Integer idPais;

    private Integer idProvincia;

    private Integer idTipoDomicilio;

    private String localidad;

    public DomicilioDTO(Integer idDomicilio, Integer idCiaEmpleado, String direccion, String codigoPostal, Date fechaInicio, Date fechaFin, Integer idPais, Integer idProvincia, Integer idTipoDomicilio, String localidad) {
        this.idDomicilio = idDomicilio;
        this.idCiaEmpleado = idCiaEmpleado;
        this.direccion = direccion;
        this.codigoPostal = codigoPostal;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idPais = idPais;
        this.idProvincia = idProvincia;
        this.idTipoDomicilio = idTipoDomicilio;
        this.localidad = localidad;
    }

    public Integer getIdDomicilio() {
        return idDomicilio;
    }

    public void setIdDomicilio(Integer idDomicilio) {
        this.idDomicilio = idDomicilio;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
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

    public Integer getIdPais() {
        return idPais;
    }

    public void setIdPais(Integer idPais) {
        this.idPais = idPais;
    }

    public Integer getIdProvincia() {
        return idProvincia;
    }

    public void setIdProvincia(Integer idProvincia) {
        this.idProvincia = idProvincia;
    }

    public Integer getIdTipoDomicilio() {
        return idTipoDomicilio;
    }

    public void setIdTipoDomicilio(Integer idTipoDomicilio) {
        this.idTipoDomicilio = idTipoDomicilio;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DomicilioDTO that = (DomicilioDTO) o;
        return Objects.equals(idDomicilio, that.idDomicilio) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(direccion, that.direccion) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(idPais, that.idPais) && Objects.equals(idProvincia, that.idProvincia) && Objects.equals(idTipoDomicilio, that.idTipoDomicilio) && Objects.equals(localidad, that.localidad);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idDomicilio, idCiaEmpleado, direccion, fechaInicio, fechaFin, idPais, idProvincia, idTipoDomicilio, localidad);
    }

    @Override
    public String toString() {
        return "DomicilioDTO{" +
                "idDomicilio=" + idDomicilio +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", direccion='" + direccion + '\'' +
                ", fechaInicio='" + fechaInicio + '\'' +
                ", fechaFin='" + fechaFin + '\'' +
                ", idPais=" + idPais +
                ", idProvincia=" + idProvincia +
                ", idTipoDomicilio=" + idTipoDomicilio +
                ", localidad='" + localidad + '\'' +
                '}';
    }
}
