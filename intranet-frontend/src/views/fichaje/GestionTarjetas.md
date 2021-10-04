# Fichajes: Gestión de tarjetas

Pantalla para la gestión de las tarjetas de los emeplados

## Basic use

La pantalla de **Gestión de tarejetas** carga en una pestaña la lista de tarjetas del módulo de control de acceso a empleados y en otra pestaña carga la lista de tarjetas de invitado;

Mientras se está cargando el contenido, se mostrará una animación de carga que terminará una vez haya obtenido la lista con los elementos.

En la pestaña de tarjetas de empleados, el campo de búsqueda permite filtrar los elementos que se muestran en la tabla, ya sea por su código,por la procedencia, por la tarjeta de control de acceso, por la tarjeta intranet o por el nombre del empleado.

El botón de alta nos permitirá añadir una nueva Tarjeta Temporal para empleados. Al pulsarlo, nos abrirá una ventana con el formulario necesario para el alta. En este formulario contaremos con un botón de cancelar, por si queremos cancelar el alta; y el botón de guardar, que tras una validación previa, mandará los datos del formulario para que sean guardados en la base de datos.

Esta validación comprobará que se han rellenado todos los campos que están marcados como requeridos, no permitiendo guardar el empleado si esto no se cumple.

Las Tarjetas temporales de empleados se componen de los siguientes campos:
- **Selector de empleados**: Lista de todos los empleados de la empresa. (requerido)
- **Oficina**: lugar de procedencia de la tarjeta (Madrid o Cuenca). (requerido)
- **Tarjeta**: Código de la tarjeta. (requerido)
- **Acceso al CPD**: Check para dar acceso al CPD. (Solo disponible para la oficina de Madrid)
- **Acceso al almacén**: Check para dar acceso al almacén. (Solo disponible para la oficina de Madrid)

En la pestaña de tarjetas de invitado, el campo de búsqueda permite filtrar los elementos que se muestran en la tabla, ya sea por su código,por la procedencia, por la tarjeta de control de acceso o por el nombre del empleado.

El botón de alta nos permitirá añadir una nueva Tarjeta Temporal o Permanente para usuarios externos. Al pulsarlo, nos abrirá una ventana con el formulario necesario para el alta. En este formulario contaremos con un botón de cancelar, por si queremos cancelar el alta; y el botón de guardar, que tras una validación previa, mandará los datos del formulario para que sean guardados en la base de datos.

Esta validación comprobará que se han rellenado todos los campos que están marcados como requeridos, no permitiendo guardar el empleado si esto no se cumple.

Las Tarjeta de invitado se compone de los siguientes campos:
- **Tipo Tarjeta**: Despegable para eegir entre Temporal o Permanente. (requerido)
- **Descripción**: Descripción de la tarjeta. (requerido)
- **Tarjeta**: Código de la tarjeta. (requerido)
- **Oficina**: lugar de procedencia de la tarjeta (Madrid o Cuenca). (requerido)
- **Fecha de Alta**: Fecha de alta de la tarjeta. (requerido)
- **Fecha de Baja**: Fecha de baja de la tarjeta. (requerido si es tarjeta temporal)


En cada pestaña, al final de cada fila hay dos iconos que realizan la función de botón para editar o eliminar la tarjeta.

- :fa-pencil: :  abre ventana con el formulario para editar los campos de los que se compone la tarjeta.
- :fa-trash: :  abre un cuadro de diálogo para cancelar o confirmar la eliminación de la tarjeta.

Con el resultado de cada acción (alta, modificación o eliminación), se mostrará un mensaje indicando si el proceso se ha completado correctamente o por el contrario, se ha producido un error.


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| dialogEdit | Elemento que determina la visibilidad de la ventana con el formulario para el alta o edición | boolean | true/false | false
| employeeCards | Elemento que recoge el listado de las tarjetas de los empleados | Array | | vacío 
| GuestCards | Elemento que recoge el listado de las tarjetas de invitado | Array | | vacío
| editedIndex | Elemento que recoge el índice de la tabla del elemento que se va a modificar | int | number | -1
| editedItem | Elemento que recoge la información de la tarjeta a dar de alta, editar o dar de baja | Object | | vacío
| footerProps | Elemento que recoge la configuración del footer de la tabla que muestra  el listado de tarjetas | Object | | vacío |
| headersEmployees | Elemento que recoge la información relativa a las cabeceras de la tabla de tarjetas de empleados | Array | |vacío
| headersGuestCards | Elemento que recoge la información relativa a las cabeceras de la tabla de tarjetas de invitados | Array | |vacío
| rules | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones | validations | | validations
| search | Elemento que recoge el contenido del campo de búsqueda | String | | vacío



## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getEmployees | Método que obtiene la lista de los empleados ||
| saveEmpleadoSelector | Método que guarda el empleado en el modal de alta de tarjetas temporales  ||
| changeOffice | Método que desactiva los check de acceso al CPD y al almacén si la oficina es la de Cuenca  ||
| openDialogEmpleados | Método que abre el selector de empleados ||
| addItemTarjetaInvitado | Método que abre el modal de dar de alta la tarjeta invitado ||
| addItemTarjetaTemporal | Método que abre el modal de dar de alta la tarjeta temporal de empleado ||
| editItemTarjetaInvitado | Método que abre el modal de editar la tarjeta invitado||
| editItemEmpleado | Método que abre el modal de editar la tarjeta empleado||
| actionSelection | Método que valida los campos del formulario y llama al método de editar un tarjeta de empleado ||
| updateCard | Método que manda la información recogida en el formulario al editar una tarjeta de empleado | Objeto con los datos dela tarjeta |
| updateView| Método que vacía la lista de tarjetas y la vuelva a llenar para actualizar la vista cuando se modifica o elimina una tarjeta de empleado||
| closeDelete | Método que cierra el modal de eliminar ||
| itemTextColor | Método que cambia el color del texto de las filas en las que no coincidan las tarjetas de intranet y control de acceso ||
| getAllEmployeeCards | Método que obtiene la lista de las tarjetas empleados y de las raspberrys y las une por el id del empleado | |
| getGuestCards |Método que obtiene la lista de las tarjetas invitados | |
| saveGuestCards | Método que manda la información de la tarjeta invitado a dar de alta | Objeto con los datos dela tarjeta |
| updateGuestCards | Método que manda la información recogida en el formulario al editar una tarjeta de invitado | Objeto con los datos dela tarjeta |
| saveTemporaryEmployeeCards | Método que manda la información de la tarjeta temporal de empleado a dar de alta | Objeto con los datos dela tarjeta |
| deleteExternalUserCardItem | Método que abre el modal eliminar tarjetas de invitado ||
| deleteExternalUserCardConfirm | Método que llama al metodo de eliminar tarjetas de invitado ||
| deleteExternalUserCard | Método que manda la tarjeta que se quiere eliminar | Objeto con los datos dela tarjeta |
| deleteEmployeeCardItem | Método que abre el modal eliminar tarjetas de empleado ||
| deleteEmployeeCardConfirm |Método que llama al metodo de eliminar tarjetas de empleado||
| deleteEmployeeCards | Método que manda la tarjeta que se quiere eliminar  | Objeto con los datos dela tarjeta |
| tipoTarjetaChangeAdd | Método que activa o desactiva algunos campos dependiendo del tipo de tarjeta en el modal de dar de alta tarjetas de invitado ||
| tipoTarjetaChangeEdit | Método que activa o desactiva algunos campos dependiendo del tipo de tarjeta en el modal de editar tarjetas de invitado||
| formatDate | Método fodifica el formato de la fecha | Objeto fecha |
| saveItemConfirm | Método que llama al metodo de dar de alta tarjetas de invitado ||
| updateItemConfirm |Método que llama al metodo de editar tarjetas de invitado ||
| saveTemporaryEmployeeCardsConfirm | Método que llama al metodo de dar de alta tarjetas temporales de empleados||




## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:|
|created| Evento que llama al servicio para listar todas las tarjetas ||