<template>
  <v-dialog
      v-model="dialogEmpleadoSelector"
      persistent
      max-width="1000px"
      overlay-opacity="0"
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <v-card-title>
          <div class="mt-5 pl-5" v-if=this.pageTitleFinal>
            <h1>{{ this.pageTitleFinal }}</h1>
          </div>
        </v-card-title>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-text>
          <v-text-field
                outlined
                class="text-field-class mr-6"
                v-model="search"
                append-icon="mdi-magnify"
                :label="$t('lFilter')"
                single-line
                hide-details
            ></v-text-field>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
        </v-card-text>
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
              style="margin: 5px"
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
              color="secondary"
              @click="cancel"
          >
            {{ $t('bCancel') }}
          </v-btn>
          <v-btn
              color="primary"
              @click="save"
          >
            {{ $t('bSave') }}
          </v-btn>
          <v-spacer></v-spacer>
        </v-card-actions>
      </v-card>
    </div>
  </v-dialog>
</template>
<script>
import {empleadosService} from '@/services/mantenimiento/empleados.service.js'
import {gestionProyectosService} from '@/services/proyectos/gestionProyectos.service'
import {gestionarErrores} from "@/mixins/gestionAvisos";
const originView = 'selectorEmpleados'

export default {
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
  },
  data () {
    return {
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
      empleadoManager: [],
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
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lSurname'), value: 'primerApellido', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: true, filterable: true, width: 'auto' },
        { text: this.$t('lEmail'), value: 'email', align: 'start', sortable: true, filterable: true, width: 'auto' }
      ],
    }
  },
  methods: {
    retrieveEmpleados () {
      empleadosService.getAllEmployees(true, originView)
          .then((response) => {
            this.empleados = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    retrieveEmpleadosByManager () {
      empleadosService.getEmployeeByIdCiaManager(this.IdEmpleadoManager)
          .then((response) => {
            this.empleados = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    //método que será llamado por el componente padre
    retrieveEmployeesByidManagersList(idManagersList){
      empleadosService.getEmployeeByIdManagerList(idManagersList.toString())
      .then((response) => {
        this.empleados = response.data
      })
      .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    retrieveEmpleadosByRT () {
      gestionProyectosService.getProjectsIdsByIdRT(this.idCiaUsserLoggedIn)
          .then((response) => {
            this.proyectosIds = response.data
            console.log(this.proyectosIds)
            gestionProyectosService.getAllEmployeesIdsByProjects(this.proyectosIds.toString())
                .then((response) => {
                  this.empleadosIds = response.data
                  empleadosService.getEmployeesByIdsCia(this.empleadosIds.toString())
                      .then((response) => {
                        this.empleados = response.data
                      })
                      .catch((error) => {
                        gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                      })
                })
                .catch((error) => {
                  gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                      this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                })
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    //método que será llamado por el componente padre
    retrieveEmployeesByIdRTList(idRTList){
      empleadosService.getEmployeeByIdRTList(idRTList.toString())
      .then((response) => {
        this.empleados = response.data
      })
      .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    retrieveEmpleadosByValidador() {
      empleadosService.getEmployeesByIdCiaValidador(this.idCiaUsserLoggedIn)
          .then((response) => {
            this.empleados = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    retrieveEmpleadosByRC() {
      empleadosService.getEmployeesByIdCiaRC(this.idCiaUsserLoggedIn)
          .then((response) => {
            this.empleados = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    cancel() {
      this.$emit('cancel')
      this.selectedEmpleado = this.afterSelectionEmpleado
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
      // this.selectedEmpleado = this.defaultEmpleado
    },

    getManagerUser(){
      empleadosService.getManagerUser().then((response) => {
        this.IdEmpleadoManager = response.data.idCiaEmpleado
        this.retrieveEmpleadosByManager();
      })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getUserLogged(){
      empleadosService.getUserLoggedIn().then((response) => {
        this.usserLoggedIn=response.data
        this.rolesEmployee=response.data.roles
        this.idCiaUsserLoggedIn=response.data.idCiaEmpleado
        this.checkRolUser()
        this.getDataView()
      })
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
