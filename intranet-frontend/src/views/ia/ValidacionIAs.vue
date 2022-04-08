<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    <div class="mt-5 ml-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>
    <v-form ref="form" lazy-validation>
      <v-card class="ma-5 mb-5 pb-3 card-formValidacionIA" tile elevation="4">
        <v-card-title>
          <v-row>
            <!-- Fecha inicio -->
            <v-col
                cols="6"
                md="3">
              <v-menu
                  v-model="modalInit"
                  :close-on-content-click="false"
                  :nudge-right="40"
                  transition="scale-transition"
                  offset-y
                  min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      v-model="fechaInicio"
                      :label="$t('tFechaImputacion')"
                      append-icon="mdi-calendar"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-model="fechaInicio"
                    @input="dateSelection(fechaInicio)"
                    :max="fechaFin"
                    locale="es-ES"
                ></v-date-picker>
              </v-menu>
            </v-col>
            <v-col>

              <span>El periodo de imputación es: </span>
              <label>
                {{ (this.fechas[0]).split('-')[2] + " " +
                this.monthNames[parseInt((this.fechas[0]).split('-')[1],10)-1] + " - " +
                (this.fechas[6]).split('-')[2] + " " +
                this.monthNames[parseInt((this.fechas[6]).split('-')[1],10)-1]}}
              </label>
            </v-col>
          </v-row>
        </v-card-title>
        <v-row>
          <div class="mb-5 mt-4 ml-4">
            <h2>{{"Proyectos Validador"}}</h2>
          </div>
        </v-row>
        <v-card
            class="ma-5 pb-2 card-formValidacionIA" tile elevation="4"
            v-for="(item,i) in iasItems" :key="i">
<!--          <p>{{createStringProject(item,i)}}</p>-->
          <h3>{{ createStringProject(item,i) }}</h3>
<!--          <p>{{loadEmployeesForProject(item.idProyecto)}}</p>-->
          <v-card
            v-for="(obj,e) in item" :key="e">
            <h4>{{createStringEmployee(obj,e)}}</h4>

            <v-data-table
                class="pa-4 mb-7"
                v-if="mostrarIAs"
                :headers="imputacionHeaders"
                :items="loadData(obj)"
                hide-default-footer
                :loading-text="$t('lLoading')"
                :no-data-text="$t('tNoDataFound')"
                :loading="showLoading">
            </v-data-table>
            <v-row>
              <v-spacer></v-spacer>
              <v-btn
                  class="ma-5"
                  color="secondary"
                  @click="validateIA(obj, false)"
              >
                {{ $t('bReject') }}
              </v-btn>
              <v-btn
                  class="ma-5"
                  color="primary"
                  @click="validateIA(obj, true)"
              >
                {{ $t('bValidate') }}
              </v-btn>
            </v-row>

          </v-card>
<!--          <v-spacer></v-spacer>-->
<!--          <v-spacer></v-spacer>-->

        </v-card>

      </v-card>
    </v-form>
  </div>
</template>
<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import {imputacionesActividadService} from "../../services/ia/imputacionesActividad.service";
import validations from "@/mixins/validations";
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
  mostrarSolicitudConfirmarOperacionDeny
} from "@/mixins/gestionAvisos";


export default{
  name: "ValidacionIAs",
  components: {
    // empleadoSelector
  },
  data() {
    return {
      // Variables spinner
      dialogLoadSpinner: false,
      message: null,
      progressColor: 'blue',

      iasItems: [],
      imputacionProyecto: [],
      employeesForProject: [],
      nombreProyectoCompleto: null,
      rows:[{
        nombreActividad: null,
        horasLunes: 0,
        horasMartes: 0,
        horasMiercoles: 0,
        horasJueves: 0,
        horasViernes: 0,
        horasSabado: 0,
        horasDomingo: 0,
        total: 0
      }],


      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',
      fechas: [],

      // Months of the year
      monthNames: ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto",
      "septiembre", "octubre", "noviembre", "diciembre"],

      // Text for the selected date
      rangeText: '',

      showLoading:false,

      // Modals of time
      modalInit: false,
      modalFin: false,
      mostrarIAs: false,

      // Rules of validation
      rules: {
        val: validations
      },
      proyectoHeaders:[
        {
          text: this.$t('lCode'),
          value: 'item.idCiaEmpleado',
          align: 'center',
          sortable: true,
          filterable: true,
          width: '5%'
        },
        {
          text: this.$t('lName'),
          value: 'item.nombre',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '15%'
        },
        {
          text: this.$t('lSurname'),
          value: 'item.primerApellido',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '15%'
        },
        {
          text: this.$t('lActivity'),
          value: 'item.nombre',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '15%'
        },
      ],
      imputacionHeaders: [
        { text: 'Actividad', value: 'nombreActividad', align: 'left', sortable: false, width: '20%' },
        { text: 'L - ' , value: 'horasLunes', sortable: false, width: '%', align: 'center' },
        { text: 'M - ' , value: 'horasMartes', sortable: false, width: '%', align: 'center' },
        { text: 'X - ' , value: 'horasMiercoles', sortable: false, width: '%', align: 'center' },
        { text: 'J - ' , value: 'horasJueves', sortable: false, width: '%', align: 'center' },
        { text: 'V - ' , value: 'horasViernes', sortable: false, width: '%', align: 'center' },
        { text: 'S - ' , value: 'horasSabado', sortable: false, width: '%', align: 'center' },
        { text: 'D - ' , value: 'horasDomingo', sortable: false, width: '%', align: 'center' },
        { text: 'Total', value: 'total', sortable: false, width: '2%', align: 'center' },
        { text: '', value: 'actions', sortable: false, width: '6%', align: 'center' }
      ],
    }
  },
  methods: {
    dateSelection(date){
      this.modalInit = false
      let fecha = new Date(date)
      let fechas = []
      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) )).toISOString().substring(0,10)
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 1)).toISOString().substring(0,10)
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 2)).toISOString().substring(0,10)
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 3)).toISOString().substring(0,10)
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 4)).toISOString().substring(0,10)
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 5)).toISOString().substring(0,10)
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 6)).toISOString().substring(0,10)
      this.fechas = fechas
      this.getIAs()
    },
    sendInfo(){
      console.log("envio datos")
    },
    getIAs(){
      this.showLoading=true
      imputacionesActividadService.getIAsByWeekForValidation(this.fechas[0], this.fechas[6]).then((response) => {
        this.iasItems=response.data
        this.mostrarIAs = true
        this.showLoading=false
        if(Object.values(this.iasItems).length === 0){
          gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoIAs'))
        }
      }).catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
      this.loadDaysOnTable()
    },

    loadData(object){
      let data = []
      let idList = []
      var myData = Object.keys(object).map(key => {
        return object[key];
      })
      console.log(myData)
      for (let i = 0 ; i<myData.length ; i++) {
        if (!idList.includes(myData[i].imputacionProyecto.idTipoActividad)) {
          idList.push(myData[i].imputacionProyecto.idTipoActividad)
        }
      }
      data = this.loadIAs(myData, idList)
      return data
    },
    loadIAs(data, list){

      let newArray = []
      newArray.length=list.length

      for (let i = 0 ; i<list.length ; i++) {
        let horasL = 0
        let horasM = 0
        let horasX = 0
        let horasJ = 0
        let horasV = 0
        let horasS = 0
        let horasD = 0
        let nombreActividad = null;
        let total = 0
        for (let j = 0 ; j<data.length ; j++) {
          if (list[i] === data[j].imputacionProyecto.idTipoActividad) {
            total=0
            nombreActividad = data[j].imputacionProyecto.tipoActividad.nombre
            switch (data[j].fechaImputacion.substring(0,10)) {
              case this.fechas[0]:
                horasL = data[j].horasImputadas
                break
              case this.fechas[1]:
                horasM = data[j].horasImputadas
                break
              case this.fechas[2]:
                horasX = data[j].horasImputadas
                break
              case this.fechas[3]:
                horasJ = data[j].horasImputadas
                break
              case this.fechas[4]:
                horasV = data[j].horasImputadas
                break
              case this.fechas[5]:
                horasS = data[j].horasImputadas
                break
              case this.fechas[6]:
                horasD = data[j].horasImputadas
                break
            }
          }
        }
        total = horasL + horasM + horasX + horasJ + horasV + horasS + horasD
        // if(!(total===0)){
          newArray.push({
            nombreActividad: nombreActividad,
            horasLunes: horasL,
            horasMartes: horasM,
            horasMiercoles: horasX,
            horasJueves: horasJ,
            horasViernes: horasV,
            horasSabado: horasS,
            horasDomingo: horasD,
            total: total
          })
        // }
      }

      // console.log(newArray)
      return newArray
    },
    loadDaysOnTable(){
      this.imputacionHeaders[1].text = "L - " + this.fechas[0].split('-')[2]
      this.imputacionHeaders[2].text = "M - " + this.fechas[1].split('-')[2]
      this.imputacionHeaders[3].text = "X - " + this.fechas[2].split('-')[2]
      this.imputacionHeaders[4].text = "J - " + this.fechas[3].split('-')[2]
      this.imputacionHeaders[5].text = "V - " + this.fechas[4].split('-')[2]
      this.imputacionHeaders[6].text = "S - " + this.fechas[5].split('-')[2]
      this.imputacionHeaders[7].text = "D - " + this.fechas[6].split('-')[2]

    },
    validateIA(ia, estado){
      imputacionesActividadService.validateIA(ia, estado).then(() => {
        console.log("Imputación validada")
        this.getIAs()
      }).catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },
    createStringProject(object, id){
      let data = Object.values(object)
      let imputacion= Object(data[0])
      let nombreProyectoCompleto=id + " - " + Object(imputacion[0]).imputacionProyecto.proyecto.nombre
      return nombreProyectoCompleto
    },
    createStringEmployee(object, id){
      let data = Object.values(object)
      let imputacion = Object(data[0])
      let imputacionProyecto = Object(imputacion).imputacionProyecto
      let imputacionPeriodo = Object(imputacionProyecto).periodoImputacion
      let empleado = Object(imputacionPeriodo).empleado
      let nombreEmpleadoCompleto =
          id + " - " + empleado.nombre + " " + empleado.primerApellido
      return nombreEmpleadoCompleto
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title;
    }
  },
  mounted() {
    let fecha = new Date()
    let fechas = []
    fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) )).toISOString().substring(0,10)
    fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 1)).toISOString().substring(0,10)
    fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 2)).toISOString().substring(0,10)
    fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 3)).toISOString().substring(0,10)
    fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 4)).toISOString().substring(0,10)
    fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 5)).toISOString().substring(0,10)
    fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() == 0 ? -6:1) + 6)).toISOString().substring(0,10)
    this.fechas = fechas
  }
}
</script>

<style>
.card-formValidacionIA{
  padding-right: 20px;
  padding-left: 20px;
}
</style>