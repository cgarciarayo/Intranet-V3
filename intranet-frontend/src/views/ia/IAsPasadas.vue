<template>
  <div>

        <v-card v-if="this.pageTitle === 'IAs Pasadas'" elevation="0" color="background3" class="rounded-xl card-consultas pa-5 mb-10">
          <v-row class="mt-5 ml-5" v-if="this.pageTitle">
            <h2>{{ this.pageTitle }}</h2>
          </v-row>

              <v-row class="mx-2">
                <!-- Poner fecha de inicio -->
                <v-col  xs="10" sm="5" md="2" class="pb-2">
                  <v-menu
                      v-model="modalFechaIni" :close-on-content-click="false"
                      :nude-right="40" transition="scale-transition" offset-y min-width="auto">
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field class="text-field-class"
                          outlined :value="setSeparatorToDatePickerMonths(fechaInicio)"
                          :rules="[rules.val.required]"
                          :label="$t('lInitialMonth')" append-icon="mdi-calendar-month-outline" readonly
                          v-bind="attrs" v-on="on">
                      </v-text-field>
                    </template>
                    <v-date-picker
                        @input="modalFechaIni = false" v-model="fechaInicio" type="month" width="375px"
                        show-current></v-date-picker>
                  </v-menu>
                </v-col>
                <!-- Fecha final -->
                <v-col cols="12" xs="10" sm="5" md="2" class="pb-2">
                  <v-menu
                      v-model="modalFechaFin"
                      :close-on-content-click="false"
                      :disabled="!fechaInicio"
                      transition="scale-transition"
                      offset-y
                      min-width="auto"
                  >
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                          class="text-field-class"
                          outlined
                          :value="setSeparatorToDatePickerMonths(fechaFin)"
                          :rules="[rules.val.required, rules.val.notAfterCurrentDate]"
                          append-icon="mdi-calendar-month-outline"
                          :label="$t('lFinalMonth')"
                          :disabled="!fechaInicio"
                          readonly
                          v-bind="attrs"
                          v-on="on"
                      ></v-text-field>
                    </template>
                    <v-date-picker
                        @input="modalFechaFin = false"
                        v-model="fechaFin"
                        :min="fechaInicio"
                        type="month"
                        locale="es-ES"
                        width="375px"
                        show-current
                    >
                    </v-date-picker>
                  </v-menu>
                </v-col>

                <!-- Text-field para buscar Estado de las IAs-->
                <v-col cols="12" xs="10" sm="8" md="2" class="pb-2">
                  <v-autocomplete
                      class="text-field-class v-selector-class"
                      outlined type="text"
                      v-model="selectedEstadoIAs"
                      :items="estadosNecesarios"
                      :item-text="item => item.nombre"
                      item-value="idProyecto"
                      :label="$t('lEstadoIAs')"
                      :rules="[rules.val.required]"
                      multiple
                  >
                  </v-autocomplete>
                </v-col>
              </v-row>
               <!-- Boton -->
              <v-row class="mx-2">
                  <v-btn
                      class="ma-3"
                      hide-details
                      color="primary"
                      @click="searchIAs"
                  >{{ $t('bSearch') }}
                  </v-btn>
                
              </v-row>
        </v-card>
        <v-card v-if="buscar" elevation="0" color="background3" class="rounded-xl card-consultas pa-5 mb-10">
            <template >
              <v-data-table
                  :headers="headers"
                  :items="itemsIAs"
                  :loading-text="$t('lLoading')"
                  :no-data-text="$t('tNoDataFound')"
                  :footer-props="footerProps"
              >
                <template v-slot:[`item.actions`]="{ item }">
                  <v-icon
                      :color="'primary'"
                      :disabled="item.idEstadoImputacion != 1 && item.idEstadoImputacion != 4"
                      @click="$router.push({name:'iasPasadasEditar', params: item})"
                      class="mr-2"
                  >
                    mdi-pencil
                  </v-icon>
                </template>
                <template slot="item.fechaInicio" slot-scope="{ item }">
                      {{ (item.fechaInicio).split('-').reverse().join('-') }}
                </template>
                <template slot="item.fechaFin" slot-scope="{ item }">
                  {{ (item.fechaFin).split('-').reverse().join('-') }}
                </template>
                <template v-slot:[`footer.page-text`]="props">
                  {{ props.pageStart }}-{{ props.pageStop }} {{ $t("lFooterOf") }} {{ props.itemsLength }}
                </template>
              </v-data-table>
            </template>
        </v-card>
      </div>

</template>
<script>
import validations from "../../mixins/validations";
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import dateFormatting from "../../mixins/dateFormatting";

export default{
  mixins:[dateFormatting],
  data(){
    return{
      name: 'IAsPasadas',
      //Rules of validation
      rules:{
        val:validations
      },
      headers:[
        { text: this.$t('lStartDate'), value: 'fechaInicio', sortable: true, filterable: true},
        { text: this.$t('lEndDate'), value: 'fechaFin',  sortable: true, filterable: true },
        { text: this.$t('lState'), value: 'estadoImputacion', sortable: true, filterable: true},
        { text: this.$t('lActions'), value: 'actions', sortable: false, filterable: false,align:'center'}

      ],
      itemsIAs:[],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },

      //Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      //Validation of variable
      validFechas: false,
      filterActive: false,

      buscar: false,

      //Modals of time
      modalFechaIni: false,
      modalFechaFin: false,

      selectedEstadoIAs: [],
      selectedEstadoIAsId:[],
      estadoIAs:[],
      estadosNecesarios: [],
      user:[],
    }
  },
  methods:{
    searchIAs(){
      /*Aquí llamo al servicio de las IAs y mando como parametros
      El periodo del tiempo y el estado de las IAS
      */
      this.itemsIAs = []
      this.buscar = true
      let selectedEstadoIAsId = []
      this.selectedEstadoIAs.forEach(function(e){
       selectedEstadoIAsId.push(e.charAt(0))
      })
      this.selectedEstadoIAsId = selectedEstadoIAsId.map(function (item){
        return parseInt(item, 10);
      })

      let fechaInicio = ""
      let fechaFin = ""

      if(this.fechaInicio != ""){
        fechaInicio = this.fechaInicio + '-01'
      }
      if(this.fechaFin != ""){
        fechaFin = this.fechaFin + '-01'
      }
      let params = {
        fechaInicio : fechaInicio,
        fechaFin : fechaFin,
        estadosIAs : this.selectedEstadoIAsId
      }

      if(params.fechaInicio!="" && params.fechaFin!=""){
        imputacionesActividadService.getIAsEmpleadosEstados(params)
            .then((response) => {
              this.itemsIAs = response.data
            })
            .catch((error) => {
              console.log(error)
            })
      }else{
        imputacionesActividadService.getAllIAsEmpleadosEstados(params)
            .then((response) => {
              this.itemsIAs = response.data
            })
            .catch((error) => {
              console.log(error)
            })
      }
    },
    getEstadosIAs() {

      imputacionesActividadService.getEstadoIas()
          .then((response) => {
            this.estadoIAs = response.data
            this.estadosNecesarios.push(this.estadoIAs[0])
            this.estadosNecesarios.push(this.estadoIAs[1])
            this.estadosNecesarios.push(this.estadoIAs[3])
          })
          .catch((error) => {
            console.log(error)
          })
    },
    getUserLoggedIn(){
      empleadosService.getUserLoggedIn().then((user)=>{
        this.user.push(user.data)
      }).catch((error) => {
            console.log(error)
          })
    },
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title;
    }
  },
  mounted() {
    this.getEstadosIAs()
    this.getUserLoggedIn()
  }
}
</script>

<style>


</style>


