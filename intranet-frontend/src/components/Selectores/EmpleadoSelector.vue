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
      hide-overlay
      transition="dialog-bottom-transition"
      @click:outside="cancel">
      <v-card color="background3" class="pa-10">
        <v-row class="pb-4" v-if="pageTitleFinal">
            <h2 class="ml-3">{{ this.pageTitleFinal }}</h2>
        </v-row>
        <!-- filtro de búsqueda y el botón de alta -->
        <v-row>
          <v-col cols="12">
            <v-text-field
                outlined
                class="text-field-class"
                v-model="search"
                @change="retrieveEmpleados"
                append-icon="mdi-magnify"
                :label="$t('lFilter')"
                single-line
                hide-details
            ></v-text-field>
          </v-col>
        </v-row>
        <v-row>
          <v-checkbox v-model="filterActive" @change="toggleFilterCheckbox" class="ml-3" hide-details :label="$t('lSeeActive')"></v-checkbox>
        </v-row>
        <!-- Componente tabla del selector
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
        -->

        <componente-tabla-selecable-pagination
            :selection="singleSelection"
            :item-key="itemKey"
            :total-items="optionsTable.totalItems"
            :total-pages="optionsTable.totalPages"
            :elements="elements"
            :headers="headers"
            @updateData="retrieveEmpleados"
            @saveObjects="saveEmpleados">
        </componente-tabla-selecable-pagination>

        <v-row class="mt-4 justify-start">
          <v-col cols="auto">
            <v-btn
                class="ml-3 mr-4"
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
import dialogAvisos from "@/components/Avisos/Dialog";
import componenteTablaSelecablePagination from '../ComponenteTablaSelecablePagination.vue';
const originView = 'selectorEmpleados'

export default {
  components: {dialogAvisos,   componenteTablaSelecablePagination },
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

      optionsTable: {
        page: 1,
        itemsPerPage: 5,
        totalItems: 0,
        totalPages: 0,
        sortBy: ['empleado.idCiaEmpleado'],
        sortDesc: [true],
        sorting: 'idCiaEmpleado' + ',' + 'asc'
      },

      usserLoggedIn:{},
      idCiaUsserLoggedIn: null,
      elements: [],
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

      selectedEmpleado: [{}],
      afterSelectionEmpleado: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', sortable: true, filterable: true, width: 'auto', class:'headerTableColor' },
        { text: this.$t('lName'), value: 'fullName', align: 'left', sortable: true, filterable: true, width: 'auto' , class:'headerTableColor'},
        { text: this.$t('lEmail'), value: 'email', align: 'left', sortable: true, filterable: true, width: 'auto', class:'headerTableColor' }
      ],

      filterActive: true,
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
    retrieveEmpleados (pageOptions) {
      this.elements = []
      this.loadingData = true

      if (pageOptions == undefined) {
        this.optionsTable.page = 1
        this.optionsTable.itemsPerPage = 5
      } else {
        this.optionsTable.page = pageOptions.page
        this.optionsTable.itemsPerPage = pageOptions.itemsPerPage
      }

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      let params = {
        pageOptions: optionsAux,
        userTextFilter: this.search.toString(),
        filterActive: this.filterActive,
        originView: this.$route.name
      }

      empleadosService.getSelectorEmpleados(params)
          .then((response) => {
            if (response.data.content.length != 0) {
              this.elements = response.data.content
              this.optionsTable.totalPages = response.data.totalPages
              this.optionsTable.totalItems = response.data.totalElements
            } else {
              if (this.dialogProyectoSelector) {
                this.gestionAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoProjects"), false, false)
              }
            }

            this.loadingData = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    /*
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

     */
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
    /*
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
    */

    /*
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

     */

    /*
    getDataView (){
      switch (this.$route.name) {

        case 'consultasVacacionesPasadas':
          if (this.empleadosList == null) {
            if(this.esAdmin)
              this.retrieveEmpleados()
            else
              this.IdEmpleadoManager = this.idCiaUsserLoggedIn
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

     */

    toggleFilterCheckbox(){
      this.retrieveEmpleados(this.optionsTable)
    },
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
    /*filteredElements(){
      return this.empleados.filter((element) => {
          let toSearch = element.idCiaEmpleado + element.nombre + element.primerApellido + element.segundoApellido + element.fullName

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    },
     */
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

  mounted() {
    this.retrieveEmpleados()
  }
}
</script>
