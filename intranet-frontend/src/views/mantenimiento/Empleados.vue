<template>
  <div>
    <componente-cabecera  ref="componenteCabecera"
                          :page-title="pageTitle"
                          :search="search"
                          :filter-search-function="filterSearchFunction"
                          :flag-filter-active="true"
                          :filter-active-function="toggleFilterCheckbox"
                          :flag-search="true"
                          :add-function="addItem">
    </componente-cabecera>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <v-dialog v-model="dialog" @click:outside="close" persistent max-width="78%">
      <v-form ref="form">
        <v-card tile>
          <v-card-title>
            <span class="headline ml-2 mt-2">{{ itemDialogTitle }}</span></v-card-title>
          <v-card-text>
            <v-container>
              <v-row>
                <v-col cols="12" sm="6" md="4">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model="editedItem.idCiaEmpleado"
                      :rules="[rules.required, rules.noNegativeValue]"
                      :label="$t('lCode')"
                      type="number"
                      append-icon="mdi-numeric"
                      :disabled="!idCiaEditable"
                      min="0"
                  ></v-text-field>
                </v-col>

                <v-col cols="12" sm="6" md="4">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model="editedItem.horasSemanales"
                      :rules="[rules.required, rules.noNegativeValue]"
                      :label="$t('lHoursPerWeek')"
                      type="number"
                      append-icon="mdi-calendar-clock"
                      min="0"
                      max="40"
                      oninput="if(Number(this.value) > Number(this.max)) this.value = this.max;"
                  ></v-text-field>
                </v-col>
                <v-col cols="12" sm="6" md="2">
                  <v-menu
                      class="px-4 ma-4"
                      v-model="calendarRegisterDate"
                      :close-on-content-click="false"
                      transition="scale-transition"
                      offset-y>
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                          outlined
                          class="text-field-class"
                          append-icon="mdi-calendar-month-outline"
                          @click:append="on.click"
                          :value="setSeparatorToDatePickerDays(editedItem.fechaAltaCia)" readonly
                          :label="$t('lEmployeeJoiningDate') "
                          v-bind="attrs" v-on="on" @click:clear="editedItem.fechaAltaCia=''">
                      </v-text-field>
                    </template>
                    <v-date-picker
                        @input="calendarRegisterDate = false"
                        v-if="calendarRegisterDate"
                        v-model="editedItem.fechaAltaCia"
                        :max="editedItem.fechaBajaCia"
                        width="300"
                        locale="es-ES"
                        first-day-of-week="1"
                    >
                    </v-date-picker>
                  </v-menu>
                </v-col>
                <v-col cols="12" sm="6" md="2">
                  <v-menu
                      class="px-4 ma-4"
                      v-model="calendarLeavingDate"
                      :close-on-content-click="false"
                      transition="scale-transition"
                      offset-y>
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                          outlined
                          class="text-field-class"
                          append-icon="mdi-calendar-month-outline"
                          :value="setSeparatorToDatePickerDays(editedItem.fechaBajaCia)"
                          @click:append="on.click"
                          readonly
                          :label="$t('lEmployeeLeavingDate') "
                          v-bind="attrs" v-on="on" @click:clear="editedItem.fechaBajaCia=''">
                      </v-text-field>
                    </template>
                    <v-date-picker
                        @input="calendarLeavingDate = false"
                        v-if="calendarLeavingDate"
                        v-model="editedItem.fechaBajaCia"
                        :min="editedItem.fechaAltaCia"
                        width="300"
                        locale="es-ES"
                        first-day-of-week="1"
                    >
                    </v-date-picker>
                  </v-menu>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="12" sm="4" md="4">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model="editedItem.nombre"
                      :rules="[rules.required,rules.notEmptyText]"
                      :label="$t('lName')"
                      :placeholder="$t('lRequiredPlaceholder')"
                      append-icon="mdi-account-outline"
                  ></v-text-field>
                </v-col>

                <v-col cols="12" sm="4" md="4">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model="editedItem.primerApellido"
                      :rules="[rules.required,rules.notEmptyText]"
                      :label="$t('lSurname')"
                      :placeholder="$t('lRequiredPlaceholder')"
                      append-icon="mdi-account-outline"
                  ></v-text-field>
                </v-col>

                <v-col cols="12" sm="4" md="4">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model="editedItem.segundoApellido"
                      :label="$t('lSecondSurname')"
                      :placeholder="$t('lRequiredPlaceholder')"
                      append-icon="mdi-account-outline"
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="12" sm="6" md="3">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model="editedItem.email"
                      :rules="[rules.required,rules.email]"
                      :label="$t('lEmail')"
                      :placeholder="$t('lRequiredPlaceholder')"
                      type="Email"
                      append-icon="mdi-email-outline"
                  ></v-text-field>
                </v-col>

                <v-col cols="12" sm="6" md="3">
                  <v-select
                      outlined
                      class="v-selector-class"
                      v-model="editedItem.idPuesto"
                      :items="positions"
                      :item-text="item => item.nombre"
                      item-value="idPuesto"
                      :label="$t('lPosition')"
                      :placeholder="$t('lRequiredPlaceholder')"
                      :rules="[rules.required]"
                      append-icon="mdi-graph-outline"
                  ></v-select>
                </v-col>

                <v-col cols="12" sm="6" md="3">
                  <v-select
                      outlined
                      class="v-selector-class"
                      v-model="editedItem.idOficina"
                      :items="offices"
                      :item-text="item => item.nombre"
                      item-value="idOficina"
                      :label="$t('lOffice')"
                      :placeholder="$t('lRequiredPlaceholder')"
                      :rules="[rules.required]"
                      append-icon="mdi-office-building-marker-outline"
                      @change="onChangeOffice()"
                  ></v-select>
                </v-col>
                <v-col cols="12" sm="6" md="3" >
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model="editedItem.tarjeta"
                      :label="$t('lCard')"
                      append-icon="mdi-smart-card-outline"
                  ></v-text-field>
                </v-col>
              </v-row>

              <v-row>
                <v-col cols="12" sm="2">
                  <v-tooltip content-class="custom-tooltip" top :disabled="!checksCPDAlmacenDisabled">
                    <template v-slot:activator="{ on }">
                      <div v-on="on">
                        <v-checkbox
                            v-model="editedItem.accesoCPD"
                            :label="$t('lAccessCPD')"
                            append-icon="mdi-server-security"
                            :disabled="checksCPDAlmacenDisabled"
                            style="width: fit-content"
                            class="margenIzquierdo"
                        >
                        </v-checkbox>
                      </div>
                    </template>
                    <span>{{ $t('tAccessCPDOnlyMadrid')}}</span>
                  </v-tooltip>
                </v-col>
                <v-col cols="12" sm="2">
                  <v-tooltip content-class="custom-tooltip" top :disabled="!checksCPDAlmacenDisabled">
                    <template v-slot:activator="{ on }">
                      <div v-on="on" class="my-0">
                        <v-checkbox
                            v-model="editedItem.accesoAlmacen"
                            :label="$t('lAccessAlmacen')"
                            append-icon="mdi-warehouse"
                            :disabled="checksCPDAlmacenDisabled"
                            style="width: fit-content">
                        </v-checkbox>
                      </div>
                    </template>
                    <span>{{ $t('tAccessAlmacenOnlyMadrid')}}</span>
                  </v-tooltip>
                </v-col>
                <v-col cols="12" sm="3" class="mt-4">
                  <v-checkbox
                      v-model="editedItem.excluidoNotificaciones"
                      :label="$t('lExcludeNotifications')"
                      append-icon="mdi-bell-remove-outline"
                      style="width: fit-content; margin-top: -1px">
                  </v-checkbox>
                </v-col>
                <v-col cols="12" sm="4" class="mt-4">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model="decryptedActualBankAccountSliced"
                      :label="$t('lBankAccountNumber')"
                      append-icon="mdi-bank-outline"
                      disabled
                  ></v-text-field>
                </v-col>
                <v-col cols="12" sm="1" class="mt-4" >
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon
                          v-bind="attrs"
                          v-on="on"
                          type="button"
                          v-clipboard:copy="decryptedActualBankAccountSliced"
                          v-clipboard:success="onCopy"
                          v-clipboard:error="onError"
                          :disabled="bankAccountNumberIsEmpty"
                          style="margin-top: 4px"
                      >mdi-content-copy</v-icon>

                    </template>
                    <span>{{ $t('ttCopyBankAccountNumber') }}</span>
                  </v-tooltip>
                </v-col>
              </v-row>
              <v-divider class="my-3"></v-divider>
              <v-row>
                <v-col cols="12">
                  <h3>{{ $t('tVacations') }}</h3>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="12" sm="4" v-show="isEditEmployee === true">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      v-model="editedItem.diasVacacionesPasado"
                      :label="pastHolidaysDaysTitle"
                      type="number"
                      :disabled="true"
                      min="0"
                  >
                  </v-text-field>
                </v-col>

                <v-col cols="12" sm="4"
                       v-show="editedItem.diasVacacionesPasado > 0
                         || editedItem.vacacionesPasadoNoCaducan === true">
                  <v-checkbox
                      v-model="editedItem.vacacionesPasadoNoCaducan"
                      label="No caducan"
                  >
                  </v-checkbox>
                </v-col>

                      <v-col cols="12" sm="4">
                        <v-text-field
                            outlined
                            class="text-field-class"
                            v-model="editedItem.diasVacacionesPresente"
                            :label="holidaysDaysTitle"
                            type="number"
                            min="0"
                            item-value="diasVacacionesPresente"
                            :disabled="true"
                        >
                        </v-text-field>
                      </v-col>

                      <v-col cols="12" sm="4" v-show="isEditEmployee === true">
                        <v-text-field
                            outlined
                            class="text-field-class"
                            v-model="editedItem.diasVacacionesFuturo"
                            :label="futureHolidaysDaysTitle"
                            type="number"
                            min="0"
                            :disabled="true"
                        >
                        </v-text-field>
                      </v-col>
                      <v-spacer></v-spacer>
                      <v-spacer></v-spacer>
                    </v-row>
                    <v-divider class="my-3"></v-divider>
                    <v-row>
                      <v-col cols="12" sm="4">
                        <v-autocomplete
                            outlined
                            class="text-field-class"
                            v-model="editedItem.idCiaManager"
                            :items="managers"
                            :item-text="item => item.idCiaEmpleado+' - '+item.nombre +' '+item.primerApellido +' '+item.segundoApellido"
                            :item-disabled="item => editedItem.idCiaEmpleado === item.idCiaEmpleado"
                            item-value="idCiaEmpleado"
                            :label="$t('lManager')"
                            type="String"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :rules="[rules.required]"
                        >
                        </v-autocomplete>
                      </v-col>
                      <v-spacer></v-spacer>
                      <v-spacer></v-spacer>
                    </v-row>
                    </v-container>

          </v-card-text>

          <v-card-actions>
            <v-row class="mx-2 mb-3">
              <v-col cols="auto">
                <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" 
                       @click="close"
                >{{ $t('bCancel') }}</v-btn>
              </v-col>
            </v-row>
          </v-card-actions>
        </v-card>
      </v-form>
    </v-dialog>
    <componente-tabla class="pt-5" :elements="filteredElements" :headers="headers"
    :call-edit="editItem"></componente-tabla>
  </div>
</template>

<script>
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import { solicitudCambioCuentaBancariaService } from '@/services/solicitudes/solicitudCambioCuentaBancaria.service'
import { puestosService } from '@/services/mantenimiento/puestos.service'
import { oficinasService } from '@/services/oficinas/oficinas.service'
import validations from '@/mixins/validations'
import Vue from 'vue'
import VueClipboard from 'vue-clipboard2'
import {Decrypt, iterationCountFront, iv, keySizeFront, keyStr, salt} from '@/mixins/cryptoUtilsAES'
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";

Vue.use(VueClipboard)
VueClipboard.config.autoSetContainer = true
const originView = 'empleados'

export default {
  name: 'empleados',
  mixins:[dateFormatting],
  components: {
    componenteTabla,
    ComponenteCabecera,
    dialogAvisos
  },
  data () {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      isAdmin: false,
      rolesEmployee: null,
      calendarRegisterDate: false,
      calendarLeavingDate: false,
      bankAccountNumberIsEmpty: true,
      decryptedActualBankAccountSliced: '',
      defaultEmployee: {
        diasVacacionesPasado: 0,
        vacacionesPasadoNoCaducan: 0,
        diasVacacionesPresente: 0, diasVacacionesFuturo:0
      },
      dialog: false,
      editedIndex: -1,
      editedItem: {},
      employees: [],
      encryptedActualBankAccount: '',
      decryptedActualBankAccount: '',
      filterActive: true,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      futureHolidaysDaysTitle: '',
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '10%' ,class: "headerTableColor"},
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true ,class: "headerTableColor"},
        { text: this.$t('lEmail'), value: 'email', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false ,class: "headerTableColor"},
        { text: this.$t('lLeavingDate'), value: 'fechaBajaCia', sortable: false, align: 'left', width: '20%',class: "headerTableColor" },
        { value: 'actions', align: 'right', sortable: false, width: '10%',class: "headerTableColor" }
      ],
      holidaysDaysTitle: '',
      idCiaEditable: true,
      isEditEmployee: true,
      managers: [],
      offices: [],
      pastHolidaysDaysTitle: '',
      positions: [],
      rules: validations,
      search: '',
      checksCPDAlmacenDisabled: true,
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tRegisterEmployee') : this.$t('tEditEmployee')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    calendarRegisterDateFormated(){
      return setSeparatorToDatePickerDays(this.editedItem.fechaAltaCia)
    },
    calendarLeavingDateFormated(){
      return setSeparatorToDatePickerDays(this.editedItem.fechaBajaCia)
    },
    filteredElements(){
      return this.employees.filter((element) => {
          let toSearch = element.nombre + element.primerApellido + element.segundoApellido

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },

    filterSearchFunction(search) {
      this.search = search
    },
    getEmployees (active) {
      empleadosService.getAllEmployees(active, originView)
          .then((response) => {
            this.employees = response.data
          })

    },
    getManagers () {
      let idRolManager = 6
      empleadosService.getEmployeesByIdRol(idRolManager)
          .then((response) => {
            this.managers = response.data
          })
    },
    getActualAccount (idCiaEmpleado) {
      solicitudCambioCuentaBancariaService.retrieveActualAccount(idCiaEmpleado)
          .then((response) => {
            if(response.data !== '' || null){
              this.encryptedActualBankAccount = response.data
              this.decryptedActualBankAccount =
                  Decrypt(salt, iv, keyStr, keySizeFront, iterationCountFront, this.encryptedActualBankAccount)
              this.splitAccountParts(this.decryptedActualBankAccount)
              this.bankAccountNumberIsEmpty = false
            }
          })
          .catch(() => {
            this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    getPositions () {
      puestosService.retrievePositions(true)
          .then((response) => {
            this.positions = response.data
          })
    },
    getOffices () {
      oficinasService.getAllOffices(originView)
          .then((response) => {
            this.offices = response.data
          })
    },
    getHolidaysTitles (){
      let date = new Date()
      let year = date.getFullYear()
      let pastYear = year-1
      let nextYear = year+1
      this.holidaysDaysTitle = this.$t('lPendingDays')+' '+year
      this.pastHolidaysDaysTitle = this.$t('lPendingDays')+ ' ' +pastYear
      this.futureHolidaysDaysTitle = this.$t('lPendingDays')+ ' '+ nextYear
    },
    onCopy: function (e) {
      alert(this.$t('mAccountNumberCopied')+': ' + e.text)
    },
    onError: function (e) {
      alert(this.$t('mFailCopyAccountNumber') +e.text)
    },
    splitAccountParts (accountBank) {
      let countryCode = accountBank.slice(0, 2)
      let controlDigit = accountBank.slice(2, 4)
      let bankCode = accountBank.slice(4, 8)
      let bankOfficeCode = accountBank.slice(8, 12)
      let bankControlDigit = accountBank.slice(12, 14)
      let bankAccountNumber = accountBank.slice(14, 24)
      this.decryptedActualBankAccountSliced = (countryCode+' '+controlDigit+' '+bankCode+' '+bankOfficeCode+' '
                                                +bankControlDigit+' '+bankAccountNumber)
    },
    actionSelection (editedItem) {
      if (this.$refs.form.validate()) {
        this.bankAccountNumberIsEmpty = true
        if (editedItem.idEmpleado != null) {
          this.updateEmployee(editedItem)
        } else {
          this.newEmployee(editedItem)
        }
      }
    },
    toggleFilterCheckbox () {
      this.filterActive=this.$refs.componenteCabecera.filterActive
      this.getEmployees(this.filterActive)
    },
    addItem () {
      this.editedItem = this.defaultEmployee
      this.idCiaEditable = true
      this.dialog = true
      this.checksCPDAlmacenDisabled = !(this.editedItem.idOficina === 1 || this.editedItem.idOficina === 0);
    },
    editItem (item) {
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialog = true
      this.checksCPDAlmacenDisabled = !(this.editedItem.idOficina === 1 || this.editedItem.idOficina === 0);
      this.getActualAccount(item.idCiaEmpleado);
      this.getHolidaysTitles();
      this.idCiaEditable = false;
      this.isEditEmployee = true
      },
    newEmployee (editedItem) {
      empleadosService.newEmployee(editedItem)
          .then(() => {
            this.getEmployees(this.filterActive)
            this.$refs.form.reset()
            this.dialog = false
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    updateEmployee (editedItem) {
      empleadosService.updateEmployee(editedItem)
          .then(() => {
            this.getEmployees(this.filterActive)
            this.$refs.form.reset()
            this.dialog = false
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    onChangeOffice(){
      this.checksCPDAlmacenDisabled = !(this.editedItem.idOficina === 1 || this.editedItem.idOficina === 0);
      if (this.editedItem.idOficina === 2){
        this.editedItem.accesoCPD=false
        this.editedItem.accesoAlmacen = false
      }
    },
    /*
    parseDate (date) {
      if (date==null || date ==='') return null

      return date.split('-').reverse().join('/')
    },*/

    checkRolUser() {
      for (let i in  this.rolesEmployee) {
        if (this.rolesEmployee[i].idRol === 1) { //rol de admin
          this.isAdmin = true
        }
      }

    },

    getUserLoggedRoles(){
      this.rolesEmployee = JSON.parse(this.$store.getters.user).roles
      this.checkRolUser()
    },
    close(){
      dialog = false
      $refs.form.reset()
      bankAccountNumberIsEmpty = true
      decryptedActualBankAccountSliced = ''
    }
  },
  mounted () {
    this.getEmployees(this.filterActive)
    this.getManagers()
    this.getPositions()
    this.getOffices()
    this.getUserLoggedRoles()
  }
}
</script>

<style scoped>

.mx-3{
  overflow-x: hidden;
}

.margenIzquierdo{
  margin-left: 0;
}

</style>
