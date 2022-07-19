package es.futurespace.intranet.dto.fichajes;

import java.util.Objects;

public class AcTarjetasDTO {

    private String tarjeta;

    private Integer idCiaEmpleado;

    private Integer idUsuario;

    private String tipoTarjeta;

    private String descripcion;

    private boolean accesoCPD;

    private boolean accesoAlmacen;

    private String procedencia;

    private String fechaAltaTarjeta;

    private String fechaBajaTarjeta;

    public AcTarjetasDTO(String tarjeta, Integer idCiaEmpleado, Integer idUsuario, String tipoTarjeta, String descripcion, boolean accesoCPD, boolean accesoAlmacen, String procedencia, String fechaAltaTarjeta, String fechaBajaTarjeta) {
        this.tarjeta = tarjeta;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idUsuario = idUsuario;
        this.tipoTarjeta = tipoTarjeta;
        this.descripcion = descripcion;
        this.accesoCPD = accesoCPD;
        this.accesoAlmacen = accesoAlmacen;
        this.procedencia = procedencia;
        this.fechaAltaTarjeta = fechaAltaTarjeta;
        this.fechaBajaTarjeta = fechaBajaTarjeta;
    }

    public String getTarjeta() {
        return tarjeta;
    }

    public void setTarjeta(String tarjeta) {
        this.tarjeta = tarjeta;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getTipoTarjeta() {
        return tipoTarjeta;
    }

    public void setTipoTarjeta(String tipoTarjeta) {
        this.tipoTarjeta = tipoTarjeta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isAccesoCPD() {
        return accesoCPD;
    }

    public void setAccesoCPD(boolean accesoCPD) {
        this.accesoCPD = accesoCPD;
    }

    public boolean isAccesoAlmacen() {
        return accesoAlmacen;
    }

    public void setAccesoAlmacen(boolean accesoAlmacen) {
        this.accesoAlmacen = accesoAlmacen;
    }

    public String getProcedencia() {
        return procedencia;
    }

    public void setProcedencia(String procedencia) {
        this.procedencia = procedencia;
    }

    public String getFechaAltaTarjeta() {
        return fechaAltaTarjeta;
    }

    public void setFechaAltaTarjeta(String fechaAltaTarjeta) {
        this.fechaAltaTarjeta = fechaAltaTarjeta;
    }

    public String getFechaBajaTarjeta() {
        return fechaBajaTarjeta;
    }

    public void setFechaBajaTarjeta(String fechaBajaTarjeta) {
        this.fechaBajaTarjeta = fechaBajaTarjeta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcTarjetasDTO that = (AcTarjetasDTO) o;
        return accesoCPD == that.accesoCPD && accesoAlmacen == that.accesoAlmacen && Objects.equals(tarjeta, that.tarjeta) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(idUsuario, that.idUsuario) && Objects.equals(tipoTarjeta, that.tipoTarjeta) && Objects.equals(descripcion, that.descripcion) && Objects.equals(procedencia, that.procedencia) && Objects.equals(fechaAltaTarjeta, that.fechaAltaTarjeta) && Objects.equals(fechaBajaTarjeta, that.fechaBajaTarjeta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tarjeta, idCiaEmpleado, idUsuario, tipoTarjeta, descripcion, accesoCPD, accesoAlmacen, procedencia, fechaAltaTarjeta, fechaBajaTarjeta);
    }

    @Override
    public String toString() {
        return "AcTarjetasDTO{" +
                "tarjeta='" + tarjeta + '\'' +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", idUsuario=" + idUsuario +
                ", tipoTarjeta='" + tipoTarjeta + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", accesoCPD=" + accesoCPD +
                ", accesoAlmacen=" + accesoAlmacen +
                ", procedencia='" + procedencia + '\'' +
                ", fechaAltaTarjeta='" + fechaAltaTarjeta + '\'' +
                ", fechaBajaTarjeta='" + fechaBajaTarjeta + '\'' +
                '}';
    }
}
