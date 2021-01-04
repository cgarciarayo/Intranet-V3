# Mantenimiento Empleados de Manager

Pantalla para la gestión del mantenimiento de los empleados por manager

## Basic use

La pantalla de mantenimiento de empleados por manager carga sobre una tabla la información relativa a los empleados que tiene un manager, 
después de haber seleccionado los manager de los cuales queramos saber sus empleados mediandiante una invocación a un servicio back.
Si un manager no tiene empleados asignados, aparecerá un elemento loading activo con un texto indicativo de que los datos se están cargando
Para cada registro obtenido, se mostrará una pestaña con titúlo del idEmpleadoCia del manager, su nombre y sus apellidos y por cada pestaña aparecerá
una tabla con los empleados asociados, dónde aparecen el nombre, el idCiaEmpleado y el correo, además de un botone asociado al registro, que permite realizar acciones de modificación del registro.
También existe un botón de exportar para la descarga en excel de los datos mostrados por pantalla.
Al pulsar sobre el icono de búsqueda, se abrirá una ventana dialog que contiene la información relativa a todos los managers actualmente activos.

## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| dialogSave | Elemento que determina la visibilidad de la ventana dialog de guardado | boolean | true/false | false
| dialogDelete | Elemento que determina la visibilidad de la ventana dialog de borrado | boolean | true/false | false
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del tipo de puesto a dar de alta, editar o dar de baja | Object | | {idEstadoOferta: -1, nombre: '', fechaAlta: 0, fechaBaja: null, fechaModi: 0, idCiaUsuarioAlta: '', idCiaUsuarioModi: ''} ,
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| defaultPosition | Elemento que recoge la información por defecto del estado de oferta| Object | | {idEstadoOferta: -1, nombre: '', fechaAlta: 0, fechaBaja: null, fechaModi: 0, idCiaUsuarioAlta: '', idCiaUsuarioModi: ''}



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
| retrieveEstadosOferta | Método que llama al servicio de recuperar estados de oferta. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| dischargeEstado | Método que llama al servicio de dar de baja un estado de oferta. Dependiendo del resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
| saveEstadoOferta | Método que llama al servicio de alta o de edición de un estado de oferta dependiendo de la opción seleccionada. Según el resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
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
|mounted| Evento que invoca al servicio de recuperación de estados de oferta ||