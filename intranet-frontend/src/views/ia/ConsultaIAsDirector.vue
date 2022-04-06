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
        <v-card-title>
          <v-row>
            <!-- Fecha inicio -->
            <v-col
                cols="12" sm ="6" md="4">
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
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalInit = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="$refs.menuFechaInicio.save(fechaInicio)">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Fecha fin -->
            <v-col
                cols="12" sm ="6" md="4">
              <v-menu
                v-model="modalFin"
                :close-on-content-click="false"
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
                  <v-spacer></v-spacer>
                  <v-btn text color="primary" @click="modalFin = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn text color="primary" @click="[$refs.menuFechaFin.save(fechaFin)]">{{ $t('bSave') }}</v-btn>
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Campo de texto para buscar empleados -->
            <v-col
                cols="12"
                sm="6"
                md="4">
              <v-text-field
                  outlined
                  class="text-field-class"
                :value="empleadosIdsYNombres.join(', ')"
                :label="$t('tSelectEmployee')"
                :disabled="empDisabled"
                type="text"
                clearable
                readonly
                append-icon="mdi-magnify"
                @click="openDialogEmpleados()"
                @click:clear="
                  selectedEmpleados = [];
                  selectedEmpleadosIds = [];
                  empleadosIdsYNombres = [];
                  manDisabled = false;
                  rTDisabled = false;
                  uEDisabled = false;
                "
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
            <!-- Campo de texto para buscar manager -->
            <v-col
                cols="12"
                sm="6"
                md="4">
              <v-text-field
                  outlined
                  class="text-field-class"
                :value="managersIdsYNombres.join(', ')"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('tSelectManagers')"
                :disabled="manDisabled"
                @click="openDialogManager()"
                @click:clear="
                  managerSelected = [];
                  managerSelectedIds = [];
                  managersIdsYNombres = [];
                  empDisabled = false;
                  rTDisabled = false;
                  uEDisabled = false;
                "
              >
              </v-text-field>
              <empleado-selector
                :dialogEmpleadoSelector.sync="dialogManagerSelector"
                :empleadoSelected.sync="managerSelected"
                :empleadosList.sync="managerList"
                :page-title="this.$t('tSelectManagers')"
                :singleSelection="false"
                @cancel="dialogManagerSelector = false"
                @save="saveManagerSelector"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar responsable técnico -->
            <v-col
                cols="12"
                sm="6"
                md="4">
              <v-text-field
                  outlined
                  class="text-field-class"
                :value="rTsIdsYNombres.join(', ')"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('tSelectRT')"
                :disabled="rTDisabled"
                @click="dialogRTSelector = true"
                @click:clear="
                  rTSelected = [];
                  rTSelectedIds = [];
                  rTsIdsYNombres = [];
                  empDisabled = false;
                  manDisabled = false;
                  uEDisabled = false;
                "
              >
              </v-text-field>
              <empleado-selector
                :dialogEmpleadoSelector.sync="dialogRTSelector"
                :empleadoSelected.sync="rTSelected"
                :empleadosList.sync="rTList"
                :page-title="this.$t('tSelectRT')"
                :singleSelection="false"
                @cancel="dialogRTSelector = false"
                @save="saveResponsableTecnicosSelector"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar unidad de ejecución -->
            <v-col
                cols="6"
                md="2">
              <v-text-field
                  outlined
                  class="text-field-class"
                :value="unidadesEjecucionSelectedIds"
                :label="$t('tSelectExecutionUnit')"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :disabled="uEDisabled"
                @click="openDialogUnidadesEjecucion"
                @click:clear="
                  unidadesEjecucionSelectedIds = [];
                  unidadesEjecucionSelected = [];
                  empDisabled = false;
                  manDisabled = false;
                  rTDisabled = false;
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
                class="ma-3"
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
        </v-card-title>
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
      <v-card-subtitle>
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
          id="table"
          v-if="employeesSelected"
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
                <div v-if="header.value === 'idCiaEmpleado'">
                  {{ item.empleados.idCiaEmpleado }}
                </div>
                <div v-else-if="header.value === 'empleados'">
                  {{ item.empleados.nombre+' '+item.empleados.primerApellido+' '+item.empleados.segundoApellido }}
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
                <b>{{ $t("lTotalTime") }}</b>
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
            
          </template>
        </v-data-table>
      </v-card-text>
    </v-card>
  </div>
</template>

<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector";
import LoadSpinner from "@/components/LoadSpinner";
import validations from "@/mixins/validations";
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
} from "@/mixins/gestionAvisos";
import { unidadesEjecucionService } from "@/services/mantenimiento/unidadEjecucion.service";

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
      fechaInicio: "",
      fechaFin: "",

      total: {},

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedEmpleadosIds: [],
      empleadosIdsYNombres: [],
      empDisabled: false,

      // Variables para el selector de Manager
      dialogManagerSelector: false,
      managerSelected: [],
      managerSelectedIds: [],
      managersIdsYNombres: [],
      managerList: [],
      manDisabled: false,

      // Variables para el selector de Responsable Técnico
      dialogRTSelector: false,
      rTSelected: [],
      rTSelectedIds: [],
      rTsIdsYNombres: [],
      rTList: [],
      rTDisabled: false,

      // Variables para el selector de Unidad de Ejecución
      dialogEUSelector: false,
      unidadesEjecucionSelected: [],
      unidadesEjecucionSelectedIds: [],
      unidadesEjecucionList: [],
      uEDisabled: false,

      estadoImputaciones: [
        "white",
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],

      // Array de imputaciones
      empleadosImputaciones: [],

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,

      // String para filtro de búsqueda
      search: "",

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
    };
  },
  methods: {
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados) {
      this.selectedEmpleadosIds = [];
      this.empleadosIdsYNombres = [];
      this.selectedEmpleados = empleados;
      for (let emp of empleados) {
        this.selectedEmpleadosIds.push(emp.idCiaEmpleado);
        this.empleadosIdsYNombres.push(emp.nombre + " " + emp.primerApellido);
      }
      this.dialogEmpleadoSelector = false;
      this.manDisabled = empleados.length !== 0;
      this.rTDisabled = empleados.length !== 0;
      this.uEDisabled = empleados.length !== 0;
    },

    openDialogEmpleados() {
      this.dialogEmpleadoSelector = true;
    },

    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param managers los empleados seleccionados
     */
    saveManagerSelector(managers) {
      this.managerSelectedIds = [];
      this.managersIdsYNombres = [];
      this.managerSelected = managers;
      for (let mng of managers) {
        this.managerSelectedIds.push(mng.idCiaEmpleado);
        this.managersIdsYNombres.push(mng.nombre + " " + mng.primerApellido);
      }
      this.dialogManagerSelector = false;
      this.empDisabled = managers.length !== 0;
      this.rTDisabled = managers.length !== 0;
      this.uEDisabled = managers.length !== 0;
    },

    openDialogManager() {
      this.dialogManagerSelector = true;
    },

    getManagers() {
      this.managerList = [];
      empleadosService
        .getAllManagers(true)
        .then((response) => {
          this.managerList = response.data;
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
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param responsablesTecnicos los RTs seleccionados
     */
    saveResponsableTecnicosSelector(responsablesTecnicos) {
      this.rTSelectedIds = [];
      this.rTsIdsYNombres = [];
      this.rTSelected = responsablesTecnicos;
      for (let rt of responsablesTecnicos) {
        this.rTSelectedIds.push(rt.idCiaEmpleado);
        this.rTsIdsYNombres.push(rt.nombre + " " + rt.primerApellido);
      }
      this.dialogRTSelector = false;
      this.empDisabled = responsablesTecnicos.length !== 0;
      this.manDisabled = responsablesTecnicos.length !== 0;
      this.uEDisabled = responsablesTecnicos.length !== 0;
    },

    openDialogResponsablesTecnicos() {
      this.dialogRTSelector = true;
    },

    getResponsablesTecnicos() {
      let idRolResponsableTecnico = 5;
      empleadosService
        .getEmployeesByIdRol(idRolResponsableTecnico)
        .then((response) => {
          this.rTList = response.data;
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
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
      this.empDisabled = unidadesEjecucion.length !== 0;
      this.manDisabled = unidadesEjecucion.length !== 0;
      this.rTDisabled = unidadesEjecucion.length !== 0;
    },

    openDialogUnidadesEjecucion() {
      this.dialogEUSelector = true;
    },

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
        this.dialogLoadSpinner = true
        this.message = this.$t('lSearching')
        imputacionesActividadService.getActivityAllocationRequestQueryAdmin(
                    this.selectedEmpleadosIds.toString(),
                    this.fechaInicio,
                    this.fechaFin,
                    this.managerSelectedIds.toString(),
                    this.rTSelectedIds.toString(),
                    this.unidadesEjecucionSelectedIds.toString()

          )
          .then((response) => {
            this.empleadosImputaciones = response.data
            if(this.empleadosImputaciones.length != 0)  this.dialogLoadSpinner = false

            if (Object.values(this.empleadosImputaciones).length === 0) {
              gestionarAvisos("warning", this.$t("tInfoAlert"),this.$t("lNoIAs"))
              this.dialogLoadSpinner = false
            } else {
              this.employeesSelected = true
              this.horasTotales()
              this.dialogLoadSpinner = false
            }

          })
          .catch(error => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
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
      console.log(pro);
      console.log(this.total);
    },

    confirmExport() {
      if (this.selectedEmpleadosIds.length === 0) {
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
          .exportIAsConsultaAdmin(
            this.selectedEmpleadosIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.managerSelectedIds.toString(),
            this.managersIdsYNombres.toString(),
            this.rTSelectedIds.toString(),
            this.rTsIdsYNombres.toString(),
            this.unidadesEjecucionSelectedIds.toString()
          )
          .then((response) => {
            this.dialogLoadSpinner = false;
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute(
              "download",
              "IAsConsultaDirector" +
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
    this.getManagers();
    this.getUnidadesEjecucion();
    this.getResponsablesTecnicos();
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },

    headersFinal() {
      let header = [];
      let p = {
        text: this.$t('lCode'),
        value: "idCiaEmpleado",
        width: "100",
        align: "left",
        sortable: false
      };
      header.push(p);
      let q = {
        text: this.$t('lEmployee'),
        value: "empleados",
        width: "220",
        align: "center",
        sortable: false
      };
      header.push(q);
      let r = {
        text: this.$t('lEU'),
        value: "unidadEjecucion",
        width: "220",
        align: "center",
        sortable: false
      };
      header.push(r);
      let a = {
        text: this.$t('lActivity'),
        value: "actividad",
        width: "220",
        align: "center",
        sortable: false
      };
      header.push(a);
      let s = {
        text: this.$t('hTotal'),
        value: "total",
        width: "80",
        align: "center",
        sortable: false
      };
      header.push(s);
      let inicio = new Date(this.fechaInicio);
      let fin = new Date(this.fechaFin);
      while (fin.getTime() >= inicio.getTime()) {
        let currentMonth =
          inicio.getMonth() < 9
            ? "0" + (inicio.getMonth() + 1)
            : inicio.getMonth() + 1;
        let currenDate =
          inicio.getDate() < 10 ? "0" + inicio.getDate() : inicio.getDate();
        let o = {
          text: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
          sortable: false
        };
        inicio.setDate(inicio.getDate() + 1);
        header.push(o);
      }

      return header;
    },
  },
};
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
