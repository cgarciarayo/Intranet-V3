# Mantenimiento Compromisos

Pantalla para la gestión del mantenimiento de compromisos

## Basic use

La pantalla de mantenimiento de compromisos carga sobre una tabla la información relativa a los compromisos, que se obtiene de una invocación a un servicio back.
Si aún no se ha cargado la información, aparecerá un elemento loading activo con un texto indicativo de que los datos se están cargando
Para cada registro obtenido, se mostrará únicamente la información relativa al compromiso y unos botones asociados al registro, que permiten realizar acciones de modificación o de baja del registro.
Sobre estos botones se hace una primera evaluación a partir de la información de la fecha de baja del registro. En caso de que exista una fecha de baja, se desactivarán y se cambiará su color.
También existe un botón de alta para la inclusión de un nuevo registro en la tabla y un campo de búsqueda que filtra por descripción de compromiso.
Al pulsar sobre el botón de alta o sobre el botón de edición de un registro, se abrirá una ventana dialog que contiene la información relativa al campo nombre del compromiso (o se encontrará vacío para el alta). Al pulsar sobre el botón de Guardar, se realizará una validación del campo nombre (campo requerido, no vacío, y de longitud no superior a 18 caracteres).
El botón de baja de un determinado registro carga una ventana de tipo SweetAlert pidiendo confirmación de la acción.
En los tres casos (alta, modificación, y baja) se realiza una invocación al servicio back pertinente, almacenándose en base de datos el resultado de la acción solicitada. El usuario verá mediante una ventana emergente de tipo SweetAlert el rseultado de la ejecución correcta o incorrecta del proceso. Del mismo modo, se actualizará el contenido de la tabla.



## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| filterActive | Elemento que recoge el estado del checkbox para filtrar entre compromisos activos y todos | true/false | | true |
| elements | Elemento que recoge el listado de compromisos resultante de la invocación al servicio de compromisos | Array | | vacío |
| dialogSave | Elemento que determina la visibilidad de la ventana dialog de guardado | boolean | true/false | false
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | Object | | {validations, maxLengthName}
| footerProps | Elemento que contiene la personalización de los elementos del pie de la tabla | Object | | { 'items-per-page-text': this.$t('lRowsPerPage'), 'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }] }, |
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del compromiso a dar de alta, editar o dar de baja | Object | | {nombre: '', idCompromiso: -1},
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| defaultCommitment | Elemento que recoge la información por defecto del compromiso | Object || {nombre: '',fechaAlta: 0,fechaBaja: null, fechaModi: 0, idCompromiso: -1, idCiaUsuarioAlta: '', idCiaUsuarioModi: ''}




## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| addItem | Método que llama a edit pasándole el editedItem vacío / por defecto ||
| editItem | Método que recupera el item seleccionado de la tabla y carga el dialog de alta/edición | elemento seleccionado de la tabla
| deleteItem | Método que recupera el item seleccionado de la tabla y carga el dialog de baja | elemento seleccionado de la tabla
| close | Método que cierra la ventana de dialog, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| closeDelete | Método que cierra la ventana de dialog de baja, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| deleteItemConfirm | Método que llama al método que invoca al servicio para dar de baja el compromiso y al de cerrar la ventana de dialog de baja. | |
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invoca al servicio de alta/edición y cierran la ventana dialog. | |
| getCommitments | Método que llama al servicio de recuperar compromisos. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| deleteCommitment | Método que llama al servicio de dar de baja un compromiso. Dependiendo del resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
| sendCommitment | Método que llama al servicio de alta o de edición de un compromiso dependiendo de la opción seleccionada. Según el resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
| validate | Método que valida el formulario ||
| clearValidations | Método que elimina las validaciones del formulario ||
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showErrorMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente || |

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que se realice para cargar la ventana dialog de alta/modificación, recupera el título correspondiente a dicha acción.|||
|pageTitle| Método que recupera el valor del título de la página ||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|mounted| Evento que invoca al servicio de recuperación de compromisos ||