# Validación de vacaciones por RRHH

Vista de validación de vacaciones para Recursos Humanos

## Basic use

Cuando se abre la ventana aparecen divididas por pestañas las diferentes solicitudes de vacaciones según el estado.

## Atributes
| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| `validacionRRHH` | Array que almacena los diccionarios con cada empleado y los datos de las solicitudes que tiene pendientes de validar por recursos humanos| Array | ValidacionesVacacionesDTO | [ ]
| `disfrutadas` | Array que almacena los diccionarios con cada empleado y los datos de las solicitudes disfrutadas| Array | ValidacionesVacacionesDTO | [ ]
| `validadas` | Array que almacena los diccionarios con cada empleado y los datos de las solicitudes validadas| Array | ValidacionesVacacionesDTO | [ ]
| `validacionPLandManager` | Array que almacena los diccionarios con cada empleado y los datos de las solicitudes que tiene pendientes de validar por el manager o el project leader | Array | ValidacionesVacacionesDTO | [ ]
| `loading` |  Boolean que se activa cuando se están recogiendo los datos de back | Boolean | Boolean | false
| `search` |  String que almacena lo introducido en el campo de búsqueda y se usa para filtrar por empleados | String | String | ''
| `footerProps`| Propiedades para el footer de las tablas | Diccionario | footerProps | Propiedades definidas en código
| `headers`| Configuración de las cabeceras para las tablas | Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código
| `rules` |  String que almacena lo introducido en el campo de búsqueda y se usa para filtrar por empleados | String | String | ''

## Methods
| Method Name | Description | Parameters |
| ----------:| :------------| ---------:|
|`getValidateByRRHH`| Método para obtener de back las validaciones que tiene pendientes recursos humanos | vacío
|`getVacacionesDisfrutadas`| Método para obtener de back las validaciones ya disfrutadas por el empleado | vacío
|`getVacacionesValdiadas`| Método para obtener de back las validaciones ya validadas | vacío
|`getSolicitudesVacacionesPendienteValidarPLManager`| Método para obtener de back las validaciones que tiene pendientes el manager o el project leader| vacío
|`confirmarValidate`| Método que es llamado cuando se pulsa el botón de validar. Muestra la ventana de aviso y si se confirma la operación llama a `acceptValidationVacaction`| El objeto completo con la solicitud
|`confirmarRechazo`| Método que es llamado cuando se pulsa el botón de rechazar. Muestra la ventana de aviso y si se confirma se llama al método `rejectValidationVacation`| El objeto completo con la solicitud


## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:|


## Mounted

| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:|

## BeforeDestroy

| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:|

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:|
