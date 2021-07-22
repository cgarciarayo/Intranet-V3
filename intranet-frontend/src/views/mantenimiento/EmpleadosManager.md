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

Después de haber seleccionado los managers de los cuales queramos saber sus empleados, se debe pulsar el botón de buscar
y mediante una invocación a un servicio back. Si un manager no tiene empleados asignados, su tabla aparecerá vacía. Para
 cada registro obtenido, se mostrará una pestaña con título del idEmpleadoCia del manager, su nombre y sus apellidos. 
Por cada pestaña se muestra primero la fechaBajaCia del manager si la tiene asignada y un botón para asignarle nuevos 
empleados. Después aparecerá una tabla con los empleados asociados, dónde aparecen el nombre, el idCiaEmpleado y el 
correo, además de un botón asociado al registro, que permite cambiar el mánager del empleado, por otro que tenga rol de 
manager y no sea el mismo.

El botón para asignar nuevos empleados al manager abre un modal con una tabla con los empleados que se le pueden asignar.
Para asignarlos simplemente se marcan los check y se confirma la operación con el botón aceptar que hay debajo de la 
tabla.

También existe un botón de exportar para la descarga en excel de los datos mostrados por 
pantalla.


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| assignHeaders| Headers para la tabla de asignar nuevos empleados a un manager |  Array | Valores de los campos
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
|assignSearch| String para almacenar el campo de búsqueda de la tabla del modal de asignar | String | Caracteres | Vacío
|empleadoSearch| String para almacenar el campo de búsqueda de las tablas con los empleados asignados a cada manager | String | Caracteres | Vacio
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del tipo de puesto a dar de alta, editar o dar de baja | Object | | {idEstadoOferta: -1, nombre: '', fechaAlta: 0, fechaBaja: null, fechaModi: 0, idCiaUsuarioAlta: '', idCiaUsuarioModi: ''} ,
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| assignHeaders| Elemento que contiene la información necesaria para las cabeceras de la tabla que se utiliza para asignar empelados a un manager | Array | Configuraciones de cabeceras | Contiene la configuración necesaria |
|selectManagersHeaders| Elemento que contiene la información necesaria para las cabeceras de la tabla que se utiliza para asignar empelados a un manager | Array | Configuraciones de cabeceras | Contiene la configuración necesaria |
| managerExist| Booleano que permite la visibilidad de las tbalas con los empleados por manager| Boolean | true/false | false
|tab| Muestra las diferentes pestañas con los manager por empleados indicados|Objetct ||
|managersList| Elemento que recoge todos los managers actualmente activos | Array|| Vacío
|managerSelected|Elemento de todos los managers que escogemos para buscar los empleados relacionados con el |Array||Vacío
|allAssignableManagers| Elemento que contiene una lista con los managers que se pueden asignar a un empleado en concreto. Se utiliza para cargar la lista de managers en el modal para editar el manager asignado de un empleado| Array | Array de objetos tipo empleado| []
|menu| Array con todos los id de los managers para buscar los empleados|Array||vacío
|empleadosForEachManager| Array que contiene a su ve un array para cada uno de los managers seleccionados con los empleados que tiene a cargo| Array | Array con arrays de empleados | []
|selectedEmployees| Array con los empleados seleccionados en la tabla del modal para asignar empleados a un manager | Array | Array de empleados | []
|dialogEditManager| Booleano que activa la visualización del dialogo para cambiar el manager de un empleado| Boolean | true/false | false
| managers2Export | Array con los idCiaEmpleado de los managers seleccionados para exportar sus datos | Array | Números enteros | []
|filterActive| Booleano asignado al check que indica si se están buscando solo a los managers activos o también a los dados de baja| Boolean | true/false | true
|dialogAssignEmployee2ManagerActive | Booleano para controlar si el modal con la tabla para asignar empleados a un manager se muestra o no| Boolean | true/false/ false
|assignEmpleados| Array con los empleados que se pueden asignar a un manager y que a su vez se muestra en la tabla de asignar nuevos empleados | Array de empleados| Vacio
|assignEmployeesButtonDisabled| Booleano para controlar si el botón de asignar nuevos empleados está habilitado o no, estando en false está activo| Boolean| true/false |false
|idCiaSelectedManager| Entero para almacenar el idCia del manager de la pestaña que está seleccionada| Integer |number|-1 
## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| editItem | Método que recupera el item seleccionado de la tabla y carga el dialog de alta/edición | elemento seleccionado de la tabla
| close | Método que cierra la ventana de dialog de alta/edición, carga en el editedItem el parámetro por defecto y resetea las validaciones que se hubieran hecho | |
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invoca al servicio de alta/edición y cierran la ventana dialog. | |
| getAllManagerList | Método que llama al servicio de recuperar los managers. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| searchEmployeesAssigned2Manager | Método que llama al servicio de obtención de los empleados en función de los idmanagers ||
| getEmployeesCanBeAssigned2Manager| Método que obtiene los empleados que se pueden asignar a un manager a partir del idCiaEmpleado del manager | Integer|
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showSuccessMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente || |
| Export | Método que descarga un excel con todos los empleados por manager || |
| checkIfCanAssignNewEmployee | Método que comprueba si el manager de la pestaña que está seleccionada actualmente cumple con los requisitos para poder asignarse nuevos empleados (que tenga rol de manager y este activo). Si se cumplen las condiciones el boton de asignar queda activo
| saveAssignEmployees | Método para guardar los datos de los empleados que se han asignado a un manager a traves del modal para asignar empleados| | |
| determineTextColor | Método que determina el color del texto de cada manager que aparece en el select, actualmente si el manager no tiene rol de manager, se devuelve el color rojo y si lo tiene se devuelve el color negro | Empleado
| toggleFilterCheckbox | Método al que se llama cuando se cambia el estado del checkbox de mostrar solo managers activos. Refresca el contenido del desplegable y también las pestañas| |
| getFechaBajaCiaManagerById| Método para obtener la fechaBajaCia de un manager que este en managersList a partir de su idCia| Integer
| setAssignableManagersForEmpleado| Método que establece en allAssignableManagers todos los managers que se pueden asignar a un empleado. Estos datos se muestran en el modal de cambiar el manager a un empleado| empleado
| determineTextColor | Método que decide que texto mostrar en los tooltips del desplegable a partir de un objeto empleado| empleado
| determineTooltipTextForSelect | Método que decide el texto a mostrar en los tooltip de la tabla de selección de managers a partir de un objeto empleado| empleado
| confirmSelectedManagers| Método que es llamado cuando se pulsa el botón de aceptar en el modal de selección de managers | | 
| cancelSelectedManager | Método que es llamado cuando se pulsa el botón de cancelar en el modal de selección de managers | | 
| getDateInCorrectFormat | Método que devuelve una fecha en el formato que se utiliza en front a partir de una fecha del formato de MySql | String |
| toggleSelectAllItemsInManagerTable | Método que es llamado cuando se pulsa en la tabla de selección de managers el checkbox de seleccionar todo. Al llamar a la función se seleccionan o deseleccionan todos los elementos de la tabla| {items:array, value:boolean}
| toggleSelectAllItemsInAssignTable | Método que es llamado cuando se pulsa en la tabla de asignación de empleados el checkbox de seleccionar todo. Al llamar a la función se seleccionan o deseleccionan todos los elementos de la tabla| {items:array, value:boolean}

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que se realice para cargar la ventana dialog de alta/modificación, recupera el título correspondiente a dicha acción.

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|mounted| Evento que invoca al servicio de recuperación de manager ||