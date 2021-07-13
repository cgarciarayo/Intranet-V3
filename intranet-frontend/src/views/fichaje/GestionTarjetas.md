# Fichajes: Gestión de tarjetas

Pantalla para la gestión de las tarjetas de los emeplados

## Basic use

La pantalla de **Gestión de tarejetas** carga la lista de tarjetas del módulo de control de acceso ya sean asignadas a empleados o tarjetas de visita;

Mientras se está cargando el contenido, se mostrará una animación de carga que terminará una vez haya obtenido la lista con los elementos.

El campo de búsqueda permite filtrar los elementos que se muestran en la tabla, ya sea por su código, por la tarjeta de control de acceso, por la tarjeta intranet o por el nombre del empleado.

El botón de alta nos permitirá añadir una nueva Tarjeta. Al pulsarlo, nos abrirá una ventana con el formulario necesario para el alta.  En este formulario contaremos con un botón de cancelar, por si queremos cancelar el alta; y el botón de guardar, que tras una validación previa, mandará los datos del formulario para que sean guardados en la base de datos.

Esta validación comprobará que se han rellenado todos los campos que están marcados como requeridos, no permitiendo guardar el empleado si esto no se cumple.

Cada Tarjeta se compone de los siguientes campos:
- **idTarjeta**: id de la tarjeta (requerido)
- **lugarTarjeta**: lugar de procedencia de la tarjeta (Madrid o Cuenca) (requerido)
- **tarjetaControl**: Código de la tarjeta de Control de Acceso (requerido)
- **tarjetaIntranet**: Código de la tarjeta de Intranet (requerido)
- **descripción**: descripcion o nombre del empleado (requerido)
- **tipoTarjeta**: Tipo de tarjeta (temporal o permanente) (requerido)

Al final de cada fila hay dos iconos que realizan la función de botón para editar o eliminar la tarjeta.

- :fa-pencil: :  abre ventana con el formulario para editar los campos de los que se compone la tarjeta.
- :fa-trash: :  abre un cuadro de diálogo para cancelar o confirmar la eliminación de la tarjeta.

Con el resultado de cada acción (alta, modificación o eliminación), se mostrará un mensaje indicando si el proceso se ha completado correctamente o por el contrario, se ha producido un error.


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| dialogEdit | Elemento que determina la visibilidad de la ventana con el formulario para el alta o edición | boolean | true/false | false
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información de la tarjeta a dar de alta, editar o dar de baja | Object | | vacío
| footerProps | Elemento que recoge la configuración del footer de la tabla que muestra  el listado de tarjetas | Object | | vacío |
| headers | Elemento que recoge la información relativa a las cabeceras de la tabla | Array | |vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío
| elements | Elemento que recoge el listado de tarjetas resultante de la consulta a base de datos | Array | | vacío |


## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getCards | Método que obtiene la lista de tarjetas ||
| actionSelection | Método que llama los métodos de alta o edición según la acción que se desea realizar | Objeto con los datos recogidos en el formulario
| editItem | Método que recoge la información de la tarjeta a editar | |
| deleteItem | Método que recoge la información de la tarjeta a eliminar y muestra un cuadro de diálogo para confirmar o cancelar la acción | |
| newCard | Método para mandar la información recogida en el formulario para dar de alta una tarjeta | Objeto con los datos de la tarjeta |
| updateCard | Método para mandar la información recogida en el formulario al editar una tarjeta| Objeto con los datos de la tarjeta |
| deleteCard | Método que manda el id de la tarjeta que se quiere eliminar | Objeto con los datos dela tarjeta |


## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:|
|mounted| Evento que llama al servicio para listar los vídeos ||