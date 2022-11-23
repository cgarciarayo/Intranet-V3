package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.dto.EmpleadosDTO;
import lombok.Data;

import java.util.List;

@Data
public class ValidacionesVacacionesGroupByEmpleadoDTO {

    private EmpleadosDTO empleado;

    private List<ValidacionesVacacionesDTO> validacionesVacacionesDTOList;
}

