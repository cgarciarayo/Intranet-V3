package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.repository.mantenimiento.CoCompaniaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class CoCompaniaServiceImpl implements CoCompaniaService {
    @Autowired
    private CoCompaniaRepository coCompaniaRepository;

    //GetAllCompanias
    @Override
    public Page<CoCompania> getAllCompanias(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return coCompaniaRepository.findAll(pageable);
    }

    //GET por idCompania
    @Override
    public CoCompania getIdCompania(Integer id) {
        return coCompaniaRepository.findByIdCompania(id);
    }

    //GET  por nombre
    @Override
    public Page<CoCompania> getCompaniasPorNombre(String nombre, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return coCompaniaRepository.findByNombreStartingWithIgnoreCase(nombre, pageable);
    }

    //GET por cif
    @Override
    public CoCompania getCompaniaPorCif(String cif) {
        return coCompaniaRepository.findByCif(cif);
    }

    //GET por codigo postal parcial o igual
    @Override
    public Page<CoCompania> getCompaniasPorCodigoPostal(String codigoPostal, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return coCompaniaRepository.findByCodigoPostalStartingWith(codigoPostal, pageable);
    }

    //GET por idCiaEmpleado, fecha alta y fecha baja null
    @Override
    public Page<CoCompania> getCompaniasPorIdCiaEmpleadoYFechas(Integer idCiaEmpleado, String fechaAltaStr, String fechaBajaStr, int page, int size) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        try {
            Date fechaAlta = sdf.parse(fechaAltaStr);
            Pageable pageable = PageRequest.of(page, size);

            return coCompaniaRepository.findByIdCiaUsuarioAltaAndFechaAltaGreaterThanEqualAndFechaBajaIsNull(
                    idCiaEmpleado, fechaAlta, pageable
            );

        } catch (ParseException e) {
            return Page.empty(); // Si la fecha es inválida, devolvemos lista vacía
        }
    }

    //GET por idCiaUsuario, fecha de alta y fecha de baja
    @Override
    public Page<CoCompania> getCompaniasPorIdCiaEmpleadoYFechasYBaja(Integer idCiaEmpleado, String fechaAltaStr, String fechaBajaStr, int page, int size) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        try {
            Date fechaAlta = sdf.parse(fechaAltaStr);
            Date fechaBaja = sdf.parse(fechaBajaStr);
            Pageable pageable = PageRequest.of(page, size);

            return coCompaniaRepository.findByIdCiaUsuarioAltaAndFechaAltaGreaterThanEqualAndFechaBaja(
                    idCiaEmpleado, fechaAlta, fechaBaja, pageable
            );
        } catch (ParseException e) {
            return Page.empty(); // Fecha malformada
        }
    }

    //GET por fecha modi mayor o igual que, no se usa porque siempre es null fechaModi
    /*
        @Override
        public Page<CoCompania> getCompaniasPorFechaModiMayorIgual(String fecha, int page, int size) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            try {
                Date fechaModi = sdf.parse(fecha);
                Pageable pageable = PageRequest.of(page, size);
                return coCompaniaRepository.findByFechaModiGreaterThanEqual(fechaModi, pageable);
            } catch (ParseException e) {
                return Page.empty(); // Fecha mal formada → página vacía
            }
        }
    */

    //PATCH por idCompania
    @Override
    public CoCompania actualizarCompaniaPorId(Integer idCompania, CoCompania nuevosDatos) {
        CoCompania existente = coCompaniaRepository.findById(idCompania)
                .orElseThrow(() -> new RuntimeException("Compañía con ID " + idCompania + " no encontrada"));

        if (nuevosDatos.getNombre() != null) {
            existente.setNombre(nuevosDatos.getNombre());
        }
        if (nuevosDatos.getCif() != null) {
            existente.setCif(nuevosDatos.getCif());
        }
        if (nuevosDatos.getDireccion() != null) {
            existente.setDireccion(nuevosDatos.getDireccion());
        }
        if (nuevosDatos.getLocalidad() != null) {
            existente.setLocalidad(nuevosDatos.getLocalidad());
        }
        if (nuevosDatos.getCodigoPostal() != null) {
            existente.setCodigoPostal(nuevosDatos.getCodigoPostal());
        }
        if (nuevosDatos.getProvincia() != null) {
            existente.setProvincia(nuevosDatos.getProvincia());
        }
        if (nuevosDatos.getPais() != null) {
            existente.setPais(nuevosDatos.getPais());
        }
        if (nuevosDatos.getTelefono1() != null) {
            existente.setTelefono1(nuevosDatos.getTelefono1());
        }
        if (nuevosDatos.getTelefono2() != null) {
            existente.setTelefono2(nuevosDatos.getTelefono2());
        }
        if (nuevosDatos.getFax() != null) {
            existente.setFax(nuevosDatos.getFax());
        }
        if (nuevosDatos.getWeb() != null) {
            existente.setWeb(nuevosDatos.getWeb());
        }
        if (nuevosDatos.getSector() != null) {
            existente.setSector(nuevosDatos.getSector());
        }
        if (nuevosDatos.getFechaAlta() != null) {
            existente.setFechaAlta(nuevosDatos.getFechaAlta());
        }
        if (nuevosDatos.getIdCiaUsuarioAlta() != null) {
            existente.setIdCiaUsuarioAlta(nuevosDatos.getIdCiaUsuarioAlta());
        }
        if (nuevosDatos.getFechaModi() != null) {
            existente.setFechaModi(nuevosDatos.getFechaModi());
        }
        if (nuevosDatos.getIdCiaUsuarioModi() != null) {
            existente.setIdCiaUsuarioModi(nuevosDatos.getIdCiaUsuarioModi());
        }
        if (nuevosDatos.getIdCiaUsuarioBaja() != null) {
            existente.setIdCiaUsuarioBaja(nuevosDatos.getIdCiaUsuarioBaja());
        }
        if (nuevosDatos.getFechaBaja() != null) {
            existente.setFechaBaja(nuevosDatos.getFechaBaja());
        }

        return coCompaniaRepository.save(existente);
    }

    //PATCH por fecha modi y idCiaUsuarioAlta, fechaModi siempre es null y este método carece de sentido
    //se queda hecho por si es necesario en un futuro
    /*
    @Override
    public CoCompania actualizarPorIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, CoCompania nuevosDatos) {
        CoCompania existente = coCompaniaRepository.findByIdCiaUsuarioAlta(idCiaUsuarioAlta);

        if (existente == null) {
            throw new RuntimeException("No se encontró ninguna compañía con idCiaUsuarioAlta = "
                    + idCiaUsuarioAlta);
        }

        if (nuevosDatos.getNombre() != null) {
            existente.setNombre(nuevosDatos.getNombre());
        }
        if (nuevosDatos.getCif() != null) {
            existente.setCif(nuevosDatos.getCif());
        }
        if (nuevosDatos.getDireccion() != null) {
            existente.setDireccion(nuevosDatos.getDireccion());
        }
        if (nuevosDatos.getLocalidad() != null) {
            existente.setLocalidad(nuevosDatos.getLocalidad());
        }
        if (nuevosDatos.getCodigoPostal() != null) {
            existente.setCodigoPostal(nuevosDatos.getCodigoPostal());
        }
        if (nuevosDatos.getProvincia() != null) {
            existente.setProvincia(nuevosDatos.getProvincia());
        }
        if (nuevosDatos.getPais() != null) {
            existente.setPais(nuevosDatos.getPais());
        }
        if (nuevosDatos.getTelefono1() != null) {
            existente.setTelefono1(nuevosDatos.getTelefono1());
        }
        if (nuevosDatos.getTelefono2() != null) {
            existente.setTelefono2(nuevosDatos.getTelefono2());
        }
        if (nuevosDatos.getFax() != null) {
            existente.setFax(nuevosDatos.getFax());
        }
        if (nuevosDatos.getWeb() != null) {
            existente.setWeb(nuevosDatos.getWeb());
        }
        if (nuevosDatos.getSector() != null) {
            existente.setSector(nuevosDatos.getSector());
        }
        if (nuevosDatos.getFechaAlta() != null) {
            existente.setFechaAlta(nuevosDatos.getFechaAlta());
        }
        if (nuevosDatos.getIdCiaUsuarioModi() != null) {
            existente.setIdCiaUsuarioModi(nuevosDatos.getIdCiaUsuarioModi());
        }
        if (nuevosDatos.getFechaModi() != null) {
            existente.setFechaModi(nuevosDatos.getFechaModi());
        }
        if (nuevosDatos.getIdCiaUsuarioBaja() != null) {
            existente.setIdCiaUsuarioBaja(nuevosDatos.getIdCiaUsuarioBaja());
        }
        if (nuevosDatos.getFechaBaja() != null) {
            existente.setFechaBaja(nuevosDatos.getFechaBaja());
        }

        return coCompaniaRepository.save(existente);
    }
    */

    //PATCH por cif
    @Override
    public CoCompania actualizarPorCif(String cif, CoCompania nuevosDatos) {
        CoCompania existente = coCompaniaRepository.findByCif(cif);

        if (existente == null) {
            throw new RuntimeException("No se encontró ninguna compañía con CIF = " + cif);
        }

        if (nuevosDatos.getNombre() != null) {
            existente.setNombre(nuevosDatos.getNombre());
        }
        if (nuevosDatos.getDireccion() != null) {
            existente.setDireccion(nuevosDatos.getDireccion());
        }
        if (nuevosDatos.getLocalidad() != null) {
            existente.setLocalidad(nuevosDatos.getLocalidad());
        }
        if (nuevosDatos.getCodigoPostal() != null) {
            existente.setCodigoPostal(nuevosDatos.getCodigoPostal());
        }
        if (nuevosDatos.getProvincia() != null) {
            existente.setProvincia(nuevosDatos.getProvincia());
        }
        if (nuevosDatos.getPais() != null) {
            existente.setPais(nuevosDatos.getPais());
        }
        if (nuevosDatos.getTelefono1() != null) {
            existente.setTelefono1(nuevosDatos.getTelefono1());
        }
        if (nuevosDatos.getTelefono2() != null) {
            existente.setTelefono2(nuevosDatos.getTelefono2());
        }
        if (nuevosDatos.getFax() != null) {
            existente.setFax(nuevosDatos.getFax());
        }
        if (nuevosDatos.getWeb() != null) {
            existente.setWeb(nuevosDatos.getWeb());
        }
        if (nuevosDatos.getSector() != null) {
            existente.setSector(nuevosDatos.getSector());
        }
        if (nuevosDatos.getFechaModi() != null) {
            existente.setFechaModi(nuevosDatos.getFechaModi());
        }
        if (nuevosDatos.getIdCiaUsuarioModi() != null) {
            existente.setIdCiaUsuarioModi(nuevosDatos.getIdCiaUsuarioModi());
        }
        if (nuevosDatos.getFechaBaja() != null) {
            existente.setFechaBaja(nuevosDatos.getFechaBaja());
        }
        if (nuevosDatos.getIdCiaUsuarioBaja() != null) {
            existente.setIdCiaUsuarioBaja(nuevosDatos.getIdCiaUsuarioBaja());
        }

        return coCompaniaRepository.save(existente);
    }

    //POST completo
    @Override
    public CoCompania crearCoCompania(CoCompania nuevaCompania) {
        return coCompaniaRepository.save(nuevaCompania);
    }

}
