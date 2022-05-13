<template>
  <div>
    <LoadSpinner
      :dialogLoadSpinner.sync="dialogLoadSpinner"
      :message.sync="message"
      :progressColor.sync="progressColor"
    />
    <div class="mt-5 ml-5" v-if="this.pageTitle">
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <v-form ref="form" lazy-validation>
      <v-card
        class="ma-5 card-consultas"
        tile
        elevation="4"
        color="background2"
      >
        <v-card-title>
          <v-row>
            <!-- Fecha inicio -->
            <v-col cols="6" sm="3" md="3">
              <v-menu
                v-model="modalInit"
                :close-on-content-click="false"
                :nudge-right="40"
                transition="scale-transition"
                offset-y
                min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    outlined
                    class="text-field-class"
                    :value="fechaInicioFormatted"
                    :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month"
                    :label="$t('lStartDate')"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                  @input="modalInit = false"
                  v-model="fechaInicio"
                  :max="fechaFin"
                  width="300"
                  locale="es-ES"
                  :first-day-of-week="1"
                >
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Fecha fin -->
            <v-col cols="6" sm="3" md="3">
              <v-menu
                v-model="modalFin"
                :close-on-content-click="false"
                :nudge-right="40"
                transition="scale-transition"
                offset-y
                min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    outlined
                    class="text-field-class"
                    :value="fechaFinFormatted"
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
                  @input="modalFin = false"
                  v-model="fechaFin"
                  :min="fechaInicio"
                  width="300"
                  locale="es-ES"
                  :first-day-of-week="1"
                >
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Campo de texto para buscar empleados -->
            <v-col cols="12" sm="6" lg="4">
              <v-text-field
                :value="empleadosIdsYNombres.join(', ')"
                outlined
                class="text-field-class"
                :label="$t('lEmployees')"
                :disabled="empDisabled"
                type="text"
                clearable
                readonly
                append-icon="mdi-magnify"
                @click="dialogEmpleadoSelector = true"
                @click:clear="
                  selectedEmpleados = [];
                  selectedIds = [];
                  empleadosIdsYNombres = [];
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
            <v-col cols="12" sm="6" md="3" lg="3">
              <v-text-field
                outlined
                class="text-field-class"
                :value="selectedProjectsIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('lProjects')"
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
            <v-col cols="12" sm="6" md="3" lg="3">
              <v-text-field
                outlined
                class="text-field-class"
                :value="executionUnitSelectedIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('lEU')"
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




        </v-card-title>


        <v-card-actions>
          <v-spacer></v-spacer>
          <!-- Botones de buscar y exportar -->

          <v-btn
              class=" ma-3"
              right
              @click="searchIAs"
              color="primary"
              :disabled="!fechaFin || !fechaInicio"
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
                  :disabled="!fechaFin || !fechaInicio"
              >{{$t('bExport')}}</v-btn>
            </template>
            <span>{{$t('ttExcelExport')}}</span>
          </v-tooltip>
        </v-card-actions>

      </v-card>
    </v-form>

    <v-card
      class="ma-5 card-consultas"
      tile
      elevation="4"
      v-for="(value, key, index) in this.empleadosImputaciones"
      :key="value.index"
    >
      <v-card-title>
        {{ key }} - {{ value[0].nombreProyecto }} - Cliente:
        {{ value[0].cliente }}
      </v-card-title>
      <v-card-subtitle>
        <!-- Leyendas de tipos de estado de imputaciones -->
        <v-row>
          <v-col align="end">
            {{ $t("lDifferentCalculatedHours") }}
            <span
              style="background-color:#C44437; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lModificada") }}
            <span
              style="background-color:#AED6F1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lCompletada") }}
            <span
              style="background-color:#2874A6; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lRejected") }}
            <span
              style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lValidated") }}
            <span
              style="background-color:#7DCEA0;  padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
        </v-row>
      </v-card-subtitle>
      <v-card-text>
        <v-data-table
          v-if="dateSelected"
          :headers="headersFinal"
          :items="value"
          class="fluid-table scrollBarHorizontal"
          :class="{ fluid_table_dark: isDark, fluid_table_light: !isDark }"
        >
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.index">
              <td
                v-for="header in headersFinal"
                class="text-center headcol"
                :key="header.index"
              >
                <div v-if="header.value === 'idCiaEmpleado'">
                  {{ item.empleados.idCiaEmpleado }}
                </div>
                <div v-else-if="header.value === 'empleados'">
                  {{
                    item.empleados.nombre +
                      " " +
                      item.empleados.primerApellido +
                      " " +
                      item.empleados.segundoApellido
                  }}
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
                  :class="
                    estadoImputaciones[
                      item.empleados.horasImputadas[
                        item.empleados.fechaImputacion.indexOf(header.value)
                      ].value
                    ]
                  "
                >
                  {{
                    item.empleados.horasImputadas[
                      item.empleados.fechaImputacion.indexOf(header.value)
                    ].key
                  }}
                </div>
                <div v-else>
                  0
                </div>
              </td>
            </tr>
            <tr class="text-center header totalcol">
              <td colspan="4">
                {{ $t("lTotalTime") }}
              </td>
              <td
                v-for="(header, i) in headersFinal.slice(
                  4,
                  headersFinal.length
                )"
                :key="i"
                class="Diferencia"
              >
                <div v-if="header.value === 'total'">
                  {{ total[index]["total"] }}
                </div>
                <div
                  v-else-if="Object.keys(total[index]).includes(header.value)"
                >
                  {{ total[index][header.value] }}
                </div>
                <div v-else>
                  0
                </div>
              </td>
            </tr>
            <!-- Para horas calculadas-->
          </template>
        </v-data-table>

      </v-card-text>
    </v-card>
  </div>
</template>
<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector";
import proyectoSelector from "@/components/ProyectoSelector";
import LoadSpinner from "@/components/LoadSpinner";
import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { unidadesEjecucionService } from "../../services/mantenimiento/unidadEjecucion.service";
import {
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
  gestionarAvisos,
} from "@/mixins/gestionAvisos";

export default {
  name: "ConsultaRT",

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

      total: {},

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedIds: [],
      empDisabled: false,
      empleadosIdsYNombres: [],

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

      estadoImputaciones: [
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],

      // Array que guarda la información con los empleados y sus imputaciones
      empleadosImputaciones: [],

      // String para filtro de búsqueda
      search: "",

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      dateSelected: false,

      // Reglas de validación
      rules: {
        val: validations,
      },

      // Valores posibles de estado de imputación
      /*       estadosImputaciones:{
              pendiente:{
                id: 1,
                descripcion: "Pendiente",
                estado: ESTADO_PENDIENTE,
                color: '#FFFFFF'
              },
              completada:{
                id: 2,
                descripcion: "Completada",
                estado: ESTADO_COMPLETADA,
                color: '#2874A6'
              },
              validada:{
                id: 3,
                descripcion: "Validada",
                estado: ESTADO_VALIDADA,
                color: '#7DCEA0'
              },
              rechazada:{
                id: 4,
                descripcion: "Rechazada",
                estado: ESTADO_RECHAZADA,
                color: '#F5B7B1'
              },
              modificada:{
                id: 5,
                descripcion: "Modificada",
                estado: ESTADO_MODIFICADA,
                color: '#AED6F1'
              },
              desconocido:{
                id: 6,
                descripcion: "Desconocido",
                estado: ESTADO_DESCONOCIDO,
                color: '#FFFFFF'
              },
            }, */

      // Array de estados
      /*       estadosArray: [
                ESTADO_PENDIENTE, ESTADO_COMPLETADA, ESTADO_VALIDADA, ESTADO_RECHAZADA, ESTADO_MODIFICADA, ESTADO_DESCONOCIDO
            ], */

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
    };
  },
  methods: {
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados) {
      this.selectedIds = [];
      this.empleadosIdsYNombres = [];
      this.selectedEmpleados = empleados;
      for (let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado);
        this.empleadosIdsYNombres.push(emp.nombre + " " + emp.primerApellido);
      }
      this.dialogEmpleadoSelector = false;
    },

    /**
     * Mét0do que es llamado cuando el selector de proyectos devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param proyectos los proyectos seleccionados
     */
    saveProyectoSelector(proyectos) {
      this.selectedProjectsIds = [];
      this.selectedProjects = proyectos;
      for (let pro of proyectos) {
        this.selectedProjectsIds.push(pro.idProyecto);
      }
      this.dialogProyectoSelector = false;
    },

    /**
     * Mét0do que devuelve todas las unidades de ejecución.
     */
    getUnidadesEjecucion() {
      unidadesEjecucionService
        .getAllUnits()
        .then((response) => {
          this.executionUnitList = response.data;
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("lErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
    },

    /**
     * Mét0do que es llamado cuando el selector de unidades de ejecución devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param unidadesEjecucion las unidades de ejecución seleccionadas
     */
    saveUnidadEjecucionSelector(unidadesEjecucion) {
      this.executionUnitSelectedIds = [];
      this.executionUnitSelected = unidadesEjecucion;
      for (let ue of unidadesEjecucion) {
        this.executionUnitSelectedIds.push(ue.idUnidadEjecucion);
      }
      this.dialogUnidadEjecucionSelector = false;
    },

    searchIAs() {
      if (this.$refs.form.validate()) {
        this.loading = true;
        this.message = this.$t("lPerformingSearch");
        imputacionesActividadService
          .getActivityAllocationRequestQueryRT(
            this.selectedIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.executionUnitSelectedIds.toString()
          )
          .then((response) => {
            this.empleadosImputaciones = [];
            this.empleadosImputaciones = response.data;
            if (Object.values(this.empleadosImputaciones).length === 0) {
              gestionarAvisos(
                "warning",
                this.$t("tInfoAlert"),
                this.$t("lNoIAs")
              );
            } else {
              this.dateSelected = true;
              this.horasTotales();
            }
            this.loading = false;
          });
      }
    },

    horasTotales() {
      let pro = {};
      let header = this.headersFinal;
      header = header.slice(5, header.length);
      Object.values(this.empleadosImputaciones).forEach(function(emp, index) {
        if (emp.length !== 0) {
          let suma = [];
          emp.forEach(function(imp) {
            imp.empleados.fechaImputacion.forEach(function(fecha, indexFecha) {
              suma[fecha] = isNaN(suma[fecha])
                ? imp.empleados.horasImputadas[indexFecha].key
                : suma[fecha] + imp.empleados.horasImputadas[indexFecha].key;
            });
            suma["total"] = isNaN(suma["total"])
              ? imp.empleados.horasTotales
              : suma["total"] + imp.empleados.horasTotales;
          });
          pro[index] = suma;
        }
      });
      this.total = pro;
      console.log(pro);
      console.log(this.total);
    },

    confirmExport() {
      if (this.selectedIds.length === 0) {
        mostrarSolicitudConfirmarOperacion(
          "question",
          this.$t("tExportIAs"),
          this.$t("lExportIAs"),
          this.$t("bCancel").toUpperCase(),
          this.$t("bExport").toUpperCase()
        ).then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta();
          }
        });
      } else {
        this.exportConsulta();
      }
    },

    exportConsulta() {
      if (this.$refs.form.validate()) {
        this.dialogLoadSpinner = true;
        this.message = this.$t("lProcessingExcel");
        imputacionesActividadService
          .exportIAsConsultaRT(
            this.selectedIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.executionUnitSelectedIds.toString()
          )
          .then((response) => {
            this.dialogLoadSpinner = false;
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute(
              "download",
              "IAsConsultaRT" + this.fechaInicio + "-" + this.fechaFin + ".xlsx"
            );
            document.body.appendChild(link);
            link.click();
          })
          .catch((error) => {
            gestionarErrores(
              error,
              "error",
              this.$t("tErrorAlert"),
              this.$t(
                "e" + error.response.headers["x-intranetbaseapp-errorkey"]
              )
            );
            this.dialogLoadSpinner = false;
          });
      }
    },
    parseDate (date) {
      if (date==null || date ==='') return null

      return date.split('-').reverse().join('/')
    },

  },

  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    fechaInicioFormatted(){
      return this.parseDate(this.fechaInicio)
    },
    fechaFinFormatted(){
      return this.parseDate(this.fechaFin)
    },


    headersFinal() {
      let header = [];
      let p = {
        text: this.$t("lCode"),
        value: "idCiaEmpleado",
        width: "100",
        align: "center",
        class: this.$vuetify.theme.dark ? "background3" : "white",
        sortable: false,
      };
      header.push(p);
      let q = {
        text: this.$t("lEmployee"),
        value: "empleados",
        width: "220",
        align: "center",
        class: this.$vuetify.theme.dark ? "background3" : "white",
        sortable: false,
      };
      header.push(q);
      let r = {
        text: this.$t("lEU"),
        value: "unidadEjecucion",
        width: "220",
        align: "center",
        class: this.$vuetify.theme.dark ? "background3" : "white",
        sortable: false,
      };
      header.push(r);
      let a = {
        text: this.$t("lActivity"),
        value: "actividad",
        width: "220",
        align: "center",
        class: this.$vuetify.theme.dark ? "background3" : "white",
        sortable: false,
      };
      header.push(a);
      let s = {
        text: "Total",
        value: "total",
        width: "80",
        align: "center",
        class: this.$vuetify.theme.dark ? "background3" : "white",
        sortable: false,
      };
      header.push(s);
      // tengo que recorrer desde fecha inicio hasta fecha fin poniendo 1 y 0
      let inicio = new Date(this.fechaInicio);
      let fin = new Date(this.fechaFin);
      while (fin.getTime() >= inicio.getTime()) {
        let currentMonth = inicio.getMonth() + 1;
        if (currentMonth < 10) {
          currentMonth = "0" + currentMonth;
        }
        let currenDate = inicio.getDate();
        if (currenDate < 10) {
          currenDate = "0" + currenDate;
        }
        let o = {
          text: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
          sortable: false,
        };
        inicio.setDate(inicio.getDate() + 1);
        header.push(o);
      }

      return header;
    },
  },

  created() {
    this.getUnidadesEjecucion();
  },
};
</script>
<style scoped>

.fluid-table table  thead tr th:nth-of-type(1) {
  position: sticky;
  left: 0;
}
.fluid-table table thead tr th:nth-of-type(2) {
  position: sticky;
  left: 100px;
}
.fluid-table table thead tr th:nth-of-type(3) {
  position: sticky;
  left: 320px;
}
.fluid-table table thead tr th:nth-of-type(4) {
  position: sticky;
  left: 540px;
}
.fluid-table table thead tr th:nth-of-type(5) {
  position: sticky;
  left: 760px;
}

.fluid_table_dark td.headcol:nth-of-type(1) {

  background-color: #204051;
  position: sticky;
  left: 0;
}

.fluid_table_dark td.headcol:nth-of-type(2) {

  background-color: #204051;
  position: sticky;
  left: 100px;
}

.fluid_table_dark td.headcol:nth-of-type(3) {

  background-color: #204051;
  position: sticky;
  left: 320px;
}

.fluid_table_dark td.headcol:nth-of-type(4) {
  background-color: #204051;
  position: sticky;
  left: 540px;
}

.fluid_table_dark td.headcol:nth-of-type(5) {
  background-color: #204051;
  position: sticky;
  left: 760px;
}

.fluid_table_dark tr.totalcol td:nth-of-type(1) {
  background-color: #204051;
  position: sticky;
  left: 0px;
}

.fluid_table_dark tr.totalcol td:nth-of-type(2) {
  background-color: #204051;
  position: sticky;
  left: 760px;
}

.fluid_table_light td.headcol:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0;
}
.fluid_table_light td.headcol:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 100px;
}
.fluid_table_light td.headcol:nth-of-type(3) {
  background-color: white;
  position: sticky;
  left: 320px;
}
.fluid_table_light td.headcol:nth-of-type(4) {
  background-color: white;
  position: sticky;
  left: 540px;
}
.fluid_table_light td.headcol:nth-of-type(5) {
  background-color: white;
  position: sticky;
  left: 760px;
}
.fluid_table_light tr.totalcol td:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0px;
}
.fluid_table_light tr.totalcol td:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 760px;
}


</style>
