package es.futurespace.intranet.service.mantenimiento.alarma;

import com.google.gson.Gson;
import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.AlarmasRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.ValoresService;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.AlarmaConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.EmpleadoConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ValoresEnum;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

import static java.lang.Math.abs;
import static java.lang.Thread.sleep;

@Service

public class AlarmaPeriodicaManager {

    @Autowired
    private ValoresService valoresService;

    @Autowired
    private EmpleadosService empleadoService;

    private final EmailService emailService;

    @Autowired
    private CalendarioService calendarioService;

    @Autowired
    private AlarmasRepository alarmasRepository;

    @PersistenceContext
    @Autowired
    private EntityManager entityManager;

    private static final Logger log = LogManager.getLogger(AlarmaPeriodicaManager.class);

    public AlarmaPeriodicaManager(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Método que cada vez que se crea una instancia de esta clase rearranca todos los hilos
     */
    @PostConstruct
    public void init(){

        List<AlAlarmas> alarmasListEncendidas = alarmasRepository.findByEstado(true);
        if (alarmasListEncendidas != null && !alarmasListEncendidas.isEmpty()) {
            log.info("Iniciando hilos: {}", alarmasListEncendidas.size());
            for (AlAlarmas alarma : alarmasListEncendidas){
                arrancarHiloAlarma(alarma);
                log.info("Iniciando hilo de alarma {} - {} con asunto: {}",
                        alarma.getIdAlarma(), alarma.getNombre(), alarma.getAsunto());
            }
        }
    }

    /**
     * Metodo que ajusta cuanto tiempo estará dormido en función de si hemos cambiado de hora
     * por paso de estaciones cuando se despierte
     *
     * @param tiempoDormido El tiempo que estará dormido que hay que ajustar
     * @param alarma        La alarma que gestionara este Thread
     */
    private void await(long tiempoDormido, AlAlarmas alarma) {
        final long horaEnMili = 3600000;
        Calendar hoy = Calendar.getInstance();// We obtain todays Calendar
        long proximoEnvio = Calendar.getInstance()
                .getTimeInMillis() + tiempoDormido; // When will the thread wake up

        int tzInicio = hoy.getTimeZone()
                .getOffset(alarma.getFechaInicio().getTime());// GMT of the day the thread have in its cofiguration
        int tzHoy = hoy.getTimeZone().getOffset(hoy.getTimeInMillis()); // GMT of the day the thread was created
        int tzProximoEnvio = hoy.getTimeZone()
                .getOffset(proximoEnvio); // GMT of the day the thread will wake up
        // Update the day when it was configured
        if (tzHoy > tzInicio)
            tiempoDormido -= horaEnMili; // One hour less, from winter to summer
        if (tzHoy < tzInicio)
            tiempoDormido += horaEnMili; // One hour more from summer to winter
        // Update the hour when it will wake up
        if (tzProximoEnvio > tzHoy)
            tiempoDormido += horaEnMili; // From winter to summer
        if (tzProximoEnvio < tzHoy)
            tiempoDormido -= horaEnMili; // From summer to winter

        // Finally we set the miliseconds the thread will wait until woken up
        proximoEnvio = Calendar.getInstance()
                .getTimeInMillis() + tiempoDormido;
        Calendar aux = Calendar.getInstance(); // Calendar used to give information to the log

        aux.setTimeInMillis(proximoEnvio);

        log.info(LogConstants.LOG_ALARMA_ENVIO,
                alarma.getAsunto(), Boolean.TRUE.equals(alarma.getEstado()) ? AlarmaConstants.CONFIRMACION : AlarmaConstants.NEGACION, aux.get(Calendar.DAY_OF_MONTH), aux.get(Calendar.MONTH) + 1,
                aux.get(Calendar.YEAR), aux.get(Calendar.HOUR), aux.get(Calendar.MINUTE));
        log.info(LogConstants.LOG_ALARMA_ESTADO, alarma.getAsunto(), alarma.getNombre(), alarma.getEstado());

        // Finally we put the thread to sleep
        try {
            sleep(tiempoDormido); // Good Night :)

        } catch (InterruptedException e) {
            log.error(LogConstants.LOG_ERROR_INTERRUMP, e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Metodo que crea un hilo para una alarma, y lo mantiene en un ciclo de espera y activación hasta que la
     * alarma se apague o se de de baja
     *
     * @param alarma La alarma que manejará este hilo
     */
    public void arrancarHiloAlarma(AlAlarmas alarma) {
        // We convert the alarma's init date to Calendar
        Calendar fechaInicio = Calendar.getInstance();
        fechaInicio.setTime(alarma.getFechaInicio());
        long diff = //Time until the activation
                new Date(System.currentTimeMillis()).getTime() - fechaInicio.getTimeInMillis();
        long periodoEnMilis = daysToMilliseconds(alarma.getPeriodicidad());

        new Thread(alarma.getIdAlarma().toString()) {

            /**
             * Verificacion de periodoEnMilis si es igual a cero antes de realizar cualquier operacion que involucre periodoEnMilis,
             * Si es cero, registramos un error y asignamos un valor de respaldo a tiempoDormido usando abs(diff).
             */
            @Override
            public void run() {
                long tiempoDormido;
                if (periodoEnMilis == 0) {
                    tiempoDormido = abs(diff); // Usamos un valor de respaldo en caso de que periodoEnMilis sea cero
                } else {
                    // Solo realizamos la operación (diff % periodoEnMilis) si periodoEnMilis no es cero, lo cual evita la división por cero.
                    tiempoDormido = (diff > 0) ? periodoEnMilis - (diff % periodoEnMilis) : abs(diff);
                }

                log.debug(LogConstants.LOG_ALARMA_ACTIVE, Constants.USER_LOGGED, alarma.getNombre());

                /******************************************************************************************************
                 * Modificación: se ha modificado el bucle "while" con un "if-else" debido a que se producian envios  *
                 * masivos de emails mientras la alarma en cuestión estuviera activa, ahora envía todos los emails    *
                 * una vez a cada usuario, y como el hilo pasa a modo sleep, ya no se envian más remesas de correos.  *
                 ******************************************************************************************************/

                //while (alarma.getFechaBaja() == null) {
                if(alarma.getEstado() == true){
                    await(tiempoDormido, alarma); // We put to sleep the thread
                    arrancarHiloAlarmaDetalle(alarma, periodoEnMilis);
                    log.info("Tiempo dormido: {}", tiempoDormido);
                }// End of the outer while, we repeat until alarm is discharged or terminated
                else {
                    await(tiempoDormido, alarma);
                }
            }
        }.start();
    }

    private void arrancarHiloAlarmaDetalle(AlAlarmas alarma, long periodoEnMilis) {
        if/*while*/(Boolean.TRUE.equals(alarma.getEstado())) { // ---> Aquí también se modifica "while" por "if" por lo explicado anteriormente.
            String consultaStr = alarma.getConsulta();
            log.info(LogConstants.LOG_EJEC_QUERY,alarma.getNombre(),consultaStr);

            Query query = entityManager.createNativeQuery(consultaStr); //Execution of the query
            List<Object[]> resultList = convertToObjectArray(query.getResultList()); //Retrieving the results and converting them to List<Object[]>

            /*****************************************************************************************************************
             * NOTA: cuando se de el caso de que al realizar la Query asociada a la alarma, esta no devuelva resultados,     *
             * saltará un "IndexOutOfBoundException". Esto no afecta al funcionamiento de la aplicación, ya que simplemente  *
             * está mostrando que no hay empleados en la BBDD que cumplan los parámetros de búsqueda, y por tanto no         *
             * se puede enviar ningún email porque la lista está vacía. No supone problema alguno, solo es un mensaje        *
             * meramente informativo.                                                                                        *
             *****************************************************************************************************************/

            log.info(LogConstants.LOG_INFO_RES_QUERY,alarma.getNombre(), new Gson().toJson(resultList));
            log.info(LogConstants.LOG_INFO_MAIL,alarma.getIdAlarma());
            for (Object[] result : resultList)
                log.info(result[alarma.getColumnasEmail()]); // Loggin the information
            try {
                enviarMails(alarma, resultList);
            } catch (IntranetException intranetException) {
                log.error(LogConstants.LOG_INFO_INT_EXCEPCION,Constants.USER_LOGGED ,intranetException);
            } catch (Exception exception) {
                log.error(LogConstants.LOG_INFO_EXCEPCION,Constants.USER_LOGGED,exception);
            } finally {
                await(periodoEnMilis, alarma); // We put the thread again to sleep
            }
        }// End of the while, we repeat process until alarm is off or terminated
    }

    /**
     * Metodo que dependiendo de que alarma sea, llama al metodo de la alarma correspondiente
     *
     * @param alarma     La alarma a tratar
     * @param resultList La lista de rows que ha devuelto la consulta de la alarma
     * @throws IntranetException En caso de algunas de la alarmas no puedan recoger datos la BBDD
     */
    private void enviarMails(AlAlarmas alarma, List<Object[]> resultList) throws IntranetException, MessagingException {

        // Begin the clasifying of the diferent alarms
        switch (alarma.getIdAlarma()) {
            case 12: // Alarma Finalizacion de Proyecto
                sendFinalizacionProyecto(resultList, alarma);
                break;
            case 812: // Alarma El proyecto no contiene oferta y/o pedido
                sendNoContieneOfertaPedido(alarma, resultList);
                break;
            case 5: // Alarma 1º Aviso Validaciones - JP/Val
                sendAviso1ValidacionesJpVal(alarma, resultList);
                break;
            case 17: //Alarma Ultimo Aviso Validaciones JP/Val
                enviarAvisoUltimaValidacionJp(alarma, resultList);
                break;
            case 6: //Alarma 1º Aviso Validaciones Manager
                sendAviso1ValidacionesManager(alarma, resultList);
                break;
            case 18: //Alarma Ultimo Aviso Validaciones manager
                sendAvisoUltimoValidacionesManager(alarma, resultList);
                break;
            case 740: // Alarma Propuesta con oferta +30 d
                sendPropuesta30or60d(alarma, resultList, true);
                break;
            case /*796*/24: // Alarma Propuesta con oferta +60 d

                /*****************************************************************************
                 * INCIDENCIA 916 CORREO NO COINCIDE ASUNTO CON PLANTILLA RESUELTA:          *
                 * En la clase MainTemplateLoader, concretamente en la línea 51, se          *
                 * detectó dónde estaba el problema, ya que en el "inputStream" se estaba    *
                 * cogiendo la plantilla correcta  "ALARMA_PROYECTO_SUBJECT.txt" de la       *
                 * carpeta "mailtemplates" de "resources", pero el asunto era incorrecto     *
                 * (sin embargo el de la BBDD es correcto, pero escoge el de esta plantilla) *
                 * ***************************************************************************/

                sendPropuesta30or60d(alarma, resultList, false);
                break;
            case 350: //Alarma Notificacion Recordatorio rellenar avance
                sendNotificacionRellenarGradoAvance(alarma, resultList);
                break;
            case 26:
                sendAvisoProyectoSinOfertaNiPedido(alarma,resultList);
                break;
            default: // Alarmas de rellenar IA y las de por defecto
                enviarAlarmaPorDefecto(alarma, resultList);
        }

    }

    /**
     * Metodo que se encarga de la alarma de finalizacion de un proyecto
     *
     * @param resultList La lista de filas que ha devuelto la consulta de la alarma
     * @param alarma     La propia alarma para coger los datos necesarios para su tratamiento
     * @throws IntranetException En caso de que no encuentre un valor
     */
    private void sendFinalizacionProyecto(List<Object[]> resultList, AlAlarmas alarma) throws IntranetException, MessagingException {
        Integer columnaMail = alarma.getColumnasEmail();
        String mensaje = alarma.getPlantilla();
        log.info(AlarmaConstants.SENDING_EMAILS, LogConstants.LOG_ALARMA_FINAL);
        for (Object[] row : resultList) {
            if (row[columnaMail] != null) {
                CtValores valor = valoresService.findValoresByClaveAndTipo(ValoresEnum.DIAS_AVISO_ANTES_FIN_PROYECTO.getClave(), ValoresEnum.DIAS_AVISO_ANTES_FIN_PROYECTO.getTipo());
                String dias = String.valueOf(valor.getValor());
                //TODO: Vigilar que al cambiar las consultas, tambien salgan en este orden
                String nombreEmpleado = row[2] + " " + row[3] + " " + row[4];
                String nombreProyecto = row[6] + "-" + row[5];
                mensaje = mensaje.replace(EmpleadoConstants.EMPLEADO, nombreEmpleado);
                mensaje = mensaje.replace(AlarmaConstants.PROYECTO, nombreProyecto);
                mensaje = mensaje.replace(AlarmaConstants.DIAS, dias);
                try {
                    emailService.alarmaProyecto(SecurityUtils.getCurrentUserLogin(), Arrays.asList(row[columnaMail].toString()), alarma.getAsunto(), mensaje);
                } catch (MessagingException messagingException) {
                    log.error(AlarmaConstants.ERROR_IN_ALARM, LogConstants.LOG_FINAL_PROJECT);
                    log.error(AlarmaConstants.ERROR_IN_MAIL, row[columnaMail]);
                    throw messagingException;
                } catch (Exception e) {
                    log.error(e);
                    e.printStackTrace();
                }
            } else {
                log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
            }
        } //En of for loop
    }

    /**
     * Esta alarma tiene como funcion avisar a todos los empleados sobre cuales de sus proyectos no tienen
     * oferta o pedido
     *
     * @param alarma     La alarma que maneja esta petición
     * @param resultList El resultado de la query
     */
    private void sendNoContieneOfertaPedido(AlAlarmas alarma, List<Object[]> resultList) throws MessagingException, IntranetException {
        // This map is used to store for every employee in the resultList, every project name that has asociated
        HashMap<String, String> map = new HashMap<>();
        Integer columnaMail = alarma.getColumnasEmail();
        String nombreEmpleado;
        String nombreProyecto;
        String plantillaAEnviar = alarma.getPlantilla();
        //This String is used as an auxiliary variable to modify the template without modifying the original
        // because it is needed new for every email encountered
        String cabecera;
        log.info(AlarmaConstants.SENDING_EMAILS, LogConstants.LOG_ALARMA_VACIA);
        for (Object[] row : resultList) {
            if (row[columnaMail] != null) {
                nombreEmpleado = row[2] + " " + row[3] + " " + row[4];
                nombreProyecto = row[6] + " - " + row[5];
                if (!map.containsKey(row[6])) {// If the email doesnt exist in the map, we create a new entry, and put the project in the template
                    cabecera = plantillaAEnviar.replace(EmpleadoConstants.EMPLEADO, nombreEmpleado);
                } else {// If the email does exist we just put another project in its template
                    cabecera = map.get(row[6].toString());
                }
                cabecera = cabecera.replace(AlarmaConstants.PROYECTOS, Constants.FALLO_PROCEDENCIA5 + nombreProyecto + AlarmaConstants.PROYECTOS);
                map.put(row[6].toString(), cabecera);
                //We go through the entire map, and for each mail
                if (resultList.indexOf(row) == (resultList.size() - 1)) {
                    sendEmailsWithProyectos(map, alarma);
                }
            } else {
                log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
            }
        }// End of loop going through the rows in the resultList
    }


    /**
     * Esta alarma tiene como funcion enviar el primer aviso de validacion al jefe de proyecto
     *
     * @param alarma     La alarma en cuestion
     * @param resultList La query devuelta por la base de datos tras hacer la consulta
     */
    private void sendAviso1ValidacionesJpVal(AlAlarmas alarma, List<Object[]> resultList) {
        // This map is used to store for every employee in the resultList, every project name that has asociated
        HashMap<String, String> map = new HashMap<>();
        Integer columnaMail = alarma.getColumnasEmail();
        String nombreEmpleado;
        String nombreProyecto;
        String sFechaTotal = getLastWeekString();
        String plantillaAEnviar = alarma.getPlantilla();
        //This String is used as an auxiliary variable to modify the template without modifying the original
        // because it is needed new for every email encountered
        String cabecera;
        log.info(AlarmaConstants.SENDING_EMAILS, LogConstants.LOG_ALARMA_AVISO);
        for (Object[] row : resultList) {
            if (row[columnaMail] != null) {
                nombreEmpleado = row[2] + " " + row[3] + " " + row[4];
                nombreProyecto = row[6] + " - " + row[5];
                if (!map.containsKey(row[6])) {
                    cabecera = plantillaAEnviar.replace(EmpleadoConstants.EMPLEADO, nombreEmpleado);
                    cabecera = cabecera.replace(AlarmaConstants.PERIODO, sFechaTotal);
                } else {
                    cabecera = map.get(row[6].toString());
                }
                cabecera = cabecera.replace(AlarmaConstants.PROYECTOS, Constants.FALLO_PROCEDENCIA5 + nombreProyecto + AlarmaConstants.PROYECTOS);
                map.put(row[6].toString(), cabecera);
                if (resultList.indexOf(row) == (resultList.size() - 1)) {
                    sendEmailsWithProyectos(map, alarma);
                }
            } else {
                log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
            }
        }// End of for loop going through the rows of the resultList
    }

    /**
     * Esta alarma tiene como función enviar el último aviso de validacion al jefe de proyecto
     *
     * @param alarma     La alarma
     * @param resultList La query devuelta por la base de datos tras hacer la consulta
     * @throws IntranetException Si no encuentra en valor en el repositorio de valores
     */
    private void enviarAvisoUltimaValidacionJp(AlAlarmas alarma, List<Object[]> resultList)
            throws IntranetException {

        // This map is used to store for every employee in the resultList, every project name that has asociated
        Integer columnaMail = alarma.getColumnasEmail();
        log.info(AlarmaConstants.SENDING_EMAILS, LogConstants.LOG_ALARMA_AVISO2);
        for (Object[] row : resultList) {
            if (row[columnaMail] != null) {
                EmEmpleados empleado = empleadoService.findEmpleadoByIdCia((Integer) row[1]);
                CtValores valor = valoresService.findValoresByClaveAndTipo(ValoresEnum.DIAS_VALIDACION_RT.getClave(),
                        ValoresEnum.DIAS_VALIDACION_RT.getTipo());
                int valorInt = valor.getValor();
                if (daysValidation(empleado, (Date) row[8]) == valorInt) {
                    enviarAvisoUltimaValidacionJpDetalle(row, alarma, resultList);
                } // If he/she got the days validated
            } else {
                log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
            }
        }// End of for loop thogh items in row
    }

    /**
     * Alarma encargada de avisar de que el proyecto próximo a la fecha de expiración no tiene oferta/pedido
     * @param alarma alarma correspondiente
     * @param resultList La query devuelta por la base de datos tras hacer la consulta
     */
    private void sendAvisoProyectoSinOfertaNiPedido(AlAlarmas alarma, List<Object[]> resultList){
        // This map is used to store for every employee in the resultList, every project name that has asociated
        HashMap<String, String> map = new HashMap<>();
        Integer columnaMail = alarma.getColumnasEmail();
        String nombreEmpleado;
        String nombreProyecto;
        String plantillaAEnviar = alarma.getPlantilla();
        //This String is used as an auxiliary variable to modify the template without modifying the original
        // because it is needed new for every email encountered
        String cabecera;
        log.info(LogConstants.LOG_ALARMA_VACIA,alarma.getIdAlarma());

        for (Object[] row : resultList) {
            if (row[columnaMail] != null) {
                //Obtención del nombre del empleado
                nombreEmpleado = row[2] + " " + row[3] + " " + row[4];
                //Obtención del nombre del proyecto
                nombreProyecto = row[6] + " - " + row[5];
                if (!map.containsKey(row[6])) {
                    cabecera = plantillaAEnviar.replace(EmpleadoConstants.EMPLEADO, nombreEmpleado);
                } else {
                    cabecera = map.get(row[6].toString());
                }
                cabecera = cabecera.replace(AlarmaConstants.PROYECTOS, Constants.FALLO_PROCEDENCIA5 + nombreProyecto + AlarmaConstants.PROYECTOS);
                map.put(row[6].toString(), cabecera);
                if (resultList.indexOf(row) == (resultList.size() - 1)) {
                    sendEmailsWithProyectos(map, alarma);
                }
            } else {
                log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
            }
        }
    }


    private void enviarAvisoUltimaValidacionJpDetalle(Object[] row, AlAlarmas alarma, List<Object[]> resultList) {

        HashMap<String, String> map = new HashMap<>();
        SimpleDateFormat dateFormater = new SimpleDateFormat(AlarmaConstants.DATE_FORMAT);

        String nombreEmpleado = row[2] + " " + row[3] + " " + row[4];
        log.info(LogConstants.LOG_INFO_RECORDATORIO, Constants.USER_LOGGED,nombreEmpleado);
        LocalDate fechaInicio = LocalDate.parse(row[6].toString());
        String sFechaInicio = dateFormater.format(fechaInicio);
        LocalDate fechaFinal = LocalDate.parse(row[6].toString());
        String sFechaFinal = dateFormater.format(fechaFinal);
        String nombreProyecto = row[4] + " - " + row[5] + " del periodo: " + sFechaInicio
                + " - " + sFechaFinal;
        //Same procedure as the sendAviso1ValidacionJpVal

        String cabecera;
        String mensaje = alarma.getPlantilla();
        if (!map.containsKey(row[6].toString()))
            cabecera = mensaje.replace(EmpleadoConstants.EMPLEADO, nombreEmpleado);
        else
            cabecera = map.get(row[6].toString());
        cabecera = cabecera.replace(AlarmaConstants.PROYECTOS, Constants.FALLO_PROCEDENCIA5 + nombreProyecto + AlarmaConstants.PROYECTOS);
        map.put(row[6].toString(), cabecera);
        if (resultList.indexOf(row) == (resultList.size() - 1)) {
            sendEmailsWithProyectos(map, alarma);
        }
    }

    /**
     * Esta alarma se encarga de enviar el primer aviso de validacion al manager
     *
     * @param alarma     La alarma que se maneja
     * @param resultList La query devuelta por la base de datos tras hacer la consulta
     */
    private void sendAviso1ValidacionesManager(AlAlarmas alarma, List<Object[]> resultList) throws MessagingException {
        String sFechaFinal = getLastWeekString();
        String mensaje = alarma.getPlantilla();
        Integer columnaMail = alarma.getColumnasEmail();
        String nombreEmpleado;
        log.info(AlarmaConstants.SENDING_EMAILS, alarma.getNombre());
        for (Object[] row : resultList) {
            if (row[columnaMail] != null) {
                nombreEmpleado = row[1] + " " + row[2] + " " + row[3];
                mensaje = mensaje.replace(EmpleadoConstants.EMPLEADO, nombreEmpleado);
                mensaje = mensaje.replace(AlarmaConstants.PERIODO, sFechaFinal);
                try {
                    emailService.alarmaProyecto(SecurityUtils.getCurrentUserLogin(), Arrays.asList(row[columnaMail].toString()), alarma.getAsunto(), mensaje);
                } catch (MessagingException messagingException) {
                    log.error(AlarmaConstants.ERROR_IN_ALARM, alarma.getNombre());
                    log.error(AlarmaConstants.ERROR_IN_MAIL, row[columnaMail]);
                } catch (Exception e) {
                    log.error(e);
                    e.printStackTrace();
                }

            } else {
                log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
            }
        } //End of loop through the object in the result list
    }

    /**
     * Este alarma se encarga de enviar el primer aviso de validacion al manager
     *
     * @param alarma     La alarma que se maneja
     * @param resultList La query devuelta por la base de datos tras hacer la consulta
     * @throws IntranetException Si al buscar el valor no lo encuentra
     */
    private void sendAvisoUltimoValidacionesManager(AlAlarmas alarma, List<Object[]> resultList) throws IntranetException, MessagingException {
        String mensaje = alarma.getPlantilla();
        String nombreEmpleado;
        Integer columnaMail = alarma.getColumnasEmail();
        SimpleDateFormat dateFormater = new SimpleDateFormat(AlarmaConstants.DATE_FORMAT);
        EmEmpleados empleado;
        CtValores valor;
        int valorInt;
        log.info(AlarmaConstants.SENDING_EMAILS, alarma.getNombre());
        for (Object[] row : resultList) {
            if (row[columnaMail] != null) {
                empleado = empleadoService.findEmpleadoByIdCia((Integer) row[1]); // The idCia will be in this position
                valor = valoresService.findValoresByClaveAndTipo(ValoresEnum.DIAS_VALIDACION_MANAGER.getClave(),
                        ValoresEnum.DIAS_VALIDACION_MANAGER.getTipo());
                valorInt = valor.getValor();
                if (daysValidation(empleado, (Date) row[6]) == valorInt) {
                    nombreEmpleado = row[2] + " " + row[3] + " " + row[4];
                    log.info(LogConstants.LOG_INFO_RECORDATORIO,Constants.USER_LOGGED, nombreEmpleado);
                    //TODO: Cambiar los indices de las fechas cuando cambie las consultas
                    LocalDate fechaInicio = LocalDate.parse(row[5].toString());
                    String sFechaInicio = dateFormater.format(fechaInicio);
                    LocalDate fechaFinal = LocalDate.parse(row[6].toString());
                    String sFechaFinal = dateFormater.format(fechaFinal);
                    mensaje = mensaje.replace(EmpleadoConstants.EMPLEADO, nombreEmpleado);
                    mensaje = mensaje.replace(AlarmaConstants.PERIODO, sFechaInicio + " al " + sFechaFinal);
                    try {
                        emailService.alarmaProyecto(SecurityUtils.getCurrentUserLogin(), Arrays.asList(row[columnaMail].toString()), alarma.getAsunto(), mensaje);
                    } catch (MessagingException messagingException) {
                        log.error(AlarmaConstants.ERROR_IN_ALARM, alarma.getNombre());
                        log.error(AlarmaConstants.ERROR_IN_MAIL, row[columnaMail]);
                    } catch (Exception e) {
                        log.error(e);
                        e.printStackTrace();
                    }
                }
            } else {
                log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
            }
        }//End of foor loop
    }

    /**
     * Esta alarma se encarga de enviar las alarmas de propuestas
     *
     * @param alarma     La alarma que contiene los datos
     * @param resultList El resultado de la Query
     * @param is30or60   booleano que indica si es +30d o +60d
     * @throws IntranetException En caso de que una de las llamadas a los Service falle
     */
    private void sendPropuesta30or60d(AlAlarmas alarma, List<Object[]> resultList, boolean is30or60) throws IntranetException, MessagingException {
        CtValores valor;
        if (is30or60)
            valor = valoresService.findValoresByClaveAndTipo(ValoresEnum.DIAS_AVISO_CICLO_ESTADO_PROPUESTA_60DIAS.getClave(),
                    ValoresEnum.DIAS_AVISO_CICLO_ESTADO_PROPUESTA_30DIAS.getTipo());
        else
            valor = valoresService.findValoresByClaveAndTipo(ValoresEnum.DIAS_AVISO_CICLO_ESTADO_PROPUESTA_30DIAS.getClave(),
                    ValoresEnum.DIAS_AVISO_CICLO_ESTADO_PROPUESTA_60DIAS.getTipo());
        int valorInt = valor.getValor();
        HashMap<String, String> map = new HashMap<>();
        String mensaje = alarma.getPlantilla();
        String dias = String.valueOf(valorInt);
        String nombreEmpleado;
        String nombreProyecto;
        String cabecera;
        Integer columnaMail = alarma.getColumnasEmail();
        log.info(AlarmaConstants.SENDING_EMAILS, alarma.getNombre());
        for (Object[] row : resultList) {
            if (row[columnaMail] != null) {
                nombreEmpleado = row[2] + " " + row[3] + " " + row[4];
                nombreProyecto = row[6] + " - " + row[5];
                if (!map.containsKey(row[6])) {
                    cabecera = mensaje.replace(EmpleadoConstants.EMPLEADO, nombreEmpleado);
                    cabecera = cabecera.replace(AlarmaConstants.DIAS, dias);
                } else {
                    cabecera = map.get(row[6].toString());
                }
                cabecera = cabecera.replace(AlarmaConstants.PROYECTOS,
                        Constants.FALLO_PROCEDENCIA5 + nombreProyecto + AlarmaConstants.PROYECTOS);
                map.put(row[6].toString(), cabecera);
                sendEmailsWithProyectos(map, alarma);
            } else
                log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
        }// End of for loop through the values query
    }

    /**
     * Esta alarma se encarga de enviar notificacion de rellenar avance
     *
     * @param alarma     La alarma con los datos necesario para operara en ella
     * @param resultList La lista de objetos que devuelve la query
     */
    private void sendNotificacionRellenarGradoAvance(AlAlarmas alarma, List<Object[]> resultList) {
        String mensaje = alarma.getPlantilla();
        Integer columnaMail = alarma.getColumnasEmail();
        String nombreProyecto;
        String nombreEmpleado;
        HashMap<String, String> map = new HashMap<>();
        log.info(AlarmaConstants.SENDING_EMAILS, alarma.getNombre());
        for (Object[] row : resultList) {
            if (row[columnaMail] != null) {
                nombreEmpleado = row[1] + " " + row[2] + " " + row[3];
                nombreProyecto = row[5] + " - " + row[4];
                if (!map.containsKey(row[6])) {
                    mensaje = mensaje.replace(EmpleadoConstants.EMPLEADO, nombreEmpleado);
                } else {
                    mensaje = map.get(row[6]);
                }
                mensaje = mensaje.replace(AlarmaConstants.PROYECTOS, nombreProyecto + AlarmaConstants.PROYECTOS);
                map.put(row[6].toString(), mensaje);
                sendEmailsWithProyectos(map, alarma);
            } else
                log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
        }
    }

    private void enviarAlarmaPorDefecto(AlAlarmas alarma, List<Object[]> resultList) throws MessagingException {
        int count = 0;
        ArrayList<String> emails = new ArrayList<>();
        Integer columnaMail = alarma.getColumnasEmail();
        log.info(AlarmaConstants.SENDING_EMAILS, alarma.getNombre());
        try {
            for (Object[] row : resultList) {
                if (row[columnaMail] != null) {
                    count++;
                    emails.add(row[columnaMail].toString());
                    if (emails.size() == AlarmaConstants.MAX_RECIPIENTS_GMAIL_LIMIT) {
                        emailService.alarmaProyecto(AlarmaConstants.SEND_MASS, emails, alarma.getAsunto(), alarma.getPlantilla());
                        emails = new ArrayList<>(); //Let the garbage collector take care of this memory leak
                        // We dont reset count
                    }
                    if (count == resultList.size() && !emails.isEmpty()) {
                        emailService.alarmaProyecto(AlarmaConstants.SEND_MASS, emails, alarma.getAsunto(), alarma.getPlantilla());
                    }

                    log.info(LogConstants.LOG_INFO_MAIL2,Constants.USER_LOGGED,emails);
                    log.info(LogConstants.LOG_INFO_MAIL_CONTADOR, Constants.USER_LOGGED,count);
                } else
                    log.info(AlarmaConstants.EMPTY_EMAIL_COLUMN, Arrays.toString(row), columnaMail);
            } //End of for loop
        } catch (MessagingException messagingException) {
            log.error(AlarmaConstants.ERROR_IN_ALARM, alarma.getNombre());
        } catch (Exception e) {
            log.error(e);
            e.printStackTrace();
        }
    }


    /**
     * Metodo auxiliar que por cada entrada del mapa, envia el email (key del mapa) con su texto
     * (value del mapa) asociado
     *
     * @param map    El mapa con los diferentes
     * @param alarma La alarma que contiene los datos
     */
    private void sendEmailsWithProyectos(HashMap<String, String> map, AlAlarmas alarma)  {
        String mensajeAEnviar;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            mensajeAEnviar = entry.getValue().replace(AlarmaConstants.PROYECTOS, " ");
            try {
                emailService.alarmaProyecto(Constants.USER_LOGGED, Arrays.asList(entry.getKey()), alarma.getAsunto(), mensajeAEnviar);
            } catch (MessagingException messagingException) {
                log.error(AlarmaConstants.ERROR_IN_ALARM, alarma.getNombre());
                log.error(AlarmaConstants.ERROR_IN_MAIL, entry.getKey());
            } catch (Exception e) {
                log.error(e);
                e.printStackTrace();
            }
        }// End of loop creating the template and sending emails

    }

    /**
     * Metodo que convierte los dias pasados en milisegundos
     *
     * @param days El numero de dias a convertir
     * @return The number of miliseconds in a day
     */
    private static long daysToMilliseconds(long days) {
        return days * 24 * 3600 * 1000;
    }

    /**
     * Este metodo regresa un String con el formato <strong>fechaInicio: dd-MM-yyyy</strong> - <strong>fechaFinal: dd-MM-yyyy</strong>
     * donde <strong>fechaInicio</strong> es el lunes de la semana anterior y <strong>fechaFinal</strong>
     * es el domingo de la semana anterior. Las alarmas que utilizan este metodo se lanza los lunes
     *
     * @return El string con el formato dicho
     */
    private String getLastWeekString() {
        SimpleDateFormat dateFormater = new SimpleDateFormat(AlarmaConstants.DATE_FORMAT);
        Date today = new Date(System.currentTimeMillis());
        Calendar anteriores = Calendar.getInstance();
        anteriores.setTime(today);
        Date fechaInicio;
        Date fechaFin;
        anteriores.add(Calendar.DATE, -1);// One day less to get to the Sunday on the week before
        fechaFin = new Date(System.currentTimeMillis());
        //Now we have the last sunday in a string
        String sFechaFin = dateFormater.format(fechaFin);
        anteriores.add(Calendar.DATE, -6);// Six days less to get to the Monday
        fechaInicio = new Date(anteriores.getTimeInMillis());
        //Now we have the last monday on a string
        String sFechaInicio = dateFormater.format(fechaInicio);
        return sFechaInicio + " al " + sFechaFin;
    }

    /**
     * Metodo que cuenta los dias desde hoy hasta la fecha de fin de imputacion
     *
     * @param empleado           El empleado que miraremos los dias que le quedan
     * @param fechaFinImputacion La fecha en la que termina de imputar?
     * @return El número de días hasta la imputacion
     */
    private int daysValidation(EmEmpleados empleado, Date fechaFinImputacion) throws IntranetException {
        //TODO: Este metodo no esta utilizando Imputaciones Service
        Calendar fechaFinImpCalendar = Calendar.getInstance();
        fechaFinImpCalendar.setTime(fechaFinImputacion);
        int diasSemanaHastaHoy = 0;
        Calendar calendarioAuxiliar = Calendar.getInstance();
        int dayActual = calendarioAuxiliar.get(Calendar.DAY_OF_WEEK);

        //If its saturday or monday we dont send any email, we will return something negative
        if (!(dayActual == Calendar.SATURDAY || dayActual == Calendar.SUNDAY)) {
            Date hoy = new Date(System.currentTimeMillis());
            calendarioAuxiliar.setTime(hoy);
            //This loop will count the days from the date of end of imputation until todays date
            while (calendarioAuxiliar.after(fechaFinImpCalendar)) {
                calendarioAuxiliar.add(Calendar.DATE, -1);
                hoy = new Date(calendarioAuxiliar.getTimeInMillis());
                if (fechaFinImputacion.before(hoy)) {
                    diasSemanaHastaHoy++;
                }
            }
        }
        LocalDate fInip = Instant.ofEpochMilli(fechaFinImputacion.getTime()).atZone(ZoneId.systemDefault())
                .toLocalDate().minusDays(6); //We substract 6 days from the end of imputations date, to get a full week

        int calendario = calendarioService.getFutureDaysBetweenDates(java.sql.Date.valueOf(fInip),
                new java.sql.Date(fechaFinImputacion.getTime()),
                empleado.getIdOficina()).size();
        int diasActividadesGracia = 0; // Devolvera 0 hasta que Imputaciones Hora este refactorizado
        return diasSemanaHastaHoy - calendario - diasActividadesGracia;
    }

    /**
     * Metodo que recibira una lista de objetos, y los convertira a una lista de arrays de objetos
     *
     * @param resultList La lista sin sentido que devuelve jpa
     * @return Una lista generica para todas las alarmas, compuestas de Array de objetos
     */
    private List<Object[]> convertToObjectArray(List resultList) {
        if (resultList.get(0) instanceof Object[])
            return resultList;
        List<Object[]> result = new ArrayList<>();
        Object[] objArray;
        for (Object object : resultList) {
            objArray = new Object[1]; // Let the garbage collector handle this
            objArray[0] = object;
            result.add(objArray);
        }
        return result;
    }


}