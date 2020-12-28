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
                  label="Seleccionar Oficina"
                  outlined
              >
              </v-select>
            </v-col>
            <v-col cols="8 pb-0" md="10" align="center">
              <p style="color:red; font-size:20px; font-family:Arial,serif"> RECUERDE QUE DEBE INTRODUCIR UNA JORNADA A TODOS LOS DÍAS, EXCEPTO FINES DE SEMANA</p>
            </v-col>
          </div>
        </v-card-title>
        <hr class="mx-5 mb-3">

        <div v-show="oficinaSeleccionada !== ''">
          <v-row style="width:95%; margin:auto" align="center">
            <v-col cols="2">
              <label class="">Tipo de día</label>
              <v-select
                  class="pt-3 text-left"
                  v-model="tipoDeDiaSeleccionado"
                  :items="tipoDeDia"
                  item-text="nombre"
                  item-value="color"
                  :rules="[v => !!v || 'Item is required']"
                  label="Días"
                  return-object
                  outlined
                  single-line
              >
              </v-select>
            </v-col>
            <v-col cols="2">
              <label class="">Número de horas</label>
              <v-text-field
                  v-model="numeroHoras"
                  :rules="[rules.validations.required, rules.validations.maxLength2]"
                  class="pt-3"
                  outlined
                  label="Horas"
              >
              </v-text-field>
            </v-col>

            <v-col class="text-center pa-3" >
              Jornada Normal
              <span style="background-color:#E3DAF7; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center pa-3">
              Jornada Intensiva
              <span style="background-color:#2ECC71; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center pa-3">
              Jornada Reducida
              <span style="background-color:#F4D03F; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center pr-0">
              Días Future
              <span style="background-color:#5DADE2;  padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col  class="text-center pl-0 pr-0">
              Días Festivos
              <span style="background-color:#D98880; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center pl-0 pr-0">
              Caducidad
              <span id="span" style="background-color:white; border: 1px solid #000000; padding-left:19px; margin-left:5px" ></span>
            </v-col>
          </v-row>

          <div class="ma-5 mt-0">
          <v-card elevation="5">
            <div v-show="oficinaSeleccionada === '1'">
              <div class="text-h5 pa-3">Madrid</div>
              <Calendar
                  style="height: 500px"
                  :data-source="dataSourceMadrid"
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
              <div class="text-h5 pa-3">Cuenca</div>
              <Calendar
                  style="height: 500px"
                  :data-source="dataSourceCuenca"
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
            <v-col align="left">
              <v-btn
                  class="ma-5"
              >
                Cancelar
              </v-btn>
            </v-col>
            <v-col align="right">
              <v-btn
                  class="ma-5 mr-0"
                  color="error"
                  @click="eliminar"
              >
                Eliminar
              </v-btn>
              <v-btn
                  class="ma-5"
                  color="primary"
                  @click="validateGuardar"
              >
                Guardar
              </v-btn>
            </v-col>
          </v-row>
        </div>
      </v-card>
    </div>
  </div>
</template>

<script>
import Calendar from 'v-year-calendar';
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import {calendarioService} from "@/services/mantenimiento/calendario.service";
import validations from '@/mixins/validations'

var currentYear = new Date().getFullYear();
// console.log(Calendar);

export default {
  components: {
    Calendar
  },
  data () {
    return {
      longitudSeleccion: 0,
      currentDay: new Date().getDay(),
      previusYear: new Date(currentYear-1,0,1),
      nextYear:  new Date(currentYear+1,11,31),
      eventStartDate: null,
      eventEndDate: null,
      language: "es",
      numeroHoras: null,
      editedIndex: -1,
      rules: {
        validations: validations,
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
      dataSourceMadrid: [],
      dataSourceCuenca: [],
      // diaSeleccionado: [],
      diasSeleccionados: [],
      defaultDiasSeleccionados: [],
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
          color: '#000000',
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
      // this.diaSeleccionado = eventos
      //compruebo si el dia seleccionado tiene algún evento
      if (eventos.length !== 0) {
        this.day.idCalendario = eventos[eventos.length - 1].idCalendario
      }
      this.day.startDate = diaSeleccionado.date
      this.day.endDate = diaSeleccionado.date
      this.day.nombre = 'seleccionado'
      this.day.idOficina = this.oficinaSeleccionada
      console.log(eventos)
      console.log(this.day)
      let insertar = true;
      //si el datasource está vacio inserto el elemento para seleccionarlo
      if (this.dataSourceMadrid.length === 0) {
        this.dataSourceMadrid.push(this.day)
        this.diasSeleccionados.push(this.day)
        this.longitudSeleccion += 1
        insertar = false
      }
      //si no esta vacio compruebo que no este el elemento antes de seleccionarlo
      else {
        for (let i = 0; i < this.dataSourceMadrid.length; i++) {
          if (this.dataSourceMadrid[i].startDate.getTime() === this.day.startDate.getTime() && this.dataSourceMadrid[i].nombre === 'seleccionado') {
            this.dataSourceMadrid.splice(i, 1)
            this.editedIndex = this.diasSeleccionados.indexOf(this.day)
            this.diasSeleccionados.splice(this.editedIndex, 1)
            insertar = false
            this.longitudSeleccion -= 1
            break
          }
        }
      }
      //si no está el elemento en el datasource lo inserto
      if (insertar === true ){
        this.dataSourceMadrid.push(this.day)
        this.diasSeleccionados.push(this.day)
        this.longitudSeleccion += 1
      }
      this.day = Object.assign({}, this.defaultDay)
      this.editedIndex = -1
    },

    quitarSeleccionados () {
      let numeroDeDiasSeleccionados = this.diasSeleccionados.length
      this.editedIndex = this.dataSourceMadrid.length - this.diasSeleccionados.length
      this.dataSourceMadrid.splice(this.editedIndex, numeroDeDiasSeleccionados)
      this.diasSeleccionados = Object.assign([], this.defaultDiasSeleccionados)
      this.longitudSeleccion = 0
      this.editedIndex = -1
    },

    validateGuardar () {
      if (this.tipoDeDiaSeleccionado.nombre === 'Jornada Normal' && this.longitudSeleccion === 2){
        this.guardarJornada()
      }
      else if (this.tipoDeDiaSeleccionado.nombre === 'Jornada Intensiva' && this.longitudSeleccion === 2){
        this.guardarJornada()
      }
      else if (this.tipoDeDiaSeleccionado.nombre === 'Jornada Reducida' && this.longitudSeleccion === 2) {
        this.guardarJornada()
      }
      else if ((this.tipoDeDiaSeleccionado.nombre === 'Dia Future' ||
          this.tipoDeDiaSeleccionado.nombre === 'Dia Festivo' ||
          this.tipoDeDiaSeleccionado.nombre === 'Caducidad') && this.numeroHoras !== null) {
        this.guardarDias()
      }
      else {
        this.showErrorMessage()
      }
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
              this.showSuccessMessage(this.$t('lRegisterAlert'))
              this.retrieveCalendario(this.oficinaSeleccionada)
              this.quitarSeleccionados()
          })
          .catch((error) => {
            this.showErrorMessage()
          })
    },
    guardarJornada () {
      let dia1 = this.dataSourceMadrid.length - 2
      let dia2 = this.dataSourceMadrid.length - 1
      //comprobamos cual de las dos fechas es mayor
      if (this.dataSourceMadrid[dia1].startDate < this.dataSourceMadrid[dia2].endDate){
        this.day.startDate = this.dataSourceMadrid[dia1].startDate
        this.day.endDate = this.dataSourceMadrid[dia2].endDate
      }
      else {
        this.day.startDate = this.dataSourceMadrid[dia2].startDate
        this.day.endDate = this.dataSourceMadrid[dia1].endDate
      }
      this.day.color = this.tipoDeDiaSeleccionado.color
      this.day.nombre = this.tipoDeDiaSeleccionado.nombre
      this.day.idOficina = this.oficinaSeleccionada
      this.day.numeroHoras = this.numeroHoras
      this.dataSourceMadrid.splice(dia1, 2)
      calendarioService.addJornada(this.day)
          .then((response) => {
            console.log("Jornada añadida")
            this.quitarSeleccionados()
            this.retrieveCalendario(this.oficinaSeleccionada)
            this.showSuccessMessage(this.$t('lRegisterAlert'))
            this.day = Object.assign({}, this.defaultDay)
          })
          .catch((error) => {
            this.showErrorMessage()
          })
    },

    eliminar() {
      let ids = []
      console.log(this.dataSourceMadrid)
      console.log(this.diasSeleccionados)
      console.log(this.longitudSeleccion)
      for (let i=0 ; i < this.longitudSeleccion; i++) {
        ids.push(this.diasSeleccionados[i].idCalendario)
      }
      console.log(ids)
      calendarioService.deleteDay(ids)
          .then((response) => {
            console.log(this.dataSourceMadrid)
            this.showSuccessMessage()
            this.quitarSeleccionados()
            this.retrieveCalendario(this.oficinaSeleccionada)
          })
      .catch((error) =>{
        this.showErrorMessage()
      })
    },

    insertar(objeto) {
      this.day.idCalendario = objeto.idCalendario
      this.day.startDate = new Date(objeto.fechaInicio)
      this.day.endDate = new Date(objeto.fechaFin)
      this.day.nombre = objeto.nombre
      this.day.idOficina = objeto.idOficina
      this.day.numeroHoras = objeto.numeroHoras
      // this.day.fechaAlta = objeto.fechaAlta
      // this.day.fechaModi = objeto.fechaModi
      // this.day.idCiaUsuarioAlta = objeto.idCiaUsuarioAlta
      // this.day.idCiaUsuarioModi = objeto.idCiaUsuarioModi
      if (this.day.idOficina === 1) {
        this.dataSourceMadrid.push(this.day)
      } else {
        this.dataSourceCuenca.push(this.day)
      }
      this.day = Object.assign({}, this.defaultDay)
    },

    retrieveCalendario(id) {
      this.dataSourceMadrid = Object.assign([], this.defaultEvents)
      this.dataSourceCuenca = Object.assign([], this.defaultEvents)
      calendarioService.retrieveCalendario(id)
          .then((response) => {
            for (let i = 0; i < response.data['listaJornadas'].length; i++) {
              if (response.data['listaJornadas'][i].nombre === "Jornada Normal") {
                this.day.color = '#E3DAF7'
                let objeto = response.data['listaJornadas'][i]
                this.insertar(objeto)
              }
              if (response.data['listaJornadas'][i].nombre === "Jornada Intensiva") {
                this.day.color = '#2ECC71'
                let objeto = response.data['listaJornadas'][i]
                this.insertar(objeto)
              }
              if (response.data['listaJornadas'][i].nombre === "Jornada Reducida") {
                this.day.color = '#F4D03F'
                let objeto = response.data['listaJornadas'][i]
                this.insertar(objeto)
              }
            }
            for (let i = 0; i < response.data['listaDias'].length; i++) {
              if (response.data['listaDias'][i].nombre === "Dia Future") {
                this.day.color = '#5DADE2'
                let objeto = response.data['listaDias'][i]
                this.insertar(objeto)
              }
              if (response.data['listaDias'][i].nombre === "Dia Festivo") {
                this.day.color = '#D98880'
                let objeto = response.data['listaDias'][i]
                this.insertar(objeto)              }
              if (response.data['listaDias'][i].nombre === "Caducidad") {
                this.day.color = '#000000'
                let objeto = response.data['listaDias'][i]
                this.insertar(objeto)              }
            }
            console.log(response.data)
          })
          .catch((error) =>{
            this.showErrorMessage()
          })
    },
    validate () {
      return this.$refs.form.validate()
    },
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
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
      this.retrieveCalendario(1)
      this.retrieveCalendario(2)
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