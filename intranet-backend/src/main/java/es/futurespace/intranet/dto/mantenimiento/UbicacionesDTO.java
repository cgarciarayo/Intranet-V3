package es.futurespace.intranet.dto.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;

import java.util.List;
import java.util.Objects;

public class UbicacionesDTO {

    private List<CtPaises> paisesList;

    private  List<CtProvincias> provinciasList;


    public List<CtPaises> getPaisesList() {
        return paisesList;
    }

    public void setPaisesList(List<CtPaises> paisesList) {
        this.paisesList = paisesList;
    }

    public List<CtProvincias> getProvinciasList() {
        return provinciasList;
    }

    public void setProvinciasList(List<CtProvincias> provinciasList) {
        this.provinciasList = provinciasList;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UbicacionesDTO that = (UbicacionesDTO) o;
        return Objects.equals(paisesList, that.paisesList) && Objects.equals(provinciasList, that.provinciasList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paisesList, provinciasList);
    }

    @Override
    public String toString() {
        return "UbicacionesDTO{" +
                "paisesList=" + paisesList +
                ", provinciasList=" + provinciasList +
                '}';
    }
}
