package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.utils.constants.ProyectosConstants;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface ClienteRepository extends JpaRepository<ClClientes, Integer> {

    //Obtiene un Cliente por su id
    ClClientes findByIdCliente(Integer idCliente);

    //Obtiene un Cliente por su nombre
    ClClientes findByNombreLike(String nombre);

    //Obtiene un Cliente por su CIF
    ClClientes findByCif(String cif);

    //Devuelve la lista de clientes con paginación dependiendo del parámetro
    // que se introduzca en el filtro de búsqueda
    /*@Query(value = "SELECT * FROM CL_CLIENTES cl LEFT OUTER JOIN CT_TIPOS_CLIENTE ct ON cl.idTipoCliente = ct.idTipoCliente " +
            "LEFT OUTER JOIN CT_SECTORES s ON cl.idSector= s.idSector WHERE CAST(cl.idCliente as CHAR) LIKE %:userTextFilter% " +
            "or cl.nombre LIKE %:userTextFilter% or cl.cif LIKE %:userTextFilter%  or ct.nombre LIKE %:userTextFilter% " +
            "or s.nombre LIKE %:userTextFilter% ORDER BY cl.nombre ASC", nativeQuery = true)*/

    /**
     * Consulta para obtener el cliente cuando se hace uso del buscador (se puede buscar por nombre o cif).
     * @param pageable
     * @param userTextFilter
     * @return
     */
    /*@Query(value = """
            SELECT cl FROM ClClientes cl WHERE CAST(cl.idCliente as string) LIKE %:userTextFilter% \
            or cl.nombre LIKE %:userTextFilter% or cl.cif LIKE %:userTextFilter%  or cl.tipoCliente.nombre LIKE %:userTextFilter% \
            or cl.sector.nombre LIKE %:userTextFilter% ORDER BY cl.nombre ASC\
            """)*/
    @Query(value = """
            SELECT cl FROM ClClientes cl WHERE cl.nombre LIKE %:userTextFilter% or 
                                               cl.cif LIKE %:userTextFilter% ORDER BY cl.nombre ASC
            """)
    Page<ClClientes> findClientesPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    /**
     * Consulta que obtiene todos los clientes para poder mostrarlos.
     * @param pageable
     * @return
     */
    @Query(value = """
            SELECT cl FROM ClClientes cl WHERE cl.nombre is not null ORDER BY cl.nombre ASC\
            """)
    Page<ClClientes> findAllClientesPageable(Pageable pageable);

    /**
     * Consulta que devuelve el numero total de clientes en la tabla CL_CLIENTES.
     * @return
     */
    @Query(value = """
            SELECT COUNT (cl) FROM ClClientes cl\
            """)
    Integer numberClients();

    //Actualiza los datos de un cliente
    @Modifying
    @Query(value = """
            UPDATE ClClientes ct SET \
            ct.nombre = :nombre, ct.email=:email, ct.cif=:cif, ct.direccion=:direccion, ct.localidad=:localidad, \
            ct.codigoPostal=:codigoPostal, ct.provincia=:provincia, ct.pais=:pais, \
            ct.telefono1=:telefono1, ct.telefono2=:telefono2, ct.web=:web, \
            ct.tipoCliente=:idTipoCliente, ct.sector=:idSector, ct.empleadoTAM=:idCiaEmpleadoTamSdm, \
            ct.exCliente=:exCliente, ct.idCiaUsuarioModi=:idCiaUsuarioModi \
            WHERE ct.idCliente=:idCliente\
            """)
    void updateCliente(@Param("idCliente") Integer idCliente,
                       @Param("nombre") String nombre,
                       @Param("email") String email,
                       @Param("cif") String cif,
                       @Param("direccion") String direccion,
                       @Param("localidad") String localidad,
                       @Param("codigoPostal") String codigoPostal,
                       @Param("provincia") CtProvincias provincia,
                       @Param("pais") CtPaises pais,
                       @Param("telefono1") String telefono1,
                       @Param("telefono2") String telefono2,
                       @Param("web") String web,
                       @Param("idTipoCliente") CtTiposCliente idTipoCliente,
                       @Param("idSector") CtSectores idSector,
                       @Param("idCiaEmpleadoTamSdm") EmEmpleados idCiaEmpleadoTamSdm,
                       @Param("exCliente") Boolean exCliente,
                       @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi );

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    //Devuelve una lista con todos los clientes pero en objetos ClienteLimitedDTO
    @Query("""
            SELECT NEW es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO(cl.idCliente, cl.nombre, cl.cif, \
            cl.pais.nombre) FROM ClClientes cl\
            """)
    List<ClienteLimitedDTO> getAllClientesLimited();

    //Devuelve una lista con los clientes de los proyectos identificados por su id.
    @Query("SELECT DISTINCT pr.cliente FROM PrProyectos pr WHERE pr.idProyecto IN :idProyectos")
    List<ClClientes> getClientesByIdProjects(@Param("idProyectos") List<Integer> idProyectos);

    //Devuelve una lista con todos los clientes de los proyectos que hay activos en objetos ClienteLimitedDTO
    @Query("SELECT NEW es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO(cl.idCliente, cl.nombre, cl.cif, " +
            "cl.pais.nombre) FROM ClClientes cl WHERE cl.idCliente IN (SELECT p.idCliente FROM PrProyectos as p " +
            "WHERE (p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_3 +" OR p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_4+" OR p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_6+"))")
    List<ClienteLimitedDTO> getAllClientesLimitedFromActiveProjects();

    //Devuelve una lista con todos los clientes de todos los proyectos en objetos ClienteLimitedDTO
    @Query("""
            SELECT NEW es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO(cl.idCliente, cl.nombre, cl.cif, \
            cl.pais.nombre) FROM ClClientes cl WHERE cl.idCliente IN (SELECT p.idCliente FROM PrProyectos as p)\
            """)
    List<ClienteLimitedDTO> getAllClientesLimitedFromAllProjects();

    /**
     * Busca todos los proyectos activos en los que el empleado participa como RT, RC, Director o TAM/SDM y obtiene los
     * clientes de esos proyectos
     *
     * @param idCiaEmpleado el código del empleado en cuestión
     * @return una lista de clientes
     */
    @Query("SELECT NEW es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO(cl.idCliente, cl.nombre, cl.cif, " +
            "cl.pais.nombre) FROM ClClientes cl WHERE cl.idCliente IN (SELECT p.idCliente FROM PrProyectos as p " +
            "INNER JOIN ClClientes as cl on p.idCliente=cl.idCliente " +
            "INNER JOIN CtUnidadesEjecucion as ue on p.idUnidadEjecucion=ue.idUnidadEjecucion " +
            "WHERE (p.idEstadoProyecto=3 OR p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_4+" OR p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_6+")" +
            "AND (p.idCiaRT = :idCiaEmpleado OR p.idCiaRC = :idCiaEmpleado OR ue.idCiaDirector = :idCiaEmpleado" +
            " OR cl.idCiaEmpleadoTamSdm=:idCiaEmpleado))")
    List<ClienteLimitedDTO> getAllClientsFromActiveProjectsByUser(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Busca todos los proyectos en los que el empleado participa o participó como RT, RC, Director o TAM/SDM y
     * obtiene los clientes de esos proyectos
     *
     * @param idCiaEmpleado el código del empleado en cuestión
     * @return una lista de clientes
     */
    @Query("""
            SELECT NEW es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO(cl.idCliente, cl.nombre, cl.cif, \
            cl.pais.nombre) FROM ClClientes cl WHERE cl.idCliente IN (SELECT p.idCliente FROM PrProyectos as p \
            INNER JOIN ClClientes as cl on p.idCliente=cl.idCliente \
            INNER JOIN CtUnidadesEjecucion as ue on p.idUnidadEjecucion=ue.idUnidadEjecucion \
            WHERE (p.idCiaRT = :idCiaEmpleado OR p.idCiaRC = :idCiaEmpleado OR ue.idCiaDirector = :idCiaEmpleado\
             OR cl.idCiaEmpleadoTamSdm=:idCiaEmpleado))\
            """)
    List<ClienteLimitedDTO> getAllClientsFromAllProjectsByUser(@Param("idCiaEmpleado") Integer idCiaEmpleado);
}
