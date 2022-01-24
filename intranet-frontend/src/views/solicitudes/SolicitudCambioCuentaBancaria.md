# Solicitudes Solicitud Cambio Cuenta Bancaria

Pantalla visualizar tu cuenta bancaria actual (Si existe en bbdd) y solicitar el cambio de numero de cuenta bancaria a uno nuevo.

## Basic use

La pantalla de Solicitud de cambio de cuenta bancaria cuenta con dos paneles diferenciados. En el panel superior se mostrara la Cuenta Bancaria Almacenada en base de datos si el usuario dispone de ella, si no es asi no se mostrara ese panel. El panel inferior mostrara un panel que permite introducir un nuevo numero de cuenta bancaria y adicionalmente un boton de guardar. Este panel inferior se mostrara siempre, tanto si el usuario dispone de una cuenta bancaria almacenada en bbdd como si no.


## Atributes

| Attribute | Description | Type | Accepted Values | Default |
| ---------:| :-----------| ----:| ---------------:| :-------| 
| `rules` | Elemento que contiene las diferentes reglas que pueden aplicarse para las validaciones. Ademas de validaciones personalizadas para el panel | validations | | validations
| `encryptedActualBankAccount` | Elemento que recoge numero de cuenta bancaria actual concatenado encriptado | string | text | ''
| `decryptedActualBankAccount` | Elemento que recoge numero de cuenta bancaria actual concatenado desencriptado | string | text | ''
| `encryptedNewBankAccount` | Elemento que recoge numero de cuenta bancaria nuevo concatenado encriptado | string | text | ''
| `decryptedNewBankAccount` | Elemento que recoge numero de cuenta bancaria nuevo concatenado desencriptado | string | text | '' |
| `actualBankAccount` | Elemento que recoge la información de la cuenta bancaria actual por partes. Usado para la correcta representacion en front | Object | | {
countryCode: '', controlDigit: '', bankCode: '', bankOfficeCode: '', bankControlDigit: '', bankAccountNumber: ''}
| `newBankAccount` | Elemento que recoge la información de la cuenta bancaria nueva por partes. Usado para la correcta representacion en front | Object | | {
countryCode: '', controlDigit: '', bankCode: '', bankOfficeCode: '', bankControlDigit: '', bankAccountNumber: ''} |


## Methods

| Method Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| getActualAccount | Método que llama al servicio que recupera la cuenta bancaria actual del empleado (Si la tiene en bbdd) ||
| sendNewAccount | Metodo que manda al back la nueva cuenta bancaria del empleado para que se genere la solicitud de cambio de cuenta bancaria ||
| splitAccountParts | Método que separa la cuenta bancaria en partes (Pais, entidad, codigo banco,etc)||
| joinAccountParts | Método que une la cuenta bancaria en un unico string partiendo de las distintas partes que contiene el iban (Pais, entidad, codigo banco,etc)||
| validate | Método que valida el formulario ||
| clearValidations | Método que elimina las validaciones del formulario ||
| saveItemConfirm | Método que valida si los parámetros del formulario son válidos para a continuación llamar a los métodos que invoca al servicio de alta/edición y cierran la ventana dialog. | |
| showErrorMessage | Método que muestra el mensaje de alerta de que ha habido un error en el proceso ||
| showSuccessMessage | Método que muestra el mensaje de alerta de que el proceso ha finalizado correctamente || |

## Computed
| Computed Name | Description | Parameters |
| ----------:| :------------| ---------:| 
| pageTitle | Método que recupera el titulo de la pagina en la que nos encontramos |
| oldBankAccountTitle | Método que recupera el titulo del formulario que contiene la cuenta bancaria actual |
| newBankAccountTitle | Método que recupera el titulo del formulario que sirve para introducir la nueva cuenta bancaria|

## Events

| Event Name | Description | Parameters |
| ----------:| :------------| ---------:| 
|mounted| Evento que invoca al servicio de recuperación la cuenta bancaria actual (oldBanckAccount) ||