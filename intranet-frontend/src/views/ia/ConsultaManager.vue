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
                >
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalFin = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.menuFechaFin.save(fechaFin)">{{ $t('bSave') }}</v-btn>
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
                  :disabled="empDisabled"
                  type="text" clearable
                  readonly
                  append-icon="mdi-magnify"
                  @click="dialogEmpleadoSelector = true"
                  @click:clear="selectedEmpleados=[]; selectedIds=[]"
              >
              </v-text-field>
              <!-- Dialog de seleccion de empleado-->
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                  :empleadoSelected.sync="selectedEmpleados"
                  :singleSelection="false"
                  @cancel="dialogEmpleadoSelector = false"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar proyecto -->
            <v-col
                cols="6"
                md="3">
              <v-text-field
                  :value="projectSelectedIds"
                  type="text" clearable
                  append-icon="mdi-magnify"
                  :label="$t('tSelectProject')"
                  :disabled="projectDisabled"
                  @click="dialogProyectoSelector = true"
                  @click:clear="selectedProyecto=[]; projectSelectedIds=[]; projectDisabled=false"
              >
              </v-text-field>
              <proyecto-selector
                  :dialog-proyecto-selector.sync="dialogProyectoSelector"
                  :proyecto-selected.sync="selectedProyecto"
                  :page-title="this.$t('tSelectProject')"
                  @cancel="dialogProyectoSelector = false"
                  @save="saveProyectoSelector"
                  class="elevation-2"
              >
              </proyecto-selector>
            </v-col>
            <!-- Campo de texto para buscar unidad de ejecución -->
            <v-col
                cols="6"
                md="2">
              <v-text-field
                  :value="executionUnitSelectedIds"
                  type="text" clearable
                  append-icon="mdi-magnify"
                  :label="$t('tSelectExecutionUnit')"
                  :disabled="executionUnitDisabled"
                  @click="dialogExecutionUnitSelector = true"
                  @click:clear="executionUnitSelected=[]; executionUnitSelectedIds=[]; executionUnitDisabled=false"
              >
              </v-text-field>
              <unidades-ejecucion-selector
                  :dialogUnidadesEjecucionSelector.sync="dialogExecutionUnitSelector"
                  :unidadesSelected.sync="executionUnitSelected"
                  :unidadesEjecucionList.sync="executionUnitList"
                  :page-title="this.$t('tSelectExecutionUnit')"
                  :singleSelection="false"
                  @cancel="dialogExecutionUnitSelector = false"
                  @save="saveExecutionUnitSelector"
              >
              </unidades-ejecucion-selector>
            </v-col>
          </v-row>
          <!-- Botones de buscar y exportar-->
          <v-btn
              class="px-3 ma-3"
              right
              @click="stop"
              color="primary"
              :disabled="!fechaFin || !fechaInicio"
          >{{$t('bSearch')}}</v-btn>

          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                  class="px-3 ma-3"
                  right
                  :loading="dialogLoadSpinner"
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
        <!-- TODO Bloque a repetir por proyecto. Poner título en cada bloque identificando el proyecto y cliente -->
        <v-card-subtitle v-if="employeesSelected">
          <!-- Leyendas de tipos de estado de imputaciones -->
          <v-row>
            <v-col class="text-center">
              {{  $t('lDifferentCalculatedHours') }}
              <span style="background-color:#C44437; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{  $t('lModificada') }}
              <span style="background-color:#AED6F1; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{  $t('lCompletada') }}
              <span style="background-color:#2874A6; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{ $t('lRejected') }}
              <span style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{ $t('lValidated') }}
              <span style="background-color:#7DCEA0;  padding-left:19px; margin-left:5px"></span>
            </v-col>
          </v-row>
        </v-card-subtitle>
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
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.idCiaEmpleado">
              <td v-for="header in headersFinal" class="text-center" :key="header.idCiaEmpleado">
                <div v-if="header.value==='idCiaEmpleado'">
                  {{ item.idCiaEmpleado }}
                </div>
                <div v-else-if="header.value==='nombreCompleto'">
                  {{ item.nombreCompleto }}
                </div>
                <div v-else-if="header.value==='total'">
                  {{ item.total }}
                </div>
                <div v-else-if="header.value==='manager'">
                  {{ item.manager }}
                </div>
                <div v-else :class="item[header.value].color">
                  {{ item[header.value].value }}
                </div>
              </td>
            </tr>
          </template>
        </v-data-table>
        <!-- TODO Fin del bloque a repetir por proyecto -->
      </v-card>
    </v-form>
  </div>
</template>
<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector";
import proyectoSelector from "@/components/ProyectoSelector";
import LoadSpinner from "@/components/LoadSpinner"
import validations from "@/mixins/validations";

export default {
  name: "ConsultaManager",

  components: {
    empleadoSelector,
    proyectoSelector,
    UnidadesEjecucionSelector,
    LoadSpinner,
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
      empDisabled: false,

      // Variables para el selector de proyecto`
      dialogProyectoSelector: false,
      selectedProyecto: [],
      projectSelectedIds: [],
      projectList: [],
      projectDisabled: false,

      // Variables para el selector de Unidad de Ejecución
      dialogExecutionUnitSelector: false,
      executionUnitSelected: [],
      executionUnitSelectedIds: [],
      executionUnitList: [],
      executionUnitDisabled: false,

      // String para filtro de búsqueda
      search: '',

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,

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
    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for(let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      this.dialogEmpleadoSelector = false
    },

    searchVacations(){
      if(this.$refs.form.validate()) {
        this.dialogLoadSpinner = true
        this.message = 'Realizando busqueda'
        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.getVacationRequestQueryManager(this.selectedIds.toString(),this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
            .then((response) => {
              this.empleadosVacaciones = [];
              this.empleadosVacaciones = response.data
              this.dialogLoadSpinner = false
              if(this.empleadosVacaciones.length === 0){
                gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'))
              } else {
                this.employeesSelected = true
              }
            })

      }
    },

    confirmExport(){
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportSigning'),this.$t('lExportSigning'),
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
      if(this.$refs.form.validate()) {
        this.dialogLoadSpinner = true
        this.message = 'Procesando excel'
        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.exportConsultaManager(this.selectedIds.toString(),this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
            .then((response) => {
              this.dialogLoadSpinner = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'VacacionesConsultaManager.xlsx');
              document.body.appendChild(link);
              link.click();
            }).catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          this.dialogLoadSpinner = false
        })
      }
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    }
  }
}
</script>
