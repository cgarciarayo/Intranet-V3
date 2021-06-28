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
                        @click="selectedOffice=oficinas.madrid; getCalendar()"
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
                      @click="selectedOffice=oficinas.cuenca; getCalendar()"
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
              v-show="selectedOffice!==null"
              :loading="!showCalendar"
              >
            <v-container fluid>
              <!-- Formulario horas de los tipos de jornada -->
              <v-row>
                <v-container fluid>
                  <v-form ref="form">
                    <v-row>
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
                            @change="onChangeSelectedTypeOfDay"
                        >
                        </v-select>
                      </v-col>
                      <v-spacer></v-spacer>
                      <v-col>
                        <v-text-field
                            v-model="horasJornadaNormal"
                            :rules="[rules.validations.required, rules.validations.noNegativeValue]"
                            type="number"
                            :label="$t('lWorkingScheduleNormal')"
                            :placeholder="$t('lHours')"
                            outlined
                            prepend-inner-icon="mdi-clock"
                        ></v-text-field>
                      </v-col>
                      <v-col>
                        <v-text-field
                            v-model="horasJornadaIntensiva"
                            :rules="[rules.validations.required, rules.validations.noNegativeValue]"
                            type="number"
                            :label="$t('lWorkingScheduleIntensive')"
                            :placeholder="$t('lHours')"
                            outlined
                            prepend-inner-icon="mdi-clock"
                        ></v-text-field>
                      </v-col>
                      <v-col>
                        <v-text-field
                            v-model="horasJornadaReducida"
                            :rules="[rules.validations.required, rules.validations.noNegativeValue]"
                            type="number"
                            :label="$t('lWorkingScheduleReduced')"
                            :placeholder="$t('lHours')"
                            outlined
                            prepend-inner-icon="mdi-clock"
                        ></v-text-field>
                      </v-col>
                      <v-col>
                        <v-text-field
                            v-model="diasVacacionesFuturos"
                            :rules="[rules.validations.required, rules.validations.noNegativeValue]"
                            type="number"
                            :label="$t('lHolidayDays')"
                            :placeholder="$t('lDays')"
                            outlined
                            prepend-inner-icon="mdi-counter"
                        ></v-text-field>
                      </v-col>
                    </v-row>
                  </v-form>
                </v-container>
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
                      :data-source="dataSourceCalendar"
                      :language="$i18n.locale"
                      :min-date="new Date(new Date().getFullYear()-1,0,1)"
                      :max-date="new Date(new Date().getFullYear()+1,11,31)"
                      :disabled-week-days="[0,6]"
                      :enable-range-selection="selectedTypeOfDay !== tiposDia.fechaCaducidad"
                      render-style="custom"
                      :custom-day-renderer="customDayRenderer"
                      :enable-context-menu="true"
                      @select-range="selectDays"
                      @click-day="selectDays"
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
                      @click="deleteCalendar"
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

      <!--Dialogo Seleccion fecha caducidad-->
      <v-dialog v-model="showExpirationDateDialog" persistent max-width="600px">
        <v-form ref="form">
          <v-card tile>
            <v-card-title>
              <span class="headline"> hola</span>
            </v-card-title>
            <v-card-text>
              <v-container>
                <v-row justify="space-between">
                  <v-text-field
                      v-model="diasVacacionesFuturos"
                      :label="$t('lHolidayDays')"
                      :placeholder="$t('lRequiredPlaceholder')"
                  ></v-text-field>
                </v-row>
              </v-container>
            </v-card-text>
            <v-card-actions>
              <v-spacer></v-spacer>
              <v-btn color="secondary" @click="showExpirationDateDialog=false">{{ $t('bCancel') }}</v-btn>
              <v-btn color="primary" @click="showExpirationDateDialog=false">{{ $t('bSave') }}</v-btn>
              <v-spacer></v-spacer>
            </v-card-actions>
          </v-card>
        </v-form>
      </v-dialog>


    </div>
  </div>
</template>

<script>
import {calendarioService} from "@/services/mantenimiento/calendario.service";
import validations from '@/mixins/validations'
import Calendar from 'v-year-calendar';
import {gestionarAvisos,gestionarErrores} from '@/mixins/gestionAvisos.js'
// import '@/views/mantenimiento/calendario/CalendarioLanguage'

export default {
  components: {
    Calendar
  },
  data () {
    return {
      selectedOffice: null,
      selectedTypeOfDay: null,
      selectedCalendarItemList: [],
      showExpirationDateDialog: false,
      showCalendar: false,
      dataSourceCalendar: [],
      horasJornadaNormal: null,
      horasJornadaReducida: null,
      horasJornadaIntensiva: null,
      diasVacacionesFuturos: null,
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
      },
      tiposDia:{
        diaFuture: {
          id: 0,
          nombre: "Dia Future",
          color: "#5DADE2"
        },
        diaFestivo:{
          id: 1,
          nombre: "Dia Festivo",
          color: "#D98880"
        },
        fechaCaducidad:{
          id: 2,
          nombre: "Fecha Caducidad",
          color: "#546E7A"
        },
        jornadaIntensiva:{
          id: 3,
          nombre: "Jornada Intensiva",
          color: "#2ECC71"
        },
        jornadaReducida:{
          id: 4,
          nombre: "Jornada Reducida",
          color: "#F4D03F"
        },
      }
      ////SIN REFACTORIZAR////
      // previusYear: new Date(currentYear-1,0,1),
      // nextYear:  new Date(currentYear+1,11,31),
      // fechaCaducidad: new Date,
      // language: "es",
      // numeroHoras: '',
      // disabledNumHoras: false,
      // idCalendarioSeleccionado: null,
      // editedIndex: -1,
      // dialogCaducidad: false,
      // diasVacaciones: null,
      // rules: {
      //   val: validations,
      // },
      // fechaDeCaducidad: {
      //   descripcion: '',
      //   numVacaciones: null,
      //   fecha: null,
      // },
      // day: {
      //   idCalendario: '',
      //   color: "#9E9E9E",
      //   startDate: null,
      //   endDate: null,
      //   nombre: '',
      //   idOficina: '',
      //   fechaAlta: null,
      //   fechaModi: null,
      //   idCiaUsuarioAlta: '',
      //   idCiaUsuarioModi: '',
      //   numeroHoras: ''
      // },
      // defaultDay: {
      //   idCalendario: '',
      //   color: "#9e9e9e",
      //   startDate: null,
      //   endDate: null,
      //   nombre: '',
      //   idOficina: '',
      //   fechaAlta: null,
      //   fechaModi: null,
      //   idCiaUsuarioAlta: '',
      //   idCiaUsuarioModi: '',
      //   numeroHoras: ''
      // },
      // dataSource: [],
      // arrayVacio: [],
      // diaSeleccionado: '',
      // longitudSeleccion: 0,
      // diasSeleccionados: [],
      // diasSeleccionadosAux: [],
      // oficinaSeleccionada: '',
      // oficinas: [
      //   {
      //     nombre: this.$t('tMadrid'),
      //     id: '1'
      //   },
      //   {
      //     nombre: this.$t('tCuenca'),
      //     id: '2'
      //   }
      // ],
      // tipoDeDiaSeleccionado: [],
      // tipoDeDia: [
      //   {
      //     nombre: this.$t('lWorkingScheduleNormal'),
      //     color: '#E3DAF7'
      //   },
      //   {
      //     nombre: this.$t('lWorkingScheduleIntensive'),
      //     color: '#2ECC71'
      //   },
      //   {
      //     nombre: this.$t('lWorkingScheduleReduced'),
      //     color: '#F4D03F',
      //   },
      //   {
      //     nombre: this.$t('lDayFuture'),
      //     color: '#5DADE2',
      //   },
      //   {
      //     nombre: this.$t('lDayFestive'),
      //     color: '#D98880',
      //   },
      //   {
      //     nombre: this.$t('lExpiration'),
      //     color: '#546E7A',
      //   }
      // ],
    }
  },

  methods: {
    getCalendar(){
      this.showCalendar = false;

      // SOLO PARA PRUEBAS
      this.dataSourceCalendar = [
        {
          idCalendario: 45,
          startDate: new Date("May 6, 2021"),
          endDate: new Date("May 8, 2021"),
          typeOfDay: this.tiposDia.jornadaIntensiva,
        },
        {
          idCalendario: 46,
          startDate: new Date("Apr 6, 2021"),
          endDate: new Date("Apr 8, 2021"),
          typeOfDay: this.tiposDia.jornadaReducida,
        },
        {
          idCalendario: 47,
          startDate: new Date("Mar 6, 2021"),
          endDate: new Date("Mar 6, 2021"),
          typeOfDay: this.tiposDia.fechaCaducidad,
        },
        {
          idCalendario: 48,
          startDate: new Date("Feb 6, 2021"),
          endDate: new Date("Feb 6, 2021"),
          typeOfDay: this.tiposDia.diaFuture,
        },
        {
          idCalendario: 50,
          startDate: new Date("Jan 6, 2021"),
          endDate: new Date("Jan 6, 2021"),
          typeOfDay: this.tiposDia.diaFestivo,
        },
      ]

      this.horasJornadaReducida = 5
      this.horasJornadaIntensiva = 7.5
      this.horasJornadaNormal = 8
      this.diasVacacionesFuturos = 22
      this.showCalendar = true
      //this.selectedTypeOfDay = this.tiposDia[0]
      // calendarioService.retrieveCalendario(this.oficinaSeleccionada)
      //     .then((response) => {
      //       this.dataSourceCalendar = response.data
      //     })
      //     .catch((error) => {
      //       gestionarErrores(error, 'error', this.$t('e1610'),
      //           this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      //     })

    },
    selectDays(event){
      if(!this.$refs.form.validate()) return

      if(this.selectedTypeOfDay.id===2) this.showExpirationDateDialog = true;

      debugger
      let selectedItem = {
        idCalendario: null,
        startDate: event.startDate !== undefined? event.startDate : event.date,
        endDate: event.endDate !== undefined? event.endDate : event.date,
        typeOfDay: this.selectedTypeOfDay,
      }

      let selectedItemList = this.removeWeekends(selectedItem);

      this.selectedCalendarItemList = this.selectedCalendarItemList.concat(selectedItemList)
      this.dataSourceCalendar = this.dataSourceCalendar.concat(selectedItemList)

    },
    cancelCalendar(){
      this.dataSourceCalendar = []
      this.selectedCalendarItemList = []
      this.getCalendar()
    },
    saveCalendar(){
      if(!this.$refs.form.validate()) return
    },
    deleteCalendar(){

    },
    removeWeekends(rangoFechas) {
      let item = {
        idCalendario: null,
        startDate: new Date(rangoFechas.startDate),
        endDate: new Date(rangoFechas.endDate),
        typeOfDay: rangoFechas.typeOfDay,
      }
      let rangoFechasList = [];
      let fechaPuntero = new Date(rangoFechas.startDate);
      while(fechaPuntero <= rangoFechas.endDate){
        // Si es viernes establecemos fechaPuntero como fecha fin
        if(fechaPuntero.getDay() === 5){
          item.endDate = new Date(fechaPuntero)
          rangoFechasList.push(Object.assign({}, item))
        }
        // Si es lunes establecemos fechaPuntero como fecha inicio en un nuevo item
        else if(fechaPuntero.getDay() === 1){
          item.startDate = new Date(fechaPuntero);
        }
        // Si es cualquier otro dia avanzamos puntero
        fechaPuntero.setDate(fechaPuntero.getDate()+1);
      }

      // Si no se llego al viernes en el bucle, establecemos ultima fecha del rango
      if(fechaPuntero.getDay() !== 6){
        item.endDate = new Date(rangoFechas.endDate)
        rangoFechasList.push(Object.assign({}, item))
      }

      return rangoFechasList

    },
    onChangeSelectedTypeOfDay(){

    },
    customDayRenderer: function(element, date){
      let datasourceItem
      let isDateSelected = undefined !== this.selectedCalendarItemList
          .find(item=> item.startDate <= date && item.endDate >=date)


      if(!isDateSelected){
        datasourceItem = this.dataSourceCalendar.find(item=> item.startDate <= date && item.endDate >=date)
        if(datasourceItem !== undefined){
          element.parentElement.style.backgroundColor = datasourceItem.typeOfDay.color
        }
      }
      else element.parentElement.style.backgroundColor = '#9E9E9E'

    },
    ////////////////SIN REFACTORIZAR/////////////////////
    // clickDay(diaSeleccionado) {
    //   this.diaSeleccionado = diaSeleccionado
    //   this.day = Object.assign({}, this.defaultDay)
    //   this.idCalendarioSeleccionado = null
    //   //compruebo si el dia seleccionado tiene algún evento
    //   if (diaSeleccionado.events.length !== 0 && diaSeleccionado.events[diaSeleccionado.events.length-1].idCalendario !== '') {
    //     this.idCalendarioSeleccionado = diaSeleccionado.events[diaSeleccionado.events.length-1].idCalendario
    //     this.diasSeleccionadosAux.push(diaSeleccionado.events[0])
    //     this.day.idCalendario = this.idCalendarioSeleccionado
    //   }
    //   this.day.startDate = diaSeleccionado.date
    //   this.day.endDate = diaSeleccionado.date
    //   this.day.nombre = 'seleccionado'
    //   this.day.idOficina = this.oficinaSeleccionada
    //   let insertar = true;
    //   //si el datasource está vacio inserto el elemento para seleccionarlo
    //   if (this.dataSource.length === 0) {
    //     this.dataSource.push(this.day)
    //     this.diasSeleccionados.push(this.day)
    //     this.longitudSeleccion += 1
    //     insertar = false
    //   }
    //   //si el datasource no esta vacío compruebo que no esté el elemento antes de seleccionarlo
    //   else {
    //     let index1= this.dataSource.indexOf(diaSeleccionado.events[diaSeleccionado.events.length-1])
    //     let index2 = this.diasSeleccionados.indexOf(diaSeleccionado.events[diaSeleccionado.events.length-1])
    //     let index3 = this.diasSeleccionadosAux.indexOf(diaSeleccionado.events[0])
    //     if(index2 !== -1) {
    //       this.dataSource.splice(index1, 1)
    //       this.diasSeleccionados.splice(index2, 1)
    //       insertar = false
    //       this.longitudSeleccion -= 1
    //       if (index3 !== -1) {
    //         this.diasSeleccionadosAux.splice(index3, 2)
    //       }
    //     }
    //   }
    //   //si no está el elemento en el datasource lo inserto
    //   if (insertar === true) {
    //     this.dataSource.push(this.day)
    //     this.diasSeleccionados.push(this.day)
    //     this.longitudSeleccion += 1
    //   }
    //   this.editedIndex = -1
    //   console.log(this.diaSeleccionado.events)
    //   console.log(this.diasSeleccionadosAux)
    // },
    //
    // quitarSeleccionados() {
    //   this.editedIndex = this.dataSource.length - this.diasSeleccionados.length
    //   this.dataSource.splice(this.editedIndex, this.longitudSeleccion)
    //   this.diasSeleccionados = Object.assign([], this.arrayVacio)
    //   this.diasSeleccionadosAux = Object.assign([], this.arrayVacio)
    //   this.longitudSeleccion = 0
    //   this.editedIndex = -1
    //   this.numeroHoras = Object.assign([], this.arrayVacio)
    //   this.tipoDeDiaSeleccionado = Object.assign([], this.arrayVacio)
    // },
    //
    // guardarDias() {
    //   if (this.diaSeleccionado.events.length >= 2) {
    //     this.quitarSeleccionados()
    //     return gestionarAvisos('error', this.$t('tErrorAlert'),
    //         this.$t('e1610'))
    //   }
    //   for (let i = 0; i < this.diasSeleccionados.length; i++) {
    //     this.diasSeleccionados[i].color = this.tipoDeDiaSeleccionado.color
    //     this.diasSeleccionados[i].nombre = this.tipoDeDiaSeleccionado.nombre
    //     this.diasSeleccionados[i].idOficina = this.oficinaSeleccionada
    //     this.diasSeleccionados[i].numeroHoras = this.numeroHoras
    //     this.diasSeleccionados[i].fechaInicio = this.diasSeleccionados[i].startDate
    //     this.diasSeleccionados[i].fechaFin = this.diasSeleccionados[i].endDate
    //     this.diasSeleccionados[i].idCalendario = ''
    //   }
    //   calendarioService.addDay(this.diasSeleccionados)
    //       .then(() => {
    //         this.showSuccessMessage(this.$t('lRegisterAlert'))
    //         this.retrieveCalendario()
    //         this.quitarSeleccionados()
    //       })
    //       .catch((error) => {
    //         gestionarErrores(error, 'error', this.$t('e1610'),
    //             this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
    //       })
    // },
    //
    // guardarJornada() {
    //   let dia1 = this.diasSeleccionados[0]
    //   if (this.longitudSeleccion === 2) {
    //     let dia2 = this.diasSeleccionados[1]
    //     //comprobamos cual de las dos fechas es mayor
    //     if (dia1.startDate <= dia2.endDate) {
    //       this.day.fechaInicio = dia1.startDate
    //       this.day.fechaFin = dia2.endDate
    //     } else {
    //       this.day.fechaInicio = dia2.startDate
    //       this.day.fechaFin = dia1.endDate
    //     }
    //   }
    //   else {
    //     this.day.fechaInicio = dia1.startDate
    //     this.day.fechaFin = dia1.endDate
    //   }
    //   this.day.color = this.tipoDeDiaSeleccionado.color
    //   this.day.nombre = this.tipoDeDiaSeleccionado.nombre
    //   this.day.idOficina = this.oficinaSeleccionada
    //   this.day.numeroHoras = this.numeroHoras
    //   this.day.idCalendario = ''
    //   if (this.diasSeleccionadosAux.length !== 0) {
    //     return this.actualizarJornada()
    //   }
    //   calendarioService.addJornada(this.day)
    //       .then(() => {
    //         this.quitarSeleccionados()
    //         this.retrieveCalendario()
    //         this.showSuccessMessage(this.$t('lRegisterAlert'))
    //         this.day = Object.assign({}, this.defaultDay)
    //       })
    //       .catch((error) => {
    //         gestionarErrores(error, 'error', this.$t('e1610'),
    //             this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
    //       })
    // },
    //
    // actualizarJornada() {
    //   this.diasSeleccionadosAux.unshift(this.day)
    //   this.diasSeleccionadosAux[1].fechaInicio = this.diasSeleccionadosAux[1].startDate
    //   this.diasSeleccionadosAux[1].fechaFin = this.diasSeleccionadosAux[1].endDate
    //   if (this.diasSeleccionadosAux.length === 3){
    //     this.diasSeleccionadosAux[2].fechaInicio = this.diasSeleccionadosAux[2].startDate
    //     this.diasSeleccionadosAux[2].fechaFin = this.diasSeleccionadosAux[2].endDate
    //   }
    //   calendarioService.updateJornada(this.diasSeleccionadosAux)
    //       .then(() => {
    //         this.quitarSeleccionados()
    //         this.retrieveCalendario()
    //         this.showSuccessMessage(this.$t('lRegisterAlert'))
    //       })
    //       .catch((error) => {
    //         gestionarErrores(error, 'error', this.$t('e1610'),
    //             this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
    //         this.quitarSeleccionados()
    //       })
    // },
    //
    // guardarCaducidad() {
    //   for (let i = 0; i < this.dataSource.length; i++) {
    //     if (this.dataSource[i].nombre === 'Caducidad' && this.oficinaSeleccionada === 1) {
    //       calendarioService.deleteDay([this.dataSource[i].idCalendario, this.dataSource[i].idCalendario + 1])
    //       break
    //     }
    //     else if (this.dataSource[i].nombre === 'Caducidad' && this.oficinaSeleccionada === 2) {
    //       calendarioService.deleteDay([this.dataSource[i].idCalendario, this.dataSource[i].idCalendario - 1])
    //       break
    //     }
    //   }
    //   this.day = Object.assign({}, this.defaultDay)
    //   this.diasSeleccionados.push(this.day)
    //   for (let j = 0; j < this.diasSeleccionados.length; j++) {
    //     this.diasSeleccionados[j].color = this.tipoDeDiaSeleccionado.color
    //     this.diasSeleccionados[j].nombre = this.tipoDeDiaSeleccionado.nombre
    //     this.diasSeleccionados[j].idOficina = j + 1
    //     this.diasSeleccionados[j].numeroHoras = 0
    //     this.diasSeleccionados[j].fechaInicio = this.diasSeleccionados[0].startDate
    //     this.diasSeleccionados[j].fechaFin = this.diasSeleccionados[0].endDate
    //     this.diasSeleccionados[j].idCalendario = ''
    //   }
    //   let descripcion = [this.diasSeleccionados[0].startDate.toLocaleDateString(), this.$t('lHolidayExpiration'), this.previusYear.getFullYear()]
    //   this.fechaDeCaducidad.descripcion = descripcion[0].toString() + ' ' + descripcion[1].toString() + ' ' + descripcion[2].toString()
    //   this.fechaDeCaducidad.numVacaciones = this.diasVacaciones
    //   this.fechaDeCaducidad.fecha = this.diasSeleccionados[0].startDate
    //   calendarioService.addDay(this.diasSeleccionados)
    //       .then(() => {
    //         this.retrieveCalendario()
    //         calendarioService.addCaducidad(this.fechaDeCaducidad)
    //             .then(() => {
    //               this.showSuccessMessage(this.$t('lRegisterAlert'))
    //               this.retrieveCalendario()
    //               this.quitarSeleccionados()
    //               this.close()
    //             })
    //             .catch((error) => {
    //               gestionarErrores(error, 'error', this.$t('e1610'),
    //                   this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
    //               this.close()
    //         })
    //       })
    //       .catch((error) => {
    //         gestionarErrores(error, 'error', this.$t('e1610'),
    //             this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
    //         this.close()
    //   })
    // },
    //
    // eliminarDia() {
    //   let ids = []
    //   for (let i = 0; i < this.longitudSeleccion; i++) {
    //     ids.push(this.diasSeleccionados[i].idCalendario)
    //   }
    //   calendarioService.deleteDay(ids)
    //       .then(() => {
    //         this.showSuccessMessage(this.$t('lRegisterAlert'))
    //         this.quitarSeleccionados()
    //         this.retrieveCalendario()
    //       })
    //       .catch((error) => {
    //         gestionarErrores(error, 'error', this.$t('lErrorAlert'),
    //             this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
    //         this.quitarSeleccionados()
    //       })
    // },
    //
    // retrieveCalendario(idOficina) {
    //   this.quitarSeleccionados()
    //   if(idOficina !== undefined)
    //     this.oficinaSeleccionada = idOficina
    //   this.dataSource = Object.assign([], this.arrayVacio)
    //   calendarioService.retrieveCalendario(this.oficinaSeleccionada)
    //       .then((response) => {
    //         for (let i = 0; i < response.data['listaJornadas'].length; i++) {
    //           if (response.data['listaJornadas'][i].nombre === "Jornada Normal") {
    //             this.day.color = '#E3DAF7'
    //             this.insertar(response.data['listaJornadas'][i])
    //           }
    //           if (response.data['listaJornadas'][i].nombre === "Jornada Intensiva") {
    //             this.day.color = '#2ECC71'
    //             this.insertar(response.data['listaJornadas'][i])
    //           }
    //           if (response.data['listaJornadas'][i].nombre === "Jornada Reducida") {
    //             this.day.color = '#F4D03F'
    //             this.insertar(response.data['listaJornadas'][i])
    //           }
    //         }
    //         for (let i = 0; i < response.data['listaDias'].length; i++) {
    //           if (response.data['listaDias'][i].nombre === "Dia Future") {
    //             this.day.color = '#5DADE2'
    //             this.insertar(response.data['listaDias'][i])
    //           }
    //           if (response.data['listaDias'][i].nombre === "Dia Festivo") {
    //             this.day.color = '#D98880'
    //             this.insertar(response.data['listaDias'][i])
    //           }
    //         }
    //         for (let i = 0; i < response.data['listaDias'].length; i++) {
    //           if (response.data['listaDias'][i].nombre === "Caducidad") {
    //             this.day.color = '#546E7A'
    //             this.insertar(response.data['listaDias'][i])
    //           }
    //         }
    //       })
    //       .catch((error) => {
    //         gestionarErrores(error, 'error', this.$t('lErrorAlert'),
    //             this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
    //       })
    // },
    //
    // insertar(diaInsertado) {
    //   this.day.idCalendario = diaInsertado.idCalendario
    //   this.day.startDate = new Date(diaInsertado.fechaInicio)
    //   this.day.endDate = new Date(diaInsertado.fechaFin)
    //   this.day.nombre = diaInsertado.nombre
    //   this.day.idOficina = diaInsertado.idOficina
    //   this.day.numeroHoras = diaInsertado.numeroHoras
    //   this.dataSource.push(this.day)
    //   this.day = Object.assign({}, this.defaultDay)
    // },
    //
    // validateGuardar() {
    //   if (this.longitudSeleccion === 0){
    //     return gestionarAvisos('warning', this.$t('tErrorAlert'), this.$t('e1617'))
    //   }
    //   if ((this.tipoDeDiaSeleccionado.nombre === 'Jornada Normal' ||
    //       this.tipoDeDiaSeleccionado.nombre === 'Jornada Intensiva' ||
    //       this.tipoDeDiaSeleccionado.nombre === 'Jornada Reducida') &&
    //       this.numeroHoras.length !== 0){
    //     if (this.longitudSeleccion === 1 || this.longitudSeleccion === 2)  {
    //       this.validate()
    //       this.guardarJornada()
    //     }
    //     else {
    //       gestionarAvisos('warning', this.$t('tErrorAlert'),
    //           this.$t('e1612'))
    //     }
    //   }
    //   else if ((this.tipoDeDiaSeleccionado.nombre === 'Dia Future' ||
    //       this.tipoDeDiaSeleccionado.nombre === 'Dia Festivo') &&
    //       this.numeroHoras.length !== 0) {
    //     //comprobamos que haya un a jornada debajo del dia a insertar
    //     if(this.idCalendarioSeleccionado != null) {
    //       this.validate()
    //       this.guardarDias()
    //     }
    //     else {
    //       gestionarAvisos('warning', this.$t('tErrorAlert'),
    //           this.$t('e1613'))
    //     }
    //   }
    //   else if (this.tipoDeDiaSeleccionado.nombre === 'Caducidad' && this.numeroHoras.length === 0) {
    //     //comprobamos que haya una jornada debajo del dia a insertar
    //     if (this.longitudSeleccion > 1)
    //       return gestionarAvisos('warning', this.$t('tErrorAlert'), this.$t('e1615'))
    //     if(this.idCalendarioSeleccionado != null) {
    //       this.fechaCaducidad = this.diasSeleccionados[this.diasSeleccionados.length - 1].startDate
    //       this.dialogCaducidad = true
    //     }
    //   else {
    //       gestionarAvisos('warning', this.$t('tErrorAlert'), this.$t('e1614'))
    //     }
    //   }
    //   else {
    //     gestionarAvisos('warning', this.$t('tErrorAlert'),
    //         this.$t('e1611'))
    //   }
    // },
    //
    // validateEliminar() {
    //   for (let i = 0 ; i < this.longitudSeleccion ; i++) {
    //     this.diasSeleccionados[i].nombre = this.diaSeleccionado.events[this.diaSeleccionado.events.length-1].nombre
    //     //comrpobamos que el día a borrar sea un día y no una jornada
    //     if (this.diasSeleccionados[i].nombre === 'Dia Festivo' || this.diasSeleccionados[i].nombre === 'Dia Future') {
    //       this.eliminarDia()
    //     }
    //     else {
    //       gestionarAvisos('error', this.$t('tErrorAlert'),
    //           this.$t('e1616'))
    //       this.quitarSeleccionados()
    //       break
    //     }
    //   }
    // },
    //
    // disabledNumeroHoras(){
    //   if (this.tipoDeDiaSeleccionado.nombre === 'Caducidad') {
    //     this.disabledNumHoras = true
    //     this.numeroHoras = ''
    //   }
    //   else
    //     this.disabledNumHoras = false
    // },
    //
    // saveItemConfirm() {
    //   if (this.validate()) {
    //     this.guardarCaducidad()
    //   }
    // },
    //
    // validate() {
    //   return this.$refs.form.validate()
    // },
    //
    // close() {
    //   this.dialogCaducidad = false
    //   this.clearValidations()
    // },
    //
    // clearValidations() {
    //   if (this.$refs.form) {
    //     return this.$refs.form.reset()
    //   }
    // },
    //
    // showErrorMessage(message) {
    //   this.$swal({
    //     icon: 'error',
    //     title: this.$t('tErrorAlert'),
    //     text: message
    //   })
    // },
    // showSuccessMessage(message) {
    //   this.$swal({
    //     icon: 'success',
    //     title: this.$t('tOkAlert'),
    //     text: message
    //   })
    // },
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    }
  },
}
</script>

