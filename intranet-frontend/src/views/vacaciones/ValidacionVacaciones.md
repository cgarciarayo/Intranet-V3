# Validación de vacaciones por el responsable técnico

Vista de validación de vacaciones para el responsable técnico

## Basic use

Cuando se abre la ventana se cargan las validaciones pendientes de validar de aquellos empleados que forman parte del 
equipo de trabajo de alguno de los proyectos en los que el responsable técnico está asignado. Por cada solicitud de un
empleado, un responsable técnico solo tendrá que validar una vez independientemente del número de proyectos en los que
forma parte.

Cuando se accede a la opción de revisión aparece una tabla con los solapes de dias solicitados que pueda haber. Un
calendario para poder ver los dias solicitados por el empleado y poder comparar con los otros empleados de los equipos
de trabajo. Y un selector para elegir con que empleado comparar.

## Atributes
| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| `validacion` | Array que almacena los diccionarios con cada empleado y los datos de las solicitudes que tiene pendientes de validar el PL | Array | ValidacionesVacacionesGroupByEmpleadoDTO | [ ]
| `search` |  String que almacena lo introducido en el campo de búsqueda y se usa para filtrar por empleados | String | String | ''
| `vistaSolicitudes` | Booleano para mostrar u ocultar el listado de solicitudes | Booleano | true/false | true
| `vistaCalendario` | Booleano para mostrar u ocultar calendario de revisión | Booleano | true/false | false
| `currentIdSolicitud`| Almacena el id de la solicitud que se está revisando | Integer | Integer | -1
| `dialogLoadSpinner`| Para controlar si se muestra o no el spinner | Booleano | true/false | false
| `progressColor` | Para indicar el color del spinner | String | String que indique un color | 'blue'
| `calendarKey`| Key para el calendario. Al cambiarla se fuerza el renderizado del calendario | Integer | Integer | 0
| `dataSourceCalendar`| Array con los datos de los dias que hay que dibujar y que se le pasa al calendario | Array | Objetos con fechas y tipos de dia | []
| `calendarItemsList` | Array con datos del calendario con los dias de fiesta y dias future que después se deben dibujar | Array | Objetos fechas y tipos de dia | []
| `solapesList` | Array con las solicitudes que entran en conflicto con la actual, junto con los periodos | Array | ValidacionesVacacionesConflictoDTO | []
| `empleadosTW`| Array con los periodos solicitados por los demas miembros de los equipos de trabajo para poder comparar los dias solicitados | Array | ValidacionesVacacionesGroupByEmpleadoDTO | []
| `empleadoTWSeleccionado`| Variable que almacena el empleado del equipo de trabajo seleccionado | Diccionario | ValidacionesVacacionesGroupByEmpleadoDTO | null
| `empleadoSeleccionado` | Variable que almacena el código del empleado que hay seleccionado en el v-select| Integer | Integer | 0
| `empleadoComparadoAnterior` | Variable que almacena el código del empleado que fue seleccionado la vez anterior en el v-select| Integer | Integer | 0
| `footerProps`| Propiedades para el footer de las tablas | Diccionario | footerProps | Propiedades definidas en código
| `headers`| Configuración de las cabeceras para las tablas de la vista de solicitudes | Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código
| `headersSolape`| Configuración de las cabeceras para la tabla de solapes | Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código

## Methods
| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| `getValidations` | Método para obtener de back las validaciones que tiene pendientes el PL | vacío
| `reviewValidation` | Método para cambiar a la vista de revisión, ejecuta los métodos para obtener los datos a mostrar en el calendario | Un objeto con la solicitud a revisar
| `getSolicitudesTeamWork` | Cuando se inicia el proceso de revisión, se llama a esta función para obtener los dias solicitados por el resto de empleados de los equipos de trabajo | Vacío
| `confirmarAceptacion` | Método que es llamado cuando se pulsa el botón de validar. Muestra la ventana de aviso y si se confirma la operación llama a `validateSolicitud`| El objeto completo con la solicitud
| `confirmarRechazo` | Método que es llamado cuando se pulsa el botón de rechazar. Muestra la ventana de aviso y si se confirma se llama al método `rejectSolicitud`| El objeto completo con la solicitud
| `getFechaConFormato` | Método para obtener un string con una fecha en el formato utilizado en front a partir de una fecha dada| String o objeto date
| `searchFunction` | Método para implementar la funcionalidad de búsqueda en las listas. Si se le pasa el objeto don el empleado y sus solicitudes, comprueba el nombre del empleado y devuelve true o false para indicar si se debe o no mostrar al empleado| Diccionario con el empleado y sus solicitudes
| `validateSolicitud` | Método para enviar la respuesta a back y validar las vacaciones| El objeto con la solicitud de vacaciones
| `rejectSolicitud` | Método para enviar la respuesta a back y rechazar las vacaciones| El objeto con la solicitud de vacaciones
| `showDaysEmployeeTW` | Método para dibujar los dias del empleado seleccionado en el v-select | Objeto del empleado seleccionado
| `clearDaysEmpleadoTW` | Método que se ejecuta al eliminar al empleado seleccionado en el v-select para quitar sus dias del calendario | Vacío
| `setSolape` | Método para dibujar los dias de la solicitud seleccionada en la lista de solapes | Objeto de la solicitud
| `customDayRenderer` | Para personalizar el renderizado de dias en el calendario | Objeto dia, fecha
| `calculateWorkdaysBetweenDates` | Método para calcular dias laborables entre fechas | Fecha inicio, fecha fin
| `fetchVacationCalendar`| Para obtener los dias del calendario con los festivos, dias future y demás | Vacío
| `getSolape`| Para obtener los dias con solapes | Vacío
| `recargarVistaSolicitudes` | Método para volver a la vista de solicitudes | Vacío

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|`pageTitle`| Genera el título para la pagina| vacío
| `message`| Carga el mensaje del loas spiner | vacío