#Mantenimiento Alarmas
Pantalla para la gestión de alarmas de la Intranet

##Basic Use

La pantalla de Mantenimiento de alarmas carga una tabla en base a información transmitida del back, con todas las alarmas,
 tanto las activas como las que no, que se encuentran en la base de datos. Si aún no se ha cargado la información, 
 aparecerá un elemento loading activo con un texto indicativo de que los datos se están cargando. Por cada elemento 
 cargado aparecerá en la tabla su nombre, descripción, tipo de alarma (periodica/evento), periodicidad (en días), tipo
 de notificación, estado de la alarma (encendida o apagada). adicionalmente, se incluye sobre cada fila unos botones 
 asociados al registro, que permiten realizar acciones de modificación (O ver mas informacion de la Alarma). 
 Existe un botón de alta para la inclusión de un nuevo registro en la tabla y un campo de búsqueda que filtra por los
 campos que se muestran en las columnas. Al pulsar sobre el botón de alta o sobre el botón de edición de un registro,
 se abrirá una ventana dialog que contiene la información relativa a los campos de la Alarma (o se encontrarán vacíos para el alta). 
 En ambos casos (alta y modificación) se realiza una invocación al servicio back pertinente, almacenándose en base de datos el 
 resultado de la acción solicitada. El usuario verá mediante una ventana emergente de tipo SweetAlert el rseultado de la 
 ejecución correcta o incorrecta del proceso. Del mismo modo, se actualizará el contenido de la tabla.
 La columna de estado contiene un switch interactuable donde se pueden apagar y encender alarmas directamente desde la tabla sin
 ninguna otra acción requerida. Al pulsar el switch para apagar o encender se mostrará un SeetAlert indicando que la operación ha sido un éxito
 (o mostrará un error si lo ha habido).
 
 ##Atributes
 | Attribute | Description | Type | Accepted Values | Default |
 | ---------:| :-----------| ----:| ---------------:| -------:| 
 | elements | Elemento que recoge el listado de Alarmas resultante de la invocación al servicio de Alarmas | Array | | vacío |
 | tab | Objeto que maneja las pestañas con los textos Periódica y Evento en el diálogo de creación | Array | | null | 
 | filterActive | Booleano que modela el checkbox que indica si se están mostrando los registros activos (sin fecha de baja) o todos | boolean | true\false | true | 
 | dialogAdd | Booleano que modela el diálogo de creación de alarmas | boolean | true/false | false
 | dialogPeriodicEdit | Booleano que modela el diálogo de edición de alarmas periódicas | boolean | true/false | false |
 | dialogEventEdit | Booleano que modela el diálogo de edición de alarmas de evento | boolean | true/false | false |
 | validFormPeriodic | Booleano que modela el formulario de creación de alarmas periódicas | boolean | true/false | false |
 | validFormEvent | Booleano que modela el formulario de creación de alarmas de evento | boolean | true/false | false |
 | validFormPeriodicEdit | Booleano que modela el formulario de edición de alarmas periódicas | boolean | true/false | false |
 | validFormEventEdit | Booleano que modela el formulario de edicion de alarmas de evento | boolean | true/false | false |
 | plantillaPeriodic | String que modela la plantilla del email en la creación de alarmas periódicas | String |  | vacío |
 | plantillaEvent | String que modela la plantilla del email en la creación de alarmas de evento | String |  | vacío |
 | plantillaPeriodicEdit | String que modela la plantilla del email en la edición de alarmas periódicas | String |  | vacío |
 | plantillaEventEdit | String que modela la plantilla del email en la edición de alarmas de evento | String |  | vacío |
 | dirtyTextField | booleano que indica si el campo de fecha en la edición de alarmas se ha tocado | boolean | true/false | false |
 | modalTime | booleano que modela el diálogo de selección de tiempo en la creación de las alarmas | boolean |true/false | false |
 | modalDate | booleano que modela el diálogo de selección de fecha en la creación de las alarmas | boolean |true/false | false |
 | search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío |
 | rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
 | editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
 | editedAlarm | Elemento que recoge la información de la Alarmas a dar de alta, editar o dar de baja | Object | | { idAlarma: -1, nombre: '', descripcion: '', ...}, |
 | defaultAlarm | Elemento que contiene la información de las Alarmas por defectos | Object | | { idAlarma: -1, nombre: '', descripcion: '', ...}, |
 | nombresEventos | Array con los nombres de los eventos definidos en la Intranet | Array | | \[ this.$t('lModifiedProject'), this.$t('lCreatedProject'), this.$t('lModifiedIA'), this.$t('lRejectedIA') \] | 
 | quillOptions | Objeto con las opciones que aparecerán el toolbar del editor de plantillas de alarmas | Object | | {modules : { toolbar: \['bold', 'italic', 'underline' ...} | 
 | headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | | vacío |
 | defaultContact | Elemento que recoge la información por defecto del Cliente | Object || { idCliente: -1, nombre: '', cif: '', ...} |
 
##Methods
| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| editItem | Metodo que guarda en editedItem los atributos de la alarma seleccionada y luego abre el dialogo de edición | item |
| deleteItem | Metodo que guarda en editedItem los atributos de la alarma seleccionada e invoca un sweetAlertpreguntando si se quiere eliminar | item |
| changeDescriptionEvent | Metodo usado en la creación y edición de eventos que en funcion de que nombre tenga la alarma creada/editada pone una descripción | |
| changeEstado | Metodo que cambia el estado de una alarma llamando al back | item |
| close | Metodo que pone en editedAlarm los datos por defecto y valida los formularios | |
| saveItemConfirm | Metodo que si el formulario de creación esta validado llama al metodo de enviar alarmas al back para crearlas y cierra el dialogo de creación | |
| saveItemConfirm | Metodo que si el formulario de edición esta validado llama al metodo de enviar alarmas al back para guardarlas y cierra el dialogo de edición | |
| closeDialogs | Método que cierra los diálogos de edición y creación ||
| getAlarms | Metodo que llama al back para recoger las alarmas de la base de datos | filterActive|
| deleteAlarmas | Metodo que llama al back para eliminar una alarma de la base de datos ||
| sendAlarm | Método que en función de si se está editando una alarma o creándola hace la llamada al back pertinenete ||
| validate | Método que valida los formularios de creación ||
| validateEdit | Método que valida los formularios de edición ||
| clearValidations | Método que limpia los formularios ||
| toggleFilterCheckbox | Método que se llama cuando el checkbox del filtro es marcado o desmarcado que llama a getAlarms ||
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showSuccessMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente || 

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que se realice para cargar la ventana dialog de alta/modificación, recupera el título correspondiente a dicha acción.|||
|pageTitle| Metodo que carga el titulo de la pagina de mantenimiento Alarmas|||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|mounted| Evento que invoca a los servicios de obtencion de listados de alarmas ||