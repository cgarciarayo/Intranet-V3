# Validación de vacaciones por el manager

Vista de validación de vacaciones para el manager

## Basic use

Cuando se abre la ventana se cargan las validaciones pendientes de validar de aquellos empleados que tiene asignados
el manager que abre la ventana. Si un administrador la abre pero no es manager de nadie, no verá nada.

## Atributes
| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| `validacionManager` | Array que almacena los diccionarios con cada empleado y los datos de las solicitudes que tiene pendientes de validar por el manager| Array | ValidacionesVacacionesGroupByEmpleadoDTO | [ ]
| `search` |  String que almacena lo introducido en el campo de búsqueda y se usa para filtrar por empleados | String | String | ''

| `footerProps`| Propiedades para el footer de las tablas | Diccionario | footerProps | Propiedades definidas en código
| `headers`| Configuración de las cabeceras para las tablas | Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código

## Methods
| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|`getValidations`| Método para obtener de back las validaciones que tiene pendientes el manager | vacío
|`confirmarAceptacion`| Método que es llamado cuando se pulsa el botón de validar. Muestra la ventana de aviso y si se confirma la operación llama a `validateSolicitud`| El objeto completo con la solicitud
|`confirmarRechazo`| Método que es llamado cuando se pulsa el botón de rechazar. Muestra la ventana de aviso y si se confirma se llama al método `rejectSolicitud`| El objeto completo con la solicitud
|`getFechaConFormato`| Método para obtener un string con una fecha en el formato utilizado en front a partir de una fecha dada| String o objeto date
|`searchFunction`| Método para implementar la funcionalidad de búsqueda en las listas. Si se le pasa el objeto don el empleado y sus solicitudes, comprueba el nombre del empleado y devuelve true o false para indicar si se debe o no mostrar al empleado| Diccionario con el empleado y sus solicitudes 
|`validateSolicitud`| Método para enviar la respuesta a back y validar las vacaciones| El objeto con la solicitud de vacaciones
|`rejectSolicitud`| Método para enviar la respuesta a back y rechazar las vacaciones| El objeto con la solicitud de vacaciones


## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|`pageTitle`| Genera el título para la pagina| vacío
