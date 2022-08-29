<template>
  <div id="tabla-imputacion-IAs">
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
    <v-data-table
        class="form"
        :headers="headers"
        :items="idRows"
        :items-per-page="idRows.length"
        hide-default-footer
        :single-select="false"
        item-key="subId"
        show-select
        :checkbox-color="'iconColor'"
        v-model="rowsToDelete"
        :class="isDark ? 'headerTablaDark' : 'headerTablaLight'"
        @input="deleteRows()"
        id="tabla-principal"
    >
      <template v-slot:[`header.actividad`] ="{header}">
        <div class="d-flex flex-row justify-start help-button" >
          <v-icon class="mr-2" @click="infoHelp = true" :color="isDark ? 'white' : '#1B1B1B'" >mdi-help-circle</v-icon>
          <span >{{ header.text }}</span>
        </div>
      </template>

      <template v-slot:[`item.idProyecto`]="{ item }">
        <v-text-field v-model="item.idProyecto" id="proyectname-ias-texfield" color="primary"
                      solo flat background-color="transparent" value="0"
                      class="text-field-class inputCode pl-0" @focus="setIdProyectoInput(item.idProyecto);$event.target.select()"
                      @blur="setProjectTextField(item)">
          <template v-slot:append>
            <v-icon color="#026FC1" @click="openProyectoSelector(item)">
              mdi-pencil
            </v-icon>
          </template>
        </v-text-field>
      </template>
      <template v-slot:[`item.nombre`]="{ item }">
        <p :class="item.textClass">{{item.nombre}}</p>
      </template>
      <template v-slot:[`item.actividad`]="{ item }">
        <v-select
            solo  flat background-color="transparent"
            v-model="item.actividad"
            :items="item.activities"
            :item-disabled="activitiesDisabled"
            item-text="nombre"
            return-object class="inputActivity desplegable"
            :label="$t('lSelectActivity')"
            autowidth  :menu-props="{ bottom: true, offsetY: true }"
            :error="item.actividadNull"
            @change="item.actividadNull = false;checkActivityNotNull();"
            append-icon="mdi-triangle-small-down"
        ></v-select>
      </template>
      <template v-slot:[`item.dias`]="{ item }">
          <v-data-table id="inner-week-table" :headers="subheaders" :items="item.dias" hide-default-footer hide-default-header>
            <template v-slot:[`item.L`]="{ item }">
              <td class="td-width">
                <v-subheader>{{ $t('hDays.Monday') }}</v-subheader>
                <v-text-field  placeholder="0"  v-model="item.L" min="0" dense solo flat background-color="transparent"
                               @input="sumaFila(item);checkActivityNotNull()" @keypress="onlyForCurrency($event, item.L)" @blur="valueOr0(item)" @focus="item.L = ''">
                </v-text-field>
              </td>
            </template>
            <template v-slot:[`item.M`]="{ item }">
              <td class="td-width">
                <v-subheader>{{ $t('hDays.Tuesday') }}</v-subheader>
                <v-text-field placeholder="0" @input="sumaFila(item);checkActivityNotNull()" @blur="valueOr0(item)"
                              v-model="item.M"  :class="item.mClass" min="0"
                              dense solo flat background-color="transparent" @keypress="onlyForCurrency($event, item.M)" @focus="item.M = ''">
                </v-text-field>
              </td>
            </template>
            <template v-slot:[`item.X`]="{ item }">
              <td class="td-width">
                <v-subheader>{{ $t('hDays.Wednesday') }}</v-subheader>
                <v-text-field
                    placeholder="0"
                    @input="sumaFila(item);checkActivityNotNull()"
                    @focus="item.X = ''"
                    @keypress="onlyForCurrency($event, item.X)"
                    @blur="valueOr0(item)"
                    v-model="item.X"
                    :class="item.xClass"
                    min="0"
                    dense solo flat background-color="transparent"
                    value="0"
                >
                </v-text-field>
              </td>
            </template>
            <template v-slot:[`item.J`]="{ item }">
              <td class="td-width">
                <v-subheader>{{ $t('hDays.Thursday') }}</v-subheader>
                <v-text-field
                    placeholder="0"
                    @input="sumaFila(item);checkActivityNotNull()"
                    @focus="item.J = ''"
                    @keypress="onlyForCurrency($event, item.J)"
                    @blur="valueOr0(item)"
                    v-model="item.J"
                    :class="item.jClass"
                    min="0"
                    dense solo flat background-color="transparent"
                    value="0"
                    align="center"
                >
                </v-text-field>
              </td>
            </template>
            <template v-slot:[`item.V`]="{ item }">
              <td class="td-width">
                <v-subheader>{{ $t('hDays.Friday') }}</v-subheader>
                <v-text-field
                    placeholder="0"
                    @input="sumaFila(item);checkActivityNotNull()"
                    @focus="item.V = ''"
                    @keypress="onlyForCurrency($event, item.V)"
                    @blur="valueOr0(item)"
                    v-model="item.V"
                    :class="item.vClass"
                    min="0"
                    dense solo flat background-color="transparent"
                    value="0"
                    align="center"
                >
                </v-text-field>
              </td>
            </template>
            <template v-slot:[`item.S`]="{ item }">
              <td :class="isDark ? 'td-dark td-width text-center' : 'td-light td-width text-center'">
                <div class="pa-0">
                  <v-subheader>{{ $t('hDays.Saturday') }}</v-subheader>
                  <v-text-field
                      placeholder="0"
                      @input="sumaFila(item);checkActivityNotNull()"
                      @focus="item.S = ''"
                      @keypress="onlyForCurrency($event, item.S)"
                      @blur="valueOr0(item)"
                      v-model="item.S"
                      :class="item.sClass"
                      min="0"
                      dense solo flat background-color="transparent"
                      value="0"
                  >
                  </v-text-field>
                </div>
              </td>

            </template>
            <template v-slot:[`item.D`]="{ item }">
              <td :class="isDark ? 'td-dark td-width text-center' : 'td-light td-width text-center'">
                <div class="pa-0">
                  <v-subheader>{{ $t('hDays.Sunday') }}</v-subheader>
                  <v-text-field
                      placeholder="0"
                      @input="sumaFila(item);checkActivityNotNull()"
                      @focus="item.D = ''"
                      @keypress="onlyForCurrency($event, item.D)"
                      @blur="valueOr0(item)"
                      v-model="item.D"
                      :class="item.dClass" background-color="transparent"
                      min="0" dense solo flat
                      value="0">
                  </v-text-field>
                </div>
              </td>
            </template>
            <template v-slot:[`item.sumaFila`]="{ item }">
              <td class="td-width text-center">
                <v-subheader style="color: #026FC1; justify-content: center" class="text-uppercase">{{ $t('hTotal') }}</v-subheader>
                <p class="font-weight-bold" v-if="item.sumaFila != 0">{{item.sumaFila}}</p>
                <p v-else>--</p>
              </td>
            </template>
          </v-data-table>
      </template>
      <template v-slot:[`header.dias`]="{ header}">
        <v-row>
          <span> {{header.text}} </span><span style="color: #026FC1; padding-left: 10px">{{getPeriodo()}}</span>
        </v-row>
      </template>
      <template v-slot:[`body.append`]>
        <tr><td style="border: none; height: 20px;"></td></tr>
        <tr :style="{ backgroundColor: totalBackground + '!important'}">
          <td :class="isDark ? 'td-dark-total' : 'td-light-total'"></td><td :class="isDark ? 'td-dark-total' : 'td-light-total'"></td><td :class="isDark ? 'td-dark-total' : 'td-light-total'"></td><td :class="isDark ? 'td-dark-total' : 'td-light-total'">
            <span class="font-weight-bold ml-3">{{ $t('lActivityTotal') }}</span>
          </td>
          <td class="font-weight-bold">
            <v-data-table id="total-day-table" :class="isDark ? 'td-dark-total' : 'td-light-total'" :headers="subheaders" :items="totales" hide-default-footer hide-default-header>
              <template v-slot:[`item.L`]="{ item }">
                <v-text-field v-model="item.L" :class="totalColor(item.L)" readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.M`]="{ item }">
                <v-text-field v-model="item.M" :class="totalColor(item.M)" readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.X`]="{ item }">
                <v-text-field v-model="item.X" :class="totalColor(item.X)" readonly dense solo flat background-color="transparent" >
                </v-text-field>
              </template>
              <template v-slot:[`item.J`]="{ item }">
                <v-text-field v-model="item.J" :class="totalColor(item.J)" readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.V`]="{ item }">
                <v-text-field v-model="item.V" :class="totalColor(item.V)" readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.S`]="{ item }">
                <v-text-field v-model="item.S" :class="totalColor(item.S)" readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.D`]="{ item }">
                <v-text-field v-model="item.D" :class="totalColor(item.D)" readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
              <template v-slot:[`item.sumaFila`]="{ item }">
                <v-text-field v-model="item.sumaFila"  readonly dense solo flat background-color="transparent">
                </v-text-field>
              </template>
            </v-data-table>
          </td>
        </tr>
      </template>

    </v-data-table>

    <v-dialog
        v-model="this.infoHelp"
        width="50%"
        max-height="50%"
        @click:outside="infoHelp = false"
    >
      <info-proyectos-imputacion-actividad></info-proyectos-imputacion-actividad>
    </v-dialog>


    <proyecto-selector
        :dialog-proyecto-selector.sync="dialogProyectoSelector"
        :proyecto-selected.sync="proyectoSelected"
        @cancel="dialogProyectoSelector = false"
        @save="saveProyectoSelector"
        :singleSelection="true"
        class="elevation-2"
    />
  </div>

</template>

<script>
import {proyectoService} from "@/services/proyectos/proyecto.service";
import proyectoSelector from "@/components/ProyectoSelector";
import infoProyectosImputacionActividad from "@/components/InfoProyectosImputacionActividad";
import dialogAvisos from "@/components/Avisos/Dialog";


export default {
  name: "TablaImputacionIas",
  components:{
    proyectoSelector,
    infoProyectosImputacionActividad,
    dialogAvisos
  },
  props:{
    headers:{type:Array,required:true},
    rows:{type:Array,required:true},
    periodoInicial:{type:String},
    periodoFinal:{type:String},
    proyectoOriginal:{type:Object},
    user:{type:Object},
    calendario:{type:Object},
    fechasActual:{type:Array},
    fechasAnterior:{type:Array},
    updateRows:{type:Boolean}
  },
  data() {
    return{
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

      proyectoSelected:null,
      idProyectoInput:'',
      dialogProyectoSelector:false,
      subheaders: [
        { text: this.$t('hDays.Monday'), value: 'L', sortable: false, width: '1%', align: 'center' },
        { text: this.$t('hDays.Tuesday'), value: 'M', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Wednesday'), value: 'X', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Thursday'), value: 'J', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Friday'), value: 'V', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Saturday'), value: 'S', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hDays.Sunday'), value: 'D', sortable: false, width: '%', align: 'center' },
        { text: this.$t('hTotal'), value: 'sumaFila', sortable: false, width: '%', align: 'center' },
      ],
      rowsToDelete:[],

      infoHelp: false, //Modal para v-dialog con la información,
      headersProyecto0:[
        {text: this.$t('lActivityIA')  , value: 'actividad',sortable: false, align: 'left'},
        {text: this.$t('lDescription')  , value: 'descripcion',sortable: false, align: 'left'},
      ],
      itemsProyecto0:[
        {actividad: this.$t('tHolidays'), descripcion: this.$t('lHolidaysDescription')},
        {actividad: this.$t('lOfficialHolidays'), descripcion: this.$t('lOfficialHolidaysDescription')},
        {actividad: this.$t('lDisease'), descripcion: this.$t('lDiseaseDescription')},
        {actividad: this.$t('lRegulatoryPermits'), descripcion: this.$t('lRegulatoryPermitsDescription')},
        {actividad: this.$t('lInternalTraining'), descripcion: this.$t('lInternalTrainingDescription')},
        {actividad: this.$t('lExternalTraining'), descripcion: this.$t('lExternalTrainingDescription')},
        {actividad: this.$t('lMeetingsClientSuplier'), descripcion: this.$t('lMeetingsClientSuplierDescription')},
        {actividad: this.$t('lInternalMeetings'), descripcion: this.$t('lInternalMeetingsDescirption')},
        {actividad: this.$t('lUnitOrganizationPlanning'), descripcion: this.$t('lUnitOrganizationPlanningDescription')},
        {actividad: this.$t('lInformationDocumentationSearch'), descripcion: this.$t('lInformationDocumentationSearchDescription')},
        {actividad: this.$t('lUnassignedTime'), descripcion: this.$t('lUnassignedTimeDescription')},
        {actividad: this.$t('lSelectionInterviews'), descripcion: this.$t('lSelectionInterviewsDescription')},
        {actividad: this.$t('lDaysFS'), descripcion: this.$t('lDaysFSDescription')},
        {actividad: this.$t('lOverexertionDaysCompensation'), descripcion: this.$t('lOverexertionDaysCompensationDescription')},
        {actividad: this.$t('lAdditionalVacationDays'), descripcion: this.$t('lAdditionalVacationDaysDescription')},
        {actividad: this.$t('lAtItPermissions'), descripcion: this.$t('lAtItPermissionsDescription')},
        {actividad: this.$t('lMartenityPaternityPermissions'), descripcion: this.$t('lMartenityPaternityPermissionsDescription')},
        {actividad: this.$t('lMarriagePermit'), descripcion: this.$t('lMarriagePermitDescription')},
        {actividad: this.$t('lManagement'), descripcion: this.$t('lManagement')},
        {actividad: this.$t('lCommercialActivityPresale'), descripcion: this.$t('lCommercialActivityPresaleDescription0')},
      ],
      itemsOtrosProyectos:[
        {actividad: this.$t('lCommercialActivityPresale'), descripcion: this.$t('lCommercialActivityPresaleDescription')},
        {actividad: this.$t('lProjectDevelopment'), descripcion: this.$t('lProjectDevelopmentDescription')},
      ],
    }
  },
  computed:{

    idRows() {
      let newRows = []
      if (this.rows) {
        newRows = this.rows
        newRows.forEach((item, i) => {
          item.subId = i;
        })
      }
      return newRows
    },
    isDark(){
      return this.$vuetify.theme.dark
    },
    totales() {
      return [{
        L:this.sumaColumnaL(this.idRows) || 0,
        M:this.sumaColumnaM(this.idRows) || 0,
        X:this.sumaColumnaX(this.idRows) || 0,
        J:this.sumaColumnaJ(this.idRows) || 0,
        V:this.sumaColumnaV(this.idRows) || 0,
        S:this.sumaColumnaS(this.idRows) || 0,
        D:this.sumaColumnaD(this.idRows) || 0,
        sumaFila: null
      }]
    },
    totalBackground() {
      return !this.isDark ? '#F3F7FBFF' : '#F3F7FB07'
    }
  },
  watch: {
    updateRows: () => {
      this.$emit(this.idRows)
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
    checkActivityNotNull() {
      let isNotNull = true
      let sumaFila = 0
      this.idRows.forEach(row => {
        sumaFila = (parseFloat((row.dias[0].L + "").replace(",",".")) || 0) + (parseFloat((row.dias[0].M + "").replace(",",".")) || 0) + (parseFloat((row.dias[0].X + "").replace(",",".")) || 0) + (parseFloat((row.dias[0].J + "").replace(",",".")) || 0) + (parseFloat((row.dias[0].V + "").replace(",",".")) || 0) + (parseFloat((row.dias[0].S + "").replace(",",".")) || 0) + (parseFloat((row.dias[0].D + "").replace(",",".")) || 0)
        if (row.actividad == null || sumaFila === 0) {
          isNotNull = false
        }
      })
      if (isNotNull && !(this.sumaColumnaL(this.rows) > 24 || this.sumaColumnaM(this.rows) > 24 || this.sumaColumnaX(this.rows) > 24 || this.sumaColumnaJ(this.rows) > 24 ||
      this.sumaColumnaV(this.rows) > 24 || this.sumaColumnaS(this.rows) > 24 || this.sumaColumnaD(this.rows) > 24)) {
        this.$emit("save-button", false)
      }
      return isNotNull
    },
    getPeriodo(){
      if(this.periodoFinal !=null && this.periodoInicial!=null){
        return '(' +this.periodoInicial.split('-').reverse().join('.') + ' - '
            + this.periodoFinal.split('-').reverse().join('.') +')'
      }
    },
    //Selectores de proyectos
    setIdProyectoInput(id) {
      this.idProyectoInput = id
    },
    setProjectTextField(item) {
      if (item.idProyecto.toString() === "0") {
        this.rows.splice(
            this.rows.indexOf(item),
            1,
            this.addDefaultDayTime({...this.proyectoOriginal}, true, true)
        );
        return
      }
      proyectoService.retrieveProjectInfo(item.idProyecto).then(
          (result) => {
            if (result.data) {
              result.data.proyecto.equiposTrabajo = result.data.equiposTrabajo;
              result.data.proyecto.actividad = this.proyectoOriginal.activities[2];
              result.data.proyecto.activities = [this.proyectoOriginal.activities[2]];
              if (result.data.proyecto.idCiaRT === this.user.idCiaEmpleado) {
                result.data.proyecto.idEstado = 3;
              } else {
                result.data.proyecto.idEstado = 2;
              }
              this.rows.splice(
                  this.rows.indexOf(item),
                  1,
                  this.addDefaultDayTime(result.data.proyecto, true, true)
              );
            } else {
              result.data.proyecto.idEstado = 2
              item.idProyecto = this.idProyectoInput
            }
          }, (reason) => {
            console.log(reason)
            this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('tErrorProject') + item.idProyecto + this.$t('tErrordoesNotExistOrNotFound'), false, false)
            item.idProyecto = this.idProyectoInput
          })
    },
    saveProyectoSelector(item) {
      this.dialogProyectoSelector=false
      let proyecto = {}
      proyectoService.retrieveProjectInfoIA(item[0].idProyecto).then((result) => {
        if (result.data.idProyecto === 0) {
          proyecto.actividad = null
          proyecto.activities = this.proyectoOriginal.activities
        }
        else {
          proyecto.actividad = this.proyectoOriginal.activities[2]
          proyecto.activities = [this.proyectoOriginal.activities[2]]
        }
          proyecto.nombre=result.data.nombre
          proyecto.idProyecto=result.data.idProyecto
          proyecto.idProyectoPadre=result.data.idProyectoPadre
          proyecto.fechaFin=result.data.fechaFin
          proyecto.fechaGarantia=result.data.fechaGarantia
          proyecto.fechaInicio=result.data.fechaInicio
          proyecto.idCiaRC=result.data.idCiaRC
          proyecto.idCiaRT=result.data.idCiaRT
          proyecto.idCliente=result.data.idCliente
          proyecto.idEstadoProyecto=result.data.idEstadoProyecto
        if (result.data.idCiaRT === this.user.idCiaEmpleado) {
          proyecto.idEstado = 3
        } else {
          proyecto.idEstado = 2
        }
        this.rows.splice(this.rows.indexOf(this.proyectoSelected), 1, this.addDefaultDayTime(proyecto, true, true))
      }).catch(error => {
        console.log(error)
        this.gestionAvisos('error',this.$t('e1101'),this.$t('e1103'), false, false)
      })
    },
    openProyectoSelector(item) {
      this.proyectoSelected = item
      this.dialogProyectoSelector = true
    },
    activitiesDisabled(item) {
      return item.idTipoActividad === 1 || item.idTipoActividad === 2 || item.idTipoActividad === 13
    },
    sumaFila(item) {
      item.sumaFila = (parseFloat((item.L).toString().replace(",", ".")) + parseFloat((item.M).toString().replace(",", ".")) + parseFloat((item.X).toString().replace(",", ".")) + parseFloat((item.J).toString().replace(",", ".")) + parseFloat((item.V).toString().replace(",", "."))
          + parseFloat((item.S).toString().replace(",", ".")) + parseFloat((item.D).toString().replace(",", ".")))
      item.sumaFila = (+Number(item.sumaFila).toFixed(2)).toString().replace(".", ",")
      this.$forceUpdate();
      if (parseInt(item.sumaFila) === 0) {
        this.$emit("save-button", true)
      }
      else if (parseFloat((this.totales[0].L).replace(",",".")) > 24 || parseFloat((this.totales[0].M).replace(",",".")) > 24 ||
          parseFloat((this.totales[0].X).replace(",",".")) > 24 || parseFloat((this.totales[0].J).replace(",",".")) > 24 ||
          parseFloat((this.totales[0].V).replace(",",".")) > 24 || parseFloat((this.totales[0].S).replace(",",".")) > 24 ||
          parseFloat((this.totales[0].D).replace(",",".")) > 24 || !this.checkActivityNotNull()) {
        this.$emit("save-button", true)
      }
      else {
        this.$emit("save-button", false)
      }
      this.$emit("rows-beginning", this.idRows)
      return item.sumaFila
    },
    sumaColumnaL (items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].L === null) {
          item.dias[0].L = 0
        }
        suma += parseFloat(item.dias[0].L.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaM (items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].M === null) {
          item.dias[0].M = 0
        }
        suma += parseFloat(item.dias[0].M.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaX (items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].X === null) {
          item.dias[0].X = 0
        }
        suma += parseFloat(item.dias[0].X.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaJ (items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].J === null) {
          item.dias[0].J = 0
        }
        suma += parseFloat(item.dias[0].J.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaV (items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].V === null) {
          item.dias[0].V = 0
        }
        suma += parseFloat(item.dias[0].V.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaS (items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].S === null) {
          item.dias[0].S = 0
        }
        suma += parseFloat(item.dias[0].S.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaD (items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].D === null) {
          item.dias[0].D = 0
        }
        suma += parseFloat(item.dias[0].D.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    sumaColumnaT (items) {
      let suma = 0
      items.forEach(item => {
        if (item.dias[0].sumaFila === null) {
          item.dias[0].sumaFila = 0
        }
        suma += parseFloat(item.dias[0].sumaFila.toString().replace(",",".")) || 0
      })
      return (+suma.toFixed(2)).toString().replace(".",",")
    },
    //borra fila
    deleteRows(){
      let rowsToDeleteIndex = []
      for(let i in this.rowsToDelete){
        rowsToDeleteIndex.push(this.rowsToDelete[i].subId)
      }
      this.$emit('delete-rows',rowsToDeleteIndex)
    },
    onlyForCurrency($event, item) {
      let keyCode = ($event.keyCode ? $event.keyCode : $event.which);

      // 44 coma
      // 46 punto
      if ((keyCode < 48 || keyCode > 57) && ((keyCode !== 44 && keyCode !== 46) || (item + "").indexOf(',') !== -1 || (item + "").indexOf('.') !== -1)) {
        $event.preventDefault();
      }

      else if (item != null && (((item + "").indexOf(",") > -1 && ((item + "").split(',')[1].length > 1)) ||
          ((item + "").indexOf(".") > -1 && ((item + "").split('.')[1].length > 1)))) {
        $event.preventDefault();
      }

      else if (!((item + "").includes(",") && (item + "").includes(".")) && (parseFloat(item + $event.key) >= 100)) {
        $event.preventDefault();
      }

      else if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 4)) {
        $event.preventDefault();
      }
    },

    valueOr0(item) {
      item.L = item.L || 0
      if (parseFloat(item.L) > 24) item.L = 24
      else if (item.L === "." || item.L === ",") item.L = 0
      else item.L = Number(item.L.toString().replace(",", ".")).toString().replace(".", ",")
      item.M = item.M || 0
      if (parseFloat(item.M) > 24) item.M = 24
      else if (item.M === "." || item.M === ",") item.M = 0
      else item.M = Number(item.M.toString().replace(",", ".")).toString().replace(".", ",")
      item.X = item.X || 0
      if (parseFloat(item.X) > 24) item.X = 24
      else if (item.X === "." || item.X === ",") item.X = 0
      else item.X = Number(item.X.toString().replace(",", ".")).toString().replace(".", ",")
      item.J = item.J || 0
      if (parseFloat(item.J) > 24) item.J = 24
      else if (item.J === "." || item.J === ",") item.J = 0
      else item.J = Number(item.J.toString().replace(",", ".")).toString().replace(".", ",")
      item.V = item.V || 0
      if (parseFloat(item.V) > 24) item.V = 24
      else if (item.V === "." || item.V === ",") item.V = 0
      else item.V = Number(item.V.toString().replace(",", ".")).toString().replace(".", ",")
      item.S = item.S || 0
      if (parseFloat(item.S) > 24) item.S = 24
      else if (item.S === "." || item.S === ",") item.S = 0
      else item.S = Number(item.S.toString().replace(",", ".")).toString().replace(".", ",")
      item.D = item.D || 0
      if (parseFloat(item.D) > 24) item.D = 24
      else if (item.D === "." || item.D === ",") item.D = 0
      else item.D = Number(item.D.toString().replace(",", ".")).toString().replace(".", ",")
      this.sumaFila(item)
      this.$forceUpdate()
    },
    totalColor(num) {
      return parseFloat(num.toString().replace(",", ".")) > 24.0 
        ? 'warnColor'
        : ''
    },
    addDefaultDayTime(item, horasDefault, actual) {
        let horas = []
        let fechas = []
        let dias= {}
        if (actual) {fechas = this.fechasActual}
        else {fechas = this.fechasAnterior}
        this.calendario.data.forEach(element => {
          let index = fechas.indexOf(element.fechaCalendario)
          if (index != -1) {
            if (element.idTipoDia === null) {
              horas[index] = 0
            } else {
              horas[index] = element.tipoJornada.horas
            }
          }
        })
        if (!horasDefault) {
          dias.L = Number(horas[0]).toString().replace(".",",")
          dias.M = Number(horas[1]).toString().replace(".",",")
          dias.X = Number(horas[2]).toString().replace(".",",")
          dias.J = Number(horas[3]).toString().replace(".",",")
          dias.V = Number(horas[4]).toString().replace(".",",")
          dias.S = Number(horas[5]).toString().replace(".",",")
          dias.D = Number(horas[6]).toString().replace(".",",")
        }
        else {
          dias.L = 0
          dias.M = 0
          dias.X = 0
          dias.J = 0
          dias.V = 0
          dias.S = 0
          dias.D = 0
        }
        item.dias = dias
        dias.sumaFila=this.sumaFila(item.dias)
        item.dias = dias
        item.dias=[item.dias]
        return item
    },
  },
}
</script>

<style>
.v-text-field.v-input--dense:not(.v-text-field--outlined) input {
  padding: 0px 0 2px;
}
.v-text-field input {
  flex: 1 1 auto;
  line-height: 20px;
  padding-top: 15px;
  max-width: 100%;
  min-width: 0;
  width: 100%;
}
.warnColor input{
  color: #dd5555 !important;
}

</style>