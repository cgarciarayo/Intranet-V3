<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <v-form ref="form" lazy-validation>
      <v-card class="ma-5 card-consultas" tile elevation="4">
        <v-card-title>
          <v-row>
            <!-- Fecha inicio -->
            <v-col
              cols="6"
              md="2">
              <v-menu
                  class="px-4 ma-4"
                  ref="menuMesInicio"
                  v-model="modalInit"
                  :close-on-content-click="false"
                  :return-value.sync="fechaInicio"
                  transition="scale-transition"
                  offset-y
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaInicio"
                      :rules="[rules.val.required]"
                      append-icon="mdi-calendar-month"
                      :label="$t('lInitialMonth')"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-if="modalInit"
                    v-model="fechaInicio"
                    :max="fechaFin"
                    width="300"
                    type="month"
                    locale="es-ES"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalInit = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.menuMesInicio.save(fechaInicio)">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Fecha fin -->
            <v-col
                cols="6"
                md="2">
              <v-menu
                  ref="menuMesFin"
                  v-model="modalFin"
                  :close-on-content-click="false"
                  :return-value.sync="fechaFin"
                  :disabled="!fechaInicio"
                  transition="scale-transition"
                  offset-y
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaFin"
                      :rules="[rules.val.required]"
                      append-icon="mdi-calendar-month-outline"
                      :label="$t('lFinalMonth')"
                      :disabled="!fechaInicio"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-if="modalFin"
                    v-model="fechaFin"
                    :min="fechaInicio"
                    width="300"
                    type="month"
                    locale="es-ES"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalFin = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="[$refs.menuMesFin.save(fechaFin)]">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Campo de texto para buscar empleados -->
            <v-col
                cols="6"
                md="3">
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('tSelectEmployee')"
                  type="text"
                  readonly
                  append-icon="mdi-magnify"
                  @click="openDialogEmpleados()"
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
                cols="6"
                md="2">
              <v-text-field
                  :value="rtsSelectedIds"
                  type="text" clearable
                  append-icon="mdi-magnify"
                  :label="$t('tSelectManagers')"
                  @click="openDialogManager()"
                  @click:clear="rtsSelected=[]; rtsSelectedIds=[]"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogRTsSelector"
                  :empleadoSelected.sync="rtsSelected"
                  :empleadosList.sync="rtsList"
                  :page-title="this.$t('tSelectManagers')"
                  :singleSelection="false"
                  @cancel="dialogRTsSelector = false;"
                  @save="saveRTsSelector"
              >
              </empleado-selector>
            </v-col>
            <v-col
                cols="6"
                md="2">
              <v-autocomplete
                  v-model="selectEstado"
                  :items="estadosArray"
                  item-text="estado"
                  clearable
                  :label="$t('lState')"
                  append-icon="mdi-magnify"
              >
              </v-autocomplete>
            </v-col>
          </v-row>
          <!-- Botones de buscar y exportar-->
          <v-btn
              class="px-3 ma-3"
              right
              @click="searchVacations"
              color="primary"
              :disabled="!fechaFin || !fechaInicio"
          >{{$t('bSearch')}}</v-btn>

          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                  class="px-3 ma-3"
                  right
                  :loading="loadingExcel"
                  @click="confirmExport"
                  v-bind="attrs"
                  v-on="on"
                  color="primary"
                  :disabled="!fechaFin || !fechaInicio"
              >{{$t('bExport')}}</v-btn>
            </template>
            <span>{{$t('ttExcelExport')}}</span>
          </v-tooltip>
        </v-card-title>
        <!-- data table con meses de cada empleado-->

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
import validations from "@/mixins/validations";
import {gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  name: "ConsultaVacacionesAdmin",

  components: {
    empleadoSelector
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: '',
      fechaFin: '',

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedIds: [],

      // Variables para el selector de RTs
      dialogRTsSelector: false,
      rtsSelected: [],
      rtsSelectedIds: [],
      rtsList: [],

      // Array que guarda la información con los empleados y sus vacaciones
      empleadosVacaciones: null,

      // String para filtro de búsqueda
      search: '',

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,

      // Reglas de validación
      rules: {
        val: validations
      },

      // Valor seleccionado del combobox de estado
      selectEstado: "",

      // Valores posibles de estado
      estadosVacaciones:{
        pendientePL:{
          id: 10,
          descripcion: "Pendiente Validacion Pl",
          estado: ESTADO_PENDIENTE,
          color: '#F4D03F'
        },
        pendienteManager:{
          id: 11,
          descripcion: "Pendiente Validacion Manager",
          estado: ESTADO_PENDIENTE,
          color: '#F4D03F'
        },
        pendienteRRHH:{
          id: 12,
          descripcion: "Pendiente Validacion RRHH",
          estado: ESTADO_PENDIENTE,
          color: '#F4D03F'
        },
        rechazadaPL:{
          id: 13,
          descripcion: "Rechazada por Pl",
          estado: ESTADO_RECHAZADA,
          color: 'red'
        },
        rechazadaManager:{
          id: 14,
          descripcion: "Rechazada por Manager",
          estado: ESTADO_RECHAZADA,
          color: 'red'
        },
        rechazadaRRHH:{
          id: 15,
          descripcion: "Rechazada por RRHH",
          estado: ESTADO_RECHAZADA,
          color: 'red'
        },
        validada:{
          id: 16,
          descripcion: "Validada",
          estado: ESTADO_VALIDADA,
          color: '#2ECC71'
        },
        cancelada:{
          id: 17,
          descripcion: "Cancelada por el usuario",
          estado: ESTADO_CANCELADA,
          color: '#E3DAF7'
        },
        disfrutada:{
          id: 18,
          descripcion: "Disfrutada",
          estado: ESTADO_DISFRUTADA,
          color: '#2ECC71'
        },
        disfrutadaPendiente:{
          id: 19,
          descripcion: "Disfrutada pendiente de validacion",
          estado: ESTADO_DISFRUTADA_PENDIENTE,
          color: '#A5CE53'
        },
      },

      // Array de estados
      estadosArray: [
          ESTADO_PENDIENTE, ESTADO_CANCELADA, ESTADO_VALIDADA, ESTADO_RECHAZADA, ESTADO_DISFRUTADA, ESTADO_DISFRUTADA_PENDIENTE
      ],

      // Propiedades para el pie de tabla
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: '-1'}]
      },

      // Modal de la carga del excel
      loadingExcel: false,
    }
  },
  methods: {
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
    },

    openDialogEmpleados(){
      this.dialogEmpleadoSelector = true
    },

    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param managers los empleados seleccionados
     */
    saveRTsSelector(managers){
      this.rtsSelectedIds = []
      this.rtsSelected = managers
      for(let mng of managers) {
        this.rtsSelectedIds.push(mng.idCiaEmpleado)
      }
      this.dialogRTsSelector = false
    },

    getResponsablesTecnicos() {
      this.rtsList = []
      empleadosService.getRtsFromProjectsByUser(true)
          .then((response) => {
            this.rtsList = response.data
            this.rtFilterActive = this.rtsList.length > 1;
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    openDialogManager(){
      this.getResponsablesTecnicos()
      this.dialogRTsSelector=true
    },

    searchVacations(){
      console.log("search")
      if(this.$refs.form.validate()) {
        this.loading = true
        vacacionesService.getVacationRequestQueryAdmin(this.selectedIds.toString(), this.rtsSelectedIds.toString(), this.fechaInicio + '-01', this.fechaFin + '-01', this.selectEstado)
            .then((response) => {
              this.empleadosVacaciones = [];
              this.empleadosVacaciones = response.data
              this.employeesSelected = true
              this.loading = false
            })
      }
    },

    confirmExport(){
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportSigning'),this.$t('lExportSigning'),
            this.$t('bCancel').toUpperCase(),this.$t('bExport').toUpperCase()).then((result) => {
          if (result.isConfirmed) {
            this.exportHorasTotales()
          }
        })
      }else{
        this.exportHorasTotales()
      }
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    headersFinal() {
      let header = []
      let p = {
        text: 'Código',
        value: 'idCiaEmpleado',
        width: '150',
        align: 'left',
      }
      header.push(p)
      let n = {
        text: 'Nombre completo',
        value: 'nombreCompleto',
        width: '220',
        align: 'left',
      }
      header.push(n)
      this.empleadosFichajesMap[0].tiempoMes.forEach(function (x) {
        let o = {
          text: x.key,
          value: x.key,
          width: '145',
          align: 'center',
        }
        header.push(o)
      })

      return header;
    },
    listaFinal() {
      let lista = []
      let i = 0;
      console.log('empleadosFichajesMap: ' + this.empleadosFichajesMap)

      this.empleadosFichajesMap.forEach(function (emp){
        console.log('emp: ' + emp.nombreCompleto)
        let ob = {
          idCiaEmpleado: emp.idCiaEmpleado,
          nombreCompleto: emp.nombreCompleto
        };

        emp.tiempoMes.forEach(function (x){
          let t;
          let h = Math.floor(x.value / 3600)
          let m = Math.floor(x.value % 3600 / 60)
          if(h===0 && m === 0){
            t = '--'
          } else {
            if(h<10)
              h = "0" + h;
            if(m<10)
              m = "0" + m;
            t = h + ':' + m
          }
          ob[x.key] = t;
        })
        lista.push(ob);
        i++;
      })

      return lista;
    },
  }
}
</script>

<style scoped>
/*Animation of loading excel*/
@-moz-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@-webkit-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@-o-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>