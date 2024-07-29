<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
    >
    </dialog-avisos>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"
    />
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="mt-5 mb-5 ml-0">
        <div v-if="pageTitle"><h2>{{ this.pageTitle }}</h2></div>
      </v-row>
      <v-row>
        <v-form ref="formCuentaActual" class="mx-3" v-if="encryptedActualBankAccount">
          <v-row><p class="mx-3 mt-2"> {{ this.$t('tActualBankAccount') }} </p></v-row>
          <v-row justify="space-between">
            <v-col cols="12" lg="1" md="1" sm="6">
              <v-text-field v-model.trim="actualBankAccount.countryCode"
                            type="text"
                            outlined
                            readonly
                            class="text-field-class">
              </v-text-field>
            </v-col>
            <v-col cols="12" lg="2" md="2" sm="6">
              <v-text-field outlined
                            readonly
                            class="text-field-class"
                            v-model.number="actualBankAccount.controlDigit"
                            type="text"
              ></v-text-field>
            </v-col>
            <v-col cols="12" lg="2" md="2" sm="6">
              <v-text-field outlined
                            readonly
                            class="text-field-class"
                            v-model.number="actualBankAccount.bankCode"
                            type="text"
              ></v-text-field>
            </v-col>
            <v-col cols="12" lg="2" md="2" sm="6">
              <v-text-field outlined
                            readonly
                            class="text-field-class"
                            v-model.number="actualBankAccount.bankOfficeCode"
                            type="text"
              ></v-text-field>
            </v-col>
            <v-col cols="12" lg="2" md="2" sm="6">
              <v-text-field outlined
                            readonly
                            class="text-field-class"
                            v-model.number="actualBankAccount.bankControlDigit"
                            type="text"
              ></v-text-field>
            </v-col>
            <v-col cols="12" lg="3" md="3" sm="6">
              <v-text-field outlined
                            readonly
                            class="text-field-class"
                            v-model.number="actualBankAccount.bankAccountNumber"
                            type="text"
              ></v-text-field>
            </v-col>
          </v-row>
        </v-form>
        <!-- Form para introducir la nueva Cuenta Bancaria-->
        <v-form ref="formNuevaCuenta" v-model="isValid" class="mx-3">
          <v-row v-if="encryptedActualBankAccount"><p class="mx-3 mt-2"> {{ this.$t('tNewBankAccount') }} </p>
          </v-row>
          <v-row>
            <v-col cols="12" lg="1" md="1" sm="6">
              <v-text-field
                  outlined
                  class="text-field-class"
                  v-model.trim="newBankAccount.countryCode"
                  :rules="[rules.validations.required, rules.validations.alphanumeric, rules.length2ValidationMax, rules.length2ValidationMin]"
                  :label="$t('lCountryCode')"
                  type="text"
                  counter="2"
                  :maxlength="2"
                  :disabled="true"
              ></v-text-field>
            </v-col>
            <v-col cols="12" lg="2" md="2" sm="6">
              <v-text-field
                  outlined
                  class="text-field-class"
                  v-model.trim="newBankAccount.controlDigit"
                  :rules="[rules.validations.required, rules.numeric, rules.length2ValidationMax, rules.length2ValidationMin]"
                  :label="$t('lControlDigit')"
                  type="text"
                  counter="2"
                  :maxlength="2"
                  :placeholder="$t('lRequiredPlaceholder')"
              ></v-text-field>
            </v-col>
            <v-col cols="12" lg="2" md="2" sm="6">
              <v-text-field
                  outlined
                  class="text-field-class"
                  v-model.trim="newBankAccount.bankCode"
                  :rules="[rules.validations.required, rules.numeric, rules.length4ValidationMax, rules.length4ValidationMin]"
                  :label="$t('lBankCode')"
                  type="text"
                  counter="4"
                  :maxlength="4"
                  :placeholder="$t('lRequiredPlaceholder')"
              ></v-text-field>
            </v-col>
            <v-col cols="12" lg="2" md="2" sm="6">
              <v-text-field
                  outlined
                  class="text-field-class"
                  v-model.trim="newBankAccount.bankOfficeCode"
                  :rules="[rules.validations.required, rules.numeric, rules.length4ValidationMax, rules.length4ValidationMin]"
                  :label="$t('lBankOfficeCode')"
                  type="text"
                  counter="4"
                  :maxlength="4"
                  :placeholder="$t('lRequiredPlaceholder')"
              ></v-text-field>
            </v-col>
            <v-col cols="12" lg="2" md="2" sm="6">
              <v-text-field
                  outlined
                  class="text-field-class"
                  v-model.trim="newBankAccount.bankControlDigit"
                  :rules="[rules.validations.required, rules.numeric, rules.length2ValidationMax, rules.length2ValidationMin]"
                  :label="$t('lControlDigit')"
                  type="text"
                  counter="2"
                  :maxlength="2"
                  :placeholder="$t('lRequiredPlaceholder')"
              ></v-text-field>
            </v-col>
            <v-col cols="12" lg="3" md="3" sm="6">
              <v-text-field
                  outlined
                  class="text-field-class"
                  v-model.trim="newBankAccount.bankAccountNumber"
                  :rules="[rules.validations.required, rules.numeric, rules.length10ValidationMax, rules.length10ValidationMin]"
                  :label="$t('lAccountNumber')"
                  type="text"
                  counter="10"
                  :maxlength="10"
                  :placeholder="$t('lRequiredPlaceholder')"
              ></v-text-field>
            </v-col>
          </v-row>
        </v-form>
      </v-row>
      <v-row class="justificacion-botonera">
        <v-btn color="primary" class="ml-3 mt-3 mb-3" @click="saveItemConfirm" :disabled="!isValid">{{
            $t('bSave')
          }}
        </v-btn>
      </v-row>
    </v-card>
  </div>
</template>

<script>
import { solicitudCambioCuentaBancariaService } from '@/services/solicitudes/solicitudCambioCuentaBancaria.service'
import validations from '@/mixins/validations'
import { decrypt, encrypt } from '@/mixins/cryptoUtilsAES.js'
import dialogAvisos from "@/components/Avisos/Dialog";
import LoadSpinner from '../../components/LoadSpinner.vue'

const numericRegex = /^\d*$/

export default {
  components: {
    dialogAvisos,
    LoadSpinner
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,

      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',

      dialogSave: false,
      rules: {
        validations: validations,
        length2ValidationMax: value => {
          return (value.toString().length <= 2 || this.$t('lMaxLength2'))
        },
        length4ValidationMax: value => {
          return (value.toString().length <= 4 || this.$t('lMaxLength4'))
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
    }
  },
  methods: {
    activaSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivaSpinner() {
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp()
      }
    },
    async getActualAccount() {
      try {
        const response = await solicitudCambioCuentaBancariaService.retrieveActualAccount();

        if (response && response.data && response.data.encrypted && response.data.salt && response.data.iv) {
          this.encryptedActualBankAccount = response.data;

          // Convierte el objeto a una cadena JSON para ver sus propiedades
          console.log("encryptedActualBankAccount Resultado:", JSON.stringify(response.data, null, 2));

          const decryptedData = decrypt(
            this.encryptedActualBankAccount.encrypted,
            this.encryptedActualBankAccount.salt,
            this.encryptedActualBankAccount.iv
          );
          console.log('DecryptedData:', decryptedData);

          this.decryptedActualBankAccount = decryptedData;
          this.splitAccountParts(this.decryptedActualBankAccount);
        } else {
          console.error('No se recibieron datos del servidor');
        }
      } catch (error) {
        console.error('Error al obtener la cuenta bancaria:', error);
        this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response?.data?.errorKey), false, false);
      }
    },
    splitAccountParts(accountBank) {
      console.log(accountBank);
      if (typeof accountBank === 'string') {
        this.actualBankAccount.countryCode = accountBank.slice(0, 2);
        this.actualBankAccount.controlDigit = accountBank.slice(2, 4);
        this.actualBankAccount.bankCode = accountBank.slice(4, 8);
        this.actualBankAccount.bankOfficeCode = accountBank.slice(8, 12);
        this.actualBankAccount.bankControlDigit = accountBank.slice(12, 14);
        this.actualBankAccount.bankAccountNumber = accountBank.slice(14);
      } else {
        console.error('accountBank is not a string:', accountBank);
      }
    },
    joinAccountParts() {
      this.decryptedNewBankAccount = this.newBankAccount.countryCode +
        this.newBankAccount.controlDigit + this.newBankAccount.bankCode +
        this.newBankAccount.bankOfficeCode + this.newBankAccount.bankControlDigit + this.newBankAccount.bankAccountNumber;
    },
    async sendNewAccount() {
      try {
        console.log(this.decryptedNewBankAccount);

        const encryptedAccount = encrypt(this.decryptedNewBankAccount);
        this.encryptedNewBankAccount = {
          encryptedAccount: encryptedAccount,
          salt: encryptedAccount.salt,
          iv: encryptedAccount.iv
        };

        console.log(this.encryptedNewBankAccount.encryptedAccount);

        this.message = this.$t('lSaving');
        this.activaSpinner();

        await solicitudCambioCuentaBancariaService.updateAccount(this.encryptedNewBankAccount);

        await this.getActualAccount();
        this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterBankAccount'), false, false);
      } catch (error) {
        this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false);
      } finally {
        this.desactivaSpinner();
      }
    },
    saveItemConfirm() {
      if (this.validate()) {
        this.joinAccountParts();
        if (this.validationIBAN(this.decryptedNewBankAccount)) {
          this.sendNewAccount();
          this.close();
        } else {
          this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('lErrorAlertBankAccountValidation'), false, false);
        }
      }
    },
    close() {
      this.clearForm();
      this.clearValidations();
    },
    validate() {
      return this.$refs.formNuevaCuenta.validate();
    },
    clearValidations() {
      if (this.$refs.formNuevaCuenta) {
        return this.$refs.formNuevaCuenta.resetValidation();
      }
    },
    clearForm() {
      this.newBankAccount = { ...this.defaultAccount };
    },
    validationIBAN(decryptedAccount) {
      let esLenght = 24;
      let iban = String(decryptedAccount).toUpperCase().replace(/[^A-Z0-9]/g, '');
      let code = iban.match(/^([A-Z]{2})(\d{2})([A-Z\d]+)$/);
      if (!code || iban.length !== esLenght) {
        return false;
      }
      let digits = (code[3] + code[1] + code[2]).replace(/[A-Z]/g, function (letter) {
        return letter.charCodeAt(0) - 55;
      });
      let checksum = digits.slice(0, 2), fragment;
      for (let offset = 2; offset < digits.length; offset += 7) {
        fragment = String(checksum) + digits.substring(offset, offset + 7);
        checksum = parseInt(fragment, 10) % 97;
      }
      return parseFloat(checksum) === 1;
    }
  },

  computed: {
    newBankAccountTitle() {
      return this.$t('tNewBankAccount');
    },
    oldBankAccountTitle() {
      return this.$t('tActualBankAccount');
    },
    pageTitle() {
      return this.$route.meta.title;
    }
  },

  mounted() {
    this.getActualAccount();
  }
}
</script>

<style scoped>
.cabeceraStyle {
  padding-left: 40px;
  padding-right: 40px;
  padding-bottom: 20px;
  padding-top: 20px;
  margin: 10px;
}
</style>