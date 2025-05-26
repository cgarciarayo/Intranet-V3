package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;
import java.util.List;

public interface ApiProyectosRepository extends JpaRepository<PrProyectos, Integer> {
    /*
    Busca todos los registros de la tabla PR_PROYECTOS
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr")
    Page<PrProyectos> getAllPrProyectos(Pageable pageable);

    /*
    Busca un registro de la tabla PR_PROYECTOS por su id
    @param idProyecto
    @return: El registro pedido
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idProyecto = :idProyecto")
    PrProyectos getPrProyectosByIdProyecto(int idProyecto);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idProyectoPadre
    @param idProyectoPadre
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idProyectoPadre = :idProyectoPadre")
    Page<PrProyectos> getAllPrProyectosByIdProyectoPadre(int idProyectoPadre, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idUnidadEjecucion
    @param idUnidadEjecucion
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idUnidadEjecucion = :idUnidadEjecucion")
    Page<PrProyectos> getAllPrProyectosByIdUnidadEjecucion(int idUnidadEjecucion, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idLineasNegocio
    @param idLineasNegocio
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idLineasNegocio = :idLineasNegocio")
    Page<PrProyectos> getAllPrProyectosByIdLineasNegocio(int idLineasNegocio, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con una fechaInicio
    @param fechaInicio
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.fechaInicio = :fechaInicio")
    Page<PrProyectos> getAllPrProyectosByFechaInicio(Date fechaInicio, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con una fechaFin
    @param fechaFin
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.fechaFin = :fechaFin")
    Page<PrProyectos> getAllPrProyectosByFechaFin(Date fechaFin, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con una fechaGarantia
    @param fechaGarantia
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where FUNCTION('DATE', pr.fechaGarantia) = :fechaGarantia")
    Page<PrProyectos> getAllPrProyectosByFechaGarantia(Date fechaGarantia, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idCiaRT
    @param idCiaRT
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idCiaRT = :idCiaRT")
    Page<PrProyectos> getAllPrProyectosByIdCiaRT(int idCiaRT, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idCiaSegundoRT
    @param idCiaSegundoRT
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idCiaSegundoRT = :idCiaSegundoRT")
    Page<PrProyectos> getAllPrProyectosByIdCiaSegundoRT(int idCiaSegundoRT, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idCiaRC
    @param idCiaRC
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idCiaRC = :idCiaRC")
    Page<PrProyectos> getAllPrProyectosByIdCiaRC(int idCiaRC, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idEstadoProyecto
    @param idEstadoProyecto
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idEstadoProyecto = :idEstadoProyecto")
    Page<PrProyectos> getAllPrProyectosByIdEstadoProyecto(int idEstadoProyecto, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idTipoProyecto
    @param idTipoProyecto
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idTipoProyecto = :idTipoProyecto")
    Page<PrProyectos> getAllPrProyectosByIdTipoProyecto(int idTipoProyecto, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idTipoDesarrollo
    @param idTipoDesarrollo
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idTipoDesarrollo = :idTipoDesarrollo")
    Page<PrProyectos> getAllPrProyectosByIdTipoDesarrollo(int idTipoDesarrollo, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idCliente
    @param idCliente
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idCliente = :idCliente")
    Page<PrProyectos> getAllPrProyectosByIdCliente(int idCliente, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un lugar
    @param lugar
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.lugar = :lugar")
    Page<PrProyectos> getAllPrProyectosByLugar(String lugar, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idTipoGestorDocumental
    @param idTipoGestorDocumental
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idTipoGestorDocumental = :idTipoGestorDocumental")
    Page<PrProyectos> getAllPrProyectosByIdTipoGestorDocumental(int idTipoGestorDocumental, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con una fechaAlta
    @param fechaAlta
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where FUNCTION('DATE', pr.fechaAlta) = :fechaAlta")
    Page<PrProyectos> getAllPrProyectosByFechaAlta(Date fechaAlta, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idCiaUsuarioAlta
    @param idCiaUsuarioAlta
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idCiaUsuarioAlta = :idCiaUsuarioAlta")
    Page<PrProyectos> getAllPrProyectosByIdCiaUsuarioAlta(int idCiaUsuarioAlta, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con una fechaModi
    @param fechaModi
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where FUNCTION('DATE', pr.fechaModi) = :fechaModi")
    Page<PrProyectos> getAllPrProyectosByFechaModi(Date fechaModi, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS posteriores a una fechaModi
    @param fechaModi
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where FUNCTION('DATE', pr.fechaModi) >= :fechaModi")
    Page<PrProyectos> getAllPrProyectosByFechaModiGE(Date fechaModi, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idCiaUsuarioModi
    @param idCiaUsuarioModi
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idCiaUsuarioModi = :idCiaUsuarioModi")
    Page<PrProyectos> getAllPrProyectosByIdCiaUsuarioModi(int idCiaUsuarioModi, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con un idCompania
    @param idCompania
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where pr.idCompania = :idCompania")
    Page<PrProyectos> getAllPrProyectosByIdCompania(int idCompania, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con una fechaArranqueProyecto
    @param fechaArranqueProyecto
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where FUNCTION('DATE', pr.fechaArranqueProyecto) = :fechaArranqueProyecto")
    Page<PrProyectos> getAllPrProyectosByFechaArranqueProyecto(Date fechaArranqueProyecto, Pageable pageable);

    /*
    Busca todos los registros de la tabla PR_PROYECTOS con una fechaBaja
    @param fechaBaja
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select pr from PrProyectos pr where FUNCTION('DATE', pr.fechaBaja) = :fechaBaja")
    Page<PrProyectos> getAllPrProyectosByFechaBaja(Date fechaBaja, Pageable pageable);

    /*
    Busca todos los ids de empleados de la tabla EM_EMPLEADOS
    @return: Lista con los ids de los empleados
    */
    @Query(value = "Select em.idCiaEmpleado from EmEmpleados em")
    List<Integer> getIdsEmpleados();

    /*
    Busca todos los ids de proyectos de la tabla PR_PROYECTOS
    @return: Lista con los ids de los proyectos
    */
    @Query(value = "Select pr.idProyecto from PrProyectos pr")
    List<Integer> getIdsProyectos();

    /*
    Busca todos los ids de las unidades de ejecicion de la tabla CT_UNIDADES_EJECUCION
    @return: Lista con los ids de las unidades de ejecicion
    */
    @Query(value = "Select ue.idUnidadEjecucion from CtUnidadesEjecucion ue")
    List<Integer> getIdsUnidadesEjecucion();

    /*
    Busca todos los ids de las lineas de negocio de la tabla CT_LINEAS_NEGOCIO
    @return: Lista con los ids de las lineas de negocio
    */
    @Query(value = "Select lin.idLineaNegocio from CtLineasNegocio lin")
    List<Integer> getIdsLineasNegocio();

    /*
    Busca todos los ids de los estados de proyecto de la tabla CT_ESTADOS_PROYECTO
    @return: Lista con los ids de los estados de proyecto
    */
    @Query(value = "Select ep.idEstadoProyecto from CtEstadosProyecto ep")
    List<Integer> getIdsEstadosProyecto();

    /*
    Busca todos los ids de los tipos de proyecto de la tabla CT_TIPOS_PROYECTO
    @return: Lista con los ids de los tipos de proyecto
    */
    @Query(value = "Select tp.idTipoProyecto from CtTiposProyecto tp")
    List<Integer> getIdsTiposProyecto();

    /*
    Busca todos los ids de los tipos de desarrollo de la tabla CT_TIPOS_DESARROLLO
    @return: Lista con los ids de los tipos de desarrollo
    */
    @Query(value = "Select td.idTipoDesarrollo from CtTiposDesarrollo td")
    List<Integer> getIdsTiposDesarrollo();

    /*
    Busca todos los ids de clientes de la tabla CL_CLIENTES
    @return: Lista con los ids de los clientes
    */
    @Query(value = "Select cl.idCliente from ClClientes cl")
    List<Integer> getIdsClientes();

    /*
    Busca todos los ids de tipos de gestor documenal de la tabla CT_TIPOS_GESTOR_DOCUMENTAL
    @return: Lista con los ids de los tipos de gestor documenal
    */
    @Query(value = "Select tgd.id from CtTiposGestorDocumental tgd")
    List<Integer> getIdsTiposGestorDocumental();

    /*
    Busca todos los ids de las companias de la tabla CO_COMPANIA
    @return: Lista con los ids de las companias
    */
    @Query(value = "Select com.idCompania from CoCompania com")
    List<Integer> getIdsCompania();

    

}
