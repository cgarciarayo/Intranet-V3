<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
  <v-card color="background3" flat class="pa-4">
        <v-row class="mx-3 my-3"><h3>{{ $t('tCostEffectivenessState') }}</h3></v-row>
        <v-row class="my-3" justify="center">
          <componente-tabla
              ref="estadosRentabilidad"
              style="width: 100% !important;"
              :headers="headersEstados"
              :elements="estadosOfertaProyectoArray"
              :estados-oferta-proyecto="estadosOfertaProyecto"
              @actualizarEstados="actualizarEstados"
              :disabled-rent-inicaly-valor-oferta="disabledRentInicalyValorOferta"
              :disabled-rent-min-obj="disabledRentMinObj"
              :no-paginacion="true"
          ></componente-tabla>
        </v-row>
    <!--Boton para añadir presupuesto, solo puede verse en proyectos de cliente con rent  -->
        <v-row class="mx-3 my-3 mb-5 d-flex justify-space-between" v-show="addPresupuesto">
          <v-btn color="primary" @click="addPresupuesto2Project()">{{ $t('bAddBudget') }}</v-btn>
          <v-text-field
              v-model="plusBudget"
              outlined
              class="text-field-class mx-3"
              v-if="showEditPresupuesto"
              :rules="[rules.numberRule]"
              type="number"
              label="Presupuesto"
          ></v-text-field>
          <v-menu
              v-if="showEditPresupuesto"
              v-model="calendarFechaFin"
              class="px-4 ma-4"
              :close-on-content-click="false"
              transition="scale-transition"
              offset-y min-width="auto"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined readonly
                            class="text-field-class mx-3"
                            :value="setSeparatorToDatePickerDays(newFinalDate)"
                            append-icon="mdi-calendar-month-outline"
                            :label="$t('lEndDate')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            v-bind="attrs" v-on="on"
                            @click:append="on.click"
                            @click:clear="newFinalDate=''">
              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarFechaFin=false"
                v-model="newFinalDate"
                width="300"
                locale="es-ES"
                first-day-of-week="1"
            >
            </v-date-picker>
          </v-menu>
          <v-btn color="primary" v-if="showEditPresupuesto"
                 :disabled="newFinalDate === '' || plusBudget === '' || plusBudget <= 0 " @click="acceptPresupuesto">{{ $t('bAccept') }}</v-btn>
        </v-row>

        <v-row class="mx-3 my-3"><h3 class="mt-3">{{ $t('tEjecutionData') }}</h3></v-row>
        <v-row justify="center" v-show="showEjecuciones()">
            <componente-tabla
                v-if="renderKey"
                :class="{rentabilidad_table_light: isDark, rentabilidad_table_light: !isDark,
                         scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark,
                         rentabilidad_header_light: isDark, rentabilidad_header_light: !isDark}"
                style="width: 100% !important;"
                ref="ejecucionesRentabilidad"
              :headers="headers"
                :no-paginacion = "true"
              :elements="filasEjecucion"
              :flag-rentabilidad-proyecto-datos-ejecucion="true"
              :rentabilidad-proyecto="rentabilidadProyecto"
              :fechas-rentabilidad-proyecto="fechas"
              :calculo-total-grado-avance="calculoTotal(this.rentabilidadProyecto.gradoAvance)"
              :calculo-total-horas-otros="calculoTotal(this.rentabilidadProyecto.horasOtros)"
              :distribucion-ingresos="distribucionIngresos"
              :horas-totales="horasTotales"
              :coste-total="costeTotal"
              :margen-bruto="margenBruto"
              :horas-p-l="calculoTotal(this.rentabilidadProyecto.horasPl)"
              :horas-designer="calculoTotal(this.rentabilidadProyecto.horasDesigner)"
              :horas-developer="calculoTotal(this.rentabilidadProyecto.horasDeveloper)"
              :horas-becario="calculoTotal(this.rentabilidadProyecto.horasBecario)"
              :horas-analista-inteligencia="calculoTotal(this.rentabilidadProyecto.horasAnalistaInteligencia)"
              :horas-analista-junior-inteligencia="calculoTotal(this.rentabilidadProyecto.horasAnalistaJuniorInteligencia)"
              :horas-analista-datos="calculoTotal(this.rentabilidadProyecto.horasAnalistaDatos)"
              :horas-analista-datos-junior="calculoTotal(this.rentabilidadProyecto.horasAnalistaDatosJunior)"
              :coste-total-proyecto-horas-totales="costeTotalProyecto(horasTotales)"
              :coste-total-proyecto-coste-total="costeTotalProyecto(costeTotal)"
              :coste-total-proyecto-margen-bruto="costeTotalProyecto(margenBruto.slice(0,-1))"
              :otros-costes-total="otrosCostesTotal(this.rentabilidadProyecto.otrosCostes)"
              @actualizarDatosEjecucion="actualizarDatosEjecucion"
              :otros-costes-disabled="otrosCostesDisabled"
              :id-estado-proyecto="estadoProyecto.idEstadoProyecto"
              :estado-proyecto-desplegable="estadoProyectoDesplegable"
              :user-logged-in-id-cia="userLoggedInIdCia"
              :roles="roles"
              >
            </componente-tabla>
        </v-row>
    <!-- Boton de rentabilidad
    <v-row class="d-flex justify-center mx-3 mt-15 mb-7">
        <v-btn
            color="primary"
            :disabled="disableSave"
            @click="save()"
        >
          {{ $t('bSaveRentability') }}</v-btn>
    </v-row>
    -->
  </v-card>
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import ComponenteTabla from "../ComponenteTabla.vue"
import dialogAvisos from "@/components/Avisos/Dialog";

const PROPUESTA = 3
const ACUERDO = 4
const PERDIDA = 5
const PEDIDO = 6
const CIERRE = 7


  export default {
    name: 'rentabilidad',
    components: {
      ComponenteTabla,
      dialogAvisos
    },
    props: {
      proyecto: {
        type: Object,
      }
    },
    data() {
      return {
        //Avisos
        stringAviso: '',
        titleAviso: '',
        icon: '',
        buttonYesOrNo: false,
        labelTextArea : '',
        flagTextArea : false,
        textAreaValidation:'',
        isPersistent : false,
        buttonAccpetOrReject: false,

        rules: {
          validations: validations,
          numberRule: (value) => {
            return (!isNaN(parseFloat(value)) && !(value <= 0))
          },
        },
        rentabilidadProyecto: {
          horasOtros: {},
          horasPl: {},
          horasDesigner: {},
          horasDeveloper: {},
          horasBecario: {},
          horasAnalistaInteligencia: {},
          horasAnalistaJuniorInteligencia: {},
          horasAnalistaDatos: {},
          horasAnalistaDatosJunior: {},
          otrosCostes: {},
          costeTotal: {},
          gradoAvance: {}
        },
        estadosOfertaProyectoHasChanged: false,
        estadosOfertaProyecto: {
          idProyecto: null,
          rentabilidadActualFinal: null,
          rentabilidadMinimaObjetivo: null,
          rentabilidadInicial: null,
          valorOferta: null
        },
        estadosOfertaProyectoArray: [],
        estadoProyecto: {
          nombre: null,
          idEstadoProyecto: null,
        },
        userLoggedInRoles: [],
        headers: [{value: 'name', sortable: false, align: 'left', class: 'headerTableColor'}],
        fechas:[],
        puestos: [],
        roles: [],
        userLoggedInIdCia: null,

        mesInicio: new Date(this.$attrs.estadoProyecto.proyecto.fechaInicio),
        mesFin: new Date(this.$attrs.estadoProyecto.proyecto.fechaFin),

        filasEjecucion: [
            {name: this.$t('lDegreeOfProgress')},
            {name: this.$t('lIncomeDistribution')},
            {name: this.$t('lTotalHours')},
            {name: this.$t('lHoursOthers')},
            {name: this.$t('lHoursProjectLeader')},
            {name: this.$t('lHoursDesigner')},
            {name: this.$t('lHoursDeveloper')},
            {name: this.$t('lHoursScholar')},
            {name: this.$t('lHoursIntelligenceAnalyst')},
            {name: this.$t('lHoursIntelligenceAnalystJunior')},
            {name: this.$t('lHoursDataAnalyst')},
            {name: this.$t('lHoursDataAnalystJunior')},
            {name: this.$t('lOtherCosts')},
            {name: this.$t('lTotalCosts')},
            {name: this.$t('lGrossMargin')},
            {name: this.$t('lRentability')}
        ],
        headersEstados: [
          {text: this.$t('lOfferValue'), value: 'valorOferta' , width: '25%', sortable: false, filterable: false, class: "headerTableColor"},
          {text: this.$t('lCostEffectivenessInitial'), value: 'rentabilidadInicial' , width: '25%', sortable: false, filterable: false, class: "headerTableColor"},
          {text: this.$t('lCostEffectivenessMinimumTarget'), value: 'rentabilidadMinimaObjetivo' , width: '25%', sortable: false, filterable: false, class: "headerTableColor"},
          {text: this.$t('lCostEffectivenessActual'), value: 'rentabilidadActualFinal' , width: '25%', sortable: false, filterable: false, class: "headerTableColor"},
        ],
        showEditPresupuesto: false,
        plusBudget: '',
        newFinalDate: '',
        calendarFechaFin: false,
        renderKey: true ,
      }
    },
    methods: {
      gestionAvisos(icon, title, message, persistent, buttons){
        this.icon = icon
        this.titleAviso = title
        this.stringAviso = message
        this.isPersistent = persistent
        this.buttonYesOrNo = buttons

        !this.buttonYesOrNo ?
            this.$refs.modalDialog.popUp(): ''
      },
      setSeparatorToDatePickerDays(date){
        if (date==null || date ==='') return null
        return date.split('-').reverse().join('.')
      },

      //////////////////// Métodos get \\\\\\\\\\\\\\\\\\\\

      getUserLoggedInRolesAndIdCia(){
        empleadosService.getUserLoggedIn().then((response) => {
          this.userLoggedInRoles = response.data.roles
          this.userLoggedInIdCia = response.data.idCiaEmpleado
          this.getUserRoles()
          this.checkUserRoles()
          this.getEstadosProyecto()

        })
        .catch((error) => {
         this.gestionAvisos( 'error', this.$t('lErrorAlert'),
             this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
      },
      getUserRoles(){
        this.userLoggedInRoles.forEach((rol, index)=>{
          this.roles[index] = this.userLoggedInRoles[index].nombre
        });
      },
      getEstadosProyecto(){
        consultasRentabilidadService.getEstadosProyecto().then((response) => {
          var estadoProyecto = response.data.filter(obj => {
            return obj.idEstadoProyecto === this.$attrs.estadoProyecto.proyecto.idEstadoProyecto
          })
          this.estadoProyecto = estadoProyecto[0]
        })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
      },
      getEjecucionesByIdProyecto() {
        consultasRentabilidadService.getEjecucionesByIdProyecto(this.$attrs.estadoProyecto.proyecto.idProyecto)
            .then((response) => {
              this.rentabilidadProyecto = response.data
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
      },
      getEstadosOfertaByIdProyecto() {
        consultasRentabilidadService.getEstadosOfertaByIdProyecto(this.$attrs.estadoProyecto.proyecto.idProyecto).then((response) => {
          if (response.data !== ""){
            this.estadosOfertaProyecto = response.data
            console.log(this.estadosOfertaProyecto)
            this.estadosOfertaProyectoArray.push(this.estadosOfertaProyecto)
            this.estadosOfertaProyecto.idProyecto = this.$attrs.estadoProyecto.proyecto.idProyecto
          }

          if (this.estadosOfertaProyecto.rentabilidadInicial !== null && this.estadosOfertaProyecto.rentabilidadMinimaObjetivo === null){
            this.estadosOfertaProyecto.rentabilidadMinimaObjetivo = this.estadosOfertaProyecto.rentabilidadInicial - (this.estadosOfertaProyecto.rentabilidadInicial * 0.25)
          }
        })
            .catch((error) => {
              this.gestionAvisos( 'error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
      },
      getPositions () {
        consultasRentabilidadService.getCostePuestos(true)
            .then((response) => {
              this.puestos = response.data
            })

            .catch((error) => {
              this.gestionAvisos( 'error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
      },
      retrieveEjecucionesRentabilidad(){
        let meses = 0
        meses = (this.mesFin.getFullYear() - this.mesInicio.getFullYear()) * 12;
        meses -= this.mesInicio.getMonth();
        meses += this.mesFin.getMonth();

        const nombreMeses = [this.$t('lMonthJanuary'), this.$t('lMonthFebruary'), this.$t('lMonthMarch'),
          this.$t('lMonthApril'), this.$t('lMonthMay'), this.$t('lMonthJune'),this.$t('lMonthJuly'),
          this.$t('lMonthAugust'), this.$t('lMonthSeptember'), this.$t('lMonthOctober'), this.$t('lMonthNovember'),
          this.$t('lMonthDecember')];

        let monthAux = this.mesInicio.getMonth();
        let year = this.mesInicio.getFullYear();
        let j = 0;
        for (let i = 0; i <= meses; i++) {
          if (nombreMeses[monthAux+j] === undefined){
            j = 0;
            year += 1;
            monthAux = 0;
          }
          let month = nombreMeses[monthAux+j].slice(0, 3);
          let mesAux = monthAux + j + 1
          let mes
          if(mesAux<10){
            mes = "" + 0 + mesAux
          }
          else{
            mes = mesAux
          }
          this.headers.push({text:year + " " + month, value:month+year, sortable: false, align: 'Left', width: '15%', class: 'headerTableColor'})
          //Array con todos los meses en los que ha estado activo el proyecto para acceder a las keys
          this.fechas.push(year + "-" + mes)
          j += 1;
           }

        this.headers.push({text:this.$t('lTotalProject'), value:'totalProyecto', sortable: false, align: 'Left', width: '15%', class: 'headerTableColor'})

      },

      addPresupuesto2Project(){
        this.showEditPresupuesto = !this.showEditPresupuesto
      },
      acceptPresupuesto(){
        this.$emit('addPresupuesto', this.plusBudget, this.newFinalDate)
        this.mesFin = new Date(this.newFinalDate)
      },
      //////////////////// Métodos save \\\\\\\\\\\\\\\\\\\\
      resetData(){
        this.rentabilidadProyecto = {}
        this.headers = []
        this.puestos = []

        this.getEjecucionesByIdProyecto()
        this.retrieveEjecucionesRentabilidad()
        this.getPositions()


      },
      saveEstadosOferta() {
        consultasRentabilidadService.saveEstadosOferta(this.estadosOfertaProyecto).then(() => {
          //this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
        }).catch((error) => {
          this.gestionAvisos( 'error', this.$t('lErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
      },
      saveEjecuciones(){
        consultasRentabilidadService.saveEjecuciones(this.rentabilidadProyecto, this.estadosOfertaProyecto.valorOferta)
            .then(() => {
              return true
            }).catch((error) => {
              this.gestionAvisos( 'error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
              return false
        })
      },
      volcadoIasRentabilidad(){
        consultasRentabilidadService.recalculoRentabilidadVolcadoIasProyecto(this.proyecto.idProyecto)
            .then((response)=>{
              console.log(response)
              //Mostrar dialog de que se ha calculado correctamente
              return true
            }).
            catch((error) => {
              this.gestionAvisos( 'error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
      },
      save() {
        this.estadoProyecto.idEstadoProyecto = this.$attrs.estadoProyecto.proyecto.idEstadoProyecto
        /** PROPUESTA = 3 */
        if (this.estadoProyecto.idEstadoProyecto === PROPUESTA){
          this.saveEstadosOferta()
        }
        /** ACUERDO = 4, PEDIDO = 6 */
        if (this.estadoProyecto.idEstadoProyecto === ACUERDO || this.estadoProyecto.idEstadoProyecto === PEDIDO){
          this.saveEjecuciones()
        }
      },

      //////////////////// Métodos para deshabilitar o dejar de mostrar campos \\\\\\\\\\\\\\\\\\\\

      checkUserRoles(){
          return !this.roles.includes("ROLE_ADMIN") && this.userLoggedInIdCia !== this.$attrs.estadoProyecto.proyecto.idCiaRT &&
              this.userLoggedInIdCia !== this.$attrs.estadoProyecto.proyecto.idCiaRC
      },
      showRentMinObj(){
        return this.roles.includes("ROLE_ADMIN")
      },
      showEjecuciones(){
        return this.roles.includes("ROLE_ADMIN") || this.roles.includes("ROLE_DIRECTOR") ||
            this.userLoggedInIdCia === this.$attrs.estadoProyecto.proyecto.idCiaRT || this.roles.includes("ROLE_RESP_COMERCIAL")
      },
      addPresupuesto() {
        //El presupuesto solo lo podrá añadir Admin, RC o Director
        return
        (this.roles.includes("ROLE_RESP_COMERCIAL") || this.roles.includes("ROLE_ADMIN") || this.roles.includes("ROLE_DIRECTOR")) &&
        (this.estadoProyecto.idEstadoProyecto === ACUERDO || this.estadoProyecto.idEstadoProyecto == PEDIDO)
      },

      //////////////////// Métodos para calcular valores \\\\\\\\\\\\\\\\\\\\

      calcularCosteTotal(key, value) {
        let year;
        let month;
        let monthAux;
        let fecha;
        const nombreMeses = [this.$t('lMonthJanuary'), this.$t('lMonthFebruary'), this.$t('lMonthMarch'),
          this.$t('lMonthApril'), this.$t('lMonthMay'), this.$t('lMonthJune'),this.$t('lMonthJuly'),
          this.$t('lMonthAugust'), this.$t('lMonthSeptember'), this.$t('lMonthOctober'), this.$t('lMonthNovember'),
          this.$t('lMonthDecember')];

        if (key.value !== "name" && key.value !== "totalProyecto"){

         year = key.value.slice(-4);
         monthAux = key.value.substring(0, key.value.length - 4);
         month = nombreMeses.indexOf(monthAux) + 1;
         if(month<10){
           month = "" + 0 + month
         }
         fecha = year.toString() + "-" +month.toString()
         this.rentabilidadProyecto.costeTotal[fecha] = value
        }
      },
      actualizarDatosEjecucion(datos) {
        this.rentabilidadProyecto = datos
      },
      actualizarEstados(estados) {
        this.estadosOfertaProyecto = estados
      },

    },

    computed: {

      isDark(){
        return this.$vuetify.theme.dark
      },
      calculoTotal: function () {
        return function (array) {
          let sum = 0;
          this.headers.forEach((header, index) =>{
            if (isFinite(array[this.fechas[index]]) && array[this.fechas[index]] !== ""){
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
      distribucionIngresos: function () {
        let distribucionIngresos = [];
        let distribucionIngresosAux;
        let gradoAvance = this.rentabilidadProyecto.gradoAvance;
        let valorOferta = this.estadosOfertaProyecto.valorOferta;
        let sum = 0;

        this.headers.forEach((header, index) =>{
          distribucionIngresosAux = valorOferta * gradoAvance[this.fechas[index-1]]/100;

          if (isFinite(distribucionIngresosAux)){
            distribucionIngresos[index] = distribucionIngresosAux.toFixed(2).toString().replace(".", ",");
            sum += parseFloat(distribucionIngresos[index])
          }
          else {
            distribucionIngresos[index] = '0'
          }
        });

        if (sum !== 0){
          distribucionIngresos[distribucionIngresos.length - 1] = sum.toFixed(2).toString().replace(".", ",");
        }
        else{
          distribucionIngresos[distribucionIngresos.length - 1] = '0';
        }
        return distribucionIngresos
      },
      otrosCostesTotal: function () {
        return function (array) {
          let sum = 0;
          this.headers.forEach((header, index) =>{
            if (isFinite(array[this.fechas[index]]) && array[this.fechas[index]] !== ""){
              sum += parseFloat(array[this.fechas[index]]);
            }
          });

          if (sum !== 0 && isFinite(sum)){
            return sum.toFixed(2).toString().replace(".", ",")
          }
          else{
            return null
          }
        };
      },
      costeTotal: function () {
          let sum = 0;
          let costeTotal = [];

        this.headers.forEach((header, index) => {

          for (const puesto in this.puestos) {

            if (isFinite(this.rentabilidadProyecto[puesto][this.fechas[index]] * this.puestos[puesto])) {
              sum += this.rentabilidadProyecto[puesto][this.fechas[index]] * this.puestos[puesto]
            }
          }
          if (this.rentabilidadProyecto.otrosCostes[this.fechas[index]] === "") {
            this.rentabilidadProyecto.otrosCostes[this.fechas[index]] = 0
          }
          if (isFinite(this.rentabilidadProyecto.otrosCostes[this.fechas[index]])) {
            sum += parseFloat(this.rentabilidadProyecto.otrosCostes[this.fechas[index]])
          }
          if (this.rentabilidadProyecto.otrosCostes[this.fechas[index]] === "") {
            sum += parseFloat(this.rentabilidadProyecto.otrosCostes[this.fechas[index]])
          }
          sum.toString().replace(".", ",")
          costeTotal[index] = sum;
          sum = 0;

          this.calcularCosteTotal(header, costeTotal[index])
        });

        return costeTotal
      },
      horasTotales: function () {
        let horasTotales = [];
        let sum = 0;
        this.headers.forEach((header, index) => {

          for (var puesto in this.puestos) {
            if (isFinite(parseFloat(this.rentabilidadProyecto[puesto][this.fechas[index]]))) {
              sum += parseFloat(this.rentabilidadProyecto[puesto][this.fechas[index]])
            }
          }
          if( sum !== 0){
            horasTotales[index] = sum
          }
          sum = 0;
        });

        return horasTotales
      },
      costeTotalProyecto: function () {
        return function (array) {
          let sum = 0;
          for(const v of Object.values(array)){
            if (isFinite(v)){
              sum = sum + v;
            }
          }
            return sum;
        }
      },
      margenBruto: function () {
        let margen = [];

        this.costeTotal.forEach((header, index) =>{

            if (
                isFinite(parseFloat(this.distribucionIngresos[index]) - parseFloat(this.costeTotal[index-1])) &&
                parseFloat(this.distribucionIngresos[index]) - parseFloat(this.costeTotal[index-1]) !== 0)
            {
              margen[index] = (parseFloat(this.distribucionIngresos[index]) - parseFloat(this.costeTotal[index-1]))
            }
            else {
              if(isNaN(parseFloat(this.distribucionIngresos[index]) - parseFloat(this.costeTotal[index-1])) ||
                  (parseFloat(this.distribucionIngresos[index]) - parseFloat(this.costeTotal[index-1]) === 0)) {
                margen[index] = 0
              }
            }
        });
          return margen;
      },


      //////////////////// Métodos para deshabilitar o dejar de mostrar campos \\\\\\\\\\\\\\\\\\\\

      disableSave()  {
        /** PROPUESTA = 3, ACUERDO = 4 */
        return (this.estadoProyecto.idEstadoProyecto !== PROPUESTA && this.estadoProyecto.idEstadoProyecto !== ACUERDO) || this.estadoProyecto.idEstadoProyecto === null;
      },
      disabledRentInicalyValorOferta() {
        let propuesta = false
        /** PROPUESTA = 3*/
        if (this.estadoProyecto.idEstadoProyecto === PROPUESTA){
          propuesta = true
        }
        if (!this.roles.includes("ROLE_ADMIN") && this.userLoggedInIdCia !== this.$attrs.estadoProyecto.proyecto.idCiaRC){
          propuesta = false
        }
        return (!propuesta)
      },
      disabledRentMinObj() {
        var propuesta = false
        /** PROPUESTA = 3*/
        if (this.estadoProyecto.idEstadoProyecto !== PROPUESTA){
          propuesta = true
        }
        return propuesta
      },
      otrosCostesDisabled() {
        /** ACUERDO = 4, PEDIDO = 6 */
        return this.estadoProyecto.idEstadoProyecto === ACUERDO || this.estadoProyecto.idEstadoProyecto === PEDIDO
      },
      estadoProyectoDesplegable() {
        return this.$attrs.estadoProyecto.proyecto
      }
    },
    created () {
      this.getEjecucionesByIdProyecto()
      this.retrieveEjecucionesRentabilidad()
      this.getEstadosOfertaByIdProyecto()
      this.getPositions()
      this.getUserLoggedInRolesAndIdCia()
    }
  }
</script>

<style scoped>
.centered-input >>> input {
  text-align: center
}
.v-text-field-table>>> input{
  width: 90px;
  text-align: center
}

</style>

