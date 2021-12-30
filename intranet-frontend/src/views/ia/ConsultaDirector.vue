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
                  <v-btn text color="primary" @click="[$refs.menuFechaFin.save(fechaFin)]">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Campo de texto para buscar empleados -->
            <v-col
                cols="6"
                md="2">
              <v-text-field
                  :value="selectedIds.join(', ')"
                  :label="$t('tSelectEmployee')"
                  :disabled="empDisabled"
                  type="text" clearable
                  readonly
                  append-icon="mdi-magnify"
                  @click="openDialogEmpleados()"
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
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar proyecto -->
            <v-col
                cols="6"
                md="2">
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
                  @cancel="dialogProyectoSelector = false;"
                  @save="dialogProyectoSelector = false;"
                  class="elevation-2"
              >
              </proyecto-selector>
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
                  :disabled="!selectedIds"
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
                  :disabled="!selectedIds"
                  @cancel="dialogExecutionUnitSelector = false;"
                  @save="dialogExecutionUnitSelector = false;"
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
import {empleadosService} from "@/services/mantenimiento/empleados.service";

export default {
  name: "ConsultaAdmin",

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

      // Variables para el selector de Responsable Técnico
      dialogRTSelector: false,
      rTSelected: [],
      rTSelectedIds: [],
      rTList: [],
      rTDisabled: false,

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

      // Valor seleccionado del combobox de estado
      selectEstado: "",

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
      this.manDisabled = empleados.length !== 0;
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

  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    }
  }
}
</script>
