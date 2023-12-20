package es.futurespace.intranet.dto.vacaciones;


import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class ContadorVacacionesDTO {
    private Integer diasPresente;
    private Integer diasPasado;
    private Integer diasSobreEsfuerzo;
    private Integer diasFuturo;
    public boolean isPresent(){
        return diasPresente != null && diasPasado != null && diasSobreEsfuerzo != null && diasFuturo != null;
    }

}


