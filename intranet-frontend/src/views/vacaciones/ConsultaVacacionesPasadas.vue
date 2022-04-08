<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>
    <v-form ref="form" lazy-validation>
      <v-card class="ma-5 card-consultas" tile elevation="4">
        <v-card-title>
          <v-row>
            <!-- Campo de texto para buscar empleados -->
            <v-col
                cols="12"
                sm="6"
                md="3">
              <v-text-field
                  outlined
                  class="text-field-class"
                  :value="selectedIds.join(', ')"
                  :label="$t('tSelectEmployee')"
                  :disabled="empDisabled"
                  type="text" clearable
                  readonly
                  append-icon="mdi-magnify"
                  @click="openDialogEmpleados"
                  @click:clear="selectedEmpleados=[]; selectedIds=[]; manDisabled=false"
              >
              </v-text-field>
              <!-- Dialog de seleccion de empleado-->
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                  :empleadoSelected.sync="selectedEmpleados"
                  :singleSelection="false"
                  @cancel="dialogEmpleadoSelector = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              />
            </v-col>
            <!-- Campo de texto para buscar manager -->
            <v-col
                v-show="isAdmin"
                cols="12"
                sm="6"
                md="3">
              <v-text-field
                  outlined
                  class="text-field-class"
                  :value="managerSelectedIds"
                  type="text" clearable
                  append-icon="mdi-magnify"
                  :label="$t('tSelectManagers')"
                  :disabled="manDisabled"
                  @click="openDialogManager"
                  @click:clear="managerSelected=[]; managerSelectedIds=[]; empDisabled=false"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogManagerSelector"
                  :empleadoSelected.sync="managerSelected"
                  :empleadosList.sync="managerList"
                  :page-title="this.$t('tSelectManagers')"
                  :singleSelection="false"
                  :disabled="!selectedIds"
                  @cancel="dialogManagerSelector = false;"
                  @save="saveManagerSelector"
              >
              </empleado-selector>
            </v-col>

              <v-checkbox
                  v-model="checkboxValue"
                  :label="$t('lEmployeesPastDaysVacation')"
              >
              </v-checkbox>


          </v-row>
        </v-card-title>

        <v-card-actions>
          <v-spacer></v-spacer>
          <!-- Botones de buscar y exportar-->
          <v-btn
              class=" ma-3"
              right
              @click="searchVacations"
              color="primary"
          >{{$t('bSearch')}}</v-btn>

          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                  class=" ma-3"
                  right
                  :loading="dialogLoadSpinner"
                  @click="confirmExport"
                  v-bind="attrs"
                  v-on="on"
                  color="primary"
              >{{$t('bExport')}}</v-btn>
            </template>
            <span>{{$t('ttExcelExport')}}</span>
          </v-tooltip>
        </v-card-actions>

        <v-text-field
            v-model="search"
            v-if="employeesSelected"
            :loading="loading"
            :loading-text="$t('lLoading')"
            class="mr-6"
            append-icon="mdi-magnify"
            :label="$t('lFilterCiaCode')"
            single-line
            hide-details
        ></v-text-field>
        <v-data-table
            v-if="employeesSelected"
            :headers=headersFinal
            :items=listaFinal
            :search="search"
            sort-by=key
            dense
        >
        </v-data-table>
        <!-- footer de la tabla-->
        <template v-slot:[`footer.page-text`]="props">
          {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
        </template>
      </v-card>
    </v-form>
  </div>
</template>


<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import LoadSpinner from "@/components/LoadSpinner"
import validations from "@/mixins/validations";
import {gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos} from "@/mixins/gestionAvisos";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";

export default {
  name: "ConsultaVacacionesPasadas",

  components: {
    empleadoSelector,
    LoadSpinner,
  },

  data() {
    return {
      //Variables usuario logged
      idCiaUsserLoggedIn: null,
      usserLoggedIn: {},
      rolesEmployee: {},
      isAdmin: false,

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedIds: [],
      empDisabled: false,

      // Variables para el selector de Manager
      dialogManagerSelector: false,
      managerSelected: [],
      managerSelectedIds: [],
      managerList: [],
      manDisabled: false,

      // Array que guarda la información con los empleados y sus vacaciones
      empleadosVacaciones: [],

      // String para filtro de búsqueda
      search: '',

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,

      // Lista para la tabla
      listaEmpleadosVacaciones: null,


      // Valor del checkbox
      checkboxValue: false,

      // Propiedades para el pie de tabla
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: '-1'}]
      },

      // Modal para la carga de datos
      loading: false,

      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
      progressColor: 'blue',
    }
  },
  methods: {

    getUserLogged(){
      empleadosService.getUserLoggedIn().then((response) => {
        this.usserLoggedIn=response.data
        this.rolesEmployee=response.data.roles
        this.idCiaUsserLoggedIn=response.data.idCiaEmpleado
        console.log(this.idCiaUsserLoggedIn)
        this.checkRolUser()
      })
    },

    checkRolUser() {
      for (let i = 0; i < this.rolesEmployee.length; i++) {
        if (this.rolesEmployee[i].idRol === 1) { //rol de admin
          this.isAdmin = true
        }
      }

    },

    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for(let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      this.dialogEmpleadoSelector = false
      this.manDisabled = empleados.length !== 0
      this.checkboxValue = false
    },

    openDialogEmpleados(){
      this.dialogEmpleadoSelector = true
    },

    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param managers los empleados seleccionados
     */
    saveManagerSelector(managers){
      this.managerSelectedIds = []
      this.managerSelected = managers
      for(let mng of managers) {
        this.managerSelectedIds.push(mng.idCiaEmpleado)
      }
      this.dialogManagerSelector = false
      this.empDisabled = managers.length !== 0;
    },

    getResponsablesTecnicos() {
      this.managerList = []
      empleadosService.getAllManagers(true)
          .then((response) => {
            this.managerList = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    openDialogManager(){
      this.getResponsablesTecnicos()
      this.dialogManagerSelector=true
    },

    searchVacations(){
      this.loading = true
      vacacionesService.getPastVacationDays(this.idCiaUsserLoggedIn, this.selectedIds.toString(), this.managerSelectedIds.toString())
          .then((response) => {
            this.empleadosVacaciones = [];
            this.empleadosVacaciones = response.data
            if(this.empleadosVacaciones.length === 0){
              gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'))
            } else {
              this.employeesSelected = true
            }
            this.loading = false
          })
    },

    confirmExport(){
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportPastVacationDays'),this.$t('lExportPastVacationsDays'),
            this.$t('bCancel').toUpperCase(),this.$t('bExport').toUpperCase()).then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta()
          }
        })
      }else{
        this.exportConsulta()
      }
    },

    exportConsulta(){
      this.dialogLoadSpinner = true
      this.message = 'Procesando excel'
      vacacionesService.exportConsultaDiasVacacionesPasadas(this.idCiaUsserLoggedIn, this.selectedIds.toString(), this.managerSelectedIds.toString())
          .then((response) => {
            this.dialogLoadSpinner = false
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', 'ConsultaDiasVacacionesPasadas.xlsx');
            document.body.appendChild(link);
            link.click();
          }).catch((error) => {
        gestionarErrores(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        this.dialogLoadSpinner = false
      })
    },
  },

  mounted() {
    this.getUserLogged()
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title
    },

    headersFinal() {
      let header = []
      let p = {
        text: this.$t('lCode'),
        value: 'idCiaEmpleado',
        width: '150',
        align: 'left',
      }
      header.push(p)
      let q = {
        text: this.$t('lEmployee'),
        value: 'empleado',
        width: '220',
        align: 'left'
      }
      header.push(q)
      let r = {
        text: this.$t('lManager'),
        value: 'manager',
        width: '220',
        align: 'left',
      }
      header.push(r)
      let s = {
        text: this.$t('lHolidayDaysPreviousYear'),
        value: 'diasVacacionesPasado',
        width: '60',
        align: 'center',
      }
      header.push(s)
      let t = {
        text: this.$t('lHolidayDaysCurrentYear'),
        value: 'diasVacacionesPresente',
        width: '60',
        align: 'center',
      }
      header.push(t)
      return header;
    },

    listaFinal(){
      let lista = []
      if(this.checkboxValue){
        this.empleadosVacaciones.forEach(function (emp){
          if(emp.length !== 0 && emp.diasVacacionesPasado !== 0){
              let ob = {
                idCiaEmpleado: emp.idCiaEmpleado,
                empleado: emp.nombre + ' ' + emp.primerApellido + ' ' + emp.segundoApellido,
                manager: (emp.manager === null) ? '' : emp.manager.nombre + ' ' + emp.manager.primerApellido + ' ' + emp.manager.segundoApellido,
                diasVacacionesPasado: emp.diasVacacionesPasado,
                diasVacacionesPresente: emp.diasVacacionesPresente,
              };
              lista.push(ob)
          }
        })
      }
      else {
        this.empleadosVacaciones.forEach(function (emp){
          if(emp.length !== 0){
            let ob = {
              idCiaEmpleado: emp.idCiaEmpleado,
              empleado: emp.nombre + ' ' + emp.primerApellido + ' ' + emp.segundoApellido,
              manager: (emp.manager === null) ? '' : emp.manager.nombre + ' ' + emp.manager.primerApellido + ' ' + emp.manager.segundoApellido,
              diasVacacionesPasado: emp.diasVacacionesPasado,
              diasVacacionesPresente: emp.diasVacacionesPresente,
            };
            lista.push(ob)
          }
        })
      }
      return lista;
    }
  },
}
</script>