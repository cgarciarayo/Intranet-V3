package es.futurespace.intranet.dto.fichajes;

import es.futurespace.intranet.dto.ia.ImputacionesSemanalesDTO;

import java.util.List;
import java.util.Objects;

public class TarjetasControlAccesoDTO {

    private Integer idUsuario;
    private boolean esEmpleado;
    private boolean esValida;
    private String procedencia;
    private String tarjetaIntranet;
    private String tarjetaControlAcceso;
    private String descripcion;
    private String tipoTarjeta;

    public TarjetasControlAccesoDTO() {
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public boolean getEsEmpleado() {
        return esEmpleado;
    }

    public void setEsEmpleado(boolean esEmpleado) {
        this.esEmpleado = esEmpleado;
    }

    public boolean getEsValida() {
        return esValida;
    }

    public void setEsValida(boolean esValida) {
        this.esValida = esValida;
    }

    public String getTipoTarjeta() {
        return tipoTarjeta;
    }

    public void setTipoTarjeta(String tipoTarjeta) {
        this.tipoTarjeta = tipoTarjeta;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getProcedencia() {
        return procedencia;
    }

    public void setProcedencia(String procedencia) {
        this.procedencia = procedencia;
    }

    public String getTarjetaIntranet() {
        return tarjetaIntranet;
    }

    public void setTarjetaIntranet(String tarjetaIntranet) {
        this.tarjetaIntranet = tarjetaIntranet;
    }

    public String getTarjetaControlAcceso() {
        return tarjetaControlAcceso;
    }

    public void setTarjetaControlAcceso(String tarjetaControlAcceso) {
        this.tarjetaControlAcceso = tarjetaControlAcceso;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TarjetasControlAccesoDTO that = (TarjetasControlAccesoDTO) o;
        return Objects.equals(idUsuario, that.idUsuario) && Objects.equals(procedencia, that.procedencia) &&
                Objects.equals(esValida, that.esValida) &&
                Objects.equals(tarjetaIntranet, that.tarjetaIntranet) &&
                Objects.equals(tarjetaControlAcceso, that.tarjetaControlAcceso) &&
                Objects.equals(descripcion, that.descripcion) && Objects.equals(tipoTarjeta, that.tipoTarjeta) &&
                Objects.equals(esEmpleado, that.esEmpleado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, esEmpleado, esValida,procedencia, tarjetaIntranet, tarjetaControlAcceso, descripcion,
                tipoTarjeta);
    }

    @Override
    public String toString() {
        return "TarjetasControlAccesoDTO{" +
                "idUsuario=" + idUsuario +
                ", esEmpleado='" + esEmpleado + '\'' +
                ", esValida='" + esValida + '\'' +
                ", procedencia='" + procedencia + '\'' +
                ", tarjetaIntranet='" + tarjetaIntranet + '\'' +
                ", tarjetaControlAcceso='" + tarjetaControlAcceso + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", tipoTarjeta='" + tipoTarjeta + '\'' +
                '}';
    }
}
