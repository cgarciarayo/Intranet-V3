# Fichaje

Modal para realizar el fichaje Online incluido en el Navbar mediante el icono de reloj.

## Basic use

Cuando realizamos click en el icono con forma de reloj situado en el Dasboard, salta un modal
para realizar el fichaje. Si el usuario no está conectado el reloj se mostrara en rojo, si 
el usuario está conectado se muestra en verde y si se ha pausado la conexión se muestra en naranja. 
Según el estado de la conexión el modal se mostrará de una forma u otra. 
Si el usuario está desconectado, nos aparecerá un botón para realizar la conexión y otro para cancelar y no hacer nada.
Si el usuario está conectado, se mostrara la hora de la última conexión, el tiempo transcurrido desde ahi hasta el 
momento actual y los botones de pausar o desconectar. 
Si está pausado aparecerá la hora de la pausa, el tiempo transcurrido, un botón para volver a conectar y aparecerá una 
tabla con el de las pausas que ha generado el empleado en la jornada actual.


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| dialogFichajeOnline | Elemento que determina la visibilidad de la ventana dialog para realizar el fichaje | boolean | true/false | false
| estadoFichaje | Elemento que determina el estado del fichaje tanto dialog como icono del navbar| boolean | true/false | false
| horaConexion | Elemento que almacena la fecha de la ultima conexión | Date | Date | null
| horaPausa |Elemento que almacena la fecha de la ultima pausa | Date | Date | null
| horaConexionString | Elemento que guarda la hora de la ultima conexión como un string para mostrarlo por pantalla | String | String | " "
| horaPausaString | Elemento que guarda la hora de la ultima pausa como un string para mostrarlo por pantalla | String | String | " "
| tiempoConexionString | Variable que guarda el tiempo desde que se hizo la conexión hasta el momento actual | Date | Date | Fecha y hora actual
| tiempoPausaString | Variable que guarda el tiempo transcurrido desde que se hizo una pausa hasta el momento actual | Date | Date| Fecha y hora actual
| intervalosPausa| Lista que almacena los intervalos de tiempo en los que se ha hecho una pausa en esta jornada | Array | Diccionario con una lista con las fechas de inicio y una lista con las fechas fin | []
| intervalosPausaInicio| Lista que almacena las horas en las que se inicia una pausa| Array | Date | []
| intervalosPausaFin | Lista que almacena las horas en las que se termina una pausa| Array | Date | []
| listaVacia | Booleano para indicar a la tabla con el registro de pausas que se muestre o no. Se muestra solo cuando hay datos sobre los tiempos de pausa| Boolean | true/false | false
| par | Como los datos de las pausas vienen de back con las horas de inicio y fin alternadas, se usa esta variable booleana como variable auxiliar para saber si la hora es de inicio o fin | Boolean| true/false | false,


## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| closeFichajeSelection | Método que cierra el dialog | vacío
| getFormatoHoraPausa | Método para dar formato a la hora de conexion | String tiempoAux
| closePausa | Método para cerrar el dialog | vacío
| saveFichajeDesconexión | Método que llama al método que invoca al servicio para dar de alta un fichaje de desconexión y al de cerrar la ventana de dialog de fichaje | vacío
| saveFichajePause | Método que llama al método que invoca al servicio para dar de alta un fichaje de pausa y al de cerrar la ventana de dialog de fichaje | vacío
| saveFichaje | Método que llama al método que invoca al servicio para dar de alta un fichaje y al de cerrar la ventana de dialog de fichaje | vacío
| horaConexion | Método que invoca al servicio para obtener la hora de conexion del empleado | vacío
| tiempoTranscurrido | Método que invoca al servicio para obtener el tiempo de conexion transcurrido | vacío
| getTiemposPausa | Método que devuelve el historial de pausas del empleado en la jornada | vacio 
| poolData | Método que genera la actualización de los tiempos transcurridos cada segundo | vacio
| getEstadoFichaje | Método que obtiene el código del estado actual del fichaje | vacío
| getHoraFichaje | Método pará obtener la hora de la última conexión realizada | vacío
| getHoraPausa | Método pará obtener la hora de la última pausa realizada | vacío
| getFormatTimeElapsedPause | Método para calcular y cargar en tiempoPausaString y horaPausaString los datos a mostrar por pantalla | vacío
| getFormatTimeElapsedConnection | Método para calcular y cargar en tiempoConexionString y horaConexionString los datos a mostrar por pantalla | vacío
## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|pageTitle| Obtiene el titulo de la pagina|||

## Mounted

| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|poolData| llama cada segundo a la actualización de tiempos transcurridos
|getTiemposPausa| llama al método que actualiza el historial de pausas

## BeforeDestroy

| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|clearInterval| llama al método poolData que se invocaba cada segundo

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
