<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
      <v-card class="ma-5" tile elevation="4">
        <v-card-title>
          <v-select
              v-model="managerSelected"
              :items="elementsManager"
              :item-text="item => item.idCiaEmpleado+' - '+item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
              :menu-props="{ maxHeight: '400' }"
              label="Selecione los managers que desee"
              item-value="idCiaEmpleado"
              multiple
              type="number"
          ></v-select>
          <v-btn
              right
              hide-details
              color="primary"
              @click="searchEmployeesManagerByMap()"
          >{{ $t('bSearch') }}
          </v-btn>
          <v-spacer></v-spacer>
          <v-btn
              :loading="downloadLoading"
              center
              append-icon="el-icon-document"
              hide-details
              color="primary"
              @click="Export()"
          >{{ $t('bExport') }}
          </v-btn>
        </v-card-title>
          <v-card v-model="managerExsist">
            <v-tabs v-model="tab">
              <v-tab
                  v-for="n in menu"
                  :key="n.tab"
              >
                 {{ n.idCiaEmpleado}}- {{n.nombre}} {{n.primerApellido}} {{n.segundoApellido}}

              </v-tab>
            </v-tabs>
            <v-tabs-items v-model="tab">
              <v-tab-item
                  v-for="item in elementsMap"
                  :key="item.tab"
              >
                <v-card flat>
                  <v-card-text>
                    <v-data-table
                        :headers="headers"
                        :v-loading="listLoading"
                        :items="item"
                        :loading="item.length === 0"
                        :loading-text="$t('lLoading')"
                        sort-by="idCiaEmpleado"
                        :footer-props="footerProps"
                    >
                      <template v-slot:[`item.actions`]="{ item }">
                        <v-tooltip top>
                          <template v-slot:activator="{ on, attrs }">
                            <v-icon color="primary" v-bind="attrs" v-on="on" @click="editItem(item);
                              getActualAccount(item.idCiaEmpleado);
                              getHolidaysTitles();
                              idCiaEditable = false">mdi-pencil</v-icon>
                          </template>
                          <span>{{ $t('ttEdit') }}</span>
                      </v-tooltip>
                      </template>

                      <template v-slot:top>
                        <v-dialog v-model="dialog" persistent max-width="1150px">
                         <v-form ref="form">
                          <v-card tile>
                            <v-card-title>
                              <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                            <v-card-text>
                          <v-container>
                          <v-row>
                            <v-col cols="auto">
                              <v-text-field
                                v-model="editedItem.idCiaEmpleado"
                                :rules="[rules.required]"
                                :label="$t('lCode')"
                                type="number"
                                append-icon="mdi-numeric"
                                :disabled="!idCiaEditable"
                              ></v-text-field>
                            </v-col>

                            <v-col cols="auto" class="">
                              <v-text-field
                                  v-model="editedItem.tarjeta"
                                  :rules="[rules.required]"
                                  :label="$t('lCard')"
                                  append-icon="mdi-smart-card-outline"
                              ></v-text-field>
                            </v-col>

                            <v-col cols="auto" class="">
                              <v-text-field
                                  v-model="editedItem.horasSemanales"
                                  :rules="[rules.required]"
                                  label="Núm. Horas Semales"
                                  type="number"
                                  append-icon="mdi-calendar-clock"
                              ></v-text-field>
                            </v-col>

                            <v-col cols="auto" class="">
                              <v-text-field
                                  v-model="editedItem.fechaAltaCia"
                                  :rules="[rules.required]"
                                  :label="$t('lEmployeeJoiningDate')"
                                  type="date"
                              >
                              </v-text-field>
                            </v-col>

                            <v-col cols="auto" class="">
                              <v-text-field
                                  v-model="editedItem.fechaBajaCia"
                                  :label="$t('lEmployeeLeavingDate')"
                                  type="date"
                                  clearable
                              >
                              </v-text-field>
                            </v-col>
                          </v-row>
                          <v-row>
                            <v-col>
                              <v-text-field
                                  v-model="editedItem.nombre"
                                  :rules="[rules.required,rules.notEmptyText]"
                                  :label="$t('lName')"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  append-icon="mdi-account-outline"
                              ></v-text-field>
                            </v-col>

                            <v-col>
                              <v-text-field
                                  v-model="editedItem.primerApellido"
                                  :rules="[rules.required,rules.notEmptyText]"
                                  :label="$t('lSurname')"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  append-icon="mdi-account-outline"
                              ></v-text-field>
                            </v-col>

                            <v-col>
                              <v-text-field
                                  v-model="editedItem.segundoApellido"
                                  :label="$t('lSecondSurname')"
                                  append-icon="mdi-account-outline"
                              ></v-text-field>
                            </v-col>
                          </v-row>
                          <v-row>
                            <v-col>
                              <v-text-field
                                  v-model="editedItem.email"
                                  :rules="[rules.required]"
                                  :label="$t('lEmail')"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  type="Email"
                                  append-icon="mdi-email-outline"
                              ></v-text-field>
                            </v-col>

                            <v-col>
                              <v-select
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

                            <v-col>
                              <v-select
                                  v-model="editedItem.idOficina"
                                  :items="offices"
                                  :item-text="item => item.nombre"
                                  item-value="idOficina"
                                  :label="$t('lOffice')"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :rules="[rules.required]"
                                  append-icon="mdi-office-building-marker-outline"
                              ></v-select>
                            </v-col>
                          </v-row>
                          <v-row>
                            <v-col cols="4">
                              <v-text-field
                                  v-model="decryptedActualBankAccountSliced"
                                  label="Núm. Cuenta Bancaria"
                                  append-icon="mdi-bank-outline"
                                  disabled
                              ></v-text-field>
                            </v-col>

                            <v-icon
                                type="button"
                                v-clipboard:copy="decryptedActualBankAccountSliced"
                                v-clipboard:success="onCopy"
                                v-clipboard:error="onError"
                                :disabled="bankAccountNumberIsEmpty"
                            >mdi-content-copy</v-icon>

                            <v-col cols="auto" class="ml-5">
                              <v-checkbox
                                  v-model="editedItem.excluidoNotificaciones"
                                  label="Excluir de Notificaciones"
                                  append-icon="mdi-bell-remove-outline"
                              >
                              </v-checkbox>
                            </v-col>
                            <v-spacer></v-spacer>
                          </v-row>
                          <v-divider class="my-3"></v-divider>
                          <v-row>
                            <v-col>
                              <h3>Vacaciones</h3>
                            </v-col>
                          </v-row>
                          <v-row>
                            <v-col>
                              <v-text-field
                                  v-model="editedItem.diasVacaciones"
                                  :label="holidaysDaysTitle"
                                  type="number"
                                  item-value="diasVacaciones"
                              >
                              </v-text-field>
                            </v-col>
                            <v-col>
                              <v-text-field
                                  v-model="editedItem.diasVacacionesPasado"
                                  :label="pastHolidaysDaysTitle"
                                  type="number"
                                  v-show="editedItem.diasVacacionesPasado > 0"
                              >
                              </v-text-field>
                            </v-col>
                            <v-col>
                              <v-text-field
                                  v-model="editedItem.diasVacacionesFuturo"
                                  :label="futureHolidaysDaysTitle"
                                  type="number"
                                  v-show="editedItem.diasVacacionesFuturo > 0"
                              >
                              </v-text-field>
                            </v-col>
                            <v-spacer></v-spacer>
                            <v-spacer></v-spacer>
                          </v-row>
                          <v-divider class="my-3"></v-divider>
                          <v-row>
                            <v-col>
                              <v-select
                                  v-model="editedItem.idCiaManager"
                                  :items="managers"
                                  :item-text="item => item.idCiaEmpleado+' - '+item.nombre +' '+item.primerApellido +' '+item.segundoApellido"
                                  item-value="idCiaEmpleado"
                                  label="Manager"
                                  type="number"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :rules="[rules.required]"
                              >
                              </v-select>
                            </v-col>
                            <v-spacer></v-spacer>
                            <v-spacer></v-spacer>
                          </v-row>
                        </v-container>
                      </v-card-text>

                      <v-card-actions>
                        <v-spacer></v-spacer>
                        <v-btn color="secondary"
                               @click="dialog = false;
                                       $refs.form.reset(); bankAccountNumberIsEmpty = true; decryptedActualBankAccountSliced = ''">{{ $t('bCancel') }}</v-btn>
                        <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
                        <v-spacer></v-spacer>
                      </v-card-actions>
                    </v-card>
                  </v-form>
                </v-dialog>
              </template>


<template v-slot:[`footer.page-text`]="props">
                        {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
                      </template>

                    </v-data-table>
                  </v-card-text>
                </v-card>
              </v-tab-item>
            </v-tabs-items>
          </v-card>
      </v-card>
  </div>
</template>


<script>

import validations from '@/mixins/validations'
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import {solicitudCambioCuentaBancariaService} from "@/services/solicitudes/solicitudCambioCuentaBancaria.service";
import {Decrypt, iterationCountFront, iv, keySizeFront, keyStr, salt} from "@/mixins/CryptoUtilsAES";
import {puestosService} from "@/services/mantenimiento/puestos.service";
import {oficinasService} from "@/services/oficinas/oficinas.service";


export default {
  data() {
    return {
      listLoading: true,
      downloadLoading: false,
      managerExsist: false,
      tab: null,
      elementsManager:[],
      managerSelected:[],
      idmanager:[],
      menu:[],
      elementsMap:new Map(),
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
      headersManager: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lName'), value: 'nombre', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lLastName1'), value: 'primerApellido', align: 'start', filterable: false, width: '30%'},
        {text: this.$t('lLastName2'), value: 'segundoApellido', align: 'start', filterable: false, width: '30%'},
      ],
      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', width: '10%'},
        {text: this.$t('lName'), value: 'nombre', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lLastName'), value: 'primerApellido', align: 'start', filterable: true, width: '30%'},
        {text: this.$t('lLastName2'), value: 'segundoApellido', align: 'start', sortable: false, filterable: false, width: '30%'},
        {text: this.$t('lEmail'), value: 'email', align: 'start', sortable: false, filterable: false, width: '40%'},
        {text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%'}
      ],
      bankAccountNumberIsEmpty: true,
      decryptedActualBankAccountSliced: '',
      dialog: false,
      editedIndex: -1,
      editedItem: {},
      employees: [],
      encryptedActualBankAccount: '',
      decryptedActualBankAccount: '',
      futureHolidaysDaysTitle: '',
      holidaysDaysTitle: '',
      idCiaEditable: true,
      managers: [],
      offices: [],
      pastHolidaysDaysTitle: '',
      positions: [],
      rules: validations,
      search: '',
      selected: [],
    }
  },
  methods: {
    getAllManagerList () {
      this.managerSelected=[]
      this.elementsMap=[]
      empleadosService.getAllManagers()
          .then((response) => {
            this.elementsManager=response.data
            console.log(this.elementsManager)
          })
          .catch((error) => {
            this.showErrorMessage()
          })
    },
    searchEmployeesManagerByMap(){
      if(this.managerSelected.size !=0) {
        this.managerExsist = true
        this.idManager=[]
        this.elementsMap=[]
        this.menu.splice(0,this.menu.length)
        console.log(this.elementsMap)
        console.log('eliminamos el menu')
        console.log(this.menu)
        empleadosService.getAllEmpleadosManager(this.managerSelected)
            .then((response) => {
              this.elementsMap = response.data
              console.log(this.elementsMap)
              console.log('manager selected')
              console.log(this.managerSelected)
            })
            .catch((error) => {
              console.log(error)
              this.showErrorMessage()
            })
        for(let manager of this.managerSelected){
          for(let todos of this.elementsManager){
            if(manager==todos.idCiaEmpleado){
              this.menu.push(todos)
            }
          }
        }
      }

    },
    showErrorMessage() {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    showSuccessMessage(message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    },
   Export(){
      if(this.elementsMap.size !=0){
        empleadosService.exportEmpleadosManager(this.managerSelected)
            .then((response) => {
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'EmpleadosDeManager.xls');
              document.body.appendChild(link);
              link.click();
            })
            .catch((error) => {
              this.showErrorMessage()
            })
      }
    },
    getEmployees (actives) {
      empleadosService.getAllEmployees(actives, originView)
          .then((response) => {
            console.log(response)
            this.employees = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    getManagers () {
      empleadosService.getAllManagers()
          .then((response) => {
            console.log(response)
            this.managers = response.data
          })
          .catch((error) => {
            console.log(error)
            // this.showErrorMessage()
          })
    },
    getActualAccount (idCiaEmpleado) {
      solicitudCambioCuentaBancariaService.retrieveActualAccount(idCiaEmpleado)
          .then((response) => {
            if(response.data !== '' || null){
              this.encryptedActualBankAccount = response.data
              this.decryptedActualBankAccount =
                  Decrypt(salt, iv, keyStr, keySizeFront, iterationCountFront, this.encryptedActualBankAccount)
              console.log(this.decryptedActualBankAccount)
              this.splitAccountParts(this.decryptedActualBankAccount)
              this.bankAccountNumberIsEmpty = false
            }
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    getPositions () {
      puestosService.retrievePositions(false)
          .then((response) => {
            console.log(response)
            this.positions = response.data
          })
          .catch((error) =>{
            console.log(error)
          })
    },
    getOffices () {
      oficinasService.getAllOffices(originView)
          .then((response) => {
            console.log(response)
            this.offices = response.data
          })
          .catch((error) =>{
            console.log(error)
          })
    },
    getHolidaysTitles (){
      let date = new Date()
      let year = date.getFullYear()
      let pastYear = year-1
      let nextYear = year+1
      this.holidaysDaysTitle = 'Días pendientes en '+year
      this.pastHolidaysDaysTitle = 'Días pendientes en '+pastYear
      this.futureHolidaysDaysTitle = 'Días pendientes en '+nextYear
    },
    onCopy: function (e) {
      alert('Número de cuenta copiado: ' + e.text)
    },
    onError: function (e) {
      alert('Fallo al copiar el número de cuenta '+e.text)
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
      console.log(this.decryptedActualBankAccountSliced)
    },
    actionSelection (editedItem) {
      if (this.$refs.form.validate()) {
        this.dialog = false
        this.bankAccountNumberIsEmpty = true
        if (editedItem.idEmpleado != null) {
          this.updateEmployee(editedItem)
        } else {
          this.newEmployee(editedItem)
        }
        this.$refs.form.reset()
      }
    },
    toggle (isSelected, select, e) {
      select(!isSelected)
    },
    toggleFilterCheckbox () {
      this.getEmployees(this.filterActive)
    },
    editItem (item) {
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialog = true
    },
    newEmployee (editedItem) {
      empleadosService.newEmployee(editedItem)
          .then((response) => {
            console.log(response)
            this.getEmployees(this.filterActive)
            this.$swal({
              icon: 'success',
              title: this.$t('tOkAlert'),
              text: this.$t('lEditAlert')
            })
          })
          .catch((error) => {
            console.log(error)
            this.$swal({
              icon: 'error',
              title: this.$t('tErrorAlert'),
              text: this.$t('lErrorAlert')
            })
          })
    },
    updateEmployee (editedItem) {
      empleadosService.updateEmployee(editedItem)
          .then((response) => {
            console.log(response)
            this.getEmployees(this.filterActive)
            this.$swal({
              icon: 'success',
              title: this.$t('tOkAlert'),
              text: this.$t('lEditAlert')
            })
          })
          .catch((error) => {
            console.log(error)
            this.$swal({
              icon: 'error',
              title: this.$t('tErrorAlert'),
              text: this.$t('lErrorAlert')
            })
          })
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tRegisterEmployee') : this.$t('tEditEmployee')
    },
    pageTitle() {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getAllManagerList()
    this.getManagers()
    this.getPositions()
    this.getOffices()
  },
}
</script>
