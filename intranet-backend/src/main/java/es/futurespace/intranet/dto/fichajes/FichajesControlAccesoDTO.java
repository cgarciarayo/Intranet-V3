package es.futurespace.intranet.dto.fichajes;

import java.util.Date;
import java.util.Objects;

public class FichajesControlAccesoDTO {

    private Integer idUsuario;
    private Integer puerta;
    private boolean fichajeValido;
    private Date fechaHoraFichaje;
    private String tarjetaControlAcceso;

    public FichajesControlAccesoDTO() {
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Integer getPuerta() {
        return puerta;
    }

    public void setPuerta(Integer puerta) {
        this.puerta = puerta;
    }

    public boolean isFichajeValido() {
        return fichajeValido;
    }

    public void setFichajeValido(boolean fichajeValido) {
        this.fichajeValido = fichajeValido;
    }

    public Date getFechaHoraFichaje() {
        return fechaHoraFichaje;
    }

    public void setFechaHoraFichaje(Date fechaHoraFichaje) {
        this.fechaHoraFichaje = fechaHoraFichaje;
    }

    public String getTarjetaControlAcceso() {
        return tarjetaControlAcceso;
    }

    public void setTarjetaControlAcceso(String tarjetaControlAcceso) {
        this.tarjetaControlAcceso = tarjetaControlAcceso;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        FichajesControlAccesoDTO that = (FichajesControlAccesoDTO) o;

        return Objects.equals(idUsuario, that.idUsuario) && Objects.equals(puerta, that.puerta) &&
                Objects.equals(fichajeValido, that.fichajeValido) &&
                Objects.equals(tarjetaControlAcceso, that.tarjetaControlAcceso) &&
                Objects.equals(fechaHoraFichaje, that.fechaHoraFichaje);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, fichajeValido, puerta, fechaHoraFichaje, tarjetaControlAcceso);
    }

    @Override
    public String toString() {
        return "FichajesControlAccesoDTO{" +
                "idUsuario=" + idUsuario +
                ", procedencia=" + puerta +
                ", fichajeValido=" + fichajeValido +
                ", fechaHoraFichaje=" + fechaHoraFichaje.toString() +
                ", tarjetaControlAcceso='" + tarjetaControlAcceso + '\'' +
                '}';
    }
}
