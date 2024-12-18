<template>
  <div>
    <dialog-avisos ref="modalDialog" :string="stringAviso" :title="titleAviso" :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon" :flag-button-cancel-or-reject="buttonAccpetOrReject" :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation" :text-area-label="labelTextArea" :persistent="isPersistent">
    </dialog-avisos>
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="mt-5 mb-5 ml-0">
        <div v-if="this.pageTitle">
          <h2>{{ this.pageTitle }}</h2>
        </div>
      </v-row>
      <v-row class="justify-space-around">
        <v-col cols="4">
          <!-- Seleccion de MADRID -->
          <v-row justify="center">
            <v-hover>
              <template v-slot:default="{ hover }">
                <v-img :src="require('@/assets/oficinaMadrid.png')" :aspect-ratio="16 / 9" max-height="250px"
                  max-width="350px" style="border-style: solid ; border-color: black ; border-radius: 25px"
                  @click="changeOffice(offices.madrid)">
                  <v-overlay v-if="hover || selectedOffice === offices.madrid" absolute color="#0B6EEF">
                  </v-overlay>
                </v-img>
              </template>
            </v-hover>
          </v-row>
          <v-row justify="center">
            <h3 class="justify-center mt-5">{{ $t('tMadrid') }}</h3>
          </v-row>

        </v-col>
        <!-- Seleccion de CUENCA -->
        <v-col cols="4">
          <v-row justify="center">
            <v-hover>
              <template v-slot:default="{ hover }">
                <v-img :src="require('@/assets/oficinaCuenca.png')" :aspect-ratio="16 / 9" max-height="250px"
                  max-width="350px" style="border-style: solid ; border-color: black ; border-radius: 25px"
                  @click="changeOffice(offices.cuenca)">
                  <v-overlay v-if="hover || selectedOffice === offices.cuenca" absolute color="#0B6EEF">
                  </v-overlay>
                </v-img>
              </template>
            </v-hover>
          </v-row>
          <v-row justify="center">
            <h3 class="justify-center mt-5">{{ $t('tCuenca') }}</h3>
          </v-row>
        </v-col>
      </v-row>
    </v-card>
    <v-card v-show="selectedOffice" :loading="!isCalendarLoaded" elevation="0" color="background3"
      class="rounded-xl mt-5 mr-3 ml-3 px-3">
      <v-container fluid>
        <!-- Formulario horas de los tipos de jornada -->
        <v-row>
          <v-container fluid>
            <v-form ref="form">
              <v-row>
                <v-col>
                  <v-text-field class="text-field-class" :disabled="selectedYear != (new Date().getFullYear() + 1)"
                    v-model.number="horasJornadaNormal.currentValue"
                    :rules="[rules.validations.required, rules.validations.noNegativeValue, rules.maxHoursWorkday]"
                    type="number" :label="$t('lWorkingScheduleNormal')" :placeholder="$t('lHours')" outlined required
                    prepend-inner-icon="mdi-clock">
                      <template v-slot:label>
                        {{ $t('lWorkingScheduleNormal') }} 
                        <span class="red-text">*</span>
                      </template>
                  </v-text-field>
                </v-col>
                <v-col>
                  <v-text-field class="text-field-class" :disabled="selectedYear != (new Date().getFullYear() + 1)"
                    v-model.number="horasJornadaEspecial.currentValue"
                    :rules="[rules.validations.required, rules.validations.noNegativeValue, rules.maxHoursWorkday]"
                    type="number" :label="this.$t('lWorkingScheduleSpecial')" :placeholder="$t('lHours')" outlined
                    required prepend-inner-icon="mdi-clock">
                      <template v-slot:label>
                        {{ $t('lWorkingScheduleSpecial') }} 
                        <span class="red-text">*</span>
                      </template>
                  </v-text-field>
                </v-col>
                <v-col>
                  <v-form ref="formVacationsDays">
                    <v-text-field class="text-field-class" :disabled="selectedYear != (new Date().getFullYear() + 1)"
                      v-model.number="diasVacaciones.currentValue"
                      :rules="[rules.validations.required, rules.validations.noNegativeValue, rules.maxFutureVacationDays]"
                      type="number" :label="$t('lHolidayDays')" :placeholder="$t('lDays')" outlined required
                      prepend-inner-icon="mdi-counter">
                      <template v-slot:label>
                        {{ $t('lHolidayDays') }} 
                        <span class="red-text">*</span>
                      </template>
                  </v-text-field>
                  </v-form>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="12" class="mt-n3">
                  <v-btn v-show="isVacationDaysModified() || isWorkdayHoursModified()" class="ma-5"
                    :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }" @click="cancelForm">
                    {{ $t('bCancel') }}
                  </v-btn>
                  <v-btn v-show="isVacationDaysModified() || isWorkdayHoursModified()" class="ma-5" color="primary"
                    @click="validateSaveForm">
                    {{ $t('bSave') }}
                  </v-btn>
                </v-col>
              </v-row>
            </v-form>
          </v-container>
        </v-row>
        <v-divider></v-divider>
        <v-row justify="start" class="mt-1">
          <v-col md="auto">
            <v-form ref="formDaySelector">
              <v-autocomplete class="text-field-class" outlined v-model="selectedTypeOfDay.currentValue"
                :items="Object.values(typesOfDay)" :rules="[rules.validations.required]" item-text="nombre"
                :placeholder="$t('lType')" :label="$t('lTypeOfDay')" required append-icon="mdi-calendar"
                @change="changeTypeOfDay">
              </v-autocomplete>
              <v-btn :disabled="!hayFechaDeCaducidad" v-if="!(this.jornadaIntensivaActivo && this.jornadaNormalActivo)" class="ma-3" color="primary" @click="activateCalendar(selectedOffice.id,selectedYear)">
                  {{ $t('bActivateCalendar') }}
              </v-btn>
              <v-btn v-if="(this.jornadaIntensivaActivo && this.jornadaNormalActivo) && selectedYear <= (new Date().getFullYear()+1)" class="ma-3" color="primary" @click="deactivateCalendar(selectedOffice.id,selectedYear)">
                  {{ $t('bDeactivateCalendar') }}
              </v-btn>
            </v-form>
          </v-col>
        </v-row>

        <!-- Calendario -->
        <v-row justify="center">
          <span v-if="!hayFechaDeCaducidad" class="red-text">NOTA: El botón de activar calendario no se habilitará hasta que no se haya puesto una fecha de caducidad</span>
          <v-col md="auto">
            <calendario class="mt-3" :limit-dates="false" id="calendarRRHHLight" v-show="isCalendarLoaded && !isDark"
              :calendar-key="calendarKey" :data-source-calendar="fetchedCalendarItemsList"
              :custom-day-render="customDayRendererLight" :selected-year="selectedYear" :allow-overlap="false"
              :days-selected="selectDays" :change-calendar-year="changeCalendarYear">
            </calendario>
            <calendario :limit-dates="false" class="mt-3" id="calendarRRHHDark" v-show="isCalendarLoaded && isDark"
              :calendar-key="calendarKey" :data-source-calendar="fetchedCalendarItemsList"
              :custom-day-render="customDayRendererDark" :selected-year="selectedYear" :allow-overlap="false"
              :days-selected="selectDays" :change-calendar-year="changeCalendarYear">
            </calendario>
          </v-col>
        </v-row>
        <v-row class="justificacion-botonera mr-2 mb-2" v-show="selectedCalendarItemsList.length !== 0">
          <v-btn class="ma-3" color="primary" @click="validateSaveCalendar">
            {{ $t('bSave') }}
          </v-btn>
          <v-btn v-show="selectedTypeOfDay.currentValue" class="ma-3"
            :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }" @click="validateDeleteCalendar">
            {{ $t('ttDelete') }}
          </v-btn>
          <v-btn class="ma-3" :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }" @click="cancelCalendar">
            {{ $t('bCancel') }}
          </v-btn>
        </v-row>
      </v-container>
    </v-card>
  </div>
</template>

<script>
import { calendarioService } from "@/services/mantenimiento/calendario.service";
import validations from '@/mixins/validations'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import dialogAvisos from "@/components/Avisos/Dialog";
import calendario from "@/components/Calendario/Calendar"

const JORNADA_ESPECIAL = "Jornada Especial"
const JORNADA_NORMAL = "Jornada Normal"
const DIA_FUTURE = "Días Future"
const DIA_FESTIVO = "Día Festivo"
const FECHA_CADUCIDAD = "Caducidad"

export default {
  components: {
    //Calendar,
    dialogAvisos,
    calendario
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      diasYaseleccionados: [],
      alertSave: false,
      jornadaNormalActivo:false,
      jornadaIntensivaActivo:false,
      calendarioVacacionesPeriodoActivo:false,
      calendarioActivo:true,
      hayFechaDeCaducidad:false,
      calendarKey: 0,
      selectedOffice: null,
      selectedTypeOfDay: {
        currentValue: null,
        defaultValue: null,
      },
      selectedYear: new Date().getFullYear(),
      year: 0,
      nextYear: new Date().getFullYear(),
      maxYear:0,
      selectedCalendarItemsList: [],
      fetchedCalendarItemsList: [],
      isCalendarLoaded: false,
      horasJornadaNormal: {
        currentValue: null,
        defaultValue: null,
      },
      horasJornadaEspecial: {
        currentValue: null,
        defaultValue: null,
      },
      fechaCaducidad: {
        currentValue: null,
        defaultValue: null,
      },
      diasVacaciones: {
        currentValue: null,
        defaultValue: null,
      },
      offices: {
        madrid:
        {
          nombre: this.$t('tMadrid'),
          id: '1'
        },
        cuenca:
        {
          nombre: this.$t('tCuenca'),
          id: '2'
        }
      },
      rules: {
        validations: validations,
        maxHoursWorkday: value => value <= 24 || this.$t('lMaxHoursPerDay') + 24,
        maxFutureVacationDays: value => value <= 100 || this.$t('lMaxDaysPerYear') + 100,
      },
      typesOfDay: {
        diaFuture: {
          id: '1',
          idNombre: DIA_FUTURE,
          nombre: this.$t('lDayFuture'),
          color: "#5DADE2"
        },
        diaFestivo: {
          id: '2',
          idNombre: DIA_FESTIVO,
          nombre: this.$t('lDayFestive'),
          color: "#D98880"
        },
        fechaCaducidad: {
          idNombre: FECHA_CADUCIDAD,
          nombre: this.$t('lExpiration'),
          color: "#546E7A"
        },
        jornadaIntensiva: {
          idNombre: JORNADA_ESPECIAL,
          nombre: this.$t('lWorkingScheduleSpecial'),
          color: "#2ECC71"
        },
      }
    }
  },

  methods: {
    //Método para llamar al dialog de los avisos
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
        this.$refs.modalDialog.popUp() : ''
    },
    //Método para cargar los dias en el calendario
    loadCalendar(office, year) {
      this.isCalendarLoaded = false

      this.fetchedCalendarItemsList = []
      this.selectedCalendarItemsList = []
      this.fetchMaxAplicacionPeriodo(office.id)
      this.fetchCalendar(office.id, year)
      this.fetchWorkdayHours(office.id, year)
      this.fetchVacationData(office.id, year)
      
      

      let options = { duration: 2000 }
      this.$vuetify.goTo(450, options)
    },
    fetchCalendar(idOffice, year) {
      this.isCalendarLoaded = false
      calendarioService.getCalendarByOfficeAndYear(idOffice, year)
        .then(response => {
          this.fetchedCalendarItemsList = response.data
          this.isCalendarLoaded = true
          this.$refs.formDaySelector.reset()
          this.calendarKey = this.calendarKey + 1
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    fetchWorkdayHours(idOffice, year) {
      calendarioService.getWorkdayHoursByIdOfficeAndYear(idOffice, year)
        .then((response) => {
          let jornadaIntensiva = response.data.find(item => item.nombre === JORNADA_ESPECIAL)
          let jornadaNormal = response.data.find(item => item.nombre === JORNADA_NORMAL)

          this.horasJornadaNormal.currentValue = jornadaNormal ? jornadaNormal.horas : null
          this.horasJornadaEspecial.currentValue = jornadaIntensiva ? jornadaIntensiva.horas : null

          this.horasJornadaNormal.defaultValue = this.horasJornadaNormal.currentValue
          this.horasJornadaEspecial.defaultValue = this.horasJornadaEspecial.currentValue

          this.jornadaNormalActivo = jornadaNormal.activo
          this.jornadaIntensivaActivo = jornadaIntensiva.activo
          this.$refs.form.resetValidation()
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    fetchVacationData(idOffice, year) {
      calendarioService.getVacationDataByIdOfficeAndYear(idOffice, year)
        .then((response) => {
          this.diasVacaciones.currentValue = response.data.diasVacaciones
          this.fechaCaducidad.currentValue = response.data.fechaCaducidad
          this.diasVacaciones.defaultValue = response.data.diasVacaciones
          this.fechaCaducidad.defaultValue = response.data.fechaCaducidad
          this.calendarioVacacionesPeriodoActivo = response.data.activo
          if(response.data.fechaCaducidad != null){
            this.hayFechaDeCaducidad = true
          }
          else{
            this.hayFechaDeCaducidad = false
          }
          this.calendarKey = this.calendarKey + 1
          this.$refs.formVacationsDays.resetValidation()
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    //Método cuando se cambia de oficina
    changeOffice(newOffice) {
      this.selectedOffice = newOffice
      //Cambiar el año seleccionado al actual
      this.selectedYear = new Date().getFullYear();
      this.loadCalendar(newOffice, this.selectedYear)
    },
    //Método cuando el selector cambia de tipo de día
    changeTypeOfDay(newTypeOfDay) {
      if (this.selectedCalendarItemsList.length !== 0
        && this.selectedTypeOfDay.currentValue !== this.selectedTypeOfDay.defaultValue) {
        this.selectedTypeOfDay.currentValue = Object.assign({}, this.selectedTypeOfDay.defaultValue)
        this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lSaveChangesBeforeModifyTypeOfDay'), false, false)
      } else {
        this.selectedTypeOfDay.defaultValue = newTypeOfDay
      }
    },
    //Método cuando se cambia de año el calendario
    changeCalendarYear(event) {
      if (this.selectedOffice !== null) {
        if (this.selectedYear !== event.currentYear) {
          this.selectedYear = event.currentYear
          this.loadCalendar(this.selectedOffice, this.selectedYear)
        }
      }
    },
    //Días seleccionados
    selectDays(event) {
      if (!this.$refs.formDaySelector.validate()) return

      let fechaPuntero = new Date(event.startDate !== undefined ? event.startDate : event.date)
      let fechaFin = new Date(event.endDate !== undefined ? event.endDate : event.date)
      let selectedItem = {
        idCalendario: null,
        fechaCalendario: fechaPuntero,
        tipoJornada: this.selectedTypeOfDay.currentValue === JORNADA_ESPECIAL ?
          {
            periodoAplicacion: this.selectedYear,
            idOficina: this.selectedOffice.id,
            nombre: this.selectedTypeOfDay.currentValue
          } :
          { periodoAplicacion: this.selectedYear, idOficina: this.selectedOffice.id },
        idTipoDia: this.selectedTypeOfDay.currentValue === DIA_FUTURE ?
          this.typesOfDay.diaFuture.id :
          this.selectedTypeOfDay.currentValue === DIA_FESTIVO ?
            this.typesOfDay.diaFestivo.id :
            this.selectedTypeOfDay.currentValue === FECHA_CADUCIDAD ?
              { nombre: this.selectedTypeOfDay.currentValue } :
              null,
      }

      // Solo se puede seleccionar un dia como fecha de caducidad
      if (this.selectedTypeOfDay.currentValue === this.typesOfDay.fechaCaducidad.idNombre) {
        this.selectedCalendarItemsList = []
        this.fechaCaducidad.currentValue = event.date
      }

      while (fechaPuntero <= fechaFin) {
        // Solo guardamos fechas que no sean findes y que no esten ya seleccionadas
        if (!(fechaPuntero.getDay() === 0 || fechaPuntero.getDay() === 6)
          && !this.selectedCalendarItemsList.find(item =>
            item.fechaCalendario.setHours(0) === fechaPuntero.setHours(0))) {

          selectedItem.fechaCalendario = new Date(fechaPuntero)
          this.selectedCalendarItemsList.push(Object.assign({}, selectedItem))

          /*******************************************************************************************
           * Modificación: se ha creado la variable "alertSave" para el caso de que se intente       *
           * guardar días que ya estaban marcados como future, festivo o especial y días nuevos,     *
           * por lo que tanto para el caso de eliminar como guardar, se mostrará un mensaje          *
           * de error porque no se han seleccionado días iguales (o todos marcados, o todos nuevos). *
           *******************************************************************************************/

          if(this.diasYaseleccionados.find(item => item.fechaCalendario.setHours(0) === fechaPuntero.setHours(0)))
          {
            this.alertSave = true
          }
          else
          {
            this.diasYaseleccionados.push(Object.assign({}, selectedItem))
          }
        }
        else 
        {
          /****************************************************************************
           * Modificación: si el día escogido ya estaba seleccionado, es el caso      *
           * de unclick, por lo que se realiza el borrado de ese día de la lista      *
           * "selectedCalendarItemsList".                                             *
           ****************************************************************************/

          if(this.selectedCalendarItemsList.find(item =>
            item.fechaCalendario.setHours(0) === fechaFin.setHours(0))){

            const el = (item) => item.fechaCalendario.setHours(0) === fechaFin.setHours(0)
            let j = this.selectedCalendarItemsList.findIndex(el)

            this.selectedCalendarItemsList.splice(j, 1)
            this.diasYaseleccionados.splice(j, 1)
          }
        }
        fechaPuntero.setDate(fechaPuntero.getDate() + 1)
      }

      this.calendarKey = this.calendarKey + 1

    },
    validateDeleteCalendar() {
      if (this.selectedCalendarItemsList.length !== 0) {
        this.gestionAvisos(
          'question',
          this.$t('tDeleteItem'),
          this.$t('lDeleteCalendarItem').toString().replace('%1', this.selectedTypeOfDay.currentValue),
          true,
          true
        );

        this.$refs.modalDialog.popUpPromise()
          .then(async (result) => {
            if (result.isConfirmed) {
              if (this.selectedTypeOfDay.currentValue === this.typesOfDay.fechaCaducidad.idNombre) {
                const seleccionada = new Date(this.selectedCalendarItemsList[0].fechaCalendario);
                const fechaCaducidad = new Date(this.fechaCaducidad.defaultValue);
                fechaCaducidad.setHours(0)
                if(fechaCaducidad.toString() == seleccionada.toString()){
                  await this.deleteFechaCaducidad(this.selectedYear);
                  this.selectedCalendarItemsList = []             
                  this.fechaCaducidad.defaultValue = null
                  this.hayFechaDeCaducidad = false            
                  this.calendarKey = this.calendarKey + 1
                  this.$refs.formDaySelector.reset()
                } else {
                  this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('lExpirationInfo'), false, false)
                }
              } else {
                await this.deleteCalendar(this.selectedCalendarItemsList);
              };
            }
          });

      }


    },

    /*************************************************************
     * Modificación: método para activar los calendarios de los  *
     * años sucesivos al actual. Se mostrará un aviso del        *
     * año que se ha activado. Se podrán realizar gestiones      *
     * en los calendarios desde el año actual hasta el           *
     * seleccionado (ambos inclusive).                           *
     *************************************************************/

    activateCalendar(idOficina, periodo){

      calendarioService.activarCalendario(idOficina,periodo)
        .then((response) => {
          this.$refs.form.resetValidation();
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lCalendarioActivado').toString().replace('%1', response.data), false, false)
          this.jornadaIntensivaActivo=false
          this.jornadaNormalActivo=false
        })

        .catch((error) => {
          this.cancelForm()
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    deactivateCalendar(idOficina, periodo){
      calendarioService.desactivarCalendario(idOficina,periodo)
        .then((response) => {
          this.$refs.form.resetValidation();
          this.jornadaIntensivaActivo=true
          this.jornadaNormalActivo=true
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lCalendarioDesactivado').toString().replace('%1', response.data), false, false)
        })

        .catch((error) => {
          this.cancelForm()
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    validateSaveCalendar() {

      if (this.selectedTypeOfDay.currentValue === "Día Festivo" || this.selectedTypeOfDay.currentValue === "Días Future") {
        //this.saveCalendar(this.selectedCalendarItemsList)
        this.gestionAvisos('warning', this.$t('tSaveItem'),
          this.$t('lAlertSaveCalendarItem').toString().replace('%1', this.selectedTypeOfDay.currentValue),
          true, true)
        this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              if (!this.$refs.formDaySelector.validate() /*|| this.selectedCalendarItemsList.length === 0*/
                || !this.$refs.form.validate()) return

              if (this.horasJornadaEspecial.defaultValue === null
                || this.horasJornadaNormal.defaultValue === null) {
                this.gestionAvisos('warning', this.$t('tOkAlert'), this.$t('lSaveWorkdayBeforeUpdatingCalendar'), false, false)
                return
              }
              if (this.selectedTypeOfDay.currentValue === this.typesOfDay.fechaCaducidad.idNombre) {
                this.saveVacationData({
                  periodoAplicacion: this.selectedYear,
                  fechaCaducidad: this.fechaCaducidad.currentValue,
                })
                this.hayFechaDeCaducidad = true
              } 

              /******************************************************************************************************
               * Modificación: se mostrará un mensaje de error cuando se hayan seleccionado días nuevos             *
               * junto a días que ya estaban seleccionados previamente como día future, festivo o jornada especial  *
               * y se intente guardar. Recordar que al eliminar ocurre lo mismo.                                    *
               ******************************************************************************************************/

              if(this.alertSave == true){            
                this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('lCalendarError'), false, false)
                this.alertSave = false
                this.diasYaseleccionados = [] //Se debe limpiar la lista de días ya seleccionados para que se permita volver a clicar sobre ellos.
              }     
              else {
                this.saveCalendar(this.selectedCalendarItemsList)
              }
            } else if (result.isDismissed) {
              this.closeDelete()
            }
          })
      } else {
        if (!this.$refs.formDaySelector.validate() || this.selectedCalendarItemsList.length === 0
          || !this.$refs.form.validate()) return

        if (this.horasJornadaEspecial.defaultValue === null
          || this.horasJornadaNormal.defaultValue === null) {
          this.gestionAvisos('warning', this.$t('tOkAlert'), this.$t('lSaveWorkdayBeforeUpdatingCalendar'), false, false)
          return
        }

        if (this.selectedTypeOfDay.currentValue === this.typesOfDay.fechaCaducidad.idNombre) {
          this.saveVacationData({
            periodoAplicacion: this.selectedYear,
            fechaCaducidad: this.fechaCaducidad.currentValue,
          })
          this.hayFechaDeCaducidad = true
        } else {
          this.saveCalendar(this.selectedCalendarItemsList)
        }
      }


    },
    validateSaveForm() {
      let tiposJornadasList = null
      let datosVacaciones = null
      if (this.isWorkdayHoursModified() && this.$refs.form.validate()) {
        tiposJornadasList = []
        let jornada = {
          idTipoJornada: null,
          nombre: this.selectedTypeOfDay.currentValue,
          horas: null,
          periodoAplicacion: this.selectedYear,
          idOficina: this.selectedOffice.id
        }
        if (this.horasJornadaNormal.currentValue !== this.horasJornadaNormal.defaultValue) {
          jornada.nombre = JORNADA_NORMAL
          jornada.horas = this.horasJornadaNormal.currentValue
          tiposJornadasList.push(Object.assign({}, jornada))
        }
        if (this.horasJornadaEspecial.currentValue !== this.horasJornadaEspecial.defaultValue) {
          jornada.nombre = JORNADA_ESPECIAL
          jornada.horas = this.horasJornadaEspecial.currentValue
          tiposJornadasList.push(Object.assign({}, jornada))
        }
      }
      if (this.isVacationDaysModified() && this.$refs.formVacationsDays.validate()) {
        datosVacaciones = {
          diasVacaciones: this.diasVacaciones.currentValue,
          periodoAplicacion: this.selectedYear
        }
      }
      if (tiposJornadasList !== null && datosVacaciones !== null) {
        this.saveWorkdayHoursAndVacationData(tiposJornadasList, datosVacaciones)
      } else if (tiposJornadasList === null && datosVacaciones !== null) {
        this.saveVacationData(datosVacaciones)
      } else if (tiposJornadasList !== null && datosVacaciones === null) {
        this.saveWorkdayHours(tiposJornadasList)
      }
    },
    cancelForm() {
      this.horasJornadaNormal.currentValue = this.horasJornadaNormal.defaultValue
      this.horasJornadaEspecial.currentValue = this.horasJornadaEspecial.defaultValue
      this.diasVacaciones.currentValue = this.diasVacaciones.defaultValue

      this.$refs.form.resetValidation()
      this.$refs.formVacationsDays.resetValidation()
    },
    cancelCalendar() {
      this.selectedCalendarItemsList = []
      this.diasYaseleccionados = []
      this.fechaCaducidad.currentValue = this.fechaCaducidad.defaultValue
      this.calendarKey = this.calendarKey + 1
      this.$refs.formDaySelector.reset()
    },
    saveWorkdayHoursAndVacationData(tiposJornadasList, datosVacaciones) {
      calendarioService.updateWorkdayHoursAndVacationDays(tiposJornadasList, datosVacaciones)
        .then((response) => {
          this.diasVacaciones.currentValue = response.data.datosVacaciones.diasVacaciones
          this.diasVacaciones.defaultValue = response.data.datosVacaciones.diasVacaciones

          let jornadaIntensiva = response.data.tiposJornadasList.find(item => item.nombre === JORNADA_ESPECIAL)
          let jornadaNormal = response.data.tiposJornadasList.find(item => item.nombre === JORNADA_NORMAL)

          this.horasJornadaNormal.currentValue = jornadaNormal ? jornadaNormal.horas : this.horasJornadaNormal.defaultValue
          this.horasJornadaEspecial.currentValue = jornadaIntensiva ? jornadaIntensiva.horas : this.horasJornadaEspecial.defaultValue

          this.horasJornadaNormal.defaultValue = this.horasJornadaNormal.currentValue
          this.horasJornadaEspecial.defaultValue = this.horasJornadaEspecial.currentValue

          this.$refs.formVacationsDays.resetValidation();
          this.$refs.form.resetValidation();
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
        })
        .catch((error) => {
          this.cancelForm()
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    saveWorkdayHours(tiposJornadasList) {
      calendarioService.updateWorkdayTypesHours(tiposJornadasList)
        .then((response) => {
          let jornadaIntensiva = response.data.find(item => item.nombre === JORNADA_ESPECIAL)
          let jornadaNormal = response.data.find(item => item.nombre === JORNADA_NORMAL)

          this.horasJornadaNormal.currentValue = jornadaNormal ? jornadaNormal.horas : this.horasJornadaNormal.currentValue
          this.horasJornadaEspecial.currentValue = jornadaIntensiva ? jornadaIntensiva.horas : this.horasJornadaEspecial.currentValue

          this.horasJornadaNormal.defaultValue = this.horasJornadaNormal.currentValue
          this.horasJornadaEspecial.defaultValue = this.horasJornadaEspecial.currentValue

          this.$refs.form.resetValidation();
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
        })

        .catch((error) => {
          this.cancelForm()
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    saveVacationData(datosVacaciones) {
      calendarioService.updateVacationData(datosVacaciones)
        .then((response) => {
          if (datosVacaciones.fechaCaducidad !== null) {
            this.fechaCaducidad.currentValue = response.data.fechaCaducidad
            this.fechaCaducidad.defaultValue = response.data.fechaCaducidad

            this.cancelCalendar()
            this.calendarKey = this.calendarKey + 1
          }
          if (datosVacaciones.diasVacaciones !== null) {
            this.diasVacaciones.currentValue = response.data.diasVacaciones
            this.diasVacaciones.defaultValue = response.data.diasVacaciones

            this.$refs.formVacationsDays.resetValidation();
          }
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
        })
        .catch((error) => {
          this.cancelForm()
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    saveCalendar(calendarItemsList) {
      calendarioService.updateCalendar(calendarItemsList)
        .then(() => {

          /**********************************************************************************************
           * Modificación: esta sección del código corresponde concretamente al guardado de los días    *
           * de jornada especial. Se realiza el mismo procedimiento de comprobar el valor de la         *
           * variable "alertSave".                                                                      *
           **********************************************************************************************/

          if(this.alertSave == true){            
              this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('lCalendarError'), false, false)
              this.alertSave = false
              this.diasYaseleccionados = []
          }  
          else{          
            this.cancelCalendar()
            this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
            this.fetchVacationData(this.selectedOffice.id, this.selectedYear)
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterCalendar'), false, false)
          }
        })
        .catch((error) => {
          this.cancelCalendar()
          this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.data.errorKey), false, false)
        })

    },
    deleteFechaCaducidad(year) {
      calendarioService.deleteFechaCaducidad(year);

    },
    deleteCalendar(calendarItemsList) {
      calendarioService.deleteCalendar(calendarItemsList)
        .then(() => {
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lUnRegisterCalendar'), false, false)
          this.cancelCalendar()
          this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
          this.fetchVacationData(this.selectedOffice.id, this.selectedYear)

        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.data["errorKey"]), false, false)
          this.cancelCalendar()
          this.fetchCalendar(this.selectedOffice.id, this.selectedYear)

        })
    },
    // deleteFechaCaducidad(calendarItemsList) {
    //   calendarioService.deleteFechaCaducidad(calendarItemsList)
    //       .then(() => {
    //         this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
    //         //this.cancelCalendar()
    //         this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
    //         this.fetchVacationData(this.selectedOffice.id, this.selectedYear)
    //       })
    //       .catch((error) => {
    //         this.gestionAvisos('error', this.$t('tErrorAlert'),
    //             this.$t('e' + error.response.headers["errorKey"]), false, false)
    //         this.cancelCalendar()
    //         this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
    //       })
    // },
    isWorkdayHoursModified() {
      return this.horasJornadaNormal.currentValue !== this.horasJornadaNormal.defaultValue
        || this.horasJornadaEspecial.currentValue !== this.horasJornadaEspecial.defaultValue
    },
    isVacationDaysModified() {
      return this.diasVacaciones.currentValue !== this.diasVacaciones.defaultValue
    },
    fetchMaxAplicacionPeriodo(idOffice) {
      calendarioService.getMaxAplicacionPeriodo(idOffice)
        .then(response => {
          this.maxYear = response.data
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    comprobarCalendario(){
      if(this.calendarioVacacionesPeriodoActivo && this.jornadaIntensivaActivo && this.jornadaNormalActivo){
        this.calendarioActivo = true
        
      }
      else{
        this.calendarioActivo = false
      }
    },
    customDayRendererLight: function (element, date) {
      let isDateWeekend = date.getDay() === 0 || date.getDay() === 6
      let isExpirationDate = this.fechaCaducidad.defaultValue
        ? new Date(this.fechaCaducidad.defaultValue).getFullYear() === date.getFullYear()
        && new Date(this.fechaCaducidad.defaultValue).getMonth() === date.getMonth()
        && new Date(this.fechaCaducidad.defaultValue).getDate() === date.getDate()
        : false;
      let calendarItem = this.fetchedCalendarItemsList.find(item =>
        new Date(item.fechaCalendario).setHours(0) === date.setHours(0))

      let isDateSelected = this.selectedCalendarItemsList.find(item =>
        item.fechaCalendario.setHours(0) === date.setHours(0)) !== undefined

      //element.style.color = '#000000';


      if (calendarItem !== undefined && !isDateWeekend) {
        if (calendarItem.tipoDia == null) {
          if (calendarItem.tipoJornada.nombre === JORNADA_ESPECIAL) {
            element.parentElement.style.backgroundColor = '#E6FBFE'

          }
        } else {
          if (calendarItem.tipoDia.nombre === 'Dia Future') {
            element.parentElement.style.backgroundColor = 'rgb(2, 111, 193,0.12)';
            element.style.color = '#026fc1';
          }
          if (calendarItem.tipoDia.nombre === 'Dia Festivo') {
            element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.1)';
            element.style.color = '#F5207C';
          }
        }
      }

      if (isExpirationDate) {
        element.parentElement.style.backgroundColor = '#909090'
        element.parentElement.style.color = '#000000'
      }
      if (isDateSelected) {

        /******************************************************************************
         * Modificación: los días que estén guardados en "selectedCalendarItemsList"  *
         * son los que se deben marcar en gris porque son los que han                 *
         * sido seleccionados por el usuario.                                         *
         ******************************************************************************/

        //element.parentElement.style.backgroundColor = 'rgb(7, 16, 33, 0.6)'
        //element.parentElement.className = 'day bold disabled'
        element.parentElement.style.backgroundColor = '#9E9E9E'
        element.parentElement.style.color = '#000000'
      }
      if (isDateWeekend) {
        element.parentElement.style.backgroundColor = '#D6D6D6'
      }

      /*****************************************************************************
       * Modificación: si el año seleccionado es mayor que el actual, no se podrá  *
       * realizar ninguna gestión en el calendario hasta que no esté habilitado,   *
       * es decir, que se debe pulsar el botón de activación. Se podrán realizar   *
       * gestiones desde el calendario del año actual hasta el último año que      *
       * se haya indicado al pulsar el botón.                                      *
       *****************************************************************************/

       if(this.selectedYear > new Date().getFullYear())
      {
        if(!(this.selectedYear >= new Date().getFullYear() && this.selectedYear <= this.maxYear))
        {
          element.parentElement.className = 'day disabled'
        }
        else 
        {          
          element.parentElement.className = 'day bold'
        }
      }

      if (date <= new Date()) {
        //element.parentElement.className = 'day disabled'
        if (calendarItem !== undefined && !isDateWeekend) {
          if (calendarItem.tipoDia == null) {
            if (calendarItem.tipoJornada.nombre === JORNADA_ESPECIAL) {
              element.parentElement.style.backgroundColor = '#E6FBFE'
            }
          } else {
            if (calendarItem.tipoDia.nombre === 'Dia Future') {
              element.parentElement.style.backgroundColor = 'rgb(2, 111, 193,0.12)';
              element.style.color = '#026fc1';
            }
            if (calendarItem.tipoDia.nombre === 'Dia Festivo') {
              element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.1)';
              element.style.color = '#F5207C';
            }
          }
        }
      }
    },
    customDayRendererDark: function (element, date) {
      let isDateWeekend = date.getDay() === 0 || date.getDay() === 6
      let isExpirationDate = this.fechaCaducidad.defaultValue
        && new Date(this.fechaCaducidad.defaultValue).getFullYear() === date.getFullYear()
        && new Date(this.fechaCaducidad.defaultValue).getMonth() === date.getMonth()
        && new Date(this.fechaCaducidad.defaultValue).getDate() === date.getDate()
      let calendarItem = this.fetchedCalendarItemsList.find(item =>
        new Date(item.fechaCalendario).setHours(0) === date.setHours(0))

      let isDateSelected = this.selectedCalendarItemsList.find(item =>
        item.fechaCalendario.setHours(0) === date.setHours(0)) !== undefined

      //element.style.color = '#FFFFFF';


      if (calendarItem !== undefined && !isDateWeekend) {
        if (calendarItem.tipoDia == null) {
          if (calendarItem.tipoJornada.nombre === JORNADA_ESPECIAL) {
            element.parentElement.style.backgroundColor = '#123142'
          }
        } else {
          if (calendarItem.tipoDia.nombre === 'Dia Future') {
            element.parentElement.style.backgroundColor = 'rgb(2, 140, 245, 0.4)';
            element.style.color = '#C2E5FF';
          }
          if (calendarItem.tipoDia.nombre === 'Dia Festivo') {
            element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.4)';
            element.style.color = 'rgb(245, 32, 124)'

          }
        }
      }

      if (isExpirationDate) {
        element.parentElement.style.backgroundColor = '#9E9E9E'
        element.parentElement.style.color = '#000000'
      }
      if (isDateSelected) {

        /******************************************************************************
         * Modificación: los días que estén guardados en "selectedCalendarItemsList"  *
         * son los que se deben marcar en gris porque son los que han                 *
         * sido seleccionados por el usuario.                                         *
         ******************************************************************************/

        element.parentElement.style.backgroundColor = '#9E9E9E'
        element.parentElement.style.color = '#000000'
      }
      if (isDateWeekend) {
        element.parentElement.style.backgroundColor = '#0A1A26'
      }

      /*****************************************************************************
       * Modificación: si el año seleccionado es mayor que el actual, no se podrá  *
       * realizar ninguna gestión en el calendario hasta que no esté habilitado,   *
       * es decir, que se debe pulsar el botón de activación. Se podrán realizar   *
       * gestiones desde el calendario del año actual hasta el último año que      *
       * se haya indicado al pulsar el botón.                                      *
       *****************************************************************************/

      if(this.selectedYear > new Date().getFullYear())
      {
        if(!(this.selectedYear >= new Date().getFullYear() && this.selectedYear <= this.maxYear))
        {
          element.parentElement.className = 'day disabled'
        }
        else 
        {          
          element.parentElement.className = 'day bold'
        }
      }

      if (date <= new Date()) {
        if (calendarItem !== undefined && !isDateWeekend) {
          if (calendarItem.tipoDia == null) {
            if (calendarItem.tipoJornada.nombre === JORNADA_ESPECIAL) {
              element.parentElement.style.backgroundColor = '#123142'
            }
          } else {
            if (calendarItem.tipoDia.nombre === 'Dia Future') {
              element.parentElement.style.backgroundColor = 'rgb(2, 140, 245, 0.4)';
              element.style.color = '#C2E5FF';

            }
            if (calendarItem.tipoDia.nombre === 'Dia Festivo') {
              element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.4)';
              element.style.color = 'rgb(245, 32, 124)'

            }
          }
        }
      }
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  }
}
</script>
<style></style>
