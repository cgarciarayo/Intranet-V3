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
    >
    </dialog-avisos>

    <cabecera-solicitud-vacaciones
      class="my-10"
      :info-vacaciones="infoHolidays ? infoHolidays : ''"
      :add-request-function="!isCalendarLoaded ? loadVacationCalendar : null"
      :page-title="pageTitle"
      :fecha-caducidad="this.fechaCaducidad"
      :flag-show-button="showButton"
    ></cabecera-solicitud-vacaciones>
    <componente-tabla
      ref="componenteTabla"
      class="mb-8"
      :flag-search-by-state="true"
      :flag-historial-solicitudes-vacaciones="true"
      :elements="dataTable"
      :headers="headers"
      :searchFunction="searchVacations"
      :itemsEstadoVacaciones="estadosArray"
      :call-delete="cancelVacationRequestDialog"
      :flag-title="true"
      :card-title="this.$t('lRecordHolidays')"
      :flag-historial-vacaciones="true"
    >
    </componente-tabla>
    <v-row ref="rowCalendar">
      <v-col cols="12">
        <CalendarioSolicitudVacaciones
          :key="calendarKey"
          :user="user"
          :id="!isDark ? 'calendarLight' : 'calendarDark'"
          @dataFromCalendar="updateParentWidthChildrenData"
          v-show="isCalendarLoaded"
          :custom-day-render="themeRendererFuntion"
          :data-source-calendar="this.dataSourceCalendar"
          :info-days="infoDias"
          :fecha-caducidad="this.fechaCaducidad"
          :id-cia-empleado="this.idCiaEmpleado"
          :year-margin="1"
          :flag-solicitud-vacaciones="true"
        >
        </CalendarioSolicitudVacaciones>
      </v-col>
    </v-row>
  </div>
</template>

<script>
import { vacacionesService } from "@/services/vacaciones/vacaciones.service";
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import LoadSpinner from "@/components/LoadSpinner";
import DialogAvisos from "@/components/Avisos/Dialog";
import cabeceraSolicitudVacaciones from "../../components/Vacaciones/CabeceraSolicitudVacaciones.vue";
import ComponenteTabla from "@/components/ComponenteTabla";
import CalendarioSolicitudVacaciones from "@/components/Vacaciones/CalendarioSolicitudVacaciones";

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
const ESTADO_PENDIENTE_PL = "Pendiente PL";
const ESTADO_PENDIENTE_MANAGER = "Pendiente Manager";
const ESTADO_PENDIENTE_RRHH = "Pendiente RRHH";
const ESTADO_RECHAZADA_PL = "Rechazada PL";
const ESTADO_RECHAZADA_MANAGER = "Rechazada Manager";
const ESTADO_RECHAZADA_RRHH = "Rechazada RRHH";
const ESTADO_VALIDADA = "Validada";
const ESTADO_CANCELADA = "Cancelada";
const ESTADO_DISFRUTADA = "Disfrutada";
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente";

export default {
  name: "solicitudVacaciones",
  components: {
    //Calendar,
    LoadSpinner,
    cabeceraSolicitudVacaciones,
    ComponenteTabla,
    CalendarioSolicitudVacaciones,
    DialogAvisos,
  },
  data() {
    return {
      calendarKey: 0,
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      selectEstadoVacaciones: "",
      showButton: true,
      dialogLoadSpinner: false,
      selectedId: [],
      selectedEmpleados: [],
      empleadoAdmin: false,
      idCiaEmpleado: -1,
      message: null,
      progressColor: "blue",
      isCalendarLoaded: false,
      avisoNotificacion: false,
      isVacationRequestListLoaded: false,
      vacationRequestsList: [],
      dataTable: [],
      calendarItemsList: [],
      selectedDatesList: [],
      dataSourceCalendar: [],
      globalCalendarItemsList: [],
      fechaCaducidad: null,
      diasVacacionesPasado: -1,
      diasVacacionesPasadoTotal: -1,
      diasVacacionesPasadoCaducan: true,
      diasVacacionesPresente: -1,
      diasVacacionesPresenteTotal: -1,
      diasVacacionesSobreEsfuerzo: -1,
      diasVacacionesSobreEsfuerzoTotal: -1,
      diasVacacionesTotal: -1,
      infoDias: {},
      currentYear: null,
      search: "",
      selectEstado: "",
      // Array de estadosfg
      estadosArray: [
        ESTADO_CANCELADA,
        ESTADO_DISFRUTADA,
        ESTADO_DISFRUTADA_PENDIENTE,
        ESTADO_PENDIENTE_MANAGER,
        ESTADO_PENDIENTE_PL,
        ESTADO_PENDIENTE_RRHH,
        ESTADO_RECHAZADA_MANAGER,
        ESTADO_RECHAZADA_PL,
        ESTADO_RECHAZADA_RRHH,
        ESTADO_VALIDADA,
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
      headers: [
        {
          text: this.$t("lJoiningDateVacationRequest"),
          value: "solicitudesVacaciones.fechaAlta",
          width: "20%",
          class: "headerTableColor",
        },
        {
          text: this.$t("lNumPeriod"),
          value: "periodosVacaciones",
          align: "left",
          width: "20%",
          class: "headerTableColor",
        },
        {
          text: this.$t("lNumDaysHolidays"),
          value: "diasTotalesPeriodo",
          width: "10%",
          class: "headerTableColor",
        },
        {
          text: this.$t("lState"),
          value: "solicitudesVacaciones.estadoVacaciones",
          width: "15%",
          class: "headerTableColor",
        },
        {
          text: this.$t("lActions"),
          value: "actions",
          filterable: false,
          width: "5%",
          class: "headerTableColor",
        },
      ],
      user: {},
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

    //Metodos de este script
    updateParentWidthChildrenData(v1, v2) {
      this.showButton = true;
      this.isCalendarLoaded = v1;
      this.selectedDatesList = v2;
      this.fetchVacationRequests(this.idCiaEmpleado);
      this.fetchUserVacationData(this.idCiaEmpleado);
      this.fetchVacationCalendar(this.idCiaEmpleado);
    },
    searchVacations() {
      // Activamos el LoadSpinner
      this.message = this.$t("lPerformingSearch");
      this.getDatosFromCabecera();
      if (this.selectEstado === "Pendiente PL") this.idEstadoVacaciones = 10;
      if (this.selectEstado === "Pendiente Manager")
        this.idEstadoVacaciones = 11;
      if (this.selectEstado === "Pendiente RRHH") this.idEstadoVacaciones = 12;
      if (this.selectEstado === "Rechazada PL") this.idEstadoVacaciones = 13;
      if (this.selectEstado === "Rechazada Manager")
        this.idEstadoVacaciones = 14;
      if (this.selectEstado === "Rechazada RRHH") this.idEstadoVacaciones = 15;
      if (this.selectEstado === "Validada") this.idEstadoVacaciones = 16;
      if (this.selectEstado === "Cancelada") this.idEstadoVacaciones = 17;
      if (this.selectEstado === "Disfrutada") this.idEstadoVacaciones = 18;
      if (this.selectEstado === "Disfrutada/Pendiente")
        this.idEstadoVacaciones = 19;
      if (this.selectEstado === "") this.idEstadoVacaciones == null;
      if (typeof this.selectEstado === "undefined")
        this.selectEstadoVacaciones === "";
      this.dialogLoadSpinner = true;
      if (this.selectEstado !== "undefined") {
        vacacionesService
          .getVacationRequestEstado(this.idCiaEmpleado, this.idEstadoVacaciones)
          .then((response) => {
            try {
              this.vacationRequestsList = [];
              this.vacationRequestsList = response.data;
              this.calculateDays();
              this.isVacationRequestListLoaded = true;
              this.dialogLoadSpinner = false;
            } catch (e) {
              console.log(e);
            }
          })
          .catch((error) => {
            console.log(error);
            this.gestionAvisos(
              "error",
              this.$t("tErrorAlert"),
              this.$t("e" + error.response.headers["errorKey"]),
              false,
              false
            );
          });
      }
      if (this.selectEstado === null) {
        vacacionesService
          .getVacationRequest(this.idCiaEmpleado)
          .then((response) => {
            try {
              this.vacationRequestsList = [];
              this.vacationRequestsList = response.data;
              this.calculateDays();
              this.isVacationRequestListLoaded = true;
              this.dialogLoadSpinner = false;
            } catch (e) {
              console.log(e);
            }
          })
          .catch((error) => {
            console.log(error);
            this.gestionAvisos(
              "error",
              this.$t("tErrorAlert"),
              this.$t("e" + error.response.headers["errorKey"]),
              false,
              false
            );
          });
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
          if (this.diasVacacionesPasadoCaducan) {
            // Dias a pasado SI caducan
            if (this.diasVacacionesSobreEsfuerzo > 0) {
              // SI quedan dias de sobreesfuerzo
              this.diasVacacionesSobreEsfuerzo += count;
              return true;
            } else if (this.diasVacacionesPresente > 0) {
              // SI quedan dias pendientes PRESENTE
              this.diasVacacionesPresente += count;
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
            if (this.diasVacacionesPasado > 0) {
              // SI quedan dias pendientes PASADO
              this.diasVacacionesPasado += count;
              return true;
            } else if (this.diasVacacionesSobreEsfuerzo > 0) {
              // SI quedan dias de sobreesfuerzo
              this.diasVacacionesSobreEsfuerzo += count;
              return true;
            } else if (this.diasVacacionesPresente > 0) {
              // SI quedan dias pendientes PRESENTE
              this.diasVacacionesPresente += count;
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
          if (this.diasVacacionesPasado > 0) {
            // SI quedan dias pendientes PASADO
            this.diasVacacionesPasado += count;
            return true;
          } else if (this.diasVacacionesSobreEsfuerzo > 0) {
            // SI quedan dias de sobreesfuerzo
            this.diasVacacionesSobreEsfuerzo += count;
            return true;
          } else if (this.diasVacacionesPresente > 0) {
            // SI quedan dias pendientes PRESENTE
            this.diasVacacionesPresente += count;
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
          if (this.diasVacacionesPasadoCaducan) {
            // Dias a pasado SI caducan
            if (
              this.diasVacacionesPresenteTotal > this.diasVacacionesPresente
            ) {
              // NO se ha llegado al máximo de dias a PRESENTE
              this.diasVacacionesPresente += count;
              return true;
            } else {
              this.diasVacacionesSobreEsfuerzo += count;
              return true;
            }
          } else {
            // Dias a pasado NO caducan
            if (this.diasVacacionesPasadoTotal > this.diasVacacionesPasado) {
              // NO se ha llegado al maximo de dias a pasado
              this.diasVacacionesPasado += count;
              return true;
            } else if (
              this.diasVacacionesPresenteTotal > this.diasVacacionesPresente
            ) {
              // NO se ha llegado al máximo de dias a PRESENTE
              this.diasVacacionesPresente += count;
              return true;
            } else {
              // SI se ha llegado al maximo de dias a pasado
              this.diasVacacionesSobreEsfuerzo += count;
              return true;
            }
          }
        } else {
          // Dia deseleccionado es ANTERIOR o IGUAL a la fecha de caducidad
          if (this.diasVacacionesPasadoTotal >= daysConsumedBeforeExpiration) {
            // NO se han consumido todos los dias PASADO que pueden usarse como PASADO
            this.diasVacacionesPasado += count;
            return true;
          }
          // SI se han consumido todos los dias PASADO que pueden usarse como PASADO
          else if (
            this.diasVacacionesPresenteTotal > this.diasVacacionesPresente
          ) {
            // NO se ha llegado al máximo de dias a PRESENTE
            this.diasVacacionesPresente += count;
            return true;
          } else {
            this.diasVacacionesSobreEsfuerzo += count;
            return true;
          }
        }
      } else return false;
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
    //Metodo para mostrar aviso de cancelacion de solicitud de vacaciones
    cancelVacationRequestDialog(item) {
      this.gestionAvisos(
        "question",
        this.$t("tCancelRequest"),
        this.$t("lCancelRequest"),
        true,
        true
      );
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          this.cancelVacationRequest(
            item.solicitudesVacaciones.idSolicitudVacaciones,
            this.idCiaEmpleado
          );
        } else if (result.isDismissed) {
          this.closeDelete();
        }
      });
    },
    //Metodo que cancela las vacaciones
    cancelVacationRequest(idSolicitudVacaciones, idCiaEmpleado) {
      this.dialogLoadSpinner = true;
      this.message = "Procesando cancelación de vacaciones";
      vacacionesService
        .cancelVacationRequest(idSolicitudVacaciones, idCiaEmpleado)
        .then(() => {
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lDeactivateAlert"),
            false,
            false
          );
          this.fetchVacationRequests(idCiaEmpleado);
          this.fetchUserVacationData(idCiaEmpleado);
          this.fetchVacationCalendar(idCiaEmpleado);
          this.dialogLoadSpinner = false;
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
          this.fetchVacationRequests(idCiaEmpleado);
          this.fetchUserVacationData(idCiaEmpleado);
          this.fetchVacationCalendar(idCiaEmpleado);
          this.dialogLoadSpinner = false;
        });
    },
    loadVacationCalendar() {
      this.showButton = false;
      this.isCalendarLoaded = false;
      this.selectedDatesList = [];
      this.dataSourceCalendar = [];

      //document.body.scrollIntoView({ behavior: 'smooth', inline: 'end', block: 'end' });

      this.vacationRequestsList.forEach((vacationRequest) => {
        this.dataSourceCalendar = this.dataSourceCalendar.concat(
          vacationRequest.periodosVacaciones.map((periodo) => {
            return {
              startDate: new Date(periodo.fechaInicio),
              endDate: new Date(periodo.fechaFin),
              name:
                vacationRequest.solicitudesVacaciones.estadoVacaciones.estado,
            };
          })
        );
      });

      this.dataSourceCalendar = this.dataSourceCalendar.concat(
        this.globalCalendarItemsList.map((calendarItem) => {
          return {
            startDate: new Date(calendarItem.first),
            endDate: new Date(calendarItem.first),
            name: calendarItem.second,
          };
        })
      );

      this.isCalendarLoaded = true;
      let options = { duration: 2000 };
      if (this.$refs.componenteTabla.historial) {
        this.$vuetify.goTo(1200, options);
      } else {
        this.$vuetify.goTo(450, options);
      }
    },
    updateVacationCalendar() {
      this.selectedDatesList = [];
      this.dataSourceCalendar = [];

      this.vacationRequestsList.forEach((vacationRequest) => {
        this.dataSourceCalendar = this.dataSourceCalendar.concat(
          vacationRequest.periodosVacaciones.map((periodo) => {
            return {
              startDate: new Date(periodo.fechaInicio),
              endDate: new Date(periodo.fechaFin),
              name:
                vacationRequest.solicitudesVacaciones.estadoVacaciones.estado,
            };
          })
        );
      });

      this.dataSourceCalendar = this.dataSourceCalendar.concat(
        this.calendarItemsList.map((calendarItem) => {
          return {
            startDate: new Date(calendarItem.first),
            endDate: new Date(calendarItem.first),
            name: calendarItem.second,
          };
        })
      );
    },
    calculateWorkdaysBetweenDates(startDate, endDate) {
      let specialDaysInRange = this.dataSourceCalendar.filter(
        (item) =>
          (item.name === DIA_FUTURE || item.name === DIA_FESTIVO) &&
          startDate.setHours(0) <= item.endDate.setHours(0) &&
            endDate.setHours(0) >= item.startDate.setHours(0)
      ).length;
      let daysBetweenDateAndToday =
        Math.round(
          (endDate.setHours(0) - startDate.setHours(0)) / (1000 * 60 * 60 * 24)
        ) + 1;
      let weekendDays = 0;

      let datePointer = new Date(startDate);
      while (datePointer.setHours(0) <= endDate.setHours(0)) {
        if (datePointer.getDay() === 0 || datePointer.getDay() === 6) {
          weekendDays++;
        }
        datePointer.setDate(datePointer.getDate() + 1);
      }
      return daysBetweenDateAndToday - (specialDaysInRange + weekendDays);
    },

    customDayRendererLight: function(element, date) {
      let today = new Date();
      let isWeekend = date.getDay() === 0 || date.getDay() === 6;
      let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7;
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(
        date,
        today
      );

      let eventsList = this.dataSourceCalendar.filter(
        (item) =>
          new Date(item.startDate).setHours(0) <= new Date(date).setHours(0) &&
          new Date(date).setHours(0) <= new Date(item.endDate).setHours(0)
      );

      element.style.color = "#000000";

      if (intensiveWorkingDay) {
        element.parentElement.style.backgroundColor = "#F3F7FB";
      }

      for (let i = 0; i < eventsList.length; i++) {
        let dataSourceItem = eventsList[i];

        if (dataSourceItem.name === ESTADO_PENDIENTE) {
          element.parentElement.style.backgroundColor =
            "rgb(255, 241, 118, 0.1)";
          element.style.color = "#FAE743";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (
          dataSourceItem.name === ESTADO_DISFRUTADA ||
          dataSourceItem.name === ESTADO_VALIDADA ||
          dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE
        ) {
          element.parentElement.style.backgroundColor = "rgb(5, 148, 79, 0.1)";
          element.style.color = "#05944F";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (dataSourceItem.name === DIA_FESTIVO) {
          element.parentElement.style.backgroundColor =
            "rgb(245, 32, 124, 0.1)";
          element.style.color = "#F5207C";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = "rgb(2, 111, 193,0.12)";
          element.style.color = "#026fc1";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (dataSourceItem.name === DIA_CADUCIDAD) {
          element.parentElement.style.backgroundColor = "#909090";
          element.parentElement.style.color = "#000000";
          element.className = "bold";
        }
        if (dataSourceItem.name === DIA_SELECCIONADO) {
          element.style.backgroundColor = "#9E9E9E";
        }
      }

      if (isWeekend) {
        //element.style.color = 'red'
        element.style.backgroundColor = "rgb(196, 196, 196, 0.1)";
      }

      if (workdayDaysBetweenToday > 10) {
        element.parentElement.className = "day disabled";
      }

      if (globalThis.isDaySelectedPast) {
        if (date > today) {
          element.parentElement.className = "day disabled";
        }
      }

      if (globalThis.isDaySelectedPast === false) {
        if (date <= today) {
          element.parentElement.className = "day disabled";
        }
      }
    },
    customDayRendererDark: function(element, date) {
      let today = new Date();
      let isWeekend = date.getDay() === 0 || date.getDay() === 6;
      let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7;
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(
        date,
        today
      );

      let eventsList = this.dataSourceCalendar.filter(
        (item) =>
          new Date(item.startDate).setHours(0) <= new Date(date).setHours(0) &&
          new Date(date).setHours(0) <= new Date(item.endDate).setHours(0)
      );

      element.style.color = "#ffffff";

      if (intensiveWorkingDay) {
        element.style.backgroundColor = "#123142";
      }

      for (let i = 0; i < eventsList.length; i++) {
        let dataSourceItem = eventsList[i];

        if (dataSourceItem.name === ESTADO_PENDIENTE) {
          element.parentElement.style.backgroundColor =
            "rgb(255, 241, 118, 0.1)";
          element.style.color = "#FAE743";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (
          dataSourceItem.name === ESTADO_DISFRUTADA ||
          dataSourceItem.name === ESTADO_VALIDADA ||
          dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE
        ) {
          element.parentElement.style.backgroundColor = "rgb(5, 148, 79, 0.4)";
          element.style.color = "#97C04C";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (dataSourceItem.name === DIA_FESTIVO) {
          element.parentElement.style.backgroundColor =
            "rgb(245, 32, 124, 0.4)";
          element.style.color = "rgb(245, 32, 124)";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = "rgb(2, 140, 245, 0.4)";
          element.style.color = "#C2E5FF";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (dataSourceItem.name === DIA_CADUCIDAD) {
          element.parentElement.style.backgroundColor = "#909090";
          element.parentElement.style.color = "#000000";
          element.className = "bold";
        }
        if (dataSourceItem.name === DIA_SELECCIONADO) {
          element.parentElement.style.backgroundColor = "#9E9E9E";
        }
      }

      if (isWeekend) {
        //element.style.color = 'red'
        element.style.backgroundColor = "#0A1A26";
      }

      if (workdayDaysBetweenToday > 10) {
        element.parentElement.className = "day disabled";
      }

      if (globalThis.isDaySelectedPast) {
        if (date > today) {
          element.parentElement.className = "day disabled";
        }
      }

      if (globalThis.isDaySelectedPast === false) {
        if (date <= today) {
          element.parentElement.className = "day disabled";
        }
      }
    },
    calculateDays() {
      this.dataTable = [];

      for (let i = 0; i < this.vacationRequestsList.length; i++) {
        let diasPeriodo = 0;
        let object = this.vacationRequestsList[i];
        for (
          let j = 0;
          j < this.vacationRequestsList[i].periodosVacaciones.length;
          j++
        ) {
          let fechaInicio = new Date(
            this.vacationRequestsList[i].periodosVacaciones[j].fechaInicio
          );
          let fechaFin = new Date(
            this.vacationRequestsList[i].periodosVacaciones[j].fechaFin
          );
          let diferenciaTiempo = fechaFin - fechaInicio;
          let diferenciaDias = diferenciaTiempo / (1000 * 60 * 60 * 24) + 1;
          diasPeriodo += diferenciaDias;
        }
        object["diasTotalesPeriodo"] = diasPeriodo;
        this.dataTable.push(object);
      }
    },
    getAdminUser() {
      this.empleadoAdmin = JSON.parse(this.$store.getters.user).roles.filter(
        (role) => role.nombre === "ROLE_ADMIN"
      )
        ? true
        : null;
    },
    cancelCalendarSelection() {
      this.isCalendarLoaded = false;
      this.selectedDatesList = [];

      this.diasVacacionesPasado = this.diasVacacionesPasadoTotal;
      this.diasVacacionesPresente = this.diasVacacionesPresenteTotal;
      this.diasVacacionesSobreEsfuerzo = this.diasVacacionesSobreEsfuerzoTotal;
    },
    getUserIdCia() {
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado;
      this.user = JSON.parse(this.$store.getters.user);
    },
    fetchVacationRequests(idCiaEmpleado) {
      vacacionesService
        .getVacationRequest(idCiaEmpleado)
        .then((response) => {
          try {
            this.vacationRequestsList = response.data;
            this.calculateDays();
            this.isVacationRequestListLoaded = true;
          } catch (e) {
            console.log(e);
          }
        })
        .catch((error) => {
          console.log(error);
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    fetchUserVacationData(idCiaEmpleado) {
      empleadosService
        .getEmployeesByIdCia(idCiaEmpleado)
        .then((response) => {
          this.diasVacacionesPasado = response.data.diasVacacionesPasado;
          this.diasVacacionesPresente = response.data.diasVacacionesPresente;
          this.diasVacacionesSobreEsfuerzo = response.data.diasSobreesfuerzo;
          this.diasVacacionesTotal = response.data.diasVacacionesTotal;
          this.diasVacacionesPasadoTotal = response.data.diasVacacionesPasado;
          this.diasVacacionesPresenteTotal =
            response.data.diasVacacionesPresente;
          this.diasVacacionesSobreEsfuerzoTotal =
            response.data.diasSobreesfuerzo;
          this.diasVacacionesPasadoCaducan = !response.data
            .vacacionesPasadoNoCaducan;

          this.infoDias = {
            diasVacacionesPasado: this.diasVacacionesPasado,
            diasVacacionesPresente: this.diasVacacionesPresente,
            diasVacacionesSobreEsfuerzo: this.diasVacacionesSobreEsfuerzo,
            diasVacacionesTotal: this.diasVacacionesTotal,
            diasVacacionesPasadoTotal: this.diasVacacionesPasadoTotal,
            diasVacacionesPresenteTotal: this.diasVacacionesPresenteTotal,
            diasVacacionesSobreEsfuerzoTotal: this
              .diasVacacionesSobreEsfuerzoTotal,
            diasVacacionesPasadoCaducan: this.diasVacacionesPasadoCaducan,
          };

          if (
            this.diasVacacionesPasado +
              this.diasVacacionesPresente +
              this.diasSobreesfuerzo >
              this.diasVacacionesTotal ||
            this.diasVacacionesPasado < 0 ||
            this.diasVacacionesPresente < 0 ||
            this.diasVacacionesSobreEsfuerzo < 0 ||
            this.diasVacacionesTotal < 0
          ) {
            this.gestionAvisos(
              "warning",
              this.$t("tOkAlert"),
              this.$t("lInconsistentVacationDays"),
              false,
              false
            );
          }
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    fetchVacationCalendar(idCiaEmpleado) {
      vacacionesService
        .getVacationCalendar(
          /*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/ new Date().getFullYear(),
          idCiaEmpleado
        )
        .then((response) => {
          this.calendarItemsList = response.data;
          this.fechaCaducidad = new Date(
            this.calendarItemsList.find(
              (calendarItem) => calendarItem.second === DIA_CADUCIDAD
            ).first
          );
          this.fechaCaducidad.setHours(0);

          this.calendarItemsList.forEach((element) =>
            this.globalCalendarItemsList.push(element)
          );

          if (this.fechaCaducidad.getTime() < new Date().getTime()) {
            vacacionesService
              .getVacationCalendar(new Date().getFullYear(), idCiaEmpleado)
              .then((response) => {
                if (response.data.length !== 0) {
                  this.fechaCaducidad = new Date(
                    response.data.find(
                      (calendarItem) => calendarItem.second === DIA_CADUCIDAD
                    ).first
                  );
                }
                this.fechaCaducidad.setHours(0);
              });
          }
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });

      vacacionesService
        .getVacationCalendar(
          /*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/ new Date().getFullYear() -
            1,
          idCiaEmpleado
        )
        .then((response) => {
          let datesInfo = response.data;
          datesInfo.forEach((element) =>
            this.globalCalendarItemsList.push(element)
          );
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });

      vacacionesService
        .getVacationCalendar(
          /*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/ new Date().getFullYear() +
            1,
          idCiaEmpleado
        )
        .then((response) => {
          let datesInfo = response.data;
          datesInfo.forEach((element) =>
            this.globalCalendarItemsList.push(element)
          );
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    //Metodos que van dentro del componente

    isFirstDaySelectedPast(daySelected) {
      let today = new Date();

      globalThis.isDaySelectedPast = daySelected <= today;
    },
    getDatosFromCabecera() {
      /**Para acceder a variables del hijo */
      this.selectEstado = this.$refs.componenteTabla.selectEstadoVacaciones;
    },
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
          this.fetchVacationRequests(idCiaEmpleado);
          this.fetchUserVacationData(idCiaEmpleado);
          this.fetchVacationCalendar(idCiaEmpleado);
          this.isCalendarLoaded = false;
          this.dialogLoadSpinner = false;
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
          this.fetchVacationRequests(idCiaEmpleado);
          this.fetchUserVacationData(idCiaEmpleado);
          this.fetchVacationCalendar(idCiaEmpleado);
          this.isCalendarLoaded = false;
          this.dialogLoadSpinner = false;
        });
    },
  },
  watch: {
    isDark(n) {
      this.calendarKey += 1;
    },
  },
  computed: {
    themeRendererFuntion() {
      if (this.isDark) return this.customDayRendererDark;
      else return this.customDayRendererLight;
    },
    pageTitle: function() {
      return this.$route.meta.title;
    },
    infoHolidays() {
      return {
        vacacionesPasado: this.diasVacacionesPasado,
        vacacionesPresente: this.diasVacacionesPresente,
        vacacionesSobreesfuerzo: this.diasVacacionesSobreEsfuerzo,
        vacacionesTotal: this.diasVacacionesTotal,
        vacacionesPasadoTotal: this.diasVacacionesPasadoTotal,
        vacacionesPresenteTotal: this.diasVacacionesPresenteTotal,
        vacacionesSobreesfuerzoTotal: this.diasVacacionesSobreEsfuerzoTotal,
        vacacionesPasadoCaducan: this.diasVacacionesPasadoCaducan,
      };
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  created() {
    this.getUserIdCia();
    this.getAdminUser();
    this.fetchVacationRequests(this.idCiaEmpleado);
    this.fetchUserVacationData(this.idCiaEmpleado);
    this.fetchVacationCalendar(this.idCiaEmpleado);
    this.searchVacations();
    this.getDatosFromCabecera();
    this.searchVacations();
    this.$watch((this.$refs.componenteTabla.selectEstadoVacaciones = []));
  },

  options() {
    return {
      duration: 450,
      offset: 0,
      easing: "easeInOutCubic",
    };
  },
};
</script>
<style scoped>
.solid {
  font-weight: bold !important;
}
</style>
