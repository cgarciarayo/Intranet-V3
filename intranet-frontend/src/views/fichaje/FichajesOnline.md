# Fichaje

Modal para realizar el fichaje Online incluido en el Navbar mediante el icono de reloj.

## Basic use

Cuando realizamos click en el icono con forma de reloj situado en el Navbar, salta un modal
para realizar el fichaje. Si el usuario no está conectado, el reloj se mostrara en rojo y si 
el usuario se ha conectado, cambiara a verde. 
Según el estado de la conexion el modal se mostrará de una forma u otra. 
Si el usuario está desconectado, nos aparecerá un botón para realizar la conexion, si por el
contrario el usuario está conectado, se mostrara la hora de la última conexion, el tiempo
transcurrido desde ahi hasta el momento actual y el botón de pausar o desconectar. Si pausamos
nos aparecerá un nuevo modal, con la hora de la pausa y el tiempo transcurrido. 
Además aparecerá el historial de pausa, de las pausas que ha generado el empleado en la jornada.

Si volvemos a conectar aparecerá el modal de conectado y sino el de desconectado.

El color del reloj en pausa, se mostrará en naranja.


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| dialogFichajeOnline | Elemento que determina la visibilidad de la ventana dialog para realizar el fichaje | boolean | true/false | false
| estadoFichaje | Elemento que determina el estado del fichaje tanto dialog como icono del navbar| boolean | true/false | false
| horaFichaje | Elemento que muestra la hora de la ultima conexion del empleado | String | String | null
| horaPausa |Elemento que muestra la hora de la ultima pausa del empleado | String | String | null


## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getFormato | Método para dar formato a la hora de la conexion del fichaje  | Date hora
| getFormatoAux | Método para dar formato al tiempo transcurrido desde la conexión | Date tiempoConexion
| closeFichajeSelection | Método que cierra el dialog | vacío
| getFormatoPausa | Método para dar formato a la hora de conexion | String tiempoAux
| closePausa | Método para cerrar el dialog | vacío
| saveFichajeDesconexión | Método que llama al método que invoca al servicio para dar de alta un fichaje de desconexión y al de cerrar la ventana de dialog de fichaje | vacío
| saveFichajePause | Método que llama al método que invoca al servicio para dar de alta un fichaje de pausa y al de cerrar la ventana de dialog de fichaje | vacío
| saveFichaje | Método que llama al método que invoca al servicio para dar de alta un fichaje y al de cerrar la ventana de dialog de fichaje | vacío
| horaConexion | Método que invoca al servicio para obtener la hora de conexion del empleado | vacío
| tiempoTranscurrido | Método que invoca al servicio para obtener el tiempo de conexion transcurrido | vacío
| getTiemposPausa | Método que devuelve el historial de pausas del empleado en la jornada | vacio 
| poolData | Método que genera la actualización de los tiempos transcurridos cada segundo | vacio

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
