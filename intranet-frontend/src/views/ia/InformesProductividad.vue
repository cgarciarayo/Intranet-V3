<template>
  <div>
    <div class="mt-5 ml-5" v-if="this.pageTitle">
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <v-card class="ma-5" elevation="4" tile>
      <v-form ref="form">
        <div class="mx-4 pt-4">
          <v-row>
            <v-col cols="12" sm="6" md="4">
              <v-menu
                class="px-4 ma-4"
                v-model="modalInit"
                :close-on-content-click="false"
                :nude-right="40"
                transition="scale-transition"
                offset-y
                min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    class="text-field-class"
                    outlined
                    v-model="fechaInicio"
                    append-icon="mdi-calendar-month"
                    :rules="[rules.required]"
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
                  type="month"
                  @change="toggleActiveFilters"
                >
                </v-date-picker>
              </v-menu>
            </v-col>
            <v-col cols="12" sm="6" md="4">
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
                    class="text-field-class"
                    outlined
                    v-model="fechaFin"
                    :rules="[rules.required]"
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
                  type="month"
                  @change="toggleActiveFilters"
                >
                </v-date-picker>
              </v-menu>
            </v-col>
            <v-col cols="12" sm="6" md="4">
              <v-checkbox
                v-model="withActivity"
                :label="$t('lWithActivity')"
                :disabled="!activeFilters"
                class="ma-0"
              >
              </v-checkbox>
            </v-col>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
          </v-row>
          <v-row>
            <v-col>
              <v-text-field
                outlined
                class="text-field-class"
                :label="$t('lEmployees')"
                :value="employeesNombresSelected.join(', ')"
                :disabled="!activeFilters"
                append-icon="mdi-magnify"
                clearable
                @click:append="assignIdsFromTextField(1)"
                @click:clear="employeesSelected = []; employeesNombresSelected = []; employeesIdsCiaSelected = []"
              >
              </v-text-field>
            </v-col>
            <v-col>
              <v-text-field
                outlined
                class="text-field-class"
                :label="$t('lProjects')"
                v-model="projectsIdsSelected"
                append-icon="mdi-magnify"
                :disabled="!activeFilters"
                @click:append="assignIdsFromTextField(2)"
                clearable
                @click:clear="projectsIdsSelected = []"
              >
              </v-text-field>
            </v-col>
            <v-col>
              <v-text-field
                outlined
                class="text-field-class"
                :label="$t('lEU')"
                v-model="executionUnitsIdsSelected"
                append-icon="mdi-magnify"
                @click:append="assignIdsFromTextField(3)"
                :disabled="!activeFilters"
                clearable
                @click:clear="executionUnitsIdsSelected = []"
              ></v-text-field>
            </v-col>
            <v-col>
              <v-text-field
                outlined
                class="text-field-class"
                :label="$t('lActivity')"
                v-model="activitiesIdsSelected"
                append-icon="mdi-magnify"
                @click:append="assignIdsFromTextField(4)"
                :disabled="!withActivity"
                clearable
                @click:clear="activitiesIdsSelected = []"
              >
              </v-text-field>
            </v-col>
          </v-row>
        </div>
      </v-form>

      <v-dialog
        v-model="employeesFilterDialog"
        persistent
        max-width="75%"
        hide-overlay
      >
        <div>
          <v-card>
            <div class="mt-5 pl-5" v-if="this.pageTitle">
              <h2>{{ $t("tSelectEmployee") }}</h2>
            </div>
            <!-- Card con el filtro de búsqueda y el botón de alta -->
            <v-card-title>
              <v-text-field
                outlined
                class="text-field-class mr-6"
                v-model="employeesSearch"
                append-icon="mdi-magnify"
                :label="$t('lFilter')"
                single-line
                hide-details
              ></v-text-field>
              <v-spacer></v-spacer>
              <v-spacer></v-spacer>
            </v-card-title>
            <!-- Tabla -->
            <v-data-table
              v-model="employeesSelected"
              :headers="employeesHeaders"
              :items="employees"
              item-key="idCiaEmpleado"
              :search="employeesSearch"
              show-select
              sort-by="idCiaEmpleado"
              :footer-props="footerProps"
            >
              <!-- footer de la tabla-->
              <template v-slot:[`footer.page-text`]="props">
                {{ props.pageStart }}-{{ props.pageStop }}
                {{ $t("lFooterOf") }} {{ props.itemsLength }}
              </template>
            </v-data-table>
            <v-card-actions>
              <v-spacer></v-spacer>
              <v-btn color="secondary" @click="employeesFilterDialog = false">
                {{ $t("bCancel") }}
              </v-btn>
              <v-btn color="primary" @click="assignIdsFromFilter(1)">
                {{ $t("bSave") }}
              </v-btn>
              <v-spacer></v-spacer>
            </v-card-actions>
          </v-card>
        </div>
      </v-dialog>

      <proyectoSelector
        :dialogProyectoSelector.sync="projectsFilterDialog"
        :proyectoSelected.sync="projectsSelected"
        :singleSelection="false"
        @cancel="projectsFilterDialog = false"
        @save="saveProyectoSelector"
        class="elevation-2"
      />

      <v-dialog v-model="executionUnitsFilterDialog" persistent max-width="75%">
        <v-card tile>
          <v-card-title>
            <h2>{{ $t("tAssignEU") }}</h2>
          </v-card-title>
          <v-card-text>
            <v-container>
              <v-row justify="space-between">
                <v-col cols="12" md="6">
                  <v-text-field
                    v-model="executionUnitsSearch"
                    outlined
                    class="text-field-class mr-6"
                    append-icon="mdi-magnify"
                    :label="$t('lFilterEUCode')"
                    single-line
                    hide-details
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row justify="space-between">
                <v-col cols="12" md="12">
                  <v-data-table
                    v-model="executionUnitsSelected"
                    fixed-header
                    disable-pagination
                    :headers="executionUnitsHeaders"
                    height="35vh"
                    :hide-default-footer="true"
                    :items="executionUnits"
                    item-key="idUnidadEjecucion"
                    :search="executionUnitsSearch"
                    :loading="this.executionUnits.length === 0"
                    :loading-text="$t('lLoading')"
                    show-select
                    :single-select="false"
                    sort-by="idUnidadEjecucion"
                  ></v-data-table>
                </v-col>
              </v-row>
            </v-container>
          </v-card-text>

          <v-card-actions>
            <v-spacer></v-spacer>
            <v-btn
              color="secondary"
              @click="executionUnitsFilterDialog = false"
              >{{ $t("bCancel") }}</v-btn
            >
            <v-btn color="primary" @click="assignIdsFromFilter(3)">
              {{ $t("tAssign") }}</v-btn
            >
            <v-spacer></v-spacer>
          </v-card-actions>
        </v-card>
      </v-dialog>

      <v-dialog v-model="activitiesFilterDialog" persistent max-width="75%">
        <v-card tile>
          <v-card-title>
            <h2>{{ $t("tSelectActivity") }}</h2>
          </v-card-title>
          <v-card-text>
            <v-container>
              <v-row justify="space-between">
                <v-col cols="12" md="6">
                  <v-text-field
                    v-model="activitiesSearch"
                    outlined
                    class="text-field-class mr-6"
                    append-icon="mdi-magnify"
                    :label="$t('lFilterEUCode')"
                    single-line
                    hide-details
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row justify="space-between">
                <v-col cols="12" md="12">
                  <v-data-table
                    v-model="activitiesSelected"
                    fixed-header
                    disable-pagination
                    :headers="activitiesHeaders"
                    height="35vh"
                    :hide-default-footer="true"
                    :items="activities"
                    item-key="idTipoActividad"
                    :search="activitiesSearch"
                    :loading="this.activities.length === 0"
                    :loading-text="$t('lLoading')"
                    show-select
                    :single-select="false"
                    sort-by="idTipoActividad"
                  ></v-data-table>
                </v-col>
              </v-row>
            </v-container>
          </v-card-text>

          <v-card-actions>
            <v-spacer></v-spacer>
            <v-btn color="secondary" @click="activitiesFilterDialog = false">{{
              $t("bCancel")
            }}</v-btn>
            <v-btn color="primary" @click="assignIdsFromFilter(4)">{{
              $t("tAssign")
            }}</v-btn>
            <v-spacer></v-spacer>
          </v-card-actions>
        </v-card>
      </v-dialog>

      <v-card-actions>
        <v-row class="text-right">
          <v-col>
            <v-btn
              color="primary"
              min-width="122.73"
              type="reset"
              class="px-3 ma-3"
              right
              @click="resetForm()"
            >
              {{ $t("bReset") }}
            </v-btn>
            <v-btn
              color="primary"
              class="px-3 ma-3"
              right
              @click="getProductivityReport()"
            >
              {{ $t("bConsult") }}
            </v-btn>
            <v-btn
              color="primary"
              right
              class="px-3 ma-3"
              :min-width="122.73"
              @click="confirmExport()"
            >
              {{ $t("bExport") }}
            </v-btn>
          </v-col>
        </v-row>
      </v-card-actions>

      <v-divider style="margin-left: 5%; margin-right: 5%"></v-divider>
      <div class="pa-5" v-if="this.productivityReports.length > 0">
        <v-card
          v-for="(report, nReport) in productivityReports"
          :key="report.empleado.idCiaEmpleado"
          class="ma-5"
        >
          <v-card-title class="pb-1">
            {{ report.empleado.idCiaEmpleado }} - {{ report.empleado.nombre }}
            {{ getSurnames(report.empleado) }}
          </v-card-title>
          <v-divider style="margin-left: 1%; margin-right: 70%"></v-divider>
          <v-card-subtitle>
            <v-row class="text-right" style="width: 100%">
              <v-col cols="auto" class="ml-4 text-right">
                <span class="font-weight-bold">P</span> - {{ $t("lPending") }}
              </v-col>
              <v-col cols="auto" class="ml-4">
                <span class="green--text font-weight-bold">V</span> -
                {{ $t("lValidated") }}
              </v-col>
              <v-col cols="auto" class="ml-4">
                <span class="blue--text font-weight-bold">C</span> -
                {{ $t("lCompletada") }}
              </v-col>
              <v-col cols="auto" class="ml-4">
                <span class="red--text font-weight-bold">R</span> - {{
                $t('lRejected')}}
              </v-col>
              <v-col cols="auto" class="ml-4">
                <span class="blue--text font-weight-bold">M</span> - {{
                $t('lModificada')}}
              </v-col>
            </v-row>
          </v-card-subtitle>
          <v-card-text>
            <v-container
              class="noMargin"
              :id="nReport.toString()"
              :ref="nReport.toString()"
            >
              <v-simple-table>
                <thead>
                  <tr>
                    <th rowspan="2">{{ $t("lEU") }}</th>
                    <th rowspan="2">{{ $t("lDadProyect") }}</th>
                    <th rowspan="2">{{ $t("hProjectCode") }}</th>
                    <th rowspan="2">{{ $t("lProject") }}</th>
                    <th rowspan="2">{{ $t("lTypeProject") }}</th>
                    <th rowspan="2">{{ $t("lClient") }}</th>
                    <th rowspan="2" v-show="withActivity">
                      {{ $t("lActivity") }}
                    </th>
                    <th
                      class="text-center"
                      :colspan="mes.imputaciones.length"
                      v-for="mes in report.imputacionesSemanales[0]
                        .imputacionesMes"
                      :key="mes.month + mes.year"
                    >
                      {{ mes.month }} {{ mes.year }}
                    </th>
                    <th
                      v-for="mes in report.imputacionesSemanales[0]
                        .imputacionesMes"
                      :key="mes + Math.random()"
                    ></th>
                  </tr>
                  <tr>
                    <template v-for="(estadosMes, keyMes) in report.estados">
                      <th
                        :class="getEstadoClass(imputacion)"
                        v-for="(imputacion, indexHE) in estadosMes.estados"
                        :key="
                          report.empleado.idCiaEmpleado +
                            estadosMes.month +
                            indexHE
                        "
                      >
                        <span style="color: rgba(0,0,0,.6)"
                          >{{ indexHE + 1 }}ª</span
                        >
                        <br />
                        {{ imputacion.charAt(0) }}
                      </th>
                      <th :key="keyMes + estadosMes.month">
                        {{ $t("hTotal") }}
                      </th>
                    </template>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="(imputacion, index) in report.imputacionesSemanales"
                    :key="index + imputacion.idProyecto + imputacion.actividad"
                  >
                    <td>{{ imputacion.unidadEjecucion }}</td>
                    <td>{{ imputacion.idProyectoPadre }}</td>
                    <td>{{ imputacion.idProyecto }}</td>
                    <td>{{ imputacion.proyecto }}</td>
                    <td>{{ imputacion.tipoProyecto }}</td>
                    <td>{{ imputacion.cliente }}</td>
                    <td v-show="withActivity">{{ imputacion.actividad }}</td>
                    <template
                      v-for="(imputacionMes,
                      indexMes) in imputacion.imputacionesMes"
                    >
                      <td
                        class="text-center"
                        v-for="(totalHoras,
                        indexH) in imputacionMes.imputaciones"
                        :key="indexH + Math.random() + totalHoras.totalHoras"
                      >
                        {{ totalHoras.totalHoras }}
                      </td>
                      <td class="columnaTotal" :key="'total-' + indexMes">
                        <v-chip color="primary">{{
                          sumaFilaMes(imputacionMes.imputaciones)
                        }}</v-chip>
                      </td>
                    </template>
                  </tr>
                  <tr>
                    <td class="text-right" :colspan="colspanTotal">
                      {{ $t("hTotal") }}
                    </td>
                    <template v-for="(estadosMes, keyMes) in report.estados">
                      <td
                        v-for="(imputacion, indexHE) in estadosMes.estados"
                        :key="
                          report.empleado.idCiaEmpleado +
                            estadosMes.month +
                            indexHE
                        "
                      >
                        <v-chip color="primary">
                          {{
                            totalColumna[nReport][
                              keyMes * estadosMes.estados.length +
                                indexHE +
                                keyMes
                            ]
                          }}
                        </v-chip>
                      </td>
                      <td
                        class="columnaTotal"
                        :key="
                          'total-' +
                            report.empleado.idCiaEmpleado +
                            estadosMes.month
                        "
                      >
                        <v-chip color="error">
                          {{
                            totalColumna[nReport][
                              (keyMes + 1) * estadosMes.estados.length + keyMes
                            ]
                          }}
                        </v-chip>
                      </td>
                    </template>
                  </tr>
                </tbody>
              </v-simple-table>
            </v-container>
          </v-card-text>
        </v-card>
      </div>
    </v-card>
  </div>
</template>

<script>
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { unidadesEjecucionService } from "@/services/mantenimiento/unidadEjecucion.service";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import validations from "@/mixins/validations";
import proyectoSelector from "@/components/ProyectoSelector";
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
} from "@/mixins/gestionAvisos";

export default {
  components: {
    proyectoSelector,
  },
  name: "informeProductividad",

  data() {
    return {
      activities: [],
      activitiesSearch: "",
      activitiesSelected: [],
      activitiesIdsSelected: [],
      activitiesFilterDialog: false,
      activeFilters: false,
      employees: [],
      employeesSearch: "",
      employeesSelected: [],
      employeesNombresSelected: [],
      employeesIdsCiaSelected: [],
      employeesFilterDialog: false,
      executionUnits: [],
      executionUnitsFilterDialog: false,
      executionUnitsSearch: "",
      executionUnitsSelected: [],
      executionUnitsIdsSelected: [],
      modalInit: false,
      modalFin: false,
      projects: [],
      projectsSelected: [],
      projectsIdsSelected: [],
      projectsFilterDialog: false,
      productivityReports: [],
      fechaInicio: "",
      fechaInicioAux: "",
      fechaFin: "",
      fechaFinAux: "",
      maxEndDate: "",
      rules: validations,
      withActivity: false,
      colspanTotal: 6,
      totalColumna: [
        [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
        [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
        [0, 0, 0, 0, 0, 0, 0, 0],
        [0, 0, 0, 0, 0, 0, 0],
        [0, 0, 0, 0, 0, 0, 0, 0],
        [],
        [],
        [],
        [],
        [],
        [],
      ],
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: -1 },
        ],
      },
      activitiesHeaders: [
        {
          text: this.$t("lCode"),
          value: "idTipoActividad",
          align: "start",
          sortable: true,
          filterable: true,
          width: "20%",
        },
        {
          text: this.$t("lName"),
          value: "nombre",
          align: "start",
          sortable: true,
          filterable: true,
          width: "80%",
        },
      ],
      employeesHeaders: [
        {
          text: this.$t("lCode"),
          value: "idCiaEmpleado",
          align: "start",
          sortable: true,
          filterable: true,
          width: "auto",
        },
        {
          text: this.$t("lName"),
          value: "nombre",
          align: "start",
          sortable: true,
          filterable: true,
          width: "auto",
        },
        {
          text: this.$t("lSurname"),
          value: "primerApellido",
          align: "start",
          sortable: true,
          filterable: true,
          width: "auto",
        },
        {
          text: this.$t("lSecondSurname"),
          value: "segundoApellido",
          align: "start",
          sortable: true,
          filterable: true,
          width: "auto",
        },
        {
          text: this.$t("lEmail"),
          value: "email",
          align: "start",
          sortable: true,
          filterable: true,
          width: "auto",
        },
      ],
      executionUnitsHeaders: [
        {
          text: this.$t("lCode"),
          value: "idUnidadEjecucion",
          align: "start",
          sortable: true,
          filterable: true,
          width: "20%",
        },
        {
          text: this.$t("lName"),
          value: "nombre",
          align: "start",
          sortable: true,
          filterable: true,
          width: "80%",
        },
      ],
      productivityReportsHeaders: [
        { text: this.$t("lCode"), value: "idProyecto", align: "start" },
        { text: this.$t("lProject"), value: "proyecto.nombre", align: "start" },
        { text: this.$t("lCode"), value: "idProyecto", align: "start" },
        { text: this.$t("lCode"), value: "idProyecto", align: "start" },
      ],
    };
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1
        ? this.$t("tNewDocument")
        : this.$t("tEditDocument");
    },
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  methods: {
    getEstadoClass(estado) {
      let color;
      switch (estado) {
        case "Validada":
          color = "green--text";
          break;
        case "Rechazada":
          color = "red--text";
          break;
        case "Completada":
          color = "blue--text";
          break;
        default:
          color = "";
      }
      return "text-center " + color;
    },
    sumaFilaMes(listaHoras) {
      let total = 0;
      listaHoras.forEach((horas) => {
        total += horas.totalHoras;
      });
      return total;
    },
    sumaColumna(tableId, col) {
      if (this.productivityReports.length === 0) {
        return;
      }
      let div = this.$refs[tableId][0];
      let tab = div.getElementsByTagName("TABLE")[0];
      let n = tab.rows.length;
      let i,
        s = null,
        tr,
        td;

      if (col < 0) {
        return null;
      }

      s = 0;
      for (i = 2; i < n - 1; i++) {
        tr = tab.rows[i];
        if (tr.cells.length > col + 7) {
          td = tr.cells[col + 7];
          s += parseFloat(td.innerText);
        }
      }
      return s;
    },
    saveProyectoSelector(item) {
      this.projectsSelected = item;
      this.assignIdsFromFilter(2);
    },
    assignIdsFromFilter(filter) {
      switch (filter) {
        case 1:
          this.employeesFilterDialog = false;
          this.employeesIdsCiaSelected = [];
          this.employeesNombresSelected = [];
          for (let employee of this.employeesSelected) {
            this.employeesIdsCiaSelected.push(employee.idCiaEmpleado);
            this.employeesNombresSelected.push(employee.nombre + " " + employee.primerApellido)
          }
          break;
        case 2:
          this.projectsFilterDialog = false;
          this.projectsIdsSelected = [];
          for (let project of this.projectsSelected) {
            this.projectsIdsSelected.push(project.idProyecto);
          }
          break;
        case 3:
          this.executionUnitsFilterDialog = false;
          this.executionUnitsIdsSelected = [];
          for (let executionUnit of this.executionUnitsSelected) {
            this.executionUnitsIdsSelected.push(
              executionUnit.idUnidadEjecucion
            );
          }
          break;
        case 4:
          this.activitiesFilterDialog = false;
          this.activitiesIdsSelected = [];
          for (let activity of this.activitiesSelected) {
            this.activitiesIdsSelected.push(activity.idTipoActividad);
          }
          break;
        default:
          console.log("invalid filter");
          console.log(filter);
      }
    },
    assignIdsFromTextField(filter) {
      let idsSelected;
      let filtersData;

      switch (filter) {
        case 1:
          idsSelected = this.employeesIdsCiaSelected;
          filtersData = this.employees;
          this.employeesSelected = [];
          this.employeesNombresSelected = [];
          this.employeesFilterDialog = true;
          break;
        case 2:
          idsSelected = this.projectsIdsSelected;
          filtersData = this.projects;
          this.projectsSelected = [];
          this.projectsFilterDialog = true;
          break;
        case 3:
          idsSelected = this.executionUnitsIdsSelected;
          filtersData = this.executionUnits;
          this.executionUnitsSelected = [];
          this.executionUnitsFilterDialog = true;
          break;
        case 4:
          idsSelected = this.activitiesIdsSelected;
          filtersData = this.activities;
          this.activitiesSelected = [];
          this.activitiesFilterDialog = true;
          break;
        default:
          idsSelected = [];
          filtersData = [];
          console.log("invalid filter");
      }

      let arrayIds = [];

      if (typeof idsSelected === "string") {
        arrayIds = idsSelected.split(",").map(Number);
      } else {
        arrayIds = idsSelected;
      }

      for (let id of arrayIds) {
        if (!Number.isNaN(id) && Number.isInteger(id)) {
          let result;
          switch (filter) {
            case 1:
              result = filtersData.find((filterData) => {
                return filterData.idCiaEmpleado === id;
              });
              if (result !== undefined) {
                this.employeesSelected.push(result);
                this.employeesNombresSelected.push(result.nombre + " " + result.primerApellido)
              }
              break;
            case 2:
              result = filtersData.find((filterData) => {
                return filterData.idProyecto === id;
              });
              if (result !== undefined) {
                this.projectsSelected.push(result);
              }
              break;
            case 3:
              result = filtersData.find((filterData) => {
                return filterData.idUnidadEjecucion === id;
              });
              if (result !== undefined) {
                this.executionUnitsSelected.push(result);
              }
              break;
            case 4:
              result = filtersData.find((filterData) => {
                return filterData.idTipoActividad === id;
              });
              if (result !== undefined) {
                this.activitiesSelected.push(result);
              }
              break;
            default:
              console.log("invalid filter");
          }
        }
      }
    },
    employeesFilter(fechaInicio, fechaFin) {
      empleadosService
        .getAllActiveEmployeesOnDateRange(fechaInicio, fechaFin)
        .then((response) => {
          console.log(response);
          this.employees = response.data;
        })
        .catch((error) => {
          console.log(error);
        });
    },
    executionUnitsFilter(fechaInicio, fechaFin) {
      unidadesEjecucionService
        .getAllActiveExecutionUnitsOnDateRange(fechaInicio, fechaFin)
        .then((response) => {
          console.log(response);
          this.executionUnits = response.data;
        })
        .catch((error) => {
          console.log(error);
        });
    },
    activitiesFilter(fechaInicio, fechaFin) {
      tipoActividadService
        .getAllActiveActivityTypesOnDateRange(fechaInicio, fechaFin)
        .then((response) => {
          console.log(response);
          this.activities = response.data;
        })
        .catch((error) => {
          console.log(error);
        });
    },
    confirmExport() {
      if (this.$refs.form.validate()) {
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
      }
    },
    exportConsulta() {
      this.dialogLoadSpinner = true;
      this.message = this.$t("lProcessingExcel");
      this.employeesIdsCiaSelected = this.employeesIdsCiaSelected || [];
      this.projectsIdsSelected = this.projectsIdsSelected || [];
      this.executionUnitsIdsSelected = this.executionUnitsIdsSelected || [];
      this.activitiesIdsSelected = this.activitiesIdsSelected || [];
      let consulta = {
        fechaInicio: this.fechaInicioAux,
        fechaFin: this.fechaFinAux,
        idsCiaEmpleados: this.employeesIdsCiaSelected.toString(),
        idsProyectos: this.projectsIdsSelected.toString(),
        idsUnidadesEjecucion: this.executionUnitsIdsSelected.toString(),
        conActividad: this.withActivity,
        idsTiposActividad: this.activitiesIdsSelected.toString(),
      };
      if (typeof this.selectEstado === "undefined") this.selectEstado = "";
      imputacionesActividadService
        .exportIAsInformeProductividad(consulta)
        .then((response) => {
          this.dialogLoadSpinner = false;
          const url = window.URL.createObjectURL(new Blob([response.data]));
          const link = document.createElement("a");
          link.href = url;
          link.setAttribute(
            "download",
            "IAsInformeProductividad" +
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
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
          this.dialogLoadSpinner = false;
        });
    },
    getProductivityReport() {
      if (this.$refs.form.validate()) {
        this.employeesIdsCiaSelected = this.employeesIdsCiaSelected || [];
        this.projectsIdsSelected = this.projectsIdsSelected || [];
        this.executionUnitsIdsSelected = this.executionUnitsIdsSelected || [];
        this.activitiesIdsSelected = this.activitiesIdsSelected || [];
        let consulta = {
          fechaInicio: this.fechaInicioAux,
          fechaFin: this.fechaFinAux,
          idsCiaEmpleados: this.employeesIdsCiaSelected.toString(),
          idsProyectos: this.projectsIdsSelected.toString(),
          idsUnidadesEjecucion: this.executionUnitsIdsSelected.toString(),
          conActividad: this.withActivity,
          idsTiposActividad: this.activitiesIdsSelected.toString(),
        };

        imputacionesActividadService
          .getProductivityReports(consulta)
          .then((response) => {
            console.log(response);
            this.productivityReports = response.data;
            if (response.data.length === 0) {
              gestionarAvisos("warning", this.$t("tNoDataFound"));
            }
          })
          .catch((error) => {
            gestionarAvisos("warning", this.$t("tNoDataFound"));
            console.log(error);
          });
      }
    },
    toggleActiveFilters() {
      if (this.fechaInicio !== "" && this.fechaFin !== "") {
        console.log(this.fechaInicio);
        let fecha1 = new Date(this.fechaInicio);
        let day1 = 1;
        let month1 = fecha1.getMonth() + 1;
        let year1 = fecha1.getFullYear();

        this.fechaInicioAux = String(year1 + "-" + month1 + "-" + day1);

        let fecha2 = new Date(this.fechaFin);
        let month2 = fecha2.getMonth() + 1;
        let year2 = fecha2.getFullYear();
        let day2 = new Date(
          fecha2.getFullYear(),
          fecha2.getMonth() + 1,
          0
        ).getDate();

        this.fechaFinAux = String(year2 + "-" + month2 + "-" + day2);

        this.employeesFilter(this.fechaInicioAux, this.fechaFinAux);

        this.executionUnitsFilter(this.fechaInicioAux, this.fechaFinAux);

        this.activitiesFilter(this.fechaInicioAux, this.fechaFinAux);

        this.activeFilters = true;
      } else {
        this.activeFilters = false;
      }
    },
    resetForm() {
      this.$refs.form.reset();
      this.fechaInicio = "";
      this.fechaFin = "";
      this.employees = [];
      this.projects = [];
      this.executionUnits = [];
      this.activities = [];
      this.productivityReports = [];
      this.withActivity = false;
      this.activeFilters = false;
      console.log(this.fechaInicio + " - " + this.fechaFin);
    },
    getSurnames(empleado) {
      let apellidos = empleado.primerApellido;
      if (
        empleado.segundoApellido !== null &&
        empleado.segundoApellido !== ""
      ) {
        apellidos = empleado.primerApellido + " " + empleado.segundoApellido;
      }
      return apellidos;
    },
    getMaxEndDate() {
      let now = new Date();
      let month = now.getMonth() + 1;
      let year = now.getFullYear();
      if (month < 10) {
        month = "0" + month;
      }

      this.maxEndDate = year + "-" + month;
      console.log(this.maxEndDate);
    },
  },
  watch: {
    withActivity: function() {
      if (this.withActivity === false) {
        this.activitiesIdsSelected = [];
        this.colspanTotal = 6;
      } else {
        this.colspanTotal = 7;
      }
    },
    productivityReports: function() {
      this.$nextTick(function() {
        if (this.productivityReports.length === 0) {
          return;
        }
        let total = [];
        let totalColumnaAux = [];
        let nSemana = 0;
        this.totalColumna = [
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
        ];
        for (let i = 0; i < this.productivityReports.length; i++) {
          totalColumnaAux = [];
          nSemana = 0;
          for (let j = 0; j < this.productivityReports[i].estados.length; j++) {
            for (
              let k = 0;
              k < this.productivityReports[i].estados[j].estados.length;
              k++
            ) {
              totalColumnaAux.push(this.sumaColumna(i, nSemana));
              nSemana++;
            }
            totalColumnaAux.push(this.sumaColumna(i, nSemana));
            nSemana++;
          }
          total.push(totalColumnaAux);
        }
        this.totalColumna = total;
      });
    },
  },
  mounted() {
    this.getMaxEndDate();
  },
};
</script>

<style scoped>
.columnaTotal {
  text-align: center;
}
.noMargin {
  max-width: 100%;
}
</style>
