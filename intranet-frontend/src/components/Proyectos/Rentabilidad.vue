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
                append-icon="mdi-currency-eur"
            ></v-text-field>
          </v-col>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="rentMinObjetivo"
                class="mr-4"
                :label="$t('lCostEffectivenessMinimumTarget')"
                :rules="[rules.required]"
                append-icon="mdi-percent-outline"
            ></v-text-field>
          </v-col>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="rentActualFinal"
                class="mr-4"
                :label="$t('lCostEffectivenessInitial')"
                :rules="[rules.required]"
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
        <v-row>
          <v-simple-table
              class="elevation-1 mt-5"
          >
            <template>
              <thead>
                <tr>
                  <th></th>
                  <th class="text-center" v-for="mes in headers" :key="mes.index">{{mes.text}}</th>
                </tr>
              </thead>
              <tbody>
                <tr>

                </tr>
              </tbody>
            </template>
          </v-simple-table>
        </v-row>
      </v-container>
    </v-card-text>

    <v-card-actions>
      <v-btn color="secondary">
        {{ $t('bCancel')}}
      </v-btn>
      <v-spacer></v-spacer>
      <v-spacer></v-spacer>
      <v-btn color="primary" >
        {{ $t('bSave') }}
      </v-btn>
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
        rentMinObjetivo: '',
        rentInicial: '',
        rentActualFinal: '',
        userLogged: [],
        element: [],
        headers: [],
        // currentYear: new Date().getFullYear(),
        meses:[
          {index: 0, text: currentYear + ' enero'},
          {index: 1, text: currentYear + ' febrero'},
          {index: 2, text: currentYear + ' marzo'},
          {index: 3, text: currentYear + ' abril'},
          {index: 4, text: currentYear + ' mayo'},
          {index: 5, text: currentYear + ' junio'},
          {index: 6, text: currentYear + ' julio'},
          {index: 7, text: currentYear + ' agosto'},
          {index: 8, text: currentYear + ' septiembre'},
          {index: 9, text: currentYear + ' octubre'},
          {index: 10, text: currentYear + ' noviembre'},
          {index: 11, text: currentYear + ' diciembre'},
        ],
        items:[],

        mesInicio: new Date(2021, 0, 1).getMonth(),
        mesFin: new Date(2021, 4, 31).getMonth(),
        numeroColumnasEjecucion: 0,

        filaslEjecucion: [
            {
            id: 1,
            idPosicion:0,
            name: '% Grado de avance',
            values: [],
            columna: vm.dias,
            ocultar:true,
            habilitarAdmin:vm.d,
            mesSiguiente: vm.dE,
            mostrarAnalistas: true
          },
          {
            id: 2,
            idPosicion:1,
            name: 'Distribución Ingresos',
            values: [],
            columna: vm.dias,
            des:true,
            ocultar:true,
            modificarAdmin:false,
            mostrarAnalistas: true
          },
          {
            id: 3,
            idPosicion:2,
            name: 'Horas Total',
            values: [],
            columna: vm.dias,
            des:true,
            modificarAdmin:false,
            mostrarAnalistas: true
          },
          {
            id: 4,
            idPosicion:3,
            name: 'Horas Otros',
            values: [],
            columna: vm.dias,
            habilitarAdmin:vm.dPrueba,
            mesSiguiente: vm.dPrueba,
            mostrarAnalistas: true
          },
          {
            id: 5,
            idPosicion:4,
            name: 'Horas Project Leader',
            values: [],
            columna: vm.dias,
            habilitarAdmin:vm.dPrueba,
            mesSiguiente: vm.dPrueba,
            mostrarAnalistas: true
          },
          {
            id: 6,
            idPosicion:5,
            name: 'Horas Designer',
            values: [],
            columna: vm.dias,
            habilitarAdmin:vm.dPrueba,
            mesSiguiente: vm.dPrueba,
            mostrarAnalistas: true
          },
          {
            id: 7,
            idPosicion:6,
            name: 'Horas Developer',
            values: [],
            columna: vm.dias,
            habilitarAdmin:vm.dPrueba,
            mesSiguiente: vm.dPrueba,
            mostrarAnalistas: true
          },
          {
            id: 13,
            idPosicion:7,
            name: 'Horas Becario',
            values: [],
            columna: vm.dias,
            habilitarAdmin:vm.dPrueba,
            mesSiguiente: vm.dPrueba,
            mostrarAnalistas: true
          },
          {
            id: 14,
            idPosicion:8,
            name: 'Horas Analista de Inteligencia',
            values: [],
            columna: vm.dias,
            habilitarAdmin:vm.dPrueba,
            mesSiguiente: vm.dPrueba,
            modificarAdmin:true,
            mostrarAnalistas: vm.projectWithAnalysts.projectWithAnalysts
          },{
            id: 15,
            idPosicion:9,
            name: 'Horas Analista Junior de Inteligencia',
            values: [],
            columna: vm.dias,
            habilitarAdmin:vm.dPrueba,
            mesSiguiente: vm.dPrueba,
            modificarAdmin:true,
            mostrarAnalistas: vm.projectWithAnalysts.projectWithAnalysts
          },
          {
            id: 16,
            idPosicion:10,
            name: 'Horas Analista de Datos',
            values: [],
            columna: vm.dias,
            habilitarAdmin:vm.dPrueba,
            mesSiguiente: vm.dPrueba,
            modificarAdmin:true,
            mostrarAnalistas: vm.projectWithAnalysts.projectWithAnalysts
          },
          {
            id: 17,
            idPosicion:11,
            name: 'Horas Analista Junior de Datos',
            values: [],
            columna: vm.dias,
            habilitarAdmin:vm.dPrueba,
            mesSiguiente: vm.dPrueba,
            modificarAdmin:true,
            mostrarAnalistas: vm.projectWithAnalysts.projectWithAnalysts
          },
          {
            id: 8,
            idPosicion:12,
            name: 'Otros Costes',
            values: [],
            columna: vm.dias,
            ocultar:true,
            habilitarAdmin:vm.d,
            mesSiguiente: vm.dE,
            mostrarAnalistas: true
          },
          {
            id: 9,
            idPosicion:13,
            name: 'Coste Total',
            values: [],
            columna: vm.dias,
            des:true,
            ocultar:true,
            modificarAdmin:false,
            mostrarAnalistas: true
          },
          {
            id: 10,
            idPosicion:14,
            name: 'Margen Bruto',
            values: [],
            columna: vm.dias,
            des:true,
            ocultar:true,
            modificarAdmin:false,
            mostrarAnalistas: true
          },
          {
            id: 11,
            idPosicion:15,
            name: '% Rentabilidad',
            values: [],
            columna: vm.dias,
            des:true,
            ocultar:true,
            modificarAdmin:false,
            mostrarAnalistas: true
          }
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
        this.valorOferta = this.proyecto.estadosRentabilidad.valorOferta
        this.rentMinObjetivo = this.proyecto.estadosRentabilidad.rentabilidadMinimaObjetivo
        this.rentInicial = this.proyecto.estadosRentabilidad.rentabilidadInicial
        this.rentActualFinal = this.proyecto.estadosRentabilidad.rentabilidadActualFinal

        console.log(this.proyecto)
      },
      retrieveEjecucionesRentabilidad(){
        this.numeroColumnasEjecucion = this.mesFin - this.mesInicio + 1
        let i = 0;
        while(this.meses[i].index <= this.numeroColumnasEjecucion){
          this.headers.push(this.meses[i])
          i++
        }

        console.log(this.headers)
      },
    },
    computed: {

    },
    mounted () {
      this.retrieveEstadosRentabilidad()
      this.retrieveEjecucionesRentabilidad()

    },
    created () {

    }
  }
</script>