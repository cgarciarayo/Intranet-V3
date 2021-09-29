package es.futurespace.intranet.dto.fichajes;

import es.futurespace.intranet.dto.ia.ImputacionesSemanalesDTO;

import java.util.List;
import java.util.Objects;

public class TarjetasControlAccesoDTO {

    private Integer idUsuario;
    private String tarjetaControlAcceso;


    public TarjetasControlAccesoDTO() {
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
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
        TarjetasControlAccesoDTO that = (TarjetasControlAccesoDTO) o;
        return Objects.equals(idUsuario, that.idUsuario) &&
                Objects.equals(tarjetaControlAcceso, that.tarjetaControlAcceso) ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario,tarjetaControlAcceso);
    }

    @Override
    public String toString() {
        return "TarjetasControlAccesoDTO{" +
                "idUsuario=" + idUsuario +
                ", tarjetaControlAcceso='" + tarjetaControlAcceso + '\'' +
                '}';
    }
}
