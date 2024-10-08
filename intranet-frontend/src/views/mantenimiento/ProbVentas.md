# Mantenimiento Probabilidades Venta

Pantalla para la gestión del mantenimiento de Probabilidades Venta

## Basic use

La pantalla de mantenimiento de probabilidad de ventas carga sobre una tabla la información relativa a los probabilidades de ventass existente, que se obtiene de una invocación a un servicio back.
Si aún no se ha cargado la información, aparecerá un elemento loading activo con un texto indicativo de que los datos se están cargando.
Para cada registro obtenido, se mostrará únicamente la probabilidad de la probabilidad de ventas y adicionalmente, se incluye sobre cada fila unos botones asociados al registro, que permiten realizar acciones de modificación o de baja del registro.
Sobre estos botones se hace una primera evaluación a partir de la información del probabilidad de ventas. En caso de que exista una fecha de baja, se desactivarán y se cambiará su color.
También existe un campo de búsqueda que filtrar en la tabla por el nombre del probabilidad de ventas, un botón de tipo checkbox para realizar un filtro y mostrar los probabilidades de ventas activos o todos los almacenados, y un botón de alta para la inclusión de una nueva probabilidad de ventas.
También existe un botón de alta para la inclusión de un nuevo registro en la tabla y un campo de búsqueda que filtra por la probabilidad.
Al pulsar sobre el botón de alta o sobre el botón de edición de un registro, se abrirá una ventana dialog que contiene la información relativa al campo de probabilidad(o se encontrarán vacíos para el alta). Al pulsar sobre el botón de Guardar, se realizará una validación del campo Probabilidad (campo requerido, no vacío y que sea un numero con un porcentaje).
El botón de baja de un determinado registro carga una ventana de tipo SweetAlert pidiendo confirmación de la acción.
En los tres casos (alta, modificación, y baja) se realiza una invocación al servicio back pertinente, almacenándose en base de datos el resultado de la acción solicitada. El usuario verá mediante una ventana emergente de tipo SweetAlert el resultado de la ejecución correcta o incorrecta del proceso. Del mismo modo, se actualizará el contenido de la tabla.



## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| filterActive | Elemento que recoge el estado del checkbox para filtrar las probabilidades de ventas | true/false | | true |
| elements | Elemento que recoge el listado de probabilidad de ventas resultante de la invocación al servicio de tipoProyectos | Array | | vacío |
| dialogSave | Elemento que determina la visibilidad de la ventana dialog de guardado | boolean | true/false | false
| dialogDelete | Elemento que determina la visibilidad de la ventana dialog de borrado | boolean | true/false | false
|footerProps| Elemento que determina las propiedades del footer de la tabla de probabilidades de ventas (opciones de cuantas filas mostrar) | Object | | { 'items-per-page-text': this.$t('lRowsPerPage'), 'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]}
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedProbVentas | Elemento que recoge la información del probabilidad de ventas a dar de alta, editar o dar de baja | Object | | editedProbVentas: { idProbabilidadesVentas: -1, probabilidad: '', fechaAlta: 0, fechaBaja: null, fechaModificacion: 0, idCiaUsuarioAlta: 0, idCiaUsuarioModificacion: 0, idCiaUsuarioBaja: 0 }
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| defaultProbVentas | Elemento que recoge la información por defecto del probabilidad de ventas | Object || defaultProbventas: { idProbabilidadesVentas: -1, probabilidad: '', fechaAlta: 0, fechaBaja: null, fechaModificacion: 0, idCiaUsuarioAlta: 0, idCiaUsuarioModificacion: 0, idCiaUsuarioBaja: 0 }



## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| addItem | Método que llama a edit pasándole el editedProbVentas vacío / por defecto ||
| editItem | Método que recupera el item seleccionado de la tabla y carga el dialog de alta/edición | elemento seleccionado de la tabla
| deleteItem | Método que recupera el item seleccionado de la tabla y carga el dialog de baja | elemento seleccionado de la tabla | |
| close | Método que cierra la ventana de dialog de alta/edición, carga en el editedProbVentas el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| closeDelete | Método que cierra la ventana de dialog de baja, carga en el editedProbVentas el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| deleteItemConfirm | Método que llama al método que invoca al servicio para dar de baja el tipo de puesto y al de cerrar la ventana de dialog de baja. | |
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invoca al servicio de alta/edición y cierran la ventana dialog. | |
| getAllProjectTypes | Método que llama al servicio de recuperar probabilidades de ventass. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| deleteProjectType | Método que llama al servicio de dar de baja un probabilidad de ventas. Dependiendo del resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
| sendProjectType | Método que llama al servicio de alta o de edición de una probabilidad de ventas dependiendo de la opción seleccionada. Según el resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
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
|mounted| Evento que invoca al servicio de recuperación de probabilidades de ventass ||