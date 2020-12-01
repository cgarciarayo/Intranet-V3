# Mantenimiento Puestos

Pantalla para la gestión del mantenimiento de unidades de ejecución

## Basic use

La pantalla de mantenimiento de unidades de ejecución carga sobre una tabla la información relativa a los tipos de proyectos existentes, que se obtiene de una invocación al servicio de back.
Si aún no se ha cargado la información, aparecerá un elemento loading activo con un texto indicativo de que los datos se están cargando
Para cada registro obtenido, se mostrará el nombre de la Unidad de Ejecución, el Director asociado y, en su caso, el PM si lo hubiera. Adicionalmente, para cada registro se incluyen unos botones que permiten realizar acciones de modificación o de baja del registro.
Sobre estos botones se hace una primera evaluación a partir de la información de la unidad de ejecución. En caso de que exista una fecha de baja, se desactivarán y se cambiará su color.
También existe un campo de búsqueda que filtrar en la tabla por el nombre de la Unidad de Ejecución, un botón de tipo checkbox para realizar un filtro y mostrar las Unidades de Ejecución activas o todas las almacenadas en base de datos, y un botón de alta para la inclusión de una nueva Unidad de Ejecución.
Al pulsar sobre el botón de alta o sobre el botón de edición de un registro, se abrirá una ventana dialog que contiene la información relativa a los campos del nombre de la Unidad de Ejecución a modificar y dos select, uno para el Director y otro para el PM con las opciones disponibles para su selección. En el caso del alta, no habrá información precargada. Al pulsar sobre el botón de Guardar, se realizará una validación del campo nombre (campo requerido y no vacío) y Unidad de Ejecución (campo requerido y no vacío).
El botón de baja de un determinado registro carga una ventana de tipo SweetAlert pidiendo confirmación de la acción.
En los tres casos (alta, modificación, y baja) se realiza una invocación al servicio back pertinente, almacenándose en base de datos el resultado de la acción solicitada. El usuario verá mediante una ventana emergente de tipo SweetAlert el rseultado de la ejecución correcta o incorrecta del proceso. Del mismo modo, se actualizará el contenido de la tabla.



## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| filterActive | Elemento que recoge el estado del checkbox para filtrar las unidades de ejecución | true/false | | true |
| elements | Elemento que recoge el listado de unidades de ejecución resultante de la invocación al servicio de getEU | Array | | vacío |
| emptyPM | Elemento que recoge la información para un PM por defecto vacío | Object | | { idCiaPM: -1, nombre: '', primerApellido: '', segundoApellido: ''  } |
| directores | Elemento que recoge el listado de directores resultante de la invocación al servicio de getDirectores | Array | | vacío |
| productManagers | Elemento que recoge el listado de PMs resultante de la invocación al servicio de getEmpleadosPM | Array | | vacío |
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| dialogSave | Elemento que determina la visibilidad de la ventana dialog de guardado | boolean | true/false | false
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | Object | | {validations, maxLengthName}
| footerProps | Elemento que contiene la personalización de los elementos del pie de la tabla | Object | | { 'items-per-page-text': this.$t('lRowsPerPage'), 'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }] }, |
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información de la Unidad de Ejecución a dar de alta, modificar o dar de baja | Object | | { id: -1, nombre: null, idCiaDirector: null, idCiaPM: null}, |
| defaultUE | Elemento que recoge la información por defecto de la Unidad de Ejecución | Object || { id: -1, nombre: null, fechaBaja: null, idCiaDirector: null, idCiaPM: null} |
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío |


## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| addItem | Método que llama a edit pasándole el editedItem vacío / por defecto ||
| editItem | Método que recupera el item seleccionado de la tabla y carga el dialog de alta/edición | elemento seleccionado de la tabla
| deleteItem | Método que recupera el item seleccionado de la tabla y carga el dialog de baja | elemento seleccionado de la tabla
| close | Método que cierra la ventana de dialog, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| closeDelete | Método que cierra la ventana de dialog de baja, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| deleteItemConfirm | Método que llama al método que invoca al servicio para dar de baja la unidad de ejecución y al de cerrar la ventana de dialog de baja. | |
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invocan al servicio de alta/edición y cierran la ventana dialog. | |
| deleteEU | Método que llama al servicio de dar de baja una unidad de ejecución. Dependiendo del resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
| saveEU | Método que llama al servicio de alta o de edición de una unida de ejecución dependiendo del método invocante. Según el resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
| validate | Método que valida el formulario ||
| clearValidations | Método que elimina las validaciones del formulario ||
| getEU | Método que llama al servicio de recuperar las unidades de ejecución. Si el proceso es correcto se carga la información y, en caso contrario, se muestra un mensaje informativo. ||
| getEmpleadosPM | Método que llama al servicio de recuperar los product managers actuales. Si el proceso es correcto se carga la información y, en caso contrario, se muestra un mensaje informativo. ||
| getDirectores | Método que llama al servicio de recuperar los directores actuales. Si el proceso es correcto se carga la información y, en caso contrario, se muestra un mensaje informativo. ||
| toggleFilterCheckbox | Método que se activa al pulsar en el checkbox de filtro de unidades de ejecución activas y llama al método que invoca la recuperación de unidades de ejecución. ||
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showSuccessMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente || |

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que se realice para cargar la ventana dialog de alta/modificación, recupera el título correspondiente a dicha acción.|||
|directorPlaceholder| Método que recupera un string con nombre y apellidos del director del elemento editedItem si existe.|||
|pmPlaceholder| Método que recupera un string con nombre y apellidos del pm del elemento editedItem si existe.|||
|pageTitle| Método que recupera el valor del título de la página |||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|mounted| Evento que invoca al servicio de recuperación de unidades de ejecución, directores y PMs ||