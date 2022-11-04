<template>
  <div>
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
  <v-dialog
      v-model="dialogEmpleadoSelector"
      persistent
      max-width="70%"
      overlay-opacity="0"
      transition="dialog-bottom-transition"
      @click:outside="cancel">
      <v-card color="background3" class="pa-5">
        <v-row class="pt-5 ml-5 pb-5" v-if="pageTitleFinal">
            <h2>{{ this.pageTitleFinal }}</h2>
        </v-row>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-text>
          <v-row class="mb-6">
            <v-col cols="12" sm="6">
              <v-text-field
                  outlined
                  class="text-field-class mr-6"
                  v-model="search"
                  append-icon="mdi-magnify"
                  :label="$t('lFilter')"
                  single-line
                  hide-details
              ></v-text-field>
            </v-col>
          </v-row>
          <!-- Componente tabla del selector -->
          <componente-tabla-selecable
                  :headers="headers"
                  :elements="filteredElements"
                  :item-key="itemKey"
                  :selection="singleSelection"
                  :options="optionsTable"
                  :selected-elements="empleadoSelected"
                  :loading-data="loadingData"
                  @saveObjects="saveEmpleados">
          </componente-tabla-selecable>
        </v-card-text>
          <v-row  class="pb-5 px-6">
            <v-col cols="auto">
              <v-btn
                  color="primary"
                  @click="save"
              >
                {{ $t('bSave') }}
              </v-btn>
            </v-col>
            <v-col cols="auto">
              <v-btn
                  :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" 
                  @click="cancel"
              >
                {{ $t('bCancel') }}
              </v-btn>
            </v-col>
          </v-row>
      </v-card>
  </v-dialog>
  </div>
</template>
<script>
import {empleadosService} from '@/services/mantenimiento/empleados.service.js'
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
import componenteTablaSelecable from '../componenteTablaSelecable.vue';
import dialogAvisos from "@/components/Avisos/Dialog";
const originView = 'selectorEmpleados'

export default {
  components: { componenteTablaSelecable, dialogAvisos },
  name:'empleadoSelector',
  props: {
    dialogEmpleadoSelector: {
      type: Boolean,
      default: false
    },
    empleadoSelected: null,

    pageTitle:{
      type: String,
      default: null
    },
    empleadosList:{
      type: Array,
      default: null
    },
    // Multi-selection enable
    singleSelection: {
      type: Boolean,
      default: false
    },
    employeeAsigned2Manager: {
      type: Boolean,
      default: false
    }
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

      usserLoggedIn:{},
      idCiaUsserLoggedIn: null,
      empleados: [],
      empleadosIds: [],
      proyectosIds: [],
      esAdmin: false,
      esRT: false,
      esManager: false,
      esValidador: false,
      esRC: false,
      rolesEmployee: {},
      IdEmpleadoManager: null,
      search: '',
      itemKey: 'idCiaEmpleado',
      loadingData: false,
      optionsTable: {
        sortBy: ['idCiaEmpleado'],
        sortDesc: [false],
      },
      selectedEmpleado: [{}],
      afterSelectionEmpleado: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', sortable: true, filterable: true, width: 'auto', class:'headerTableColor' },
        { text: this.$t('lName'), value: 'fullName', align: 'left', sortable: true, filterable: true, width: 'auto' , class:'headerTableColor'},
        { text: this.$t('lEmail'), value: 'email', align: 'left', sortable: true, filterable: true, width: 'auto', class:'headerTableColor' }
      ],
    }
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
    retrieveEmpleados () {
      this.loadingData = true
      empleadosService.getAllEmployees(true, originView)
          .then((response) => {
            this.empleados = response.data
            this.loadingData = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    retrieveEmpleadosByManager () {
      this.loadingData = true
      empleadosService.getEmployeeByIdCiaManager(this.IdEmpleadoManager)
          .then((response) => {
            this.empleados = response.data
            this.loadingData = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    //método que será llamado por el componente padre
    retrieveEmployeesByidManagersList(idManagersList){
      this.loadingData = true
      empleadosService.getEmployeeByIdManagerList(idManagersList.toString())
      .then((response) => {
        this.empleados = response.data
        this.loadingData = false
      })
      .catch((error) => {
        this.gestionAvisos('error', this.$t('lErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    retrieveEmpleadosByRT () {
      this.loadingData = true
      gestionProyectosService.getProjectsIdsByIdRT(this.idCiaUsserLoggedIn)
          .then((response) => {
            this.proyectosIds = response.data
            gestionProyectosService.getAllEmployeesIdsByProjects(this.proyectosIds.toString())
                .then((response) => {
                  this.empleadosIds = response.data
                  empleadosService.getEmployeesByIdsCia(this.empleadosIds.toString())
                      .then((response) => {
                        this.empleados = response.data
                        this.loadingData = false
                      })
                      .catch((error) => {
                        this.gestionAvisos('error', this.$t('lErrorAlert'),
                            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
                      })
                })
                .catch((error) => {
                  this.gestionAvisos('error', this.$t('lErrorAlert'),
                      this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
                })
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    //método que será llamado por el componente padre
    retrieveEmployeesByIdRTList(idRTList){
      this.loadingData = true
      empleadosService.getEmployeeByIdRTList(idRTList.toString())
      .then((response) => {
        this.empleados = response.data
        this.loadingData = false
      })
      .catch((error) => {
        this.gestionAvisos('error', this.$t('lErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    retrieveEmpleadosByValidador() {
      this.loadingData = true
      empleadosService.getEmployeesByIdCiaValidador(this.idCiaUsserLoggedIn)
          .then((response) => {
            this.empleados = response.data
            this.loadingData = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    retrieveEmpleadosByRC() {
      this.loadingData = true
      empleadosService.getEmployeesByIdCiaRC(this.idCiaUsserLoggedIn)
          .then((response) => {
            this.empleados = response.data
            this.loadingData = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    cancel() {
      this.$emit('cancel')
      this.selectedEmpleado = this.afterSelectionEmpleado
    },
    /**Almacena los elementos traídos desde el hijo */
    saveEmpleados(empleados){
      this.selectedEmpleado = empleados
    },
    save(){
      if(this.singleSelection) {
        this.$emit('save', this.selectedEmpleado)
        this.afterSelectionEmpleado = this.selectedEmpleado
      }
      else {
        let realSelectedEmpleado = this.selectedEmpleado
        realSelectedEmpleado = realSelectedEmpleado.filter((empleado) => {
          return typeof empleado['idCiaEmpleado'] !== 'undefined'
        })

        this.$emit('save', realSelectedEmpleado)
        this.afterSelectionEmpleado = this.selectedEmpleado

      }
    },
    getManagerUser(){
      empleadosService.getManagerUser().then((response) => {
        this.IdEmpleadoManager = response.data.idCiaEmpleado
        this.retrieveEmpleadosByManager();
      })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    getUserLogged(){
      let user = JSON.parse(this.$store.getters.user)
      this.usserLoggedIn=user
      this.rolesEmployee=user.roles
      this.idCiaUsserLoggedIn=user.idCiaEmpleado
      this.checkRolUser()
      this.getDataView()
    },
    checkRolUser() {
      for (let i = 0; i < this.rolesEmployee.length; i++) {
        if (this.rolesEmployee[i].idRol === 1) { //rol de admin
          this.esAdmin = true
        } else if (this.rolesEmployee[i].idRol === 5) { //rol de RT
          this.esRT = true
        } else if (this.rolesEmployee[i].idRol === 6) { //rol de Manager
          this.esManager = true
        } else if (this.rolesEmployee[i].idRol === 9) { //rol de Validador
          this.esValidador = true
        }
        else if (this.rolesEmployee[i].idRol === 7) { //rol de Validador
          this.esRC = true
        }
      }
    },
    getDataView (){
      switch (this.$route.name) {
        case 'consultaVacacionesRT':
          if (this.empleadosList == null) {
            if (this.esAdmin)
              this.retrieveEmpleados()
            else if (this.esRT)
              this.retrieveEmpleadosByRT()
          } else {
            this.empleados = this.empleadosList
          }
          break;
        case 'consultasVacacionesPasadas':
          if (this.empleadosList == null) {
            if(this.esAdmin)
              this.retrieveEmpleados()
            else
              this.getManagerUser()
          } else {
            this.empleados = this.empleadosList
          }
          break;
        case 'consultasVacacionesManager':
          if (this.empleadosList == null) {
            this.getManagerUser()
          } else {
            this.empleados = this.empleadosList
          }
          break;
        case 'consultaManager':
          if (this.empleadosList == null) {
            this.getManagerUser()
          } else {
            this.empleados = this.empleadosList
          }
          break;
        case 'consultaPL':
          if (this.empleadosList == null) {
            if (this.esAdmin)
              this.retrieveEmpleados()
            else if (this.esRT)
              this.retrieveEmpleadosByRT()
          } else {
            this.empleados = this.empleadosList
          }
          break;
        case 'consultaValidador':
          if (this.empleadosList == null) {
            if (this.esAdmin)
              this.retrieveEmpleados()
            else if (this.esValidador)
              this.retrieveEmpleadosByValidador()
          } else {
            this.empleados = this.empleadosList
          }
          break;
          case 'consultaRC':
          if (this.empleadosList == null) {
            if (this.esAdmin)
              this.retrieveEmpleados()
            else if (this.esRC)
              this.retrieveEmpleadosByRC()
          } else {
            this.empleados = this.empleadosList
          }
          break;
          case 'solicitudSobreesfurzo':
          if (this.empleadosList == null) {
            this.getManagerUser()
          } else {
            this.empleados = this.empleadosList
          }
          break;
        default:
          if (this.empleadosList == null) {
            this.retrieveEmpleados()
          } else {
            this.empleados = this.empleadosList
          }
          break;
      }
    }
  },

  computed: {
    pageTitleFinal () {
      if (this.pageTitle == null){
        return this.$t('tSelectEmployee')
      }else {
        return this.pageTitle
      }
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
    filteredElements(){
      return this.empleados.filter((element) => {
          let toSearch = element.idCiaEmpleado + element.nombre + element.primerApellido + element.segundoApellido + element.fullName

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    },
  },

  watch: {
    empleadoSelected: function(){
      if(this.singleSelection) {
        this.afterSelectionEmpleado[0] = this.selectedEmpleado[0] = this.empleadoSelected[0]
      }
      else {
        this.afterSelectionEmpleado = this.selectedEmpleado = this.empleadoSelected
      }
    },
    empleadosList: function (){
      this.empleados = this.empleadosList
    }
  },

  mounted () {
    this.getUserLogged()
  },

}
</script>
