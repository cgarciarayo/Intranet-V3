package es.futurespace.intranet.service.vacaciones;


import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.controller.vacaciones.VacacionesController;
import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import javax.inject.Inject;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.sql.Date;
import java.util.Map;

//@RunWith(SpringRunning.class)
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, EmEmpleados.class, AuthoritiesConstants.class})
public class VacacionesServiceImplTest {

    @Mock
    private EmpleadosRepository empleadosRepository;

    @Mock
    private SolicitudesVacacionesRepository solicitudesVacacionesRepository;

    @Mock
    private SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private VacacionesController vacacionesController;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private VacacionesServiceImpl vacacionesServiceImpl;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getPeticionesVacacionesThrowException() throws Exception {

        Exception exception = null;
        try {
            vacacionesServiceImpl.getPeticionesVacaciones("", new ArrayList(), new ArrayList(), 'a');
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    /*@Test
    public void testControllerVacaciones() throws IntranetException{
        vacacionesController.getPeticionesVacacionesString()
    }*/

    @Test
    public void getListEmPeticionesFromRepositoryVacaciones() throws ParseException, IntranetException {
        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(1002);
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados)).thenReturn(listaEmSolicitudesVacaciones);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();

        peticiones.addAll(vacacionesServiceImpl.getPeticionesVacaciones("2019-04-29 2019-04-30", idsCiaEmpleados, null, 'D'));
        Assert.assertEquals(peticiones, listaEmSolicitudesVacaciones);


    }

    @Test
    public void getListEmPetcionesForMangerImplementation() throws ParseException, IntranetException {
        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(1002);
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados)).thenReturn(listaEmSolicitudesVacaciones);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();

        peticiones.addAll(vacacionesServiceImpl.getPeticionesVacacionesManager("2019-04-29 2019-04-30", idsCiaEmpleados, 'D'));
        Assert.assertEquals(peticiones, listaEmSolicitudesVacaciones);


    }

    @Test
    public void getListPeticionesForPLImplementation() throws ParseException, IntranetException {
        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(1002);
        List<Integer> idsProyectos = new ArrayList<>();
        idsProyectos.add(4344);
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados)).thenReturn(listaEmSolicitudesVacaciones);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();

        peticiones.addAll(vacacionesServiceImpl.getPeticionesVacacionesPL("2019-04-29 2019-04-30", idsCiaEmpleados, idsProyectos, 'D'));
        Assert.assertEquals(peticiones, listaEmSolicitudesVacaciones);


    }

    @Test
    public void getPeticionesByIdProject() throws ParseException, IntranetException {
        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);
        List<Integer> idsCiaEmpleados = new ArrayList<>();
        idsCiaEmpleados.add(1002);
        List<Integer> idsProyectos = new ArrayList<>();
        idsProyectos.add(4344);
        List<Long> idsEstados = new ArrayList<>();
        idsEstados.add(18L);
        when(solicitudesVacacionesProyectoRepository.getVacationByProjectID(fechaInicio, fechaFin, idsProyectos, idsEstados)).thenReturn(listaEmSolicitudesVacaciones);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();

        peticiones.addAll(vacacionesServiceImpl.findPeticionesByProjectID(fechaInicio, fechaFin, idsProyectos, idsEstados, "USUARIOTEST"));
        Assert.assertEquals(peticiones, listaEmSolicitudesVacaciones);


    }

    @Test
    public void getSerializadoresDeVacaciones() {
        /**
         * CONSTANTES SERIALIZACION DE VACACIONES
         *
         */

        String NOMBRE = "nombre";
        String APELLIDO1 = "apellido1";
        String APELLIDO2 = "apellido2";
        String PROYECTOS = "proyectos";
        String FINICIO = "fechaInicio";
        String FFIN = "fechaFin";
        String DESCRIPCION = "descripcion";
        String EMPLEADOS = "empleados";
        String VALORES = "valores";
        String ERRORJSON = "Error al parsear un JSON";
        String CLIENTE = "cliente";
        String NOMBREM = "nombreM";
        String APELLIDO1M = "apellido1M";
        String APELLIDO2M = "apellido2M";
        String ESTADO = "estado";

        Date fechaInicio = Date.valueOf("2019-04-29");
        Date fechaFin = Date.valueOf("2019-04-30");
        Date fechaAlta = Date.valueOf("2019-03-25");

        VcSolicitudesVacaciones emPeticionesVacaciones = new VcSolicitudesVacaciones();
        CtEstadosVacaciones emEstadosVacaciones = new CtEstadosVacaciones();
        emEstadosVacaciones.setEstado("D");
        emEstadosVacaciones.setIdEstadoVacaciones(18);
        emEstadosVacaciones.setDescripcion("Disfrutado");
        emPeticionesVacaciones.setEstadoVacaciones(emEstadosVacaciones);
        emPeticionesVacaciones.setIdSolicitudVacaciones(1);
        emPeticionesVacaciones.setIdCiaEmpleado(1002);
        emPeticionesVacaciones.setIdEstadoVacaciones(18);
        emPeticionesVacaciones.setFechaInicio(fechaInicio);
        emPeticionesVacaciones.setFechaFin(fechaFin);
        emPeticionesVacaciones.setFechaAlta(fechaAlta);
        emPeticionesVacaciones.setIdCiaUsuarioAlta(1002);
        emPeticionesVacaciones.setDescripcion("clase emPeticioncesVaciones mockiada para TEST unitario");
        EmEmpleados emplado = new EmEmpleados();
        emPeticionesVacaciones.setEmpleado(emplado);
        List<VcSolicitudesVacaciones> listaEmSolicitudesVacaciones = new ArrayList<>();
        listaEmSolicitudesVacaciones.add(emPeticionesVacaciones);

        /*
         ************************************************************************
         *************************MOCK DE PROYECTO*******************************
         ************************************************************************
         */
        PrProyectos proyectoMock = new PrProyectos();
        proyectoMock.setId(0);
        proyectoMock.setNombre("FUTURESPACE");
        proyectoMock.setFechaInicio(Date.valueOf("2000-12-01"));
        proyectoMock.setIdCliente(1);
        when(proyectoRepository.getProyecto0()).thenReturn(proyectoMock);
        /*
        MOCK CLIENTE
         */
        CltClientes cliente = new CltClientes();
        cliente.setIdCliente(1);
        cliente.setNombre("FUTURE SPACE");
        cliente.setCif("A81508723");
        //when(proyectoRepository.getProyecto0().getCliente().getNombre()).thenReturn("FUTURE SPACE");
        /*
         ************************************************************************
         *****************CONTENIDO DE LA FUNCION SERIALIZAR VACACIONES**********
         ************************************************************************

         */

        JSONObject objetoPeticiones = new JSONObject();
        Map<EmEmpleados, List<VcSolicitudesVacaciones>> mapaEmpleadoPeticiones = new LinkedHashMap<>();
        //esta parte lo que hace es meter en un mapa de mapas la informacion, para ordenarla por proyecto y empleado
        LocalDate fInicioLocalD = fechaInicio.toLocalDate();
        LocalDate fFinLocalD = fechaFin.toLocalDate();
        /* devolveremos la ingo del protecto 0 (id, descripcion y cliente) */
        PrProyectos proyecto0 = proyectoRepository.getProyecto0();


        for (VcSolicitudesVacaciones peti : listaEmSolicitudesVacaciones) {
            EmEmpleados idEmpleadoAux = peti.getEmpleado();
            if (mapaEmpleadoPeticiones.containsKey(idEmpleadoAux)) {
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            } else {
                mapaEmpleadoPeticiones.put(idEmpleadoAux, new ArrayList<VcSolicitudesVacaciones>());
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            }
        }
        try {
            // en el objeto devolvere la info preparada para imprimir: proyecto, empleados y pet. vacaciones por cada empleado
            JSONObject objetoJson = new JSONObject();
            JSONObject objetoProyecto = new JSONObject();
            objetoProyecto.put("id", proyecto0.getIdProyecto());
            objetoProyecto.put(DESCRIPCION, proyecto0.getNombre());
            objetoProyecto.put(CLIENTE,"FUTURE SPACE");

            JSONArray arrayEmpleados = new JSONArray();

            for (Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado : mapaEmpleadoPeticiones.entrySet()) {
                JSONObject objetoEmpleado = new JSONObject();

                objetoEmpleado.put("id", empleado.getKey().getIdCiaEmpleado());
                objetoEmpleado.put(NOMBRE, empleado.getKey().getNombre());
                objetoEmpleado.put(APELLIDO1, empleado.getKey().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2, empleado.getKey().getSegundoApellido());


                objetoEmpleado.put(NOMBREM, "NOMBRE MANAGER");
                objetoEmpleado.put(APELLIDO1M,"APELLIDO MANAGER");
                objetoEmpleado.put(APELLIDO2M, "SEGUNDO APELLIDO MANGER");

                /* lista con los dias que se han pedido */
                float sumaTotal = 0;
                ArrayList<JSONArray> arrays = obtieneArrays(fInicioLocalD, fFinLocalD, empleado);

                JSONArray arrayHoras = arrays.get(0);
                JSONArray arrayEstados = arrays.get(1);

                for (int i = 0; i < arrayHoras.length(); i++) {
                    if (arrayHoras.getInt(i) != 0) {
                        sumaTotal++;
                        arrayHoras.put(i, 1);
                    }
                }

                arrayHoras.put(sumaTotal);
                insertarPrimeroEnArray(arrayHoras, sumaTotal);
                insertarPrimeroEnArrayString(arrayEstados, "");
                objetoEmpleado.put("peticionesVacaciones", arrayHoras);
                objetoEmpleado.put("estadoPeticiones", arrayEstados);
                arrayEmpleados.put(objetoEmpleado);
            }
            objetoProyecto.put(EMPLEADOS, arrayEmpleados);
            objetoJson.put("0", objetoProyecto);
            objetoPeticiones.put(PROYECTOS, objetoJson);

        } catch (JSONException jsone) {
            Logger log = FsLogManager.getLogger(VacacionesServiceImpl.class);
            log.error(ERRORJSON, jsone);
        }

    }
    private ArrayList<JSONArray> obtieneArrays(LocalDate fInicioLocalD, LocalDate fFinLocalD, Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado) throws JSONException {
        JSONArray arrayHoras = new JSONArray();
        JSONArray arrayEstados = new JSONArray();
        List<Long> idsRechazadoOCancelado = new ArrayList<>();
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones());//13L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones());//14L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones());//15L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());//17L

        //Procedencia es la sede que se desea consultar 1 para Madrid 0 para Cuenca
        Integer procedencia = 1;
        EmEmpleados e = empleado.getKey();

        procedencia=1;


        int cont=0;
        for (LocalDate dia = fInicioLocalD; dia.isBefore(fFinLocalD.plusDays(1)); dia = dia.plusDays(1)) {
            //cada dia de la petición
            arrayHoras.put(0);
            arrayEstados.put("");
            for (VcSolicitudesVacaciones p : empleado.getValue()) {
                /* itero sobre las fechas de la peticion, ya que solo tiene f inicio y fin, y no del dia en si */
                for (LocalDate diaVacac = p.getFechaInicio().toLocalDate(); diaVacac.isBefore(p.getFechaFin().toLocalDate().plusDays(1)); diaVacac = diaVacac.plusDays(1)) {
                    /* si es el mismo dia lo introduzco en el array */
                    if (diaVacac.equals(dia)) {
                        if(arrayEstados.get(cont) !=""){
                            if (!idsRechazadoOCancelado.contains(p.getEstadoVacaciones().getIdEstadoVacaciones())){
                               // if(calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia) == null){
                                    procedencia = 1;
                               // }
                               // arrayHoras.put(cont, calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia).doubleValue());//8 horas a mano, ver si puedo comparar con IH
                                //arrayHoras.put(cont, 8); //8 horas a mano, ver si puedo comparar con IH
                                arrayHoras.put(cont, 8);
                                arrayEstados.put(cont, p.getEstadoVacaciones().getEstado());
                            }
                        } else{
                           // if(calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia) == null){
                                procedencia = 1;
                            //}
                            arrayHoras.put(cont, 8); //8 horas a mano, ver si puedo comparar con IH

                            arrayEstados.put(cont, p.getEstadoVacaciones().getEstado());
                        }
                        break;
                    }
                }
            }
            cont++;
        }

        ArrayList<JSONArray> arrays = new ArrayList<>();
        arrays.add(arrayHoras);
        arrays.add(arrayEstados);
        return arrays;
    }

    public void insertarPrimeroEnArray(JSONArray array, float suma) {
        Logger log = FsLogManager.getLogger(VacacionesServiceImpl.class);
        try {
            int pos = 0;
            // este bucle es para mover todos los objetos una posicion
            for (int i = array.length(); i > pos; i--) {
                array.put(i, array.get(i - 1));
            }
            array.put(pos, suma);
        } catch (JSONException e) {
            log.error("ERROR", e);
        }
    }

    public void insertarPrimeroEnArrayString(JSONArray array, String primero) {
        Logger log = FsLogManager.getLogger(VacacionesServiceImpl.class);
        try {

            int pos = 0;
            // este bucle es para mover todos los objetos una posicion
            for (int i = array.length(); i > pos; i--) {
                array.put(i, array.get(i - 1));
            }
            array.put(pos, primero);
        } catch (JSONException e) {
            log.error("ERROR", e);
        }
    }
    @Test
    public void testGetValidateByPL() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        ResponseEntity<List<VcSolicitudesVacaciones>> listResponseEntity = vc.getValidateByPL();

    }

    @Test
    public void testGetValidateByManager() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        ResponseEntity<List<VcSolicitudesVacaciones>> listResponseEntity = vc.getValidateByManager();

    }

    @Test
    public void testGetValidateByRRHH() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        ResponseEntity<Map<Integer, List<VcSolicitudesVacaciones>>> listResponseEntity = vc.getValidateByRRHH();

    }

    @Test
    public void testSetHollidaysValidated() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        Integer idSolicitudesVacaciones = 3254;
        Integer idProyecto = null;
        ResponseEntity<Boolean> listResponseEntity = vc.setHollidaysValidated(idSolicitudesVacaciones, idProyecto);

    }

    @Test
    public void testSetHollidaysRejected() throws ParseException, IntranetException {

        VacacionesController vc = new VacacionesController();
        Integer idSolicitudesVacaciones = 3254;
        String motivo = "prueba rechazo";
        ResponseEntity<Boolean> listResponseEntity = vc.setHollidaysRejected(idSolicitudesVacaciones, motivo);

    }
}