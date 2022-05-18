# Solicitud Cambio Domicilio

Vista de consulta y modificiacion de datos de los domicilios habitual y provisional

## Basic use

Desde esta pantalla se podra consultar y modificar mediante un formulario los datos del domicilio habitual 
o del domicilio provisonal dependiendo de la pestaña en la que nos encontremos.

## Atributes
| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:|
| `modalInit` | Boolean que sirve para activar el modal de la fecha inicio| Boolean | Boolean | false
| `modalFin` | Boolean que sirve para activar el modal de la fecha fin| Boolean | Boolean | false
| `editForm` | Boolean que sirve para activar formulario| Boolean | Boolean | false
| `tabs` | Integer que guarda el id de la pestaña seleccionada en el front | Integer | Integer | null
| `tabItems` | Array que guarda los nombres de las pestañas | Array | String | [Domicilio Habitual, Domicilio Provisional]
| `rules` | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones. Ademas de validaciones personalizadas para el panel | validations | | validations
| `idCiaEmpleado`| Guarda el idCiaEmpleado del usuario actualmente logeado | Integer | Integer | -1
| `paises` |  Array que guarda los paises  | Array | Object | []
| `provincias` |  Array que guarda las provincias de España | Array | Object | []
| `editedDomicilio` |  Elemento que almacena la información mostrada en front y que se puede editar | Obejct | Object | 
| `domHabitual` | Elemento que recoge la información del domicilio habitual desde el back | Object| Object | 
| `domProvisional` |  Elemento que recoge la información del domicilio provisional desde el back | Object| Object |

## Methods
| Method Name | Description | Parameters |
| ----------:| :------------| ---------:|
|`getUserLogged`| Método para obtener los datos del usuario actualmente logeado en la web | vacío
|`retrieveUbicaciones`| Método para obtener la informacion de los domicilios habitual y provisonal del empleado logeado | vacío
|`showDomHabitual`| Método para mostrar en el formulario los dataos del domicilio habitual | vacío
|`showDomProvisional`|  Método para mostrar en el formulario los dataos del domicilio provisional | vacío
|`cancelForm`| Método para cancelar la edicion de los datos del formulario | vacío
|`getDomicilios`| Método para obtener los datos del domcilio habitual y provisional del empleado | vacío
|`saveDomicilio`| Método para guardar o actualizar los datos de los domicilios | vacío


## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:|
| `pageTitle` | Método que recupera el titulo de la pagina en la que nos encontramos |



## Mounted

| Mounted Name | Description | Parameters |
| ----------:| :------------| ---------:|
|`getUserLogged`| Método para obtener los datos del usuario actualmente logeado en la web | vacío
|`retrieveUbicaciones`| Método para obtener la informacion de los domicilios habitual y provisonal del empleado logeado | vacío

