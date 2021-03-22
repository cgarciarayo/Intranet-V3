# Vacaciones: Solicitudes
Pantalla de solicitud y cancelacion de dias de vacaciones del usuario

## Basic use
La pantalla principal de solicitud de vacaciones contiene una lista que muestra
todas las solicitudes realizadas por el usuario. Estas solicitudes pueden filtrarse por fecha
Los datos de la solicitud que se muestran en esa tabla son:
 - Fechas de inicio/fin de los dias solicitados
 - Descripcion breve del motivo del estado actual de la solicitud
 - Estado de la solicitud. Cada estado contiene un tooltip detallando su significado
 - Boton de dar de baja la solicitud de vacaciones

A un lado de la pantalla se muestran diversos contadores, cada uno representa
los dias que puede gastar el usuario para solicitar vacaciones. El funcionamiento
de los contadores es el siguiente
 - Contador de dias consumidos: Muestra los dias de vacaciones consumidos este año con
    respecto a los dias de vacaciones totales que tiene el usuario disponible para gastar
   este año. Los dias totales son la suma de todos los dias disponibles del empleado (dias del año anterior, año en curso, comprados, compensacion)
 - Contador de dias pendientes año anterior: Muestra los dias pendientes que no se gastaron
    el año anterior, estos dias pueden o no caducar con respecto a la fecha de caducidad establecida en el calendario
 - Contador de dias pendientes año actual: Muestra los dias pendientes por gastar del año actual.

Estos contadores son comunes a las dos vistas del modulo de solicitud de vacaciones

Al pulsar en el boton de "+Solicitar" nos llevara a la vista de seleccion de dias de vacaciones.
Aqui aparecera un calendario que nos permitira seleccionar los dias que queremos pedir de vacaciones
Los dias del calendario estan marcados por un codigo de colores para diferenciar los distintos tipos de dias.
Solo se pueden seleccionar aquellos dias elegibles de ser dias de vacaciones (dias de jornada), el resto de dias estaran
bloqueados o se mostrara un error si se seleccionan. 
Al seleccionar un dia se actualizan los contadores de dias de forma dinamica, la actualizacion de los contadores depende
del dia seleccionado, la fecha actual, la fecha de caducidad y el estado de los contadores en el momento de la seleccino

La vista de seleccion de dias de vacaciones consta de 2 botones:
 - Canelar: restablece las variables y contadores a su estado original, volvemos a la vista principal de las solicitudes
 - Guardar: genera una peticion por cada rango de fechas consecutivo, y envia todas las solicitudes al back. Si cualquier cosa
            falla durante la validacion de las peticiones. Se anulan todas y no se modifica nada en la base de datos, enviando
            un mensaje informativo al usuario con la causa del error y retornandole a la vista principal


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| showCalendar | Atributo que indica si se debe mostrar la vista del calendario selector de dias | Boolean | True/False | False |
| loadingData | Atributo que indica si se debe mostrar aros de carga en las diversas zonas de la vista, Esta activo durante la carga de datos | Boolean | True/False | True |
| vacationRequestsList | Lista en la que se almacenan las solicitudes de vacaciones que tiene registradas el usuario | Array | ANY | [] |
| dataSourceCalendar | Lista requerida por el selector de dias del calendario en la que se almacenan los dias a mostrar en el mismo | Array | ANY | [] |
| selectedDays | Lista en la que se almacenan temporalmente los dias seleccionados por el usuario | Array | Date | [] |
| expirationDate | Fecha de caducidad de las vacaciones obtenida del calendario de la oficina del usuario | Date | Date | Null |
| expirationPastDays | Indicador de caducidad de los dias de vacaciones, si es True los dias caducan en la fecha de caducidad, si es False no caducan | Boolean | True/False | True |
| pastVacationDays | Contador de dias de vacaciones disponibles del año anterior | Integer | Value > 0 | -1 |
| presentVacationDays | Contador de dias de vacaciones disponibles del año en curso | Integer | Value > 0 | -1 |
| totalPastVacationDays | Atributo que almacena los dias de vacaciones disponibles del año anterior antes de solicitar vacaciones | Integer | Value > 0 | -1 |
| totalPresentVacationDays | Atributo que almacena los dias de vacaciones disponibles del año en curso antes de solicitar vacaciones | Integer | Value > 0 | -1 |
| totalVacationDays | Atributo que almacena todos los dias de vacaciones disponibles para gastar este año | Integer | Value > 0 | -1 |
| vacationRequestItem | Objeto solictudVacaciones que almacena modela la solicitud de vacaciones trabajada en el back | Object | {Intger, Integer, Integer, Date, Date, Integer, Integer, String} | {idSolicitudVacaciones: -1, idCiaEmpleado: null, idEstadoVacaciones: null, fechaInicio: null, fechaFin: null, diasPasadoConsumidos: null, diasPresenteConsumidos: null, descripcion: null } |
| vacationRequestItem | Objeto auxiliar para restablecer vacationRequestItem a su estado por defecto | Object | | {idSolicitudVacaciones: -1, idCiaEmpleado: null, idEstadoVacaciones: null, fechaInicio: null, fechaFin: null, diasPasadoConsumidos: null, diasPresenteConsumidos: null, descripcion: null } |
| search | Elemento que modela el contenido del buscador de la vista | String | ANY | '' |
| footerProps | Elemento que contiene las propiedades del footer de la tabla | Object | | {} |
| headers | Elemento que modela los datos que se muestran en la tabla | Array | | [] |


## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:|
| clickDay | Se ejecuta cada vez que se selecciona un dia del calendario. Selecciona/Deselecciona y llama al resto de metodos para actualizar las variables | **event**: evento enviado por el componente del calendario al clicar en un dia |
| validateCounterUpdate | Devuelve True si se han actualizado los contadores correctamente; False si no se han actualizado | **date**: fecha seleccionada/deseleccionada; **count**: indica si se quiere sumar or restar los contadores [-1,+1] |
| validateSelectedDay | Devuelve True si el dia es elegible para ser solicitado como vacaciones; False en caso contrario | **events**: lista de los tipos de dias de una fecha especifica del calendario; **date**: fecha especifica selecciondada/deseleccionada por el usuario|
| generateVacationRequests | Genera y devuelve la lista de solicitudes de vacaciones para mandarlas al back; Devuelve undefined si algo falla | **daysRequested**: lista de fechas tipo Date seleccionadas por el usuario; **consumedPastDays**: dias del año anterior consumidos durante la seleccion de fechas; **consumedPresentDays**: dias del año en curso consumidos durante la seleccion de fechas |
| cancelCalendarSelection | Limpia los dias seleccionados por el usuario y retorna a la pantalla principal de solicitud de vacaciones. Se ejecuta al pulsar el boton de "cancelar" en la pantalla de selecciond de dias del calendario  | |
| saveVacationRequests | Realiza llamada Axios al back para guardar las solicitudes de vacaciones generadas | |
| cancelVacationRequest | Realiza llamada Axios al back para cancelar la solicitud seleccionada | |
| getVacationRequests | Realiza llamada Axios al back para obtener la lista de solicitudes de vacaciones que tiene el usuario | |
| getVacationData | Realiza llamada Axios al back para obtener datos adicionales de las vacaciones (contadores, caducidad)  | |
| getVacationCalendar | Realiza llamada Axios al back para obtener los datos del calendario relevantes al usurio | |
| setVacationCalendar | Inicializa dataSourceCalendar con los datos obtenidos del calendario de oficina y las solicitudes del usuario para que se muestren por pantalla | **calendario**: calendario de oficina; **solicitudesVacaciones**: lista de solicitudes de vacaciones del usuario  |
| customDayRenderer | Metodo para mostrar los dias del calendario con un formato especifico. Metodo utilizado por el componente externo del calendario | |
| statusColorRenderer | Metodo para mostrar los estados de las solicitudes de vacaciones con un formato especifico | **status**: objeto de tipo estadoVacaciones |
| deleteItem | Metodo que elimina una entrada de la tabla | **item**: elemento a eliminar |


## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|pageTitle| Metodo que carga el titulo de la pagina de Vacaciones Solicitud|||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|created| Evento que invoca a los servicios de obtencion de solicitudes de vacaciones y datos de vacaciones ||