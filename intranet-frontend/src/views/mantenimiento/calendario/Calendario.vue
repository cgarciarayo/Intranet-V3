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
                  v-model="oficina"
                  :items="oficinas"
                  label="Seleccionar Oficina"
                  outlined
                  @change="change()"
              >
              </v-select>
            </v-col>
            <v-col cols="8 pb-0" md="10" align="center">
              <p style="color:red; font-size:20px; font-family:Arial"> RECUERDE QUE DEBE INTRODUCIR UNA JORNADA A TODOS LOS DÍAS, EXCEPTO FINES DE SEMANA</p>
            </v-col>
          </div>
        </v-card-title>
        <hr class="mx-5 mb-3">

        <v-row style="width:95%; margin:auto" align="center">
          <v-col cols="2">
            <label class="">Tipo de día</label>
            <v-select
                class="pt-3 text-left"
                v-model="dia"
                :items="nombre"
                label="Días"
                outlined
                single-line
            >
            </v-select>
          </v-col>
          <v-col cols="2">
            <label class="">Número de horas</label>
            <v-text-field
                v-model="numeroHoras"
                class="pt-3"
                outlined
                label="Horas"
            >
            </v-text-field>
          </v-col>

          <v-col class="text-center pa-3" >
            Jornada Normal
            <span style="background-color:#D7BDE2; padding-left:19px; margin-left:5px"></span>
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
            <span id="span" style="background-color:white; border: 1px solid black; padding-left:19px; margin-left:5px" ></span>
          </v-col>
        </v-row>

        <div class="ma-5 mt-0">
        <v-card elevation="5">
          <div v-show="oficina==='Madrid'">
            <div class="text-h5 pa-3">Madrid</div>
            <Calendar
                style="height: 500px"
                :data-source="dataSourceMadrid"
                :language="language"
                :min-date="minDate"
                :max-date="maxDate"
                :enable-range-selection="true"
                render-style="background"
                :round-range-limits="true"
                :enable-context-menu="true"
                @click-day="diaSeleccionado"
            >
            </Calendar>
          </div>
          <div v-show="oficina==='Cuenca'">
            <div class="text-h5 pa-3">Cuenca</div>
            <Calendar
                style="height: 500px"
                :data-source="dataSourceCuenca"
                :language="language"
                :min-date="minDate"
                :max-date="maxDate"
                @click-day="diaSeleccionado"
            >
            </Calendar>
          </div>
        </v-card>
        </div>
        <v-row>
          <v-col align="left">
            <v-btn class="ma-5">
              Cancelar
            </v-btn>
          </v-col>
          <v-col align="right">
            <v-btn
                class="ma-5 mr-0"
                color="error"
                @click="insertar"
            >
              Eliminar
            </v-btn>
            <v-btn class="ma-5" color="primary">
              Guardar
            </v-btn>
          </v-col>
        </v-row>
      </v-card>
    </div>
  </div>
</template>

<script>
import { calendarioService } from '@/services/mantenimiento/calendario.service'
import validations from '@/mixins/validations'
import Calendar from 'v-year-calendar';
import '@/views/mantenimiento/calendario/Language'

var currentYear = new Date().getFullYear();

console.log(Calendar);
console.log(currentYear);

export default {
  components: {
    Calendar
  },
  data () {
    return {
      currentDay: new Date().getDay(),
      minDate: new Date(currentYear-1,0,1),
      maxDate:  new Date(currentYear+1,11,31),
      eventStartDate: null,
      eventEndDate: null,
      language: "es",
      numeroHoras: null,
      day: {
        color: "#9E9E9E",
        nombre: "null",
        startDate: null,
        endDate: null,
        numeroHoras: null
      },
      defaultDay: {
        color: "#9E9E9E",
        nombre: "null",
        startDate: null,
        endDate: null,
        numeroHoras: null
      },
      dataSourceMadrid: [
        {
          color: "#3498DB",
          // nombre: "evento 1",
          startDate: new Date(currentYear, 4, 28),
          endDate: new Date(2020, 4, 31)
        },
        {
          id: "1",
          color: "#2ECC71",
          nombre: "evento 2",
          startDate: new Date(2020, 1, 28),
          endDate: new Date(2020, 1, 29)
        },
      ],
      dataSourceCuenca: [],
      events: [],
      defaultEvents: [],
      oficina: '',
      oficinas: [
          'Madrid',
          'Cuenca'
      ],
      dia: [],
      nombre: [
          'Jornada Normal',
          'Jornada Intensiva',
          'Jornada Reducida',
          'Días Future',
          'Días Festivos',
          'Caducidad'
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
    diaSeleccionado: function (date) {
      console.log(this.day)
      this.day.startDate = date.date
      this.day.endDate = date.date
      this.events.push(this.day)
      console.log(this.events)
      this.day = this.defaultDay
      console.log(this.day)
      for (let i=0 ; i<this.events.length ; i++){
        console.log(i)
        // this.dataSourceMadrid.push(i)
      }
    },


    insertar(date) {
      if (this.oficina === 'Madrid') {
        console.log(e.date)
        if (this.events.length > 2) {
          //error
          this.events = this.defaultEvents
        }
      else {

        }
        if (e.startDate == e.endDate) {

        }
      } else {
        console.log("insertar en Cuenca")
        // this.dataSourceCuenca.push(day)
      }
    },
    change () {
      console.log(this.oficinas)
      console.log(this.oficina)
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
  },
  mounted() {
    console.log(this.dataSourceMadrid)
    console.log(this.events)
    console.log(this.day)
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