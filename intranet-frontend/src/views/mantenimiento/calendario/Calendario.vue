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
        <v-row>
          <v-card
              v-show="selectedOffice!==null && showCalendar"
              :loading="!showCalendar"
              >
            <v-container fluid>
              <!-- Formulario horas de los tipos de jornada -->
              <v-row>
                <v-container fluid>
                  <v-form ref="form">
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
                      <v-spacer></v-spacer>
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
                        <v-text-field
                            v-model.number="diasVacacionesFuturos"
                            :rules="[rules.validations.required, rules.validations.noNegativeValue, rules.maxFutureVacationDays]"
                            type="number"
                            :label="$t('lHolidayDays')"
                            :placeholder="$t('lDays')"
                            outlined
                            required
                            prepend-inner-icon="mdi-counter"
                        ></v-text-field>
                      </v-col>
                    </v-row>
                  </v-form>
                </v-container>
              </v-row>
              <v-row justify="end">
                <v-col md="auto">
                  <v-btn
                      class="ma-5"
                      color="secondary"
                      @click="cancelForm"
                  >
                    {{ $t('bCancel') }}
                  </v-btn>
                </v-col>
                <v-col md="auto">
                  <v-btn
                      class="ma-5"
                      color="primary"
                      @click="saveForm"
                  >
                    {{ $t('bSave') }}
                  </v-btn>
                </v-col>
              </v-row>
              <!-- Leyendas de dias del calendario -->
              <v-row>
                <v-col class="text-center pa-3" >
                  {{  $t('lWorkingScheduleNormal') }}
                  <span style="background-color:#E3DAF7; padding-left:19px; margin-left:5px"></span>
                </v-col>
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
                  <Calendar
                      :key="calendarKey"
                      :data-source="selectedCalendarItemsList"
                      :language="$i18n.locale"
                      :min-date="new Date(new Date().getFullYear()-1,0,1)"
                      :max-date="new Date(new Date().getFullYear()+1,11,31)"
                      :disabled-week-days="[0,6]"
                      :enable-range-selection="selectedTypeOfDay !== tiposDia.fechaCaducidad"
                      render-style="custom"
                      :custom-day-renderer="customDayRenderer"
                      :enable-context-menu="true"
                      :allow-overlap="false"
                      @select-range="selectDays"
                      @click-day="selectDays"
                      @year-changed="changeCalendarYear"
                  >
                  </Calendar>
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

export default {
  components: {
    Calendar
  },
  data () {
    return {
      calendarKey: 0,
      selectedOffice: null,
      selectedTypeOfDay: null,
      selectedCalendarItemsList: [],
      fetchedCalendarItemsList: [],
      showCalendar: false,
      horasJornadaNormal: null,
      horasJornadaReducida: null,
      horasJornadaIntensiva: null,
      diasVacacionesFuturos: null,
      horasJornadaNormalDefault: null,
      horasJornadaReducidaDefault: null,
      horasJornadaIntensivaDefault: null,
      diasVacacionesFuturosDefault: null,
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
          id: 0,
          nombre: this.$t('lDayFuture'),
          color: "#5DADE2"
        },
        diaFestivo:{
          id: 1,
          nombre: this.$t('lDayFestive'),
          color: "#D98880"
        },
        fechaCaducidad:{
          id: 2,
          nombre: this.$t('lExpiration'),
          color: "#546E7A"
        },
        jornadaIntensiva:{
          id: 3,
          nombre: this.$t('lWorkingScheduleIntensive'),
          color: "#2ECC71"
        },
        jornadaReducida:{
          id: 4,
          nombre: this.$t('lWorkingScheduleReduced'),
          color: "#F4D03F"
        },
      }
    }
  },

  methods: {
    getCalendar(office, year){
      this.fetchedCalendarItemsList = []
      this.showCalendar = false
      if(office === this.oficinas.madrid){
        this.fetchedCalendarItemsList = [

          {
            idCalendario: 45,
            startDate: new Date("Mar 1, 2021"),
            endDate: new Date("Mar 31, 2021"),
            typeOfDay: this.tiposDia.jornadaIntensiva,
          },
          {
            idCalendario: 46,
            startDate: new Date("Apr 1, 2021"),
            endDate: new Date("Apr 30, 2021"),
            typeOfDay: this.tiposDia.jornadaReducida,
          },
          {
            idCalendario: 47,
            startDate: new Date("Mar 1, 2021"),
            endDate: new Date("Mar 1, 2021"),
            typeOfDay: this.tiposDia.fechaCaducidad,
          },
          {
            idCalendario: 49,
            startDate: new Date("Apr 16, 2021"),
            endDate: new Date("Apr 16, 2021"),
            typeOfDay: this.tiposDia.fechaCaducidad,
          },
          {
            idCalendario: 48,
            startDate: new Date("Feb 3, 2021"),
            endDate: new Date("Feb 3, 2021"),
            typeOfDay: this.tiposDia.diaFuture,
          },
          {
            idCalendario: 50,
            startDate: new Date("Jan 6, 2021"),
            endDate: new Date("Jan 6, 2021"),
            typeOfDay: this.tiposDia.diaFestivo,
          },
          {
            idCalendario: 48,
            startDate: new Date("Mar 3, 2021"),
            endDate: new Date("Mar 3, 2021"),
            typeOfDay: this.tiposDia.diaFuture,
          },
          {
            idCalendario: 50,
            startDate: new Date("Mar 1, 2021"),
            endDate: new Date("Mar 1, 2021"),
            typeOfDay: this.tiposDia.diaFestivo,
          },
          {
            idCalendario: 48,
            startDate: new Date("Apr 1, 2021"),
            endDate: new Date("Apr 1, 2021"),
            typeOfDay: this.tiposDia.diaFuture,
          },
          {
            idCalendario: 50,
            startDate: new Date("Apr 6, 2021"),
            endDate: new Date("Apr 6, 2021"),
            typeOfDay: this.tiposDia.diaFestivo,
          },
        ]

        this.horasJornadaReducida = 5
        this.horasJornadaIntensiva = 7.5
        this.horasJornadaNormal = 8
        this.diasVacacionesFuturos = 22

        this.horasJornadaReducidaDefault = this.horasJornadaReducida
        this.horasJornadaIntensivaDefault = this.horasJornadaIntensiva
        this.horasJornadaNormalDefault = this.horasJornadaNormal
        this.diasVacacionesFuturosDefault = this.diasVacacionesFuturos

      }
      else if(office === this.oficinas.cuenca){

        this.horasJornadaReducida = 4
        this.horasJornadaIntensiva = 6.5
        this.horasJornadaNormal = 7
        this.diasVacacionesFuturos = 15

        this.horasJornadaReducidaDefault = this.horasJornadaReducida
        this.horasJornadaIntensivaDefault = this.horasJornadaIntensiva
        this.horasJornadaNormalDefault = this.horasJornadaNormal
        this.diasVacacionesFuturosDefault = this.diasVacacionesFuturos
      }
      else{
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('e1616'))
      }

      this.$refs.form.resetValidation()
      this.$refs.formSelection.resetValidation()
      this.showCalendar = true

      // calendarioService.retrieveCalendario(this.oficinaSeleccionada)
      //     .then((response) => {
      //       this.fetchedCalendarItemsList = response.data
      //     })
      //     .catch((error) => {
      //       gestionarErrores(error, 'error', this.$t('e1610'),
      //           this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      //     })

    },
    changeOffice(newOffice){
      if (this.selectedCalendarItemsList.length!==0 && newOffice !== this.selectedOffice){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('e1613'))
      }
      else{
        this.selectedOffice = newOffice
        this.calendarKey = this.selectedOffice.id
        this.getCalendar(newOffice, new Date().getFullYear())
      }
    },
    changeTypeOfDay(newTypeOfDay){
      if (this.selectedCalendarItemsList.length!==0 && this.selectedCalendarItemsList[0].typeOfDay !== newTypeOfDay){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('e1614'))
        this.$refs.formSelection.reset()
        this.selectedTypeOfDay = Object.assign({}, this.selectedCalendarItemsList[0].typeOfDay)
      }
      else{
        this.selectedTypeOfDay = newTypeOfDay
      }
    },
    changeCalendarYear(event){
      if(this.selectedOffice !== null) {
        if(this.selectedCalendarItemsList) {
          this.getCalendar(this.selectedOffice, event.currentYear)
        }
      }
    },
    selectDays(event){
      if(!this.$refs.formSelection.validate()) return

      let selectedItem = {
        idCalendario: null,
        startDate: event.startDate !== undefined? event.startDate : event.date,
        endDate: event.endDate !== undefined? event.endDate : event.date,
        typeOfDay: Object.assign({}, this.selectedTypeOfDay),
        office: Object.assign({}, this.selectedOffice)
      }

      if(this.selectedTypeOfDay === this.tiposDia.fechaCaducidad && this.selectedCalendarItemsList.length !== 0){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('e1615'))
        return
      }
      this.selectedCalendarItemsList.push(selectedItem)
    },
    cancelForm(){
      this.horasJornadaNormal = this.horasJornadaNormalDefault
      this.horasJornadaIntensiva = this.horasJornadaIntensivaDefault
      this.horasJornadaReducida = this.horasJornadaReducidaDefault
      this.diasVacacionesFuturos = this.diasVacacionesFuturosDefault

      this.$refs.form.resetValidation()
    },
    saveForm(){
      if(!this.$refs.form.validate()) return

      let modified = false
      if(this.horasJornadaNormal !== this.horasJornadaNormalDefault){
        modified = true
      }
      if(this.horasJornadaIntensiva !== this.horasJornadaIntensivaDefault){
        modified = true
      }
      if(this.horasJornadaReducida !== this.horasJornadaReducidaDefault){
        modified = true
      }
      if(this.diasVacacionesFuturos !== this.diasVacacionesFuturosDefault){
        modified = true
      }
      if(!modified){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoChangesAlert'))
      }
      else{
        gestionarAvisos('success', this.$t('tOkAlert'), "")
      }

      this.$refs.form.resetValidation();
    },
    cancelCalendar(){
      this.selectedCalendarItemsList = []

      this.$refs.formSelection.resetValidation()
    },
    saveCalendar(){
      if(!this.$refs.formSelection.validate()) return

      let modified = false

      if(this.selectedCalendarItemsList.length !==0){
        //calendarioService.saveCalendar()
        modified = true
      }
      if(!modified){
        gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoChangesAlert'))
      }
      else{
        gestionarAvisos('success', this.$t('tOkAlert'), "")
      }

      this.$refs.form.resetValidation();
      this.$refs.formSelection.resetValidation();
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
      return this.selectedCalendarItemsList.find(item => item.startDate <= date && date <= item.endDate) !== undefined
    },
    customDayRenderer: function(element, date){

      let isDateInDataSource = this.fetchedCalendarItemsList.find(item=> item.startDate <= date && item.endDate >=date)
      let isDateWeekend = date.getDay() === 0 || date.getDay() === 6
      let isExpirationDate = this.fetchedCalendarItemsList.find(item=> item.startDate <= date && date <= item.endDate && item.typeOfDay === this.tiposDia.fechaCaducidad)
      let isHolyDay = this.fetchedCalendarItemsList.find(item=> item.startDate <= date && date <= item.endDate && item.typeOfDay === this.tiposDia.diaFestivo)
      let isFutureDay = this.fetchedCalendarItemsList.find(item=> item.startDate <= date && date <= item.endDate && item.typeOfDay === this.tiposDia.diaFuture)
      let isIntensiveWorkday = this.fetchedCalendarItemsList.find(item=> item.startDate <= date && date <= item.endDate && item.typeOfDay === this.tiposDia.jornadaIntensiva)
      let isReducedWorkday = this.fetchedCalendarItemsList.find(item=> item.startDate <= date && date <= item.endDate && item.typeOfDay === this.tiposDia.jornadaReducida)

      if(isDateInDataSource){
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
      }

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

