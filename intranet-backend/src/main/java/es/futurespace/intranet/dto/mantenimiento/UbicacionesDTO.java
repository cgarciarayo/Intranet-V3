package es.futurespace.intranet.dto.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import lombok.Data;

import java.util.List;

@Data
public class UbicacionesDTO {

    private List<CtPaises> paisesList;

    private List<CtProvincias> provinciasList;
}
