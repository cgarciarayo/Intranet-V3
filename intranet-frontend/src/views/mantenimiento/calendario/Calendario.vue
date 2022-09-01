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
    <v-card elevation="0" color="background3" class="rounded-xl pa-5 mb-5">
      <v-row class=" px-5">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-row class=" px-5 justify-space-around">
        <v-col cols="4">
          <!-- Seleccion de MADRID -->
          <v-row justify="center">
            <v-hover>
              <template v-slot:default="{ hover }">
                <v-img
                    :src="require('@/assets/oficinaMadrid.png')"
                    :aspect-ratio="16/9"
                    max-height="250px"
                    max-width="350px"
                    style="border-style: solid ; border-color: black ; border-radius: 25px"
                    @click="changeOffice(offices.madrid)"
                >
                  <v-overlay
                      v-if="hover || selectedOffice===offices.madrid"
                      absolute
                      color="#0B6EEF"
                  >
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
                <v-img
                    :src="require('@/assets/oficinaCuenca.png')"
                    :aspect-ratio="16/9"
                    max-height="250px"
                    max-width="350px"
                    style="border-style: solid ; border-color: black ; border-radius: 25px"
                    @click="changeOffice(offices.cuenca)"
                >
                  <v-overlay
                      v-if="hover || selectedOffice===offices.cuenca"
                      absolute
                      color="#0B6EEF"
                  >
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
    <v-card v-show="selectedOffice" :loading="!isCalendarLoaded"
            elevation="0" color="background3" class="rounded-xl pt-5">
      <v-container fluid>
        <!-- Formulario horas de los tipos de jornada -->
        <v-row>
          <v-container fluid>
            <v-form ref="form">
              <v-row>
                <v-col>
                  <v-text-field
                      class="text-field-class"
                      :disabled="selectedYear <= new Date().getFullYear()"
                      v-model.number="horasJornadaNormal.currentValue"
                      :rules="[rules.validations.required, rules.validations.noNegativeValue, rules.maxHoursWorkday]"
                      type="number"
                      :label="$t('lWorkingScheduleNormal')"
                      :placeholder="$t('lHours')"
                      outlined
                      required
                      prepend-inner-icon="mdi-clock"
                  ></v-text-field>
                </v-col>
                <v-col>
                  <v-text-field
                      class="text-field-class"
                      :disabled="selectedYear <= new Date().getFullYear()"
                      v-model.number="horasJornadaIntensiva.currentValue"
                      :rules="[rules.validations.required, rules.validations.noNegativeValue, rules.maxHoursWorkday]"
                      type="number"
                      :label="$t('lWorkingScheduleIntensive')"
                      :placeholder="$t('lHours')"
                      outlined
                      required
                      prepend-inner-icon="mdi-clock"
                  ></v-text-field>
                </v-col>
                <v-col>
                  <v-text-field
                      class="text-field-class"
                      :disabled="selectedYear <= new Date().getFullYear()"
                      v-model.number="horasJornadaReducida.currentValue"
                      :rules="[rules.validations.required, rules.validations.noNegativeValue, rules.maxHoursWorkday]"
                      type="number"
                      :label="$t('lWorkingScheduleReduced')"
                      :placeholder="$t('lHours')"
                      outlined
                      required
                      prepend-inner-icon="mdi-clock"
                  ></v-text-field>
                </v-col>
                <v-col>
                  <v-form ref="formVacationsDays">
                    <v-text-field
                        class="text-field-class"
                        :disabled="selectedYear <= new Date().getFullYear()"
                        v-model.number="diasVacaciones.currentValue"
                        :rules="[rules.validations.required, rules.validations.noNegativeValue, rules.maxFutureVacationDays]"
                        type="number"
                        :label="$t('lHolidayDays')"
                        :placeholder="$t('lDays')"
                        outlined
                        required
                        prepend-inner-icon="mdi-counter"
                    ></v-text-field>
                  </v-form>
                </v-col>
                <v-col md="auto" class="mt-n3">
                  <v-btn
                      v-show="isVacationDaysModified() || isWorkdayHoursModified()"
                      class="ma-5"
                      :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                      @click="cancelForm"
                  >
                    {{ $t('bCancel') }}
                  </v-btn>
                  <v-btn
                      v-show="isVacationDaysModified() || isWorkdayHoursModified()"
                      class="ma-5"
                      color="primary"
                      @click="validateSaveForm"
                  >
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
              <v-autocomplete
                  class="text-field-class" outlined
                  v-model="selectedTypeOfDay.currentValue"
                  :items="Object.values(typesOfDay)"
                  :rules="[rules.validations.required]"
                  item-text="nombre"
                  :placeholder="$t('lType')"
                  :label="$t('lTypeOfDay')"
                  required
                  append-icon="mdi-calendar"
                  @change="changeTypeOfDay"
              >
              </v-autocomplete>
            </v-form>
          </v-col>
        </v-row>
        <!-- Leyendas de dias del calendario
        <v-row>
          <v-col class="text-center">
            {{  $t('lWorkingScheduleIntensive') }}
            <span style="background-color: #F3F7FB; border-radius: 3px; padding-left:19px; margin-left:5px"></span>
          </v-col>
          <v-col class="text-center">
            {{  $t('lWorkingScheduleReduced') }}
            <span style="background-color:#F4D03F;  border-radius: 3px; padding-left:19px; margin-left:5px"></span>
          </v-col>
          <v-col class="text-center">
            {{ $t('lDayFuture') }}
            <span style="background-color:#026FC1; border-radius: 3px;  padding-left:19px; margin-left:5px"></span>
          </v-col>
          <v-col class="text-center">
            {{ $t('lDayFestive') }}
            <span style="background-color:#F5207C; border-radius: 3px; padding-left:19px; margin-left:5px"></span>
          </v-col>
          <v-col class="text-center">
            {{ $t('lExpiration') }}
            <span style="background-color: #909090; border-radius: 3px; padding-left:19px; margin-left:5px" ></span>
          </v-col>
        </v-row>-->
        <!-- Calendario -->
        <v-row justify="center">
          <v-col md="auto">
            <!--<Calendar
                v-show="isCalendarLoaded"
                :key="calendarKey"
                :data-source="fetchedCalendarItemsList"
                :language="$i18n.locale"
                :min-date="new Date(new Date().getFullYear()-1,0,1)"
                :max-date="new Date(new Date().getFullYear()+1,11,31)"
                :year="selectedYear"
                :disabled-week-days="[0,6]"
                :enable-range-selection="selectedTypeOfDay.currentValue !== typesOfDay.fechaCaducidad"
                render-style="custom"
                :custom-day-renderer="customDayRenderer"
                :allow-overlap="false"
                @select-range="selectDays"
                @click-day="selectDays"
                @year-changed.self="changeCalendarYear"
            >
            </Calendar>-->
            <calendario
                class="mt-3"
                id="calendarRRHHLight"
                v-show="isCalendarLoaded && !isDark"
                :calendar-key="calendarKey"
                :data-source-calendar="fetchedCalendarItemsList"
                :custom-day-render="customDayRendererLight"
                :selected-year="selectedYear"
                :allow-overlap="false"
                :days-selected="selectDays"
                :change-calendar-year="changeCalendarYear"
            >
            </calendario>
            <calendario
                class="mt-3"
                id="calendarRRHHDark"
                v-show="isCalendarLoaded && isDark"
                :calendar-key="calendarKey"
                :data-source-calendar="fetchedCalendarItemsList"
                :custom-day-render="customDayRendererDark"
                :selected-year="selectedYear"
                :allow-overlap="false"
                :days-selected="selectDays"
                :change-calendar-year="changeCalendarYear"
            >
            </calendario>
          </v-col>
        </v-row>
        <v-row justify="start" v-show="selectedCalendarItemsList.length !== 0">
          <v-col md="auto">
            <v-btn
                class="ma-3"
                color="primary"
                @click="validateSaveCalendar"
            >
              {{ $t('bSave') }}
            </v-btn>
            <v-btn
                v-show="selectedTypeOfDay.currentValue && selectedTypeOfDay.currentValue !== typesOfDay.fechaCaducidad.idNombre"
                class="ma-3"
                :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                @click="validateDeleteCalendar"
            >
              {{ $t('ttDelete') }}
            </v-btn>
            <v-btn
                class="ma-3"
                :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                @click="cancelCalendar"
            >
              {{ $t('bCancel') }}
            </v-btn>
          </v-col>
        </v-row>
      </v-container>
    </v-card>
  </div>
</template>

<script>
import {calendarioService} from "@/services/mantenimiento/calendario.service";
import validations from '@/mixins/validations'
import Calendar from 'v-year-calendar';
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import dialogAvisos from "@/components/Avisos/Dialog";
import calendario from "@/components/Calendario/Calendar"

const JORNADA_INTENSIVA = "Jornada Intensiva"
const JORNADA_REDUCIDA = "Jornada Reducida"
const JORNADA_NORMAL = "Jornada Normal"
const DIA_FUTURE = "Días Future"
const DIA_FESTIVO = "Días Festivo"
const FECHA_CADUCIDAD = "Fecha Caducidad"

export default {
  components: {
    //Calendar,
    dialogAvisos,
    calendario
  },
  data () {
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

      calendarKey: 0,
      selectedOffice: null,
      selectedTypeOfDay: {
        currentValue: null,
        defaultValue: null,
      },
      selectedYear: new Date().getFullYear(),
      selectedCalendarItemsList: [],
      fetchedCalendarItemsList: [],
      isCalendarLoaded: false,
      horasJornadaNormal: {
        currentValue: null,
        defaultValue: null,
      },
      horasJornadaReducida: {
        currentValue: null,
        defaultValue: null,
      },
      horasJornadaIntensiva: {
        currentValue: null,
        defaultValue: null,
      },
      fechaCaducidad:{
        currentValue: null,
        defaultValue: null,
      },
      diasVacaciones:{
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
      typesOfDay:{
        diaFuture: {
          id: '1',
          idNombre: DIA_FUTURE,
          nombre: this.$t('lDayFuture'),
          color: "#5DADE2"
        },
        diaFestivo:{
          id: '2',
          idNombre: DIA_FESTIVO,
          nombre: this.$t('lDayFestive'),
          color: "#D98880"
        },
        fechaCaducidad:{
          idNombre: FECHA_CADUCIDAD,
          nombre: this.$t('lExpiration'),
          color: "#546E7A"
        },
        jornadaIntensiva:{
          idNombre: JORNADA_INTENSIVA,
          nombre: this.$t('lWorkingScheduleIntensive'),
          color: "#2ECC71"
        },
        jornadaReducida:{
          idNombre: JORNADA_REDUCIDA,
          nombre: this.$t('lWorkingScheduleReduced'),
          color: "#F4D03F"
        },
      }
    }
  },

  methods: {
    //Método para llamar al dialog de los avisos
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
    //Método para cargar los dias en el calendario
    loadCalendar(office, year) {
      this.isCalendarLoaded = false

      this.fetchedCalendarItemsList = []
      this.selectedCalendarItemsList = []

      this.fetchCalendar(office.id, year)
      this.fetchWorkdayHours(office.id, year)
      this.fetchVacationData(office.id, year)

      let options = {duration:2000}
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
            this.gestionAvisos( 'error', this.$t('tErrorAlert') ,
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    fetchWorkdayHours(idOffice, year) {
      calendarioService.getWorkdayHoursByIdOfficeAndYear(idOffice, year)
          .then((response) => {
            let jornadaReducida = response.data.find(item => item.nombre === JORNADA_REDUCIDA)
            let jornadaIntensiva = response.data.find(item => item.nombre === JORNADA_INTENSIVA)
            let jornadaNormal = response.data.find(item => item.nombre === JORNADA_NORMAL)

            this.horasJornadaNormal.currentValue = jornadaNormal ? jornadaNormal.horas : null
            this.horasJornadaReducida.currentValue = jornadaReducida ? jornadaReducida.horas : null
            this.horasJornadaIntensiva.currentValue = jornadaIntensiva ? jornadaIntensiva.horas : null

            this.horasJornadaNormal.defaultValue = this.horasJornadaNormal.currentValue
            this.horasJornadaReducida.defaultValue = this.horasJornadaReducida.currentValue
            this.horasJornadaIntensiva.defaultValue = this.horasJornadaIntensiva.currentValue

            this.$refs.form.resetValidation()
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert') ,
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    fetchVacationData(idOffice, year) {
      calendarioService.getVacationDataByIdOfficeAndYear(idOffice, year)
          .then((response) => {
            this.diasVacaciones.currentValue = response.data.diasVacaciones
            this.fechaCaducidad.currentValue = response.data.fechaCaducidad
            this.diasVacaciones.defaultValue = response.data.diasVacaciones
            this.fechaCaducidad.defaultValue = response.data.fechaCaducidad

            this.calendarKey = this.calendarKey + 1
            this.$refs.formVacationsDays.resetValidation()
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert') ,
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    //Método cuando se cambia de oficina
    changeOffice(newOffice){
        this.selectedOffice = newOffice
        this.loadCalendar(newOffice, this.selectedYear)
    },
    //Método cuando el selector cambia de tipo de día
    changeTypeOfDay(newTypeOfDay){
      if (this.selectedCalendarItemsList.length!==0
          && this.selectedTypeOfDay.currentValue !== this.selectedTypeOfDay.defaultValue){
        this.selectedTypeOfDay.currentValue = Object.assign({},this.selectedTypeOfDay.defaultValue)
        this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lSaveChangesBeforeModifyTypeOfDay'), false, false)
      }
      else{
        this.selectedTypeOfDay.defaultValue = newTypeOfDay
      }
    },
    //Método cuando se cambia de año el calendario
    changeCalendarYear(event){
      if(this.selectedOffice !== null) {
        if(this.selectedYear !== event.currentYear) {
          this.selectedYear = event.currentYear
          this.loadCalendar(this.selectedOffice, this.selectedYear)
        }
      }
    },
    //Días seleccionados
    selectDays(event){
      if(!this.$refs.formDaySelector.validate()) return

      let fechaPuntero = new Date(event.startDate !== undefined? event.startDate : event.date)
      let fechaFin = new Date(event.endDate !== undefined? event.endDate : event.date)
      let selectedItem = {
        idCalendario: null,
        fechaCalendario: fechaPuntero,
        tipoJornada: this.selectedTypeOfDay.currentValue === JORNADA_REDUCIDA
                  || this.selectedTypeOfDay.currentValue === JORNADA_INTENSIVA ?
            { periodoAplicacion: this.selectedYear, idOficina: this.selectedOffice.id, nombre: this.selectedTypeOfDay.currentValue } :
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
      if(this.selectedTypeOfDay.currentValue === this.typesOfDay.fechaCaducidad.idNombre){
        this.selectedCalendarItemsList = []
        this.fechaCaducidad.currentValue = event.date
      }

      while (fechaPuntero <= fechaFin){
        // Solo guardamos fechas que no sean findes y que no esten ya seleccionadas
        if (!(fechaPuntero.getDay() === 0 || fechaPuntero.getDay() === 6)
          && !this.selectedCalendarItemsList.find(item =>
                item.fechaCalendario.setHours(0) === fechaPuntero.setHours(0))){

          selectedItem.fechaCalendario = new Date(fechaPuntero)
          this.selectedCalendarItemsList.push(Object.assign({},selectedItem))
        }
        fechaPuntero.setDate(fechaPuntero.getDate()+1)
      }

      this.calendarKey = this.calendarKey + 1

    },
    validateDeleteCalendar(){
      if(this.selectedCalendarItemsList.length !== 0){
        this.gestionAvisos(
            'question',
            this.$t('tDeleteItem'),
            this.$t('lDeleteCalendarItem').toString().replace('%1', this.selectedTypeOfDay.currentValue.nombre),
            true,
            true)
            this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed) {
                  this.deleteCalendar(this.selectedCalendarItemsList)
                }
              })
      }
    },
    validateSaveCalendar(){
     if( this.selectedTypeOfDay.currentValue.nombre === "Día Festivo" ||this.selectedTypeOfDay.currentValue.nombre === "Día Future") {
       this.gestionAvisos('warning', this.$t('tSaveItem'),
           this.$t('lAlertSaveCalendarItem').toString().replace('%1', this.selectedTypeOfDay.currentValue.nombre),
           true, true)
           this.$refs.modalDialog.popUpPromise()
               .then((result) => {
                 if (result.isConfirmed) {
                   if (!this.$refs.formDaySelector.validate() || this.selectedCalendarItemsList.length === 0
                       || !this.$refs.form.validate()) return

                   if (this.horasJornadaReducida.defaultValue == null || this.horasJornadaIntensiva.defaultValue === null
                       || this.horasJornadaNormal.defaultValue === null) {
                     this.gestionAvisos('warning', this.$t('tOkAlert'), this.$t('lSaveWorkdayBeforeUpdatingCalendar'), false, false)
                     return
                   }
                   if (this.selectedTypeOfDay.currentValue === this.typesOfDay.fechaCaducidad.idNombre) {
                     this.saveVacationData({
                       periodoAplicacion: this.selectedYear,
                       fechaCaducidad: this.fechaCaducidad.currentValue,
                     })
                   } else {
                     this.saveCalendar(this.selectedCalendarItemsList)
                   }
                 } else if (result.isDismissed) {
                   this.closeDelete()
                 }
              })
     }
     else{
       if(!this.$refs.formDaySelector.validate() || this.selectedCalendarItemsList.length === 0
           || !this.$refs.form.validate()) return

       if(this.horasJornadaReducida.defaultValue == null || this.horasJornadaIntensiva.defaultValue === null
           || this.horasJornadaNormal.defaultValue === null){
         this.gestionAvisos('warning', this.$t('tOkAlert'), this.$t('lSaveWorkdayBeforeUpdatingCalendar'), false, false)
         return
       }

       if(this.selectedTypeOfDay.currentValue === this.typesOfDay.fechaCaducidad.idNombre){
         this.saveVacationData({
           periodoAplicacion: this.selectedYear,
           fechaCaducidad: this.fechaCaducidad.currentValue,
         })
       }
       else{
         this.saveCalendar(this.selectedCalendarItemsList)
       }
     }


    },
    validateSaveForm() {
      let tiposJornadasList = null
      let datosVacaciones = null
      if (this.isWorkdayHoursModified() && this.$refs.form.validate()) {
        tiposJornadasList = []
        let jornada ={
          idTipoJornada: null,
          nombre: null,
          horas: null,
          periodoAplicacion: this.selectedYear,
          idOficina: this.selectedOffice.id
        }
        if(this.horasJornadaNormal.currentValue !== this.horasJornadaNormal.defaultValue){
          jornada.nombre = JORNADA_NORMAL
          jornada.horas = this.horasJornadaNormal.currentValue
          tiposJornadasList.push(Object.assign({}, jornada))
        }
        if(this.horasJornadaIntensiva.currentValue !== this.horasJornadaIntensiva.defaultValue){
          jornada.nombre = JORNADA_INTENSIVA
          jornada.horas = this.horasJornadaIntensiva.currentValue
          tiposJornadasList.push(Object.assign({}, jornada))
        }
        if(this.horasJornadaReducida.currentValue !== this.horasJornadaReducida.defaultValue){
          jornada.nombre = JORNADA_REDUCIDA
          jornada.horas = this.horasJornadaReducida.currentValue
          tiposJornadasList.push(Object.assign({}, jornada))
        }
      }
      if (this.isVacationDaysModified() && this.$refs.formVacationsDays.validate()) {
        datosVacaciones = {
          diasVacaciones: this.diasVacaciones.currentValue,
          periodoAplicacion: this.selectedYear
        }
      }
      if(tiposJornadasList !== null && datosVacaciones !== null){
        this.saveWorkdayHoursAndVacationData(tiposJornadasList, datosVacaciones)
      }
      else if(tiposJornadasList === null && datosVacaciones !== null){
        this.saveVacationData(datosVacaciones)
      }
      else if(tiposJornadasList !== null && datosVacaciones === null){
        this.saveWorkdayHours(tiposJornadasList)
      }
    },
    cancelForm(){
      this.horasJornadaNormal.currentValue = this.horasJornadaNormal.defaultValue
      this.horasJornadaIntensiva.currentValue = this.horasJornadaIntensiva.defaultValue
      this.horasJornadaReducida.currentValue = this.horasJornadaReducida.defaultValue
      this.diasVacaciones.currentValue = this.diasVacaciones.defaultValue

      this.$refs.form.resetValidation()
      this.$refs.formVacationsDays.resetValidation()
    },
    cancelCalendar(){
      this.selectedCalendarItemsList = []
      this.fechaCaducidad.currentValue = this.fechaCaducidad.defaultValue
      this.calendarKey = this.calendarKey + 1
      this.$refs.formDaySelector.reset()
    },
    saveWorkdayHoursAndVacationData(tiposJornadasList, datosVacaciones) {
      calendarioService.updateWorkdayHoursAndVacationDays(tiposJornadasList, datosVacaciones)
          .then((response) => {
            this.diasVacaciones.currentValue = response.data.datosVacaciones.diasVacaciones
            this.diasVacaciones.defaultValue = response.data.datosVacaciones.diasVacaciones

            let jornadaReducida = response.data.tiposJornadasList.find(item => item.nombre === JORNADA_REDUCIDA)
            let jornadaIntensiva = response.data.tiposJornadasList.find(item => item.nombre === JORNADA_INTENSIVA)
            let jornadaNormal = response.data.tiposJornadasList.find(item => item.nombre === JORNADA_NORMAL)

            this.horasJornadaNormal.currentValue = jornadaNormal ? jornadaNormal.horas : this.horasJornadaNormal.defaultValue
            this.horasJornadaReducida.currentValue = jornadaReducida ? jornadaReducida.horas : this.horasJornadaReducida.defaultValue
            this.horasJornadaIntensiva.currentValue = jornadaIntensiva ? jornadaIntensiva.horas : this.horasJornadaIntensiva.defaultValue

            this.horasJornadaNormal.defaultValue = this.horasJornadaNormal.currentValue
            this.horasJornadaReducida.defaultValue = this.horasJornadaReducida.currentValue
            this.horasJornadaIntensiva.defaultValue = this.horasJornadaIntensiva.currentValue

            this.$refs.formVacationsDays.resetValidation();
            this.$refs.form.resetValidation();
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.cancelForm()
            this.gestionAvisos( 'error', this.$t('tErrorAlert') ,
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    saveWorkdayHours(tiposJornadasList) {
      calendarioService.updateWorkdayTypesHours(tiposJornadasList)
          .then((response) => {
            let jornadaReducida = response.data.find(item => item.nombre === JORNADA_REDUCIDA)
            let jornadaIntensiva = response.data.find(item => item.nombre === JORNADA_INTENSIVA)
            let jornadaNormal = response.data.find(item => item.nombre === JORNADA_NORMAL)

            this.horasJornadaNormal.currentValue = jornadaNormal ? jornadaNormal.horas : this.horasJornadaNormal.currentValue
            this.horasJornadaReducida.currentValue = jornadaReducida ? jornadaReducida.horas : this.horasJornadaReducida.currentValue
            this.horasJornadaIntensiva.currentValue = jornadaIntensiva ? jornadaIntensiva.horas : this.horasJornadaIntensiva.currentValue

            this.horasJornadaNormal.defaultValue = this.horasJornadaNormal.currentValue
            this.horasJornadaReducida.defaultValue = this.horasJornadaReducida.currentValue
            this.horasJornadaIntensiva.defaultValue = this.horasJornadaIntensiva.currentValue

            this.$refs.form.resetValidation();
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)})

          .catch((error) => {
            this.cancelForm()
            this.gestionAvisos( 'error', this.$t('tErrorAlert') ,
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    saveVacationData(datosVacaciones){
      calendarioService.updateVacationData(datosVacaciones)
          .then((response) => {
            if(datosVacaciones.fechaCaducidad !== null){
              this.fechaCaducidad.currentValue = response.data.fechaCaducidad
              this.fechaCaducidad.defaultValue = response.data.fechaCaducidad

              this.cancelCalendar()
              this.calendarKey = this.calendarKey + 1
            }
            if(datosVacaciones.diasVacaciones !== null){
              this.diasVacaciones.currentValue = response.data.diasVacaciones
              this.diasVacaciones.defaultValue = response.data.diasVacaciones

              this.$refs.formVacationsDays.resetValidation();
            }
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.cancelForm()
            this.gestionAvisos( 'error', this.$t('tErrorAlert') ,
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    saveCalendar(calendarItemsList){
      console.log(calendarItemsList)
      calendarioService.updateCalendar(calendarItemsList)
          .then(() => {
            this.cancelCalendar()
            this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.cancelCalendar()
            this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
            this.gestionAvisos( 'error', this.$t('tErrorAlert') ,
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })

    },
    deleteCalendar(calendarItemsList){
      calendarioService.deleteCalendar(calendarItemsList)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            this.cancelCalendar()
            this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert') ,
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            this.cancelCalendar()
            this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
          })
    },
    isWorkdayHoursModified(){
      return this.horasJornadaNormal.currentValue !== this.horasJornadaNormal.defaultValue
          || this.horasJornadaIntensiva.currentValue !== this.horasJornadaIntensiva.defaultValue
          || this.horasJornadaReducida.currentValue !== this.horasJornadaReducida.defaultValue
    },
    isVacationDaysModified(){
      return this.diasVacaciones.currentValue !== this.diasVacaciones.defaultValue
    },
    customDayRenderer: function(element, date){
      let isDateWeekend = date.getDay() === 0 || date.getDay() === 6
      let isExpirationDate = this.fechaCaducidad.defaultValue
          && new Date(this.fechaCaducidad.defaultValue).getFullYear() === date.getFullYear()
          && new Date(this.fechaCaducidad.defaultValue).getMonth() === date.getMonth()
          && new Date(this.fechaCaducidad.defaultValue).getDate() === date.getDate()
      let calendarItem = this.fetchedCalendarItemsList.find(item =>
          new Date(item.fechaCalendario).setHours(0) === date.setHours(0))

      let isDateSelected = this.selectedCalendarItemsList.find(item =>
          item.fechaCalendario.setHours(0) === date.setHours(0)) !== undefined

      if(calendarItem !== undefined && !isDateWeekend) {
        if (calendarItem.tipoDia !== null) {
          if (calendarItem.tipoDia.nombre === 'Dia Future') {
            element.parentElement.style.backgroundColor = this.typesOfDay.diaFuture.color
          }
          if (calendarItem.tipoDia.nombre === 'Dia Festivo') {
            console.log('existe')
            element.parentElement.style.backgroundColor = this.typesOfDay.diaFestivo.color
          }
        }
        else {
          if (calendarItem.tipoJornada.nombre === JORNADA_REDUCIDA) {
            element.parentElement.style.backgroundColor = this.typesOfDay.jornadaReducida.color
          }
          if (calendarItem.tipoJornada.nombre === JORNADA_INTENSIVA) {
            element.parentElement.style.backgroundColor = this.typesOfDay.jornadaIntensiva.color
          }
        }
      }

      if(isExpirationDate){
        element.parentElement.style.border = 'solid ' + this.typesOfDay.fechaCaducidad.color
      }
      if(isDateSelected){
        element.parentElement.style.backgroundColor = '#9E9E9E'
        element.parentElement.className = 'day disabled'
      }
      if(isDateWeekend){
        element.parentElement.style.backgroundColor = '#e8f2f9'
      }
      if(date <= new Date()){
        element.parentElement.className = 'day disabled'
      }
    },
    customDayRendererLight: function(element, date){
      let isDateWeekend = date.getDay() === 0 || date.getDay() === 6
      let isExpirationDate = this.fechaCaducidad.defaultValue
          && new Date(this.fechaCaducidad.defaultValue).getFullYear() === date.getFullYear()
          && new Date(this.fechaCaducidad.defaultValue).getMonth() === date.getMonth()
          && new Date(this.fechaCaducidad.defaultValue).getDate() === date.getDate()
      let calendarItem = this.fetchedCalendarItemsList.find(item =>
          new Date(item.fechaCalendario).setHours(0) === date.setHours(0))

      let isDateSelected = this.selectedCalendarItemsList.find(item =>
          item.fechaCalendario.setHours(0) === date.setHours(0)) !== undefined

      element.style.color = '#000000';


      if(calendarItem !== undefined && !isDateWeekend) {
        if (calendarItem.tipoDia == null) {
          if (calendarItem.tipoJornada.nombre === JORNADA_REDUCIDA) {
            element.parentElement.style.backgroundColor = 'rgb(244, 208, 63, 0.2)'
          }
          if (calendarItem.tipoJornada.nombre === JORNADA_INTENSIVA) {
            element.parentElement.style.backgroundColor= '#F3F7FB'
          }
        }
        else {
          if (calendarItem.tipoDia.nombre === 'Dia Future') {
            element.parentElement.style.backgroundColor = 'rgb(2, 111, 193,0.12)';
            element.style.color = '#026fc1';
            element.parentElement.className = 'bold'
          }
          if (calendarItem.tipoDia.nombre === 'Dia Festivo') {
            element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.1)';
            element.style.color = '#F5207C';
            element.parentElement.className = 'bold'
          }
        }
      }

      if(isExpirationDate){
        element.parentElement.style.backgroundColor = '#909090'
        element.parentElement.style.color = '#000000'
        element.parentElement.className = 'bold'
      }
      if(isDateSelected){
        element.parentElement.style.backgroundColor = '#9E9E9E'
        element.parentElement.className = 'day disabled'
        element.parentElement.className = 'bold'
      }
      if(isDateWeekend){
        element.parentElement.style.backgroundColor = '#e8f2f9'
      }
      if(date <= new Date()){
        element.parentElement.className = 'day disabled'
        if(calendarItem !== undefined && !isDateWeekend) {
          if (calendarItem.tipoDia == null) {
            if (calendarItem.tipoJornada.nombre === JORNADA_REDUCIDA) {
              element.parentElement.style.backgroundColor = 'rgb(244, 208, 63, 0.2)'
            }
            if (calendarItem.tipoJornada.nombre === JORNADA_INTENSIVA) {
              element.parentElement.style.backgroundColor= '#F3F7FB'
            }
          }
          else {
            if (calendarItem.tipoDia.nombre === 'Dia Future') {
              element.parentElement.style.backgroundColor = 'rgb(2, 111, 193,0.12)';
              element.style.color = '#026fc1';
              element.parentElement.className = 'bold'
            }
            if (calendarItem.tipoDia.nombre === 'Dia Festivo') {
              element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.1)';
              element.style.color = '#F5207C';
              element.parentElement.className = 'bold'
            }
          }
        }
      }
    },
    customDayRendererDark: function(element, date){
      let isDateWeekend = date.getDay() === 0 || date.getDay() === 6
      let isExpirationDate = this.fechaCaducidad.defaultValue
          && new Date(this.fechaCaducidad.defaultValue).getFullYear() === date.getFullYear()
          && new Date(this.fechaCaducidad.defaultValue).getMonth() === date.getMonth()
          && new Date(this.fechaCaducidad.defaultValue).getDate() === date.getDate()
      let calendarItem = this.fetchedCalendarItemsList.find(item =>
          new Date(item.fechaCalendario).setHours(0) === date.setHours(0))

      let isDateSelected = this.selectedCalendarItemsList.find(item =>
          item.fechaCalendario.setHours(0) === date.setHours(0)) !== undefined

      element.style.color = '#FFFFFF';


      if(calendarItem !== undefined && !isDateWeekend) {
        if (calendarItem.tipoDia == null) {
          if (calendarItem.tipoJornada.nombre === JORNADA_REDUCIDA) {
            element.parentElement.style.backgroundColor = 'rgb(244, 208, 63, 0.2)'
          }
          if (calendarItem.tipoJornada.nombre === JORNADA_INTENSIVA) {
            element.parentElement.style.backgroundColor= '#123142'
          }
        }
        else {
          if (calendarItem.tipoDia.nombre === 'Dia Future') {
            element.parentElement.style.backgroundColor = 'rgb(2, 140, 245, 0.4)';
            element.style.color = '#C2E5FF';
            element.parentElement.className = 'bold'
          }
          if (calendarItem.tipoDia.nombre === 'Dia Festivo') {
            element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.4)';
            element.style.color = 'rgb(245, 32, 124)'

          }
        }
      }

      if(isExpirationDate){
        element.parentElement.style.backgroundColor = '#909090'
        element.parentElement.style.color = '#000000'
        element.parentElement.className = 'bold'
      }
      if(isDateSelected){
        element.parentElement.style.backgroundColor = '#9E9E9E'
        element.parentElement.className = 'day disabled'
        element.parentElement.className = 'bold'
      }
      if(isDateWeekend){
        element.parentElement.style.backgroundColor= '#0A1A26'
      }
      if(date <= new Date()){
        element.parentElement.className = 'day disabled'
        if(calendarItem !== undefined && !isDateWeekend) {
          if (calendarItem.tipoDia == null) {
            if (calendarItem.tipoJornada.nombre === JORNADA_REDUCIDA) {
              element.parentElement.style.backgroundColor = 'rgb(244, 208, 63, 0.2)'
            }
            if (calendarItem.tipoJornada.nombre === JORNADA_INTENSIVA) {
              element.parentElement.style.backgroundColor= '#123142'
            }
          }
          else {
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
    pageTitle () {
      return this.$route.meta.title
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  }
}
</script>
<style>
.calendar table.month td.disabled, .calendar table.month td.disabled:hover {
  color: inherit !important;
}
.bold{
  font-weight: bold;
}

</style>
