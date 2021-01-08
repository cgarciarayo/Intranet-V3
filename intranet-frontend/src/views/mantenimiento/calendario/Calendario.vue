<template>
  <div>
    <div class="mt-5 pl-5" v-if="this.pageTitle">
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="5">
        <v-card-title>
          <div id="card-title" class="row pl-3">
            <v-col cols="4 pb-0" md="2">
              <label>Oficina</label>
              <v-select
                  class="pt-3"
                  v-model="oficinaSeleccionada"
                  :items="oficinas"
                  item-text="nombre"
                  item-value="id"
                  :label="$t('lSelectOffice')"
                  outlined
                  @change="retrieveCalendario()"
              >
              </v-select>
            </v-col>
            <v-col cols="8 pb-0" md="10" align="center">
              <p style="color:red; font-size:20px; font-family:Arial,serif">{{ $t('lCalendarInfo') }}</p>
            </v-col>
          </div>
        </v-card-title>
<!--        <hr class="mx-5 mb-3">-->

          <v-form ref="form" v-show="oficinaSeleccionada !== ''">
            <v-row style="width:95%; margin:auto" align="center">
              <v-col>
                <label class="">{{ $t('lTypeOfDay') }}</label>
                <v-select
                    class="pt-3 text-left"
                    v-model="tipoDeDiaSeleccionado"
                    :items="tipoDeDia"
                    item-text="nombre"
                    item-value="color"
                    :label="$t('lDay')"
                    return-object
                    outlined
                    single-line
                    required
                >
                </v-select>
              </v-col>
              <v-col>
                <label class="">{{ $t('lNumberOfHours') }}</label>
                <v-text-field
                    v-model="numeroHoras"
                    class="pt-3"
                    outlined
                    :label="$t('lHours')"
                >
                </v-text-field>
              </v-col>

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
                <span id="span" style="background-color:white; border: 1px solid #546E7A; padding-left:19px; margin-left:5px" ></span>
              </v-col>
            </v-row>

            <v-dialog v-model="dialogCaducidad" persistent max-width="500px">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline"> {{this.fechaCaducidad.toLocaleDateString()}} {{ $t('lHolidayExpiration') }} {{ this.previusYear.getFullYear() }}</span>
                  </v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row justify="space-between">
                        <v-text-field
                            v-model="diasVacaciones"
                            :rules="[rules.val.required]"
                            :label="$t('lHolidayDays')"
                            :placeholder="$t('lRequiredPlaceholder')"
                        ></v-text-field>
                      </v-row>
                    </v-container>
                  </v-card-text>
                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                    <v-spacer></v-spacer>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>

            <div class="ma-5 mt-0">
              <v-card elevation="5">
                <div v-show="oficinaSeleccionada === '1'">
                  <div class="text-h5 pa-3">{{ $t('tMadrid') }}</div>
                  <Calendar
                      style="height: 500px"
                      :data-source="dataSource"
                      :language="language"
                      :min-date="previusYear"
                      :max-date="nextYear"
                      :disabled-week-days="[0,6]"
                      :enable-range-selection="true"
                      render-style="background"
                      :enable-context-menu="true"
                      @click-day="clickDay"
                  >
                  </Calendar>
                </div>
                <div v-show="oficinaSeleccionada === '2'">
                  <div class="text-h5 pa-3">{{ $t('tCuenca') }}</div>
                  <Calendar
                      style="height: 500px"
                      :data-source="dataSource"
                      :language="language"
                      :min-date="previusYear"
                      :max-date="nextYear"
                      :disabled-week-days="[0,6]"
                      render-style="background"
                      @click-day="clickDay"
                  >
                  </Calendar>
                </div>
              </v-card>
            </div>
            <v-row>
              <v-col class="col-6">
                <v-btn
                    class="ma-5"
                >
                  {{ $t('bCancel') }}
                </v-btn>
              </v-col>
              <v-col class="col-6 text-right">
                <v-btn
                    class="ma-5 mr-0"
                    color="error"
                    @click="eliminar"
                >
                  {{ $t('ttDelete') }}
                </v-btn>
                <v-btn
                    class="ma-5"
                    color="primary"
                    @click="validateGuardar"
                >
                  {{ $t('bSave') }}
                </v-btn>
              </v-col>
            </v-row>
          </v-form>
      </v-card>
    </div>
  </div>
</template>

<script>
import {calendarioService} from "@/services/mantenimiento/calendario.service";
import validations from '@/mixins/validations'
import Calendar from 'v-year-calendar';
import '@/views/mantenimiento/calendario/CalendarioLanguage'

var currentYear = new Date().getFullYear();
// console.log(Calendar);

export default {
  components: {
    Calendar
  },
  data () {
    return {
      currentDay: new Date().getDay(),
      currentDate: new Date().getDate(),
      previusYear: new Date(currentYear-1,0,1),
      nextYear:  new Date(currentYear+1,11,31),
      fechaCaducidad: new Date,
      eventStartDate: null,
      eventEndDate: null,
      language: "es",
      numeroHoras: '',
      editedIndex: -1,
      dialogCaducidad: false,
      diasVacaciones: null,
      rules: {
        val: validations,
      },
      fechaDeCaducidad: {
        descripcion: '',
        numVacaciones: null,
        fecha: null,
      },
      day: {
        idCalendario: '',
        color: "#9E9E9E",
        startDate: null,
        endDate: null,
        nombre: '',
        idOficina: '',
        fechaAlta: null,
        fechaModi: null,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: '',
        numeroHoras: ''
      },
      defaultDay: {
        idCalendario: '',
        color: "#9e9e9e",
        startDate: null,
        endDate: null,
        nombre: '',
        idOficina: '',
        fechaAlta: null,
        fechaModi: null,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: '',
        numeroHoras: ''
      },
      dataSource: [],
      arrayVacio: [],
      longitudSeleccion: 0,
      diasSeleccionados: [],
      oficinaSeleccionada: '',
      oficinas: [
        {
          nombre: 'Madrid',
          id: '1'
        },
        {
          nombre: 'Cuenca',
          id: '2'
        }
      ],
      tipoDeDiaSeleccionado: [],
      tipoDeDia: [
        {
          nombre: 'Jornada Normal',
          color: '#E3DAF7'
        },
        {
          nombre: 'Jornada Intensiva',
          color: '#2ECC71'
        },
        {
          nombre: 'Jornada Reducida',
          color: '#F4D03F',
        },
        {
          nombre: 'Dia Future',
          color: '#5DADE2',
        },
        {
          nombre: 'Dia Festivo',
          color: '#D98880',
        },
        {
          nombre: 'Caducidad',
          color: '#546E7A',
        }
      ],
      // contextMenuItems: [
      //   {
      //     text: "Update",
      //     click: evt => {
      //       this.currentId = evt.id;
      //       this.eventStartDate = evt.startDate.toISOString().substring(0, 10);
      //       this.eventEndDate = evt.endDate.toISOString().substring(0, 10);
      //       this.currentName = evt.name;
      //       // this.currentLocation = evt.location;
      //       // this.show = true;
      //       console.log(evt)
      //     }
      //   },
      //   {
      //     text: "Delete",
      //     click: evt => {
      //       this.dataSource = this.dataSource.filter(item => item.id != evt.id);
      //     }
      //   }
      // ]
    }
  },

  methods: {
    clickDay (diaSeleccionado) {
      let eventos = diaSeleccionado.events
      //compruebo si el dia seleccionado tiene algún evento
      if (eventos.length !== 0) {
        this.day.idCalendario = eventos[eventos.length - 1].idCalendario
      }
      this.day.startDate = diaSeleccionado.date
      this.day.endDate = diaSeleccionado.date
      this.day.nombre = 'seleccionado'
      this.day.idOficina = this.oficinaSeleccionada
      let insertar = true;
      //si el datasource está vacio inserto el elemento para seleccionarlo
      if (this.dataSource.length === 0) {
        this.dataSource.push(this.day)
        this.diasSeleccionados.push(this.day)
        this.longitudSeleccion += 1
        insertar = false
      }
      //si el datasource no esta vacío compruebo que no esté el elemento antes de seleccionarlo
      else {
        for (let i = 0; i < this.dataSource.length; i++) {
          if (this.dataSource[i].startDate.getTime() === this.day.startDate.getTime() && this.dataSource[i].nombre === 'seleccionado') {
            this.dataSource.splice(i, 1)
            this.editedIndex = this.diasSeleccionados.indexOf(this.day)
            this.diasSeleccionados.splice(this.editedIndex, 1)
            insertar = false
            this.longitudSeleccion -= 1
            break
          }
        }
      }
      //si no está el elemento en el datasource lo inserto
      if (insertar === true){
        this.dataSource.push(this.day)
        this.diasSeleccionados.push(this.day)
        this.longitudSeleccion += 1
      }
      this.day = Object.assign({}, this.defaultDay)
      this.editedIndex = -1
    },

    quitarSeleccionados () {
      this.editedIndex = this.dataSource.length - this.diasSeleccionados.length
      this.dataSource.splice(this.editedIndex, this.longitudSeleccion)
      this.diasSeleccionados = Object.assign([], this.arrayVacio)
      this.longitudSeleccion = 0
      this.editedIndex = -1
    },

    guardarDias () {
      for (let i = 0 ; i < this.diasSeleccionados.length ; i++){
        this.diasSeleccionados[i].color = this.tipoDeDiaSeleccionado.color
        this.diasSeleccionados[i].nombre = this.tipoDeDiaSeleccionado.nombre
        this.diasSeleccionados[i].idOficina = this.oficinaSeleccionada
        this.diasSeleccionados[i].numeroHoras = this.numeroHoras
        this.diasSeleccionados[i].fechaInicio = this.diasSeleccionados[i].startDate
        this.diasSeleccionados[i].fechaFin = this.diasSeleccionados[i].endDate
      }
      calendarioService.addDay(this.diasSeleccionados)
          .then((response) => {
            console.log("Día añadido")
            console.log(response.data)
              this.showSuccessMessage(this.$t('lRegisterAlert'))
              this.retrieveCalendario()
              this.quitarSeleccionados()
          })
          .catch(() => {
            this.showErrorMessage(this.$t('lErrorAlert'))
          })
    },

    guardarJornada () {
      let dia1 = this.diasSeleccionados[0]
      if (this.longitudSeleccion === 2){
        let dia2 = this.diasSeleccionados[1]
        //comprobamos cual de las dos fechas es mayor
        if (dia1.startDate <= dia2.endDate){
          this.day.startDate = dia1.startDate
          this.day.endDate = dia2.endDate
        }
        else {
          this.day.startDate = dia2.startDate
          this.day.endDate = dia1.endDate
        }
      }
      else{
        this.day.startDate = dia1.startDate
        this.day.endDate = dia1.endDate
      }
      this.day.color = this.tipoDeDiaSeleccionado.color
      this.day.nombre = this.tipoDeDiaSeleccionado.nombre
      this.day.idOficina = this.oficinaSeleccionada
      this.day.numeroHoras = this.numeroHoras
      calendarioService.addJornada(this.day)
          .then(() => {
            console.log("Jornada añadida")
            this.quitarSeleccionados()
            this.retrieveCalendario()
            this.showSuccessMessage(this.$t('lRegisterAlert'))
            this.day = Object.assign({}, this.defaultDay)
          })
          .catch(() => {
            this.showErrorMessage(this.$t('lErrorAlert'))
          })
    },

    guardarCaducidad() {
      for (let i = 0 ; i < this.dataSource.length ; i++) {
        if (this.dataSource[i].nombre === 'Caducidad' && this.oficinaSeleccionada === '1') {
          console.log([this.dataSource[i].idCalendario, this.dataSource[i].idCalendario+1])
          calendarioService.deleteDay([this.dataSource[i].idCalendario, this.dataSource[i].idCalendario+1])
          .then(() => {
            console.log()
          })
          break
        }
        else if (this.dataSource[i].nombre === 'Caducidad' && this.oficinaSeleccionada === '2') {
          calendarioService.deleteDay([this.dataSource[i].idCalendario, this.dataSource[i].idCalendario-1])
          break
        }
      }
      this.diasSeleccionados.push(this.day)
      for (let i = 0 ; i < this.diasSeleccionados.length ; i++){
        this.diasSeleccionados[i].color = this.tipoDeDiaSeleccionado.color
        this.diasSeleccionados[i].nombre = this.tipoDeDiaSeleccionado.nombre
        this.diasSeleccionados[i].idOficina = i+1
        this.diasSeleccionados[i].numeroHoras = 0
        this.diasSeleccionados[i].fechaInicio = this.diasSeleccionados[0].startDate
        this.diasSeleccionados[i].fechaFin = this.diasSeleccionados[0].endDate
      }
      console.log(this.diasSeleccionados[0].startDate)
      let descripcion = [this.diasSeleccionados[0].startDate.toLocaleDateString(), this.$t('lHolidayExpiration'), this.previusYear.getFullYear()]
      this.fechaDeCaducidad.descripcion = descripcion[0].toString() + ' ' + descripcion[1].toString() + ' ' + descripcion[2].toString()
      this.fechaDeCaducidad.numVacaciones = this.diasVacaciones
      this.fechaDeCaducidad.fecha = this.diasSeleccionados[0].startDate
      console.log(this.fechaDeCaducidad)
      calendarioService.addDay(this.diasSeleccionados)
      .then(() => {
        this.retrieveCalendario()
        calendarioService.addCaducidad(this.fechaDeCaducidad)
            .then((response) => {
              console.log("Caducidad añadida")
              console.log(response.data)
              console.log("Dias vacaciones:", this.diasVacaciones)
              this.showSuccessMessage(this.$t('lRegisterAlert'))
              this.retrieveCalendario()
              this.quitarSeleccionados()
              this.close()
            }).catch(() => {
              this.showErrorMessage(this.$t('fallo cad')) //'lErrorAlert'))
              this.close()
            })
      }).catch(() => {
        this.showErrorMessage(this.$t('fallo dia')) //'lErrorAlert'))
        this.close()
      })
    },

    actualizarJornada(){
    },

    eliminar() {
      let ids = []
      console.log(this.ids)
      for (let i=0 ; i < this.longitudSeleccion; i++) {
        console.log(this.diasSeleccionados[i].nombre)
        ids.push(this.diasSeleccionados[i].idCalendario)
      }
      calendarioService.deleteDay(ids)
          .then(() => {
            this.showSuccessMessage(this.$t('lRegisterAlert'))
            this.quitarSeleccionados()
            this.retrieveCalendario()
          })
      .catch(() =>{
        this.showErrorMessage(this.$t('lErrorAlert'))
      })
    },

    retrieveCalendario() {
      this.dataSource = Object.assign([], this.arrayVacio)
      calendarioService.retrieveCalendario(this.oficinaSeleccionada)
          .then((response) => {
            for (let i = 0; i < response.data['listaJornadas'].length; i++) {
              if (response.data['listaJornadas'][i].nombre === "Jornada Normal") {
                this.day.color = '#E3DAF7'
                this.insertar(response.data['listaJornadas'][i])
              }
              if (response.data['listaJornadas'][i].nombre === "Jornada Intensiva") {
                this.day.color = '#2ECC71'
                this.insertar(response.data['listaJornadas'][i])
              }
              if (response.data['listaJornadas'][i].nombre === "Jornada Reducida") {
                this.day.color = '#F4D03F'
                this.insertar(response.data['listaJornadas'][i])
              }
            }
            for (let i = 0; i < response.data['listaDias'].length; i++) {
              if (response.data['listaDias'][i].nombre === "Dia Future") {
                this.day.color = '#5DADE2'
                this.insertar(response.data['listaDias'][i])
              }
              if (response.data['listaDias'][i].nombre === "Dia Festivo") {
                this.day.color = '#D98880'
                this.insertar(response.data['listaDias'][i])
              }
            }
            for (let i = 0; i < response.data['listaDias'].length; i++) {
              if (response.data['listaDias'][i].nombre === "Caducidad") {
                this.day.color = '#546E7A'
                this.insertar(response.data['listaDias'][i])
              }
            }
            // console.log(response.data)
          })
          .catch(() =>{
            this.showErrorMessage(this.$t('lErrorAlert'))
          })
    },

    insertar(diaInsertado) {
      this.day.idCalendario = diaInsertado.idCalendario
      this.day.startDate = new Date(diaInsertado.fechaInicio)
      this.day.endDate = new Date(diaInsertado.fechaFin)
      this.day.nombre = diaInsertado.nombre
      this.day.idOficina = diaInsertado.idOficina
      this.day.numeroHoras = diaInsertado.numeroHoras
      this.dataSource.push(this.day)
      this.day = Object.assign({}, this.defaultDay)
    },

    validateGuardar () {
      if ((this.tipoDeDiaSeleccionado.nombre === 'Jornada Normal' ||
          this.tipoDeDiaSeleccionado.nombre === 'Jornada Intensiva' ||
          this.tipoDeDiaSeleccionado.nombre === 'Jornada Reducida') &&
          (this.longitudSeleccion===1 || this.longitudSeleccion===2) && this.numeroHoras !== ''){
        this.guardarJornada()
      }
      else if ((this.tipoDeDiaSeleccionado.nombre === 'Dia Future' ||
          this.tipoDeDiaSeleccionado.nombre === 'Dia Festivo') && this.numeroHoras !== '') {
        this.guardarDias()
      }
      else if (this.tipoDeDiaSeleccionado.nombre === 'Caducidad' && this.longitudSeleccion===1 && this.numeroHoras === ''){
        this.fechaCaducidad = this.diasSeleccionados[0].startDate
        this.dialogCaducidad = true
      }
      else {
        this.showErrorMessage(this.$t('lErrorAlert'))
        this.quitarSeleccionados()
      }
    },

    saveItemConfirm () {
      if (this.validate()) {
        this.guardarCaducidad()
      }
    },

    validate () {
      return this.$refs.form.validate()
    },

    close () {
      this.dialogCaducidad = false
      this.clearValidations()
    },

    clearValidations () {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
    },

    showErrorMessage (message) {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: message
      })
    },
    showSuccessMessage (message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    },
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
  },
    created () {
    }
}
</script>

<style scoped>
hr {
  height: 18px;
  border: 0;
  background-color: #e9e8e8;
}

#span {

}

@media screen and (min-width: 620px) {
  #card-title {
    height: 120px;
  }
}

input[type="checkbox"] {
  margin-top: 12px;
}

tbody tr:nth-of-type(odd) {
  background-color: rgba(0, 0, 0, .03) !important;
}

.v-data-table > .v-data-table__wrapper > table > thead > tr > th
{
  font-size: 18px !important;
}

:focus {
  outline: none;
}
</style>