# Mantenimiento Clientes

Pantalla para la gestión del mantenimiento de Clientes

## Basic use

La pantalla de mantenimiento Clientes carga sobre una tabla la información relativa a los Clientes existentes, que se obtiene de una invocación al servicio de back.
Si aún no se ha cargado la información, aparecerá un elemento loading activo con un texto indicativo de que los datos se están cargando
Para cada registro obtenido, se mostrará el nombre, sector, tipo de cliente y empleado TAM/SDM al que esta asociado, adicionalmente, se incluye sobre cada fila unos botones asociados al registro, que permiten realizar acciones de modificación (O ver mas informacion del Cliente)
Existe un botón de alta para la inclusión de un nuevo registro en la tabla y un campo de búsqueda que filtra por los campos que se muestran en las columnas.
Al pulsar sobre el botón de alta o sobre el botón de edición de un registro, se abrirá una ventana dialog que contiene la información relativa a los campos del Cliente (o se encontrarán vacíos para el alta). Al pulsar sobre el botón de Guardar, se realizará una validación del campo nombre (campo requerido y no vacío).
En ambos casos (alta y modificación) se realiza una invocación al servicio back pertinente, almacenándose en base de datos el resultado de la acción solicitada. El usuario verá mediante una ventana emergente de tipo SweetAlert el rseultado de la ejecución correcta o incorrecta del proceso. Del mismo modo, se actualizará el contenido de la tabla.



## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| elements | Elemento que recoge el listado de Clientes resultante de la invocación al servicio de Clientes | Array | | vacío |
| sectores | Elemento que recoge el listado de Sectores resultante de la invocación al servicio de Sectores | Array | | vacío |
| paises | Elemento que recoge el listado de Paises resultante de la invocación al servicio de Clientes | Array | | vacío |
| provincias | Elemento que recoge el listado de Provincias resultante de la invocación al servicio de Clientes | Array | | vacío |
| tiposCliente | Elemento que recoge el listado de tiposCliente resultante de la invocación al servicio de tiposCliente | Array | | vacío |
| dialogSave | Elemento que determina la visibilidad de la ventana dialog de guardado | boolean | true/false | false
| dialogEmpleadoSelectorByPuesto | Elemento que determina la visibilidad de la ventana dialog de seleccion de empleado TAM/SDM | boolean | true/false | false
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del Cliente a dar de alta, editar o dar de baja | Object | | { idCliente: -1, nombre: '', cif: '', ...},
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| defaultContact | Elemento que recoge la información por defecto del Cliente | Object || { idCliente: -1, nombre: '', cif: '', ...}



## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| addItem | Método que llama a edit pasándole el editedItem vacío / por defecto ||
| editItem | Método que recupera el item seleccionado de la tabla y carga el dialog de alta/edición | elemento seleccionado de la tabla
| close | Método que cierra la ventana de dialog, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| cancelEmpleadoSelector | Método que cierra la ventana de dialog de seleccion de empleado TAM| |
| saveEmpleadoSelector | Método que cierra la ventana de dialog, carga en el campo email de editedItem el email del empleado TAM seleccionado, en caso de no haber seleccionado un empleado TAM, el campo email de editedItem se establece a su valor por defecto (null) | |
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invoca al servicio de alta/edición y cierran la ventana dialog. | |
| retrieveClientes | Método que llama al servicio de obtener listado de Clientes. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| retrieveSectores | Método que llama al servicio de obtener listado de Sectores. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| retrieveTiposCliente | Método que llama al servicio de obtener listado de TiposCliente. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| retrieveUbicaciones | Método que llama al servicio de obtener listado de paises y provincias. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| saveCliente | Método que llama a los servicios de alta o edicion de Cliente segun la operacion seleccionada, mostrara mensaje de exito en caso de que la operacion de alta/edicion sea exitosa o un mensaje de error en caso contrario | editedItem |
| validate | Método que valida el formulario ||
| clearValidations | Método que elimina las validaciones del formulario ||
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showSuccessMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente || |

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que se realice para cargar la ventana dialog de alta/modificación, recupera el título correspondiente a dicha acción.|||
|pageTitle| Metodo que carga el titulo de la pagina de mantenimiento clientes|||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|created| Evento que invoca a los servicios de obtencion de listados de clientes, sectores y tipos cliente ||