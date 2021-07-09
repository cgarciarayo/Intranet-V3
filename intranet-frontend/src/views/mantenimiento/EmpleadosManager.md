# Mantenimiento Empleados de Manager

Pantalla para la gestión del mantenimiento de los empleados por manager

## Basic use

La pantalla de mantenimiento de empleados por manager carga sobre una tabla la información relativa a los empleados que 
tiene un manager. Los managers disponibles se pueden ver en un desplegable en el que se indica el idCia, el nombre, el
número de empleados asignados y la fecha de baja en caso de que la tenga. Cuando un empleado no tenga rol de manager, 
pero figure como manager de alguien, aparecerá en este desplegable con el texto en rojo, y no se le podrá asignar nuevos
empleados. Hay un checkbox para seleccionar si se quiere mostrar a los empleados que están dados de baja y que todavía 
figuran como manager de algún empleado activo. En este caso se muestra su fecha de baja y no se le puede asignar nuevos 
empleados.

Después de haber seleccionado los managers de los cuales queramos saber sus empleados, se debe pulsar el boton de buscar
y mediante una invocación a un servicio back. Si un manager no tiene empleados asignados, su tabla aparecerá vacia. Para
 cada registro obtenido, se mostrará una pestaña con titúlo del idEmpleadoCia del manager, su nombre y sus apellidos y 
por cada pestaña aparecerá una tabla con los empleados asociados, dónde aparecen el nombre, el idCiaEmpleado y el 
correo, además de un botón asociado al registro, que permite cambiar el mánager del empleado, por otro que tenga rol de 
manager y no sea el mismo. También existe un botón de exportar para la descarga en excel de los datos mostrados por 
pantalla.


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| assignHeaders| Headers para la tabla de asignar nuevos empleados a un manager |  Array | Valores de los campos
| dialogSave | Elemento que determina la visibilidad de la ventana dialog de guardado | boolean | true/false | false
| dialogDelete | Elemento que determina la visibilidad de la ventana dialog de borrado | boolean | true/false | false
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del tipo de puesto a dar de alta, editar o dar de baja | Object | | {idEstadoOferta: -1, nombre: '', fechaAlta: 0, fechaBaja: null, fechaModi: 0, idCiaUsuarioAlta: '', idCiaUsuarioModi: ''} ,
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| defaultPosition | Elemento que recoge la información por defecto del estado de oferta| Object | | {idEstadoOferta: -1, nombre: '', fechaAlta: 0, fechaBaja: null, fechaModi: 0, idCiaUsuarioAlta: '', idCiaUsuarioModi: ''}
| managerExsist| Booleano que permite la visibilidad de las tbalas con los empleados por manager| Boolean | true/false | false
|tab| Muestra las diferentes pestañas con los manager por empleados indicados|Objetct ||
|managersList| Elemento que recoge todos los managers actualmente activos | Array|| Vacío
|ManagerSelected|Elemento de todos los managers que escogemos para buscar los empleados relacionados con el |Array||Vacío
|menu| Lista con todos los id de los managers para buscar los empleados|Array||vacío
|elementsMap| Mapa con los empleados por manager, dónde la clave el el idCiaManager y el valor el empleado|Mapa||vacío
|dialogManager| Booleano que permite abrir el diálogo de managers para seleccionar los que queramos| Array||Vacío
|searchManager| Elemento que recoge el contenido del campo busqueda|String|| vacío
|dialog| Elemento que permite la visualización del dialogo para cambiar el manager de un empleado|Boolean | true/false | false
|filterActive| Booleano asignado al check que indica si se estan buscando solo a los managers activos o tambien a los dados de baja| Boolean | true/false | true
|dialogAssignEmployee2ManagerActive | Booleano para controlar si el modal con la tabla para asignar empleados a un manager se muestra o no| Boolean | true/false/ false
|assignSearch| String para almacenar el campo de busqueda de la tabla del modal de asignar | String | Caracteres | Vacio
|assignEmpleados| Lista con los empleados que se pueden asignar a un manager y que a su vez se muestra en la tabla de asignar nuevos empleados | Array de empleados| Vacio
|assignEmployeesButtonDisabled| Booleano para controlar si el boton de asignar nuevos empleados está habilitado o no, estando en false está activo| Boolean| true/false |false
|idCiaSelectedManager| Entero para almacenar el idCia del manager de la pestaña que está seleccionada| Integer |number|-1 
## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| editItem | Método que recupera el item seleccionado de la tabla y carga el dialog de alta/edición | elemento seleccionado de la tabla
| close | Método que cierra la ventana de dialog de alta/edición, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invoca al servicio de alta/edición y cierran la ventana dialog. | |
| getAllManagerList | Método que llama al servicio de recuperar los managers. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| searchEmployeesAssigned2Manager | Método que llama al servicio de obtención de los empleados en función de los idmanagers ||
| getEmployeesCanBeAssigned2Manager| Método que obtiene los empleados que se pueden asignar a un manager | idCiaEmpleado del manager
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showSuccessMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente || |
| Export | Método que descarga un excel con todos los empleados por manager || |
| checkIfCanAssingNewEmployee | Método que comprueba si el manager de la pestaña que está seleccionada actualmente cumple con los requisitos para poder asignarse nuevos empleados (que tenga rol de manager y este activo). Si se cumplen las condiciones el boton de asignar queda activo
| determineTextColor | Metodo que determina el color del texto de cada manager que aparece en el select, actualmente si el manager no tiene rol de manager, se devuelve el color rojo y si lo tiene se devuelve el color negro | Empleado


## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que se realice para cargar la ventana dialog de alta/modificación, recupera el título correspondiente a dicha acción.

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|mounted| Evento que invoca al servicio de recuperación de manager ||