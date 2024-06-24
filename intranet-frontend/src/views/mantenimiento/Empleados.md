# Mantenimiento: Empleados

Pantalla para la gestión de los empleados de la compañía

## Basic use

La pantalla de **Empleados** carga la lista de empleados activos o todos los que han trabajado en la empresa; según se filtre. 

Mientras se está cargando el contenido, se mostrará una animación de carga que terminará una vez haya obtenido la lista con los elementos.

El campo de búsqueda permite filtrar los elementos que se muestran en la tabla, ya sea por su idCia, nombre o apellidos.

El botón de alta nos permitirá añadir un nuevo Empleado. Al pulsarlo, nos abrirá una ventana con el formulario necesario para el alta.  En este formulario contaremos con un botón de cancelar, por si queremos cancelar el alta; y el botón de guardar, que tras una validación previa, mandará los datos del formulario para que sean guardados en la base de datos.

Esta validación comprobará que se han rellenado todos los campos que están marcados como requeridos, no permitiendo guardar el empleado si esto no se cumple.


Cada Empleado se compone de los siguientes campos:
- **idCiaEmpleado**: id del empleado en la empresa (requerido)
- **tarjeta**: código de la tarjeta de acceso a la empresa
- **accesoCPD**: booleano que indica si el empleado tiene acceso al CPD
- **accesoAlmacen**: booleano que indica si el empleado tiene acceso al almacén
- **horasSemanales**: número de horas que trabaja a la semana (requerido)
- **fechaAltaCia**: fecha de alta en la compañía (requerido)
- **fechaBajaCia**: fecha de baja en la compañía
- **nombre**: nombre del empleado (requerido)
- **primerApellido**: primer apellido del empleado (requerido)
- **segundoApellido**: segundo Apellido del empleado
- **email**: email del empleado (requerido)
- **idPuesto**: id del puesto del empleado (requerido)
- **idOficina**: id de la oficina en la que trabaja (requerido)
- **cuentaBancaria**: número de cuenta (esta cuenta se guarda encriptada cuando el empleado solicita un cambio de cuenta y desde el mantenimiento de empleados solo puede ser consultada, no se puede editar)
- **excluidoNotificaciones**: indica si el empleado está excluido de las notificaciones de la intranet
- **diasVacacionesPasado**: días de vacaciones pendientes del año anterior
- **diasVacaciones**: días de vacaciones pendientes del año en curso
- **diasVacacionesFuturo**: días de vacaciones que se cargarán a futuro
- **idCiaManager**: idCia del manager del empleado (requerido)

Al final de cada fila hay un icono que realiza la función de botón para editar el empleado.

- :fa-pencil: : abre ventana con el formulario para editar los campos de los que se compone el empleado.

Con el resultado de cada acción (alta o modificación) se mostrará un mensaje indicando si el proceso se ha completado correctamente o, por el contrario, se ha producido un error.



## Attributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| bankAccountNumberIsEmpty | boolean que indica si el número de cuenta está vacío | boolean | true/false | true
| decryptedActualBankAccountSliced | Elemento que almacena la cuenta bancaria desencriptada separada por grupos de dígitos | String | | vacío
| dialog | boolean que indica cuando se debe mostrar/ocultar el diálogo de alta/edición de un empleado | boolean | true/false | false |
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del documento a dar de alta, editar o dar de baja | Object | | vacío
| employees | Elemento que recoge la lista de empleados según el filtro aplicado | Object | | vacío
| encryptedActualBankAccount | Elemento que recoge el número de cuenta del empleado encriptado | String | | vacío
| decryptedActualBankAccount | Elemento que recoge el número de cuenta del empleado desencriptado | String | | vacío
| filterActive | boolean que indica si se deben mostrar todos los empleados o solo los activos | boolean | true/false | true
| footerProps | Elemento que recoge la configuración del footer de la tabla que muestra  el listado de documentos | Object | | vacío |
| futureHolidaysDaysTitle | Elemento que recoge el título del campo "diasVacacionesFuturo" tras calcular el año que corresponde | String | | vacío |
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| holidaysDaysTitle | Elemento que recoge el título del campo "diasVacaciones" tras calcular el año que corresponde | String | | vacío |
| idCiaEditable | boolean que indica si el idCia del empleado es editable ("true" para alta y "false" para edición) | boolean | true/false | true
| isEditEmployee | boolean que indica si va a dar de alta un nuevo empleado o va a modificarse. Si es un alta nueva, se ocultan los contadores de vacaciones a pasado y futuro; si es una modificación, se mostrarán dichos contadores | boolean | true/false | true
| managers | Elemento que recoge los empleados que son managers | Array | |vacío
| offices | Elemento que recoge las oficinas en las que puede trabajar un empleado | Array | |vacío
| pastHolidaysDaysTitle | Elemento que recoge el título del campo "diasVacacionesPasado" tras calcular el año que corresponde | String | | vacío |
| positions | Elemento que recoge los puestos que puede tener un empleado | Array | |vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| checksCPDAlmacenDisabled | Elemento que almacena si los checks de acceso CPD y acceso Almacén están deshabilitados o no (lo están solo si esta seleccionada la oficina de Madrid) | boolean | true/false | true
| isEditable | Boolean que indica si los campos del componente hijo son editables | boolean | true/false      | true    |
| componentKey | Clave para forzar la renderización del componente hijo | int     | number| 0|
| fechaAltaCia | La fecha de alta del empleado  




## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getEmployees | Método que obtiene la lista de empleados ||
| getManagers | Método para obtener la lista de managers ||
| getActualAccount | Método que obtiene la cuenta actual del empleado (si ha sido cambiada desde "solicitud cambio cuenta bancaria") | Objeto con los datos recogidos en el formulario
| getPositions | Método que obtiene los puestos ||
| getOffices | Método que obtiene la oficinas ||
| getHolidaysTitles | Método para mandar la información recogida en el formulario para dar  de alta un empleado | Objeto con los datos del empleado |
| onCopy | Método que lanza una alerta indicando el número de cuentas que se ha copiado en el portapapeles| número de cuenta |
| onError | Método que lanza una alerta si ocurre un error al copiar el número de cuenta | |
| splitAccountParts | Método que divide el número de cuenta en grupos de dígitos | número de cuenta |
| actionSelection | Método que llama los métodos de alta o modificación según la acción que se desea realizar | Objeto con los datos recogidos en el formulario |
| toggleFilterCheckbox | Método que obtiene la lista de empleados según el valor de "filterActive" | Objeto con los datos del documento |
| editItem | Método que recoge la información del empleado a editar | Objeto con los datos del empleado |
| newEmployee | Método para dar de alta un empleado | Objeto con los datos del empleado |
| updateEmployee | Método para actualizar los datos de un empleado | Objeto con los datos del empleado |
| onChangeOffice | Método que es llamado cuando se cambia el campo de Oficina en el modal para dar de alta o editar empleado. Sirve para decidir si se dejan activos los check de acceso almacén y CPD o no|
| forceRerender | Método que incrementa la clave del componente para forzar una nueva renderización del componente hijo. | |
| handleFechaAltaCiaUpdate | Método que maneja el evento `update-fecha-alta-cia` para actualizar `fechaAltaCia` en el estado del componente padre. | `newDate`: la nueva fecha de alta |
| updateEditability | Método que determina si `isEditable` debe ser `true` o `false` basándose en la fecha de alta `fechaAltaCia`. | `fechaAltaCia`: fecha de alta del empleado |
| calculaDiasVacaciones   | Calcula el número de días de vacaciones basado en la fecha de alta          | `nuevaFechaAlta`: fecha de alta del empleado |
| getDayOfYear            | Devuelve el día del año de la fecha proporcionada    

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que (alta/modificación), recupera el título correspondiente a dicha acción.|editedIndex, título para alta, título para modificación|
|pageTitle| Método que obtiene el título de la pantalla de empleados|||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:|
|mounted| Evento que llama la función para listar los empleados, obtener los managers, obtener los puestos y obtener las oficinas | filterActive (Lista empleados)|