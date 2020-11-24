# Mantenimiento estados proyecto

Pantalla para la gestión del mantenimiento de estados proyecto

## Basic Use

La pantalla de mantenimiento de estados proyecto carga sobre una tabla la infromación relativa a los tipos de estados de proyecto existentes, que se obitenen de una invocación a un servicio back.
Si no hay ninguna información cargada, aparece un elemento loading activo con un texto indicativo de los datos que se están cargando.
Para cada registro se indica únicamente la Nombre del estado proyecto y dos botones con las acciones permitidas que son modificar o dar de baja un registro.

También existe un botón de alta para la inclusión de un nuevo registro en la tabla y un campo de búsqueda que filtra por la Nombre del estado proyecto.
Al pulsar sobre el botón de alta o sobre el botón de edición de un registro, se abrirá una ventana dialog que contiene un campo de texto, vacío en el caso del alta, y con la Nombre del estado proyecto para la edición. Ademas este dialog tiene un botón cancelar si queremos cancelar la acción y un botón guardar para validar el campo.
El botón de baja de un determinado registro carga una ventana de tipo SweetAlert pidiendo confirmación de la acción.
En los tres casos (alta, modificación, y baja) se realiza una invocación al servicio back pertinente, almacenándose en base de datos el resultado de la acción solicitada. El usuario verá mediante una ventana emergente de tipo SweetAlert el rseultado de la ejecución correcta o incorrecta del proceso. Del mismo modo, se actualizará el contenido de la tabla.


## Atributes

| Attribute | Name | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| filterActive | Elemento que define si el filtro para ver solo los elemetos no dados de baja está activo o no | Boolean | true/false | true |
| elements | Elemento que recoge el listado de estados proyecto resultante de la invocación al servicio de tiposCategoría | Array | | vacío |
| dialogSave | Elemento que determina la visibilidad de la ventana dialog de guardado | boolean | true/false | false |
| dialogDelete | Elemento que determina la visibilidad de la ventana dialog de borrado | boolean | true/false | false |
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío |
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations |
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1 |
| editedItem | Elemento que recoge la información del tipo de estado proyecto a dar de alta, editar o dar de baja | Object | | {nombre: '', id: -1, usuarioAlta: ''} |
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío |
| defaultEstadosProyecto | Elemento que recoge la información por defecto del tipo de estado proyecto | Object | | { idEstadosProyecto: -1, nombre: '', fechaAlta: 0, idCiaUsuarioAlta: '', fechaModi: 0, idCiaUsuarioModi: '', fechaBaja: null, idCiaUsuarioBaja: ''  } |


## Methods

| Method Name | Name | Parameters |
| ----------:| :------------| ---------:| 
| addItem | Método que llama a edit pasándole el editedItem vacío / por defecto | |
| editItem | Método que recupera el item seleccionado de la tabla y carga el dialog de alta/edición | elemento seleccionado de la tabla |
| deleteItem | Método que recupera el item seleccionado de la tabla y carga el dialog de baja | elemento seleccionado de la tabla | 
| close | Método que cierra la ventana de dialog de alta/edición, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| closeDelete | Método que cierra la ventana de dialog de baja, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| deleteItemConfirm | Método que llama al método que invoca al servicio para dar de baja el estado proyecto y al de cerrar la ventana de dialog de baja. | |
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invoca al servicio de alta/edición y cierran la ventana dialog. | |
| getEstadosProyecto | Método que llama al servicio de recuperar estados proyecto. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. | filtro booleano para mostrar todos o activos |
| deleteEstadosProyecto | Método que llama al servicio de dar de baja un tipo de estado proyecto. Dependiendo del resultado del proceso, se mostrará un mensaje de operación correcta o de error | |
| sendEstadosProyecto | Método que llama al servicio de alta o de edición de un tipo de estado proyecto dependiendo de la opción seleccionada. Según el resultado del proceso, se mostrará un mensaje de operación correcta o de error | |
| validate | Método que valida el formulario | |
| clearValidations | Método que elimina las validaciones del formulario ||
| toggleFilterCheckbox | Método que hace una llamada a getEstadosProyecto() cada vez que se pulsa sobre el checkbox ||
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso | |
| showErrorMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente | | |


## Computed
| Computed Name | Name | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que se realice para cargar la ventana dialog de alta/modificación, recupera el título correspondiente a dicha acción. ||
| pageTitle | Metodo que muestra el título de la vista || |


## Events

| Event Name | Name | Parameters |
| ----------:| :------------| ---------:| 
|mounted| Evento que invoca al servicio de recuperación de estados proyecto ||
