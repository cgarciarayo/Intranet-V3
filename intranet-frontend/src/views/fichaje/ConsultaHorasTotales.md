#Fichajes Consulta Horas Totales
Pantalla para la consulta de horas totales de todos los empleados entre un rango de fechas.

##Basic use
Al cargar la pantalla de consulta horas totales se mostrarán 3 seleccionables y un checkbox:
- El primero de ellos se utilizará para elegir la fecha de inicio de la consulta. Se abrirá el calendario de elección de 
  día, mes y año que debe utilizarse en toda la intranet.
- El segundo campo de selección se utilizará para elegir la fecha de fin de la consulta. Se abrirá el calendario de 
  elección de día, mes y año que debe utilizarse en toda la intranet.
- El tercer campo de selección se utiliza para elegir los empleados de los que se quiere realizar la consulta. Este campo 
  de selección abrirá el selector de empleados por defecto de la intranet. Si no se selecciona ningún empleado será 
  equivalente a haber seleccionado todos.
- El checkbox se utilizará para realizar una consulta a nivel de horas por día o únicamente de horas por mes

A la derecha de estos componentes hay 2 botones, uno para realizar la búsqueda y otro exportar a un archivo excel.

Una vez se realice una consulta, aparecerán una serie de pestañas, tantas como empleados se vayan a consultar. En cada 
pestaña aparece el identificador del empleado, el nombre, los apellidos y una cruz para eliminar el empleado de la consulta.
Debajo de la pestaña aparecerá una leyenda con los colores con los diferentes tipos de días que existen.

Después de la leyenda se muestra la suma de las horas totales del empleado en el rango de fechas seleccionado.

A continuación se muestra una tabla con la información de las horas trabajadas en cada mes, en una tabla donde las cabeceras
son los meses y el año y el contenido está en una misma fila con las horas y minutos

Por último, si se selecciona el checbox de desglose, aparecerá una tabla con las horas trabajadas por día en una tabla de 
tres columnas:
- La primera columna tiene las fechas de la jornada del rango de fechas seleccionado
- La segunda columna tiene el estado del fichaje de cada día
- En la última columna aparece las horas que ha trabajado el empleado en cada fecha de la primera columna

##Attributes
| Attribute | Description | Type | Accepted Values | Default |
| -------- | ----------- | ---- | --------------- | ------- |
| fechaInicio | Guarda la fecha de inicio | Date | Date | null |
| fechaFin | Guarda la fecha de fin | Date | Date | null |
| modalInit | Modal de la fecha inicio | Boolean | True/False | false |
| modalFin | Modal de la fecha fin | Boolean | True/False | false |
| desglose | Boolean para checkbox de desglose horas por día | Boolean | True/False | false |
| showDes | Boolean para mostrar tarjeta de horas por día | Boolean | True/False | false |
| dialogEmpleadoSelector | Boolean que indica cuando se debe mostrar el diálogo del selector de empleados | Boolean | true/false | false |
| selectedEmpleados | Array de objetos de tipo empleado que guarda aquellos empleados que se han seleccionado en el campo de selección | Array | [{idCiaEmpleado: Integer, nombre: String, primerApellido: String, segundoApellido: String,{...}] | null |
| empleadoSeleccionado | Objeto de tipo empleado que guarda el empleado que está seleccionado en la pestaña | Array | {idCiaEmpleado: Integer, nombre: String, primerApellido: String, segundoApellido: String,{...} | null |
| selectedIds | Array que guarda los identificadores de los empleados seleccionados en el campo de selección | Array | [{idCiaEmpleado: Integer}] | [] |
| rules | Contiene los distintos tipos de validaciones para los modales | Object |   | validations |
| empleadosFichajesMap | Array que guarda la información de fichaje de los empleados que han sido seleccionados | Array | [{acFichajesPK.fechaJornada: Date, acFichajesPK.idCiaUsuario: Integer, tiempoTotal: Integer, estado: String}] | null |
| employeesSelected | Boolean que indica cuando se debe mostrar la tabla con los datos de fichaje de los empleados seleccionados | Boolean | true/false | false |
| tab | Objeto que modela las tabulaciones | Object |  | null |
| headers | Array que almacena las cabeceras de la tabla que se muestra y sus propiedades | Array |  |  |
| footerProps | Propiedades que utiliza el pie de página para funcionar correctamente | Array |  |  |
| loadingExcel | Valor de tipo booleano para mostrar el efecto de carga mientras se descarga el excel | Boolean | true/false | false |

## Methods
| Method Name | Description | Parameters |
| ------------- | ----------- | ---------- |
|searchHorasTotales| Método que envía una petición al back para obtener los datos de un empleado  ||
|saveEmpleadoSelector| Método que es llamado cuando el selector de empleados devuelve una lista de empleados. Mete la lista en una variable y sus ids en otra  | empleados: lista donde se almacenan los empleados que se han seleccionado|
|openDialogEmpleados| Método que es llamado cuando se va a abrir el selector de empleados para resetear el mapa de empleados anterior  | |
|selEmpleado| Método que es llamado cuando se cambia de pestaña para que la variable empleadoSeleccionado cambie de forma apropiada  | emp: empleado cuya pestaña se ha seleccionado|
|removeEmpleado| Método que elimina un empleado de la lista de seleccionados cuando se pulsa la cruz en la pestaña  | idCiaEmpleado: identificador del empleado a eliminar de la lista |
|confirmExport| Método que es llamado cuando se va a realizar una exportación de los registros de todos los empleados para que el usuario se asegure de lo que va a hacer ya que es una cantidad muy grande de datos  | |
|exportHorasTotales| Método que envía el mapa de fichajes por empleados que se esta manejando en el front para enviarlo al back y que este devuelve la exportación a excel  ||
|secondsToHms| Método convierte el parámetro recibido en el formato Horas : Minutos para poder mostrarlo  | d: variable en segundos |
|parserToH| Método convierte el parámetro recibido en el formato Horas  | d:variable en segundos |

## Computed
| Computed Name | Description | Parameters |
| ------------- | ----------- | ---------- |
|pageTitle| Método que carga el titulo de la página |||
|headersFinal| Método que convierte en tiempo real la cabecera de la tabla mes-horas para que aparezcan los meses correspondientes a cada empleado de forma correcta|||
|listaFinal| Método que convierte en tiempo real la lista de los regsitros de mes-hora en una lista con las horas para que se representen correctamente en la tabla de consulta mes-horas  |||
