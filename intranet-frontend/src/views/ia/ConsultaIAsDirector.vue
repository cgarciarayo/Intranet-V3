<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    <div class="mt-5 ml-5" v-if=this.pageTitle>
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
                  ref="menuFechaInicio"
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
                      :label="$t('lInitialDate')"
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
                    locale="es-ES"
                    :first-day-of-week="1"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalInit = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.menuFechaInicio.save(fechaInicio)">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Fecha fin -->
            <v-col
                cols="6"
                md="2">
              <v-menu
                  ref="menuFechaFin"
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
                      :label="$t('lEndDate')"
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
                    locale="es-ES"
                    :first-day-of-week="1"
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalFin = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="[$refs.menuFechaFin.save(fechaFin)]">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Campo de texto para buscar empleados -->
            <v-col
                cols="6"
                md="2">
              <v-text-field
                  :value="selectedEmpleadosIds.join(', ')"
                  :label="$t('tSelectEmployee')"
                  :disabled="empDisabled"
                  type="text" clearable
                  readonly
                  append-icon="mdi-magnify"
                  @click="openDialogEmpleados()"
                  @click:clear="selectedEmpleados=[]; selectedEmpleadosIds=[]; manDisabled=false, rTDisabled=false, uEDisabled=false"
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
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar manager -->
            <v-col
                cols="6"
                md="2">
              <v-text-field
                  :value="managerSelectedIds"
                  type="text" clearable
                  append-icon="mdi-magnify"
                  :label="$t('tSelectManagers')"
                  :disabled="manDisabled"
                  @click="openDialogManager()"
                  @click:clear="managerSelected=[]; managerSelectedIds=[]; empDisabled=false"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogManagerSelector"
                  :empleadoSelected.sync="managerSelected"
                  :empleadosList.sync="managerList"
                  :page-title="this.$t('tSelectManagers')"
                  :singleSelection="false"
                  :disabled="!selectedEmpleadosIds"
                  @cancel="dialogManagerSelector = false;"
                  @save="saveManagerSelector"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar responsable técnico -->
            <v-col
                cols="6"
                md="2">
              <v-text-field
                  :value="rTSelectedIds"
                  type="text" clearable
                  append-icon="mdi-magnify"
                  :label="$t('tSelectRT')"
                  :disabled="rTDisabled"
                  @click="dialogRTSelector = true"
                  @click:clear="rTSelected=[]; rTSelectedIds=[]; rTDisabled=false"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogRTSelector"
                  :empleadoSelected.sync="rTSelected"
                  :empleadosList.sync="rTList"
                  :page-title="this.$t('tSelectRT')"
                  :singleSelection="false"
                  :disabled="!selectedEmpleadosIds"
                  @cancel="dialogRTSelector = false;"
                  @save="dialogRTSelector = false;"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar unidad de ejecución -->
            <v-col
                cols="6"
                md="2">
              <v-text-field
                  :value="unidadesEjecucionSelectedIds"
                  :label="$t('tSelectExecutionUnit')"
                  type="text" clearable
                  append-icon="mdi-magnify"
                  :disabled="uEDisabled"
                  @click="dialogEUSelector = true"
                  @click:clear="unidadesEjecucionSelectedIds=[];unidadesEjecucionSelected=[]"
              >
              </v-text-field>
              <UnidadesEjecucionSelector
                  :dialogUnidadesEjecucionSelector.sync="dialogEUSelector"
                  :unidadesSelected.sync="unidadesEjecucionSelected"
                  :unidades-ejecucion-list.sync="unidadesEjecucionList"
                  :singleSelection="false"
                  @cancel="dialogEUSelector=false"
                  @save="dialogEUSelector=false"
              >
              </UnidadesEjecucionSelector>
            </v-col>
          </v-row>
          <!-- Botones de buscar y exportar-->
          <v-btn
              class="px-3 ma-3"
              right
              @click="searchIAs"
              color="primary"
              :disabled="!fechaFin || !fechaInicio"
          >{{$t('bSearch')}}</v-btn>

          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                  class="px-3 ma-3"
                  right
                  :loading="dialogLoadSpinner"
                  v-bind="attrs"
                  v-on="on"
                  color="primary"
                  :disabled="!fechaFin || !fechaInicio"
              >{{$t('bExport')}}</v-btn>
            </template>
            <span>{{$t('ttExcelExport')}}</span>
          </v-tooltip>
        </v-card-title>
      </v-card>
    </v-form>

    <v-card class="ma-5 card-consultas" tile elevation="4" v-for="(value, key) in this.empleadosImputaciones" :key="key">
      <v-card-title>
        {{key}}
      </v-card-title>

      <v-card-text>
        <v-data-table
            v-if="employeesSelected"
            :headers=headersFinal
            :items="value"
        >
          <template v-slot:body="{ items }">
            <tr v-for="(item, index) in items" :key="item.index">
              <td  v-for="header in headersFinal" class="text-center" :key="header.index" >
                <div v-if="header.value==='idProyecto'">
                  {{ item.idProyecto }}
                </div>
                <div v-else-if="header.value==='empleados'">
                  {{ item.empleados.nombre }} {{ item.empleados.primerApellido }} {{ item.empleados.segundoApellido }}
                </div>
                <div v-else-if="header.value==='unidadEjecucion'">
                  {{ item.unidadEjecucion }}
                </div>
                <div v-else-if="header.value==='actividad'">
                  {{ item.empleados.actividad }}
                </div>
                <div v-else-if="header.value==='total'">
                  {{total[index]}}
                </div>
                <div v-else-if="item.empleados.fechaImputacion.includes(header.value)" :class="estadoImputaciones[item.idEstadoImputacion-1]">
                   {{item.empleados.horasImputadas[item.empleados.fechaImputacion.indexOf(header.value)]}}
                </div>
                <div v-else>
                  0
                </div>
              </td>
            </tr>
          </template>
        </v-data-table>

      </v-card-text>
    </v-card>
  </div>
</template>


<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector";
import LoadSpinner from "@/components/LoadSpinner"
import validations from "@/mixins/validations";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service";
import {gestionarAvisos} from "@/mixins/gestionAvisos";

export default {
  name: "ConsultaAdmin",

  components: {
    empleadoSelector,
    UnidadesEjecucionSelector,
    LoadSpinner,
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: '',
      fechaFin: '',

      total: [],

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedEmpleadosIds: [],
      empDisabled: false,

      // Variables para el selector de Manager
      dialogManagerSelector: false,
      managerSelected: [],
      managerSelectedIds: [],
      managerList: [],
      manDisabled: false,

      // Variables para el selector de Responsable Técnico
      dialogRTSelector: false,
      rTSelected: [],
      rTSelectedIds: [],
      rTList: [],
      rTDisabled: false,

      // Variables para el selector de Unidad de Ejecución
      dialogEUSelector: false,
      unidadesEjecucionSelected: [],
      unidadesEjecucionSelectedIds:[],
      unidadesEjecucionList: [],
      uEDisabled:false,

      estadoImputaciones: ["blue-grey lighten-4","blue darken-4","green accent-2","red lighten-4","yellow lighten-1","white"],

      // Array de imputaciones
      empleadosImputaciones: [],

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,

      // String para filtro de búsqueda
      search: '',

      // Reglas de validación
      rules: {
        val: validations
      },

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
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados) {
      this.selectedEmpleadosIds = []
      this.selectedEmpleados = empleados
      for (let emp of empleados) {
        this.selectedEmpleadosIds.push(emp.idCiaEmpleado)
      }
      this.dialogEmpleadoSelector = false
      this.manDisabled = empleados.length !== 0;
    },

    openDialogEmpleados() {
      this.dialogEmpleadoSelector = true
    },

    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param managers los empleados seleccionados
     */
    saveManagerSelector(managers) {
      this.managerSelectedIds = []
      this.managerSelected = managers
      for (let mng of managers) {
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

    openDialogManager() {
      this.getResponsablesTecnicos()
      this.dialogManagerSelector = true
    },


    searchIAs() {
      if (this.$refs.form.validate()) {
        this.loading = true
        this.message = 'Realizando busqueda'
        imputacionesActividadService.getActivityAllocationRequestQueryAdmin(this.selectedEmpleadosIds.toString(), this.fechaInicio, this.fechaFin, this.managerSelectedIds.toString(), this.rTSelectedIds.toString(), this.unidadesEjecucionSelectedIds.toString())
            .then((response) => {
              this.empleadosImputaciones = response.data
              if (this.empleadosImputaciones.length === 0) {
                gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoIAs'))
              } else {
                this.employeesSelected = true
                this.calcularTotal()
              }
              this.loading = false
            })
      }
    },

    calcularTotal() {
      this.empleadosImputaciones.length
      let horasEmpleado = []
      Object.values(this.empleadosImputaciones).forEach(function (emp) {
        if (emp.length !== 0) {
          emp.forEach(function (imp) {
            let suma = 0
            imp.empleados.horasImputadas.forEach(function (horas) {
              suma += horas
            })
            horasEmpleado.push(suma)
          })
        }
      })
      this.total = horasEmpleado
    },
  },


  computed: {
    pageTitle() {
      return this.$route.meta.title
    },

    headersFinal() {
      let header = []
      let p = {
        text: 'Cód. Proy.',
        value: 'idProyecto',
        width: '50',
        align: 'left',
      }
      header.push(p)
      let q = {
        text: 'Empleado',
        value: 'empleados',
        width: '220',
        align: 'left'
      }
      header.push(q)
      let r = {
        text: 'Unidad de Ejecución',
        value: 'unidadEjecucion',
        width: '220',
        align: 'left',
      }
      header.push(r)
      let a = {
        text: 'Actividad',
        value: 'actividad',
        width: '220',
        align: 'left',
      }
      header.push(a)
      let s = {
        text: 'Total',
        value: 'total',
        width: '60',
        align: 'center',
      }
      header.push(s)
      let inicio = new Date(this.fechaInicio)
      let fin = new Date(this.fechaFin)
      while(fin.getTime() >= inicio.getTime()){
        let currentMonth = inicio.getMonth() + 1
        if (currentMonth < 10) { currentMonth = '0' + currentMonth}
        let currenDate = inicio.getDate()
        if (currenDate < 10) { currenDate = '0' + currenDate}
        let o = {
          text:  currenDate + '/' +  currentMonth + '/' + inicio.getFullYear(),
          value:  currenDate + '/' +  currentMonth + '/' + inicio.getFullYear(),
          width: '100',
          align: 'center',
        }
        inicio.setDate(inicio.getDate() + 1);
        header.push(o)
      }

      return header;
    },

    listaFinal(){
      let lista = []
      let fInicio = new Date(this.fechaInicio)
      let fFin = new Date(this.fechaFin)
      this.empleadosImputaciones.length

      Object.values(this.empleadosImputaciones).forEach(function (emp){
        if(emp.length !== 0) {
          emp.forEach(function (imp) {
            let ob = {
              idProyecto: imp.idProyecto,
              empleado: imp.empleados.idCiaEmpleado + '-' + imp.empleados.nombre + ' ' + imp.empleados.primerApellido + ' ' + imp.empleados.segundoApellido,
              unidadEjecucion: imp.unidadEjecucion,
              actividad: imp.empleados.actividad,
            };

            let fechaPuntero = new Date(fInicio)
            while (fFin.getTime() > fechaPuntero.getTime()) {
              ob[fechaPuntero.getFullYear() + '-' + (fechaPuntero.getMonth() + 1) + '-' + fechaPuntero.getDate()] = {
                value: 0,
                color: "Ninguno",
              }
              fechaPuntero.setDate(fechaPuntero.getDate() + 1)
            }

          let contadorTotal = 0
          imp.empleados.fechaImputacion.forEach(function (fecha) {
            let fechaPuntero2 = new Date(fecha.substring(0,10))
            if(fechaPuntero2 >= fInicio && fechaPuntero2 <= fFin)
              ob[fechaPuntero2.getFullYear() + '-' + (fechaPuntero2.getMonth() + 1) + '-' + fechaPuntero2.getDate()] = {
                value: imp.empleados.horasImputadas[imp.empleados.fechaImputacion.indexOf(fecha)],
                color: "Ninguno"
              }
          })


            lista.push(ob)
          })
        }
      })

      return lista;
    },
  }
}
</script>

<style scoped>
.Pendiente {
  background-color: #cfd8dc;
}

.Cancelada {
  background-color: #C44437;
}

.Validada {
  background-color: #7DCEA0;
}

.Rechazada {
  background-color: #F5B7B1;
}

.Completada {
  background-color: #2874A6;
}
.Desconocido {
  background-color: #fff176;
}

</style>
