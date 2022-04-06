<template>
  <div>
    <div class="mt-5 ml-5" v-if="this.pageTitle">
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <v-form ref="form" lazy-validation>
      <v-card class="ma-5 card-consultas" tile elevation="4">
        <v-row>
          <!-- Fecha inicio -->
          <v-col cols="6" md="4">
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
                    class="text-field-class"
                    outlined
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
                :allowed-dates="maxFechaIni"
                width="300"
                locale="es-ES"
                :first-day-of-week="1"
              >
              </v-date-picker>
            </v-menu>
          </v-col>

          <!-- Fecha fin -->
          <v-col cols="6" md="4">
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
                    class="text-field-class"
                    outlined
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
                :allowed-dates="minFechaFin"
                width="300"
                locale="es-ES"
                :first-day-of-week="1"
              >
              </v-date-picker>
            </v-menu>
          </v-col>

          <!-- Campo de texto para buscar empleados -->
          <v-col cols="12" md="4">
            <v-text-field
                class="text-field-class"
                outlined
              :value="empleadosIdsYNombres.join(', ')"
              :label="$t('tSelectEmployee')"
              :disabled="false"
              type="text"
              clearable
              readonly
              append-icon="mdi-magnify"
              @click="dialogEmpleadoSelector = true"
              @click:clear="
                selectedEmpleados = [0];
                selectedIds = [];
                empleadosIdsYNombres = [];
              "
            >
            </v-text-field>
            <!-- Dialog de seleccion de empleado -->
            <empleado-selector
              :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
              :empleadoSelected.sync="selectedEmpleados"
              :singleSelection="true"
              @cancel="dialogEmpleadoSelector = false"
              @save="saveEmpleadoSelector"
              class="elevation-2"
            >
            </empleado-selector>
          </v-col>
        </v-row>
      </v-card>
      <v-card class="ma-5" elevation="4">
        <v-card-title class="pb-0">
          {{ $t("tWeekTemplate") }} - {{ selectedEmpleados[0].nombre }}
          {{ selectedEmpleados[0].primerApellido }}
          {{ selectedEmpleados[0].segundoApellido }}
        </v-card-title>
        <template>
          <v-data-table
            class="form"
            :headers="headers"
            :items="rows"
            hide-default-footer
          >
            <template v-slot:[`item.idProyecto`]="{ item }">
              <v-text-field
                  class="text-field-class input-number"
                  outlined
                v-model="item.idProyecto"
                @focus="setIdProyectoInput(item.idProyecto)"
                @blur="setProjectTextField(item)"
              
                hide-details
                dense
                value="0"
              >
                <template v-slot:append-outer>
                  <v-icon color="primary" @click="openProyectoSelector(item)">
                    mdi-magnify
                  </v-icon>
                </template>
              </v-text-field>
            </template>

            <template v-slot:[`item.nombre`]="{ item }">
              <div :class="item.textClass">
                {{ item.nombre }}
              </div>
            </template>

            <template v-slot:[`item.actividad`]="{ item }">
              <v-select
                  outlined class="v-selector-class"
                dense
                hide-details
                v-model="item.actividad"
                :items="item.activities"
                item-text="nombre"
                return-object
                label="Selecciona la Actividad"
                autowidth
                :error="item.actividadNull"
                @change="item.actividadNull = false"
              ></v-select>
            </template>

            <template v-slot:[`item.Horas`]="{ item }">
              <v-text-field
                  class="text-field-class"
                  outlined
                @input="sumaFila(item)"
                @keypress="onlyForCurrency($event, item.Horas)"
                @blur="valueOr0(item)"
                v-model="item.Horas"
                :class="item.horasClass"
                min="0"
                hide-details
                dense
                value="0"
                align="center"
              >
              </v-text-field>
            </template>

            <template v-slot:[`item.actions`]="{ item }">
              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon
                    color="primary"
                    v-bind="attrs"
                    v-on="on"
                    @click="addRow(item)"
                    >mdi-plus</v-icon
                  >
                </template>
                <span>{{ $t('bAddRow') }}</span>
              </v-tooltip>
              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon
                    color="error"
                    v-bind="attrs"
                    v-on="on"
                    @click="removeRow(item)"
                    v-show="deleteEnabled"
                    >mdi-delete-outline</v-icon
                  >
                </template>
                <span>{{ $t('bDeleteRow')}}</span>
              </v-tooltip>
            </template>

            <template v-slot:[`body.append`]="{ headers, items }">
              <tr style="text-align: center">
                <td v-for="(header, i) in headers" :key="i">
                  <div v-if="header.value == 'Horas'">
                    <v-chip :color="colorHoras(items)" dark>{{
                      sumaColumnaHoras(items)
                    }}</v-chip>
                  </div>

                  <div v-else>
                    <!-- empty table cells for columns that don't need a sum -->
                  </div>
                </td>
              </tr>
            </template>
          </v-data-table>
        </template>

        <ProyectoSelector
          :dialogProyectoSelector.sync="dialogProyectoSelector"
          :proyectoSelected.sync="proyectoSelected"
          :singleSelection="true"
          @cancel="dialogProyectoSelector = false"
          @save="saveProyectoSelector"
          class="elevation-2"
        />

        <v-card-title>
          <v-spacer></v-spacer>
          <v-btn right color="primary" class="ml-4" @click="saveIALargoPlazo()"
            >{{ this.$t("bSave") }}
          </v-btn>
          <v-snackbar v-model="alertSaveIA" :timeout="3000" color="error">
            {{ $t("e1106") }}
          </v-snackbar>
          <v-snackbar v-model="alertHorasSaveIA" :timeout="3000" color="error">
            {{ $t("e1107") }}
          </v-snackbar>
        </v-card-title>
      </v-card>
    </v-form>
  </div>
</template>
<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import ProyectoSelector from "@/components/ProyectoSelector";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { proyectoService } from "@/services/proyectos/proyecto.service";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service";
import { calendarioService } from "@/services/mantenimiento/calendario.service";
import {
  gestionarAvisos,
  mostrarSolicitudConfirmarOperacion,
} from "@/mixins/gestionAvisos";
import validations from "@/mixins/validations";

export default {
  name: "largoPlazo",

  components: {
    empleadoSelector,
    ProyectoSelector,
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Reglas de validación
      rules: {
        val: validations,
      },

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [0],
      selectedIds: [],
      empleadosIdsYNombres: [],

      estadoIA: "",

      headers: [
        {
          text: this.$t('hProjectCode'),
          value: "idProyecto",
          sortable: false,
          align: "Left",
          width: "10%",
        },
        {
          text: "",
          value: "nombre",
          sortable: false,
          filterable: false,
          width: "35%",
        },
        {
          text: this.$t('lActivity'),
          value: "actividad",
          align: "left",
          sortable: false,
          width: "45%",
        },
        {
          text: this.$t('lHours'),
          value: "Horas",
          sortable: false,
          width: "%",
          align: "center",
        },
        {
          text: "",
          value: "actions",
          sortable: false,
          width: "6%",
          align: "center",
        },
      ],
      rows: [],
      rowsBeginning: [],
      user: [],
      dialogProyectoSelector: false,
      proyectoSelected: null,
      deleteEnabled: false,
      idProyectoInput: 0,
      proyectos: [],
      proyecto0: {},
      calendario: null,
      fechas: [],
      imputacionLargoPlazo: {},
      imputaciones: [],
      alertSaveIA: false,
      alertHorasSaveIA: false,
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
    rowsEquals(rows, rows2) {
      let equals = true;
      if (Object.keys(rows).length !== Object.keys(rows2).length) {
        equals = false;
      }
      let i = 0;
      rows.forEach((row) => {
        if (
          (row.actividad !== null &&
            rows2[i].actividad !== null &&
            row.actividad.idTipoActividad !==
              rows2[i].actividad.idTipoActividad) ||
          row.Horas !== rows2[i].Horas
        ) {
          equals = false;
        }
        i++;
      });
      return equals;
    },
    setRowsList() {
      this.filas = this.rows;
      this.imputacionLargoPlazo.idCiaEmpleado = this.selectedEmpleados[0].idCiaEmpleado;
      this.imputacionLargoPlazo.fechaInicio = this.fechaInicio;
      this.imputacionLargoPlazo.fechaFin = this.fechaFin;
      this.imputacionLargoPlazo.imputaciones = [];
      let imputacion = {};
      let horas;
      this.filas.forEach((row) => {
        imputacion = {};
        imputacion.idProyecto = row.idProyecto;
        imputacion.idTipoActividad = row.actividad.idTipoActividad;
        horas = parseFloat(row.Horas.toString().replace(",", "."));
        imputacion.horas = horas;
        this.imputacionLargoPlazo.imputaciones.push(imputacion);
      });
    },
    saveIALargoPlazo() {
      this.rows.forEach((row) => {
        if (row.actividad === null) {
          this.alertSaveIA = true;
          row.actividadNull = true;
        }
      });
      if (this.sumaColumnaHoras(this.rows) > 24) {
        this.alertHorasSaveIA = true;
        return;
      }
      if (this.alertSaveIA) {
        return;
      }
      this.setRowsList();
      imputacionesActividadService
        .saveIALargoPlazo(this.imputacionLargoPlazo)
        .then((result) => {
          gestionarAvisos("success", this.$t("tSaveIA"), this.$t("lSaveIA"));
          this.rowsBeginning = [];
          this.rows.forEach((row) => {
            this.rowsBeginning.push(row);
          });
        })
        .catch((error) => {
          gestionarAvisos("error", this.$t("e1104"), this.$t("e1105"));
          console.log(error);
        });
    },
    setIdProyectoInput(id) {
      this.idProyectoInput = id;
    },
    setProjectTextField(item) {
      proyectoService.retrieveProjectInfo(item.idProyecto).then(
        (result) => {
          if (result.data) {
            result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo;
            result.data.proyecto.actividad = this.proyecto0.activities[2];
            result.data.proyecto.activities = [this.proyecto0.activities[2]];
            if (result.data.proyecto.idCiaRT === this.user[0].idCiaEmpleado) {
              result.data.proyecto.idEstado = 3;
            } else {
              result.data.proyecto.idEstado = 2;
            }
            this.rows.splice(
              this.rows.indexOf(item),
              1,
              this.addDefaultDayTime(result.data.proyecto, true, true)
            );
            this.dialogProyectoSelector = false;
          } else {
            item.idProyecto = this.idProyectoInput;
          }
        },
        (reason) => {
          console.log(reason);
          gestionarAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t(
              "El proyecto con el código " +
                item.idProyecto +
                " no existe o no se encuentra activo"
            )
          );
          item.idProyecto = this.idProyectoInput;
        }
      );
    },
    openProyectoSelector(item) {
      this.proyectoSelected = item;
      this.dialogProyectoSelector = true;
    },
    addDefaultDayTime(item) {
      let horas = [];
      let fechas = [];
      fechas = this.fechas;
      this.calendario.data.forEach((element) => {
        let index = fechas.indexOf(element.fechaCalendario);
        if (index != -1) {
          if (element.idTipoDia === null) {
            horas[index] = 0;
          } else if (element.idTipoDia === 1) {
            horas[index] = element.tipoJornada.horas;
          } else if (element.idTipoDia === 2) {
            horas[index] = element.tipoJornada.horas;
          }
        }
      });
      item.Horas = 0;
      item.horasClass = "input-number rounded";
      return item;
    },
    saveProyectoSelector(item) {
      this.dialogProyectoSelector = false;
      proyectoService
        .retrieveProjectInfo(item[0].idProyecto)
        .then((result) => {
          item[0].equiposTrabajo = result.data.equiposTrabajo;
          if (result.data.proyecto.idProyecto === 0) {
            item[0].actividad = null;
            item[0].activities = this.proyecto0.activities;
          } else {
            item[0].actividad = this.proyecto0.activities[2];
            item[0].activities = [this.proyecto0.activities[2]];
          }
          if (result.data.proyecto.idCiaRT === this.user[0].idCiaEmpleado) {
            item[0].idEstado = 3;
          } else {
            item[0].idEstado = 2;
          }
          this.rows.splice(
            this.rows.indexOf(this.proyectoSelected),
            1,
            this.addDefaultDayTime(item[0], true, true)
          );
        })
        .catch((error) => {
          console.log(error);
          gestionarAvisos("error", this.$t("e1101"), this.$t("e1103"));
        });
    },
    addRow(item) {
      this.rows.splice(
        this.rows.indexOf(item) + 1,
        0,
        this.addDefaultDayTime({ ...this.proyecto0 })
      );
      this.deleteEnabled = true;
    },
    removeRow(item) {
      mostrarSolicitudConfirmarOperacion(
        "question",
        this.$t("tDeleteImputation"),
        this.$t("lDeleteImputation"),
        this.$t("bCancel").toUpperCase(),
        this.$t("bAccept").toUpperCase()
      ).then((result) => {
        if (result.isConfirmed && this.rows.length > 2) {
          this.rows.splice(this.rows.indexOf(item), 1);
        } else if (result.isConfirmed && this.rows.length === 2) {
          this.rows.splice(this.rows.indexOf(item), 1);
          this.deleteEnabled = false;
        } else if (result.isDismissed) {
          console.log("Dismissed");
        }
      });
    },
    valueOr0(item) {
      item.Horas = item.Horas || 0;
      if (item.Horas > 24) item.Horas = 24;
      this.$forceUpdate();
    },
    onlyForCurrency($event, item) {
      let keyCode = $event.keyCode ? $event.keyCode : $event.which;
      // 44 coma
      // 46 punto
      if (
        (keyCode < 48 || keyCode > 57) &&
        ((keyCode !== 44 && keyCode !== 46) ||
          item.indexOf(",") !== -1 ||
          item.indexOf(".") !== -1)
      ) {
        $event.preventDefault();
      }

      if (
        item != null &&
        ((item.indexOf(",") > -1 && item.split(",")[1].length > 1) ||
          (item.indexOf(".") > -1 && item.split(".")[1].length > 1))
      ) {
        $event.preventDefault();
      }

      if (parseFloat(item + $event.key) > 99) {
        $event.preventDefault();
      }
    },
    sumaFila(item) {
      item.sumaFila = parseFloat(item.Horas) || 0;
      this.$forceUpdate();
      return item.sumaFila;
    },
    sumaColumnaHoras(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.Horas.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
    colorHoras(items) {
      let suma = parseFloat(
        this.sumaColumnaHoras(items)
          .toString()
          .replace(",", ".")
      );
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    minFechaFin(val) {
      var initialDayOfWeek = new Date(
        new Date(this.fechaInicio).setDate(new Date(this.fechaInicio).getDate())
      ).getDay();
      if (initialDayOfWeek == 0) {
        initialDayOfWeek = 7;
      }
      let minFechaFin = new Date(
        new Date(this.fechaInicio).setDate(
          new Date(this.fechaInicio).getDate() + 8 - initialDayOfWeek
        )
      )
        .toISOString()
        .substring(0, 10);
      return val >= minFechaFin;
    },
    maxFechaIni(val) {
      if (this.fechaFin != "") {
        var finalDayOfWeek = new Date(
          new Date(this.fechaFin).setDate(new Date(this.fechaFin).getDate())
        ).getDay();
        if (finalDayOfWeek == 0) {
          finalDayOfWeek = 7;
        }
        let maxFechaIni = new Date(
          new Date(this.fechaFin).setDate(
            new Date(this.fechaFin).getDate() - finalDayOfWeek
          )
        )
          .toISOString()
          .substring(0, 10);
        return val <= maxFechaIni;
      } else {
        return true;
      }
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    isEnabled() {
      return this.rows.length > 1;
    },
  },
  mounted() {
    Date.prototype.GetDaysOfWeek = function() {
      let fechas = [];
      fechas[0] = new Date(
        this.setDate(
          this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1)
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[1] = new Date(
        this.setDate(
          this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 1
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[2] = new Date(
        this.setDate(
          this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 2
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[3] = new Date(
        this.setDate(
          this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 3
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[4] = new Date(
        this.setDate(
          this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 4
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[5] = new Date(
        this.setDate(
          this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 5
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[6] = new Date(
        this.setDate(
          this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) + 6
        )
      )
        .toISOString()
        .substring(0, 10);
      return fechas;
    };
    let fecha = new Date();
    this.fechas = fecha.GetDaysOfWeek();
    this.estadoIA = "Pendiente";
    empleadosService.getUserLoggedIn().then((user) => {
      this.user.push(user.data);
      proyectoService.retrieveProjectInfo(0).then((result) => {
        this.proyecto0 = result.data.proyecto;
        this.proyecto0.idEstado = 2;
        this.proyecto0.actividad = null;
        tipoActividadService
          .retrieveActivities(true)
          .then((resultActivities) => {
            this.proyecto0.activities = resultActivities.data;
            calendarioService
              .getCalendarByOfficeAndYear(
                user.data.idOficina,
                fecha.getFullYear()
              )
              .then((resultCalendario) => {
                this.calendario = resultCalendario;
                this.proyecto0 = this.addDefaultDayTime(this.proyecto0);
                this.rows.push(this.proyecto0);
              });
          });
      });
    });
  },
};
</script>
<style scoped>
.input-number >>> input {
  text-align: center;
}
.myDiv {
  flex: 0 0 auto;
}
.text-red {
  color: red !important;
}
.text-green {
  color: green !important;
}
</style>
