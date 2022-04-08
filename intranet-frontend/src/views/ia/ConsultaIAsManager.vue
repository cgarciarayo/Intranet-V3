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
      <v-card class="ma-5 card-consultas" tile elevation="4">
        <v-row>
          <!-- Fecha inicio -->
          <v-col cols="6" md="2">
            <v-menu
              class="px-4 ma-4"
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
          <v-col cols="6" md="2">
            <v-menu
              v-model="modalFin"
              :close-on-content-click="false"
              :nudge-right="40"
              :disabled="!fechaInicio"
              transition="scale-transition"
              offset-y
              min-width="auto"
            >
              <template v-slot:activator="{ on, attrs }">
                <v-text-field
                    outlined
                    class="text-field-class"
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
          <v-col cols="12"
                 sm="6"
                 md="2">
            <v-text-field
                outlined
                class="text-field-class"
              :value="empleadosIdsYNombres.join(', ')"
              :label="$t('tSelectEmployee')"
              :disabled="false"
              type="text"
              clearable
              readonly
              append-icon="mdi-magnify"
              @click="dialogEmpleadoSelector = true"
              @click:clear="
                selectedEmpleados = [];
                selectedIds = [];
                empleadosIdsYNombres = [];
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
          <v-col cols="12"
                 sm="6"
                 md="3">
            <v-text-field
                outlined
                class="text-field-class"
              :value="selectedProjectsIds"
              type="text"
              clearable
              append-icon="mdi-magnify"
              :label="$t('tSelectProject')"
              :disabled="false"
              @click="dialogProyectoSelector = true"
              @click:clear="
                selectedProjects = [];
                selectedProjectsIds = [];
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
          <v-col cols="12"
                 sm="12"
                 md="3"
                 lg="3">
            <v-text-field
                outlined
                class="text-field-class"
              :value="unidadesEjecucionSelectedIds"
              type="text"
              clearable
              append-icon="mdi-magnify"
              :label="$t('tSelectExecutionUnit')"
              @click="dialogEUSelector = true"
              @click:clear="
                unidadesEjecucionSelected = [];
                unidadesEjecucionSelectedIds = [];
              "
            >
            </v-text-field>
            <UnidadesEjecucionSelector
              :dialogUnidadesEjecucionSelector.sync="dialogEUSelector"
              :unidadesSelected.sync="unidadesEjecucionSelected"
              :unidadesEjecucionList.sync="unidadesEjecucionList"
              :singleSelection="false"
              @cancel="dialogEUSelector = false"
              @save="saveUnidadesEjecucionSelector"
            >
            </UnidadesEjecucionSelector>
          </v-col>




        </v-row>
        <v-card-actions>
          <v-spacer></v-spacer>
          <!-- Botones de buscar y exportar -->
          <div>

            <v-btn
                class=" ma-3"
                right
                @click="searchIAs"
                color="primary"
                :disabled="!fechaFin || !fechaInicio"
            >{{ $t("bSearch") }}</v-btn
            >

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
                >{{ $t("bExport") }}</v-btn
                >
              </template>
              <span>{{ $t("ttExcelExport") }}</span>
            </v-tooltip>
          </div>
        </v-card-actions>
      </v-card>
    </v-form>
    <v-card
      class="ma-5 card-consultas"
      tile
      elevation="4"
      v-for="(value, key, index) in this.empleadosImputaciones"
      :key="key"
    >
      <v-card-title>
        {{ key }} - {{ value[0].nombreProyecto }} - Cliente:
        {{ value[0].cliente }}
      </v-card-title>
      <v-card-subtitle v-if="dateSelected">
        <!-- Leyendas de tipos de estado de imputaciones -->
        <v-row>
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
import { unidadesEjecucionService } from "@/services/mantenimiento/unidadEjecucion.service";
import {
  gestionarErrores,
  gestionarAvisos,
  mostrarSolicitudConfirmarOperacion,
} from "@/mixins/gestionAvisos";

export default {
  name: "consultaManager",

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
      empleadosIdsYNombres: [],

      // Variables para el selector de proyecto
      dialogProyectoSelector: false,
      selectedProjects: [],
      selectedProjectsIds: [],
      projectsList: [],

      // Variables para el selector de Unidad de Ejecución
      dialogEUSelector: false,
      unidadesEjecucionSelected: [],
      unidadesEjecucionSelectedIds: [],
      unidadesEjecucionList: [],

      // Array que guarda la información con los empleados y sus imputaciones
      empleadosImputaciones: [],

      // Array con los colores de los estados de imputaciones
      estadoImputaciones: [
        "white",
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      dateSelected: false,

      // Reglas de validación
      rules: {
        val: validations,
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
     * Mét0do que es llamado cuando el selector de unidades de ejecucion devuelve una lista de UEs.
     * Mete la lista en una variable y sus ids en otra
     * @param unidadesEjecucion los empleados seleccionados
     */
    saveUnidadesEjecucionSelector(unidadesEjecucion) {
      this.unidadesEjecucionSelectedIds = [];
      this.unidadesEjecucionSelected = unidadesEjecucion;
      for (let ue of unidadesEjecucion) {
        this.unidadesEjecucionSelectedIds.push(ue.idUnidadEjecucion);
      }
      this.dialogEUSelector = false;
    },
    /**
     * Mét0do que devuelve todas las unidades de ejecución.
     */
    getUnidadesEjecucion() {
      unidadesEjecucionService
        .getAllUnits()
        .then((response) => {
          this.unidadesEjecucionList = response.data;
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

    searchIAs() {
      if (this.$refs.form.validate()) {
        this.loading = true;
        this.message = "Realizando busqueda";
        imputacionesActividadService
          .getActivityAllocationRequestQueryManager(
            this.selectedIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.unidadesEjecucionSelectedIds.toString()
          )
          .then((response) => {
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
          .exportIAsConsultaManager(
            this.selectedIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.unidadesEjecucionSelectedIds.toString()
          )
          .then((response) => {
            this.dialogLoadSpinner = false;
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute(
              "download",
              "IAsConsultaManager" +
                this.fechaInicio +
                "-" +
                this.fechaFin +
                ".xlsx"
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
  },

  created() {
    this.getUnidadesEjecucion();
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    headersFinal() {
      let header = [];
      let p = {
        text: "Cód. Proy.",
        value: "idProyecto",
        width: "100",
        align: "center",
      };
      header.push(p);
      let q = {
        text: "Empleado",
        value: "empleados",
        width: "220",
        align: "center",
      };
      header.push(q);
      let r = {
        text: "Unidad de Ejecución",
        value: "unidadEjecucion",
        width: "220",
        align: "center",
      };
      header.push(r);
      let a = {
        text: "Actividad",
        value: "actividad",
        width: "220",
        align: "center",
      };
      header.push(a);
      let s = {
        text: "Total",
        value: "total",
        width: "80",
        align: "center",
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
        };
        inicio.setDate(inicio.getDate() + 1);
        header.push(o);
      }

      return header;
    },
  },
};
</script>
<style scoped>
.fluid-table table thead tr th:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0;
}
.fluid-table table thead tr th:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 100px;
}
.fluid-table table thead tr th:nth-of-type(3) {
  background-color: white;
  position: sticky;
  left: 320px;
}
.fluid-table table thead tr th:nth-of-type(4) {
  background-color: white;
  position: sticky;
  left: 540px;
}
.fluid-table table thead tr th:nth-of-type(5) {
  background-color: white;
  position: sticky;
  left: 760px;
}
td.headcol:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0;
}
td.headcol:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 100px;
}
td.headcol:nth-of-type(3) {
  background-color: white;
  position: sticky;
  left: 320px;
}
td.headcol:nth-of-type(4) {
  background-color: white;
  position: sticky;
  left: 540px;
}
td.headcol:nth-of-type(5) {
  background-color: white;
  position: sticky;
  left: 760px;
}
tr.totalcol td:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0px;
}
tr.totalcol td:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 760px;
}
</style>
