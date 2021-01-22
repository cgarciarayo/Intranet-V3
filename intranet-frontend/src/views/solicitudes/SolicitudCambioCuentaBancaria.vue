<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4">
        <!-- Form para mostrar Cuenta Bancaria Anterior -->
            <v-form ref="formCuentaActual" :disabled="true" v-if="encryptedActualBankAccount.length>0">
              <v-card tile>
                <v-card-title>
                  <span class="headline">{{ oldBankAccountTitle }}</span></v-card-title>
                <v-card-text>
                  <v-container>
                  <v-row justify="space-between">
                      <v-col cols="12" md="1" >
                        <v-text-field
                          v-model.trim="actualBankAccount.countryCode"
                           type="text"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="1">
                        <v-text-field
                          v-model.number="actualBankAccount.controlDigit"
                          type="text"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="2">
                        <v-text-field
                          v-model.number="actualBankAccount.bankCode"
                          type="text"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="2">
                        <v-text-field
                          v-model.number="actualBankAccount.bankOfficeCode"
                          type="text"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="2">
                        <v-text-field
                          v-model.number="actualBankAccount.bankControlDigit"
                          type="text"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="4">
                        <v-text-field
                          v-model.number="actualBankAccount.bankAccountNumber"
                          type="text"
                        ></v-text-field>
                      </v-col>
                  </v-row>
                  </v-container>
                </v-card-text>
              </v-card>
            </v-form>

            <!-- Form  para introducir la nueva Cuenta Bancaria-->
            <v-form ref="formNuevaCuenta" v-model="isValid">
              <v-card tile>
                <v-card-title>
                  <span class="headline">{{ newBankAccountTitle }}</span></v-card-title>
                <v-card-text>
                  <v-container>
                  <v-row justify="space-between">
                      <v-col cols="12" md="1" >
                        <v-text-field
                          v-model.trim="newBankAccount.countryCode"
                          :rules="[rules.validations.required,rules.validations.alphanumeric,rules.length2ValidationMax,rules.length2ValidationMin]"
                          :label="$t('lCountryCode')"
                           type="text"
                           counter="2"
                           :maxlength="2"
                           :disabled="true"
                           ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="1">
                        <v-text-field
                          v-model.trim="newBankAccount.controlDigit"
                          :rules="[rules.validations.required,rules.numeric,rules.length2ValidationMax,rules.length2ValidationMin]"
                          :label="$t('lControlDigit')"
                          type="text"
                          counter="2"
                          :maxlength="2"
                          :placeholder="$t('lRequiredPlaceholder')"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="2">
                        <v-text-field
                          v-model.trim="newBankAccount.bankCode"
                          :rules="[rules.validations.required,rules.numeric,rules.length4ValidationMax,rules.length4ValidationMin]"
                          :label="$t('lBankCode')"
                          type="text"
                          counter="4"
                          :maxlength="4"
                          :placeholder="$t('lRequiredPlaceholder')"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="2">
                        <v-text-field
                          v-model.trim="newBankAccount.bankOfficeCode"
                          :rules="[rules.validations.required,rules.numeric,rules.length4ValidationMax,rules.length4ValidationMin]"
                          :label="$t('lBankOfficeCode')"
                          type="text"
                          counter="4"
                          :maxlength="4"
                          :placeholder="$t('lRequiredPlaceholder')"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="2">
                        <v-text-field
                          v-model.trim="newBankAccount.bankControlDigit"
                          :rules="[rules.validations.required,rules.numeric,rules.length2ValidationMax,rules.length2ValidationMin]"
                          :label="$t('lControlDigit')"
                          type="text"
                          counter="2"
                          :maxlength="2"
                          :placeholder="$t('lRequiredPlaceholder')"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="12" md="4">
                        <v-text-field
                          v-model.trim="newBankAccount.bankAccountNumber"
                          :rules="[rules.validations.required,rules.numeric,rules.length10ValidationMax,rules.length10ValidationMin]"
                          :label="$t('lAccountNumber')"
                          type="text"
                          counter="10"
                          :maxlength="10"
                          :placeholder="$t('lRequiredPlaceholder')"
                        ></v-text-field>
                      </v-col>
                  </v-row>
                  </v-container>
                </v-card-text>
              </v-card>
            </v-form>
            <!-- Boton solicitud cambio-->
              <v-card tile>
                  <v-container>
                  <v-row justify="end">
                         <v-btn color="primary" @click="saveItemConfirm" :disabled="!isValid">{{ $t('bSave') }}</v-btn>
                  </v-row>
                  </v-container>
              </v-card>

          <!-- overlay and loading -->
          <v-dialog v-model="overlay" fullscreen full-width>
            <v-overlay :value="overlay"></v-overlay>
            <v-container fluid fill-height >
              <v-layout justify-center align-center>
                <v-progress-circular
                  indeterminate color="primary">
                </v-progress-circular>
              </v-layout>
            </v-container>
          </v-dialog>

            <!-- Footer -->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
      </v-card>
    </div>
  </div>
</template>

<script>
import { solicitudCambioCuentaBancariaService } from '@/services/solicitudes/solicitudCambioCuentaBancaria.service'
import validations from '@/mixins/validations'
import { Decrypt, Encrypt, keyStr, salt, iv, keySizeFront, iterationCountFront } from '@/mixins/CryptoUtilsAES.js'
import {gestionarAvisos,gestionarErrores} from '@/mixins/gestionAvisos.js'
const numericRegex = /^[0-9]*$/

export default {
  data () {
    return {
      dialogSave: false,
      rules: {
        validations: validations,
        length2ValidationMax: value => {
          return (value.toString().length <= 2 || this.$t('lMaxLength2'))
        },
        length4ValidationMax: value => {
          return (value.toString().length <= 4 ||  this.$t('lMaxLength4'))
        },
        length10ValidationMax: value => {
          return (value.toString().length <= 10 || this.$t('lMaxLength10'))
        },
        numeric: value => {
          return (numericRegex.test(value) || this.$t('lNumeric'))
        },
        length2ValidationMin: value => {
          return (value.toString().length >= 2 || this.$t('lMinLength2'))
        },
        length4ValidationMin: value => {
          return (value.toString().length >= 4 || this.$t('lMinLength4'))
        },
        length10ValidationMin: value => {
          return (value.toString().length >= 10 || this.$t('lMinLength10'))
        }
      },
      encryptedActualBankAccount: '',
      decryptedActualBankAccount: '',
      actualBankAccount: {
        countryCode: '',
        controlDigit: '',
        bankCode: '',
        bankOfficeCode: '',
        bankControlDigit: '',
        bankAccountNumber: ''
      },
      encryptedNewBankAccount: '',
      decryptedNewBankAccount: '',
      newBankAccount: {
        countryCode: 'ES',
        controlDigit: '',
        bankCode: '',
        bankOfficeCode: '',
        bankControlDigit: '',
        bankAccountNumber: ''
      },
      defaultAccount: {
        countryCode: 'ES',
        controlDigit: '',
        bankCode: '',
        bankOfficeCode: '',
        bankControlDigit: '',
        bankAccountNumber: ''
      },
      isValid: true,
      overlay: false
    }
  },
  methods: {
    getActualAccount () {
      solicitudCambioCuentaBancariaService.retrieveActualAccount()
        .then((response) => {
          this.encryptedActualBankAccount = response.data
          this.decryptedActualBankAccount = Decrypt(salt, iv, keyStr, keySizeFront, iterationCountFront, this.encryptedActualBankAccount)
          this.splitAccountParts(this.decryptedActualBankAccount)
        })
        .catch((error) => {
          console.log(error)
          gestionarErrores(error,'error',this.$t('tErrorAlert'),this.$t('e' + error.response.status));
        })
    },
    splitAccountParts (accountBank) {
      this.actualBankAccount.countryCode = accountBank.slice(0, 2)
      this.actualBankAccount.controlDigit = accountBank.slice(2, 4)
      this.actualBankAccount.bankCode = accountBank.slice(4, 8)
      this.actualBankAccount.bankOfficeCode = accountBank.slice(8, 12)
      this.actualBankAccount.bankControlDigit = accountBank.slice(12, 14)
      this.actualBankAccount.bankAccountNumber = accountBank.slice(14, 24)
    },
    joinAccountParts () {
      this.decryptedNewBankAccount = this.newBankAccount.countryCode +
      this.newBankAccount.controlDigit + this.newBankAccount.bankCode +
      this.newBankAccount.bankOfficeCode + this.newBankAccount.bankControlDigit + this.newBankAccount.bankAccountNumber
    },
    sendNewAccount () {
      this.encryptedNewBankAccount = Encrypt(salt, iv, keyStr, keySizeFront, iterationCountFront, this.decryptedNewBankAccount)
      this.overlay = true
      solicitudCambioCuentaBancariaService.updateAccount(this.encryptedNewBankAccount)
        .then((response) => {
          console.log(response)
          this.getActualAccount()
          this.overlay = false
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterBankAccount'));
        })
        .catch((error) => {
          console.log(error)
          this.overlay = false
          gestionarErrores(error,'error',this.$t('tErrorAlert'),this.$t('e' + error.response.status))
        })
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.joinAccountParts()
        if (this.validationIBAN(this.decryptedNewBankAccount)) { // Validamos el tamaño del numero completo antes de hacer nada
          this.sendNewAccount()
          this.close()
        } else {
          console.log('error');
          gestionarAvisos('error',this.$t('tErrorAlert'),this.$t('lErrorAlertBankAccountValidation'));
        }
      }
    },
    close () {
      this.clearForm()
      this.clearValidations()
    },
    validate () {
      return this.$refs.formNuevaCuenta.validate()
    },
    clearValidations () {
      if (this.$refs.formNuevaCuenta) {
        return this.$refs.formNuevaCuenta.resetValidation()
      }
    },
    clearForm () {
      this.newBankAccount = Object.assign({}, this.defaultAccount)
    },
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    showSuccessMessage (message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    },
    validationIBAN(decryptedAccount){
      let esLenght = 24
      let iban = String(decryptedAccount).toUpperCase().replace(/[^A-Z0-9]/g, '')
      let code = iban.match(/^([A-Z]{2})(\d{2})([A-Z\d]+)$/)
      if (!code || iban.length !== esLenght) {
        return false
      }
      let digits = (code[3] + code[1] + code[2]).replace(/[A-Z]/g, function (letter) {
        return letter.charCodeAt(0) - 55
      })
      let checksum = digits.slice(0, 2), fragment
      for (var offset = 2; offset < digits.length; offset += 7) {
        fragment = String(checksum) + digits.substring(offset, offset + 7)
        checksum = parseInt(fragment, 10) % 97
      }
      return parseFloat(checksum) === 1;
    }
  },
  computed: {
    newBankAccountTitle () {
      return this.$t('tNewBankAccount')
    },
    oldBankAccountTitle () {
      return this.$t('tActualBankAccount')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getActualAccount()
  }
}
</script>
