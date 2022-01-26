# Consulta Vacaciones Responsable Técnico

Vista de consulta de vacaciones por el responsable técnico

## Basic use

Desde esta pantalla se podrán consultar las vacaciones pedidas entre un rango de fechas, permitiendo filtrar entre empleados y proyectos.
Los filtros obligatorios serán las fechas de inicio y fin, y el estado de la petición, que por defecto será “todos”.

## Atributes
| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| `fechaInicio` |Guarda la fecha incio del filtro | String | String | ''
| `fechaFin` |Guarda la fecha fin del filtro | String | String | ''
| `modalInit` | Boolean que sirve para activar el modal de la fecha inicio| Boolean | Boolean | false
| `modalFin` | Boolean que sirve para activar el modal de la fecha fin| Boolean | Boolean | false
| `dialogEmpleadoSelector` |  Boolean que se activa cuando se deasea seleccionar un empleado| Boolean | Boolean | false
| `selectedEmpleados` |  Array que almacena los empleados seleccionados en el selector de empleados | Array | Array | []
| `selectedEmployeesIds`| Array que almacena los ids de empleados seleccionados en el selector de empleados| Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código
| `empleadosIdsYNombres`| Array que almacena los nombres de empleados seleccionados en el selector de empleados| Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código
| `userLoggedIn`| Array de objetos que almacena el usuario loggeado| Array | Array | Propiedades definidas en código
| `rolesEmployee`| Array de objetos que almacena los roles del empleado loggeado| Array | Array | Propiedades definidas en código
| `esAdmin`| Boolean que indica si el usuario tiene el rol de administrador | Boolean | Boolean | False
| `esRT`| Boolean que indica si el usuario tiene el rol de responsable técnico | Boolean | Boolean | False
| `dialogProyectoSelector`| Boolean que se activa cuando se deasea seleccionar un proyecto| Boolean | Boolean | false
| `proyectosIdsYNombres`| Array que almacena el identificador y el nombre de los proyectos seleccionados en el selector de proyectos| Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código
| `selectedProjectsIds`| Array que almacena los ids de los proyectos seleccionados en el selector de proyectos| Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código
| `selectedProjects`| Array que almacena los proyectos seleccionados en el selector de empleados| Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código
| `empleadosVacaciones` |  Array que guarda la información con los empleados y sus vacaciones | Array | Array | null
| `search` |  String que almacena lo introducido en el campo de búsqueda y se usa para filtrar por empleados | String | String | ''
| `employeesSelected` |  Boolean para saber si se ha realizado la búsqueda y mostrar la tabla | Boolean | Boolean | false
| `selectEstado` | String que almacena el nombre del estado | String | String | ' '
| `estadosVacaciones` |  Array con los psibles valores del estado | Array | Array | estadosVacaciones
| `estadosArray` |  Array con los nombres de los estados | Array | Array |   ESTADO_PENDIENTE, ESTADO_CANCELADA, ESTADO_VALIDADA, ESTADO_RECHAZADA, ESTADO_DISFRUTADA, ESTADO_DISFRUTADA_PENDIENTE
| `footerProps` |  Propiedades para el footer de las tablas | Diccionario | footerProps | Propiedades definidas en código
| `dialogLoadSpinner` |  Boolean que sirve para activar el modal LoadSpinner | Boolean | Boolean | false
| `message` |  String que lleva el mensaje del modal LoadSpinner | String | String | ''
| `progressColor` | Color del circulo de carga del modal LoadSpinner | String | String | blue

## Methods
| Method Name | Description | Parameters |
| ----------:| :------------| ---------:|
|`saveEmpleadoSelector`| Método para guardar los empleados seleccionados en el selector de empleados | empleados
|`saveProyectoSelector`| Método para guardar los proyectos seleccionados en el selector de proyectos | proyectos
|`openDialogEmpleados`| Método para abrir el modal del selector de empleados | vacío
|`searchVacations`| Método para obtener de las vacaciones de los empleados seleccionados | vacío
|`confirmExport`| Método para confirmar la acción de exportar a excel| vacío
|`clearLists`| Método para vaciar las listas de empleados y proyectos | vacío
|`exportConsulta`| Método que exporta a excel la tabla con los datos de las vacaciones de los empleados seleccionados | vacío
|`getUserLogged`| Método para obtener el usuario loggeado | vacío
|`checkRolUsser`| Método para comprobar los roles que tiene el usuario loggeado | vacío


## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:|
|`pageTitle`| Título de la vista | vacío
|`headersFinal`| Cabeceras de la tabla| vacío
|`listaFinal`| Formato de los elementos de la tabla | vacío


## Mounted

| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:|

## BeforeDestroy

| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:|

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:|
