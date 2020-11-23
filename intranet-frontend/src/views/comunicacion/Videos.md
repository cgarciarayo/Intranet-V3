# Comunicación:  Vídeos

Pantalla para la gestión de los vídeos en la pantalla Home de la Intranet

## Basic use

La pantalla de **Vídeos** carga la lista de vídeos que se comparten desde la pantalla **Home** de la Intranet y permite la administración de los mismos.

Mientras se está cargando el contenido, se mostrará una animación de carga que terminará una vez haya obtenido la lista con los elementos.

El campo de búsqueda permite filtrar lo elementos que se muestran en la tabla por su nombre.

El botón de alta nos permitirar añadir un nuevo Vídeo. Al pulsarlo, nos abrirá una ventana con el formulario necesario para el alta.  En este formulario contaremos con un botón de cancelar, por si queremos cancelar el alta; y el botón de guardar, que tras una validación previa,  mandará los datos del formulario para que sean guardados en la base de datos.

Esta validación comprobará que se han rellenado todos los campos que están marcados como requeridos, no permitiendo guardar el vídeo si esto no se cumple.

> En el caso de **Portada**, este campo viene seleccionado por defecto como ***false***  y habrá que marcar si el vídeo se mostrará en la portada. Desde el back se controlará que este valor sea true solo en el último vídeo que se ha marcado, ya que solo se muestra un único vídeo en la portada.

Cada vídeo se compone de los siguientes campos:
- **Fecha de Publicación**: fecha en la que se ha publicado el vídeo(Requerido)
- **Nombre**: nombre del vídeo (requerido)
- **Portada**: indica si el vídeo será el que se muestre en la portada de la pantalla Home
- **URL**: enlace al vídeo (requerido)

Al final de cada fila hay dos iconos que realizan la función de botón para editar o eliminar el vídeo.

- :fa-pencil: :   abre ventana con el formulario para editar los campos de los que se compone el vídeo.
- :fa-trash: :  abre un cuadro de diálogo para cancelar o confirmar la eliminación del vídeo.

Con el resultado de cada acción (alta, modificación o eliminación), se mostrará un mensaje indicando si el proceso se ha completado correctamente o por el contrario, se ha producido un error.



## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| dialogEdit | Elemento que determina la visibilidad de la ventana con el formulario para el alta o edición | boolean | true/false | false
| defaultCoverValue | Elemento que recoge el valor por defecto de 'portada' para el alta de un vídeo | Object ||{portada: false}
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información del vídeo a dar de alta, editar o dar de baja | Object | | vacío
| footerProps | Elemento que recoge la configuración del footer de la tabla que muestra  el listado de vídeos | Object | | vacío |
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| videos | Elemento que recoge el listado de vídeos resultante de la consulta a base de datos | Array | | vacío |



## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getVideos | Método que obtiene la lista de vídeos ||
| actionSelection | Método que llama los métodos de alta o edición según la acción que se desea realizar | Objeto con los datos recogidos en el formulario
| editItem | Método que recoge la información del vídeo a editar | |
| deleteItem | Método que recoge la información del vídeo a eliminar y muestra un cuadro de diálogo para confirmar o cancelar la acción | |
| newVideo | Método para mandar la información recogida en el formulario para dar  de alta un vídeo | Objeto con los datos del vídeo |
| updateVideo | Método para mandar la información recogida en el formulario al editar un vídeo| Objeto con los datos del vídeo |
| deleteVideo | Método que manda el id del vídeo que se quiere eliminar | Objeto con los datos del vídeo |


## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|itemDialogTitle| Método que, dependiendo la acción que (alta/modificación), recupera el título correspondiente a dicha acción.|editedIndex, título para alta, título para edición|
|pageTitle| Método que obtiene el título de la pantalla de Vídeos|||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:|
|mounted| Evento que llama al servicio para listar los vídeos ||