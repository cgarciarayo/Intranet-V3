<template>
  <v-card flat>
    <v-card-text>
      <v-container>
        <v-divider class="my-3"></v-divider>
        <h3>{{ $t('tCostEffectivenessState') }}</h3>
        <v-row>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="valorOferta"
                class="mr-4"
                :label="$t('lOfferValue')"
                :rules="[rules.required]"
                type="number"
                append-icon="mdi-currency-eur"
            ></v-text-field>
          </v-col>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="rentMinObjetivo"
                class="mr-4"
                :label="$t('lCostEffectivenessMinimumTarget')"
                :rules="[rules.required]"
                type="number"
                append-icon="mdi-percent-outline"
            ></v-text-field>
          </v-col>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="rentActualFinal"
                class="mr-4"
                :label="$t('lCostEffectivenessInitial')"
                :rules="[rules.required]"
                type="number"
                append-icon="mdi-percent-outline"
            ></v-text-field>
          </v-col>
        </v-row>

        <v-col cols="12" md="6" align="center">
          <v-card
              class="mx-auto"
              max-width="344"
          >
            <v-card-text>
              <div>{{ $t('lCostEffectivenessActual') }}</div>
              <p class="display-1 text--primary">
                {{element.lenght}} %
              </p>
            </v-card-text>
          </v-card>
        </v-col>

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

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='% Grado de avance'">{{gradoAvanceTotal}}</div>

                    <v-text-field
                        v-else-if="item.name ==='% Grado de avance'"
                        type="number"
                        v-model="gradoAvance[key]"
                        class="centered-input"
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name==='Otros Costes'" >{{otrosCostesTotal}}</div>

                    <v-text-field
                        v-else-if="item.name === 'Otros Costes'"
                        type="number"
                        v-model="otrosCostes[key]"
                        class="centered-input"
                    ></v-text-field>


                    <div class="center" v-else-if="item.name ==='Distribución Ingresos'">{{distribucionIngresos[key]}}</div>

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
        <v-btn
            class="ma-4"
            color="primary"
        >
          {{ $t('bSave') }}
        </v-btn>
      </v-col>
    </v-card-actions>
  </v-card>
</template>

<script>
import validations from "@/mixins/validations";
import { menuService } from '@/services/menu.service'

const currentYear= new Date().getFullYear();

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
        rules: validations,
        valorOferta: '',
        gradoAvance: [],
        otrosCostes: [],
        rentMinObjetivo: '',
        rentInicial: '',
        rentActualFinal: '',
        userLogged: [],
        element: [],
        headers: [{value: 'name', sortable: false, align: 'Left', width: '30%'}],
        items:[],

        primeraFilaEjecucion: {sortable: false},
        meses:[
          {index: 0, text: currentYear +  ' enero', sortable: false},
          {index: 1, text: currentYear + ' febrero', sortable: false},
          {index: 2, text: currentYear + ' marzo', sortable: false},
          {index: 3, text: currentYear + ' abril', sortable: false},
          {index: 4, text: currentYear + ' mayo', sortable: false},
          {index: 5, text: currentYear + ' junio', sortable: false},
          {index: 6, text: currentYear + ' julio', sortable: false},
          {index: 7, text: currentYear + ' agosto', sortable: false},
          {index: 8, text: currentYear + ' septiembre', sortable: false},
          {index: 9, text: currentYear + ' octubre', sortable: false},
          {index: 10, text: currentYear + ' noviembre', sortable: false},
          {index: 11, text: currentYear + ' diciembre', sortable: false},
        ],

        mesInicio: new Date(2021, 0, 1),//.getMonth(),
        mesFin: new Date(2021, 4, 31),//.getMonth(),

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
      retrieveEstadosRentabilidad() {
        // this.valorOferta = this.proyecto.estadosRentabilidad.valorOferta
        // this.rentMinObjetivo = this.proyecto.estadosRentabilidad.rentabilidadMinimaObjetivo
        // this.rentInicial = this.proyecto.estadosRentabilidad.rentabilidadInicial
        // this.rentActualFinal = this.proyecto.estadosRentabilidad.rentabilidadActualFinal

        console.log(this.$props.proyecto)
      },
      retrieveEjecucionesRentabilidad(){
        let meses = 0
        meses = (this.mesFin.getFullYear() - this.mesInicio.getFullYear()) * 12;
        meses -= this.mesInicio.getMonth();
        meses += this.mesFin.getMonth();

        let i = 0
        for (i; i <= meses; i++) {
          this.headers.push(this.meses[i % 12])
        }

        this.headers.push({text:"Total Proyecto", value:'totalProyecto', sortable: false, align: 'Left', width: '15%'})
      },

    },
    computed: {

      distribucionIngresos: function () {
        let distribucionIngresos = [];
        let distribucionIngresosAux;
        let sum = 0;

        this.headers.forEach((header, index) =>{
          distribucionIngresosAux = this.valorOferta*this.gradoAvance[index]/100;

          if (isFinite(distribucionIngresosAux)){
            distribucionIngresos[index] = distribucionIngresosAux
            sum += parseFloat(distribucionIngresos[index])
          }

          else {
            distribucionIngresos[index] = null
          }
        });

        if (sum !== 0){
          distribucionIngresos[distribucionIngresos.length - 1] = sum.toFixed(2);
        }
        else{
          distribucionIngresos[distribucionIngresos.length - 1] = null;
        }

        return distribucionIngresos
        },

      gradoAvanceTotal: function () {
        var gradoAvance = this.gradoAvance;
        let sum = 0;
        for (let i of gradoAvance.keys()) {
          if (isFinite(gradoAvance[i])){
            sum += parseInt(gradoAvance[i]);
          }
        }

        if (sum !== 0 && isFinite(sum)){
          return sum
        }
        else{
          return null
        }

      },

      otrosCostesTotal: function () {
        var otrosCostes = this.otrosCostes;
        let sum = 0;
        for (let i of otrosCostes.keys()) {
          if (isFinite(otrosCostes[i])){
            sum += parseFloat(otrosCostes[i]);
          }
        }

        if (sum !== 0 && isFinite(sum)){
          return sum
        }
        else{
          return null
        }

      },

    },

    mounted () {
      // this.retrieveEstadosRentabilidad()
      this.retrieveEjecucionesRentabilidad()

    },
    created () {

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

