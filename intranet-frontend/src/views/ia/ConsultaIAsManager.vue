<template>
  <div>
    <LoadSpinner
      :dialogLoadSpinner.sync="dialogLoadSpinner"
      :message.sync="message"
      :progressColor.sync="progressColor"
    />
    <div class="mt-5 ml-5" v-if="this.pageTitle">
      <h1>{{ this.pageTitle }}</h1>
    </div>
    <v-form ref="form" lazy-validation>
      <v-card class="ma-5 card-consultas" tile elevation="4">
        <v-card-title>
          <v-row>
            <!-- Fecha inicio -->
            <v-col cols="6" md="2">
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
                  <v-btn text color="primary" @click="modalInit = false">{{
                    $t("bCancel")
                  }}</v-btn>
                  <v-btn
                    text
                    color="primary"
                    @click="$refs.menuFechaInicio.save(fechaInicio)"
                    >{{ $t("bSave") }}</v-btn
                  >
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Fecha fin -->
            <v-col cols="6" md="2">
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
                  <v-btn text color="primary" @click="modalFin = false">{{
                    $t("bCancel")
                  }}</v-btn>
                  <v-btn
                    text
                    color="primary"
                    @click="$refs.menuFechaFin.save(fechaFin)"
                    >{{ $t("bSave") }}</v-btn
                  >
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Campo de texto para buscar empleados -->
            <v-col cols="6" md="3">
              <v-text-field
                :value="selectedIds.join(', ')"
                :label="$t('tSelectEmployee')"
                :disabled="empDisabled"
                type="text"
                clearable
                readonly
                append-icon="mdi-magnify"
                @click="dialogEmpleadoSelector = true"
                @click:clear="
                  selectedEmpleados = [];
                  selectedIds = [];
                  empDisabled = false;
                "
              >
              </v-text-field>
              <!-- Dialog de seleccion de empleado -->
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
            <v-col cols="6" md="3">
              <v-text-field
                :value="selectedProjectsIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('tSelectProject')"
                :disabled="projectDisabled"
                @click="dialogProyectoSelector = true"
                @click:clear="
                  selectedProjects = [];
                  selectedProjectsIds = [];
                  projectDisabled = false;
                "
              >
              </v-text-field>
              <proyecto-selector
                :dialog-proyecto-selector.sync="dialogProyectoSelector"
                :proyecto-selected.sync="selectedProjects"
                :page-title="this.$t('tSelectProject')"
                @cancel="dialogProyectoSelector = false"
                @save="saveProyectoSelector"
                class="elevation-2"
              >
              </proyecto-selector>
            </v-col>
            <!-- Campo de texto para buscar unidad de ejecución -->
            <v-col cols="6" md="2">
              <v-text-field
                :value="executionUnitSelectedIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('tSelectExecutionUnit')"
                :disabled="executionUnitDisabled"
                @click="dialogUnidadEjecucionSelector = true"
                @click:clear="
                  executionUnitSelected = [];
                  executionUnitSelectedIds = [];
                  executionUnitDisabled = false;
                "
              >
              </v-text-field>
              <unidades-ejecucion-selector
                :dialogUnidadesEjecucionSelector.sync="
                  dialogUnidadEjecucionSelector
                "
                :unidadesSelected.sync="executionUnitSelected"
                :unidadesEjecucionList.sync="executionUnitList"
                :page-title="this.$t('tSelectExecutionUnit')"
                :singleSelection="false"
                @cancel="dialogUnidadEjecucionSelector = false"
                @save="saveUnidadEjecucionSelector"
              >
              </unidades-ejecucion-selector>
            </v-col>
          </v-row>
          <!-- Botones de buscar y exportar -->
          <v-btn
            class="px-3 ma-3"
            right
            @click="searchIAs"
            color="primary"
            :disabled="!fechaFin || !fechaInicio"
            >{{ $t("bSearch") }}</v-btn
          >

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
                >{{ $t("bExport") }}</v-btn
              >
            </template>
            <span>{{ $t("ttExcelExport") }}</span>
          </v-tooltip>
        </v-card-title>
      </v-card>
    </v-form>
    <v-card
      class="ma-5 card-consultas"
      tile
      elevation="4"
      v-for="(value, key) in this.empleadosImputaciones"
      :key="key"
    >
      <v-card-title>
        {{ key }}
      </v-card-title>
      <v-card-subtitle v-if="dateSelected">
        <!-- Leyendas de tipos de estado de imputaciones -->
        <v-row>
          <v-col class="text-center">
            {{ $t("lDifferentCalculatedHours") }}
            <span
              style="background-color:#C44437; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col class="text-center">
            {{ $t("lPending") }}
            <span
              style="background-color:#cfd8dc; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col class="text-center">
            {{ $t("lCompletada") }}
            <span
              style="background-color:#0d47a1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col class="text-center">
            {{ $t("lValidated") }}
            <span
              style="background-color:#69f0ae;  padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col class="text-center">
            {{ $t("lRejected") }}
            <span
              style="background-color:#ffcdd2; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col class="text-center">
            {{ $t("lModificada") }}
            <span
              style="background-color:#ffee58; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
        </v-row>
      </v-card-subtitle>
      <v-card-text>
        <v-data-table
          v-if="dateSelected"
          :headers="headersFinal"
          :items="value"
          class="fluid-table"
        >
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.index">
              <td
                v-for="header in headersFinal"
                class="text-center headcol"
                :key="header.index"
              >
                <div v-if="header.value === 'idProyecto'">
                  {{ item.idProyecto }}
                </div>
                <div v-else-if="header.value === 'empleados'">
                  {{ item.empleados.nombre }}
                  {{ item.empleados.primerApellido }}
                  {{ item.empleados.segundoApellido }}
                </div>
                <div v-else-if="header.value === 'unidadEjecucion'">
                  {{ item.unidadEjecucion }}
                </div>
                <div v-else-if="header.value === 'actividad'">
                  {{ item.empleados.actividad }}
                </div>
                <div v-else-if="header.value === 'total'">
                  {{ item.empleados.horasTotales }}
                </div>
                <div
                  v-else-if="
                    item.empleados.fechaImputacion.includes(header.value)
                  "
                  :class="estadoImputaciones[item.idEstadoImputacion - 1]"
                >
                  {{
                    item.empleados.horasImputadas[
                      item.empleados.fechaImputacion.indexOf(header.value)
                    ]
                  }}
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
import empleadoSelector from "@/components/EmpleadoSelector"
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector"
import proyectoSelector from "@/components/ProyectoSelector"
import LoadSpinner from "@/components/LoadSpinner"
import validations from "@/mixins/validations"
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service"
import { unidadesEjecucionService } from "@/services/mantenimiento/unidadEjecucion.service"
import { gestionarErrores, gestionarAvisos } from "@/mixins/gestionAvisos"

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
      fechaInicio: "",
      fechaFin: "",

      total: [],

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedIds: [],
      empDisabled: false,

      // Variables para el selector de proyecto
      dialogProyectoSelector: false,
      selectedProjects: [],
      selectedProjectsIds: [],
      projectsList: [],
      projectDisabled: false,

      // Variables para el selector de Unidad de Ejecución
      dialogUnidadEjecucionSelector: false,
      executionUnitSelected: [],
      executionUnitSelectedIds: [],
      executionUnitList: [],
      executionUnitDisabled: false,

      // Array que guarda la información con los empleados y sus imputaciones
      empleadosImputaciones: [],

      // Array con los colores de los estados de imputaciones
      estadoImputaciones: [
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],

      // String para filtro de búsqueda
      search: "",

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      dateSelected: false,

      // Reglas de validación
      rules: {
        val: validations,
      },

      // Propiedades para el pie de tabla
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: "-1" },
        ],
      },

      // Modal para la carga de datos
      loading: false,

      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",
    }
  },
  methods: {
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados) {
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for (let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      this.dialogEmpleadoSelector = false
    },
    /**
     * Mét0do que es llamado cuando el selector de proyectos devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param proyectos los proyectos seleccionados
     */
    saveProyectoSelector(proyectos) {
      this.selectedProjectsIds = []
      this.selectedProjects = proyectos
      for (let pro of proyectos) {
        this.selectedProjectsIds.push(pro.idProyecto)
      }
      this.dialogProyectoSelector = false
    },
    /**
     * Mét0do que devuelve todas las unidades de ejecución.
     */
    getUnidadesEjecucion() {
      unidadesEjecucionService
        .getAllUnits()
        .then((response) => {
          this.executionUnitList = response.data
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("lErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          )
        })
    },
    /**
     * Mét0do que es llamado cuando el selector de unidades de ejecución devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param unidadesEjecucion las unidades de ejecución seleccionadas
     */
    saveUnidadEjecucionSelector(unidadesEjecucion) {
      this.executionUnitSelectedIds = []
      this.executionUnitSelected = unidadesEjecucion
      for (let ue of unidadesEjecucion) {
        this.executionUnitSelectedIds.push(ue.idUnidadEjecucion)
      }
      this.dialogUnidadEjecucionSelector = false
    },
    searchIAs() {
      if (this.$refs.form.validate()) {
        this.loading = true
        this.message = "Realizando busqueda"
        imputacionesActividadService
          .getActivityAllocationRequestQueryManager(
            this.selectedIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.executionUnitSelectedIds.toString()
          )
          .then((response) => {
            this.empleadosImputaciones = response.data
            if (this.empleadosImputaciones.length === 0) {
              gestionarAvisos(
                "warning",
                this.$t("tInfoAlert"),
                this.$t("lNoIAs")
              )
            } else {
              this.dateSelected = true
            }
            this.loading = false
          })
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
        text: "Cód. Proy.",
        value: "idProyecto",
        width: "150",
        align: "left",
      }
      header.push(p)
      let q = {
        text: "Empleado",
        value: "empleados",
        width: "220",
        align: "left",
      }
      header.push(q)
      let r = {
        text: "Unidad de Ejecución",
        value: "unidadEjecucion",
        width: "220",
        align: "left",
      }
      header.push(r)
      let a = {
        text: "Actividad",
        value: "actividad",
        width: "220",
        align: "left",
      }
      header.push(a)
      let s = {
        text: "Total",
        value: "total",
        width: "60",
        align: "center",
      }
      header.push(s)
      // tengo que recorrer desde fecha inicio hasta fecha fin poniendo 1 y 0
      let inicio = new Date(this.fechaInicio)
      let fin = new Date(this.fechaFin)
      while (fin.getTime() >= inicio.getTime()) {
        let currentMonth = inicio.getMonth() + 1
        if (currentMonth < 10) {
          currentMonth = "0" + currentMonth
        }
        let currenDate = inicio.getDate()
        if (currenDate < 10) {
          currenDate = "0" + currenDate
        }
        let o = {
          text: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
        }
        inicio.setDate(inicio.getDate() + 1)
        header.push(o)
      }

      return header
    },

    listaFinal() {
      let lista = []
      let fInicio = new Date(this.fechaInicio)
      let fFin = new Date(this.fechaFin)

      Object.values(this.empleadosImputaciones).forEach(function(emp) {
        if (emp.length !== 0) {
          emp.forEach(function(imp) {
            let ob = {
              idProyecto: imp.idProyecto,
              empleado:
                imp.empleados.idCiaEmpleado +
                "-" +
                imp.empleados.nombre +
                " " +
                imp.empleados.primerApellido +
                " " +
                imp.empleados.segundoApellido,
              unidadEjecucion: imp.unidadEjecucion,
              actividad: imp.empleados.actividad,
            }

            let fechaPuntero = new Date(fInicio)
            while (fFin.getTime() > fechaPuntero.getTime()) {
              ob[
                fechaPuntero.getFullYear() +
                  "-" +
                  (fechaPuntero.getMonth() + 1) +
                  "-" +
                  fechaPuntero.getDate()
              ] = {
                value: 0,
                color: "Ninguno",
              }
              fechaPuntero.setDate(fechaPuntero.getDate() + 1)
            }

            imp.empleados.fechaImputacion.forEach(function(fecha) {
              let fechaPuntero2 = new Date(fecha.substring(0, 10))
              if (fechaPuntero2 >= fInicio && fechaPuntero2 <= fFin)
                ob[
                  fechaPuntero2.getFullYear() +
                    "-" +
                    (fechaPuntero2.getMonth() + 1) +
                    "-" +
                    fechaPuntero2.getDate()
                ] = {
                  value:
                    imp.empleados.horasImputadas[
                      imp.empleados.fechaImputacion.indexOf(fecha)
                    ],
                  color: "Ninguno",
                }
            })

            lista.push(ob)
          })
        }
      })

      return lista
    },
  },
  created() {
    this.getUnidadesEjecucion()
  },
}
</script>
<style>
  .fluid-table table thead tr th:nth-of-type(1) {
    background-color: white;
    position: sticky;
    left: 0;
  }
  .fluid-table table thead tr th:nth-of-type(2) {
    background-color: white;
    position: sticky;
    left: 150px;
  }
  .fluid-table table thead tr th:nth-of-type(3) {
    background-color: white;
    position: sticky;
    left: 370px;
  }
  .fluid-table table thead tr th:nth-of-type(4) {
    background-color: white;
    position: sticky;
    left: 590px;
  }
  .fluid-table table thead tr th:nth-of-type(5) {
    background-color: white;
    position: sticky;
    left: 810px;
  }
  td.headcol:nth-of-type(1) {
    background-color: white;
    position: sticky;
    left: 0;
  }
  td.headcol:nth-of-type(2) {
    background-color: white;
    position: sticky;
    left: 150px;
  }
  td.headcol:nth-of-type(3) {
    background-color: white;
    position: sticky;
    left: 370px;
  }
  td.headcol:nth-of-type(4) {
    background-color: white;
    position: sticky;
    left: 590px;
  }
  td.headcol:nth-of-type(5) {
    background-color: white;
    position: sticky;
    left: 810px;
  }
</style>