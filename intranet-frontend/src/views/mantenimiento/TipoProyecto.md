# Mantenimiento Puestos

Pantalla para la gestión del mantenimiento de tipo de proyectos

## Basic use

La pantalla de mantenimiento de tipo de proyecto carga sobre una tabla la información relativa a los tipos de proyectos existente, que se obtiene de una invocación a un servicio back.
Si aún no se ha cargado la información, aparecerá un elemento loading activo con un texto indicativo de que los datos se están cargando.
Para cada registro obtenido, se mostrará únicamente el nombre del tipo de proyecto y adicionalmente, se incluye sobre cada fila unos botones asociados al registro, que permiten realizar acciones de modificación o de baja del registro.
Sobre estos botones se hace una primera evaluación a partir de la información del tipo de proyecto. En caso de que exista una fecha de baja, se desactivarán y se cambiará su color.
También existe un campo de búsqueda que filtrar en la tabla por el nombre del tipo de proyecto, un botón de tipo checkbox para realizar un filtro y mostrar los tipos de proyecto activos o todos los almacenados, y un botón de alta para la inclusión de un nuevo tipo de proyecto.
También existe un botón de alta para la inclusión de un nuevo registro en la tabla y un campo de búsqueda que filtra por descripción de tipo de proyecto.
Al pulsar sobre el botón de alta o sobre el botón de edición de un registro, se abrirá una ventana dialog que contiene la información relativa a los campos de descripción del tipo de proyecto (o se encontrarán vacíos para el alta). Al pulsar sobre el botón de Guardar, se realizará una validación del campo Nombre (campo requerido y no vacío).
El botón de baja de un determinado registro carga una ventana de tipo SweetAlert pidiendo confirmación de la acción.
En los tres casos (alta, modificación, y baja) se realiza una invocación al servicio back pertinente, almacenándose en base de datos el resultado de la acción solicitada. El usuario verá mediante una ventana emergente de tipo SweetAlert el resultado de la ejecución correcta o incorrecta del proceso. Del mismo modo, se actualizará el contenido de la tabla.



## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| filterActive | Elemento que recoge el estado del checkbox para filtrar las unidades de ejecución | true/false | | true |
| elements | Elemento que recoge el listado de tipo de proyectos resultante de la invocación al servicio de tipoProyectos | Array | | vacío |
| dialogSave | Elemento que determina la visibilidad de la ventana dialog de guardado | boolean | true/false | false
| dialogDelete | Elemento que determina la visibilidad de la ventana dialog de borrado | boolean | true/false | false
|footerProps| Elemento que determina las propiedades del footer de la tabla de tipos de proyectos (opciones de cuantas filas mostrar) | Object | | { 'items-per-page-text': this.$t('lRowsPerPage'), 'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]}
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedProjectType | Elemento que recoge la información del tipo de proyecto a dar de alta, editar o dar de baja | Object | | { idTipoProyecto: -1, nombre: '', fechaAlta: 0, fechaBaja: null, fechaModificacion: 0, idCiaUsuarioAlta: 0, idCiaUsuarioModificacion: 0, idCiaUsuarioBaja: 0 },
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| defaultProjectType | Elemento que recoge la información por defecto del tipo de proyecto | Object || { idTipoProyecto: -1, nombre: '', fechaAlta: 0, fechaBaja: null, fechaModificacion: 0, idCiaUsuarioAlta: 0, idCiaUsuarioModificacion: 0, idCiaUsuarioBaja: 0 }



## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| addItem | Método que llama a edit pasándole el editedProjectType vacío / por defecto ||
| editItem | Método que recupera el item seleccionado de la tabla y carga el dialog de alta/edición | elemento seleccionado de la tabla
| deleteItem | Método que recupera el item seleccionado de la tabla y carga el dialog de baja | elemento seleccionado de la tabla | |
| close | Método que cierra la ventana de dialog de alta/edición, carga en el editedProjectType el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| closeDelete | Método que cierra la ventana de dialog de baja, carga en el editedProjectType el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| deleteItemConfirm | Método que llama al método que invoca al servicio para dar de baja el tipo de puesto y al de cerrar la ventana de dialog de baja. | |
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invoca al servicio de alta/edición y cierran la ventana dialog. | |
| getProjectTypes | Método que llama al servicio de recuperar tipos de proyectos. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| deleteProjectType | Método que llama al servicio de dar de baja un tipo de proyecto. Dependiendo del resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
| sendProjectType | Método que llama al servicio de alta o de edición de untipo de proyecto dependiendo de la opción seleccionada. Según el resultado del proceso, se mostrará un mensaje de operación correcta o de error . ||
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
|mounted| Evento que invoca al servicio de recuperación de tipos de proyectos ||