#Mantenimiento Calendario
Pantalla para la gestión del calendario de la empresa en sus distintas oficinas.

##Basic use
Al cargar la pantalla de calendario se mostraran imágenes correspondientes a las oficinas que tiene la empresa, haciendo
click en una de ellas, quedara marcada la imagen con un filtro par indicar que está seleccionada y a su vez mostrara
en la parte inferior el calendario correspondiente a la oficina seleccionada.

Los datos de calendario se cargan por oficina y año llamando al servicio del back para que obtenga los datos de la base de datos.
Cualquier modificación de estos dos valores supondrá una llamada al back para obtener los datos correspondientes si fuera necesario

La vista de calendario se compone de varios componentes:
 * **Modales de horas:** registran las horas establecidas para los distintos tipos de jornada. 
   Estos pueden variar según la oficina y el año seleccionado. 
   Si el año de visualización del calendario no es superior al actual, estos campos aparecen deshabilitados
 * **Modal de dias vacaciones futuro:** Establece los dias de vacaciones que se cargaran a principio del año seleccionado. 
   Este varía según la oficina y el año seleccionado.
   Si el año de visualización del calendario no es superior al actual, este campo aparece deshabilitado.
 * **Selector de tipos de dia:** Este selector nos indica el tipo de dia que se desea registrar, 
   debe estar seleccionado algún tipo de dia antes de marcarlo en el calendario.
   No se puede cambiar de tipo de dia si se tiene algún dia del calendario seleccionado
 * **Calendario:** Calendario interactivo en el que podemos seleccionar los dias que queremos guardar/eliminar. 
   Solo podrán seleccionarse los dias posteriores a la fecha actual, los dias que no estén seleccionados o los que no sean fines de semana. 
   La selección puede realizarse por rango (click en un dia y arrastrar el puntero manteniendo la pulsación hasta otro dia) o 
   por selección dia (click en el dia a guardar). Si el tipo de dia seleccionado es "Fecha de caducidad" el comportamiento
   de la selección de dias estará fijo en selección de único dia.
 * **Botón Guardar Superior:** Aparece solo si hay modificaciones en alguno de los modales (horas jornada o dias de vacaciones)
   Guarda el estado actual de los modales si estos cumplen con las validaciones.
 * **Botón Guardar Inferior:** Aparece solo si hay algún dia seleccionado en el calendario.
   Guarda los dias del calendario seleccionados.
 * **Botones Cancelar Superior:** Aparece solo si hay modificaciones en alguno de los modales (horas jornada o dias de vacaciones)
   Devuelve el contenido de los modales a su estado previo a la modificación.
 * **Botones Cancelar Inferior:** Aparece solo si hay algún dia seleccionado en el calendario.
   Devuelve el calendario a su estado previo a la modificación.   
 * **Botón Eliminar:** Aparece solo si se ha seleccionado algún dia de calendario y además el tipo de dia seleccionado no es "Caducidad". 
   Elimina el evento seleccionado a las fechas seleccionadas. Primero muestra un mensaje de confirmación 
   en pantalla indicando el evento que se va a eliminar de los dias seleccionados. Una vez se pulse el botón Aceptar 
   de ese diálogo, se realizará una petición al servicio para eliminar el tipo de dia indicado de los dias seleccionados 
   (siempre y cuando las fechas seleccionadas contengan el tipo de dia que se desee quitar)
   
Hay varios objetos que son propios de calendario y que se utilizan en el desarrollo
 * **Objeto tipo oficina:** Este objeto representa una oficina de la empresa y se define de la siguiente forma 
   {id:Integer, nombre:String}
 * **Objeto tipo tipoDia:** Este objeto representa un tipo de dia de calendario y se define de la siguiente forma 
   {id:Integer, idNombre:String, nombre:String, color:String}
 * **Objeto tipo calendario:** Este objeto representa un objeto calendario, que son los que se manejan en el back y se define de la siguiente forma 
   {idCalendario:Integer, fechaCalendario:date, tipoJornada:Objeto(tipoJornada), tipoDia:Objeto(tipoDia)}

El resto de objetos manejados son propios del componente externo v-year-calendar, para más información consulte la página oficial
de la API https://year-calendar.github.io/

##Attributes
| Attribute | Description | Type | Accepted Values | Default |
| -------- | ----------- | ---- | --------------- | ------- |
| calendarKey | Clave utilizada en el componente v-year-calendar para forzar su renderizado cuando sea necesario | Integer | Integer | 0 |
| selectedOffice | Registra un objeto de tipo _oficina_ correspondiente a la oficina seleccionada | Object | {id: Integer, nombre: String} | null |
| selectedTypeOfDay | Registra un objeto de tipo _tipoDia_ correspondiente al tipo de dia seleccionado | Object | {id:Integer, idNombre:String, nombre:String, color:String} | null |
| selectedYear | Año que se esta mostrando en el calendario | Integer | [2018-9999] | Año actual |
| selectedCalendarItemList | Guarda objetos de tipo calendario correspondientes a las fechas seleccionadas para su posterior Guardado/Eliminación | Array | [Objetos tipo calendario] | [] |
| fetchedCalendarItemsList | Guarda objetos de tipo calendario correspondientes a los que hay guardados en BD | Array | [Objetos tipo calendario] | [] |
| isCalendarLoaded | Flag que indica si se puede mostrar el calendario, utilizado para mostrar el calendario cuando estén cargados los datos | Boolean | True, False | False |
| horasJornadaNormal | Registro que guarda el valor original y actual del modal "Horas Jornada Normal" | Integer | [0-24] | null |
| horasJornadaReducida | Registro que guarda el valor original y actual del modal "Horas Jornada Reducida" | Integer | [0-24] | null |
| horasJornadaIntensiva | Registro que guarda el valor original y actual del modal "Horas Jornada Intensiva" | Integer | [0-24] | null |
| diasVacacionesFuturos | Registro que guarda el valor original y actual del modal "Dias Vacaciones Futuro" | Integer | [0-100] | null |
| offices | Objeto que guarda los distintos objetos de tipo oficina que hay disponibles, no se puede modificar desde la vista  | Object | {office1:{nombre:String,id:Integer},office2:{...},...} | offices: {madrid:{nombre:'Madrid',id: '1'},cuenca:{nombre:'Cuenca',id: '2'}} |
| rules | Contiene los distintos tipos de validaciones para los modales | Object |   | validations |
| typesOfDay | Objeto que contiene los distintos objetos de tipo tipoDia que hay disponibles, no se puede modificar desde la vista | Object | {type1:{id:Integer,nombre:String,color:String},type2:{...},...} | typesOfDay:{diaFuture: {id: 0,nombre: "Dia Future",color: "#5DADE2"},diaFestivo:{id: 1,nombre: "Dia Festivo",color: "#D98880"},fechaCaducidad:{id: 2,nombre: "Fecha Caducidad",color: "#546E7A"},jornadaIntensiva:{id: 3,nombre: "Jornada Intensiva",color: "#2ECC71"},jornadaReducida:{id: 4,nombre: "Jornada Reducida",color: "#F4D03F"}} |

##Methods
| Method Name | Description | Parameters |
| ----------- | ----------- | ---------- |
| loadCalendar | Carga la vista del modulo de calendario al completo, llamando a todos los métodos para obtener los datos del servicio correspondientes a la oficina y el año de entrada | Object oficina; Integer año |
| fetchCalendar | Hace llamada al servicio para obtener los objetos de tipo calendario correspondientes a la oficina y el año de entrada | Integer idOficina; Integer año |
| fetchWorkdayHours | Hace llamada al servicio para obtener los objetos de tipo jornada correspondientes a la oficina y el año de entrada | Integer idOficina; Integer año |
| fetchVacationData | Hace llamada al servicio para obtener los objetos de tipo datos vacaciones correspondientes a la oficina y el año de entrada | Integer idOficina; Integer año |
| changeOffice | Se ejecuta al cambiar la oficina. Recarga toda la vista del calendario correspondiente a la nueva oficina llamando al método _loadCalendar_ | Object oficinaNueva |
| changeTypeOfDay | Se ejecuta al cambiar el tipo de dia. Valida que no haya dias seleccionados en el calendario sin guardar antes cambiar el tipo de dia | Object tipoDiaNuevo |
| changeCalendarYear | Se ejecuta al cambiar el año del calendario y llama al método para obtener los datos de calendario del año seleccionado | Object evento v-year-calendar |
| selectDays | Se ejecuta cada vez que se realiza una selección del calendario (rango o simple). Valida que este seleccionado el tipo de dia y guarda un objeto de tipo calendario con las fechas seleccionadas | Object evento v-year-calendar |
| validateDeleteCalendar | Se ejecuta cada vez que se pulsa al botón de Eliminar inferior. Muestra un dialogo de confirmación para la eliminación de eventos, si acepta llama al método _deleteCalendar_  |  |
| validateSaveCalendar | Se ejecuta cada vez que se pulsa al botón de Guardar inferior. Valida que los modales de horas de jornada no estén vacíos y que haya un tipo de dia seleccionado. Dependiendo de esa selección se llamara al método de _saveVacationData_ o _saveCalendar_  |  |
| validateSaveForm| Se ejecuta cada vez que se pulsa al botón de Guardar superior. Valida los modales de horas de jornada y dias de vacaciones. Dependiendo de los modales modificados se ejecutara uno de estos métodos:  _saveWorkdayHoursAndVacationData_, _saveVacationData_, _saveWorkdayHours_ |  |
| cancelForm | Se ejecuta cada vez que se pulsa al botón de Cancelar superior. Restablece los modales a su valor por defecto |  |
| cancelCalendar | Se ejecuta cada vez que se pulsa al botón de Cancelar inferior. Restablece el calendario a su valor por defecto |  |
| saveWorkdayHoursAndVacationData | Realiza llamada Axios al servicio para guardar horas de jornada y dias de vacaciones en un DTO | Array de Objects de tipoJornada, Object datosVacaciones |
| saveWorkdayHours | Realiza llamada Axios al servicio para guardar horas de jornada | Array de Objects de tipoJornada |
| saveVacationData | Realiza llamada Axios al servicio para guardar datosVacaciones | Object datosVacaciones |
| saveCalendar | Realiza llamada Axios al servicio para guardar eventos de calendario | Array de Object calendario |
| deleteCalendar | Realiza llamada Axios al servicio para eliminar eventos de calendario | Array de Object calendario |
| isWorkdayHoursModified | Devuelve TRUE o FALSE indicando si hay modificaciones en los modales de horas de jornada | |
| isVacationDaysModified | Devuelve TRUE o FALSE indicando si hay modificaciones en el modal de dias de vacaciones | |
| customDayRenderer | Función utilizada por el componente v-year-calendar para renderizar los dias del calendario de una forma específica, se ejecuta para todos los dias visibles del calendario cada vez que se recarga el DOM | Object element correspondiente a una celda de dia de calendario; Date (valor de la fecha contenida en el objeto element) |

## Computed
| Computed Name | Description | Parameters |
| ------------- | ----------- | ---------- |
|pageTitle| Método que carga el titulo de la pagina |||