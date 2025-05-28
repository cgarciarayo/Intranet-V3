package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.service.mantenimiento.CoCompaniaService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class CoCompaniaController {

    @Autowired
    private CoCompaniaService coCompaniaService;

    /**
     * GET  /compania: Devuelve la lista de compañías con paginación según los parámetros indicados.
     *
     * @param page Número de página a solicitar (empezando desde 0).
     * @param size Cantidad de registros por página.
     * @return Page con el contenido paginado de compañías.
     * - Si la tabla tiene datos, devuelve la lista correspondiente a la página solicitada.
     * - Si no hay datos en esa página, devuelve un content vacío.
     */
    @GetMapping("/compania")
    public Page<CoCompania> getAllCompanias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return coCompaniaService.getAllCompanias(page, size);
    }

    /**
     * GET /compania/{id}: Devuelve la compañía que coincide con el idCompania dado.
     *
     * @param id Identificador de la compañía a buscar.
     * @return CoCompania con el id especificado, o null si no existe.
     */
    @GetMapping("/compania/{id}")
    public CoCompania getCompaniaPorId(@PathVariable("id") Integer id) {
        return coCompaniaService.getIdCompania(id);
    }

    /**
     * GET /compania/nombre/{nombre}&page=0&size=10:
     * Devuelve una página de compañías cuyo nombre empieza por el texto proporcionado (case-insensitive).
     *
     * @param nombre Texto con el que deben empezar los nombres de las compañías.
     * @param page   Número de página (opcional, por defecto 0).
     * @param size   Tamaño de página (opcional, por defecto 10).
     * @return Página con las compañías que cumplen el filtro (vacía si no hay coincidencias).
     */
    @GetMapping("/compania/nombre/{nombre}")
    public Page<CoCompania> getCompaniasPorNombre(
            @PathVariable String nombre,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return coCompaniaService.getCompaniasPorNombre(nombre, page, size);
    }

    /**
     * GET /compania/cif/{cif}: Devuelve la compañía cuyo CIF coincide exactamente con el valor proporcionado.
     *
     * @param cif CIF de la compañía a buscar.
     * @return Objeto CoCompania si se encuentra, o null si no existe.
     */
    @GetMapping("/compania/cif/{cif}")
    public CoCompania getCompaniaPorCif(@PathVariable String cif) {
        return coCompaniaService.getCompaniaPorCif(cif);
    }

    /**
     * GET /compania/codigoPostal/{codigoPostal}&page=0&size=10:
     * Devuelve una página de compañías cuyo código postal empieza por el valor dado.
     *
     * @param codigoPostal Texto con el que debe empezar el código postal.
     * @param page         Número de página (opcional, default 0).
     * @param size         Tamaño de página (opcional, default 10).
     * @return Página con las compañías filtradas, o página vacía si no hay coincidencias.
     */
    @GetMapping("/compania/codigoPostal/{codigoPostal}")
    public Page<CoCompania> getCompaniasPorCodigoPostal(
            @PathVariable String codigoPostal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return coCompaniaService.getCompaniasPorCodigoPostal(codigoPostal, page, size);
    }

    /**
     * GET /compania/idCiaEmpleado/{idCiaEmpleado}/{fechaAlta}?page=0&size=10:
     * Devuelve compañías donde idCiaEmpleado coincida, fechaAlta sea mayor o igual a la indicada
     * y fechaBaja sea null (por defecto).
     *
     * @param idCiaUsuarioAlta ID del usuario que dio de alta la compañía.
     * @param fechaAlta Fecha mínima (inclusive) en formato yyyy-MM-dd.
     * @param page Página solicitada (por defecto 0).
     * @param size Tamaño de página (por defecto 10).
     * @return Página de resultados o vacía si no hay coincidencias.
     */
    @GetMapping("/compania/idCiaUsuarioAlta/{idCiaUsuarioAlta}/{fechaAlta}")
    public Page<CoCompania> getCompaniasPorIdCiaEmpleadoYFechas(
            @PathVariable Integer idCiaUsuarioAlta,
            @PathVariable String fechaAlta,
            @RequestParam(required = false) String fechaBaja, // ya no se usa realmente
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return coCompaniaService.getCompaniasPorIdCiaEmpleadoYFechas(idCiaUsuarioAlta, fechaAlta, fechaBaja, page, size);
    }

    /**
     * GET /compania/idCiaUsuarioAlta/{idCiaUsuarioAlta}/{fechaAlta}/{fechaBaja}:
     * Devuelve compañías cuyo idCiaUsuarioAlta coincida, fechaAlta sea >= a la indicada,
     * y fechaBaja coincida con la fecha exacta indicada.
     *
     * @param idCiaUsuarioAlta ID del usuario que dio de alta la compañía.
     * @param fechaAlta Fecha mínima (inclusive) para el alta.
     * @param fechaBaja Fecha exacta de baja (debe existir).
     * @param page Página (opcional, default 0).
     * @param size Tamaño de página (opcional, default 10).
     * @return Página con las compañías filtradas o vacía.
     */
    @GetMapping("/compania/idCiaUsuarioAlta/{idCiaUsuarioAlta}/{fechaAlta}/{fechaBaja}")
    public Page<CoCompania> getCompaniasPorIdCiaEmpleadoYFechasYBaja(
            @PathVariable Integer idCiaUsuarioAlta,
            @PathVariable String fechaAlta,
            @PathVariable String fechaBaja,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return coCompaniaService.getCompaniasPorIdCiaEmpleadoYFechasYBaja(idCiaUsuarioAlta, fechaAlta, fechaBaja, page, size);
    }

    /**
     * GET /compania/fechaModi/{fecha}?page=0&size=10:
     * Devuelve una página de compañías cuya fecha de modificación sea mayor o igual a la indicada.
     *
     * @param fecha Fecha mínima (inclusive) en formato yyyy-MM-dd.
     * @param page  Número de página (opcional, default 0).
     * @param size  Tamaño de página (opcional, default 10).
     * @return Página de compañías filtradas, o vacía si no hay coincidencias o la fecha no es válida.

     * Se queda hecho por si en un futuro fuese necesario este método pero en esta tabla fechaModi es siempre null
     * y por esa razón este método no tiene sentido

        @GetMapping("/compania/fechaModi/{fecha}")
        public Page<CoCompania> getCompaniasPorFechaModiMayorIgual(
                @PathVariable String fecha,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size) {
            return coCompaniaService.getCompaniasPorFechaModiMayorIgual(fecha, page, size);
        }

     */

    /**
     * PATCH /compania/{idCompania}:
     * Actualiza parcialmente los campos de una compañía.
     * Solo se modifican los campos no nulos enviados en el body.
     *
     * @param idCompania ID de la compañía a actualizar.
     * @param nuevosDatos Objeto con los campos a modificar (los nulos se ignoran).
     * @return Objeto actualizado de tipo CoCompania.
     */
    @PatchMapping("/compania/{idCompania}")
    public CoCompania actualizarCompaniaParcial(
            @PathVariable Integer idCompania,
            @RequestBody CoCompania nuevosDatos) {
        return coCompaniaService.actualizarCompaniaPorId(idCompania, nuevosDatos);
    }

    /**
     * PATCH /compania/actualizarPorIdCiaUsuarioYFecha/{idCiaUsuarioAlta}:
     * Actualiza parcialmente los datos de una compañía filtrando por idCiaUsuarioAlta y fechaModi.
     * Solo se modifican los campos no nulos enviados en el body.
     *
     * @param idCiaUsuarioAlta ID del usuario que dio de alta la compañía (PathVariable).
     * @param nuevosDatos Objeto con los campos que se desean modificar (los nulos se ignoran).
     * @return Objeto actualizado de tipo CoCompania.
     *
     * No se incluye el filtro con fechaModi porque en esta tabla fechaModi es siempre null
     * Tampoco tine mucho sentido este metodo puesto que un usuario con el mismo idCiaUsuario puede haber
     * dado de alta a varias compañias
     * Se queda hecho por si se le encuentra utilidad en un futuro

        @PatchMapping("/compania/actualizarPorIdCiaUsuario/{idCiaUsuarioAlta}")
        public CoCompania actualizarPorIdCiaUsuarioAltaYFechaModi(
                @PathVariable Integer idCiaUsuarioAlta,
                @RequestBody CoCompania nuevosDatos) {
            return coCompaniaService.actualizarPorIdCiaUsuarioAlta(idCiaUsuarioAlta, nuevosDatos);
        }

     */

    /**
     * PATCH /compania/actualizarPorCif/{cif}:
     * Actualiza parcialmente los datos de una compañía filtrando por su CIF.
     * Solo se modifican los campos no nulos enviados en el body.
     *
     * @param cif CIF de la compañía a actualizar (PathVariable).
     * @param nuevosDatos Objeto con los campos que se desean modificar (los nulos se ignoran).
     * @return Objeto actualizado de tipo CoCompania.
     */
    @PatchMapping("/compania/actualizarPorCif/{cif}")
    public CoCompania actualizarPorCif(
            @PathVariable String cif,
            @RequestBody CoCompania nuevosDatos) {
        return coCompaniaService.actualizarPorCif(cif, nuevosDatos);
    }

    /**
     * POST /compania:
     * Crea una nueva compañía con todos los campos enviados en el body.
     *
     * @param nuevaCompania Objeto CoCompania con todos los campos a guardar.
     * @return Objeto CoCompania recién creado.
     */
    @PostMapping("/compania")
    public CoCompania crearCompania(@RequestBody CoCompania nuevaCompania) {
        return coCompaniaService.crearCoCompania(nuevaCompania);
    }

}
