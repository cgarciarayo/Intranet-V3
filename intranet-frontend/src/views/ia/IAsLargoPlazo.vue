<template>
  <div id="ImputacionesActividadSemanal">

    <componente-cabecera 
                ref="componenteCabecera"
                :pageTitle="this.pageTitle"
                :flagInitialLongTermDate="true"
                :flagFinalLongTermDate="true"
                :flagSelectorEmployee="true"
                :flagSingleSelection="true"
                @saveEmpleados="saveEmpleadoSelector"
                @updateParent="parentUpdated"
                  />

    <v-form ref="form" lazy-validation>
      
      <v-card elevation="0" color="background3" class="rounded-xl ma-2 mt-5 card-consultas" id="tabla-imputacion-IAs">
            <h3 class="pb-0 pt-4 ml-4">
              {{ $t("tTemplate") }} {{ selectedEmpleados[0].nombre == undefined ? '' : " - " + selectedEmpleados[0].nombre + " " + selectedEmpleados[0].primerApellido + " " + selectedEmpleados[0].segundoApellido }}
            </h3>

            <v-row class="d-flex justify-end mr-4 mb-4">
              <v-tooltip content-class="custom-tooltip" bottom>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" @click="saveIALargoPlazo()">
                    <v-icon>mdi-content-save-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{this.$t('bSave')}}</span>
              </v-tooltip>
              <v-tooltip content-class="custom-tooltip" bottom>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs" v-on="on" @click="addRow()">
                    <v-icon>mdi-plus</v-icon>
                  </v-btn>
                </template>
                <span>{{this.$t('bAddRow')}}</span>
              </v-tooltip>
            </v-row>

              <v-data-table class="form mx-4" :headers="headers" :items="rows" hide-default-footer :class="{headerTablaDark: isDark, headerTablaLight: !isDark}">

                <template v-slot:[`item.idProyecto`]="{ item }">
                  <v-text-field solo flat class="text-field-class inputCode pl-0"
                                background-color="transparent" id="proyectname-ias-texfield"
                      v-model="item.idProyecto" @focus="setIdProyectoInput(item.idProyecto)"
                      @blur="setProjectTextField(item)" append-icon="mdi-magnify"
                      value="0">
                    <template v-slot:append>
                      <v-icon color="#026FC1" @click="openProyectoSelector(item)">
                        mdi-pencil
                      </v-icon>
                    </template>
                  </v-text-field>
                </template>

                <template v-slot:[`item.nombre`]="{ item }">
                  <p :class="item.textClass">{{ item.nombre }}</p>
                </template>
                <template v-slot:[`item.actividad`]="{ item }">
                  <v-select
                      solo flat background-color="transparent"
                      class="inputActivity"
                      v-model="item.actividad" :items="item.activities"
                      item-text="nombre" return-object
                      :label="$t('lActivity')"
                      :error="item.actividadNull" @change="item.actividadNull = false"
                  ></v-select>
                </template>

                <template v-slot:[`item.Horas`]="{ item }">
                  <v-text-field class="text-field-class" flat solo
                      @input="sumaFila(item); item.Horas <= 24 ? sumaColumnaTotal() : ''" @keypress="onlyForCurrency($event, item.Horas)"
                      @blur="valueOr0(item)" v-model="item.Horas" @focus="item.Horas = ''"
                       min="0" hide-details
                      value="0">
                  </v-text-field>
                </template>

                <template v-slot:[`item.actions`]="{ item }">
                  <div class="mb-3">
                    <!--<v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                       <v-icon
                           color="primary" v-bind="attrs" v-on="on" @click="addRow(item)"
                       >mdi-plus</v-icon
                       >
                     </template>
                     <span>{{ $t("bAddRow") }}</span>
                   </v-tooltip>-->
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon color="error" v-bind="attrs" v-on="on" @click="removeRow(item)"
                          v-show="deleteEnabled">mdi-delete-outline
                      </v-icon>
                    </template>
                    <span>{{ $t("bDeleteRow") }}</span>
                  </v-tooltip>
                  </div>
                </template>
                <template v-slot:[`body.append`]>
                  <!--
                  <tr style="text-align: center">
                    <td v-for="(header, i) in headers" :key="i">
                      <div v-if="header.value == 'Horas'" class="d-flex justify-center">
                        <v-chip :color="colorHoras(items)">{{sumaColumnaHoras(items) }}</v-chip>
                      </div>
                      <div v-else> empty table cells for columns that don't need a sum </div>
                    </td>
                  </tr>-->

                  <!--Dejar así para que el pintado no lleve lógica y sea más eficiente a la hora de pintarse
                  Pendiente cambiar chip por v-text-field para que quede con la misma estética y alineado-->
                  <tr><td></td> <td></td> <td> <span class="font-weight-bold ml-3">{{ $t("hTotal") }}</span></td>
                    <td>
                      <v-text-field v-model="total" :class="totalColor(total)" readonly dense solo flat background-color="transparent">
                      </v-text-field>
                    </td>
                  </tr>
                </template>
              </v-data-table>

            <proyecto-selector
                :dialogProyectoSelector.sync="dialogProyectoSelector"
                :proyectoSelected.sync="proyectoSelected"
                :singleSelection="true"
                @cancel="dialogProyectoSelector = false"
                @save="saveProyectoSelector"
                class="elevation-2"/>

          <!--<v-btn right color="primary" class="ml-4 mb-2" @click="saveIALargoPlazo()"
          >{{ this.$t("bSave") }}
          </v-btn>-->
          <v-snackbar v-model="alertSaveIA" :timeout="3000" color="error">
            {{ $t("e1106") }}
          </v-snackbar>
          <v-snackbar v-model="alertHorasSaveIA" :timeout="3000" color="error">
            {{ $t("e1107") }}
          </v-snackbar>

      </v-card>
      <v-row>
        <v-col cols="auto" class="ml-4"><span class="font-weight-bold">{{$t('tNote')}}: </span>{{ $t('lMessageLongTerm') }}</v-col>
      </v-row>
    </v-form>

    <v-card>

    </v-card>
  </div>
</template>
<script>

import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { proyectoService } from "@/services/proyectos/proyecto.service";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service";
import { calendarioService } from "@/services/mantenimiento/calendario.service";
import { gestionarAvisos, mostrarSolicitudConfirmarOperacion } from "@/mixins/gestionAvisos";
import validations from "@/mixins/validations";
import createSeparator from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import proyectoSelector from "@/components/ProyectoSelector"

export default {
  name: "largoPlazo",
  mixins: [createSeparator],


  components: {
    ComponenteCabecera,
    proyectoSelector,
  },
  data() {
    return {
      // Fechas de inicio y fin TODO: Borrar
/*       fechaInicio: "",
      fechaFin: "", */

      // Modales de tiempo. TODO: Borrar
/*       modalInit: false,
      modalFin: false, */

      // Reglas de validación
      rules: {
        val: validations,
      },

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [0],
      selectedIdsEmployees: [],
      // TODO. Borrar
/*       selectedIds: [],
      empleadosIdsYNombres: [], */


      estadoIA: "",

      headers: [
        {
          text: this.$t("lCode"),
          value: "idProyecto",
          sortable: false,
          align: "center",
          width: "10%",
        },
        {
          text: this.$t("lName"),
          value: "nombre",
          sortable: false,
          filterable: false,
          align: "left",
          width: "35%",
        },
        {
          text: this.$t("lActivity"),
          value: "actividad",
          align: "center",
          sortable: false,
          width: "35%",
        },
        {
          text: this.$t("lHours"),
          value: "Horas",
          sortable: false,
          width: "6%",
          align: "right",
        },
        {
          text: "",
          value: "actions",
          sortable: false,
          width: "4%",
          align: "center",
        },
      ],
      rows: [],
      rowsBeginning: [],
      user: {},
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
      total: '',
    };
  },
  methods: {

    parentUpdated(){
      this.selectedEmpleados = [0]
    },

    totalColor(num) {
      return parseFloat(num.toString().replace(",", ".")) > 24.0
          ? 'warnColor'
          : ''
    },

    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados) {
      this.selectedIdsEmployees = [];
      this.selectedEmpleados = empleados;
      for (let emp of empleados) {
        this.selectedIdsEmployees.push(emp.idCiaEmpleado);
      }
      this.dialogEmpleadoSelector = false;
// TODO. Borrar
/*       this.selectedIds = [];
      this.empleadosIdsYNombres = [];
      this.selectedEmpleados = empleados;
      for (let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado);
        this.empleadosIdsYNombres.push(emp.nombre + " " + emp.primerApellido);
      }
      this.dialogEmpleadoSelector = false; */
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
      this.imputacionLargoPlazo.idCiaEmpleado = this.$refs.componenteCabecera.selectedIdsEmployees[0];
      this.imputacionLargoPlazo.fechaInicio = this.$refs.componenteCabecera.filterInitialDate;
      this.imputacionLargoPlazo.fechaFin = this.$refs.componenteCabecera.filterFinalDate;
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
      imputacionesActividadService.saveIALargoPlazo(this.imputacionLargoPlazo)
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
      proyectoService.retrieveProjectInfoIA(item.idProyecto).then(
        (result) => {

          if (result.data) { //result.data no tiene el campo proyecto por eso salen tantos errores de consola
            //Revisar esta lógica, que se pretende hacer?
            //Se estan asignando datos del data al resultado que retorna el servicio llamado 'result'
            result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo;
            result.data.proyecto.actividad = this.proyecto0.activities[2];
            result.data.proyecto.activities = [this.proyecto0.activities[2]];
            if (result.data.proyecto.idCiaRT === this.user.idCiaEmpleado) {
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
      proyectoService.retrieveProjectInfoIA(item[0].idProyecto)
        .then((result) => {
          if (result.data.idProyecto === 0) {
            item[0].actividad = null;
            item[0].activities = this.proyecto0.activities;
          } else {
            item[0].actividad = this.proyecto0.activities[2];
            item[0].activities = [this.proyecto0.activities[2]];
          }
          if (result.data.idCiaRT === this.user.idCiaEmpleado) {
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
        this.$t("bCancel"),
        this.$t("bAccept")
      ).then((result) => {
        if (result.isConfirmed && this.rows.length > 2) {
          this.rows.splice(this.rows.indexOf(item), 1);
          this.restaColumnaTotal(item)
        } else if (result.isConfirmed && this.rows.length === 2) {
          this.rows.splice(this.rows.indexOf(item), 1);
          this.restaColumnaTotal(item)
          this.deleteEnabled = false;
        } else if (result.isDismissed) {
          console.log("Dismissed");
        }
      });
    },
    valueOr0(item) {
      item.Horas = item.Horas || 0;
      if (item.Horas > 24) item.Horas = 24;
      this.sumaColumnaTotal()
      this.$forceUpdate();
    },
    onlyForCurrency($event, item) {
      let keyCode = ($event.keyCode ? $event.keyCode : $event.which);

      // 44 coma
      // 46 punto
      if ((keyCode < 48 || keyCode > 57) && ((keyCode !== 44 && keyCode !== 46) || (item + "").indexOf(',') !== -1 || (item + "").indexOf('.') !== -1)) {
        $event.preventDefault();
      }

      else if (item != null && (((item + "").indexOf(",") > -1 && ((item + "").split(',')[1].length > 1)) ||
          ((item + "").indexOf(".") > -1 && ((item + "").split('.')[1].length > 1)))) {
        $event.preventDefault();
      }

      else if (!((item + "").includes(",") && (item + "").includes(".")) && (parseFloat(item + $event.key) >= 100)) {
        $event.preventDefault();
      }

      else if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 4)) {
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
    sumaColumnaTotal(){
      let suma = 0
      this.rows.forEach((item) => {
        suma += parseFloat(item.Horas.toString().replace(",", ".")) || 0;
      });
      this.total = (+suma.toFixed(2)).toString().replace(".", ",");
    },
    restaColumnaTotal(item){
      let resta = this.total
      resta -=  parseFloat(item.Horas.toString().replace(",", ".")) || 0;
      this.total = (+resta.toFixed(2)).toString().replace(".", ",");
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
    // TODO Borrar
/*     minFechaFin(val) {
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
    }, */
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    isEnabled() {
      return this.rows.length > 1;
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
    totales(){
      return this.sumaColumnaHoras(this.rows)
    }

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
    this.user = JSON.parse(this.$store.getters.user)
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
              this.user.oficina.idOficina,
              fecha.getFullYear()
            )
            .then((resultCalendario) => {
              this.calendario = resultCalendario;
              this.proyecto0 = this.addDefaultDayTime(this.proyecto0);
              this.rows.push(this.proyecto0);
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
