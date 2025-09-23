package es.futurespace.intranet.dto.mantenimiento;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CtTiposProyectoUpdateDTO {

    private String nombre;

    // No incluimos campos de auditoría (fechaAlta, idCiaUsuarioAlta, etc.) o modificados automáticamente aquí
}
