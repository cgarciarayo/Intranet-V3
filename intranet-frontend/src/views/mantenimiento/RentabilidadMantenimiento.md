# Mantenimiento Rentabilidad

Pantalla para la gestión del calculo de rentabilidad

## Basic use

La pantalla de matenimiento de rentabilidad calcula las imputaciones de los proyectos seleccionados, según las IAs en el rango especificado y rellena los resultados en los campos de ejecuciones correspondientes.
Al pulsar sobre el botón de calcular se ralizara el calculo de rentabilidad, en caso de que falle en algún punto de la ejecución se abrirá una ventana dialog indicando que no se a realizado con éxito, en cambio si todo funciona correctamente motrará una ventana dialog diciendo que todo se ha realizado correctamente.
Si aún no se ha finalizado el proceso, aparecerá un elemento loading activo con un texto indicando que todavia no ha acabado.
Sobre este boton se hace una primera evaluación a partir de la información de la fecha de inicio y fecha de fin. En caso de que no existan los campos de fecha, el boton se desactivará y se cambiará su color.

## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| -------:| 
| filter | Elemento que almacena la información recogida de la fecha de Inicio, de Fin y de los ids de los proyectos(opcional) | Array | | vacío |


## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| calculateProfitability | Método que contruye el filter con los parametros que recibe y se encarga de enviarlo a su endpoint correspondiente | {fechaInicioRango, fechaFinRango, idsProyecto} |

## Computed

| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|pageTitle | Método que recupera el valor del título de la página | |