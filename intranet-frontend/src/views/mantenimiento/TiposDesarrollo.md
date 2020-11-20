# Mantenimiento Tipo De Desarrollo

Pantalla para la gestión del mantenimiento de tipo de desarrollo 

## Basic use

La pantalla de mantenimiento de tipo de desarrollo carga sobre una tabla la información relativa a los tipos de desarrollo existente, que se obtiene de una invocación a un servicio back.
Si aún no se ha cargado la información, aparecerá un elemento loading activo con un texto indicativo de que los datos se están cargando
Para cada registro obtenido, se mostrará únicamente la información relativa al tipo de desarrollo (descripcion y abreviatura) y, adicionalmente, se incluye sobre cada fila unos botones asociados al registro, que permiten realizar acciones de modificación o de baja del registro.
Sobre estos botones se hace una primera evaluación a partir de la información de la fecha de baja del registro. En caso de que exista una fecha de baja, se desactivarán y se cambiará su color.
También existe un botón de alta para la inclusión de un nuevo registro en la tabla y un campo de búsqueda que filtra por descripción y por abreviacion de tipo de desarrollo.
Al pulsar sobre el botón de alta o sobre el botón de edición de un registro, se abrirá una ventana dialog que contiene la información relativa a los campos de descripción y abreviatura del tipo de desarrollo (o se encontrarán vacíos para el alta). Al pulsar sobre el botón de Guardar, se realizará una validación del campo descripción (campo requerido y no vacío).
El botón de baja de un determinado registro carga una ventana de tipo SweetAlert pidiendo confirmación de la acción.
En los tres casos (alta, modificación, y baja) se realiza una invocación al servicio back pertinente, almacenándose en base de datos el resultado de la acción solicitada. El usuario verá mediante una ventana emergente de tipo SweetAlert el rseultado de la ejecución correcta o incorrecta del proceso. Del mismo modo, se actualizará el contenido de la tabla.



## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| filterActive | Elemento que indica si se filtra los datos por "activos" o "no activos" | Boolean | | True |
| elements | Elemento que recoge el listado de tipo de puestos resultante de la invocación al servicio de tiposDesarrollo | Array | | vacío |
| dialogSave | Elemento que determina la visibilidad de la ventana dialog de guardado | boolean | true/false | false
| dialogDelete | Elemento que determina la visibilidad de la ventana dialog de borrado | boolean | true/false | false
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del tipo de puesto a dar de alta, editar o dar de baja | Object | | {idTipodesarrollo: -1,nombre: '', fechaAlta: 0, fechaBaja: null, fechaModi: 0, idCiaUsuarioAlta: '', idCiaUsuarioModi: ''},
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| defaultPosition | Elemento que recoge la información por defecto del tipo de puesto | Object || {idTipodesarrollo: -1,nombre: '', fechaAlta: 0, fechaBaja: null, fechaModi: 0, idCiaUsuarioAlta: '', idCiaUsuarioModi: ''}



## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| addItem | Método que llama a edit pasándole el editedItem vacío / por defecto ||
| editItem | Método que recupera el item seleccionado de la tabla y carga el dialog de alta/edición | elemento seleccionado de la tabla
| deleteItem | Método que recupera el item seleccionado de la tabla y carga el dialog de baja | elemento seleccionado de la tabla
| close | Método que cierra la ventana de dialog de alta/edición, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| closeDelete | Método que cierra la ventana de dialog de baja, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| deleteItemConfirm | Método que llama al método que invoca al servicio para dar de baja el tipo de puesto y al de cerrar la ventana de dialog de baja. | |
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invoca al servicio de alta/edición y cierran la ventana dialog. | |
| getAllTiposDesarrollo | Método que llama al servicio de recuperar tipos de desarrollo. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| dischargeTipoDesarrollo | Método que llama al servicio de dar de baja un tipo de desarrollo. Dependiendo del resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
| addTipoDesarrollo | Método que llama al servicio de alta o de edición de untipo de desarrollo dependiendo de la opción seleccionada. Según el resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
| validate | Método que valida el formulario ||
| clearValidations | Método que elimina las validaciones del formulario ||
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showErrorMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente || |

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que se realice para cargar la ventana dialog de alta/modificación, recupera el título correspondiente a dicha acción.

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|mounted| Evento que invoca al servicio de recuperación de tipos de  desarrollo ||