#Mantenimiento Calendario
Pantalla para la gestión del calendario de la empresa en sus distintas oficinas.

##Basic use
Al cargar la pantalla de calendario se mostraran imágenes correspondientes a las oficinas que tiene la empresa, haciendo
click en una de ellas, quedara marcada la imagen con un filtro par indicar que está seleccionada y a su vez mostrara
en la parte inferior el calendario correspondiente a la oficina seleccionada.

Los datos de calendario se cargan por oficina y año llamando al servicio del back para que obtenga los datos de la base de datos.
Cualquier modificación de estos dos valores supondrá una llamada al back para obtener los datos correspondientes si fuera necesario

La vista de calendario se compone de varios componentes:
 * **Selector de tipos de dia:** Este selector nos indica el tipo de dia que se desea registrar, debe estar seleccionado 
   algún tipo de dia antes de marcarlo en el calendario.
 * **Modales de horas:** registran las horas establecidas para los distintos tipos de jornada. Estos pueden variar según la
    oficina y el año seleccionado.
 * **Modal de dias vacaciones futuro:** Establece los dias de vacaciones que se cargaran a principio del año seleccionado. 
    Este varía según la oficina y el año seleccionado.
 * **Calendario:** Calendario interactivo en el que podemos seleccionar los dias que queremos guardar/eliminar. Solo podrán seleccionarse
    los dias posteriores a la fecha actual, los dias que no estén seleccionados o los que no sean fines de semana. 
   La selección puede realizarse por rango (click en un dia y arrastrar el puntero manteniendo la pulsación hasta otro dia) o 
    por selección dia (click en el dia a guardar). Si el tipo de dia seleccionado es "Fecha de caducidad" el comportamiento
    de la selección de dias estará fijo en selección de único dia.
 * **Botones Guardar:** Guardan el estado actual del calendario. El superior guarda los cambios realizados en las horas 
   de jornada y dias de vacaciones, y el inferior guarda los dias seleccionados del calendario. En caso de que no hubiera 
   modificaciones en ninguno de los formularios, se mostrara un mensaje de alerta.
 * **Botones Cancelar:** Devuelve cada formulario a su estado original, en el caso del formulario de horas de jornada, restablece
   los valores que había anteriormente, y en caso del calendario, vacía la lista de los dias seleccionados
 * **Botón Eliminar:** Elimina el evento seleccionado a las fechas seleccionadas. Primero muestra un mensaje de confirmación
    en pantalla indicando el tipo de dia que se va a eliminar de los dias seleccionados. Una vez se pulse el botón Aceptar
    de ese diálogo, se realizará una petición al back para eliminar el tipo de dia indicado de los dias seleccionados 
    (siempre y cuando las fechas seleccionadas contengan el tipo de dia que se desee quitar)
   
Hay varios objetos que son propios de calendario y que se utilizan en el desarrollo
 * **Objeto tipo oficina:** Este objeto representa una oficina de la empresa y se define de la siguiente forma {id:Integer, nombre:String}
 * **Objeto tipo tipoDia:** Este objeto representa un tipo de dia de calendario y se define de la siguiente forma {id:Integer, nombre:String, color:String}
 * **Objeto tipo calendario:** Este objeto representa un objeto calendario, que son los que se manejan en el back y se define de la siguiente forma {idCalendario:Integer, startDate:Date, endDate:date, typeOfDay:Objeto(tipoDia), office:Objeto(oficina)}

El resto de objetos manejados son propios del componente externo v-year-calendar, para más información consulte la página oficial
de la API https://year-calendar.github.io/

##Attributes
| Attribute | Description | Type | Accepted Values | Default |
| -------- | ----------- | ---- | --------------- | ------- |
| calendarKey | Clave utilizada en el componente v-year-calendar para forzar su renderizado cuando sea necesario | Integer | Integer | 0 |
| selectedOffice | Registra un objeto de tipo oficina correspondiente a la oficina seleccionada | Object | {id: Integer, nombre: String} | null |
| selectedTypeOfDay | Registra un objeto de tipo tipoDia correspondiente al tipo de dia seleccionado | Object | {id: Integer, nombre: String, color: String} | null |
| selectedCalendarItemList | Guarda objetos de tipo calendario correspondientes a las fechas seleccionadas para su posterior Guardado/Eliminación | Array | [{idCalendario: Integer, startDate: Date, endDate: Date, typeOfDay: Object, office: Object},{...}] | [] |
| fetchedCalendarItemsList | Guarda objetos de tipo calendario correspondientes a los que hay guardados en BD | Array | [{idCalendario: Integer, startDate: Date, endDate: Date, typeOfDay: Object, office: Object},{...}] | [] |
| showCalendar | Flag que indica si se puede mostrar el calendario, utilizado para mostrar el calendario cuando estén cargados los datos | Boolean | [True, False] | False |
| horasJornadaNormal | Registro que guarda el valor que se introduce en el modal de "Horas Jornada Normal" | Integer | [0-24] | null |
| horasJornadaNormalDefault | Registro que guarda el valor original del modal "Horas Jornada Normal", este valor se establece en horasJornadaNormal al pulsar Cancelar | Integer | [0-24] | null |
| horasJornadaReducida | Registro que guarda el valor que se introduce en el modal de "Horas Jornada Reducida" | Integer | [0-24] | null |
| horasJornadaReducidaDefault | Registro que guarda el valor original del modal "Horas Jornada Reducida", este valor se establece en horasJornadaNormal al pulsar Cancelar | Integer | [0-24] | null |
| horasJornadaIntensiva | Registro que guarda el valor que se introduce en el modal de "Horas Jornada Intensiva" | Integer | [0-24] | null |
| horasJornadaIntensivaDefault | Registro que guarda el valor original del modal "Horas Jornada Intensiva", este valor se establece en horasJornadaNormal al pulsar Cancelar | Integer | [0-24] | null |
| diasVacacionesFuturos | Registro que guarda el valor que se introduce en el modal de "Dias Vacaciones Futuro" | Integer | [0-365] | null |
| diasVacacionesFuturosDefault | Registro que guarda el valor original del modal "Dias Vacaciones Futuro", este valor se establece en horasJornadaNormal al pulsar Cancelar | Integer | [0-365] | null |
| oficinas | Objeto que guarda los distintos objetos de tipo oficina que hay disponibles, no se puede modificar desde la vista  | Object | {office1:{nombre:String,id:Integer},office2:{...},...} | oficinas: {madrid:{nombre:'Madrid',id: '1'},cuenca:{nombre:'Cuenca',id: '2'}} |
| rules | Contiene los distintos tipos de validaciones para los modales | Object |   | validations |
| tiposDia | Objeto que contiene los distintos objetos de tipo tipoDia que hay disponibles, no se puede modificar desde la vista | Object | {type1:{id:Integer,nombre:String,color:String},type2:{...},...} |       tiposDia:{diaFuture: {id: 0,nombre: "Dia Future",color: "#5DADE2"},diaFestivo:{id: 1,nombre: "Dia Festivo",color: "#D98880"},fechaCaducidad:{id: 2,nombre: "Fecha Caducidad",color: "#546E7A"},jornadaIntensiva:{id: 3,nombre: "Jornada Intensiva",color: "#2ECC71"},jornadaReducida:{id: 4,nombre: "Jornada Reducida",color: "#F4D03F"}} |

##Methods
| Method Name | Description | Parameters |
| ----------- | ----------- | ---------- |
| getCalendar | Obtiene los datos del calendario correspondiente a una oficina y un año | Objeto de tipo oficina; String del año en formato 'yyyy' |
| changeOffice | Se ejecuta al cambiar la oficina. Valida que no haya cambios en la pantalla sin guardar antes cambiar la oficina y obtener sus datos | Objeto de tipo oficina |
| changeTypeOfDay | Se ejecuta al cambiar el tipo de dia. Valida que no haya cambios en la pantalla sin guardar antes cambiar el tipo de dia | Objeto de tipo tipoDia |
| changeCalendarYear | Se ejecuta al cambiar el año del calendario y llama al método para obtener los datos de calendario del año seleccionado | String del año en formato 'yyyy' |
| selectDays | Se ejecuta cada vez que se realiza una selección del calendario. Valida que este seleccionado el tipo de dia y guarda un objeto de tipo calendario con las fechas seleccionadas | Objeto de tipo event (devuelto por el componente v-year-calendar) |
| cancelForm | Se ejecuta cada vez que se pulsa al botón de Cancelar superior. Restablece los registros a su valor por defecto |  |
| saveForm | Se ejecuta cada vez que se pulsa al botón de Guardar superior. Valida los formularios y detecta si ha habido modificaciones y en que registros, si hay modificaciones, hace petición al back para guardar los cambios |  |
| cancelCalendar | Se ejecuta cada vez que se pulsa al botón de Cancelar inferior. Restablece los registros a su valor por defecto |  |
| saveCalendar | Se ejecuta cada vez que se pulsa al botón de Guardar inferior. Detecta si se han seleccionado dias de calendario, si hay dias seleccionados, hace petición al back para guardar los cambios |  |
| deleteCalendarDialog | Se ejecuta cada vez que se pulsa al botón de Eliminar. Abre un dialogo de confirmación de borrado de dias del calendario |  |
| deleteCalendar | Se ejecuta cada vez que se pulsa al botón de Aceptar del dialogo de confirmación de borrado de dias del calendario. Realiza petición al back para borrar los dias de calendario seleccionados | Array de objetos de tipo calendario |
| isDateSelected | Método auxiliar que comprueba si una fecha ha sido seleccionada por el usuario, devuelve true o false | Date |
| customDayRenderer | Función utilizada por el componente v-year-calendar para renderizar los dias del calendario de una forma específica, se ejecuta para todos los dias visibles del calendario cada vez que se recarga el DOM | Objeto element correspondiente a una celda de dia de calendario; Date (valor de la fecha contenida en el objeto element) |


## Computed
| Computed Name | Description | Parameters |
| ------------- | ----------- | ---------- |
|pageTitle| Método que carga el titulo de la pagina |||