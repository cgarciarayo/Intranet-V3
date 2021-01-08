# Fichaje

Modal para realizar el fichaje Online

## Basic use

Cuando realizamos click en el icono con forma de reloj situado en el Navbar, salta un modal
para realizar el fichaje. Si el usuario no está conectado, el reloj se mostrara en rojo y si 
el usuario se ha conectado, cambiara a verde. 
Según el estado de la conexion el modal se mostrará de una forma u otra. 
Si el usuario está conectado, nos aparecerá un botón para realizar la conexion, si por el
contrario el usuario está conectado, se mostrara la hora de la última conexion, el tiempo
transcurrido desde ahi hasta el momento actual y el botón de desconectar. 


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| dialogFichajeOnline | Elemento que determina la visibilidad de la ventana dialog para realizar el fichaje | boolean | true/false | false
| estadoFichaje | Elemento que determina el estado del fichaje tanto dialog como icono del navbar| boolean | true/false | false
| hora | Elemento que muestra la hora de la ultima conexion del empleado | Date | Date | vacío
| tiempoConexion | Elemento que muestra el tiempo transcurrido del fichaje | Date | Date | vacío


## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getFormato | Método para dar formato a la hora de la conexion del fichaje  | Date hora
| getFormatoAux | Método para dar formato al tiempo transcurrido desde la conexión | Date tiempoConexion
| closeFichajeSelection | Método que cierra el dialog | vacío
| saveFichaje | Método que llama al método que invoca al servicio para dar de alta un fichaje y al de cerrar la ventana de dialog de fichaje | vacío
| horaConexion | Método que invoca al servicio para obtener la hora de conexion del empleado | vacío
| tiempoTranscurrido | Método que invoca al servicio para obtener el tiempo de conexion transcurrido | vacío
| secondsToString | Método que da formato al tiempo de conexion obtenido en el metodo anterior para representarlo correctamente por Front | tiempoConexion

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|pageTitle| Obtiene el titulo de la pagina|||

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|beforeUpdate| Evento que invoca a los métodos implicados en la actualización de los datos del modal para fichaje||