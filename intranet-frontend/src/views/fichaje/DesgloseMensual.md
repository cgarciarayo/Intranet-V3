#Fichajes Consulta Horas Totales
Pantalla para la consulta de horas trabajadas en cada mes de todos los empleados entre un rango de fechas.

##Basic use
Al cargar la pantalla de consulta horas totales se mostrarán 3 seleccionables y un checkbox:
- El primero de ellos se utilizará para elegir la fecha de inicio de la consulta. Se abrirá el calendario de elección de 
  día, mes y año que debe utilizarse en toda la intranet.
- El segundo campo de selección se utilizará para elegir la fecha de fin de la consulta. Se abrirá el calendario de 
  elección de día, mes y año que debe utilizarse en toda la intranet.
- El tercer campo de selección se utiliza para elegir los empleados de los que se quiere realizar la consulta. Este campo 
  de selección abrirá el selector de empleados por defecto de la intranet. Si no se selecciona ningún empleado será 
  equivalente a haber seleccionado todos.

A la derecha de estos componentes hay 2 botones, uno para realizar la búsqueda y otro exportar a un archivo excel.

Una vez se realice una consulta, aparecerá una tabla con tantas columnas como meses tenga la consulta y tantas filas como 
empleados se hayan consultado. El contenido de las celdas de la tabla será el código del empleado para la primera columna,
el nombre y los apellidos para la segunda columna y las horas trabajadas en el mes de cada columna correspondiente.

##Attributes
| Attribute | Description | Type | Accepted Values | Default |
| -------- | ----------- | ---- | --------------- | ------- |
| fechaInicio | Guarda la fecha de inicio | Date | Date | null |
| fechaFin | Guarda la fecha de fin | Date | Date | null |
| modalInit | Modal de la fecha inicio | Boolean | True/False | false |
| modalFin | Modal de la fecha fin | Boolean | True/False | false |
| dialogEmpleadoSelector | Boolean que indica cuando se debe mostrar el diálogo del selector de empleados | Boolean | true/false | false |
| selectedEmpleados | Array de objetos de tipo empleado que guarda aquellos empleados que se han seleccionado en el campo de selección | Array | [{idCiaEmpleado: Integer, nombre: String, primerApellido: String, segundoApellido: String,{...}] | null |
| selectedIds | Array que guarda los identificadores de los empleados seleccionados en el campo de selección | Array | [{idCiaEmpleado: Integer}] | [] |
| rules | Contiene los distintos tipos de validaciones para los modales | Object |   | validations |
| empleadosFichajesMap | Array que guarda la información de fichaje de los empleados que han sido seleccionados | Array | [{acFichajesPK.fechaJornada: Date, acFichajesPK.idCiaUsuario: Integer, tiempoTotal: Integer, estado: String}] | null |
| employeesSelected | Boolean que indica cuando se debe mostrar la tabla con los datos de fichaje de los empleados seleccionados | Boolean | true/false | false |
| search | String para buscar en el filtro | String |  |  |
| footerProps | Propiedades que utiliza el pie de página para funcionar correctamente | Array |  |  |
| loading | Valor de tipo booleano para mostrar el efecto de carga mientras se buscan las horas totales | Boolean | true/false | false |
| loadingExcel | Valor de tipo booleano para mostrar el efecto de carga mientras se descarga el excel | Boolean | true/false | false |

## Methods
| Method Name | Description | Parameters |
| ------------- | ----------- | ---------- |
|searchHorasTotales| Método que envía una petición al back para obtener los datos de un empleado  ||
|saveEmpleadoSelector| Método que es llamado cuando el selector de empleados devuelve una lista de empleados. Mete la lista en una variable y sus ids en otra  | empleados: lista donde se almacenan los empleados que se han seleccionado|
|openDialogEmpleados| Método que es llamado cuando se va a abrir el selector de empleados para resetear el mapa de empleados anterior  | |
|confirmExport| Método que es llamado cuando se va a realizar una exportación de los registros de todos los empleados para que el usuario se asegure de lo que va a hacer ya que es una cantidad muy grande de datos  | |
|exportHorasTotales| Método que envía el mapa de fichajes por empleados que se esta manejando en el front para enviarlo al back y que este devuelve la exportación a excel  ||
|secondsToHms| Método convierte el parámetro recibido en el formato Horas : Minutos para poder mostrarlo  | d: variable en segundos |

## Computed
| Computed Name | Description | Parameters |
| ------------- | ----------- | ---------- |
|pageTitle| Método que carga el titulo de la página |||
|headersFinal| Método que convierte en tiempo real la cabecera de la tabla mes-horas para que aparezcan los meses correspondientes a cada empleado de forma correcta|||
|listaFinal| Método que convierte en tiempo real la lista de los regsitros de mes-hora en una lista con las horas para que se representen correctamente en la tabla de consulta mes-horas  |||
