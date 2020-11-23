# Comunicación:  Documentos

Pantalla para la gestión de los documentos en la pantalla Home de la Intranet

## Basic use

La pantalla de **Documentos** carga la lista de documentos que se comparten desde la pantalla **Home** de la Intranet y permite la administración de los mismos.

Mientras se está cargando el contenido, se mostrará una animación de carga que terminará una vez haya obtenido la lista con los elementos.

El campo de búsqueda permite filtrar lo elementos que se muestran en la tabla, ya sea por su nombre o por la sede de visualización.

El botón de alta nos permitirar añadir un nuevo documento. Al pulsarlo, nos abrirá una ventana con el formulario necesario para el alta.  En este formulario contaremos con un botón de cancelar, por si queremos cancelar el alta; y el botón de guardar, que tras una validación previa,  mandará los datos del formulario para que sean guardados en la base de datos.

Esta validación comprobará que se han rellenado todos los campos que están marcados como requeridos, no permitiendo guardar el documento si esto no se cumple.

> En el caso de **Sede**, este campo viene seleccionado por defecto como ***Todas***  y habrá que elegir la sede que corresponda en caso de que un documento sea exclusivo de esa sede.

Cada documento se compone de los siguientes campos:
- **Nombre**: nombre del documento (requerido)
- **Sede**: sede de visualización del documento (requerido)
- **Fecha de Publicación**: fecha en la que se da de alta el registro (requerido)
- **Fecha  de Modificación**: fecha de la última vez que se editó el registro
- **URL**: enlace al documento (requerido)

Al final de cada fila hay dos iconos que realizan la función de botón para editar o eliminar el documento.

- :fa-pencil: :   abre ventana con el formulario para editar los campos de los que se compone el documento.
- :fa-trash: :  abre un cuadro de diálogo para cancelar o confirmar la eliminación del documento.

Con el resultado de cada acción (alta, modificación o eliminación), se mostrará un mensaje indicando si el proceso se ha completado correctamente o por el contrario, se ha producido un error.



## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| defaultIdSede | Elemento que recoge la sede por defecto para el alta de un documento | Object ||{idSede: 0}
| dialogEdit | Elemento que determina la visibilidad de la ventana con el formulario para el alta o modificación | boolean | true/false | false
| documents | Elemento que recoge el listado de documentos resultante de la consulta a base de datos | Array | | vacío |
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del documento a dar de alta, editar o dar de baja | Object | | vacío
| footerProps | Elemento que recoge la configuración del footer de la tabla que muestra  el listado de documentos | Object | | vacío |
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| Sedes | Elemento que recogeLa lista de sedes | Array | | vacío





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