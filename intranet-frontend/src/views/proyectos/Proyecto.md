# Proyecto

Vista para dar de alta y editar un proyecto

## Basic use

Cuando se da de alta un proyecto, este empieza en estado propuesta y no se puede cambiar, sin idProyecto y con el 
proyecto padre a 0. Se pueden asignar casi todos los datos del proyecto, los validadores y el equipo de trabajo. 
La documentación está limitada a la que se pueda subir en función del estado del proyecto.

Cuando se edita un proyecto, ya es posible cambiar el estado de este, siempre que se cumplan con los requisitos de 
documentación.

La mayor parte de las validaciones se hacen en back, en front solo hay algunas de las basicas como comprobar los campos
obligatorios

## Datos del proyecto

En esta pestaña se rellenan los principales datos del proyecto (Nombre, Cliente, Lugar, Tipo de proyecto, 
Tipo de desarrollo, Unidades de ejecución, Proyecto padre, Fecha inicio, Fecha fin, Fecha Garantía,
Documentación y Descripción).

Todos ellos son obligatorios salvo la fecha de garantía, que solo es obligatoria si el estado del proyecto es "Finalizado".

## Atributes
| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| proyectoDTO | El dto que contiene el proyecto, la lista de empleados que son validadores, la lista de empleados que forman el equipo de trabajo, la oferta y el pedido | Diccionario | { } | Diccionario inicializado con diferentes parámetros por defecto
| dialogListaClientes | boolean que será true cuando se desee de añadir un cliente  | boolean | true/false | false
| disableEstadoProyecto | boolean que sirve para ocultar el estado proyecto cuando se desee dar de alta un proyecto | boolean | true/false | true
| dialogProyectoSelector | boolean que será true cuando se desee de añadir un proyecto padre  | boolean | true/false | false
| selectedProyecto | Proyecto padre que se selecciona cuando eliges uno | Objet | Objetos proyecto | null
| cliente | Array para almacenar el cliente seleccionado | Array | Objetos cliente | [ ]
| estadosProyecto |  Array para almacenar los estados del proyecto| Array | Objetos estados proyecto | [ ]
| lugar | Array para almacenar los lugares | Array | Oficina, Cliente | [ ]
| tiposDesarrollo |  Array para almacenar los tipos de desarrollos| Array | Objetos tipo desarrollo | [ ]
| tiposProyecto |  Array para almacenar los tipos de proyectos| Array | Objetos tipo proyecto | [ ]
| tiposGestionDocumental | Array para almacenar los tipos de gestión documental | Array | Drive, Otro | [ ]
| unidadesEjecucion |  Array para almacenar las unidades de ejecución| Array | Objetos tipo proyecto | [ ]
| fechaInicioDialog | boolean que será true cuando se desee introducir la fecha de inicio  | boolean | true/false | false
| fechaFinDialog | boolean que será true cuando se desee introducir la fecha fin  | boolean | true/false | false
| fechaGarantiaDialog | boolean que será true cuando se desee introducir la fecha de garantía  | boolean | true/false | false

## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getProjectInfo | Obtiene la información del proyecto que se desea editar| vacío
| saveClienteSelector |Se ejecuta cuando se guarda el ciente seleccionado en el selector de clientes | vacío
| saveProyectoSelector | Se ejecuta cuando se guarda el proyecto padre seleccionado en el selector de proyectos | vacío
| getEstadosProyecto |Obtiene la lista de los estados de los proyectos| vacío
| getEU |Obtiene la lista de las unidades de ejecución| vacío
| getAllProjectTypes | Obtiene la lista de los tipos de proyectos | vacío
| getAllTiposDesarrollo | Obtiene la lista de los tipos de desarrollo| vacío
| save | Se ejecuta cuando se desea guardar un proyecto con todos sus datos | vacío
| createProyectDefaultValue | Se ejecuta cuando se pulsa deseas dar de alta un proyecto| vacío

## Responsables y validadores

En esta pestaña se seleccionan a los RT y RC y se eligen a los validadores del proyecto. Cuando se modifica al RT esté 
deja de estar disponible como validador (el RT siempre hace validaciones) y se actualiza la tabla de equipo de trabajo
para eliminar al antiguo RT y añadir el nuevo.

El RC es obligatorio, pero el RT puede no ser seleccionado si hay al menos un validador en la lista.

Para añadir validadores, se pulsa el botón de añadir. Se abrirá un modal de selección de empleados y ahi se
seleccionarán los empleados que se quieren como validadores.


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| proyectoDTO | El dto que contiene el proyecto, la lista de empleados que son validadores, la lista de empleados que forman el equipo de trabajo, la oferta y el pedido | Diccionario | { } | Diccionario inicializado con diferentes parámetros por defecto
| responsablesTecnicos | Lista con todos los empleados que pueden ser responsables técnicos | Array | Objetos empleado | []
| responsablesComerciales | Lista con todos los empleados que pueden ser responsables comerciales | Array | Objetos empleado | []
| validatorDialog | Flag para abrir y cerrar el modal para seleccionar validadores | Boolean | true/false | false
| allValidators | Lista con todos los empleados que pueden ser validadores, excluyendo al RT si está seleccionado | Array | Objetos empleado | [ ]
| validatorsSelected | Array para almacenar los validadores elegidos en el modal | Array | Objetos empleado | [ ]
| validatorSearch | Campo de texto para buscar en la tabla del modal de validadores | String | cadena de texto | ''
| lastRTidCiaBeforeChange | El idCia del RT que había antes de realizar el ultimo cambio | Integer | numero entero | null

## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getAllResponsablesComerciales | Obtiene la lista de empleados que pueden ser responsables comerciales | vacío
| getAllResponsablesTecnicos | Obtiene la lista de empleados que pueden ser responsables técnicos | vacío
| getAllValidators | Obtiene la lista de empleados que pueden ser validadores del proyecto | vacío
| selectRT | Se ejecuta cuando se cambia el RT, sirve para meterlo en el equipo de trabaja, eliminarlo de la lista de validadores y eliminar al antiguo RT del equipo de trabajo | vacío
| saveValidators | Se ejecuta cuando se guardan los validadores seleccionados en el modal de validadores | vacío
| cancelValidator | Se ejecuta cuando se cancela la operación de seleccionar validadores | vacío
| deleteValidator | Se ejecuta cuando se pulsa el botón de borrar en la lista de validadores | objeto del empleado a borrar

## Equipo de trabajo

La pestaña de **Equipo de Trabajo** contiene la información relacionada con los empleados que pertenecen al equipo de trabajo de un proyecto.
En esta pestaña se puede ver un botón para dar de alta a empleados en ese proyecto y una tabla con los empleados que ya pertenecen al proyecto.
Los componentes de esta pestaña son:
## Attributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| workTeamDialog | boolean que será true cuando se pulse el botón de añadir empleados | boolean | true/false | false
| allWorkTeam | array utilizado para guardar la información de todos los empleados cuando se abre el selector de empleados | Array |  | empty
| workTeamSelected | array utilizado para guardar los empleados seleccionados para añadirse al equipo de trabajo | Array |  | empty
| workTeam | array utilizado almacenar los empleados que pertenecen al equipo de trabajo | Array |  | empty
| workTeamSearch | Cadena de caracteres para realizar búsquedas en el selector de empleados | String |  | empty

## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getAllWorkTeam | Método que obtiene la lista de empleados del selector de empleados ||
| saveWorkTeam | Método que guarda los empleados de workTeamSelected en workTeam ||
| cancelWorkTeam | Método que cierra el selector de empleados ||
| deleteWorkTeam | Método que elimina un empleado de la tabla de empleados que pertenecen al equipo de trabajo | objeto empleado a eliminar |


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
