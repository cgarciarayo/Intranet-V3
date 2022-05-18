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
            <v-col cols="12" sm="6" md="2">
              <v-menu
                class="px-4 ma-4"
                ref="menuFechaInicio"
                v-model="modalInit"
                :close-on-content-click="false"
                :nudge-right="40"
                transition="scale-transition"
                offset-y
                min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    class="text-field-class"
                    outlined

                    :value="setSeparatorToDatePickerDays(fechaInicio)"
                    :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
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
              <v-chip
                v-if="this.mostrarFechaInicio"
                class="text-wrap text-body-2"
              >
                {{ this.formatearFecha(this.getPeriodoByDate(this.fechaInicio)[0]) }} a
                {{ this.formatearFecha(this.getPeriodoByDate(this.fechaInicio)[6]) }}
              </v-chip>
            </v-col>

            <!-- Fecha fin -->
            <v-col cols="12" sm="6" md="2">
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
                    class="text-field-class"
                    outlined
                    :value="setSeparatorToDatePickerDays(fechaFin)"
                    :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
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
              <v-chip v-if="this.mostrarFechaFin" class="text-wrap text-body-2">
                {{ this.formatearFecha(this.getPeriodoByDate(this.fechaFin)[0]) }} a
                {{ this.formatearFecha(this.getPeriodoByDate(this.fechaFin)[6]) }}
              </v-chip>
            </v-col>

            <!-- Campo de texto para buscar empleados -->
            <v-col cols="12" sm="6" md="2">
              <v-text-field
                class="text-field-class"
                outlined
                :value="empleadosIdsYNombres.join(', ')"
                :label="$t('lEmployees')"
                :disabled="empDisabled"
                type="text"
                clearable
                readonly
                append-icon="mdi-magnify"
                @click="dialogEmpleadoSelector = true"
                @click:clear="
                  selectedEmpleados = [];
                  selectedEmpleadosIds = [];
                  empleadosIdsYNombres = [];
                "
              >
              </v-text-field>
              <!-- Dialog de seleccion de empleado-->
              <empleado-selector
                ref="employeesSelector"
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
            <v-col cols="12" sm="6" md="2">
              <v-text-field
                class="text-field-class"
                outlined
                :value="managersIdsYNombres.join(', ')"
                type="text"
                clearable
                readonly
                append-icon="mdi-magnify"
                :label="$t('lManagers')"
                :disabled="manDisabled"
                @click="
                  openDialogManager();
                  rTSelected = [];
                  rTSelectedIds = [];
                  rTsIdsYNombres = [];
                  selectedEmpleados = [];
                  selectedEmpleadosIds = [];
                "
                @click:clear="
                  managerSelected = [];
                  managerSelectedIds = [];
                  managersIdsYNombres = [];
                  rTDisabled = false;
                "
              >
              </v-text-field>
              <empleado-selector
                :dialogEmpleadoSelector.sync="dialogManagerSelector"
                :empleadoSelected.sync="managerSelected"
                :empleadosList.sync="managerList"
                :page-title="this.$t('tSelectManagers')"
                :singleSelection="false"
                @cancel="dialogManagerSelector = false; rTDisabled = false"
                @save="saveManagerSelector"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar responsable técnico -->
            <v-col cols="12" sm="6" md="2">
              <v-text-field
                class="text-field-class"
                outlined
                :value="rTsIdsYNombres.join(', ')"
                :label="$t('lRoleFilter1')"
                :disabled="rTDisabled"
                @click="
                  openDialogResponsablesTecnicos();
                  managerSelected = [];
                  managerSelectedIds = [];
                  managersIdsYNombres = [];
                  selectedEmpleados = [];
                  selectedEmpleadosIds = [];
                "
                @click:clear="
                  rTSelected = [];
                  rTSelectedIds = [];
                  rTsIdsYNombres = [];
                  manDisabled = false;
                "
                type="text"
                clearable
                readonly
                append-icon="mdi-magnify"
              >
              </v-text-field>
              <empleado-selector
                :dialogEmpleadoSelector.sync="dialogRTSelector"
                :empleadoSelected.sync="rTSelected"
                :empleadosList.sync="rTList"
                :page-title="this.$t('tSelectRT')"
                :singleSelection="false"
                @cancel="dialogRTSelector = false; manDisabled = false"
                @save="saveResponsableTecnicosSelector"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo desplegable para seleccionar un estado de imputación -->
            <v-col cols="12" sm="6" md="2">
              <v-select
                class="text-field-class v-selector-class"
                outlined
                :items="estadosImputaciones"
                :disabled="manDisabled"
                v-model="estadoSelected"
                :label="$t('lState')"
              ></v-select>
            </v-col>
          </v-row>
          <v-row>
            <v-col cols="12" class="text-body-2 justify-end">
              <v-row>
                <v-col cols="12" sm="12" md="2" lg="1" class="red--text">
                  {{ $t("lPending") }}:
                </v-col>
                <v-col cols="12" sm="12" md="10" lg="11" class="text-wrap">
                  {{ $t("lPendingCeroDaysIAs") }}
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="12" sm="12" md="2" lg="1" class="red--text">
                  {{ $t("lRejected") }}:
                </v-col>
                <v-col cols="12" sm="12" md="10" lg="11" class="text-wrap">
                  {{ $t("lRejectedIAPL") }}
                </v-col>
              </v-row>
            </v-col>
            <v-col cols="12" class="text-body-2">
              <v-row>
                <v-col cols="12" sm="12" md="2" lg="1" class="blue--text">
                  {{ $t('lCompletada')}}:
                </v-col>
                <v-col cols="12" sm="12" md="10" lg="11" class="text-left">
                  {{ $t('lPendingValidated') }}
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="12" sm="12" md="2" lg="1"  class="blue--text">
                  {{ $t('lModificada')}}:
                </v-col>
                <v-col cols="12" sm="12" md="10" lg="11" class="text-wrap">
                  {{ $t('lModifiedIAPending') }}
                </v-col>
              </v-row>
            </v-col>
            <v-col cols="12" class="text-body-2">
              <v-row>
                <v-col cols="12" sm="12" md="2" lg="1" class="green--text">
                  {{ $t('lValidated') }}:
                </v-col>
                <v-col cols="12" sm="12" md="10" lg="11" class="text-wrap">
                  {{ $t('lValidatedIAbyValidatorManagerPL')}}
                </v-col>
              </v-row>
            </v-col>
          </v-row>

        </v-card-title>
        <v-card-actions>
          <v-spacer></v-spacer>

              <!-- Botones de buscar y exportar-->
              <v-btn
                class="ma-3"
                right
                @click="searchIAs"
                color="primary"
                :disabled="!fechaFin || !fechaInicio"
                >{{ $t("bSearch") }}</v-btn
              >

              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn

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

        </v-card-actions>
      </v-card>
    </v-form>
    <v-card
      class="ma-5 card-consultas"
      tile
      elevation="4"
      v-if="employeesSelected"
    >
      <v-data-table :headers="headersFinal" :items="this.empleadosImputaciones">
        <template
          v-slot:body="{ items }"
          :estadosColor="this.estadosColor"
          :estadosImputaciones="this.estadosImputaciones"
        >
          <tr v-for="item in items" :key="items.indexOf(item)">
            <td
              v-for="header in headersFinal"
              class="text-center"
              :key="headersFinal.indexOf(header)"
            >
              <div v-if="header.value === 'idCiaEmpleado'">
                {{ item.idCiaEmpleado }}
              </div>
              <div v-else-if="header.value === 'empleados'">
                {{ item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido }}
              </div>
              <div
                v-else-if="
                  item.idEstadoImputacion[headersFinal.indexOf(header) - 2] !=
                    null &&
                    item.fechaInicio[headersFinal.indexOf(header) - 2] ===
                      header.value
                "
                :class="
                  estadosColor[
                    item.idEstadoImputacion[headersFinal.indexOf(header) - 2] -
                      1
                  ]
                "
              >
                {{
                  estadosImputaciones[
                    item.idEstadoImputacion[headersFinal.indexOf(header) - 2]
                  ]
                }}
              </div>
              <div v-else>
                -
              </div>
            </td>
          </tr>
        </template>
      </v-data-table>
    </v-card>
  </div>
</template>
<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import LoadSpinner from "@/components/LoadSpinner";
import validations from "@/mixins/validations";
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";

export default {
  mixins:[dateFormatting],
  components: {
    empleadoSelector,
    LoadSpinner,
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedEmpleadosIds: [],
      empleadosIdsYNombres: [],
      empDisabled: true,

      // Variables para el selector de Manager
      dialogManagerSelector: false,
      managerSelected: [],
      managerSelectedIds: [],
      managersIdsYNombres: [],
      managerList: [],
      manDisabled: true,

      // Variables para el selector de Responsable Técnico
      dialogRTSelector: false,
      rTSelected: [],
      rTSelectedIds: [],
      rTsIdsYNombres: [],
      rTList: [],
      rTDisabled: true,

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
      empleadosImputaciones: [
        [
          {
            idCiaEmpleado: 1,
            empleados: {
              nombre: "Mario",
              primerApellido: "González",
              segundoApellido: "Pérez",
            },
          },
        ],
      ],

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

      // Lista de estados de imputaciones
      estadosImputaciones: [
        "Todos",
        "Pendiente",
        "Completada",
        "Validada",
        "Rechazada",
        "Modificada",
      ],

      // Array de colores para los estados
      estadosColor: [
        "red--text",
        "blue--text",
        "green--text",
        "red--text",
        "blue--text",
      ],

      // Estado seleccionado en el selector
      estadoSelected: "Todos",

      // Boolean para mostrar los chips de fechas
      mostrarFechaInicio: false,
      mostrarFechaFin: false,
    };
  },
  methods: {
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
            this.exportIAs();
          }
        });
      }
    },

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
      this.rTDisabled = managers.length !== 0;
      this.getEmployeesManagers(this.managerSelectedIds)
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
      this.manDisabled = responsablesTecnicos.length !== 0
      this.getEmployeesRTs(this.rTSelectedIds)
    },

    openDialogResponsablesTecnicos() {
      this.getResponsablesTecnicos();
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

    openDialogManager() {
      this.getManagers();
      this.dialogManagerSelector = true;
    },
    exportIAs () {
      if (this.$refs.form.validate()) {
        this.loading = true;
        this.message = this.$t("lProcessingExcel");
        let idEmpleados = [];
        let source = 0;
        let nombreEmpleados = [];
        if (this.selectedEmpleados.length > 0) {
          this.selectedEmpleados.forEach((empleado) => {
            idEmpleados.push(empleado.idCiaEmpleado);
            nombreEmpleados.push(empleado.nombre + " " + empleado.primerApellido + " " + empleado.segundoApellido)
            source = 0;
          });
        } else if (this.managerSelected.length > 0) {
          this.managerSelected.forEach((empleado) => {
            idEmpleados.push(empleado.idCiaEmpleado);
            nombreEmpleados.push(empleado.nombre + " " + empleado.primerApellido + " " + empleado.segundoApellido)
            source = 1;
          });
        }
        else if (this.rTSelected.length > 0) {
          this.rTSelected.forEach((empleado) => {
            idEmpleados.push(empleado.idCiaEmpleado);
            nombreEmpleados.push(empleado.nombre + " " + empleado.primerApellido + " " + empleado.segundoApellido)
            source = 2;
          });
        }
        else {
          idEmpleados = []
        }
        imputacionesActividadService
          .exportIAsConsultaEstado(
            idEmpleados.toString(),
            nombreEmpleados.toString(),
            this.getPeriodoByDate(this.fechaInicio)[0],
            this.getPeriodoByDate(this.fechaFin)[6],
            this.estadosImputaciones.indexOf(this.estadoSelected),
            this.estadoSelected,
            source
          )
          .then((response) => {
            this.dialogLoadSpinner = false;
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute(
                "download",
                "IAsConsultaEstado" +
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
      }
    },
    searchIAs() {
      if (this.$refs.form.validate()) {
        this.loading = true;
        this.message = this.$t("lPerformingSearch");
        let idEmpleados = [];
        if (this.selectedEmpleados.length > 0) {
          this.selectedEmpleados.forEach((empleado) => {
            idEmpleados.push(empleado.idCiaEmpleado);
          });
          imputacionesActividadService
            .getEstadosImputacionesEmpleados(
              idEmpleados,
              this.getPeriodoByDate(this.fechaInicio)[0],
              this.getPeriodoByDate(this.fechaFin)[6],
              this.estadosImputaciones.indexOf(this.estadoSelected)
            )
            .then((response) => {
              console.log(response.data);
              this.empleadosImputaciones = response.data;
              if (this.empleadosImputaciones.length === 0) {
                gestionarAvisos(
                  "warning",
                  this.$t("tInfoAlert"),
                  this.$t("lNoIAs")
                );
                this.employeesSelected = false;
              } else {
                this.employeesSelected = true;
              }
              this.loading = false;
            })
            .catch((error) => {
              console.log(error);
            });
        } else if (this.managerSelected.length > 0) {
          this.managerSelected.forEach((empleado) => {
            idEmpleados.push(empleado.idCiaEmpleado);
          });
          imputacionesActividadService
            .getEstadosImputacionesEmpleadosManager(
              idEmpleados,
              this.getPeriodoByDate(this.fechaInicio)[0],
              this.getPeriodoByDate(this.fechaFin)[6],
              this.estadosImputaciones.indexOf(this.estadoSelected)
            )
            .then((response) => {
              this.empleadosImputaciones = response.data;
              if (this.empleadosImputaciones.length === 0) {
                gestionarAvisos(
                  "warning",
                  this.$t("tInfoAlert"),
                  this.$t("lNoIAs")
                );
                this.employeesSelected = false;
              } else {
                this.employeesSelected = true;
              }
              this.loading = false;
            })
            .catch((error) => {
              console.log(error);
            });
        } else if (this.rTSelected.length > 0) {
          this.rTSelected.forEach((empleado) => {
            idEmpleados.push(empleado.idCiaEmpleado);
          });
          imputacionesActividadService
            .getEstadosImputacionesEmpleadosRT(
              idEmpleados,
              this.getPeriodoByDate(this.fechaInicio)[0],
              this.getPeriodoByDate(this.fechaFin)[6],
              this.estadosImputaciones.indexOf(this.estadoSelected)
            )
            .then((response) => {
              this.empleadosImputaciones = response.data;
              if (this.empleadosImputaciones.length === 0) {
                gestionarAvisos(
                  "warning",
                  this.$t("tInfoAlert"),
                  this.$t("lNoIAs")
                );
                this.employeesSelected = false;
              } else {
                this.employeesSelected = true;
              }
              this.loading = false;
            })
            .catch((error) => {
              console.log(error);
            });
        } else {
          imputacionesActividadService
            .getEstadosImputacionesEmpleados(
              [],
              this.getPeriodoByDate(this.fechaInicio)[0],
              this.getPeriodoByDate(this.fechaFin)[6],
              this.estadosImputaciones.indexOf(this.estadoSelected)
            )
            .then((response) => {
              this.empleadosImputaciones = response.data;
              if (this.empleadosImputaciones.length === 0) {
                gestionarAvisos(
                  "warning",
                  this.$t("tInfoAlert"),
                  this.$t("lNoIAs")
                );
                this.employeesSelected = false;
              } else {
                this.employeesSelected = true;
              }
              this.loading = false;
            })
            .catch((error) => {
              console.log(error);
            });
        }
      }
    },
    getPeriodoByDate(date) {
      let fecha;
      if (date !== "") {
        fecha = new Date(date);
      } else {
        fecha = new Date();
      }
      let fechas = [];
      fechas[0] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1)
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[1] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 1
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[2] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 2
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[3] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 3
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[4] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 4
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[5] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 5
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[6] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 6
        )
      )
        .toISOString()
        .substring(0, 10);
      return fechas;
    },

    getEmployeesManagers(managerList){
    //accedemos al método del componente hijo
      this.$refs.employeesSelector.retrieveEmployeesByidManagersList(managerList)
    },

    getEmployeesRTs(RTList){
      //accedemos al método del componente hijo.
      this.$refs.employeesSelector.retrieveEmployeesByIdRTList(RTList)
    },

    formatearFecha(date) {
      if (date) {
        let fecha = date.toString().split("-")
        return fecha[2] + "/" + fecha[1] + "/" + fecha[0]
      }
      else {
        return ""
      }
    },

  },
  mounted: () => {
    //imputacionesActividadService.getEstadoIas().then(result => {
    //  this.estadosImputaciones = result.data()
    //})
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
        align: "center",
      };
      header.push(p);
      let q = {
        text: this.$t('lEmployee'),
        value: "empleados",
        width: "220",
        align: "center"
      };
      header.push(q);
      let inicio = new Date(this.fechaInicio);
      inicio.setHours(8)
      let fin = new Date(this.fechaFin);
      while ((fin.getTime() >= inicio.getTime())) {
        let dates = this.getPeriodoByDate(inicio);
        let lunes = new Date(dates[0]);
        let domingo = new Date(dates[6]);
        let o = {
          text:
            ("0" + lunes.getDate()).slice(-2) + "/" +
            ("0" + (lunes.getMonth() + 1)).slice(-2) + "/" +
            lunes.getFullYear() +" - " +
            ("0" + domingo.getDate()).slice(-2) + "/" +
            ("0" + (domingo.getMonth() + 1)).slice(-2) + "/" +
            domingo.getFullYear(),

          value: dates[0],
          width: "100",
          align: "center",
          fixed: false,
          sortable: false
        };
        inicio.setDate(inicio.getDate() + 7);
        header.push(o);
      }
      let dayFin = fin.getDay()
      if (dayFin === 0) {
        dayFin = 7
      }
      if (inicio.getDay() >= dayFin || inicio.getDay() === 0) {
        let dates = this.getPeriodoByDate(inicio);
        let lunes = new Date(dates[0]);
        let domingo = new Date(dates[6]);
        let o = {
          text:
            ("0" + lunes.getDate()).slice(-2) + "/" +
            ("0" + (lunes.getMonth() + 1)).slice(-2) + "/" +
            lunes.getFullYear() + " - " +
            ("0" + domingo.getDate()).slice(-2) + "/" +
            ("0" + (domingo.getMonth() + 1)).slice(-2) + "/" +
            domingo.getFullYear(),
          value: dates[0],
          width: "100",
          align: "center",
          fixed: false,
          sortable: false
        };
        header.push(o);
      }
      return header;
    },

    listaFinal() {
      let lista = [];
      let fInicio = new Date(this.fechaInicio);
      let fFin = new Date(this.fechaFin);
      this.empleadosImputaciones.length;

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
            };

            let fechaPuntero = new Date(fInicio);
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
              };
              fechaPuntero.setDate(fechaPuntero.getDate() + 1);
            }

            imp.empleados.fechaImputacion.forEach(function(fecha) {
              let fechaPuntero2 = new Date(fecha.substring(0, 10));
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
                };
            });
            lista.push(ob);
          });
        }
      });
      return lista;
    },
  },
  watch: {
    fechaInicio: function() {
      this.mostrarFechaInicio = true;
    },
    fechaFin: function() {
      this.mostrarFechaFin = true;
      this.empDisabled = false;
      this.manDisabled = false;
      this.rTDisabled = false;
    },
  },
};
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