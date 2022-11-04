<template>
  <div id="ImputacionesActividadSemanal">
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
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
                  <v-btn color="secondary" tile fab small elevation="0" class="mx-2 btn-reporte-ias" v-bind="attrs"
                         :disabled="readyToSave" v-on="on" @click="saveIALargoPlazo()">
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
import validations from "@/mixins/validations";
import createSeparator from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import proyectoSelector from "@/components/Selectores/ProyectoSelector"
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: "largoPlazo",
  mixins: [createSeparator],


  components: {
    ComponenteCabecera,
    proyectoSelector,
    dialogAvisos
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      // Reglas de validación
      rules: {
        val: validations,
      },

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [0],
      selectedIdsEmployees: [],

      estadoIA: "",

      headers: [
        {
          text: this.$t("lCode"),
          value: "idProyecto",
          sortable: false,
          align: "center",
          width: "10%",
          class: "headerTableColor"
        },
        {
          text: this.$t("lName"),
          value: "nombre",
          sortable: false,
          filterable: false,
          align: "left",
          width: "35%",
          class: "headerTableColor"
        },
        {
          text: this.$t("lActivity"),
          value: "actividad",
          align: "center",
          sortable: false,
          width: "35%",
          class: "headerTableColor"
        },
        {
          text: this.$t("lHours"),
          value: "Horas",
          sortable: false,
          width: "6%",
          align: "right",
          class: "headerTableColor"
        },
        {
          text: "",
          value: "actions",
          sortable: false,
          width: "4%",
          align: "center",
          class: "headerTableColor"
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
      total: '',
    };
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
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

          this.gestionAvisos('warning','', this.$t("e1106") , false, false )
          row.actividadNull = true;
        }
      });
      if (this.sumaColumnaHoras(this.rows) > 24) {
        this.gestionAvisos('warning','',  this.$t("e1107")  , false, false )
        return;
      }
      this.setRowsList();
      imputacionesActividadService.saveIALargoPlazo(this.imputacionLargoPlazo)
        .then((result) => {
          this.gestionAvisos("success", this.$t("tSaveIA"), this.$t("lSaveIA"), false, false)
          this.rowsBeginning = [];
          this.rows.forEach((row) => {
            this.rowsBeginning.push(row);
          });


          this.$refs.componenteCabecera.selectedIdsEmployees[0] = '';
          this.$refs.componenteCabecera.filterInitialDate= '';
          this.$refs.componenteCabecera.filterFinalDate = '';
          this.selectedEmpleados[0] = ''
          this.$refs.componenteCabecera.employeesNames = [];
          this.$refs.componenteCabecera.$refs.employeesSelector.selectedEmpleado = []


        })
        .catch((error) => {
          this.gestionAvisos("error", this.$t("e1104"), this.$t("e1105"), false, false)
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
            //result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo;
            result.data.actividad = this.proyecto0.activities[2];
            result.data.activities = [this.proyecto0.activities[2]];
            if (result.data.idCiaRT === this.user.idCiaEmpleado) {
              result.data.idEstado = 3;
            } else {
              result.data.idEstado = 2;
            }
            this.rows.splice(
              this.rows.indexOf(item),
              1,
              this.addDefaultDayTime(result.data, true, true)
            );
            this.dialogProyectoSelector = false;
          } else {
            item.idProyecto = this.idProyectoInput;
          }
        },
        (reason) => {
          console.log(reason);
          this.gestionAvisos("error",
              this.$t("tErrorAlert"),
              this.$t(
                  "El proyecto con el código " +
                  item.idProyecto +
                  " no existe o no se encuentra activo"
              ), false
          , false)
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
          this.gestionAvisos("error", this.$t("e1101"), this.$t("e1103"), false, false)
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
      this.gestionAvisos( "question",
          this.$t("tDeleteImputation"),
          this.$t("lDeleteImputation"), true, true)
      this.$refs.modalDialog.popUpPromise()
        .then((result) => {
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
    },
    readyToSave(){
      if (this.$refs.componenteCabecera.selectedIdsEmployees.length == 0 ||
      this.$refs.componenteCabecera.filterInitialDate === '' ||
      this.$refs.componenteCabecera.filterInitialDate === '') {
        return true
      }
      else{
        return false
      }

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
