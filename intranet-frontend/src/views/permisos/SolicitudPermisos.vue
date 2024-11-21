<template>
  <div>
    <!--Spinner-->
    <load-spinner
      :dialogLoadSpinner="dialogLoadSpinner"
      :message="message"
    ></load-spinner>
    <!--Dialogo de avisos-->
    <dialog-avisos
      ref="modalDialog"
      :string="stringAviso"
      :title="titleAviso"
      :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon"
    >
    </dialog-avisos>
    <!--Cabecera-->
    <v-form ref="form">
      <v-card
        elevation="0"
        color="background3"
        class="rounded-xl cabeceraStyle"
      >
        <v-row class="mt-5 mb-5 ml-0">
          <div>
            <h2>{{ this.pageTitle }}</h2>
          </div>
        </v-row>
        <v-row>
          <v-autocomplete
            :disabled="disableSelector"
            v-model="newRequest.nombre"
            outlined
            class="v-selector-class"
            :items="permissions.map((e) => e.nombre)"
            :label="$t('tPermissionsManteinance')"
            append-icon="mdi-text"
            :rules="[rules.val.required]"
            @change="setShowForm"
          >
          </v-autocomplete>
        </v-row>

        <!--FORMULARIOS-->
        <v-card
          v-if="showForm"
          elevation="0"
          color="background3"
          class="rounded-xl cabeceraStyle"
        >
          <!--Nombre del permiso-->
          <v-row class="mt-5 mb-5 ml-0">
            <div>
              <h2>{{ this.newRequest.nombre }}</h2>
            </div>
          </v-row>
          <v-divider></v-divider>

          <v-row class="mt-5 mb-5 ml-0">
            <!--Descripción del permiso-->
            <v-col cols="12" sm="6">
              <div>
                <strong>{{ this.$t("lDescription") }}: </strong>
                {{ this.newRequest.descripcion }}
              </div>
            </v-col>
            <!--Número de días del permiso-->
            <v-col v-if="!this.newRequest.casoPorHoras" cols="12" sm="6">
              <v-row>
                <v-col cols="12" sm="3">
                  <div>
                    <strong>{{ this.$t("lDaysNumber") }} : </strong
                    >{{ this.newRequest.dias }}
                  </div>
                </v-col>
                <v-col cols="12" sm="9">
                  <div>
                    <v-checkbox
                      class="mt-0 pt-0"
                      v-model="byHours"
                      :label="$t('lHoursNeed')"
                      @change="setByHours"
                    ></v-checkbox>
                  </div>
                </v-col>
              </v-row>
            </v-col>
          </v-row>



          <v-row
            v-if="this.newRequest.casoPorHoras || byHours"
            class="mt-5 mb-5 ml-0"
          >
          </v-row>

          <!--Calendario para las fechas-->
          <v-card
            elevation="0"
            color="background3"
            class="rounded-xl"
            v-if="showForm"
          >
            <v-divider></v-divider>
            <v-row class="mt-5 mb-5 ml-0">
              <h3 class="font-weight-bold mt-1 ">
                {{ this.$t("lSelectDays") }}
              </h3>
              <div class="ml-2 mt-n1" v-show="!calendar">
                <v-btn icon plain @click="showCalendarTrue" large>
                  <v-icon>
                    mdi-menu-down
                  </v-icon>
                </v-btn>
              </div>
              <div class="ml-2 mt-n1" v-show="calendar">
                <v-btn icon plain @click="showCalendarFalse" large>
                  <v-icon>
                    mdi-menu-up
                  </v-icon>
                </v-btn>
              </div>
            </v-row>
            <div v-if="calendar">
              <v-row class="mt-5 mb-5 ml-0">
                <v-card-subtitle class="ma-4 mt-8">
                  <v-row class="d-flex flex-row justify-space-between">
                    <div class="mr-5">
                      {{ $t("lDayValidateVacationEnjoy") }}
                      <span
                        style="background-color:#05944F; border-radius: 3px; padding-left:19px; margin-left:5px"
                      ></span>
                    </div>
                    <div class="mr-5">
                      {{ $t("lDayValidatePermissionEnjoy") }}
                      <span
                        style="background-color:#FF762D; border-radius: 3px; padding-left:19px; margin-left:5px"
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
                    <v-row class="mr-5">
                      <v-col class="text-center pa-3 e red--text">
                        {{ this.$t("lMsgPermissionRange") }}
                      </v-col>
                    </v-row>
                  </v-row>
                </v-card-subtitle>
                <v-card-text>
                  <v-row>
                    <v-col class="ma-5 mt-0">
                      <Calendar
                        class="mt-3"
                        :data-source="dataSourceCalendar"
                        :language="$i18n.locale"
                        :min-date="new Date(new Date().getFullYear(), 0, 1)"
                        :max-date="fechaFin"
                        :disabled-week-days="[0, 6]"
                        render-style="custom"
                        :custom-day-renderer="themeRendererFuntion"
                        @select-range="clickDay"
                        :enable-range-selection="true"
                        :key="componentKey"
                      >
                      </Calendar>
                    </v-col>
                  </v-row>
                </v-card-text>
              </v-row>
            </div>
          </v-card>

          <!--Selección de rango de fechas-->
          <v-card
            elevation="0"
            color="background3"
            class="rounded-xl"
            v-if="this.newRequest.casoPorHoras || byHours"
          >
            <v-divider></v-divider>
            <v-row class="mt-5 mb-5 ml-0">
              <h3 class="font-weight-bold mt-1 ">
                {{ this.$t("lSelectHours") }}
              </h3>
              <div class="ml-2 mt-n1" v-show="!timePickers">
                <v-btn icon plain @click="showTimePickersTrue" large>
                  <v-icon>
                    mdi-menu-down
                  </v-icon>
                </v-btn>
              </div>
              <div class="ml-2 mt-n1" v-show="timePickers">
                <v-btn icon plain @click="showTimePickersFalse" large>
                  <v-icon>
                    mdi-menu-up
                  </v-icon>
                </v-btn>
              </div>
            </v-row>
            <div v-if="timePickers">
              <v-row class="mt-5 mb-5 ml-0">
                <v-col cols="12" sm="3" class="ma-5 mt-0">
                  <v-menu
                    class="px-4 ma-4"
                    v-model="menuHoraInicio"
                    :close-on-content-click="false"
                    transition="scale-transition"
                    offset-y
                    min-width="auto"
                    ref="dialogTiempo"
                  >
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                        append-icon="access_time"
                        :label="$t('lInitialHour')"
                        :placeholder="$t('lRequiredPlaceholder')"
                        :rules="[rules.val.required]"
                        v-model="newRequest.horaInicio"
                        class="text-field-class"
                        readonly
                        clearable
                        outlined
                        v-bind="attrs"
                        v-on="on"
                        @click:append="on.click"
                      >
                      </v-text-field>
                    </template>
                    <v-time-picker
                      ampm-in-title
                      @input="hourControll"
                      v-model="newRequest.horaInicio"
                      locale="es-ES"
                    ></v-time-picker>
                  </v-menu>
                </v-col>

                <v-col cols="12" sm="3" class="ma-5 mt-0">
                  <v-menu
                    ref="dialogTiempo"
                    class="px-4 ma-4"
                    v-model="menuHoraFin"
                    :close-on-content-click="false"
                    transition="scale-transition"
                    offset-y
                    min-width="auto"
                  >
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                        outlined
                        :label="$t('lFinalHour')"
                        :placeholder="$t('lRequiredPlaceholder')"
                        :rules="[rules.val.required]"
                        class="text-field-class"
                        append-icon="access_time"
                        readonly
                        clearable
                        v-model="newRequest.horaFin"
                        v-bind="attrs"
                        v-on="on"
                        @click:append="on.click"
                      >
                      </v-text-field>
                    </template>
                    <v-time-picker
                      ampm-in-title
                      :min="newRequest.horaInicio"
                      format="ampm"
                      locale="es-ES"
                      @input="menuHoraFin = false"
                      v-model="newRequest.horaFin"
                    ></v-time-picker>
                  </v-menu>
                </v-col>
              </v-row>
            </div>
          </v-card>

          <v-row class="d-flex justificacion-botonera mr-5">
            <v-btn class="mr-2" @click="sendRequest()" color="primary">{{
              this.$t("bRequest")
            }}</v-btn>
            <v-btn
              :class="{
                btn_selector_light: !isDark,
                btn_selector_dark: isDark,
              }"
              @click="closeFormulario(true)"
              >{{ $t("bCancel") }}</v-btn
            >
          </v-row>
        </v-card>
      </v-card>
    </v-form>

    <!--HISTORIAL DE PERMISOS-->
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="pt-5 ml-3 pb-5">
        <h2 class="font-weight-bold mt-1 ">
          {{ this.$t("lRecordPermissions") }}
        </h2>
        <div class="ml-2 mt-n1" v-show="!record">
          <v-btn icon plain @click="recordTrue" large>
            <v-icon>
              mdi-menu-down
            </v-icon>
          </v-btn>
        </div>
        <div class="ml-2 mt-n1" v-show="record">
          <v-btn icon plain @click="recordFalse" large>
            <v-icon>
              mdi-menu-up
            </v-icon>
          </v-btn>
        </div>
      </v-row>

      <div v-if="record">
        <!--Cabecera de la tabla-->
        <v-row class="d-flex flex-row justify-space-between mb-8">
          <v-row class="ml-3 mt-3">
            <v-subheader class="pr-0 hide_element1000px">{{
              this.$t("lRowsPerPage")
            }}</v-subheader>
            <v-select
              v-model="pageOptions.itemsPerPage"
              :items="itemsPerPageList"
              class="px-3 mx-3 mt-2 py-0 "
              style="max-width: 90px"
            ></v-select>
          </v-row>
          <v-row class="mr-0 d-flex flex-row justify-end mt-3">
            <v-subheader class="pr-5 d-md-flex"
              >{{ requests.length }} {{ $t("lElementsFounded") }}</v-subheader
            >
            <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
            <v-select
              v-model="pageOptions.page"
              :items="getArrayNumPages(pageOptions.pageCount)"
              class="px-3 mr-1 mt-2 py-0"
              style="max-width: 90px"
            ></v-select>
          </v-row>
        </v-row>
        <v-data-table
          :items="requests"
          :headers="headers"
          :header-props="{ sortIcon: null }"
          :options.sync="pageOptions"
          :items-per-page="pageOptions.itemsPerPage"
          @page-count="pageOptions.pageCount = $event"
          :disable-sort="true"
          :loading-text="$t('lLoading')"
          hide-default-footer
          fixed-header
          class="elevation-0 table mt-3 mb-3"
          :no-data-text="this.$t('tNoDataAvailable')"
          :class="{
            headerTablaDark: isDark,
            headerTablaLight: !isDark,
            scrollBarHorizontal1_dark: isDark,
            scrollBarHorizontal1_light: !isDark,
          }"
        >
          <template v-slot:[`item.actions`]="{ item }">
            <v-row class="d-flex justify-center">
              <v-menu
                v-if="item.justificado"
                offset-y
                transition="slide-y-transition"
              >
                <template v-slot:activator="{ on }">
                  <v-btn
                    icon
                    v-on="on"
                    :disabled="!item.justificado"
                    v-if="item.justificado"
                    @click="downloadJustificante(item.idSolicitudPermiso)"
                  >
                    <v-icon dense style="color: #026FC1">
                      mdi-file-download
                    </v-icon>
                  </v-btn>
                </template>
              </v-menu>
              <v-menu
                v-if="!item.justificado"
                offset-y
                transition="slide-y-transition"
              >
                <template v-slot:activator="{ on: onMenu }">
                  <v-tooltip bottom>
                    <template v-slot:activator="{ on: onTooltip }">
                      <v-btn
                        icon
                        v-on="{ ...onMenu, ...onTooltip }"
                        :disabled="!item.justificantePendiente"
                      >
                        <v-file-input
                          v-if="item.justificantePendiente"
                          hide-input
                          v-model="selectedFile"
                          prepend-icon="mdi-file-plus"
                          dense
                          style="color: #026FC1"
                          @change="saveJustificante(item.idSolicitudPermiso)"
                        />
                      </v-btn>
                    </template>
                    <span v-t="'ttFilePermission'"></span><!--uso v-t en lugar this.$t("ttFilePermission") porque no lo reconoce-->
                  </v-tooltip>
                </template>
              </v-menu>
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-icon
                    color="yellow"
                    v-bind="attrs"
                    v-on="on"
                    class="mr-2"
                    :disabled="item.motivo === null || item.motivo === ''"
                  >
                    mdi-chat-plus-outline
                  </v-icon>
                </template>
                <span
                  >Motivo:
                  {{ item.motivo }}
                </span>
              </v-tooltip>
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-icon
                    @click="cancelRequest(item)"
                    style="color: red"
                    v-bind="attrs"
                    v-on="on"
                    class="mr-2"
                    :disabled="
                      item.estado.estado === 'Aprobada' ||
                        item.estado.estado === 'Cancelada' ||
                        item.estado.estado === 'Rechazada RRHH' ||
                        item.estado.estado === 'Rechazada Manager' ||
                        item.fechaFin < now
                    "
                  >
                    mdi-close-circle-outline
                  </v-icon>
                </template>
                <span>Cancelar solicitud</span>
              </v-tooltip>
            </v-row>
          </template>
          <template #[`item.periodoPermiso`]="{ item }">
            <div class="justify-center my-4">
              <v-row>
                <div style="width: 110px">
                  <span>{{ formateDatePeriodo(item.fechaInicio) }}</span>
                </div>
                <div class="mr-2">
                  <v-icon
                    class="mx-2"
                    :class="{
                      flecha_icon_dark: isDark,
                      flecha_icon_light: !isDark,
                    }"
                    small
                  >
                    mdi-arrow-right-box
                  </v-icon>
                </div>
                <div>
                  <span>{{ formateDatePeriodo(item.fechaFin) }}</span>
                </div>
              </v-row>
            </div>
          </template>
          <template v-slot:[`item.fechaSolicitud`]="{ item }">
            {{ formateDatePeriodo(item.fechaSolicitud) }}
          </template>
          <template #[`item.estado.estado`]="{item}">
            <tooltip-generico
              :descriptionText="item.estado.estado"
              :tooltipText="getValidators(item)"
            >
            </tooltip-generico>
          </template>
        </v-data-table>
      </div>
    </v-card>
    <v-card v-if="record" color="background1" elevation="0" class="px-5">
      <v-row class="mt-3 d-flex flex-row justify-space-between">
        <v-col cols="auto">
          <v-row>
            <p class="mb-0 mt-3 pr-0">{{ this.$t("lRowsPerPage") }}</p>
            <v-select
              v-model="pageOptions.itemsPerPage"
              :items="itemsPerPageList"
              class="px-3 mx-3 mt-2 py-0"
              style="max-width: 90px"
            ></v-select>
          </v-row>
        </v-col>
        <v-col cols="auto" class="custom-pagination">
          <v-pagination
            v-model="pageOptions.page"
            :length="pageOptions.pageCount"
            :total-visible="5"
            class="mt-n2"
          ></v-pagination>
        </v-col>
        <v-col cols="auto" md="auto" class="mr-0">
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
            <v-select
              v-model="pageOptions.page"
              :items="getArrayNumPages(pageOptions.pageCount)"
              class="px-3 mr-1 mt-2 py-0"
              style="max-width: 90px"
            ></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>
  </div>
</template>

<script>
import Calendar from "v-year-calendar";
import validations from "@/mixins/validations";
import DialogAvisos from "@/components/Avisos/Dialog";
import LoadSpinner from "../../components/LoadSpinner.vue";
import { permisosService } from "@/services/permisos/permisos.service";
import { solicitudesPermisosService } from "@/services/permisos/solicitudesPermisos.service.js";
import { vacacionesService } from "@/services/vacaciones/vacaciones.service";
import TooltipGenerico from "@/components/ui/TooltipGenerico.vue";

/* Constantes de calendario */
const DIA_FUTURE = "Dia Future";
const DIA_FESTIVO = "Dia Festivo";
const DIA_SELECCIONADO = "Seleccionado";
const DIA_DESELECCIONADO = "No Seleccionado";
const ESTADO_DISFRUTADA = "Disfrutada";
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente";
const ESTADO_VALIDADA = "Validada";
const ESTADO_APROBADA = "Aprobada";
/* Constantes comunes */
export default {
  name: "solicitudPermisos",
  components: {
    Calendar,
    DialogAvisos,
    LoadSpinner,
    TooltipGenerico,
  },
  data() {
    return {
      componentKey: 0,
      user: {},
      dataSourceItem:{
        startDate: null,
        endDate: null,
        name: null,
      },
      fechaElegida: new Date(),
      idCiaEmpleado: -1,
      calendar: false,
      timePickers: false,
      //Calendario
      calendarItemsList: [],
      selectedDatesList: [],
      dataSourceCalendar: [],
      globalCalendarItemsList: [],
      byHours: false,
      fechaInicio: "",
      fechaFin: new Date(new Date().getFullYear(), 11, 31),
      record: false,
      showForm: false,
      now: "",
      sumado: "",
      menuHoraInicio: "",
      diasOriginales: null,
      diasOriginalesExtra: null,
      menuHoraFin: "",
      fechaPrimera: null,
      selectedFile: null,
      disableSelector: false,
      vacationRequestsList: [],
      permissionRequestList: [],
      //Spinner
      message: null,
      dialogLoadSpinner: false,
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      //fechas
      startDateDialog: false,
      finishDateDialog: false,
      disableFinishDate: true,
      //Solicitudes
      newRequest: {},
      allowedDates: (val) => {
        const day = new Date(val).getDay();
        return day !== 0 && day !== 6;
      },
      requests: [],
      //Opciones de la data table
      itemsPerPageList: [5, 10, 15, 20],
      pageOptions: {
        page: 1,
        itemsPerPage: 5,
        totalPages: 0,
        pageCount: 0,
      },

      permissions: [],
      fechaSumanda: null,
      rules: {
        val: validations,
      },
      headers: [
        {
          text: this.$t("lPermissionType"),
          value: "permiso.nombre",
          class: "headerTableColor",
          width: "20%",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lDateRequest"),
          value: "fechaSolicitud",
          class: "headerTableColor",
          width: "20%",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lNumPermissionPeriod"),
          value: "periodoPermiso",
          width: "20%",
          class: "headerTableColor",
        },
        {
          text: this.$t("lState"),
          value: "estado.estado",
          class: "headerTableColor",
          align: "left",
          width: "20%",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lActions"),
          value: "actions",
          filterable: false,
          align: "center",
          width: "15%",
          class: "headerTableColor",
        },
      ],
    };
  },
  methods: {
    closeHourMenu() {
      this.newRequest.horaInicio = null;
      this.newRequest.horaFin = null;      
      this.menuHoraInicio = false;
      this.menuHoraFin = false;
      this.timePickers = false;
    },
    fetchVacationCalendar(idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      vacacionesService
        .getVacationCalendar(new Date().getFullYear(), idCiaEmpleado,userLogged)
        .then((response) => {
          this.calendarItemsList = response.data;
          this.calendarItemsList.forEach((element) =>
            this.globalCalendarItemsList.push(element)
          );
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        });
    },
    forceRerender() {
      this.componentKey += 1;  
    },
    fetchVacationRequests(idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      vacacionesService
        .getVacationRequest(idCiaEmpleado,userLogged)
        .then((response) => {
          this.vacationRequestsList = response.data;
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        });
    },
    fetchPermissionRequests(idCiaEmpleado) {
      solicitudesPermisosService
        .getSolicitudesCalendario(idCiaEmpleado)
        .then((response) => {
          this.permissionRequestList = response.data;
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        });
    },
    hourControll() {
      this.menuHoraInicio = false;
      if (this.newRequest.horaInicio > this.newRequest.horaFin) {
        this.newRequest.horaFin = "";
      }
    },
    getValidators(item) {
      switch (item.estado.estado) {
        case "Pendiente Validación Manager":
          return (
            item.empleado.manager.nombre +
            " " +
            item.empleado.manager.primerApellido +
            " " +
            item.empleado.manager.segundoApellido
          );
        default:
          return null;
      }
    },
    setByHours() {
      if (this.diasOriginales === null) {
        this.diasOriginales = this.newRequest.dias;
      }
      this.byHours
        ? ((this.newRequest.dias = 1),
          this.dataSourceCalendar.pop())
        : (this.newRequest.dias = this.diasOriginales);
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

    clickDay(event) {
      let startDate = new Date(event.startDate);
      let finishDate = new Date(event.endDate);
     
      //Si es solo un dia
      if (this.fechaPrimera === null) {
        this.fechaPrimera = startDate;
        this.fechaInicio = startDate;
      }

      //Reasignación de fecha de fin para que no se quede guardada en nuevos rangos
      if(this.dataSourceItem.endDate != null){
        if(finishDate.getTime() < this.dataSourceItem.endDate.getTime()){
          finishDate = this.dataSourceItem.endDate;
        }
      }
      
      this.dataSourceItem = {
        startDate: this.fechaPrimera,
        endDate: finishDate,
        name: DIA_SELECCIONADO,
      };
      
      // Operacion de SELECCION
      this.selectedDatesList.push(this.fechaPrimera, finishDate);
      this.dataSourceCalendar.push(this.dataSourceItem);
      let festivos = this.dataSourceCalendar.map((e) => {
        let date = e.startDate;
        this.month = "" + (date.getMonth() + 1);
        this.days = "" + date.getDate();

        this.year = date.getFullYear();
        if (this.month.length < 2) {
          this.month = "0" + this.month;
        }
        if (this.days.length < 2) {
          this.days = "0" + this.days;
        }

        return [this.year, this.month, this.days].join("-");
      });

      let fecha = new Date(this.fechaPrimera);
      let addedDays = 0;
      let fechasDisponibles = this.newRequest.dias-1;

      while (addedDays < fechasDisponibles) {
        fecha.setDate(fecha.getDate() + 1);
        if (!this.esFinDeSemana(fecha) && !this.esFestivo(fecha, festivos)) {
          addedDays++;
        }
      }

      //Comportamiento y estilo al seleccionar y deseleccionar un rango de fechas
      if(this.fechaElegida.getTime() >= event.startDate.getTime() && this.fechaElegida.getTime() <= this.dataSourceItem.endDate.getTime()){
    
        //Reinicialización de array y variables
        this.selectedDatesList = [];
        this.fechaElegida = new Date();
        this.startDate = null;
        this.fechaInicio = null;
        this.fechaPrimera = null;
        finishDate = null;
        
        //Aplicación de estilo a días que han sido seleccionados y después deseleccionados
        this.dataSourceItem.name = DIA_DESELECCIONADO;
        
        //Reinicialización del objeto
        this.dataSourceItem = {
          startDate: this.fechaPrimera,
          endDate: finishDate,
          name: DIA_SELECCIONADO,
        };

        //Renderizado del calendario
        this.forceRerender();
      }else{
        this.dataSourceItem.name = DIA_SELECCIONADO
        this.fechaElegida = event.endDate;
      }
      
      if (event.endDate > fecha) {
        this.gestionAvisos(
          "warning",
          this.$t("tInfoAlert"),
          this.$t("lPermissionDaysExceeded"),
          false,
          false
          );
          this.fechaPrimera = null;
          this.fechaInicio = new Date(this.now);
          this.fechaFin = new Date(new Date().getFullYear(), 11, 31);
          this.dataSourceCalendar.pop();
          this.selectedDatesList = [];
        } else {
          this.fechaFin = fecha;
      }

    //Resetear `fechaFin` si se deselecciona el rango
    if (this.fechaPrimera === null) {
      //Restablecer la fecha máxima
      this.fechaFin = new Date(new Date().getFullYear(), 11, 31);
  }
    },
    esFinDeSemana(fecha) {
      const dia = fecha.getDay();
      return dia === 0 || dia === 6;
    },
    esFestivo(fecha, festivos) {
      this.month = "" + (fecha.getMonth() + 1);
      this.days = "" + fecha.getDate();

      this.year = fecha.getFullYear();
      if (this.month.length < 2) {
        this.month = "0" + this.month;
      }
      if (this.days.length < 2) {
        this.days = "0" + this.days;
      }
      fecha = [this.year, this.month, this.days].join("-");
      return festivos.includes(fecha);
    },
    cancelRequest(permiso) {
      this.gestionAvisos(
        "question",
        this.$t("tCancelRequest"),
        this.$t("lCancelRequest"),
        true,
        true
      );
      this.message = this.$t("lSaving");
      this.activeSpinner();
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          solicitudesPermisosService
            .cancelRequest(permiso.idSolicitudPermiso)
            .then(() => {
              this.getRequests();
              this.gestionAvisos(
                "success",
                this.$t("tOkAlert"),
                this.$t("tPermissionCancelOk"),
                false,
                false
              );
            })
            .catch((error) => {
              this.gestionAvisos(
                "error",
                this.$t("tErrorAlert"),
                this.$t("e" + error.response.data.errorKey),
                false,
                false
              );
            });
        } else {
          this.desactiveSpinner();
        }
      });
    },
    validar() {
      return this.$refs.form.validate() && this.selectedDatesList.length !== 0;
    },
    sendRequest() {
      if (this.validar()) {
        //Ordeno las fechas para obtener el periodo bien
        this.selectedDatesList.sort((a, b) => {
          const fechaA = new Date(a);
          const fechaB = new Date(b);
          return fechaA - fechaB;
        });
        this.solicitud = {};
        this.solicitud.idTipoPermiso = this.permissions.filter(
          (e) => e.nombre === this.newRequest.nombre
        )[0].idTipoPermiso;
        this.solicitud.fechaInicio = this.selectedDatesList[0];
        this.solicitud.fechaFin = this.selectedDatesList[
          this.selectedDatesList.length - 1
        ];
        this.solicitud.idCiaEmpleado = this.user.idCiaEmpleado;
        this.dateNow();
        if (this.newRequest.casoPorHoras || this.byHours) {
          if (this.newRequest.horaInicio && this.newRequest.horaFin){
            let [horaI, minI] = this.newRequest.horaInicio.split(":");
            this.solicitud.fechaInicio.setHours(horaI);
            this.solicitud.fechaInicio.setMinutes(minI);
            let [horaF, minF] = this.newRequest.horaFin.split(":");
            this.solicitud.fechaFin.setHours(horaF);
            this.solicitud.fechaFin.setMinutes(minF);
          }
          else{
            this.gestionAvisos(
              "warning",
              "Faltan datos por rellenar",
              this.$t('lPermissionWithNoHours')
            );
            return;
          }
        }
        this.message = this.$t("lSaving");
        this.activeSpinner();
        solicitudesPermisosService
          .createSolicitud(this.solicitud)
          .then(() => {
            this.getPermissionsTypes();
            this.getRequests();
            this.closeFormulario();
            this.gestionAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lRegisterRequestAlert"),
              false,
              false
            );
          })
          .catch((error) => {
            this.gestionAvisos(
              "error",
              this.$t("tErrorAlert"),
              this.$t("lNoPermissionDaysSelected"),
              false,
              false
            );
          })
          .finally(() => {
            this.desactiveSpinner();
          });
      }
      else{
        this.gestionAvisos(
        "error",
        this.$t("tErrorAlert"),
        this.$t("lNoPermissionDaysSelected"),
        false,
        false
        );
      }
    },

    formateDatePeriodo(date) {
      let fecha = new Date(date);
      let numMonth = fecha.getMonth();
      let year = fecha.getFullYear();
      let month = null;
      let day = fecha.getDate();
      switch (numMonth) {
        case 0:
          month = "Ene";
          break;
        case 1:
          month = "Feb";
          break;
        case 2:
          month = "Mar";
          break;
        case 3:
          month = "Abr";
          break;
        case 4:
          month = "May";
          break;
        case 5:
          month = "Jun";
          break;
        case 6:
          month = "Jul";
          break;
        case 7:
          month = "Ago";
          break;
        case 8:
          month = "Sep";
          break;
        case 9:
          month = "Oct";
          break;
        case 10:
          month = "Nov";
          break;
        case 11:
          month = "Dic";
          break;
      }
      fecha = day + " de " + month + " " + year;

      return fecha;
    },
    getArrayNumPages(value) {
      let range = (start, stop, step) =>
        Array.from(
          { length: (stop - start) / step + 1 },
          (_, i) => start + i * step
        );
      return range(1, value, 1);
    },
    closeFormulario(cancel = false) {
      this.showForm = false;
      this.newRequest = {};
      this.disableSelector = false;
      this.calendar = false;
      this.$refs.form.resetValidation();
      this.closeHourMenu();
      if (cancel){
        this.getPermissionsTypes();
        this.getRequests()
      }
    },
    downloadJustificante(idSolicitudPermiso) {
      solicitudesPermisosService
        .downloadJustificante(idSolicitudPermiso)
        .then((response) => {
          let blob = new Blob([response.data], { type: "application/*" });
          let name = response.headers.downloadfilename;
          // Se procesa la respuesta
          const url = window.URL.createObjectURL(blob);
          const link = document.createElement("a");
          link.href = url;
          link.setAttribute("download", name);
          document.body.appendChild(link);
          link.click();
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        });
    },
    dateNow() {
      this.now = new Date();
      this.month = "" + (this.now.getMonth() + 1);
      this.day = "" + this.now.getDate();
      this.year = this.now.getFullYear();

      if (this.month.length < 2) {
        this.month = "0" + this.month;
      }
      if (this.day.length < 2) {
        this.day = "0" + this.day;
      }
      this.now = [this.year, this.month, this.day].join("-");
      this.fechaInicio = new Date(this.now);
    },
    activeSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactiveSpinner() {
      this.dialogLoadSpinner = false;
    },
    getUserLoggedIn() {
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado;
      this.user = JSON.parse(this.$store.getters.user);
    },
    getPermissionsTypes() {
      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
      this.permissions = [];
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      permisosService
        .getAllPermissions(userLogged)
        .then((response) => {
          this.permissions = response.data.filter(
            (item) => item.fechaBaja === null
          );
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },
    saveJustificante(idSolicitudPermiso) {
      this.activeSpinner();
      solicitudesPermisosService
        .saveJustificante(this.selectedFile, idSolicitudPermiso)
        .then(() => {
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lRegisterJustificationAlert"),
            false,
            false
          );
          this.getRequests();
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() =>{
          this.desactiveSpinner();
        })
    },
    getRequests() {
      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
      this.requests = [];
      solicitudesPermisosService
        .getRequestEmpleado(this.user.idCiaEmpleado)
        .then((response) => {
          this.requests = response.data;
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;

      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    recordTrue() {
      this.record = true;
    },
    recordFalse() {
      this.record = false;
    },
    showCalendarTrue() {
      this.calendar = true;
    },
    showCalendarFalse() {
      this.calendar = false;
    },
    showTimePickersFalse() {
      this.timePickers = false;
    },
    showTimePickersTrue() {
      this.timePickers = true;
    },
    setShowForm() {
      if (this.newRequest.nombre === null || this.newRequest.nombre === "") {
        this.gestionAvisos(
          "warning",
          this.$t("tNoPermissionSelected"),
          this.$t("lNoPermissionSelected"),
          false,
          false
        );
      } else {
        this.newRequest = Object.assign(
          {},
          this.permissions.filter((e) => e.nombre == this.newRequest.nombre)
        )[0];
        this.byHours = false;
        this.fechaPrimera = null;
        this.fechaInicio = new Date(this.now);
        this.fechaFin = new Date(new Date().getFullYear(), 11, 31);
        this.disableSelector = true;
        this.showForm = true;
        this.dataSourceItem = {} 
        this.loadVacationCalendar();
      }
    },

    loadVacationCalendar() {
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
        this.globalCalendarItemsList.map((calendarItem) => {
          return {
            startDate: new Date(calendarItem.first),
            endDate: new Date(calendarItem.first),
            name: calendarItem.second,
          };
        })
      );

      this.permissionRequestList.forEach((permissionRequest) => {
        this.dataSourceCalendar = this.dataSourceCalendar.concat({
          startDate: new Date(permissionRequest.fechaInicio),
          endDate: new Date(permissionRequest.fechaFin),
          name: permissionRequest.estado.estado,
        });
      });
    },

    customDayRendererDark: function(element, date) {
      let today = new Date();
      let isWeekend = date.getDay() === 0 || date.getDay() === 6;
      let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7;
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(
        date,
        today
      );

      element.style.color = "#ffffff";

      if (intensiveWorkingDay) {
        element.style.backgroundColor = "#123142";
      }
      let eventsList = this.dataSourceCalendar.filter(
        (item) =>
          new Date(item.startDate).setHours(0) <= new Date(date).setHours(0) &&
          new Date(date).setHours(0) <= new Date(item.endDate).setHours(0)
      );
      for (let i = 0; i < eventsList.length; i++) {
        let dataSourceItem = eventsList[i];

        if (dataSourceItem.name === DIA_FESTIVO) {
          element.parentElement.style.backgroundColor =
            "rgb(245, 32, 124, 0.4)";
          element.style.color = "#F5207C";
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
        if (dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = "rgb(2, 140, 245, 0.4)";
          element.style.color = "#C2E5FF";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (dataSourceItem.name === ESTADO_APROBADA) {
          element.parentElement.style.backgroundColor = "rgb(255, 134, 70)";
          element.style.color = "#FFEEE6";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (dataSourceItem.name === DIA_SELECCIONADO) {
          element.style.backgroundColor = "#9E9E9E";
        }
        if (dataSourceItem.name === DIA_DESELECCIONADO) {
          element.style.backgroundColor = "rgb(158, 158, 158, 0.25)";
        }
        
      }
      if (workdayDaysBetweenToday > 10) {
        element.parentElement.className = "day disabled";
      }
      if (isWeekend) {
        //element.style.color = 'red'
        element.style.backgroundColor = "#0A1A26";
      }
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
        if (dataSourceItem.name === DIA_FESTIVO) {
          element.parentElement.style.backgroundColor =
            "rgb(245, 32, 124, 0.1)";
          element.style.color = "#F5207C";
          element.className = "bold";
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
        if (dataSourceItem.name === ESTADO_APROBADA) {
          element.parentElement.style.backgroundColor = "rgb(255, 224, 208)";
          element.style.color = "#F98A4E";
          element.className = "bold";
          element.parentElement.className = "day disabled";
        }
        if (dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = "rgb(2, 111, 193,0.12)";
          element.style.color = "#026fc1";
          element.className = "bold";
        }
        if (dataSourceItem.name === DIA_SELECCIONADO) {
          element.style.backgroundColor = "#9E9E9E";
        }
        if(dataSourceItem.name === DIA_DESELECCIONADO){
          element.style.backgroundColor = "rgb(158, 158, 158, 0.25)";
        }
      }
      if (isWeekend) {
        element.style.backgroundColor = "#D6D6D6";
      }
      if (workdayDaysBetweenToday > 10) {
        element.parentElement.className = "day disabled";
      }
    },
  },

  computed: {
    themeRendererFuntion() {
      if (this.isDark) return this.customDayRendererDark;
      else return this.customDayRendererLight;
    },
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  watch: {
    isDark(newVal) {
      this.componentKey += 1;
    }
  },
  mounted() {
    this.getPermissionsTypes();
    this.getRequests();
  },

  created() {
    this.getUserLoggedIn();
    this.fetchVacationRequests(this.idCiaEmpleado);
    this.fetchPermissionRequests(this.idCiaEmpleado);
    this.fetchVacationCalendar(this.idCiaEmpleado);
    this.dateNow();
  },
};
</script>

<style>
.calendar table.month td.disabled,
.calendar table.month td.disabled:hover {
  color: inherit;
}
</style>
