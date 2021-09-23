#Consulta de Fichacjes

Pantalla para consultar los fichajes de empleados o los fichajes erróneos entre un intervalo de meses

##Basic use
La pantalla en un principio consta de dos selectores de fecha y un selector de empleados.
Los dos selectores corresponden al selector de fecha inicial y final, que corresponde al intervalo de fechas
en el que se buscarán  los fichajes, y el selector de empleados nos permitirá elegir de que empleados 
buscaremos los fichajes.

La fecha inicial tendrá que ser anterior a la fecha actual, y la fecha final no podrá ser anterior a la 
inicial. De no cumplirse alguno de estos requisitos la pantalla no te dejará buscar empleados pero si exportar, 
en tal caso exportará todos los fichajes de los empleados actualmente activos.

Tras darle al botón de buscar se nos abrirá por debajo un v-dialog con tantas tabulaciones como empleados
seleccionados dentro de la pestaña de fichajes correctos. Cada tabulación corresponderá a los fichajes de dicho empleado entre las fechas provistas.

La pestaña de fichajes erróneos aparecerá con la tabla de los fichajes erróneos tras haber seleccionado fecha fin.

Por último, al lado del botón de buscar se dispone de un botón de exportar a Excel los fichajes de 
los empleados seleccionados, que nos descargará un Excel con la información vista en las tabulaciones.

##Atributtes
| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| validFechas | Elemento que indica si las validaciones de fechas son corresctas | boolean | true/false | false
| fechaInicio / fechaFin | Elemento que guarda las fechas de inicio / fin seleccionadas para el intervalos| String | String | ''
| modalInit / modalFin | Elemento que modela el diálogo de selector de la fecha de inicio / fin | boolean | true/false | false
| dialogEmpleadoSelector |Elemento que modela el diálogo selector del empleado | boolean |  true/false | false
| selectedEmpleados | Elemento que modela la lista de los empleados seleccionados en el selector | Object List | \[{idCiaEmpleado: 12345, nombre: Diego ...},{...\] |  null
| selectedIds | Elemento que modela la lista de los id cias de los empleados seleccionados, sirve para mostrar los empleados seleccionados en text-field del selector y para enviar esta info al back | Number List | \[ 12345, 54321, ... \] | []
| rules | Elemento que guarda las validaciones del input de datos por parte del usuario | Object | { val : validations } | { val : validations }
| empleadosFichajesMap | Elemento que guarda el mapa que relaciona fichajes con el idCia del empleado | Object Map | {12345: \[{tarjeta: 0987654321, ...},{... }\], 54321: \[{...}\]\]} | null
| employeesSelected | Flag para determinar cuándo se han seleccionado empleados y a la vez modelar el diálogo que pone las pestañas de los empleados | boolean | true/false | false 
| tab | Elemento que modela las tabulaciones | Object |  | null
| headers | Elemento constante que modela las cabeceras de la tabla de los fichajes de un empleado | Object List | \[ {text: this.$t('lType'), value: 'acTipoFichaje.nombre', align: 'start'}, {text: this.$t('lSigningDate'), value: 'horaFichaje', sortable: true},{text: this.$t('lOffice'), value: 'acTipoProcedencia.nombre'}, {text: this.$t('lCard'), value: 'tarjeta'}\] | Igual que en valor aceptado |
| search | Elemento que guarda el string de la búsqueda en tablas | String | '10:18' / '18/01' / ... | ''
| footerProps | Elemento constante àra indicar como será el footer de la tabla de los fichajes por empleados | Object | {'items-per-page-text': this.$t('lRowsPerPage'),'items-per-page-options': \[5, 10, 20, {text: this.$t('lAll'), value: -1}\]} | Igual que en valores aceptados  
| loadingExcel | Elemento que modela cuando el fichero excel se está generando, para que así ponga la animación de carga en el botón | boolean | true/false | false

##Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:|
| searchFichajes | Si las validaciones de inputs son correctas, llama al servicio de consulta de fichajes con el intervalo de fechas y la lista de ids, una vez recibida respuesta copia la dirección de memoria de la información recibida a la variable empleadoFichajesMap | |
| saveEmpleadoSelector | Metodo que se ejecuta cuando el componente empleadosSelector lanza el evento de gaurdar, guarda los empleados y sus ids en las listas selectedEmpleados y selectedIds | empleados | 
| exportFichajes | Método que envía al back el mapa de los empleados con sus fichajes para exportarlos a un fichero excel | empleados: lista con los empleados |
| searchWrongs | Método que envía al back una petición para que le devuelva todos los fichajes erróneos en las fechas que le pasa por parámetro ||
| confirmExport | Método que se llama cuando se va a solicitar exportar todos los fichajes de todos los empleados activos y necesita la verificación en un modal de aviso ||
| removeEmpleado | Método que se llamará para eliminar del tab y de la lista de selección al empleado el cual se le haya pulsado el boton de cerrar | empleado: idCiaEmpleado del empleado a quitar del tab|
| typeChangeRightSignings | Método para activar el boolean que indica que tabla se debe mostrar, en este caso los fichajes correctos ||
| typeChangeWrongSignings | Método para activar el boolean que indica que tabla se debe mostrar, en este caso los fichajes erróneos ||

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|pageTitle| Obtiene el titulo de la pagina|||


## Mounted

| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 


## BeforeDestroy

| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 


## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:|

