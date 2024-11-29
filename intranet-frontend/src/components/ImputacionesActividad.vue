<template>
  <div>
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
    <template>
      <div class="ml-4 mt-5">
        <v-row>
          <v-col cols="auto" v-if="this.iaRechazada"
            ><h3>{{ $t("lActivityAllocationRejected") }}</h3></v-col
          >
          <v-col cols="auto" v-if="!this.iaRechazada"
            ><h3>{{ $t("lActivityAllocation") }}</h3></v-col
          >
        </v-row>
        <v-row>
          <v-col cols="auto"
            ><h3>{{ $t("lPeriod") }}:</h3></v-col
          >
          <v-col cols="auto" class="pl-0"
            ><label>{{
              this.fechas[0].split("-")[2] +
                " " +
                this.monthNames[
                  parseInt(this.fechas[0].split("-")[1], 10) - 1
                ] +
                " - " +
                this.fechas[6].split("-")[2] +
                " " +
                this.monthNames[parseInt(this.fechas[6].split("-")[1], 10) - 1]
            }}</label>
          </v-col>
          <div class="row">
            <v-col cols="auto" class="ml-4"
              ><h3>{{ $t("lState") }}:</h3></v-col
            >
            <v-col cols="auto" class="pl-0 pr-5"
              ><label width="87">{{
                this.selectedIA.estadoImputacion.nombre
              }}</label></v-col
            >
          </div>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <div class="row myDiv">
            <v-col cols="auto" class="ml-4">
              <label>{{ this.$t("lDayFuture") }}</label>
              <v-icon color="blue">mdi-palette-swatch</v-icon>
            </v-col>
            <v-col cols="auto">
              <label>{{ this.$t("lDayFestive") }}</label>
              <v-icon color="red">mdi-palette-swatch</v-icon>
            </v-col>
          </div>
          <div class="row myDiv">
            <v-col cols="auto" class="ml-4">
              <label>{{ this.$t("lWorkingScheduleReduced") }}</label>
              <v-icon color="yellow">mdi-palette-swatch</v-icon>
            </v-col>
            <v-col cols="auto">
              <label>{{ this.$t("lWorkingScheduleIntensive") }}</label>
              <v-icon color="green">mdi-palette-swatch</v-icon>
            </v-col>
          </div>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-row>
      </div>
      <v-data-table
        class="form"
        :headers="headersSemanal"
        :items="rows"
        hide-default-footer
      >
        <template v-slot:[`item.idProyecto`]="{ item }">
          <v-text-field
            v-model="item.idProyecto"
            @focus="setIdProyectoInput(item.idProyecto)"
            @blur="setProjectTextField(item)"
            class="input-number"
            hide-details
            dense
            value="0"
            align="center"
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
            dense
            hide-details
            v-model="item.actividad"
            :items="item.activities"
            item-text="nombre"
            :item-disabled="activitiesDisabled"
            return-object
            label="Selecciona la Actividad"
            :error="item.actividadNull"
            @change="item.actividadNull = false"
            autowidth
          ></v-select>
        </template>

        <template v-slot:[`item.L`]="{ item }">
          <v-text-field
            @input="sumaFila(item)"
            @keypress="onlyForCurrency($event, item.L)"
            @blur="valueOr0(item)"
            v-model="item.L"
            :class="item.lClass"
            min="0"
            hide-details
            dense
            value="0"
            align="center"
          >
          </v-text-field>
        </template>
        <template v-slot:[`item.M`]="{ item }">
          <v-text-field
            @input="sumaFila(item)"
            @keypress="onlyForCurrency($event, item.M)"
            @blur="valueOr0(item)"
            v-model="item.M"
            :class="item.mClass"
            min="0"
            hide-details
            dense
            value="0"
            align="center"
          >
          </v-text-field>
        </template>
        <template v-slot:[`item.X`]="{ item }">
          <v-text-field
            @input="sumaFila(item)"
            @keypress="onlyForCurrency($event, item.X)"
            @blur="valueOr0(item)"
            v-model="item.X"
            :class="item.xClass"
            min="0"
            hide-details
            dense
            value="0"
            align="center"
          >
          </v-text-field>
        </template>
        <template v-slot:[`item.J`]="{ item }">
          <v-text-field
            @input="sumaFila(item)"
            @keypress="onlyForCurrency($event, item.J)"
            @blur="valueOr0(item)"
            v-model="item.J"
            :class="item.jClass"
            min="0"
            hide-details
            dense
            value="0"
            align="center"
          >
          </v-text-field>
        </template>
        <template v-slot:[`item.V`]="{ item }">
          <v-text-field
            @input="sumaFila(item)"
            @keypress="onlyForCurrency($event, item.V)"
            @blur="valueOr0(item)"
            v-model="item.V"
            :class="item.vClass"
            min="0"
            hide-details
            dense
            value="0"
            align="center"
          >
          </v-text-field>
        </template>
        <template v-slot:[`item.S`]="{ item }">
          <v-text-field
            @input="sumaFila(item)"
            @keypress="onlyForCurrency($event, item.S)"
            @blur="valueOr0(item)"
            v-model="item.S"
            :class="item.sClass"
            min="0"
            hide-details
            dense
            value="0"
            align="center"
          >
          </v-text-field>
        </template>
        <template v-slot:[`item.D`]="{ item }">
          <v-text-field
            @input="sumaFila(item)"
            @keypress="onlyForCurrency($event, item.D)"
            @blur="valueOr0(item)"
            v-model="item.D"
            :class="item.dClass"
            min="0"
            hide-details
            dense
            value="0"
            align="center"
          >
          </v-text-field>
        </template>

        <template v-slot:[`item.actions`]="{ item }">
          <v-tooltip content-class="custom-tooltip" top>
            <template v-slot:activator="{ on, attrs }">
              <v-icon
                color="primary"
                v-bind="attrs"
                v-on="on"
                @click="addRow(item)"
                >mdi-plus</v-icon
              >
            </template>
            <span>{{ $t("bAddRow") }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" top>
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
            <span>{{ $t("bDeleteRow") }}</span>
          </v-tooltip>
        </template>

        <template v-slot:[`item.total`]="{ item }">
          <v-chip id="sumTotal" color="primary" dark>{{
            item.sumaFila
          }}</v-chip>
        </template>

        <template v-slot:[`body.append`]="{ headers, items }">
          <tr style="text-align: center">
            <td v-for="(header, i) in headers" :key="i">
              <div v-if="header.value == 'L'">
                <v-chip :color="colorL(items)" dark>{{
                  sumaColumnaL(items)
                }}</v-chip>
              </div>

              <div v-if="header.value == 'M'">
                <v-chip :color="colorM(items)" dark>{{
                  sumaColumnaM(items)
                }}</v-chip>
              </div>

              <div v-if="header.value == 'X'">
                <v-chip :color="colorX(items)" dark>{{
                  sumaColumnaX(items)
                }}</v-chip>
              </div>

              <div v-if="header.value == 'J'">
                <v-chip :color="colorJ(items)" dark>{{
                  sumaColumnaJ(items)
                }}</v-chip>
              </div>

              <div v-if="header.value == 'V'">
                <v-chip :color="colorV(items)" dark>{{
                  sumaColumnaV(items)
                }}</v-chip>
              </div>

              <div v-if="header.value == 'S'">
                <v-chip :color="colorS(items)" dark>{{
                  sumaColumnaS(items)
                }}</v-chip>
              </div>

              <div v-if="header.value == 'D'">
                <v-chip :color="colorD(items)" dark>{{
                  sumaColumnaD(items)
                }}</v-chip>
              </div>

              <div v-if="header.value == 'total'">
                <v-chip color="indigo darken-4" dark>{{
                  sumaColumnaT(items)
                }}</v-chip>
              </div>

              <div v-else>
                <!-- empty table cells for columns that don't need a sum -->
              </div>
            </td>
          </tr>
        </template>
      </v-data-table>
      <v-spacer></v-spacer>
      <v-row v-if="this.iaRechazada">
        <v-col cols="auto" class="ml-4 green--text font-weight-bold">{{
          $t("lAllocationValidated")
        }}</v-col>
        <v-col cols="auto" class="ml-4 red--text font-weight-bold">{{
          $t("lAllocationRejected")
        }}</v-col>
        <v-col cols="auto" class="ml-4 font-weight-bold">{{
          $t("lAllocationCompleted")
        }}</v-col>
      </v-row>
      <v-row v-if="this.iaRechazada">
        <v-col cols="auto" class="ml-4"
          ><span class="font-weight-bold">{{ $t("tNote") }}: </span
          >{{ $t("tMessageIA") }}</v-col
        >
        <v-col cols="auto" class=""></v-col>
      </v-row>
      <v-card-title>
        <v-spacer></v-spacer>
        <v-btn right color="primary" @click="saveIA()">{{
          this.$t("bSend")
        }}</v-btn>
      </v-card-title>
      <v-snackbar v-model="alertSaveIA" :timeout="3000" color="error">
        {{ $t("e1106") }}
      </v-snackbar>
      <v-snackbar v-model="alertHorasSaveIA" :timeout="3000" color="error">
        {{ $t("e1107") }}
      </v-snackbar>
    </template>
    <proyectoSelector
      :dialogProyectoSelector.sync="dialogProyectoSelector"
      :proyectoSelected.sync="proyectoSelected"
      :singleSelection="true"
      @cancel="dialogProyectoSelector = false"
      @save="saveProyectoSelector"
      class="elevation-2"
    />
  </div>
</template>
<script>
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { proyectoService } from "@/services/proyectos/proyecto.service";
import { tipoActividadService } from "@/services/mantenimiento/tipoActividades.service";
import { calendarioService } from "@/services/mantenimiento/calendario.service";
import proyectoSelector from "@/components/Selectores/ProyectoSelector";
import dialogAvisos from "@/components/Avisos/Dialog";

const DESAROLLO_PROYECTO_PRODUCTO_ID = 21
const VACACIONES_ID = 1
const FIESTAS_OFICIALES_ID = 2
const DIAS_FUTURE_ID = 13

export default {
  components: {
    proyectoSelector,
    dialogAvisos
  },
  data() {
    return {
      name: "ImputacionesActividad",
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

      headersSemanal: [
        {
          text: this.$t("hProjectCode"),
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
          width: "25%",
        },
        {
          text: this.$t("lActivity"),
          value: "actividad",
          align: "left",
          sortable: false,
          width: "20%",
        },
        { text: "L", value: "L", sortable: false, width: "%", align: "center" },
        { text: "M", value: "M", sortable: false, width: "%", align: "center" },
        { text: "X", value: "X", sortable: false, width: "%", align: "center" },
        { text: "J", value: "J", sortable: false, width: "%", align: "center" },
        { text: "V", value: "V", sortable: false, width: "%", align: "center" },
        { text: "S", value: "S", sortable: false, width: "%", align: "center" },
        { text: "D", value: "D", sortable: false, width: "%", align: "center" },
        {
          text: this.$t("hTotal"),
          value: "total",
          sortable: false,
          width: "2%",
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
      dialogProyectoSelector: false,
      proyectoSelected: null,
      iaRechazada: false,
      deleteEnabled: false,
      idProyectoInput: 0,
      proyectos: [],
      proyecto0: {},
      calendario: null,
      fechas: [],
      lTotal: 0,
      mTotal: 0,
      xTotal: 0,
      jTotal: 0,
      vTotal: 0,
      sTotal: 0,
      dTotal: 0,
      tTotal: 0,
      imputacionActividad: {},
      imputaciones: {},
      monthNames: [
        "enero",
        "febrero",
        "marzo",
        "abril",
        "mayo",
        "junio",
        "julio",
        "agosto",
        "septiembre",
        "octubre",
        "noviembre",
        "diciembre",
      ],
      user: {},
      selectedIA: {},
      alertSaveIA: false,
      alertHorasSaveIA: false,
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
    activitiesDisabled(item) {
      return (
          item.idTipoActividad === VACACIONES_ID ||
          item.idTipoActividad === FIESTAS_OFICIALES_ID ||
          item.idTipoActividad === DIAS_FUTURE_ID ||
          item.idProyecto === DESAROLLO_PROYECTO_PRODUCTO_ID
      );
    },
    getUserLoggedIn() {
      this.user = JSON.parse(this.$store.getters.user)
    },
    addRow(item) {
      this.rows.splice(
        this.rows.indexOf(item) + 1,
        0,
        this.addDefaultDayTime({ ...this.proyecto0 }, true)
      );
      this.deleteEnabled = true;
    },
    removeRow(item) {
      this.gestionAvisos(
        "question",
        this.$t("tDeleteImputation"),
        this.$t("lDeleteImputation"),
        true,
        true
      )
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
              if (result.isConfirmed && this.rows.length > 2) {
                this.rows.splice(this.rows.indexOf(item), 1);
              } else if (result.isConfirmed && this.rows.length === 2) {
                this.rows.splice(this.rows.indexOf(item), 1);
                this.deleteEnabled = false;
              } else if (result.isDismissed) {
                //TODO Revisar caso
              }
          });
    },
    setRowsList() {
      this.filas = this.rows;
      this.imputacionActividad.idCiaEmpleado = this.periodoImputaciones.idCiaEmpleado;
      this.imputacionActividad.fechaInicio = this.fechas[0];
      this.imputacionActividad.fechaFin = this.fechas[6];
      if (this.iaRechazada) {
        this.imputacionActividad.idEstado = 5;
      } else {
        this.imputacionActividad.idEstado = 2;
      }
      if (
        this.sumaColumnaL(this.filas) === 0 ||
        this.sumaColumnaM(this.filas) === 0 ||
        this.sumaColumnaX(this.filas) === 0 ||
        this.sumaColumnaJ(this.filas) === 0 ||
        this.sumaColumnaV(this.filas) === 0 ||
        this.sumaColumnaS(this.filas) === 0 ||
        this.sumaColumnaD(this.filas) === 0
      ) {
        this.imputacionActividad.idEstado = 1;
      }
      this.imputacionActividad.imputaciones = [];
      let imputacion = {};
      let horas = [];
      this.filas.forEach((row) => {
        imputacion = {};
        imputacion.idProyecto = row.idProyecto;
        imputacion.idTipoActividad = row.actividad.idTipoActividad;
        if (row.idEstado != 3 && this.iaRechazada) {
          row.idEstado = 5;
        }
        imputacion.idEstado = row.idEstado;
        imputacion.idImputacionProyecto = row.idImputacionProyecto;
        horas = [];
        horas.push(
          parseFloat(row.L.toString().replace(",", ".")),
          parseFloat(row.M.toString().replace(",", ".")),
          parseFloat(row.X.toString().replace(",", ".")),
          parseFloat(row.J.toString().replace(",", ".")),
          parseFloat(row.V.toString().replace(",", ".")),
          parseFloat(row.S.toString().replace(",", ".")),
          parseFloat(row.D.toString().replace(",", "."))
        );
        imputacion.horas = horas;
        this.imputacionActividad.imputaciones.push(imputacion);
      });
    },
    saveIA() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.rows.forEach((row) => {
        if (row.actividad === null) {
          this.alertSaveIA = true;
          row.actividadNull = true;
        }
      });
      if (
        this.sumaColumnaL(this.rows) > 24 ||
        this.sumaColumnaM(this.rows) > 24 ||
        this.sumaColumnaX(this.rows) > 24 ||
        this.sumaColumnaJ(this.rows) > 24 ||
        this.sumaColumnaV(this.rows) > 24 ||
        this.sumaColumnaS(this.rows) > 24 ||
        this.sumaColumnaD(this.rows) > 24
      ) {
        this.alertHorasSaveIA = true;
        return;
      }
      if (this.alertSaveIA) {
        return;
      }
      this.gestionAvisos(
        "warning",
        this.$t("tSendIA"),
        this.$t("lSendIA"),
        true, true
      )
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.setRowsList();
              imputacionesActividadService
                .saveIA(this.imputacionActividad, this.selectedIA.controlVista,userLogged)
                .then((result) => {
                  this.gestionAvisos(
                    "success",
                    this.$t("tSaveIA"),
                    this.$t("lSaveIA"),
                      false, false
                  );
                  if (this.selectedIA.controlVista == 1) {
                    this.$router.push("iasPasadas");
                  } else {
                    this.$router.push("administracion");
                  }
                })
                .catch((error) => {
                  this.gestionAvisos("error", this.$t("e1104"), this.$t("e1105"), false, false);
                });
            } else if (result.isDismissed) {

            }
          });
    },
    setIdProyectoInput(id) {
      this.idProyectoInput = id;
    },
    setProjectTextField(item) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.retrieveProjectInfo(item.idProyecto,userLogged).then(
        (result) => {
          if (result.data) {
            let date = new Date();
            let dateString =
              date.getFullYear() +
              "-" +
              date.getMonth() +
              1 +
              "-" +
              date.getDate();
            if ((result.data.proyecto.fechaGarantia === null &&
                result.data.proyecto.fechaFin >= dateString) ||
              result.data.proyecto.fechaGarantia >= dateString) {


              proyectoService.retrieveProjectInfo(result.data.proyecto.idProyecto,userLogged)
                .then((result) => {
                  result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo;
                  result.data.proyecto.actividad = this.proyecto0.activities[2];
                  result.data.proyecto.activities = [this.proyecto0.activities[2],];

                  if (result.data.proyecto.idCiaRT === this.user.idCiaEmpleado) {
                      result.data.proyecto.idEstado = 3;
                      this.rows.splice(
                        this.rows.indexOf(item),
                        1,
                        this.addDefaultDayTime(result.data.proyecto, true)
                      );
                  } else if (
                    result.data.proyecto.equiposTrabajo.some((elem) => {
                      return (
                        JSON.stringify(elem) === JSON.stringify(this.user)
                      );
                    })
                  ) {
                    result.data.proyecto.idEstado = 2;
                    this.rows.splice(
                      this.rows.indexOf(item),
                      1,
                      this.addDefaultDayTime(result.data.proyecto, true)
                    );
                  } else {
                    this.gestionAvisos(
                      "error",
                      this.$t("e1101"),
                      this.$t("e1102"),
                        false, false
                    );
                    item.idProyecto = this.idProyectoInput;
                  }
                  this.dialogProyectoSelector = false;
                });
            } else {
              this.gestionAvisos("error", this.$t("e1101"), this.$t("e1103"), false, false);
              item.idProyecto = this.idProyectoInput;
            }
          }
        },
        (reason) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("tErrorProject ") + " " +
              item.idProyecto + " " +
              this.$t("tErrordoesNotExistOrNotFound"),
              false,
              false
          );
          item.idProyecto = this.idProyectoInput;
        }
      );
    },
    errorProyectoNotFound(item) {
      this.gestionAvisos(
        "error",
        this.$t("tErrorAlert"),
        this.$t("tErrorProject ") + " " +
          item.idProyecto + " " +
          this.$t("tErrordoesNotExistOrNotFound"),
          false,
          false
      );
      item.idProyecto = this.idProyectoInput;
    },
    openProyectoSelector(item) {
      this.proyectoSelected = item;
      this.dialogProyectoSelector = true;
    },
    saveProyectoSelector(item) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.dialogProyectoSelector = false;
      proyectoService
        .retrieveProjectInfo(item[0].idProyecto,userLogged)
        .then((result) => {
          item[0].equiposTrabajo = result.data.equiposTrabajo;
          if (result.data.proyecto.idProyecto === 0) {
            item[0].actividad = null;
            item[0].activities = this.proyecto0.activities;
          } else {

            item[0].actividad = this.proyecto0.activities[2];
            item[0].activities = [this.proyecto0.activities[2]];
          }
          if (result.data.proyecto.idCiaRT === this.user.idCiaEmpleado) {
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
          this.gestionAvisos("error", this.$t("e1101"), this.$t("e1103"), false, false);
        });
    },
    addTextColor(item) {
      if (item.idEstado === 4) {
        item.textClass = "text-red";
      } else if (item.idEstado === 3) {
        item.textClass = "text-green";
      }
      return item;
    },
    addDefaultDayTime(item, horasDefault) {
      let horas = [];
      let colores = [];
      this.calendario.data.forEach((element) => {
        let index = this.fechas.indexOf(element.fechaCalendario);
        if (index != -1) {
          if (element.tipoJornada.nombre == "Jornada Reducida") {
            colores[index] = "input-number rounded yellow";
          } else if (element.tipoJornada.nombre == "Jornada Intensiva") {
            colores[index] = "input-number rounded green";
          } else {
            colores[index] = "input-number rounded";
          }
          if (element.idTipoDia === null) {
            horas[index] = 0;
          } else if (element.idTipoDia === 1) {
            colores[index] = "input-number rounded blue";
            horas[index] = element.tipoJornada.horas;
          } else if (element.idTipoDia === 2) {
            colores[index] = "input-number rounded red";
            horas[index] = element.tipoJornada.horas;
          }
        }
      });
      if (!horasDefault) {
        item.L = Number(horas[0])
          .toString()
          .replace(".", ",");
        item.M = Number(horas[1])
          .toString()
          .replace(".", ",");
        item.X = Number(horas[2])
          .toString()
          .replace(".", ",");
        item.J = Number(horas[3])
          .toString()
          .replace(".", ",");
        item.V = Number(horas[4])
          .toString()
          .replace(".", ",");
        item.S = Number(horas[5])
          .toString()
          .replace(".", ",");
        item.D = Number(horas[6])
          .toString()
          .replace(".", ",");
      } else {
        item.L = 0;
        item.M = 0;
        item.X = 0;
        item.J = 0;
        item.V = 0;
        item.S = 0;
        item.D = 0;
      }
      item.lClass = colores[0] || "input-number rounded";
      item.mClass = colores[1] || "input-number rounded";
      item.xClass = colores[2] || "input-number rounded";
      item.jClass = colores[3] || "input-number rounded";
      item.vClass = colores[4] || "input-number rounded";
      item.sClass = colores[5] || "input-number rounded grey";
      item.dClass = colores[6] || "input-number rounded grey";
      this.sumaFila(item);
      return item;
    },
    valueOr0(item) {
      item.L = item.L || 0;
      if (item.L > 24) item.L = 24;
      item.M = item.M || 0;
      if (item.M > 24) item.M = 24;
      item.X = item.X || 0;
      if (item.X > 24) item.X = 24;
      item.J = item.J || 0;
      if (item.J > 24) item.J = 24;
      item.V = item.V || 0;
      if (item.V > 24) item.V = 24;
      item.S = item.S || 0;
      if (item.S > 24) item.S = 24;
      item.D = item.D || 0;
      if (item.D > 24) item.D = 24;
      this.sumaFila(item);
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
      item.sumaFila =
        (parseFloat(item.L.toString().replace(",", ".")) || 0) +
        (parseFloat(item.M.toString().replace(",", ".")) || 0) +
        (parseFloat(item.X.toString().replace(",", ".")) || 0) +
        (parseFloat(item.J.toString().replace(",", ".")) || 0) +
        (parseFloat(item.V.toString().replace(",", ".")) || 0) +
        (parseFloat(item.S.toString().replace(",", ".")) || 0) +
        (parseFloat(item.D.toString().replace(",", ".")) || 0);
      item.sumaFila = (+Number(item.sumaFila).toFixed(2))
        .toString()
        .replace(".", ",");
      this.$forceUpdate();
      return item.sumaFila;
    },
    sumaColumnaL(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.L.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
    colorL(items) {
      let suma = parseFloat(
        this.sumaColumnaL(items)
          .toString()
          .replace(",", ".")
      );
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    sumaColumnaM(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.M.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
    colorM(items) {
      let suma = parseFloat(
        this.sumaColumnaM(items)
          .toString()
          .replace(",", ".")
      );
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    sumaColumnaX(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.X.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
    colorX(items) {
      let suma = parseFloat(
        this.sumaColumnaX(items)
          .toString()
          .replace(",", ".")
      );
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    sumaColumnaJ(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.J.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
    colorJ(items) {
      let suma = parseFloat(
        this.sumaColumnaJ(items)
          .toString()
          .replace(",", ".")
      );
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    sumaColumnaV(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.V.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
    colorV(items) {
      let suma = parseFloat(
        this.sumaColumnaV(items)
          .toString()
          .replace(",", ".")
      );
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    sumaColumnaS(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.S.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
    colorS(items) {
      let suma = parseFloat(
        this.sumaColumnaS(items)
          .toString()
          .replace(",", ".")
      );
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    sumaColumnaD(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.D.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
    colorD(items) {
      let suma = parseFloat(
        this.sumaColumnaD(items)
          .toString()
          .replace(",", ".")
      );
      if (suma > 24) {
        return "error";
      } else {
        return "primary";
      }
    },
    sumaColumnaT(items) {
      let suma = 0;
      items.forEach((item) => {
        suma += parseFloat(item.sumaFila.toString().replace(",", ".")) || 0;
      });
      return (+suma.toFixed(2)).toString().replace(".", ",");
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  watch: {
    selectedIA: function(periodoImputaciones) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.periodoImputaciones = periodoImputaciones;
      this.iaRechazada = periodoImputaciones.idEstadoImputacion === 4;
      Date.prototype.GetDaysOfWeek = function(actual) {
        let fechas = [];
        if (actual) {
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
        } else {
          fechas[0] = new Date(
            this.setDate(
              this.getDate() - this.getDay() + (this.getDay() == 0 ? -6 : 1) - 7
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
        }
        return fechas;
      };
      let fecha = new Date(periodoImputaciones.fechaInicio);
      this.fechas = fecha.GetDaysOfWeek(true);
      this.estadoIA = "Pendiente";
      this.rows = [];
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService
        .retrieveProjectInfo(0,userLogged)
        .then((result) => {
          this.proyecto0 = result.data.proyecto;
          this.proyecto0.idEstado = 2;
          this.proyecto0.actividad = null;
          tipoActividadService
            .retrieveActivities(true)
            .then((resultActivities) => {
              result.data.proyecto.activities = resultActivities.data;
              calendarioService
                .getCalendarByOfficeAndYear(
                  this.user.oficina.idOficina,
                  fecha.getFullYear()
                )
                .then((resultCalendario) => {
                  this.calendario = resultCalendario;
                  this.proyecto0 = this.addDefaultDayTime(this.proyecto0);
                  imputacionesActividadService
                    .getIAPorSemana(
                      periodoImputaciones.fechaInicio,
                      periodoImputaciones.fechaFin,
                      periodoImputaciones.idCiaEmpleado,
                      userLogged
                    )
                    .then((resultIA) => {
                      if (resultIA.data.length === 0) {
                        this.rows.push(
                          this.addDefaultDayTime({ ...this.proyecto0 }, true)
                        );
                        this.deleteEnabled = false;
                      } else {
                        this.estadoIA = resultIA.data.estadoImputacion.nombre;
                        resultIA.data.imputacionesProyectos.forEach((ia) => {
                          let proyecto = { ...ia.proyecto };
                          proyecto.actividad = ia.actividad;
                          if (proyecto.idProyecto === 0) {
                            proyecto.activities = resultActivities.data;
                          } else {
                            proyecto.activities = [resultActivities.data[2]];
                          }
                          proyecto.idImputacionProyecto =
                            ia.idImputacionProyecto;
                          proyecto.idEstado = ia.idEstadoImputacion;
                          if (periodoImputaciones.idEstadoImputacion === 4) {
                            proyecto = this.addTextColor(
                              this.addDefaultDayTime(proyecto, true)
                            );
                          } else {
                            proyecto = this.addDefaultDayTime(proyecto, true);
                          }
                          proyecto.L = ia.horas[6].toString().replace(".", ",");
                          proyecto.M = ia.horas[5].toString().replace(".", ",");
                          proyecto.X = ia.horas[4].toString().replace(".", ",");
                          proyecto.J = ia.horas[3].toString().replace(".", ",");
                          proyecto.V = ia.horas[2].toString().replace(".", ",");
                          proyecto.S = ia.horas[1].toString().replace(".", ",");
                          proyecto.D = ia.horas[0].toString().replace(".", ",");
                          proyecto.sumaFila = this.sumaFila(proyecto);
                          proyecto.idEstado =
                            ia.estadoImputacion.idEstadoImputacion;
                          this.rows.push({ ...proyecto });
                          if (this.rows.length >= 2) {
                            this.deleteEnabled = true;
                          }
                          this.$forceUpdate();
                        });
                      }
                    })
                    .catch((error) => {
                      //TODO Revisar excepción
                      this.rows.push(
                        this.addDefaultDayTime({ ...this.proyecto0 }, true)
                      );
                    });
                })
                .catch((error) => {
                  //TODO Revisar excepción
                });
            })
            .catch((error) => {
              //TODO Revisar excepción
            });
        })
        .catch((error) => {
          //TODO Revisar excepción
        });
    },
  },
  mounted() {
    this.getUserLoggedIn();
    this.selectedIA = this.$route.params;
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
