<template>
  <v-card flat>
    <v-card-text>
      <v-container>
        <v-divider class="my-3"></v-divider>
        <h3>{{ $t('tCostEffectivenessState') }}</h3>
        <v-row>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="estadosOfertaProyecto.valorOferta"
                class="mr-4"
                :label="$t('lOfferValue')"
                :rules="[rules.required]"
                type="number"
                append-icon="mdi-currency-eur"
            ></v-text-field>
          </v-col>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="estadosOfertaProyecto.rentabilidadMinimaObjetivo"
                class="mr-4"
                :label="$t('lCostEffectivenessMinimumTarget')"
                :rules="[rules.required]"
                type="number"
                append-icon="mdi-percent-outline"
            ></v-text-field>
          </v-col>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="estadosOfertaProyecto.rentabilidadInicial"
                class="mr-4"
                :label="$t('lCostEffectivenessInitial')"
                :rules="[rules.required]"
                type="number"
                append-icon="mdi-percent-outline"
            ></v-text-field>
          </v-col>
        </v-row>

          <v-card
              class="mx-auto"
              max-width="344"
              align="center"
          >
            <v-card-text>
              <div>{{ $t('lCostEffectivenessActual') }}</div>
              <p class="display-1 text--primary">
                {{estadosOfertaProyecto.rentabilidadActualFinal}}%
              </p>
            </v-card-text>
          </v-card>

        <v-spacer></v-spacer>
        <v-divider class="my-3"></v-divider>
        <v-row>
          <h3>{{ $t('tEjecutionData') }}</h3>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-row>
        <v-row justify="center">
          <v-data-table
              class="elevation-1 mt-5 "
              :headers="headers"
              :items="filasEjecucion"
              disable-pagination
              hide-default-footer
          >
            <template v-slot:body="{ items, headers }">
              <tbody>
                <tr v-for="(item,idx) in items" :key="idx">
                  <td v-for="(header,key) in headers" :key="key" >
                    <div v-if="header.value === 'name'">{{ item[header.value] }}</div>

                    <div class="center"
                         v-else-if="header.value === 'totalProyecto' && item.name==='% Grado de avance'
                         && calculoTotal(rentabilidadProyecto.gradoAvance) > 100"
                         style="color:red;">
                      {{calculoTotal(rentabilidadProyecto.gradoAvance) + '%'}}
                    </div>

                    <div class="center"
                         v-else-if="header.value === 'totalProyecto' && item.name==='% Grado de avance'
                         && calculoTotal(rentabilidadProyecto.gradoAvance) !== null">
                      {{calculoTotal(rentabilidadProyecto.gradoAvance) + '%'}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ==='% Grado de avance' && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.gradoAvance[fechas[key-1]]"
                        class="centered-input"
                        suffix="%"
                        oninput="if (this.value > 100) this.value = 100; if (this.value < 0) this.value = 0;"
                        :disabled=isDatePast2Months(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="item.name==='Distribución Ingresos'">{{ distribucionIngresos[key] }} </div>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Horas Otros'" >{{calculoTotal(rentabilidadProyecto.horasOtros)}}</div>

                    <v-text-field
                        v-else-if="item.name ==='Horas Otros' && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasOtros[fechas[key-1]]"
                        class="centered-input"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Horas Project Leader'" >{{calculoTotal(rentabilidadProyecto.horasPl)}}</div>

                    <v-text-field
                        v-else-if="item.name ==='Horas Project Leader' && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasPl[fechas[key-1]]"
                        class="centered-input"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Horas Designer'" >{{calculoTotal(rentabilidadProyecto.horasDesigner)}}</div>

                    <v-text-field
                        v-else-if="item.name ==='Horas Designer' && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasDesigner[fechas[key-1]]"
                        class="centered-input"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Horas Becario'" >{{calculoTotal(rentabilidadProyecto.horasBecario)}}</div>

                    <v-text-field
                        v-else-if="item.name ==='Horas Becario' && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasBecario[fechas[key-1]]"
                        class="centered-input"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Horas Analista de Inteligencia'" >{{calculoTotal(rentabilidadProyecto.horasAnalistaInteligencia)}}</div>

                    <v-text-field
                        v-else-if="item.name ==='Horas Analista de Inteligencia' && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasAnalistaInteligencia[fechas[key-1]]"
                        class="centered-input"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Horas Analista Junior de Inteligencia'" >{{calculoTotal(rentabilidadProyecto.horasAnalistaJuniorInteligencia)}}</div>

                    <v-text-field
                        v-else-if="item.name ==='Horas Analista Junior de Inteligencia' && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasAnalistaJuniorInteligencia[fechas[key-1]]"
                        class="centered-input"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Horas Analista de Datos'" >{{calculoTotal(rentabilidadProyecto.horasAnalistaDatos)}}</div>

                    <v-text-field
                        v-else-if="item.name ==='Horas Analista de Datos' && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasAnalistaDatos[fechas[key-1]]"
                        class="centered-input"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Horas Analista Junior de Datos'" >{{calculoTotal(rentabilidadProyecto.horasAnalistaDatosJunior)}}</div>

                    <v-text-field
                        v-else-if="item.name ==='Horas Analista Junior de Datos' && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasAnalistaDatosJunior[fechas[key-1]]"
                        class="centered-input"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Otros Costes'" >{{calculoTotal(rentabilidadProyecto.otrosCostes)}}</div>

                    <v-text-field
                        v-else-if="item.name === 'Otros Costes'"
                        type="number"
                        v-model="rentabilidadProyecto.otrosCostes[fechas[key-1]]"
                        class="centered-input"
                    ></v-text-field>

                    <div class="center" v-else-if="item.name === 'Coste Total'" >{{costeTotal}}</div>

                    <div v-else>{{ item[header.value] }}</div>
                  </td>
                </tr>
              </tbody>
            </template>
          </v-data-table>
        </v-row>
      </v-container>
    </v-card-text>

    <v-card-actions>
      <v-col class="text-right">
        <v-btn
            color="secondary"
        >
          {{ $t('bCancel') }}
        </v-btn>
        <v-btn color="primary" @click="saveEstadosOferta(); saveEjecuciones();">{{ $t('bSave') }}</v-btn>

      </v-col>
    </v-card-actions>
  </v-card>
</template>

<script>
import validations from "@/mixins/validations";
import { menuService } from '@/services/menu.service'
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";
import {puestosService} from "@/services/mantenimiento/puestos.service";

const currentYear = new Date().getFullYear();

  export default {
    name: 'rentabilidad',
    props: {
      tabItemRentabilidad: {
        type: Boolean,
        default: false
      },
      proyecto: {
        type: Object,
      }
    },
    data() {

      return {
        rules: {
          validations: validations,
        },
        rentabilidadProyecto: {
          horasOtros: null,
          horasPl: null,
          horasDesigner: null,
          horasBecario: null,
          horasAnalistaInteligencia: null,
          horasAnalistaJuniorInteligencia: null,
          horasAnalistaDatos: null,
          horasAnalistaDatosJunior: null,
          otrosCostes: null,
          gradoAvance: null
        },
        estadosOfertaProyecto: {
          rentabilidadActualFinal: null,
          rentabilidadMinimaObjetivo: null,
          rentabilidadInicial: null,
          valorOferta: null
        },
        horasTotal: [],
        userLogged: [],
        element: [],
        headers: [{value: 'name', sortable: false, align: 'center'}],
        items:[],
        fechas:[],
        puestos: [],

        primeraFilaEjecucion: {sortable: false},

        mesInicio: new Date(this.$attrs.estadoProyecto.proyecto.fechaInicio),
        mesFin: new Date(this.$attrs.estadoProyecto.proyecto.fechaFin),

        filasEjecucion: [
            {name: '% Grado de avance',},
            {name: 'Distribución Ingresos',},
            {name: 'Horas Total',},
            {name: 'Horas Otros',},
            {name: 'Horas Project Leader',},
            {name: 'Horas Designer',},
            {name: 'Horas Developer',},
            {name: 'Horas Becario',},
            {name: 'Horas Analista de Inteligencia',},
            {name: 'Horas Analista Junior de Inteligencia',},
            {name: 'Horas Analista de Datos',},
            {name: 'Horas Analista Junior de Datos',},
            {name: 'Otros Costes',},
            {name: 'Coste Total',},
            {name: 'Margen Bruto',},
            {name: '% Rentabilidad',}
        ],
      }
    },
    methods: {
      getUser(){
        menuService.userLogeado()
        .then((response) => {
          console.log(response.data)
          this.userLogged = response.data
        })
        .catch((error) => {
         gestionarErrores(error, 'error', this.$t('lErrorAlert'),
             this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      },


      retrieveEjecucionesRentabilidad(){
        let meses = 0
        meses = (this.mesFin.getFullYear() - this.mesInicio.getFullYear()) * 12;
        meses -= this.mesInicio.getMonth();
        meses += this.mesFin.getMonth();

        const nombreMeses = ["Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
          "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"];

        let monthAux = this.mesInicio.getMonth();
        let year = this.mesInicio.getFullYear();
        let j = 0;
        for (let i = 0; i <= meses; i++) {
          if (nombreMeses[monthAux+j] === undefined){
            j = 0;
            year += 1;
            monthAux = 0;
          }
          let month = nombreMeses[monthAux+j];
          let mesAux = monthAux + j + 1
          let mes
          if(mesAux<10){
            mes = "" + 0 + mesAux
          }
          else{
            mes = mesAux
          }
          this.headers.push({text:year + " " + month, value:month+year, sortable: false, align: 'Left', width: '40px'})
          //Array con todos los meses en los que ha estado activo el proyecto para acceder a las keys
          this.fechas.push(year + "-" + mes)
          j += 1;
           }

        this.headers.push({text:"Total Proyecto", value:'totalProyecto', sortable: false, align: 'Left', width: '10px'})

      },

      getEjecucionesByIdProyecto() {

        consultasRentabilidadService.getEjecucionesByIdProyecto(this.$attrs.estadoProyecto.proyecto.idProyecto).then((response) => {
          this.rentabilidadProyecto = response.data
        })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })

      },

      getEstadosOfertaByIdProyecto() {

        consultasRentabilidadService.getEstadosOfertaByIdProyecto(this.$attrs.estadoProyecto.proyecto.idProyecto).then((response) => {
          this.estadosOfertaProyecto = response.data
        })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })

      },

      saveEstadosOferta() {

        consultasRentabilidadService.saveEstadosOferta(this.estadosOfertaProyecto).then(() => {
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'))

        }).catch((error) => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      },

      saveEjecuciones() {

        consultasRentabilidadService.saveEjecuciones(this.rentabilidadProyecto).then(() => {
          gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'))

        }).catch((error) => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      },

      getPositions () {

        puestosService.retrievePositions(true)
            .then((response) => {
              this.puestos = response.data
            })

            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      },

    },

    computed: {

      distribucionIngresos: function () {
        let distribucionIngresos = [];
        let distribucionIngresosAux;
        let gradoAvance = this.rentabilidadProyecto.gradoAvance;
        let valorOferta = this.estadosOfertaProyecto.valorOferta;
        let sum = 0;

        this.headers.forEach((header, index) =>{
          distribucionIngresosAux = valorOferta * gradoAvance[this.fechas[index-1]]/100;

          if (isFinite(distribucionIngresosAux)){
            distribucionIngresos[index] = distribucionIngresosAux
            sum += parseFloat(distribucionIngresos[index])
          }

          else {
            distribucionIngresos[index] = null
          }
        });

        if (sum !== 0){
          distribucionIngresos[distribucionIngresos.length - 1] = sum.toFixed(2).toString().replace(".", ",");
        }
        else{
          distribucionIngresos[distribucionIngresos.length - 1] = null;
        }

        return distribucionIngresos
        },


      calculoTotal: function () {
        return function (array) {
          let sum = 0;
          this.headers.forEach((header, index) =>{
            if (isFinite(array[this.fechas[index]])){
              sum += parseFloat(array[this.fechas[index]]);
            }
          });

          if (sum !== 0 && isFinite(sum)){
            return sum.toString().replace(".", ",")
          }
          else{
            return null
          }
        };

      },



      isDatePast: function() {
        let today = new Date();
        let currentDate;
        if (today.getMonth()>8){
          currentDate = today.getFullYear()+'-'+(today.getMonth()+1);
        }
        else{
          currentDate = today.getFullYear()+'-0'+(today.getMonth()+1);
        }
        return function (date) {
          return date < currentDate;
        };

      },

      isDatePast2Months: function() {
        let today = new Date();
        let currentDate;
        if (today.getMonth()>8){
          currentDate = today.getFullYear()+'-'+(today.getMonth());
        }
        else{
          currentDate = today.getFullYear()+'-0'+(today.getMonth());
        }
        return function (date) {
          return date < currentDate;
        };

      },


    },

    mounted () {
      // this.retrieveEstadosRentabilidad()


    },
    created () {
      this.getEjecucionesByIdProyecto()
      this.retrieveEjecucionesRentabilidad()
      this.getEstadosOfertaByIdProyecto()
      this.getPositions()
    }
  }
</script>

<style scoped>
.centered-input >>> input {
  text-align: center
}

.center {
  text-align: center
}

</style>

