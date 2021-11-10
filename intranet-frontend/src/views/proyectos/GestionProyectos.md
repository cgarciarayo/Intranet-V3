# Gestión de proyectos

Vista de listado de proyectos con opciones de filtrado

## Basic use

Cuando se abre la ventana se carga por defecto la lista con todos los proyectos activos
que el usuario está autorizado a ver. Hay una serie de campos en la primera fila de la
tabla que si se rellenan permite filtrar por los datos de las columnas

## Atributes
| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| optionsTable | Diccionario para recoger y modificar la configuración de la tabla relativa a la paginación y a la ordenación de la tabla por los datos de la columna | Diccionario | { } | Diccionario inicializado
| projectsItems | Array con los GestionProyectosDTO para rellenar la tabla  | Array | GestionProyectosDTO | []
| filterActive | Booleano que guarda el estado del check de activos para filtrar por proyectos activos o todos | boolean | true/false | true
| filterOptions | Array que almacena las opciones que se pueden ejegir en el desplegable de opciones de filtrado | Array | Integers | []
| selectedFilterOption | Opcion del desplegable seleccionada | Integer | Integer | 4
| dialogEUSelector | Para mostrar u ocultar el modal de selección de unidades de ejecución | Boolean | true/false | false
| unidadesEjecucionSelected | Para almacenar los objetos de unidades de ejecución seleccionados en el modal | Array | Unidades de ejecución | []
| unidadesEjecucionSelectedIds | Para almacenar los ids de las unidades de ejecución seleccionadas y después enviarlos | Array| Integers| []
| rtsSelected | Para almacenar los objetos de responsables técnicos en el modal | Array | EmEmpleados | []
| rtsSelectedIds | Para almacenar los ids de los RTs seleccionados y después enviarlos | Array| Integers| []
| dialogRTsSelector | Para mostrar u ocultar el modal de selección de responsables técnicos | Boolean | true/false | false
| waitingForProjects | Se pone a true cuando se lanza el get a back para recibir la lista, se utiliza para saber si se está esperando a recibir la lista y asi evitar tener varias llamadas esperando respuesta de forma simultanea | Boolean | true/false | false
| filterMultiStatus | Está en un v-if que controla si se muestra o no la fila con los filtros de búsqueda | Boolean | true/false | true
| filterStartDateStart | Para filtrar por fecha de inicio desde la fecha indicada | String | Fecha en formato DD/mm/YYYY| ""
| filterStartDateEnd | Para filtrar por fecha de inicio hasta la fecha indicada | String | Fecha en formato DD/mm/YYYY| ""
| filterEndDateStart | Para filtrar por fecha fin desde la fecha indicada | String | Fecha en formato DD/mm/YYYY| ""
| filterEndDateEnd | Para filtrar por fecha fin hasta la fecha indicada | String | Fecha en formato DD/mm/YYYY| ""
| calendarStartDateStartActive | Para mostrar u ocultar el datepicker | Boolean | true/false | false
| calendarStartDateEndActive | Para mostrar u ocultar el datepicker | Boolean | true/false | false
| calendarEndDateStartActive | Para mostrar u ocultar el datepicker | Boolean | true/false | false
| calendarEndDateEndActive | Para mostrar u ocultar el datepicker | Boolean | true/false | false
| estadosProyecto | Para guardar los diferentes estados de proyecto que se muestran en el desplegable de la columna de estado | Array | CtEstadosProyecto | []
| estadosSelected | Para guardar los ids de los estados seleccionados | Array | Integers | []
| clientesAll | Para guardar la lista de clientes que se muestran en la tabla de selección de clientes | Array | ClClientes | []
| clientesSelectedModal | Para guardar los objetos clientes seleccionados | Array | ClClientes | []
| clientesSelectedFilter | PAra guardar los ids de los clientes seleccionados | Array | Integers | []
| dialogListaClientes | Para mostrar u ocultar el modal de selección de clientes | Boolean | true/false | false
| searchVariableByCode | Para el text-field de filtrar por código de proyecto | String | Números | ""
| searchVariableByName | PAra el text-field de filtrar por nombre de proyecto | String | String | ""
| headers | Los headers para la tabla de listado de proyectos | Diccionario | headers | Configuración necesaria
## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| addItem | Cuando se pulsa el botón de alta esta función redirige a otra vista| vacío
| editItem | Cuando se pulsa el icono de editar la función redirige a la vista de edición | proyecto a editar
| getProjects | Para obtener la lista de proyectos en función del contenido de los filtros y de las opciones de ordenar la tabla | vacío
| getEstadosProyecto |Obtiene la lista de los estados de los proyectos| vacío
| getFilterOptions |Obtiene la lista con las posibles opciones de filtrado que se muestran en el desplegable| vacío
| transformFilterOptions | Se usa dentro del getFilterOptions, convierte los objetos a otra cosa, no tengo ni idea de por que hacen esto | lista de opciones
| saveClienteSelector | Cuando se confirma la selección en el modal de selección de clientes, se guardan los clientes seleccionados en las 2 variables que hay en esta vista | Lista con los clientes seleccionados
| saveRTsSelector | Cuando se confirma la selección en el modal de selección de RTs, se guardan los RTs en las 2 variables que hay en esta vista | Lista con los empleados seleccionados
| saveEUSelector | Cuando se confirma la selección en el modal de selección de unidades de ejecución, se guardan las unidades seleccionadas en las 2 variables que hay en esta vista | Lista con las unidades seleccionadas
| toggleFilterCheckbox | Se llama cuando se cambia el estado del checkbox de activos, vuelve a obtener los proyectos y los estados de proyecto | vacío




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
