package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.calendario.CtTiposDia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TiposDiaRepository extends JpaRepository<CtTiposDia, Integer> {

    CtTiposDia findByIdTipoDia(Integer idTipoDia);
    CtTiposDia findByNombre(String nombre);
}
