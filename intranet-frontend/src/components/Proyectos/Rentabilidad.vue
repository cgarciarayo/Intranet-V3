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
  <v-card color="background3" flat>
    <v-card-text class="mb-0">
      <v-container>
        <v-divider class="my-3"></v-divider>
        <h2>{{ $t('tCostEffectivenessState') }}</h2>
        <v-row>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="estadosOfertaProyecto.valorOferta"
                class="mr-4"
                :label="$t('lOfferValue')"
                :rules="[rules.validations.required]"
                type="number"
                append-icon="mdi-currency-eur"
                :disabled = disabledRentInicalyValorOferta()
            ></v-text-field>
          </v-col>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="estadosOfertaProyecto.rentabilidadInicial"
                class="mr-4"
                :label="$t('lCostEffectivenessInitial')"
                :rules="[rules.validations.required]"
                type="number"
                append-icon="mdi-percent-outline"
                oninput="if (this.value > 100) this.value = 100; if (this.value < 0) this.value = 0;"
                :disabled = disabledRentInicalyValorOferta()
            ></v-text-field>
          </v-col>
          <v-col cols="12" md="4">
            <v-text-field
                v-model="estadosOfertaProyecto.rentabilidadMinimaObjetivo"
                class="mr-4"
                :label="$t('lCostEffectivenessMinimumTarget')"
                :rules="[rules.validations.required]"
                type="number"
                append-icon="mdi-percent-outline"
                oninput="if (this.value > 100) this.value = 100; if (this.value < 0) this.value = 0;"
                v-show = "showRentMinObj()"
                :disabled = disabledRentMinObj()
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
              <p
                  v-if="(estadosOfertaProyecto.rentabilidadActualFinal === null)"

                  class="display-1 black--text"
              >
                {{estadosOfertaProyecto.rentabilidadActualFinal}}%
              </p>
              <p
                  v-else-if="(estadosOfertaProyecto.rentabilidadActualFinal >= (estadosOfertaProyecto.rentabilidadInicial
                  - (estadosOfertaProyecto.rentabilidadInicial*0.1)))"

                  class="display-1 green--text"
              >
                {{estadosOfertaProyecto.rentabilidadActualFinal}}%
              </p>
              <p
                  v-else-if="(estadosOfertaProyecto.rentabilidadActualFinal <= (estadosOfertaProyecto.rentabilidadInicial
                  - (estadosOfertaProyecto.rentabilidadInicial*0.2)))"

                  class="display-1 red--text"
              >
                {{estadosOfertaProyecto.rentabilidadActualFinal}}%
              </p>
              <p
                  v-else-if="(estadosOfertaProyecto.rentabilidadActualFinal < (estadosOfertaProyecto.rentabilidadInicial
                  - (estadosOfertaProyecto.rentabilidadInicial*0.1)))"

                  class="display-1 yellow--text"
              >
                {{estadosOfertaProyecto.rentabilidadActualFinal}}%
              </p>


            </v-card-text>
          </v-card>

        <v-spacer></v-spacer>
        <v-divider class="my-3"></v-divider>
        <v-row v-show= "showEjecuciones()">
          <h2>{{ $t('tEjecutionData') }}</h2>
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
              v-show= "showEjecuciones()"
          >
            <template
                v-slot:body="{ items, headers }"
            >
              <tbody>
                <tr v-for="(item,idx) in items" :key="idx">
                  <td v-for="(header,key) in headers" :key="key" >
                    <div v-if="header.value === 'name'">{{ item[header.value] }}</div>

                    <div class="center"
                         v-else-if="header.value === 'totalProyecto' && item.name===$t('lDegreeOfProgress')
                         && parseFloat(calculoTotal(rentabilidadProyecto.gradoAvance)) > 100"
                         style="color:red;">
                      {{calculoTotal(rentabilidadProyecto.gradoAvance) + '%'}}
                    </div>

                    <div class="center"
                         v-else-if="header.value === 'totalProyecto' && item.name===$t('lDegreeOfProgress')
                         && calculoTotal(rentabilidadProyecto.gradoAvance) !== null">
                      {{calculoTotal(rentabilidadProyecto.gradoAvance) + '%'}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ===$t('lDegreeOfProgress') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.gradoAvance[fechas[key-1]]"
                        class="v-text-field-table"
                        suffix="%"
                        oninput="if (this.value > 100) this.value = 100; if (this.value < 0) this.value = 0;"
                        :disabled=isDatePast2Months(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="item.name===$t('lIncomeDistribution')">
                      {{ distribucionIngresos[key] !== null ? distribucionIngresos[key]+ "€": null }}
                    </div>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lTotalHours')">
                      {{ costeTotalProyecto(horasTotales) !== 0 ? costeTotalProyecto(horasTotales).toString().replace(".", ",") : null}} </div>

                    <div class="center" v-else-if="item.name===$t('lTotalHours')">
                      {{ horasTotales[key-1] !== undefined ? horasTotales[key-1].toString().replace(".",",") : horasTotales[key-1]}}
                    </div>

                    <div class="center" v-else-if="item.name===$t('lHoursOthers')">{{ distribucionIngresos[key] }} </div>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursOthers')" >
                      {{calculoTotal(rentabilidadProyecto.horasOtros)}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ===$t('lHoursOthers') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasOtros[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursProjectLeader')" >
                      {{calculoTotal(rentabilidadProyecto.horasPl)}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ===$t('lHoursProjectLeader') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasPl[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursDesigner')" >
                      {{calculoTotal(rentabilidadProyecto.horasDesigner)}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ===$t('lHoursDesigner') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasDesigner[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursDeveloper')" >
                      {{calculoTotal(rentabilidadProyecto.horasDeveloper)}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ===$t('lHoursDeveloper') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasDeveloper[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursScholar')" >
                      {{calculoTotal(rentabilidadProyecto.horasBecario)}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ===$t('lHoursScholar') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasBecario[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursIntelligenceAnalyst')" >
                      {{calculoTotal(rentabilidadProyecto.horasAnalistaInteligencia)}}
                    </div>

                    <v-text-field
                        v-else-if="item.name === $t('lHoursIntelligenceAnalyst') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasAnalistaInteligencia[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursIntelligenceAnalystJunior')" >
                      {{calculoTotal(rentabilidadProyecto.horasAnalistaJuniorInteligencia)}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ===$t('lHoursIntelligenceAnalystJunior') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasAnalistaJuniorInteligencia[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursDataAnalyst')" >
                      {{calculoTotal(rentabilidadProyecto.horasAnalistaDatos)}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ===$t('lHoursDataAnalyst') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasAnalistaDatos[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lHoursDataAnalystJunior')" >
                      {{calculoTotal(rentabilidadProyecto.horasAnalistaDatosJunior)}}
                    </div>

                    <v-text-field
                        v-else-if="item.name ===$t('lHoursDataAnalystJunior') && header.value !== 'totalProyecto'"
                        type="number"
                        v-model="rentabilidadProyecto.horasAnalistaDatosJunior[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=isDatePast(fechas[key-1])
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name===$t('lOtherCosts')" >
                      {{otrosCostesTotal(rentabilidadProyecto.otrosCostes) !== null ? otrosCostesTotal(rentabilidadProyecto.otrosCostes) + "€": null}}
                    </div>

                    <v-text-field
                        v-else-if="item.name === $t('lOtherCosts')"
                        type="number"
                        v-model="rentabilidadProyecto.otrosCostes[fechas[key-1]]"
                        class="v-text-field-table"
                        :disabled=otrosCostesDisabled()
                        suffix="€"
                    ></v-text-field>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name === $t('lTotalCosts')" >
                      {{costeTotalProyecto(costeTotal) === 0 ? null:
                        costeTotalProyecto(costeTotal).toFixed(2).toString().replace(".", ",") + "€"}}
                    </div>

                    <div class="center" v-else-if="item.name === $t('lTotalCosts')" >
                      {{costeTotal[key-1] === 0 ? null:
                        costeTotal[key-1].toFixed(2).toString().replace(".", ",") + "€"}}
                    </div>

                    <div class="center" v-else-if="header.value === 'totalProyecto' && item.name === $t('lGrossMargin')">
                      {{costeTotalProyecto(margenBruto.slice(0,-1)) === 0 ? null:
                        costeTotalProyecto(margenBruto.slice(0,-1)).toFixed(2).toString().replace(".", ",") + "€"}}
                    </div>

                    <div class="center" v-else-if="item.name === $t('lGrossMargin')" >
                      {{margenBruto[key] === 0 ? null: margenBruto[key].toFixed(2).toString().replace(".", ",") + "€"}}
                    </div>

                    <div class="center" v-else-if="item.name === $t('lRentability') && header.value === 'totalProyecto'" >
                      {{!isFinite(parseFloat(costeTotalProyecto(margenBruto.slice(0,-1)))/parseFloat(distribucionIngresos[key])) ?
                        null : ((parseFloat(costeTotalProyecto(margenBruto.slice(0,-1)))/parseFloat(distribucionIngresos[key]))*100).toFixed(2).toString().replace(".", ",") + " %"}}
                    </div>

                    <div class="center" v-else-if="item.name === $t('lRentability')" >
                      {{!isFinite(parseFloat(margenBruto[key])/parseFloat(distribucionIngresos[key])) ?
                        null : ((parseFloat(margenBruto[key])/parseFloat(distribucionIngresos[key]))*100).toFixed(2).toString().replace(".", ",") + " %"}}
                    </div>

                    <div v-else>{{ item[header.value] }}</div>
                  </td>
                </tr>
              </tbody>
            </template>
          </v-data-table>
        </v-row>
      </v-container>
    </v-card-text>

    <v-card-actions class="text-center">
      <v-col class=" pt-0 pb-6">
        <v-btn
            color="primary"
            :disabled= disableSave
            @click="save()"
        >
          {{ $t('bSaveRentability') }}</v-btn>
      </v-col>
    </v-card-actions>
  </v-card>
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import dialogAvisos from "@/components/Avisos/Dialog";

const currentYear = new Date().getFullYear();

  export default {
    components:{
      dialogAvisos
    },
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
        estadosOfertaProyecto: {
          idProyecto: null,
          rentabilidadActualFinal: null,
          rentabilidadMinimaObjetivo: null,
          rentabilidadInicial: null,
          valorOferta: null
        },
        estadoProyecto: [],
        horasTotal: [],
        userLoggedInRoles: [],
        element: [],
        headers: [{value: 'name', sortable: false, align: 'left'}],
        items:[],
        fechas:[],
        puestos: [],
        roles: [],
        userLoggedInIdCia: null,

        primeraFilaEjecucion: {sortable: false},

        mesInicio: new Date(this.$attrs.estadoProyecto.proyecto.fechaInicio),
        mesFin: new Date(this.$attrs.estadoProyecto.proyecto.fechaFin),

        disableSave: false,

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
             this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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

          this.disabledRentInicalyValorOferta()
          this.disableSaveButton()

        })
            .catch((error) => {
              this.gestionAvisos(error, 'error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
      },

      getEjecucionesByIdProyecto() {

        consultasRentabilidadService.getEjecucionesByIdProyecto(this.$attrs.estadoProyecto.proyecto.idProyecto).then((response) => {
          this.rentabilidadProyecto = response.data
        })
            .catch((error) => {
              this.gestionAvisos(error, 'error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })

      },

      getEstadosOfertaByIdProyecto() {

        consultasRentabilidadService.getEstadosOfertaByIdProyecto(this.$attrs.estadoProyecto.proyecto.idProyecto).then((response) => {
          if (response.data !== ""){
            this.estadosOfertaProyecto = response.data
            this.estadosOfertaProyecto.idProyecto = this.$attrs.estadoProyecto.proyecto.idProyecto
          }

          if (this.estadosOfertaProyecto.rentabilidadInicial !== null && this.estadosOfertaProyecto.rentabilidadMinimaObjetivo === null){
            this.estadosOfertaProyecto.rentabilidadMinimaObjetivo = this.estadosOfertaProyecto.rentabilidadInicial - (this.estadosOfertaProyecto.rentabilidadInicial * 0.25)
          }


        })
            .catch((error) => {
              this.gestionAvisos(error, 'error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })

      },

      getPositions () {

        consultasRentabilidadService.getCostePuestos(true)
            .then((response) => {
              this.puestos = response.data
            })

            .catch((error) => {
              this.gestionAvisos(error, 'error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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
          this.headers.push({text:year + " " + month, value:month+year, sortable: false, align: 'Left', width: '40px'})
          //Array con todos los meses en los que ha estado activo el proyecto para acceder a las keys
          this.fechas.push(year + "-" + mes)
          j += 1;
           }

        this.headers.push({text:this.$t('lTotalProject'), value:'totalProyecto', sortable: false, align: 'Left', width: '10px'})

      },

      //////////////////// Métodos save \\\\\\\\\\\\\\\\\\\\

      saveEstadosOferta() {

        consultasRentabilidadService.saveEstadosOferta(this.estadosOfertaProyecto).then(() => {
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)

        }).catch((error) => {
          this.gestionAvisos(error, 'error', this.$t('lErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
      },

      saveEjecuciones(){
        consultasRentabilidadService.saveEjecuciones(this.rentabilidadProyecto, this.estadosOfertaProyecto.valorOferta).then(() => {
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)

        }).catch((error) => {
          this.gestionAvisos(error, 'error', this.$t('lErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
      },

      save() {

        if (this.estadoProyecto.nombre === "PROPUESTA"){
          this.saveEstadosOferta()
        }

        if (this.estadoProyecto.nombre === "ACUERDO" || estadoProyecto[0].nombre === "PEDIDO"){
          this.saveEjecuciones()
        }

      },

      disableSaveButton() {

        if (this.estadoProyecto.nombre !== "PROPUESTA" && this.estadoProyecto.nombre !== "ACUERDO"){
          this.disableSave = true
        }

      },


      //////////////////// Métodos para deshabilitar o dejar de mostrar campos \\\\\\\\\\\\\\\\\\\\
      checkUserRoles(){
          return !this.roles.includes("ROLE_ADMIN") && this.userLoggedInIdCia !== this.$attrs.estadoProyecto.proyecto.idCiaRT &&
              this.userLoggedInIdCia !== this.$attrs.estadoProyecto.proyecto.idCiaRC
      },

      disabledRentInicalyValorOferta(){
        let propuesta = false;

        if (this.estadoProyecto.nombre === "PROPUESTA"){
          propuesta = true
        }

        if (!this.roles.includes("ROLE_ADMIN") && this.userLoggedInIdCia !== this.$attrs.estadoProyecto.proyecto.idCiaRC){
          propuesta = false
        }

        return (!propuesta)
      },

      disabledRentMinObj(){
        var propuesta = false;

        if (this.estadoProyecto.nombre === "PROPUESTA"){
          propuesta = true
        }

        return (!propuesta)
      },

      otrosCostesDisabled(){
          return !(this.estadoProyecto.nombre === "ACUERDO" || this.estadoProyecto.nombre === "PEDIDO")

      },

      showRentMinObj(){
        return this.roles.includes("ROLE_ADMIN")
      },

      showEjecuciones(){
        return this.roles.includes("ROLE_ADMIN") || this.roles.includes("ROLE_DIRECTOR") ||
            this.userLoggedInIdCia === this.$attrs.estadoProyecto.proyecto.idCiaRT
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
            distribucionIngresos[index] = distribucionIngresosAux.toFixed(2).toString().replace(".", ",");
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

            if (isFinite(parseFloat(this.distribucionIngresos[index]) - parseFloat(this.costeTotal[index-1]))
                && parseFloat(this.distribucionIngresos[index]) - parseFloat(this.costeTotal[index-1]) !== 0){
              margen[index] = (parseFloat(this.distribucionIngresos[index]) - parseFloat(this.costeTotal[index-1]))
            }
            else {
              margen[index] = this.distribucionIngresos[index] - this.costeTotal[index-1]

            }

        });

          return margen;

      },


      isDatePast: function() {
        let today = new Date();
        let currentDate;
        let editable = false;

        if (today.getMonth()>8){
          currentDate = today.getFullYear()+'-'+(today.getMonth()+1);
        }
        else{
          currentDate = today.getFullYear()+'-0'+(today.getMonth()+1);
        }

        // Compruebo que el proyecto está en esta acuerdo o pedido

        if (this.estadoProyecto.nombre === "ACUERDO" || this.estadoProyecto.nombre === "PEDIDO"){
          editable = true
        }

        return function (date) {
          return (date < currentDate || (this.userLoggedInIdCia !== this.$attrs.estadoProyecto.proyecto.fechaInicio.idCiaRT
              && !this.roles.includes("ROLE_ADMIN")) || !editable)

        };

      },

      isDatePast2Months: function() {
        let today = new Date();
        let currentDate;
        var editable = false;
        if (today.getMonth()>8){
          currentDate = today.getFullYear()+'-'+(today.getMonth());
        }
        else{
          currentDate = today.getFullYear()+'-0'+(today.getMonth());
        }

        // Compruebo que el proyecto está en esta acuerdo o pedido
        if (this.estadoProyecto.nombre === "ACUERDO" || this.estadoProyecto.nombre === "PEDIDO"){
          editable = true
        }
        return function (date) {
          return (date < currentDate || (this.userLoggedInIdCia !== this.$attrs.estadoProyecto.proyecto.fechaInicio.idCiaRT
              && !this.roles.includes("ROLE_ADMIN")) || !editable)

        };

      },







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

.center {
  text-align: center
}

.v-text-field-table>>> input{
  width: 90px;
  text-align: center
}

</style>

