<template>
  <div>
    <div class="mt-5 pl-5" v-if="this.pageTitle">
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >

      <v-container fluid>
        <!-- Selector de Oficinas -->
        <v-row justify="center">
          <v-spacer></v-spacer>
          <v-col cols="4">
            <!-- Seleccion de MADRID -->
            <v-card flat align="center">
              <v-hover>
                <template v-slot:default="{ hover }">
                    <v-img
                        :src="require('@/assets/oficinaMadrid.png')"
                        :aspect-ratio="16/9"
                        max-height="250px"
                        max-width="350px"
                        style="border-style: solid ; border-color: black ; border-radius: 25px"
                        @click="changeOffice(oficinas.madrid)"
                    >
                      <v-overlay
                          v-if="hover || selectedOffice===oficinas.madrid"
                          absolute
                          color="#0B6EEF"
                      >
                      </v-overlay>
                    </v-img>
                </template>
              </v-hover>
              <v-card-title class="justify-center">
                {{ $t('tMadrid') }}
              </v-card-title>
            </v-card>
          </v-col>

          <!-- Seleccion de CUENCA -->
          <v-col cols="4">
            <v-card flat align="center">
              <v-hover>
                <template v-slot:default="{ hover }">
                  <v-img
                      :src="require('@/assets/oficinaCuenca.png')"
                      :aspect-ratio="16/9"
                      max-height="250px"
                      max-width="350px"
                      style="border-style: solid ; border-color: black ; border-radius: 25px"
                      @click="changeOffice(oficinas.cuenca)"
                  >
                    <v-overlay
                        v-if="hover || selectedOffice===oficinas.cuenca"
                        absolute
                        color="#0B6EEF"
                    >
                    </v-overlay>
                  </v-img>
                </template>
              </v-hover>
              <v-card-title class="justify-center">
                {{ $t('tCuenca') }}
              </v-card-title>
            </v-card>
          </v-col>
          <v-spacer></v-spacer>
        </v-row>

        <!-- Card de calendario con formulario -->
        <v-row justify="center">
          <v-col cols="12">
            <v-card
                v-show="selectedOffice"
                :loading="!isCalendarLoaded"
            >
              <v-container fluid>
                <!-- Formulario horas de los tipos de jornada -->
                <v-row>
                  <v-container fluid>
                    <v-form ref="form">
                      <v-row>
                        <v-col>
                          <v-text-field
                              v-model.number="horasJornadaNormal"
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
                              v-model.number="horasJornadaIntensiva"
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
                              v-model.number="horasJornadaReducida"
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
                          <v-form ref="formVacationdays">
                            <v-text-field
                                v-model.number="datosVacaciones.diasVacaciones"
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
                        <v-col>
                          <v-btn
                              class="ma-5"
                              color="secondary"
                              @click="cancelForm"
                          >
                            {{ $t('bCancel') }}
                          </v-btn>
                        </v-col>
                        <v-col>
                          <v-btn
                              class="ma-5"
                              color="primary"
                              @click="saveForm"
                          >
                            {{ $t('bSave') }}
                          </v-btn>
                        </v-col>
                      </v-row>
                    </v-form>
                  </v-container>
                </v-row>
                <v-divider></v-divider>
                <v-row>
                  <v-form ref="formSelection">
                    <v-col>
                      <v-select
                          v-model="selectedTypeOfDay"
                          :items="Object.values(tiposDia)"
                          :rules="[rules.validations.required]"
                          item-text="nombre"
                          :placeholder="$t('lType')"
                          :label="$t('lTypeOfDay')"
                          return-object
                          required
                          prepend-icon="mdi-calendar"
                          @change="changeTypeOfDay"
                      >
                      </v-select>
                    </v-col>
                  </v-form>
                </v-row>
                <!-- Leyendas de dias del calendario -->
                <v-row>
                  <v-col class="text-center pa-3">
                    {{  $t('lWorkingScheduleIntensive') }}
                    <span style="background-color:#2ECC71; padding-left:19px; margin-left:5px"></span>
                  </v-col>
                  <v-col class="text-center pa-3">
                    {{  $t('lWorkingScheduleReduced') }}
                    <span style="background-color:#F4D03F; padding-left:19px; margin-left:5px"></span>
                  </v-col>
                  <v-col class="text-center pr-0">
                    {{ $t('lDayFuture') }}
                    <span style="background-color:#5DADE2;  padding-left:19px; margin-left:5px"></span>
                  </v-col>
                  <v-col  class="text-center pl-0 pr-0">
                    {{ $t('lDayFestive') }}
                    <span style="background-color:#D98880; padding-left:19px; margin-left:5px"></span>
                  </v-col>
                  <v-col class="text-center pl-0 pr-0">
                    {{ $t('lExpiration') }}
                    <span style="background-color:#546E7A; padding-left:19px; margin-left:5px" ></span>
                  </v-col>
                </v-row>
                <!-- Calendario -->
                <v-row>
                  <v-col cols="12">
                    <Calendar
                        :key="calendarKey"
                        :data-source="fetchedCalendarItemsList"
                        :language="$i18n.locale"
                        :min-date="new Date(new Date().getFullYear()-1,0,1)"
                        :max-date="new Date(new Date().getFullYear()+1,11,31)"
                        :year="selectedYear"
                        :disabled-week-days="[0,6]"
                        :enable-range-selection="selectedTypeOfDay !== tiposDia.fechaCaducidad"
                        render-style="custom"
                        :custom-day-renderer="customDayRenderer"
                        :enable-context-menu="true"
                        :allow-overlap="false"
                        @select-range="selectDays"
                        @click-day="selectDays"
                        @year-changed.self="changeCalendarYear"
                    >
                    </Calendar>
                  </v-col>
                </v-row>
                <v-row justify="end">
                  <v-col md="auto">
                    <v-btn
                        class="ma-5"
                        color="secondary"
                        @click="cancelCalendar"
                    >
                      {{ $t('bCancel') }}
                    </v-btn>
                  </v-col>
                  <v-col md="auto">
                    <v-btn
                        class="ma-5"
                        color="error"
                        @click="deleteCalendarDialog"
                    >
                      {{ $t('ttDelete') }}
                    </v-btn>
                  </v-col>
                  <v-col md="auto">
                    <v-btn
                        class="ma-5"
                        color="primary"
                        @click="saveCalendar"
                    >
                      {{ $t('bSave') }}
                    </v-btn>
                  </v-col>
                </v-row>
              </v-container>
            </v-card>
          </v-col>
        </v-row>
      </v-container>
    </div>
  </div>
</template>

<script>
import {calendarioService} from "@/services/mantenimiento/calendario.service";
import validations from '@/mixins/validations'
import Calendar from 'v-year-calendar';
import {gestionarAvisos,gestionarErrores} from '@/mixins/gestionAvisos.js'
import '@/views/mantenimiento/calendario/CalendarioLanguage'

const JORNADA_INTENSIVA = "Jornada Intensiva"
const JORNADA_REDUCIDA = "Jornada Reducida"
const JORNADA_NORMAL = "Jornada Normal"
const DIA_FUTURE = "Dia Future"
const DIA_FESTIVO = "Dia Festivo"
const FECHA_CADUCIDAD = "Fecha Caducidad"

export default {
  components: {
    Calendar
  },
  data () {
    return {
      calendarKey: 0,
      selectedOffice: null,
      selectedTypeOfDay: null,
      selectedYear: new Date().getFullYear(),
      selectedCalendarItemsList: [],
      fetchedCalendarItemsList: [],
      isCalendarLoaded: false,
      horasJornadaNormal: null,
      horasJornadaReducida: null,
      horasJornadaIntensiva: null,
      datosVacaciones: {
        fechaCaducidad: null,
        diasVacaciones: null,
      },
      horasJornadaNormalDefault: null,
      horasJornadaReducidaDefault: null,
      horasJornadaIntensivaDefault: null,
      datosVacacionesDefault: {
        fechaCaducidad: null,
        diasVacaciones: null,
      },
      oficinas: {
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
        maxFutureVacationDays: value => value <= 365 || this.$t('lMaxDaysPerYear') + 365,
      },
      tiposDia:{
        diaFuture: {
          idNombre: DIA_FUTURE,
          nombre: this.$t('lDayFuture'),
          color: "#5DADE2"
        },
        diaFestivo:{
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
    loadCalendar(office, year) {
      this.isCalendarLoaded = false

      this.fetchedCalendarItemsList = []
      this.selectedCalendarItemsList = []

      this.fetchCalendar(office.id, year)
      this.fetchWorkdayHours(office.id, year)
      this.fetchVacationData(office.id, year)
    },
    fetchCalendar(idOffice, year) {
      calendarioService.getCalendarByOfficeAndYear(idOffice, year)
          .then(response => {
            this.fetchedCalendarItemsList = response.data
            this.isCalendarLoaded = true
            this.$refs.formSelection.reset()
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('e1610'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    fetchWorkdayHours(idOffice, year) {
      calendarioService.getWorkdayHoursByIdOfficeAndYear(idOffice, year)
          .then((response) => {
            let jornadaReducida = response.data.find(item => item.nombre === JORNADA_REDUCIDA)
            let jornadaIntensiva = response.data.find(item => item.nombre === JORNADA_INTENSIVA)
            let jornadaNormal = response.data.find(item => item.nombre === JORNADA_NORMAL)

            this.horasJornadaNormal = jornadaNormal ? jornadaNormal.horas : null
            this.horasJornadaReducida = jornadaReducida ? jornadaReducida.horas : null
            this.horasJornadaIntensiva = jornadaIntensiva ? jornadaIntensiva.horas : null

            this.horasJornadaReducidaDefault = this.horasJornadaReducida
            this.horasJornadaIntensivaDefault = this.horasJornadaIntensiva
            this.horasJornadaNormalDefault = this.horasJornadaNormal

            this.$refs.form.resetValidation()
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('e1610'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    fetchVacationData(idOffice, year) {
      calendarioService.getVacationDataByIdOfficeAndYear(idOffice, year)
          .then((response) => {

            this.datosVacaciones.diasVacaciones = response.data.diasVacaciones
            this.datosVacaciones.fechaCaducidad = response.data.fechaCaducidad

            this.datosVacacionesDefault = Object.assign({}, this.datosVacaciones)
            this.$refs.formVacationdays.resetValidation()
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('e1610'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    changeOffice(newOffice){
      if (this.selectedCalendarItemsList.length!==0 && newOffice !== this.selectedOffice){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('e1613'))
      }
      else{
        this.selectedOffice = newOffice
        this.loadCalendar(newOffice, new Date().getFullYear())
      }
    },
    changeTypeOfDay(newTypeOfDay){
      if (this.selectedCalendarItemsList.length!==0 && this.selectedCalendarItemsList[0].tipoDia.idNombre !== newTypeOfDay.idNombre){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('e1614'))
        this.$refs.formSelection.reset()
        this.selectedTypeOfDay = Object.assign({}, this.selectedCalendarItemsList[0].tipoDia)
      }
      else{
        this.selectedTypeOfDay = newTypeOfDay
      }
    },
    changeCalendarYear(event){
      if(this.selectedOffice !== null) {
        if(this.selectedYear !== event.currentYear) {
          this.selectedYear = event.currentYear
          this.loadCalendar(this.selectedOffice, event.currentYear)
        }
      }
    },
    selectDays(event){
      if(!this.$refs.formSelection.validate()) return

      let selectedItem = {
        idCalendario: null,
        fechaInicio: event.startDate !== undefined? event.startDate : event.date,
        fechaFin: event.endDate !== undefined? event.endDate : event.date,
        tipoJornada: this.selectedTypeOfDay.idNombre === JORNADA_REDUCIDA
                  || this.selectedTypeOfDay.idNombre === JORNADA_INTENSIVA ?
            { periodoAplicacion: this.selectedYear, idOficina: this.selectedOffice.id, nombre: this.selectedTypeOfDay.idNombre } :
            { periodoAplicacion: this.selectedYear, idOficina: this.selectedOffice.id },
        tipoDia: this.selectedTypeOfDay.idNombre === DIA_FUTURE
              || this.selectedTypeOfDay.idNombre === DIA_FESTIVO
              || this.selectedTypeOfDay.idNombre === FECHA_CADUCIDAD?
            { nombre: this.selectedTypeOfDay.idNombre } : null,
      }

      // Solo se puede seleccionar un dia como fecha de caducidad
      if(this.selectedTypeOfDay === this.tiposDia.fechaCaducidad && this.selectedCalendarItemsList.length !== 0){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('e1615'))
        return
      }
      this.selectedCalendarItemsList.push(selectedItem)
      this.calendarKey = this.calendarKey + 1

    },
    cancelForm(){
      this.horasJornadaNormal = this.horasJornadaNormalDefault
      this.horasJornadaIntensiva = this.horasJornadaIntensivaDefault
      this.horasJornadaReducida = this.horasJornadaReducidaDefault
      this.datosVacaciones.diasVacaciones = this.datosVacacionesDefault.diasVacaciones

      this.$refs.form.resetValidation()
      this.$refs.formVacationDays.resetValidation()
    },
    saveForm(){

      if(!this.$refs.form.validate() || !this.$refs.formVacationDays.validate()) return

      let tipoJornada ={
        idTipoJornada: null,
        nombre: null,
        horas: null,
        periodoAplicacion: this.selectedYear,
        idOficina: this.selectedOffice.id
      }
      let datosVacaciones = {
        diasVacaciones: null,
        fechaCaducidad: null,
        periodoAplicacion: this.selectedYear
      }
      let tiposJornadaList = []

      if(this.horasJornadaNormal !== this.horasJornadaNormalDefault){
        tipoJornada.nombre = JORNADA_NORMAL
        tipoJornada.horas = this.horasJornadaNormal
        tiposJornadaList.push(Object.assign({}, tipoJornada))
      }
      if(this.horasJornadaIntensiva !== this.horasJornadaIntensivaDefault){
        tipoJornada.nombre = JORNADA_INTENSIVA
        tipoJornada.horas = this.horasJornadaIntensiva
        tiposJornadaList.push(Object.assign({}, tipoJornada))
      }
      if(this.horasJornadaReducida !== this.horasJornadaReducidaDefault){
        tipoJornada.nombre = JORNADA_REDUCIDA
        tipoJornada.horas = this.horasJornadaReducida
        tiposJornadaList.push(Object.assign({}, tipoJornada))
      }

      if(tiposJornadaList.length === 0){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoChangesAlert'))
      }

      calendarioService.updateWorkdayTypesHours(tiposJornadaList)
          .then((response) => {
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))

            let jornadaReducida = response.data.find(item => item.nombre === JORNADA_REDUCIDA)
            let jornadaIntensiva = response.data.find(item => item.nombre === JORNADA_INTENSIVA)
            let jornadaNormal = response.data.find(item => item.nombre === JORNADA_NORMAL)

            this.horasJornadaNormal = jornadaNormal ? jornadaNormal.horas : this.horasJornadaNormal
            this.horasJornadaReducida = jornadaReducida ? jornadaReducida.horas : this.horasJornadaReducida
            this.horasJornadaIntensiva = jornadaIntensiva ? jornadaIntensiva.horas : this.horasJornadaIntensiva

            this.horasJornadaReducidaDefault = this.horasJornadaReducida
            this.horasJornadaIntensivaDefault = this.horasJornadaIntensiva
            this.horasJornadaNormalDefault = this.horasJornadaNormal

            this.$refs.form.resetValidation();
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            this.cancelForm()
          })

      calendarioService.updateVacationData(this.datosVacaciones)
          .then((response) => {
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))

            this.datosVacaciones.diasVacaciones = response.data.diasVacaciones
            this.$refs.form.resetValidation();
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            this.cancelForm()
          })
    },
    cancelCalendar(){
      this.selectedCalendarItemsList = []
      this.calendarKey = this.selectedOffice.id
      this.$refs.formSelection.resetValidation()
    },
    saveCalendar(){
      if(!this.$refs.formSelection.validate() || this.selectedCalendarItemsList.length === 0) return

      calendarioService.updateCalendar(this.selectedCalendarItemsList)
          .then(() => {

            this.fetchCalendar(this.selectedOffice.id, this.selectedYear)
            this.$refs.formSelection.reset()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            this.cancelForm()
          })
    },
    deleteCalendarDialog(){
      if(this.selectedCalendarItemsList.length === 0){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoChangesAlert'))
        return
      }

      this.$swal({
        title: this.$t('tDeleteItem'),
        text: this.$t('lDeleteCalendarItem').toString().replace('%1', this.selectedTypeOfDay.nombre),
        icon: 'question',
        showCancelButton: true,
        cancelButtonText: this.$t('bCancel').toUpperCase(),
        confirmButtonText: this.$t('bAccept').toUpperCase(),
        buttonsStyling: false,
        reverseButtons: true,
        focusCancel: false,
        focusConfirm: false,
        allowEscapeKey: false,
        allowOutsideClick: false
      }).then((result) => {
        if (result.isConfirmed) {
          this.deleteCalendar(this.selectedCalendarItemsList)
        }
      })
    },
    deleteCalendar(calendarItemsList){
      // calendarioService.deleteCalendar(this.selectedCalendarItemsList)
      //     .then((response) => {
      //       this.fetchedCalendarItemsList = response.data
      //     })
      //     .catch((error) => {
      //       gestionarErrores(error, 'error', this.$t('e1610'),
      //           this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      //     })      gestionarAvisos('ok', this.$t('tOkAlert'), "")
      gestionarAvisos('ok', this.$t('tOkAlert'), "")
    },
    isDateSelected(date){
      return this.selectedCalendarItemsList.find(item => item.fechaInicio <= date && date <= item.fechaFin) !== undefined
    },
    customDayRenderer: function(element, date){
    //  let isDateInDataSource = this.fetchedCalendarItemsList.find(item => new Date(item.fechaInicio) <= date && new Date(item.fechaFin) <= date)
      let isDateWeekend = date.getDay() === 0 || date.getDay() === 6
      let isExpirationDate = new Date(this.datosVacaciones.fechaCaducidad) === date
      let isHolyDay = this.fetchedCalendarItemsList.find(item => new Date(item.fechaInicio) <= date && date <= new Date(item.fechaFin)
          && item.tipoDia && item.tipoDia.nombre === DIA_FESTIVO)
      let isFutureDay = this.fetchedCalendarItemsList.find(item => new Date(item.fechaInicio) <= date && date <= new Date(item.fechaFin)
          && item.tipoDia && item.tipoDia.nombre === DIA_FUTURE)
      let isIntensiveWorkday = this.fetchedCalendarItemsList.find(item => new Date(item.fechaInicio) <= date && date <= new Date(item.fechaFin)
          && item.tipoDia === null && item.tipoJornada.nombre === JORNADA_INTENSIVA)
      let isReducedWorkday = this.fetchedCalendarItemsList.find(item => new Date(item.fechaInicio) <= date && date <= new Date(item.fechaFin)
          && item.tipoDia === null && item.tipoJornada.nombre === JORNADA_REDUCIDA)

    //  if(isDateInDataSource){
        if(isReducedWorkday){
          element.parentElement.style.backgroundColor = this.tiposDia.jornadaReducida.color
        }
        if(isIntensiveWorkday){
          element.parentElement.style.backgroundColor = this.tiposDia.jornadaIntensiva.color
        }
        if(isHolyDay){
          element.parentElement.style.backgroundColor = this.tiposDia.diaFestivo.color
        }
        if(isFutureDay){
          element.parentElement.style.backgroundColor = this.tiposDia.diaFuture.color
        }
        if(isExpirationDate && !this.isDateSelected(date)){
          element.parentElement.style.border = 'solid ' + this.tiposDia.fechaCaducidad.color
        }
    //  }

      if(this.isDateSelected(date)){
        element.parentElement.style.backgroundColor = '#9E9E9E'
        element.parentElement.className = 'day disabled'
      }

      // TODO vfernandez: preguntar si se quiere mantener esta funcinalidad
      // if(date <= new Date()){
      //   element.parentElement.className = 'day disabled'
      // }

      if(isDateWeekend){
        element.parentElement.style.backgroundColor = '#e8f2f9'
      }
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    }
  }
}
</script>

