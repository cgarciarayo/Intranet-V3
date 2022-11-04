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
      v-model="dialogProyectoSelector"
      persistent
      max-width="70%"
      overlay-opacity="0"
      transition="dialog-bottom-transition"
      @click:outside="cancel">
    <div>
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
                  :label="$t('lFilterProjects')"
                  single-line
                  hide-details
              ></v-text-field>
            </v-col>
          </v-row>
          <componente-tabla-selecable
                  :headers="headers"
                  :elements="elements"
                  :search="search"
                  :item-key="itemKey"
                  :selection="singleSelection"
                  :loading-data="loadingData"
                  :selected-elements="selectedProyecto"
                  @saveObjects="saveProyectos">
          </componente-tabla-selecable>
        </v-card-text>
          <v-row class="pb-5 px-6">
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
    </div>
  </v-dialog>
  </div>
</template>
<script>
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
import componenteTablaSelecable from '../ComponenteTablaSelecable.vue';
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name:'proyectoSelector',
  components: {
    componenteTablaSelecable,
    dialogAvisos
  },
  props: {
    dialogProyectoSelector: {
      type: Boolean,
      default: false
    },
    proyectoSelected: null,

    pageTitle:{
      type: String,
      default: null
    },
    proyectosList:{
      type: Array,
      default: null
    },
    // Multi-selection enable
    singleSelection: {
      type: Boolean,
      default: false
    },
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
      esRT: false,
      rolesEmployee:{},
      esAdmin: false,
      esRC: false,
      esDirector: false,
      esValidador: false,
      esManager: false,

      elements: [],
      proyectos: [{}],
      selectedProyecto: [],
      afterSelectionProyecto: [{}],
      emptySelection: [{}],
      search: '',
      itemKey: 'idProyecto',
      loadingData: false,

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        {text: this.$t('lCode'), value: 'idProyecto', align: 'left', sortable: true, filterable: true, class:'headerTableColor'},
        {text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, class:'headerTableColor'},
        // { text: this.$t('lCodeFather'), value: 'proyectoPadre.idProyecto', align: 'left', sortable: true, filterable: true, width: '18%' },
        {text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: true, filterable: true, class:'headerTableColor'},
        {text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: true, filterable: true, class:'headerTableColor'},
        {text: this.$t('lState'), value: 'estadoProyecto', align: 'left', sortable: true, filterable: true, class:'headerTableColor'},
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

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },

    retrieveProyectos (){
      this.elements = []
      this.loadingData = true
      gestionProyectosService.getAllActiveProjects().then((response) => {
            this.elements = response.data
            this.loadingData = false
            // Paginacion
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    retrieveProyectosByRT (){
      this.elements = []
      this.loadingData = true
      gestionProyectosService.getProjectsByIdRT(this.usserLoggedIn.idCiaEmpleado).then((response) => {
        this.elements = response.data
        this.loadingData = false
      })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    retrieveProyectosByRC (){
      this.elements = []
      this.loadingData = true
      gestionProyectosService.getProjectsByIdRC(this.usserLoggedIn.idCiaEmpleado).then((response) => {
        this.elements = response.data
        this.loadingData = false
      })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    retrieveProyectosByValidador() {
      this.loadingData = true
      gestionProyectosService.getProjectsByIdValidador(this.usserLoggedIn.idCiaEmpleado)
          .then(response => {
            this.elements = response.data
            this.loadingData = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    retrieveProyectosByManager() {
      this.loadingData = true
      gestionProyectosService.getProjectsByIdManager(this.usserLoggedIn.idCiaEmpleado)
          .then(response => {
            this.elements = response.data
            this.loadingData = false
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    cancel() {
      this.$emit('cancel')
      this.selectedProyecto = this.afterSelectionProyecto
    },
    /**Almacena los elementos traídos desde el hijo */
    saveProyectos(proyectos){
      this.selectedProyecto = proyectos
    },
    save() {
      switch(Object.prototype.toString.call(this.selectedProyecto)) {
        case '[object Array]':
          // Es un arreglo
          break;
        case '[object Object]':
          this.selectedProyecto = [this.selectedProyecto]
          break;
        default:
          // Es cualquier otro tipo incluyendo "Null", "Undefined",
          // "Arguments", "Boolean", "Date", "Error", "Function", "JSON", "Math",
          // "Number", "RegExp" y "String"
      }
      this.$emit('save', this.selectedProyecto)
      this.afterSelectionProyecto = this.selectedProyecto
      //this.selectedProyecto = this.emptySelection
    },
    checkView() {

      if (this.$route.name === 'consultaVacacionesRT' || this.$route.name === 'consultaPL') {
        if (this.esAdmin) {
          this.retrieveProyectos()
        } else if (this.esRT) {
          this.retrieveProyectosByRT()
        }
      } else if (this.$route.name === 'consultasProyectosResponsableComercialRentabilidad' || this.$route.name === 'consultaRC') {
         if (this.esRC) {
          this.retrieveProyectosByRC()
        }
      } else if (this.$route.name === 'consultaValidador') {
        if (this.esAdmin) {
          this.retrieveProyectos()
        } else if (this.esValidador) {
          this.retrieveProyectosByValidador()
        }
      } else if (this.$route.name === 'consultasProyectosResponsableTecnicoRentabilidad') {
        if (this.esRT) {
          this.retrieveProyectosByRT()
        }
      } else if (this.$route.name === 'consultaManager') {
        if (this.esManager) {
          this.retrieveProyectosByManager()
        }

      }else{
        this.retrieveProyectos()
      }
        
    },
    getUserLogged(){
      let user = JSON.parse(this.$store.getters.user)
      this.usserLoggedIn = user
      this.rolesEmployee = user.roles
      this.idCiaUsserLoggedIn = user.idCiaEmpleado
      this.checkRolUser()
      this.checkView()
    },
    checkRolUser(){
      for (let i =0; i<this.rolesEmployee.length; i++){
        if(this.rolesEmployee[i].idRol===1){ //rol de admin
          this.esAdmin= true
        }else if(this.rolesEmployee[i].idRol===4){ //rol de Director
          this.esDirector= true
        }else if(this.rolesEmployee[i].idRol===5){ //rol de RT
          this.esRT= true
        }else if(this.rolesEmployee[i].idRol===7){ //rol de RC
          this.esRC = true
        } else if (this.rolesEmployee[i].idRol === 9) { //rol de Validador
          this.esValidador = true
        } else if (this.rolesEmployee[i].idRol === 6) { //rol de Manager
          this.esManager = true
        }
      }
    },
  },

  computed: {
    pageTitleFinal () {
      if (this.pageTitle == null){
        return this.$t('tSelectProject')
      }else {
        return this.pageTitle
      }
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  watch: {
    proyectoSelected: function(){
      //this.selectedProyecto = this.proyectoSelected
      if(this.singleSelection){
        this.afterSelectionProyecto[0] = this.selectedProyecto[0] = this.proyectoSelected
      }else{
        this.afterSelectionProyecto = this.selectedProyecto = this.proyectoSelected
      }
    },
    proyectosList: function (){
      this.elements = this.proyectosList
    }
  },
  mounted() {
    if(this.proyectosList != null)
      this.elements = this.proyectosList
    this.getUserLogged()
  }
}
</script>
