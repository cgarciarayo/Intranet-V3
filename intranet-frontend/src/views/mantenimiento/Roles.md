# Mantenimiento Puestos

Pantalla para la gestión del mantenimiento de roles

## Basic use

La pantalla de mantenimiento de roles carga sobre una tabla la información relativa a todos aquellos empleados que tengan más roles además del rol de usuario, mediante una invocación a un servicio rest.
Si aún no se ha cargado la información, aparecerá un elemento loading activo con un texto indicativo de que los datos se están cargando
Para cada registro obtenido, se mostrará la información del empleado imprescindible, esto es, su código de compañía, su nombre completo, los roles que tiene activos (exceptuando el de usuario) y un botón de edición de los roles del registro asociado.
También existe un botón de alta para la inclusión de roles a empleados y un campo de búsqueda que filtra en función del código de compañía o del nombre del empleado.
Al pulsar sobre el botón de alta se abrirá una nueva ventana dialog en la que únicamente se mostrará un select con los distintas opciones de roles existentes para su asignación al empleado (exceptuando la de usuario).
Seleccionando un rol, se cargará una tabla con todos aquellos empleados que no dispongan del rol marcado y un filtro de búsqueda para poder filtrar por el id de la compañía o nombre. Sobre esta tabla, podrán seleccionarse unos o varios empleados mediante un checkbox. Pulsando sobre el botón de guardar, se realizará una llamada a base de datos para agregar el rol deseado a los empleados seleccionados, mostrándose en una ventana de tipo SweetAlert el resultado de la inserción. Adicionalmente, sobre la tabla inicial se cargará la información actualizada de los empleados con sus roles.
Si se pulsa sobre el botón de edición de un registro, se abrirá una ventana dialog que contendrá en el título el nombre del empleado del que se editan los roles, y una serie de checkbox con los diferentes roles existentes (salvo usuario). Todos aquellos roles que ya posea el empleado estarán reflejados con la opción del checkbox correspondiente marcada.
Al seleccionarse los roles que se desean reasignar al usuario y guardar, se realizará una llamada a base datos para incluir y/o eliminar los roles deseados, cerrándose la ventana de dialog y mostrándose un SweetAlert con el resultado de la edición de roles. Adicionalmente, sobre la tabla inicial se cargará la información actualizada de los empleados con sus roles actualizados.



## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| elements | Elemento que recoge el listado de empleados y roles asociados para aquellos empleados que tienen más roles además del de empleado | Array | | vacío |
| assignElements | Elemento que recoge el listado de empleados resultante de la invocación al servicio que recupera aquellos empleados que no disponen del rol deseado | Array | | vacío |
| search | Elemento que recoge el contenido del campo de búsqueda de la tabla principal | String | | vacío
| assignSearch | Elemento que recoge el contenido del campo de búsqueda de la tabla de empleados de la ventana de asignación de roles | String | | vacío
| selectedRole | Elemento que recoge el valor del select del rol deseado para posteriormente hacer la búsqueda de empleados que no tienen dicho rol | String | | vacío
| selectedEmployees | Elemento que recoge el listado de empleados seleccionados de la tabla de asignación de rol a empleados | Array | | vacío |
| selectedCheckRoles | Elemento que recoge el listado de roles de un empleados procedente de la ventana dialog de edición de roles de un empleado | Array | | vacío |
| dialogAssignRoles | Elemento que determina la visibilidad de la ventana dialog de asignación de un rol a varios empleados | boolean | true/false | false
| dialogEditRoles | Elemento que determina la visibilidad de la ventana dialog de edición de roles de un empleado | boolean | true/false | false
| rolesEmpleados | Elemento que recoge el listado de id de los roles que pueden venir desde el back y el label para su traducción asociado | Array | | [{label: this.$t('lRoleAdmin'), idRol:1},{label: this.$t('lRoleAdminIQA'), idRol:2},{label: this.$t('lRoleComunicacion'), idRol:3},{label: this.$t('lRoleDirector'), idRol:4},{label: this.$t('lRoleJefeProyecto'), idRol:5},{label: this.$t('lRoleManager'), idRol:6},{label: this.$t('lRoleRespComercial'), idRol:7},{label: this.$t('lRoleValidador'), idRol:9}] |
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | Object | | {validations}
| footerProps | Elemento que contiene la personalización de los elementos del pie de la tabla | Object | | { 'items-per-page-text': this.$t('lRowsPerPage'), 'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }] }, |
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del puesto a dar de alta, editar o dar de baja | Object | | {id: -1, nombre: ''},
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla principal de empleados y roles asociados | Array | |vacío
| assignHeaders | Elemento que recoge la información relativa a las cabeceras de la tabla de la ventana dialog de asignación de roles a empleados | Array | |vacío


## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| editItem | Método que abre el dialog de edición de roles de un empelado y carga la información de los id de los roles del empleado para su visualización en pantalla | elemento seleccionado de la tabla
| saveAssignRoles | Método que recoge los idCia de los empleados seleccionados en el dialog de asignación de rol a empleados y llama al servicio correspondiente. Se cierra el dialog de asignación de roles y en función de si es correcta la respuesta del servicio o no, se carga un SweetAlert de respuesta ok o de error.  | |
| saveChecksRoles | Método que compara los valores de los roles de la ventana de edición de roles con los asignados al empleado, almacenando aquellos que tiene que insertar y aquellos que tiene que borrar. A continuación se llama a los servicios de asignación de roles y de borrado de roles para un empleado. Se cierra el dialog de edición de roles para un empleado y en función de si es correcta la respuesta de los servicios o no, se carga un SweetAlert de respuesta ok o de error. | |
| getRoles | Método que recupera todos los empleados que tengan roles asignados además del de usuario. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| returnEmpleadosForSelected | Método que recupera todos los empleados que no tengan asignado un determinado rol. Si el proceso es correcto carga la información o, en caso contrario, muestra un mensaje informativo. ||
| getAuthorities | Método auxiliar que devuelve un array con los nombres con labels de los roles a partir de los roles de los empleados obtenidos del empleado. ||
| transformData | Método auxiliar que transforma los datos obtenidos de la invocación de los empleados con sus roles en la pantalla inicial para facilitar su representación por pantalla. ||
| compare | Método auxiliar para comparar los roles que se han editado de un empleado con los originales para establecer qué roles se han de añadir y cuáles se han de borrar. ||
| toggleFilterCheckbox | Método que se activa al pulsar en el checkbox de filtro de puestos activos y llama al método que invoca la recuperación de puestos. ||
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showSuccessMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente ||
| showInfoMessage | Método que muestra el mensaje de alerta de que no se han producido cambios en los datos || |

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|pageTitle| Método que recupera el valor del título de la página |||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|mounted| Evento que invoca al servicio de recuperación de los empleados con sus roles asociados para todos aquellos empleados que tengan asignados más roles que el de usuario ||