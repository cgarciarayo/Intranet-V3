#Mantenimiento Calendario
Pantalla para la gestión del ecalendario de la empresa en ambas oficinas.

##Basic use
La pantalla de mantenimiento calendario muestra inicialmente dos imágenes que representan ambas oficinas de FutureSpace, Madrid y Cuenca. 
En función de la imagen que pulsemos se traerá de back y cargará un calendario con los días y jornadas del año en curso, pasado y siguiente 
que haya en base de datos. Además se mostrará un pequeño formulario con dos campos para dar de alta nuevos días/jornadas, un selector para 
elegir el tipo de dia o jornada (Jornada Normal, Jornada Intensiva, Jornada Reducida, Día Future, Día Festivo o Fecha de Caducidad) 
y un text area para cargar el número de horas asociado a ese día/jornada. También se mostrará una pequeña leyenda de colores para los días 
y unos botones de Cancelar, Eliminar y Guardar. El botón *Cancelar* deselecciona todos los días seleccionados en el calendario y vacía 
el formulario; el botón *Eliminar* sirve para borrar días Futura y días Festivos del calendario; y el botón *Guardar* envía los datos 
necesarios al back para dar de alta nuevos días/jornadas.

##Atributes
| Atribute | Description | Type | Accepted Values | Default |
| -------- | ----------- | ---- | --------------- | ------- |
| previusYear | Elemento con la fecha del priemer día del año anterior al actual y define el límite inferior del calendario | Date | | currentYear-1,0,1 |
| nextYear | Elemento con la fecha del último día del año siguiente al actual y define el límite inferior del calendario | Date | | currentYear+1,11,31 |
| fechaCaducidad | Elemento vacío en el que se almacena la fecha de caducidad cuando se va a insertar en el calendario | Date | | Vacío |
| language | String con la abreviatura que define el idioma utilizado en el calendario | String | es, en | es |
| numeroHoras | String que almacena el número de horas escrito en el campo Numero de Horas del formulario | String | | Vacío |
| idCalendarioSeleccionado | Elemento para guardar en caso de haberlo el id del día que seleccionamos en el calendario | Array | | null |
| editedIndex | Elemento que recoge el índice de la tabla o array del elemento que se va a modificar | int | number | -1 |
| dialogCaducidad | Booleano que modela el diálogo de insercción de Fecha de Caducidad | boolean | true/false | false
| diasVacaciones | Array que almacena el numéro de días de vacaciones asignados a la Fecha de Caducidad | Array | | null |
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| fechaCaducidad | Objeto vacío con los atributos de la Fecha de Caducidad | Object | | fechaDeCaducidad: { descripcion: '', numVacaciones: null, fecha: null }
| day | Objeto vacío con los atributos de un día del calendario | Object | | day: {idCalendario: '', color: "#9E9E9E", startDate: null, endDate: null, nombre: '', idOficina: '', fechaAlta: null, fechaModi: null, idCiaUsuarioAlta: '', idCiaUsuarioModi: '', numeroHoras: '' }
| defaultDay | Objeto con los valores por defecto de un día del calendario | Object | | day: {idCalendario: '', color: "#9E9E9E", startDate: null, endDate: null, nombre: '', idOficina: '', fechaAlta: null, fechaModi: null, idCiaUsuarioAlta: '', idCiaUsuarioModi: '', numeroHoras: '' }
| dataSource | Array que almacena todos los elementos guardados en el calendario | Array | | Vacío |
| arrayVacio | Array vacio utilizado para limpiar otros arrays | Array | | Vacío |
| diaSeleccionado | Objeto en el que se almacenan los atributos asociados al día que seleccionado en el calendario | String | | Vacío |
| longitudSeleccion | Elemento que cuenta el número de días seleccionados | int | | 0 |
| diasSeleccionados | Array que almacena los datos de todos los dias que se van seleccionando en el calendario | Array | | Vacío |
| diasSeleccionadosAux | Elemento auxiliar que almacena los dias seleccionados en el calendario para poder acceder al id de los dias | Arrar | | Vacío |
| oficinaSeleccionada | Elemento que guarda el numero asociado a la oficina seleccionada (1-Madrid, 2-Cuenca) | String | | Vacío |
| oficinas | Array con dos objetos que almacenan el nombre y id de las oficinas | Array | | oficinas: [ { nombre: 'Madrid', id: '1' }, { nombre: 'Cuenca', id: '2' } ] |
| tipoDeDiaSeleccionado | Array que almacena el objeto tipo de dia seleccionado en el select del formulario | Array | | Vacío |
| tipoDeDia | Array con los objetos tipos de dias existentes | Arrar | | tipoDeDia: [ { nombre: 'Jornada Normal', color: '#E3DAF7' }, { nombre: 'Jornada Intensiva', color: '#2ECC71' }, { nombre: 'Jornada Reducida', color: '#F4D03F', }, { nombre: 'Dia Future', color: '#5DADE2', }, { nombre: 'Dia Festivo', color: '#D98880', }, { nombre: 'Caducidad', color: '#546E7A', } ] |

##Methods
| Method Name | Description | Parameters |
| ----------- | ----------- | ---------- |
| clickDay | Método que recoge el día seleccionado en el calendario y copia sus datos al objecto *diaSeleccionado*. Almacena en el objeto *day* los atributos del *diaSeleccionado* y le asigna el nombre *seleccionado*. Si el día seleccionado tiene algún evento guardado lo guarda en *diasSeleccionadosAux* y su id en *idCalendarioSeleccionado*. Después inserta *day* en el *datasource* y en *diasSeleccionados* para poder utilizarlos en otros métodos y suma 1 a *longitudSeleccion*. Si el dia seleccionado ya estaba seleccionado lo deselecciona. | diaSeleccionado |
| quitarSeleccionados | Método que deselecciona todos los días seleccionados y limpia todas las estructuras auxiliares para dejar el calendario en su estado inicial | | 
| guardarDias | Método que asigna a los elementos de *diasSeleccionados* los atributos necesarios para guardarlos en bbdd y llama al service con el array *diasSeleccionados* para mandarle los diss al back | |
| guardarjornada | Método que con dos fechas seleccionadas asigna a*day* los atributos de una jornada y la envia al back para guardarla. El metodo reconoce que fecha de las dos seleccionadas es menor y la asigna como fechaInicio de la jornada y la otra como fechaFin. Además si en las fechas seleccionadas ya había una jornada llama a *actualizarJornada* para actualizarla | |
| actualizarJornada | Método que envía al back una nueva jornada para crearla y las jornadas ya existentes en esas fechas para actualizarlas y que no coincidan. | |
| guardarCaducidad | Método que crea una nueva fecha de caducidad para los calendarios de ambas oficinas. Para ello guarda en *diasSeleccionados* dos dias con los atributos de las fechas de caducidad de cada oficina y llama al back para crearlas. Si ya existia un afecha de caducidad en el calendario la elimina antes de crear la nueva. | |
| eliminar | Método que envía al back los días seleccionados ya existentes en el calendario para eliminarlos | |
| retrieveCalendario | Método que llama al back para trae todos los datos del calendario de la oficina seleccionada y pinta los dias y jornadas en el calendario. Para ello recoge un DTO del back con una lista de jornadas y otra de días y las va recorriendo respectivamente y llamando a *insertar()* para guardar los dias en el *dataSource* e ir pintándolos en el calendario | | idOficina | |
| insertar | Método que recibe un día, le asigna todos sus atributos a *day* y lo inserta en el *dataSource* | diaInsertado |
| validateGuardar | Método que comprueba si se cumplen todas las condiciones necesarias para guardar un nuevo día, jornada o caducidad en el calendario. | |
| validateEliminar | Método que valida que al pulsar el botón eliminar los días seleccionados son correctos para eliminarse | |
| saveItemConfirm | Metodo que llama al metodo *guardarCaducidad* si el formulario de caducidad esta validado | |
| validate | Método que valida los campos del formulario sean correctos | |
| close | Método que cierra el dialog de *guardarCaducidad*  | |
| clearValidations | Método que limpia los formularios ||
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showSuccessMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente | | 

## Computed
| Computed Name | Description | Parameters |
| ------------- | ----------- | ---------- |
|pageTitle| Metodo que carga el titulo de la pagina de mantenimiento Alarmas|||