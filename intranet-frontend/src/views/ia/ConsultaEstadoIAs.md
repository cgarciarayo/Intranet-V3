# IA: Consulta Estado

Pantalla para la gestión de los documentos en la pantalla Home de la Intranet

## Basic use

Al acceder a la ventana se muestra un formulario donde se requiere la fecha de inicio y la fecha de fin, ámbas con un selector de fechas. 
Además, permite filtrar mediante selectores por empleado, empleados de un mánager determinado, y empleados de un RT determinado. 
Por último, mediante un selector se puede filtrar por estado de validación.

Debajo del formulario aparece una leyenda donde se indica con colores los posibles estados y su significado.
Al pulsar en el botón de buscar, carga una tabla donde se indica el número de empleado, su nombre y los periodos que se han buscado junto a su estado.

Por último, al pulsar en exportar, se crea una hoja de cálculo con los datos obtenidos en la tabla.


## Attributes

|                Attribute | Description                                                                                       |        Type | Accepted Values | Default |
|-------------------------:|:--------------------------------------------------------------------------------------------------|------------:|----------------:| -------:|
|            `fechaInicio` | Guarda la fecha incio del filtro                                                                  |      String |          String | ''
|               `fechaFin` | Guarda la fecha Fin del filtro                                                                    |      String |          String | ''
|              `modalInit` | Muestra o no el DatePicker de `fechaInicio`                                                       |     Boolean |         Boolean | false
|               `modalFin` | Guarda la fecha Fin del filtro                                                                    |     Boolean |         Boolean | false
| `dialogEmpleadoSelector` |  Boolean que se activa cuando se deasea seleccionar un empleado| Boolean | Boolean | false
|      `selectedEmpleados` |  Array que almacena los empleados seleccionados en el selector de empleados | Array | Array | []
|   `selectedEmpleadosIds` | Array que almacena los ids de empleados seleccionados en el selector de empleados| Array | Diccionarios con configuración de cabeceras | Propiedades definidas en código
|    `empleadosVacaciones` |  SArray que guarda la información con los empleados y sus vacaciones | Array | Array | null
|              footerProps | Elemento que recoge la configuración del footer de la tabla que muestra  el listado de documentos |      Object |                 | vacío |
|                  headers | Elemento que recoge la información relativa a las cabeceras de la tabla                           |       Array |                 |vacío
|                    rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones            | validations |                 | validations
|                   search | Elemento que recoge el contenido del campo de búsqueda                                            |      String |                 | vacío
|                    Sedes | Elemento que recogeLa lista de sedes                                                              |       Array |                 | vacío





## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getDocuments | Método que obtiene la lista de documentos ||
| parseDate | Método para dar el formato de visualización de una fecha | Fecha|
| actionSelection | Método que llama los métodos de alta o modificación según la acción que se desea realizar | Objeto con los datos recogidos en el formulario
| editItem | Método que recoge la información del documento a editar | |
| deleteItem | Método que recoge la información del documento a eliminar y muestra un cuadro de diálogo para confirmar o cancelar la acción | |
| newDocument | Método para mandar la información recogida en el formulario para dar  de alta un documento | Objeto con los datos del documento |
| updateDocument | Método para mandar la información recogida en el formulario al editar un documento| Objeto con los datos del documento |
| deleteDocument | Método que manda el id del documento que se quiere eliminar | Objeto con los datos del documento |


## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que (alta/modificación), recupera el título correspondiente a dicha acción.|editedIndex, título para alta, título para modificación|
|pageTitle| Método que obtiene el título de la pantalla de Documentos|||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:|
|mounted| Evento que llama al servicio para listar los documentos ||