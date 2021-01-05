<template>
  <div>
    <div class="mt-5 ml-5" v-if=this.pageTitle>
      <h1>{{ this.pageTitle }}</h1>
    </div>
    <v-card  class="ma-5" elevation="4" tile>
      <v-card-title>
        <v-text-field
            v-model="search"
            append-icon="mdi-magnify"
            :label="$t('lFilter')"
            single-line
            hide-details
        ></v-text-field>
        <v-checkbox
            v-model="filterActive"
            hide-details
            :label="$t('lSeeActives2')"
            @change="toggleFilterCheckbox"
        ></v-checkbox>
        <v-spacer></v-spacer>
        <v-spacer></v-spacer>
        <v-btn
            right
            color="primary"
            @click="editItem()">{{ $t('bAdd') }}</v-btn>
      </v-card-title>
      <v-data-table
          :headers="headers"
          :items="employees"
          :search="search"
          :loading="this.employees.length === 0"
          :footer-props="footerProps"
          sort-by="idCiaEmpleado"
          sort-desc
      >

        <template v-slot:[`item.fechaBajaCia`]="{ item }">
          <span v-if="item.fechaBajaCia != null">{{ item.fechaBajaCia.split('-').reverse().join('/') }}</span>
        </template>

        <template v-slot:[`item.actions`]="{ item }">
          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-icon color="primary" v-bind="attrs" v-on="on" @click="editItem(item); getActualAccount(item.idCiaEmpleado)">mdi-pencil</v-icon>
            </template>
            <span>{{ $t('ttEdit') }}</span>
          </v-tooltip>

          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-icon color="error" v-bind="attrs" v-on="on" @click="deleteItem(item)">mdi-delete</v-icon>
            </template>
            <span>Eliminar</span>
          </v-tooltip>
        </template>

        <template v-slot:top>
          <v-dialog v-model="dialog" persistent max-width="1140px">
            <v-form ref="form">
              <v-card tile>
                <v-card-title>
                  <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                <v-card-text>
                  <v-container>
                    <v-row>
                      <v-col cols="auto" class="">
                        <v-text-field
                            v-model="editedItem.idCiaEmpleado"
                            :rules="[rules.required]"
                            :label="$t('lCode')"
                            type="number"
                            append-icon="mdi-numeric"
                        ></v-text-field>
                      </v-col>

                      <v-col cols="auto" class="">
                        <v-text-field
                            v-model="editedItem.tarjeta"
                            :rules="[rules.required]"
                            label="Núm. Tarjeta"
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
                            label="Fecha de Alta"
                            type="date"
                        >
                        </v-text-field>
                      </v-col>

                      <v-col cols="auto" class="">
                        <v-text-field
                            v-model="editedItem.fechaBajaCia"
                            :label="$t('lLeavingDate')"
                            type="date"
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

                      <v-icon>mdi-content-copy</v-icon>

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
                        <v-select
                            v-model="editedItem.idCiaManager"
                            :items="managers"
                            :item-text="item => item.idCiaEmpleado+' - '+item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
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
                  <v-btn color="secondary" @click="dialog = false; $refs.form.reset()">{{ $t('bCancel') }}</v-btn>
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
    </v-card>
  </div>
</template>

<script>
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import { solicitudCambioCuentaBancariaService } from '@/services/solicitudes/solicitudCambioCuentaBancaria.service'
import { empleadosManager } from '@/services/mantenimiento/empleadosManager.service'
import { puestosService } from '@/services/mantenimiento/puestos.service'
import { oficinasService } from '@/services/oficinas/oficinas.service'
import validations from '@/mixins/validations'
import {Decrypt, iterationCountFront, iv, keySizeFront, keyStr, salt} from "@/mixins/CryptoUtilsAES";

export default {
  name: 'empleados',
  data () {
    return {
      selected: [],
      dialog: false,
      dialog2: false,
      defaultCoverValue: { portada: false },
      editedIndex: -1,
      editedItem: {},
      encryptedActualBankAccount: '',
      decryptedActualBankAccount: '',
      decryptedActualBankAccountSliced: '',
      filterActive: true,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '5%' },
        { text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '15%' },
        { text: this.$t('lSurnames'), value: 'primerApellido', align: 'left', sortable: false, width: '10%' },
        { text: '', value: 'segundoApellido', align: 'left', sortable: false, width: '10%' },
        { text: this.$t('lEmail'), value: 'email', sortable: false, align: 'left', width: '20%' },
        { text: this.$t('lLeavingDate'), value: 'fechaBajaCia', sortable: false, align: 'center', width: '30%' },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, width: '10%' }
      ],
      headersManagers: [
        // { text: 'Asignar', value: 'asignar', align: 'center', width: '3%' },
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', width: '10%' },
        { text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '10%' },
        { text: this.$t('lSurnames'), value: 'apellidos', align: 'left', sortable: false, width: '15%' }
      ],
      rules: validations,
      search: '',
      positions: [],
      offices: [],
      employees: [],
      managers: [],
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tRegisterEmployee') : this.$t('tEditEmployee')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  methods: {
    getEmployees (actives) {
      empleadosService.getAllEmployees(actives)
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
            this.encryptedActualBankAccount = response.data
            this.decryptedActualBankAccount = Decrypt(salt, iv, keyStr, keySizeFront, iterationCountFront, this.encryptedActualBankAccount)
            console.log(this.decryptedActualBankAccount)
            this.splitAccountParts(this.decryptedActualBankAccount)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    getPositions() {
      puestosService.retrievePositions(false)
          .then((response) => {
            console.log(response)
            this.positions = response.data
          })
          .catch((error) =>{
            console.log(error)
          })
    },
    getAllOffices() {
      let originView = 'empleados'
      oficinasService.getAllOffices(originView)
          .then((response) => {
            console.log(response)
            this.offices = response.data
          })
          .catch((error) =>{
            console.log(error)
          })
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
    prueba (item) {
      console.log(item)
    },
    toggle (isSelected, select, e) {
      select(!isSelected)
    },
    toggleFilterCheckbox () {
      this.getEmployees(this.filterActive)
    },
    actionSelection (editedItem) {
      if (this.$refs.form.validate()) {
        this.dialog = false

        if (editedItem.idCiaEmpleado != null) {
          this.updateEmployee(editedItem)
        } else {
          this.newVideo(editedItem)
        }
        this.$refs.form.reset()
      }
    },
    editItem (item) {
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialog = true
    },
    editItem2 (item) {
      this.selected.push({ idCiaEmpleado: item })
      console.log(this.selected)
      this.dialog2 = true
    },
    // deleteItem (item) {
    //   this.editedIndex = this.videos.indexOf(item)
    //   this.editedItem = Object.assign({}, item)
    //   this.$swal({
    //     title: this.$t('tDeleteItem'),
    //     text: this.$t('lDeleteVideo'),
    //     icon: 'question',
    //     showCancelButton: true,
    //     cancelButtonText: this.$t('bCancel').toUpperCase(),
    //     confirmButtonText: this.$t('bAccept').toUpperCase(),
    //     buttonsStyling: false,
    //     reverseButtons: true,
    //     focusCancel: false,
    //     focusConfirm: false,
    //     allowOutsideClick: true
    //   }).then((result) => {
    //     if (result.isConfirmed) {
    //       this.deleteVideo(item)
    //     }
    //   })
    // },
    // newVideo (editedItem) {
    //   comunicacionService.newVideo(editedItem)
    //       .then((response) => {
    //         console.log(response)
    //         this.getVideos()
    //         this.$swal({
    //           icon: 'success',
    //           title: this.$t('tOkAlert'),
    //           text: this.$t('lEditAlert')
    //         })
    //       })
    //       .catch((error) => {
    //         console.log(error)
    //         this.$swal({
    //           icon: 'error',
    //           title: this.$t('tErrorAlert'),
    //           text: this.$t('lErrorAlert')
    //         })
    //       })
    // },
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
    // deleteVideo (item) {
    //   const idVideo = item.idVideo
    //
    //   comunicacionService.deleteVideo(idVideo)
    //       .then((response) => {
    //         console.log(response)
    //         this.getVideos()
    //         this.$swal({
    //           icon: 'success',
    //           title: this.$t('tOkAlert'),
    //           text: this.$t('lEditAlert')
    //         })
    //       })
    //       .catch((error) => {
    //         console.log(error)
    //         this.$swal({
    //           icon: 'error',
    //           title: this.$t('tErrorAlert'),
    //           text: this.$t('lErrorAlert')
    //         })
    //       })
    //   this.$refs.form.reset()
    // }
  },
  mounted () {
    this.getEmployees(this.filterActive)
    this.getManagers()
    this.getPositions()
    this.getAllOffices()
    // this.getAllManagerList()
  }
}
</script>

<style scoped>

</style>
