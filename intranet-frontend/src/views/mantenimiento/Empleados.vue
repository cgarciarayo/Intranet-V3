<template>
  <div>
    <componente-cabecera  ref="componenteCabecera"
                          :page-title="pageTitle"
                          :search="search"
                          :filter-search-function="filterSearchFunction"
                          :flag-filter-active="true"
                          :filter-active-function="getEmployees"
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
        :persistent="isPersistent">
    </dialog-avisos>
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho" 
                        :cerrar="close" 
                        :dialogo="dialog"
                        :itemPorDefecto="defaultEmployee"
                        :flagApellidos="true"
                        :flagNombre="true"
                        :flagEmail="true"
                        :flagEmpleado="true"
                        @guardarDatos="actionSelection"
                        :managers="managers"
                        :oficinas="offices"
                        :puestos="positions"
                        :titulo="itemDialogTitle">
    </componente-dialogo>
    <componente-tabla class="pt-5" :elements="filteredElements" :headers="headers"
    :call-edit="editItem" :call-delete="deleteItem"></componente-tabla>
  </div>
</template>

<script>
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import { solicitudCambioCuentaBancariaService } from '@/services/solicitudes/solicitudCambioCuentaBancaria.service'
import { puestosService } from '@/services/mantenimiento/puestos.service'
import { oficinasService } from '@/services/oficinas/oficinas.service'
import Vue from 'vue'
import VueClipboard from 'vue-clipboard2'
import {Decrypt, iterationCountFront, iv, keySizeFront, keyStr, salt} from '@/mixins/cryptoUtilsAES'
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';

Vue.use(VueClipboard)
VueClipboard.config.autoSetContainer = true
const originView = 'empleados'

export default {
  name: 'empleados',
  mixins:[dateFormatting],
  components: {
    componenteTabla,
    ComponenteDialogo,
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

      nuevo: false,
      isAdmin: false,
      rolesEmployee: null,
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
      ancho: '70%',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '10%' ,class: "headerTableColor"},
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true ,class: "headerTableColor"},
        { text: this.$t('lEmail'), value: 'email', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false ,class: "headerTableColor"},
        { text: this.$t('lLeavingDate'), value: 'fechaBajaCia', sortable: false, align: 'left', width: '20%',class: "headerTableColor" },
        { value: 'actions', align: 'right', sortable: false, width: '10%',class: "headerTableColor" }
      ],
      managers: [],
      offices: [],
      positions: [],
      search: '',
      diasAPagarAlEmpleadoDadoDeBaja: null
    }
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tRegisterEmployee') : this.$t('tEditEmployee')
    },
    pageTitle () {
      return this.$route.meta.title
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
    getEmployees () {
      this.filterActive = this.$refs.componenteCabecera.filterActive
      empleadosService.getAllEmployees(this.filterActive, originView)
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
    splitAccountParts (accountBank) {
      let countryCode = accountBank.slice(0, 2)
      let controlDigit = accountBank.slice(2, 4)
      let bankCode = accountBank.slice(4, 8)
      let bankOfficeCode = accountBank.slice(8, 12)
      let bankControlDigit = accountBank.slice(12, 14)
      let bankAccountNumber = accountBank.slice(14, 24)
      this.decryptedActualBankAccountSliced = (countryCode+' '+controlDigit+' '+bankCode+' '+bankOfficeCode+' '
                                                +bankControlDigit+' '+bankAccountNumber)
      this.$refs.componenteDialogo.cuentaBancariaRealDescifrada = this.decryptedActualBankAccountSliced
    },
    actionSelection (editedItem) {
      if (editedItem.idEmpleado != null) {
        this.updateEmployee(editedItem)
      } else {
        this.newEmployee(editedItem)
      }
      this.close()
    },
    addItem () {
      this.nuevo = true
      this.editedItem = this.defaultEmployee
      this.$refs.componenteDialogo.idCiaEditable = true
      this.dialog = true
      this.revisarCPDAlmacenDesactivado()
    },
    editItem (item) {
      if(!this.nuevo){
        this.editedIndex = this.employees.indexOf(item)
        this.editedItem = Object.assign({}, item)
      }
      if(this.editedIndex === -1){
        this.nuevo = true
      } else this.nuevo = false
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialog = true
      this.revisarCPDAlmacenDesactivado()
      this.getActualAccount(item.idCiaEmpleado)
      this.$refs.componenteDialogo.idCiaEditable = false
    },
    newEmployee (editedItem) {
      empleadosService.newEmployee(editedItem)
          .then(() => {
            this.filterActive = this.$refs.componenteCabecera.filterActive
            this.getEmployees()
            this.resetearEditedItem()
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
            this.$refs.componenteDialogo.limpiar = true
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            this.$refs.componenteDialogo.limpiar = false
          })
    },
    updateEmployee (editedItem) {
      empleadosService.updateEmployee(editedItem)
          .then(() => {
            this.filterActive = this.$refs.componenteCabecera.filterActive
            this.getEmployees()
            this.resetearEditedItem()
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    deleteItem (item) {
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)

      const getDiasAPagar = new Promise((resolve) => {
        empleadosService.calculaDiasAPagar(this.editedItem.idCiaEmpleado)
            .then((response) => {
              console.log(response.data)
              resolve(response.data)
            })
            .catch((error) =>{
              console.log(error)
            })
      })

      getDiasAPagar
          .then((response) => {
            console.log("dado de baja")
            this.gestionAvisos('question',this.$t('tDeactivateItem'), '¿Desea dar de baja al empleado?' +
                ' Se le deberán pagar los siguientes días de vacaciones: ' + response.toString(),
                true, true)
            this.$refs.modalDialog.popUpPromise()
                .then((result) => {
                  if (result.isConfirmed) {
                    this.confirmarBajaEmpleado()
                  } else if (result.isDismissed) {
                    this.resetearEditedItem()
                  }
                })
      })




  

    },
    confirmarBajaEmpleado() {
      this.bajaEmpleado()
      this.resetearEditedItem()
    },
    bajaEmpleado(){
      empleadosService.bajaEmpleado(this.editedItem.idCiaEmpleado)
        .then(() => {
          this.getEmployees()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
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
    close () {
      if(!this.nuevo){
        this.editedIndex = -1
        this.editedItem = Object.assign({}, {})
      }
      this.nuevo = false
      this.dialog = false
    },
    revisarCPDAlmacenDesactivado() {
      this.$refs.componenteDialogo.revisarCPDAlmacenDesactivado = !(this.$refs.componenteDialogo.editedItem.idOficina === 1 || this.$refs.componenteDialogo.editedItem.idOficina === 0)
    },
    resetearEditedItem(){
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultEmployee)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    }
  },
  mounted () {
    this.getEmployees()
    this.getManagers()
    this.getPositions()
    this.getOffices()
    this.getUserLoggedRoles()
  }
}
</script>

<style scoped>

</style>
