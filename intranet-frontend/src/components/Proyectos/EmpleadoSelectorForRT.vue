<template>
  <div>
  <v-dialog
      v-model="dialogEmpleadoSelector"
      persistent
      max-width="1000px"
      hide-overlay
      transition="dialog-bottom-transition"
      @click:outside="cancel">
    <div>
      <v-card>
        <div class="mt-5 pl-5" v-if=this.pageTitleFinal>
          <h2>{{this.pageTitleFinal}}</h2>
        </div>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>
        <!-- Tabla -->
        <v-container>
          <v-layout style="max-height: 55vh"> <!--vh is equivalent to %-->
            <v-flex style="overflow: auto">
              <v-data-table
                  v-model="selectedEmpleado"
                  :headers="headers"
                  :items="empleados"
                  :single-select="singleSelection"
                  show-select
                  class="elevation-1"
                  :search="search"
                  :footer-props="footerProps"
                  item-key="idCiaEmpleado"
                  return-object
                  :options="optionsTable"
              >
                <!-- footer de la tabla-->
                <template v-slot:[`footer.page-text`]="props">
                  {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
                </template>
              </v-data-table>
            </v-flex>
          </v-layout>
        </v-container>
        <v-card-actions>
          <v-spacer></v-spacer>
          <v-btn
              color="primary"
              @click="save"
          >
            {{ $t('bSave') }}
          </v-btn>
          <v-btn
              :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
              @click="cancel"
          >
            {{ $t('bCancel') }}
          </v-btn>
          <v-spacer></v-spacer>
        </v-card-actions>
      </v-card>
    </div>
  </v-dialog>
  </div>
</template>
<script>
import {empleadosService} from '@/services/mantenimiento/empleados.service.js'
import dialogAvisos from "@/components/Avisos/Dialog";
const originView = 'selectorEmpleadosRT'

export default {
  name:'empleadoSelectorForRT',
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
  },
  components:{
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

      empleados: [],
      usserLoggedIn: {},
      IdEmpleadoManager: null,
      search: '',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      optionsTable: {
        sortBy: ['idCiaEmpleado'],
        sortDesc: [false],
      },
      selectedEmpleado: [{}],
      defaultEmpleado: [{}],
      afterSelectionEmpleado: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lEmail'), value: 'email', align: 'left', sortable: true, filterable: true, width: 'auto' }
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

    retrieveEmpleadosForRT () {
      empleadosService.getAllEmployees(true, originView)
          .then((response) => {
            this.empleados = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    retrieveEmpleadosByManager () {
      empleadosService.getEmployeeByIdCiaManager(this.IdEmpleadoManager)
          .then((response) => {
            this.empleados = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    cancel(){
      this.$emit('cancel')
      this.selectedEmpleado = this.afterSelectionEmpleado
    },
    save(){
      if(this.singleSelection) {
        this.$emit('save', this.selectedEmpleado[0])
        this.afterSelectionEmpleado[0] = this.selectedEmpleado[0]
      }
      else {
        let realSelectedEmpleado = this.selectedEmpleado
        realSelectedEmpleado = realSelectedEmpleado.filter((empleado) => {
          return typeof empleado['idCiaEmpleado'] !== 'undefined'
        })
        this.$emit('save', realSelectedEmpleado)
        this.afterSelectionEmpleado = this.selectedEmpleado
      }
      this.selectedEmpleado = this.defaultEmpleado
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
      empleadosService.getUserLoggedIn().then((response) => {
        this.usserLoggedIn=response.data
      })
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
  },
  watch: {
    empleadoSelected: function(){
      if(this.singleSelection) {
        this.afterSelectionEmpleado[0] = this.selectedEmpleado[0] = this.empleadoSelected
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

    if(this.$route.name !== 'consultasVacacionesManager') {
      if (this.empleadosList == null) {
        this.retrieveEmpleadosF()
      } else {
        this.empleados = this.empleadosList
      }
    }else {
      if (this.empleadosList == null) {
        this.getManagerUser()
      } else {
        this.empleados = this.empleadosList
      }

    }

  },

}
</script>
