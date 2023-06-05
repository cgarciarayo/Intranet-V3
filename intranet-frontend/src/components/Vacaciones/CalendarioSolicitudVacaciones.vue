<template>
  <div>
    <LoadSpinner
      :dialogLoadSpinner.sync="dialogLoadSpinner"
      :message.sync="message"
      :progressColor.sync="progressColor"
    />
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

    <v-card color="background3" class="rounded-xl mt-5 mx-3" tile elevation="0">
      <v-row justify="start" v-if="flagSolicitudVacaciones"
        ><h2 class="ml-7 mt-4">{{ $t("lRequestHolidays") }}</h2></v-row
      >
      <v-row v-if="user" justify="start" class="mt-6"
        ><h3 class="ml-7 mt-3 autor__light">{{ user.idCiaEmpleado + " " }}</h3>
        <h3 class="mt-3 ml-2">
          {{
            this.user.nombre +
              " " +
              this.user.primerApellido +
              " " +
              this.user.segundoApellido
          }}
        </h3></v-row
      >

      <v-card-subtitle class="ma-4 mt-8">
        <v-row class="d-flex flex-row justify-space-between">
          <div class="mr-5">
            {{ $t("lDayValidateEnjoy") }}
            <span
              style="background-color:#05944F; border-radius: 3px; padding-left:19px; margin-left:5px"
            ></span>
          </div>
          <div class="mr-5">
            {{ $t("lDayRequest") }}
            <span
              style="background-color:#FAE743; border-radius: 3px; padding-left:19px; margin-left:5px"
            ></span>
          </div>
          <div class="mr-5">
            {{ $t("lDayFuture") }}
            <span
              style="background-color:#026FC1; border-radius: 3px;  padding-left:19px; margin-left:5px"
            ></span>
          </div>
          <div class="mr-5">
            {{ $t("lDayFestive") }}
            <span
              style="background-color:#F5207C; border-radius: 3px; padding-left:19px; margin-left:5px"
            ></span>
          </div>
          <div class="mr-5">
            {{ $t("lExpiration") }}
            <span
              style="background-color: #909090; border-radius: 3px; padding-left:19px; margin-left:5px"
            ></span>
          </div>
          <div v-if="flagValidacionVacaciones" class="mr-5">
            {{ $t("lDayOverlap") }}
            <span
              style="background-color:#09CBE3; border-radius: 3px; padding-left:19px; margin-left:5px"
            ></span>
          </div>
          <div v-if="flagValidacionVacaciones" class="mr-5">
            {{ $t("lDayRequestPartner") }}
            <span
              style="background-color: #FBBB61; border-radius: 3px; padding-left:19px; margin-left:5px"
            ></span>
          </div>
          <div class="mr-5" v-if="!isDark">
            {{ $t("lWorkingScheduleSpecial") }}
            <span
              style="background-color: #F3F7FB; border-radius: 3px; padding-left:19px; margin-left:5px"
            ></span>
          </div>
          <div class="mr-5" v-if="isDark">
            {{ $t("lWorkingScheduleSpecial") }}
            <span
              style="background-color: #123142; border-radius: 3px; padding-left:19px; margin-left:5px"
            ></span>
          </div>
        </v-row>
        <v-row v-if="flagSolicitudVacaciones" class="mr-5">
          <v-col class="text-center pa-3 e red--text">
            {{ this.$t("lMsgVacationRange") }}
          </v-col>
        </v-row>
      </v-card-subtitle>

      <v-card-text>
        <v-row>
          <v-col class="ma-5 mt-0">
            <Calendar
              :data-source="dataSourceCalendar"
              :language="$i18n.locale"
              :min-date="new Date(new Date().getFullYear() - yearMargin, 0, 1)"
              :max-date="
                new Date(new Date().getFullYear() + yearMargin, 11, 31)
              "
              :disabled-week-days="[0, 6]"
              render-style="custom"
              :custom-day-renderer="customDayRender"
              @click-day="clickDay"
              :calendar-key="calendarKey"
            >
            </Calendar>
          </v-col>
        </v-row>
      </v-card-text>

      <v-card-actions class="px-8 pb-8" v-if="flagSolicitudVacaciones">
        <v-row class="d-flex justificacion-botonera mr-3">
          <v-btn
            color="primary"
            class="mr-5"
            @click="saveVacationRequests(idCiaEmpleado)"
            >{{ $t("bSave") }}</v-btn
          >
          <v-btn
            :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }"
            @click="cancelCalendarSelection()"
            >{{ $t("bCancel") }}</v-btn
          >
        </v-row>
      </v-card-actions>
    </v-card>
  </div>
</template>
<script>
import Calendar from "v-year-calendar";
import { vacacionesService } from "@/services/vacaciones/vacaciones.service";
import LoadSpinner from "@/components/LoadSpinner";
import dialogAvisos from "@/components/Avisos/Dialog";

/* Constantes de calendario */
const DIA_CADUCIDAD = "Caducidad";
const DIA_FUTURE = "Dia Future";
const DIA_FESTIVO = "Dia Festivo";
const DIA_SELECCIONADO = "Seleccionado";

/* Constantes comunes */
const PAST = "Pasado";
const PRESENT = "Presnte";
const DAY_SELECTED = "Seleccionado";

const ESTADO_PENDIENTE = "Pendiente";
const ESTADO_RECHAZADA = "Rechazada";
const ESTADO_VALIDADA = "Validada";
const ESTADO_CANCELADA = "Cancelada";
const ESTADO_DISFRUTADA = "Disfrutada";
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente";

export default {
  name: "calendar",
  components: {
    Calendar,
    LoadSpinner,
    dialogAvisos,
  },
  props: {
    customDayRender: { Type: Function, required: true },
    dataSourceCalendar: { Type: Object, requiered: true },
    infoDays: { Type: Object },
    fechaCaducidad: { Type: Date },
    idCiaEmpleado: { Type: Number },
    calendarKey: { Type: Number },
    user: { Type: Object },
    yearMargin: { Type: Number },
    flagSolicitudVacaciones: { Type: Boolean },
    flagValidacionVacaciones: { Type: Boolean },
  },
  data() {
    return {
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      labelTextArea: "",
      flagTextArea: false,
      textAreaValidation: "",
      isPersistent: false,
      buttonAccpetOrReject: false,

      selectedDatesList: [],
      calendarItemsList: [],

      estadosVacaciones: {
        pendientePL: {
          id: 10,
          descripcion: "Pendiente Validacion Pl",
          estado: ESTADO_PENDIENTE,
          color: "#AED6F1",
        },
        pendienteManager: {
          id: 11,
          descripcion: "Pendiente Validacion Manager",
          estado: ESTADO_PENDIENTE,
          color: "#AED6F1",
        },
        pendienteRRHH: {
          id: 12,
          descripcion: "Pendiente Validacion RRHH",
          estado: ESTADO_PENDIENTE,
          color: "#AED6F1",
        },
        rechazadaPL: {
          id: 13,
          descripcion: "Rechazada por Pl",
          estado: ESTADO_RECHAZADA,
          color: "#F5B7B1",
        },
        rechazadaManager: {
          id: 14,
          descripcion: "Rechazada por Manager",
          estado: ESTADO_RECHAZADA,
          color: "#F5B7B1",
        },
        rechazadaRRHH: {
          id: 15,
          descripcion: "Rechazada por RRHH",
          estado: ESTADO_RECHAZADA,
          color: "#F5B7B1",
        },
        validada: {
          id: 16,
          descripcion: "Validada",
          estado: ESTADO_VALIDADA,
          color: "#7DCEA0",
        },
        cancelada: {
          id: 17,
          descripcion: "Cancelada",
          estado: ESTADO_CANCELADA,
          color: "#C44437",
        },
        disfrutada: {
          id: 18,
          descripcion: "Disfrutada",
          estado: ESTADO_DISFRUTADA,
          color: "#F0F081",
        },
        disfrutadaPendiente: {
          id: 19,
          descripcion: "Disfrutada pendiente de validacion",
          estado: ESTADO_DISFRUTADA_PENDIENTE,
          color: "#A5CE53",
        },
      },

      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",
    };
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;

      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },

    clickDay(event) {
      let date = new Date(event.date);
      let isDateSelected =
        this.selectedDatesList.find(
          (item) => item.setHours(0) === date.setHours(0)
        ) !== undefined;
      let dataSourceItem = {
        startDate: date,
        endDate: date,
        name: DIA_SELECCIONADO,
      };

      // Solo se guardan los dias si se han actualizado los contadores correctamente
      if (this.updateCounters(date, !isDateSelected)) {
        if (!isDateSelected) {
          // Operacion de SELECCION
          this.selectedDatesList.push(date);
          this.dataSourceCalendar.push(dataSourceItem);
        } else {
          // Operacion de DESELECCION
          this.selectedDatesList.splice(
            this.selectedDatesList.findIndex(
              (item) => item.setHours(0) === date.setHours(0)
            ),
            1
          );
          this.dataSourceCalendar.splice(
            this.dataSourceCalendar.findIndex(
              (item) =>
                item.name === DIA_SELECCIONADO &&
                item.startDate.setHours(0) === date.setHours(0)
            ),
            1
          );
        }
      }
      /* Compruebo si el primer días seleccionado es a pasado o a futuro para impedir que se seleccionen días a pasado y a futuro en la misma solicitud */
      if (this.selectedDatesList.length === 1) {
        this.isFirstDaySelectedPast(date);
      }

      if (this.selectedDatesList.length === 0) {
        globalThis.isDaySelectedPast = undefined;
      }
    },
    updateCounters(selectedDate, isSubtraction) {
      let daysConsumedBeforeExpiration = this.selectedDatesList.filter(
        (item) => item.setHours(0) <= this.fechaCaducidad.setHours(0)
      ).length;
      let count = isSubtraction ? -1 : 1;

      /* OPERACION DE SELECCION, RESTA DE CONTADORES*/
      if (count < 0) {
        if (selectedDate.setHours(0) > this.fechaCaducidad.setHours(0)) {
          // Dia seleccionado es POSTERIOR a la fecha de caducidad
          if (this.infoDays.diasVacacionesPasadoCaducan) {
            // Dias a pasado SI caducan
            if (this.infoDays.diasVacacionesSobreEsfuerzo > 0) {
              // SI quedan dias de sobreesfuerzo
              this.infoDays.diasVacacionesSobreEsfuerzo += count;
              return true;
            } else if (this.infoDays.diasVacacionesPresente > 0) {
              // SI quedan dias pendientes PRESENTE
              this.infoDays.diasVacacionesPresente += count;
              return true;
            } else {
              // NO quedan dias pendientes PRESENTE
              this.gestionAvisos(
                "error",
                this.$t("tErrorAlert"),
                this.$t("e1253") +
                  " " +
                  this.fechaCaducidad.toLocaleDateString(
                    this.$t("lDateStringFormat").toString()
                  ),
                false,
                false
              );
              return false;
            }
          } else {
            // Dias a pasado NO caducan
            if (this.infoDays.diasVacacionesPasado > 0) {
              // SI quedan dias pendientes PASADO
              this.infoDays.diasVacacionesPasado += count;
              return true;
            } else if (this.infoDays.diasVacacionesSobreEsfuerzo > 0) {
              // SI quedan dias de sobreesfuerzo
              this.infoDays.diasVacacionesSobreEsfuerzo += count;
              return true;
            } else if (this.infoDays.diasVacacionesPresente > 0) {
              // SI quedan dias pendientes PRESENTE
              this.infoDays.diasVacacionesPresente += count;
              return true;
            } else {
              // NO quedan dias pendientes PRESENTE
              this.gestionAvisos(
                "error",
                this.$t("tErrorAlert"),
                this.$t("e1249"),
                false,
                false
              );
              return false;
            }
          }
        } else {
          // Dia seleccionado es ANTERIOR o IGUAL a la fecha de caducidad
          if (this.infoDays.diasVacacionesPasado > 0) {
            // SI quedan dias pendientes PASADO
            this.infoDays.diasVacacionesPasado += count;
            return true;
          } else if (this.infoDays.diasVacacionesSobreEsfuerzo > 0) {
            // SI quedan dias de sobreesfuerzo
            this.infoDays.diasVacacionesSobreEsfuerzo += count;
            return true;
          } else if (this.infoDays.diasVacacionesPresente > 0) {
            // SI quedan dias pendientes PRESENTE
            this.infoDays.diasVacacionesPresente += count;
            return true;
          } else {
            // NO quedan dias pendientes PRESENTE
            this.gestionAvisos(
              "error",
              this.$t("tErrorAlert"),
              this.$t("e1249"),
              false,
              false
            );
            return false;
          }
        }
      } else if (count > 0) {
      /* OPERACION DE DESELECCION, SUMA DE CONTADORES*/
        if (selectedDate.setHours(0) > this.fechaCaducidad.setHours(0)) {
          // Dia deseleccionado es POSTERIOR a la fecha de caducidad
          if (this.infoDays.diasVacacionesPasadoCaducan) {
            // Dias a pasado SI caducan
            if (
              this.infoDays.diasVacacionesPresenteTotal >
              this.infoDays.diasVacacionesPresente
            ) {
              // NO se ha llegado al máximo de dias a PRESENTE
              this.infoDays.diasVacacionesPresente += count;
              return true;
            } else {
              this.infoDays.diasVacacionesSobreEsfuerzo += count;
              return true;
            }
          } else {
            // Dias a pasado NO caducan
            if (
              this.infoDays.diasVacacionesPasadoTotal >
              this.infoDays.diasVacacionesPasado
            ) {
              // NO se ha llegado al maximo de dias a pasado
              this.infoDays.diasVacacionesPasado += count;
              return true;
            } else if (
              this.infoDays.diasVacacionesPresenteTotal >
              this.infoDays.diasVacacionesPresente
            ) {
              // NO se ha llegado al máximo de dias a PRESENTE
              this.infoDays.diasVacacionesPresente += count;
              return true;
            } else {
              // SI se ha llegado al maximo de dias a pasado
              this.infoDays.diasVacacionesSobreEsfuerzo += count;
              return true;
            }
          }
        } else {
          // Dia deseleccionado es ANTERIOR o IGUAL a la fecha de caducidad
          if (
            this.infoDays.diasVacacionesPasadoTotal >=
            daysConsumedBeforeExpiration
          ) {
            // NO se han consumido todos los dias PASADO que pueden usarse como PASADO
            this.diasVacacionesPasado += count;
            return true;
          }
          // SI se han consumido todos los dias PASADO que pueden usarse como PASADO
          else if (
            this.infoDays.diasVacacionesPresenteTotal >
            this.infoDays.diasVacacionesPresente
          ) {
            // NO se ha llegado al máximo de dias a PRESENTE
            this.infoDays.diasVacacionesPresente += count;
            return true;
          } else {
            this.infoDays.diasVacacionesSobreEsfuerzo += count;
            return true;
          }
        }
      } else return false;
    },
    isFirstDaySelectedPast(daySelected) {
      let today = new Date();

      globalThis.isDaySelectedPast = daySelected <= today;
    },

    cancelCalendarSelection() {
      this.selectedDatesList = [];
      this.updateParent();
    }, //Metodo que cancela la solicitud de vacaciones
    saveVacationRequests(idCiaEmpleado) {
      if (this.selectedDatesList.length === 0) return;
      this.dialogLoadSpinner = true;
      this.message = "Procesando solicitud de vacaciones";
      vacacionesService
        .saveVacationRequests(this.selectedDatesList, idCiaEmpleado)
        .then(() => {
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lRegisterAlert"),
            false,
            false
          );
          this.selectedDatesList = [];
          this.dialogLoadSpinner = false;
          this.updateParent(); //this.isCalendarLoaded = false
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
          this.selectedDatesList = [];
          this.dialogLoadSpinner = false;
          this.updateParent(); //this.isCalendarLoaded = false
        });
    }, //Metodo que guarda la solicitud de vacaciones

    getUserIdCia() {
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado;
    },
    updateParent() {
      this.$emit("dataFromCalendar", false, this.selectedDatesList);
    },
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
};
</script>
