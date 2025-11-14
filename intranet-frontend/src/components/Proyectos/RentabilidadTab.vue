<template>
  <div class="mb-16">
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
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
    />
    <v-card id="rentabilidad-tab" color="background3" flat class="pa-4">
      <v-row class="mx-3 my-6"><h3>{{ $t('tCostEffectivenessState') }}</h3></v-row>
      <v-row id="rentabilidad-estados">
        <v-col xs="12" sm="6" md="auto" class="px-6 custom-width">
          <v-text-field
              class="boldCell"
              v-model="estadosRentabilidadInit.valorOferta"
              outlined
              :disabled="campoDeshabilitadoValorOferta || (isTam && !userRoles.includes('ROLE_ADMIN'))"
              :label="$t('lOfferValue')"
              :readonly="!['ROLE_ADMIN', 'ROLE_JEFE_PROYECTO', 'ROLE_RESP_COMERCIAL', 'ROLE_DIRECTOR'].some(role => userRoles.includes(role))"
              append-icon="mdi-currency-eur"
              @focus="estadosRentabilidadInit.valorOferta/*=stringToNumber(estadosRentabilidadInit.valorOferta)*/"
              :value="estadosRentabilidadInit.valorOferta/*formattedValorOferta ? numberToStringValorOferta(formattedValorOferta) : ''*/"
              @keypress="onlyForCurrencyMenos($event, estadosRentabilidadInit.valorOferta)"
              @input="updateDistribucion(), updateAllMargenes(), updatePorcentajes(), updateTotals()"
          />
        </v-col>

        <v-col xs="12" sm="6" md="auto" class="px-6 custom-width">
          <v-text-field
              type="number"
              class="boldCell"
              v-model="estadosRentabilidadInit.rentabilidadInicial"
              outlined
              append-icon="mdi-percent"
              :label="$t('lCostEffectivenessInitial')"
              :disabled = "campoDeshabilitadoRentIni || (isTam && !userRoles.includes('ROLE_ADMIN'))"
              @input="actualizarRentabilidadMinimaObjetivo(estadosRentabilidadInit.rentabilidadInicial)"
              filled
              flat
          />
        </v-col>

        <v-col xs="12" sm="6" md="auto" class="px-6 custom-width" v-if="userRoles.includes('ROLE_ADMIN') || 
          (userRoles.includes('ROLE_DIRECTOR') && esDirectorAutorizado)">
          <v-text-field
              type="number"
              class="boldCell"
              v-model="estadosRentabilidadInit.rentabilidadMinimaObjetivo"
              :label="$t('lCostEffectivenessMinimumTarget')"
              readonly
              outlined
              append-icon="mdi-percent"
              filled
              flat
          />
        </v-col>

        <v-col xs="12" sm="6" md="auto" class="px-6 custom-width">
          <v-text-field 
              type="number"
              :class="{ 'boldCell':true, [finFinalStatus]:true, 'oversize': true}"
              v-model="estadosRentabilidadInit.rentabilidadFechaFinGarantia"
              :label="$t('lCostEffectivenessDateEnd')"
              readonly
              outlined
              append-icon="mdi-percent"
              filled
              flat
          />
        </v-col>

        <v-col xs="12" sm="6" md="auto" class="px-6 custom-width">
          <v-text-field v-if="proyecto.proyecto.fechaGarantia"
              type="number"
              :class="{ 'boldCell':true, [finFinalStatus]:true, 'oversize': true}"              
              v-model="estadosRentabilidadInit.rentabilidadFechaFin"
              :label="$t('lCostEffectivenessDateEndGaranty')"
              readonly
              outlined
              append-icon="mdi-percent"
              filled
              flat
          />
        </v-col>
      </v-row>

      <componente-tabla ref="componenteTabla" class="mb-8" 
        :default-items-per-page="itemsPerPage" :flag-historico-rentabilidad="true" :elements="rentabilidadItems" 
        :headers="rentabilidadHeaders" :flag-title-rent-history="true" 
        :card-title="this.$t('lRentabilityHistory')" :pageProp="page" :pageCountProp="pageCount" v-show="!historicoVacio">
      </componente-tabla>


      <v-row v-if="proyecto.proyecto.idEstadoProyecto == 6" class="px-12">
        <v-col cols="12" md="2" class="px-6" >
        <v-btn
              left
              class="mr-3"
              color="primary"
              @click="moreBudgetBtn()"
          >
            {{ $t('bMoreBudget') }}
          </v-btn>
        </v-col>
      <v-col v-if="showMoreBudgetOptions" cols="12" md="2" class="px-6"></v-col>
        <v-col  v-if="showMoreBudgetOptions" cols ="12"  md="2" class="px-6" >
          <v-text-field
             class="text-field-class"
            v-model="moreBudget.presupuesto"
            outlined
            :label="$t('lBudget')"
            append-icon="mdi-currency-eur"
          />
        </v-col>
        <v-col  v-if="showMoreBudgetOptions" cols="12"  md="2" class="px-6" >
          <v-menu
            class="px-4 ma-4"
            ref="fechaGarantia"
            v-model="moreBudget.fechaFinDialog"
            :close-on-content-click="false"
            :nude-right="40"
            transition="scale-transition"
            offset-y
            min-width="350px"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field
                outlined
                class="text-field-class"
                :value="setSeparatorToDatePickerDays(moreBudget.fechaFin)"
                :label="$t('lEndDate')"
                persistent-hint
                append-icon="mdi-calendar-month-outline"
                @click:append="on.click"
                readonly
                v-bind="attrs"
                v-on="on"
              ></v-text-field>
            </template>
              <v-date-picker
                v-model="moreBudget.fechaFin"
                locale="es-ES"
                @input="moreBudget.fechaFinDialog = false"
                :min="proyecto.proyecto.fechaInicio === null? now:proyecto.proyecto.fechaInicio"
                width="350px"
                first-day-of-week="1"
              ></v-date-picker>
          </v-menu>
        </v-col>
        <v-col cols="12"  md="2"  v-if="showMoreBudgetOptions"  class="px-6" >
          <v-btn
              left
              class="mr-3"
              color="primary"
              @click="checkBudget()"
          >
            {{ $t('bAccept') }}
          </v-btn>
        </v-col>
  
        
      </v-row>
      <v-row class="mx-3 my-3"><h3 class="mt-6">{{ $t('tEjecutionData') }}</h3></v-row>
      
      <v-col>            
            <span>Cálculos actualizados diariamente a las 08:00h (con los valores de las IAs)
                                     o cuando existan cambios en la planificación del proyecto (demora de unos 5 min).</span>
      </v-col>

      <v-row id="rentabilidad-tabla-ejecucion" class="d-flex justify-center">
        <v-data-table
            :key="tablaEjecuciones"
            :headers="headersEjecucion"
            :items="itemsEjecucion"
            :hide-default-footer="true"
            disable-pagination
            disable-sort
            :class="{ rentabilidadTable: true, scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark}"
        >
          <template v-slot:body="{ items, headers }">
            <tbody>
              <tr v-for="(item, idx) in items" :key="idx">
                <td v-for="(header, key) in headers" :key="key" >
                  <div class="d-flex align-center" >
                    <v-tooltip content-class="custom-tooltip" bottom v-if="((idx>=2 && idx<=18)) && key===0">
                      <template v-slot:activator="{ on }">
                        <v-btn tile fab small elevation="0" v-on="on" style="display: flex; background-color: transparent; align-items: center;">
                          <v-icon small style="vertical-align: margin-right:4px;">mdi-help-circle</v-icon>
                        </v-btn>
                      </template>
                      <span v-if="idx >= 2">{{ costeHora(idx) }}</span>
                    </v-tooltip>
                  </div>
                  <v-text-field
                      :rules="[ruleCell(item[header.value].cellValue)]"
                      :key="idx == 1 ? key + textFieldKey : ''"
                      :readonly="header.value == 'total' || item.idRow == 14 || item.idRow == 12 || itemFijo(item[header.value].cellValue)"
                      v-model="item[header.value].cellValue"
                      :outlined="isOutlined(header)"
                      :class="{ boldCell: !isOutlined(header)}"
                      :solo="!isOutlined(header)"
                      :disabled= "/*isMonthPast(header.value) ||*/ true /*== 16 || item.idRow == 15*/"
                      @keypress="onlyForCurrencyMenos($event, item[header.value].cellValue)"
                      flat
                      dense
                      :suffix="getSuffix(item, header)"
                      @focus="item[header.value].cellValue=proveDataStringToNumber(item[header.value].cellValue)"
                      @blur="item[header.value].isEditable ? (item[header.value].cellValue = numberToString(item[header.value].cellValue)) : item[header.value].cellValue = numberToString(item[header.value].cellValue)"
                      @input="updateTable(item, header)"
                  >
                  </v-text-field>
                </td>
              </tr>
            </tbody>
          </template>
        </v-data-table>
      </v-row>
    </v-card>
  </div>
</template>
<script>


import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
import {tipoRentabilidadService} from "@/services/mantenimiento/tiposRentabilidad.service";
import numberHandlers from "@/mixins/numberHandlers";
import dialogAvisos from "@/components/Avisos/Dialog"
import LoadSpinner from "@/components/LoadSpinner";
import {proyectoService} from '@/services/proyectos/proyecto.service'
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteTabla from "@/components/ComponenteTabla";


export default {
  name: 'RentabilidadTab',
  components: {
    LoadSpinner,
    ComponenteTabla,
    dialogAvisos
  },
  mixins: [numberHandlers, dateFormatting],
  props: {
    proyecto: Object
  },
  data() {
    return {
      //Avisos
      historicoVacio: true,
      unidadesDirector: [],
      permisoRentDirector: true,
      idDelProyecto: null,
      textFieldKey : 0,
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      isTam: false,

      tiposRentabilidad: [],
      costesHora: [],
      estadoRentabilidad: {},
      ejecuciones: null,
      showRentFechaFin: false,

      rentabilidadHeaders: [
        { text: "Valor de Oferta", value: 'valorOferta' },
        { text: "Rentabilidad Inicial", value: 'rentabilidadInicial' },
        { text: "Autor Modificación", value: 'idCiaUsuarioModi' },
        { text: "Fecha de Modificación", value: 'fechaModi' },
      ],
      rentabilidadItems: [],
      page: 1,
      pageCount: 0,
      itemsPerPage: 5,

      itemsRentabilidad: [
        'Grado de avance',
        'Distribución de ingresos',
        'Horas Technical Lead',
        'Horas PL',
        'Horas otros',
        'Horas Lead Developer',
        'Horas Developer',
        'Horas Designer',
        'Horas Cybersecurity Technician',
        'Horas Cybersecurity Technical Expert',
        'Horas Cybersecurity Engineer',
        'Horas Cybersecurity Analyst',
        'Horas Becario',
        'Horas Asistente de Marketing y Comunicación',
        'Horas Analista Senior de Inteligencia',
        'Horas Analista Junior de Inteligencia',
        'Horas Analista Junior de Datos',
        'Horas Analista de Inteligencia', 
        'Horas Analista de Datos',   
        'Horas total',        
        'Otros costes',
        'Coste total',
        'Margen bruto',
        '% Rentabilidad',
      ],

      headersEjecucion: [],
      itemsEjecucion: [{ showTooltip: false }],
      progressValue: 0,
      loading: true,

      puestos: [],

      message: "",
      dialogLoadSpinner: false,
      masPresupuesto: false,
      showMoreBudget: false,
      showMoreBudgetOptions: false,
      moreBudget: {
        presupuesto: null,
        fechaFin: null,
        fechaFinDialog: null,
      },
      user: null,
      userRoles: [],

      estadosRentabilidadInit: {
        valorOferta: 0,
        rentabilidadInicial: 0,
        rentabilidadMinimaObjetivo: 0,
        rentabilidadActualFinal: 0,
        rentabilidadFechaFin: 0,
        rentabilidadFechaFinGarantia: 0
      },

      tablaEjecuciones: 0,
    };
  },
  computed: {

    /******************************************************************************
     * Modificación: para el Valor de Oferta y Rent. Ini. se han modificado las   *
     * condiciones para deshabilitar las cajas. Ahora se quiere que si se es      *
     * Admin con estado Propuesta, Acuerdo o Pedido, se habiliten, sin Admin con  *
     * solo estado Propuesta también.                                             *
     ******************************************************************************/

    esDirectorAutorizado() {
      return (
        this.userRoles.includes('ROLE_DIRECTOR') &&
        this.permisoRentDirector &&
        this.unidadesDirector.includes(this.proyecto.proyecto.idUnidadEjecucion)
      );
    },

     campoDeshabilitadoValorOferta(){
      return !(
        ((this.proyecto.proyecto.idEstadoProyecto === 3) && this.permisoRentDirector) ||
        ([4, 6].includes(this.proyecto.proyecto.idEstadoProyecto) && (this.userRoles.includes('ROLE_ADMIN') ||
        this.esDirectorAutorizado))
      );
     },
     campoDeshabilitadoRentIni(){
      return !(
        ((this.proyecto.proyecto.idEstadoProyecto === 3) && this.permisoRentDirector) ||
        ([4, 6].includes(this.proyecto.proyecto.idEstadoProyecto) && (this.userRoles.includes('ROLE_ADMIN') ||
        this.esDirectorAutorizado))
      );
     },
    formattedValorOferta: {
        get() 
        {
            return this.estadosRentabilidadInit.valorOferta.toString();
        },
        set(value) 
        {            
          //this.estadosRentabilidadInit.valorOferta = parseFloat(value);      
          const valueWithDot = value.replace(',', '.'); // Primero se reemplaza la coma por punto...          
            
            this.estadosRentabilidadInit.valorOferta = parseFloat(valueWithDot); //...se asigna el valor como float...            
            
            if (isNaN(this.estadosRentabilidadInit.valorOferta)) //...y se comprueaba que no tenga una conversión incorrecta.
            {
                this.estadosRentabilidadInit.valorOferta = 0;
            }        
        }
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    isAvanceOver100() {
      return this.itemsEjecucion[0].total.cellValue !== 100;
    },

    actualFinalStatus() {
      if (
        this.estadosRentabilidadInit.rentabilidadActualFinal <=
        this.estadosRentabilidadInit.rentabilidadInicial -
          this.estadosRentabilidadInit.rentabilidadInicial * 0.2
      )
        return "dangerColor";
      else if (
        this.estadosRentabilidadInit.rentabilidadActualFinal <=
        this.estadosRentabilidadInit.rentabilidadInicial -
          this.estadosRentabilidadInit.rentabilidadInicial * 0.1
      )
        return "warnColor";
      else return "successColor";
    },
    finFinalStatus() {
      if (
        this.estadosRentabilidadInit.rentabilidadFechaFin <=
        this.estadosRentabilidadInit.rentabilidadInicial -
          this.estadosRentabilidadInit.rentabilidadInicial * 0.2
      )
        return "dangerColor";
      else if (
        this.estadosRentabilidadInit.rentabilidadFechaFin <=
        this.estadosRentabilidadInit.rentabilidadInicial -
          this.estadosRentabilidadInit.rentabilidadInicial * 0.1
      )
        return "warnColor";
      else return "successColor";
    },
  },
  watch: {
    estadosRentabilidadInit: {
      handler(val) {
        Object.assign(this.estadoRentabilidad, val);
      },
      deep: true,
    },
  },
  methods: {
    numberToStringValorOferta(num) {
      
      num = num ? num.toString() : ''; //Se convierte el número a String para que no haya valores indefinidos o nulos...      
      
      let [entero, decimal] = num.split('.'); //...se divide el número en entero y decimal...
      decimal = decimal ? ',' + decimal : ''; //...se asegura de que el decimal use coma...
      
      let regex = /(\d+)(\d{3})/; //...se añaden puntos como separadores de miles en el número entero.
      while (regex.test(entero)) 
      {
        entero = entero.replace(regex, '$1.' + '$2');
      }

      return entero + decimal;
    },
    onFocus() {        
      if (this.estadosRentabilidadInit.valorOferta === 0) //Se convierte el valor de String a número cuando se hace foco...
      {
          this.estadosRentabilidadInit.valorOferta = 0;
      } 
      else
      {
          this.estadosRentabilidadInit.valorOferta = parseFloat(this.estadosRentabilidadInit.valorOferta);
      }
    },
    onBlur() {        
        if (isNaN(this.estadosRentabilidadInit.valorOferta) || this.estadosRentabilidadInit.valorOferta === null)
        {
            this.estadosRentabilidadInit.valorOferta = 0; //El valor será cero si es NaN o null.
        }
        this.estadosRentabilidadInit.valorOferta = this.estadosRentabilidadInit.valorOferta || 0; //En caso de que sea NaN, se asigna cero.
    },
    labelWidth(label) {
      const text = this.$t(label);
      const canvas = document.createElement('canvas');
      const context = canvas.getContext('2d');
      context.font = '16px Roboto';
      const textWidth = context.measureText(text).width;
      return textWidth;
    },
	  moreBudgetBtn(){
		  this.showMoreBudgetOptions = !this.showMoreBudgetOptions
		  if(this.showMoreBudgetOptions===true){
			  this.gestionAvisos('warning',this.$t("tInfoAlert"), this.$t("Si añade presupuesto al proyecto, tendrá que añadir los nuevos documentos de Oferta y Pedido"), false, false)
		  }
		  this.$emit('showMoreBudget', this.showMoreBudgetOptions)
	  },
    ruleCell(cellValue){
      if(this.itemsRentabilidad.includes(cellValue) ){
          return true
      }
      else{
        let decimalRule = new RegExp("^(-)?([0-9]+)?([,][0-9]{1,2})?$"); // ---> No permite el punto para los decimales, solo la coma.
        let decimal = decimalRule.test(cellValue)

        if(decimal){
          return true
        }
        else{
          return this.$t('lNumeric')
        }
      }
    },
    itemFijo(cellValue){
      if(this.itemsRentabilidad.includes(cellValue) ){
          return true
      }
      else{
          return false
      }
    },
    proveDataStringToNumber(data) {
      let stringAux = data;
      let stringNumber = this.stringToNumber(data);
      if (!isNaN(stringNumber)) {
        return stringNumber;
      } else {
        return stringAux;
      }
    },
    activarSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false;
    },
    onlyForCurrency($event, item) {       
        let value = item + "";  //Conversión a String...
        
        if (value.includes(",") || value.includes(".")) //...si ya hay un punto o coma, se comprueban los decimales...
        {
                                                    //Se cuentan cuántos decimales hay...
            let decimals = value.split(/[.,]/)[1]; //...y se captura la parte decimal...
            
            if (decimals && decimals.length >= 2) //...si ya tiene dos o más decimales, se previene la entrada de más.
            {
                $event.preventDefault();
            }
        }

        //NOTA: Limitar la longitud total del número (si es necesario, se puede ajustar este valor)
        if (value.length > 10) 
        {
            $event.preventDefault();
        }
    },
    onlyForCurrencyMenos($event, item) {
      if ((item + "").includes(",") && (item.toString().split(",")[1] && item.toString().split(",")[1].length >= 2)) {
        $event.preventDefault();
      }

      //Se verifica si se introduce el punto...
      if ($event.key === '.') {
        $event.preventDefault();  //...y si es así, se bloquea la entrada.
      }
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;

      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    getSuffix(item, header) {
      if (
        header.value !== "name" &&
        item[header.value].cellValue !== "" &&
        (item.name.cellValue === "Distribución de ingresos" ||
          item.name.cellValue === "Otros costes" ||
          item.name.cellValue === "Coste total" /*||
          item.name.cellValue === "Margen bruto"*/)
      )
        return "€";
      else if (
        header.value !== "name" &&
        item[header.value].cellValue !== "" &&
        (/*item.name.cellValue === "% Rentabilidad" ||*/
          item.name.cellValue === "Grado de avance")
      )
        return "%";
      else return null;
    },
    roundDecimals(number) {
      if (!isNaN(number) && number % 1 !== 0) {
        number = number.toFixed(2);
      }
      return number;
    },
    /**
     * Maps
     */
    mapHeadersEjecucion() {
      this.headersEjecucion.push({
        text: "",
        value: "name",
        class: "header-description",
        width: "370px",
      });
      let headerTotales = {
        text: "Total Proyecto",
        value: "total",
        width: "180",
      };
      let monthNames = [
        "ene.",
        "feb.",
        "mar.",
        "abr.",
        "may.",
        "jun.",
        "jul.",
        "ago.",
        "sep.",
        "oct.",
        "nov.",
        "dic.",
      ];
      let headerNames = Object.keys(this.ejecuciones)
        .map((month) => new Date(month))
        .sort((a, b) => a - b);
      for (let name of headerNames) {
        let header = {
          text: name.getFullYear() + " " + monthNames[name.getMonth()],
          value: name.getFullYear() + "-" + name.getMonth(),
          width: "140",
          align: "right",
        };
        this.headersEjecucion.push(header);
      }
      this.headersEjecucion.push(headerTotales);
    },
    mapItemsEjecucion() {
      let items = [];
      const tipos = this.tiposRentabilidad
        .sort((a, b) => (a.prioridad > b.prioridad ? 1 : -1))
        .map((x) => x.descripcion);

      /*****************************************************************
       * Modificación: se añade una ordenación para los                *
       * costes por hora ordenados por su prioridad                    *
       * igual que aparecen en la tabla CT_TIPOS_CALCULO_RENTABILIDAD. *
       *****************************************************************/

      const costesHoraOrdenados = this.tiposRentabilidad
      .sort((c, d) => (c.prioridad > d.prioridad ? 1 : -1))
      .map((y) => y.costeHora);
      this.costesHora = costesHoraOrdenados;
      for (let tipo of tipos) {
        if(tipo != "Margen bruto" && tipo != "% Rentabilidad"){
          items.push({
            idRow: tipos.indexOf(tipo) + 1,
            name: {
              cellValue: tipo,
              id: null,
              isEditable: false,
            },
          });
       }
      }
      for (let month in this.ejecuciones) {
        for (let cell of this.ejecuciones[month]) {
          for (let row of items) {
            if (row.name.cellValue === cell.descripcion) {
              let isEditable = cell.editable;
              if (cell.descripcion === "Grado de avance") {
                isEditable =
                  this.proyecto.proyecto.idEstadoProyecto === 7 ? false : true;
              }
              if(cell.descripcion != "Margen bruto" && cell.descripcion != "% Rentabilidad"){
                const date = new Date(month);
                items[items.indexOf(row)][
                  date.getFullYear() + "-" + date.getMonth()
                ] = {
                  cellValue: cell.valor
                    ? this.numberToString(this.roundDecimals(+cell.valor))
                    : 0,
                  id: +cell.idEjecucion,
                  isEditable: isEditable,
                  idTipoCalculoRentabilidad: cell.idTipoCalculoRentabilidad,
                };
              }
            }
          }
        }
      }
      for (let tipo of tipos) {
        for (let row of items) {
          if (row.name.cellValue === tipo) {
            if(tipo != "Margen bruto" &&  tipo != "% Rentabilidad"){
              items[items.indexOf(row)].total = {
                cellValue: this.roundDecimals(+row.cellValue),
                id: +row.idEjecucion,
                isEditable: false,
              };
           }
          }
        }
      }
      items[19].name.cellValue = "Horas Imputadas Totales ";
      this.itemsEjecucion = items;
    },
    /**
     * Cell configuration
     */
    isOutlined(header) {
      return header.value !== "name" && header.value !== "total";
    },
    getInputType(header) {
      if (header.value === "name") return "text";
      else return "number";
    },
    /**
     * Updates
     */
    updateTable(item, header) {
      for (let month in this.ejecuciones) {
        for (let cell of this.ejecuciones[month]) {
          if (cell.idEjecucion === item[header.value].id && cell.editable)
            cell.valor = this.numberToString(this.stringToNumber(item[header.value].cellValue));
        }
      }

      // actualización de los valores computados tras cambio
      this.updateGradoAvance();
      this.updateDistribucion();
      this.updateHoras(header);
      this.updateCostes(header);
      this.updateMargenes(header);
      this.updatePorcentajeRentabilidad(header);
      // ...para actualizar el último
      this.updateTotals();
    },
    updatePorcentajeRentabilidad(header) {
      if (this.itemsEjecucion.length > 0) {
        if (!isNaN(this.stringToNumber(this.itemsEjecucion[14][header.value].cellValue)) && this.itemsEjecucion[15][header.value].cellValue !== "") {
          if(this.stringToNumber(this.itemsEjecucion[1][header.value].cellValue) ===0 ){
              this.itemsEjecucion[15][header.value].cellValue=0
          }else{
            this.itemsEjecucion[15][header.value].cellValue = this.roundDecimals(
            (this.stringToNumber(this.itemsEjecucion[14][header.value].cellValue) / this.stringToNumber(this.itemsEjecucion[1][header.value].cellValue)) * 100)
          }
        }
      }
   
      
    },
    updateDistribucion() {
      for (let month in this.ejecuciones) {
        if (month !== "Total Proyecto") {
          const date = new Date(month);
          if (
            this.itemsEjecucion[1][date.getFullYear() + "-" + date.getMonth()]
              .cellValue !== ""
          ) {
            this.itemsEjecucion[1][
              date.getFullYear() + "-" + date.getMonth()
            ].cellValue = this.numberToString(
              ((this.stringToNumber(this.estadosRentabilidadInit.valorOferta) *
                this.stringToNumber(this.itemsEjecucion[0][
                  date.getFullYear() + "-" + date.getMonth()
                ].cellValue)) /
                100).toFixed(2)
            );
          }
        }
      }
      this.textFieldKey++;
    },
    updateGradoAvance() {
      for (let month in this.ejecuciones) {
        if (month !== "Total Proyecto") {
          const date = new Date(month);
          this.itemsEjecucion[1][
            date.getFullYear() + "-" + date.getMonth()
          ].cellValue = this.itemsEjecucion[0].cellValue;
          this.ejecuciones[month][0].valor = this.stringToNumber(
            this.itemsEjecucion[0][date.getFullYear() + "-" + date.getMonth()]
              .cellValue
          );
          this.ejecuciones[month][0].editable = true;
        }
      }
    },
    updateHoras(header) {
      if (this.itemsEjecucion.length > 0) {
        let totalSum = 0;
        for (let item of this.itemsEjecucion) {
          if (item.idRow >= 3 && item.idRow <= 11) {
            let value = null;
            if (!isNaN(this.stringToNumber(item[header.value].cellValue))) {
              value = this.stringToNumber(item[header.value].cellValue);
            }
            totalSum += +value;
          }
        }
        if (totalSum !== 0) {
          this.itemsEjecucion[11][header.value].cellValue = this.roundDecimals(
            +totalSum
          );
          this.itemsEjecucion[11][header.value].cellValue = this.numberToString(
            this.itemsEjecucion[11][header.value].cellValue
          );
        }
      }
    },
    updateCostes(header) {
      if (this.itemsEjecucion.length > 0) {
        let totalSum = 0;
        for (let item of this.itemsEjecucion) {
          let value = 0;
          if (item.idRow >= 3 && item.idRow <= 11) {
            value = this.calculaCosteEmpleado(
              this.stringToNumber(item[header.value].cellValue),
              item[header.value].idTipoCalculoRentabilidad
            );
          } else if (item.idRow === 13) {
            value = this.stringToNumber(item[header.value].cellValue);
          }
          if (!isNaN(value)) {
            totalSum += +value;
          }
        }
        if (this.itemsEjecucion[13][header.value].cellValue !== "Coste total") {
          this.itemsEjecucion[13][header.value].cellValue = this.numberToString(
            this.roundDecimals(+totalSum)
          );
        }
      }
    },
    calculaCosteEmpleado(horasPuesto, idTipoCalculoRent) {
      if (!isNaN(horasPuesto) && idTipoCalculoRent !== undefined) {
        const puesto = this.puestos.find(
          (element) => element.idTipoCalculoRent === idTipoCalculoRent
        );
        if (typeof horasPuesto == "string") {
          horasPuesto = this.stringToNumber(horasPuesto);
        }
        if (puesto.puesto !== null) {
          return this.roundDecimals(puesto.costeHora * horasPuesto);
        }
      }
    },
    updateMargenes(header) {
      if (this.itemsEjecucion.length > 0) {
        if (
          !isNaN(
            this.stringToNumber(this.itemsEjecucion[13][header.value].cellValue)
          )
        ) {
          let value =
            this.stringToNumber(
              this.itemsEjecucion[1][header.value].cellValue
            ) -
            this.stringToNumber(
              this.itemsEjecucion[13][header.value].cellValue
            );
          this.itemsEjecucion[14][header.value].cellValue = this.numberToString(
            this.roundDecimals(value)
          );
        }
      }
    },
    updateAllMargenes() {
      for (let month in this.ejecuciones) {
        if (month !== "Total Proyecto") {
          const date = new Date(month);
          if (
            this.itemsEjecucion[14][date.getFullYear() + "-" + date.getMonth()]
              .cellValue !== ""
          ) {
            let value =
              this.stringToNumber(
                this.itemsEjecucion[1][
                  date.getFullYear() + "-" + date.getMonth()
                ].cellValue
              ) -
              this.stringToNumber(
                this.itemsEjecucion[13][
                  date.getFullYear() + "-" + date.getMonth()
                ].cellValue
              );
            this.itemsEjecucion[14][
              date.getFullYear() + "-" + date.getMonth()
            ].cellValue = this.numberToString(this.roundDecimals(value));
          }
        }
      }
    },
    updatePorcentajes() {
      for (let month in this.ejecuciones) {
        if (month !== "Total Proyecto") {
          const date = new Date(month);
          if (
            this.itemsEjecucion[15][date.getFullYear() + "-" + date.getMonth()]
              .cellValue !== ""
          ) {
            let value = this.roundDecimals(
              (this.stringToNumber(
                this.itemsEjecucion[14][
                  date.getFullYear() + "-" + date.getMonth()
                ].cellValue
              ) /
                this.stringToNumber(
                  this.itemsEjecucion[1][
                    date.getFullYear() + "-" + date.getMonth()
                  ].cellValue
                )) *
                100
            );
            if (!isNaN(value)) {
              this.itemsEjecucion[15][
                date.getFullYear() + "-" + date.getMonth()
              ].cellValue = this.numberToString(value);
            }
          }
        }
      }
    },
    costeHora(idx) {
      if (this.puestos[idx] && this.puestos[idx].idPuesto !== null && this.puestos[idx].costeHora !== 0) {
        return `El coste/hora es de ${this.costesHora[idx]}€`;
      } else {
        return "No existe coste/hora para el año de inicio del proyecto";
      }
    },

    updateTotals() {
  if (this.itemsEjecucion.length > 0) {
    for (let item of this.itemsEjecucion) {
      let totalSum = 0;
      //let nMonths = 0;
      // Porcentajes de rentabilidad
      /*if (item.idRow == 16) {
        for (let prop in item) {
          if (prop !== "name" && prop !== "idRow" && prop !== "total") {
            if (item[prop].cellValue !== "") {
              nMonths++;
              let value = this.stringToNumber(item[prop].cellValue);
              totalSum += +value;
            }
          }
        }
        totalSum = totalSum / nMonths;
        this.estadosRentabilidadInit.rentabilidadActualFinal = this.roundDecimals(totalSum);
      } else {*/
        for (let prop in item) {
          if (prop !== "name" && prop !== "idRow" && prop !== "total") {
            let value = this.stringToNumber(item[prop].cellValue);
            totalSum += +value;
          }
        }
      //}

      // Cambio NaN a 0 en la columna de totales
      if (isNaN(totalSum)) {
        totalSum = 0;
      }

      this.itemsEjecucion[this.itemsEjecucion.indexOf(item)].total.cellValue = this.numberToString(this.roundDecimals(totalSum));
    }
  }

  
    },

    /***********************************************************************
     * Modificación: se utiliza "toFixed" para redondear a dos decimales,  *
     * y como este método devuelve una cadena, se vuelve a convertir a     *
     * formato double que es el formato que espera el endpoint del back.   *
     ***********************************************************************/

    actualizarRentabilidadMinimaObjetivo(val) {      
      this.estadosRentabilidadInit.rentabilidadMinimaObjetivo = parseFloat((val * 0.75).toFixed(2));
    },
    saveEjecuciones() {
      let rentabilidadProyectoDTO = {};
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (this.estadoRentabilidad !== null) {
        rentabilidadProyectoDTO["estadoRentabilidad"] = this.estadoRentabilidad;
        rentabilidadProyectoDTO["ejecuciones"] = this.ejecuciones;
      } else {
        rentabilidadProyectoDTO["estadoRentabilidad"] =
          this.estadosRentabilidadInit;
        rentabilidadProyectoDTO["ejecuciones"] = null;
      }

      rentabilidadProyectoDTO.estadoRentabilidad.valorOferta =
        this.stringToNumber(
          rentabilidadProyectoDTO.estadoRentabilidad.valorOferta
        );

      consultasRentabilidadService
        .saveEjecuciones(
          this.proyecto.proyecto.idProyecto,
          rentabilidadProyectoDTO,
          userLogged
        )
        .then((data) => {})
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },

    async getTamSdmCliente(){
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;

      const responseTam = await proyectoService.getTamSdmCliente(this.proyecto.proyecto.idProyecto, userLogged);
      this.isTam = responseTam.data;
      return this.isTam;
    },

    getProjectInfo() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService
        .retrieveProjectInfo(this.proyecto.proyecto.idProyecto,userLogged)
        .then((response) => {
          this.rentabilidadFechaFin(response.data.proyecto.idEstadoProyecto);
        })
        .catch((error) => {
          /*this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );*/
        });
    },
    rentabilidadFechaFin(idEstadoProyecto) {

      /**********************************************************************************************
       * Modificación: el campo "Rent. Fecha Final" se mostrará cuando el estado del proyecto sea   *
       * Garantía y además su fecha fin sea menor que la fecha actual.                              *
       **********************************************************************************************/

      let today = new Date();
      let currentDate;

      if (today.getMonth() > 8) {
        currentDate = today.getFullYear() + "-" + (today.getMonth() + 1) + "-" + (today.getDate());
      } else {
        currentDate = today.getFullYear() + "-0" + (today.getMonth() + 1) + "-" + (today.getDate());
      }

      if ((idEstadoProyecto == /*351*/352)&&(currentDate > this.proyecto.proyecto.fechaFin)) {
        this.showRentFechaFin = true;
        //Proyectos con rentabilidad Tipo proyecto = cliente
      } else {
        this.ShowRentFechaFin = false;
      }
    },
    saveMoreBudget() {
      this.showMoreBudgetOptions=false
      this.masPresupuesto=true
      this.$emit('actualizarMasPresupuesto', this.masPresupuesto);
      if (typeof this.estadoRentabilidad.valorOferta != "undefined") {
        if (this.moreBudget.presupuesto != null) {
          //Se guarda el presupuesto
          const valorAnterior = this.stringToNumber(this.estadosRentabilidadInit.valorOferta);
          const presupuesto = this.stringToNumber(this.moreBudget.presupuesto);

          this.estadoRentabilidad.valorOferta = this.numberToString(
            Number((valorAnterior + presupuesto).toFixed(2))
          )

          this.estadosRentabilidadInit.valorOferta = this.numberToString(
            Number((valorAnterior + presupuesto).toFixed(2))
          )

          //Se guarda la fecha inicio y la fecha de garantía

          /******************************************************************************************
           * Modificación: si el proyecto no tiene fecha de garantía, no será obligatorio añadirla. *
           ******************************************************************************************/

          if (this.moreBudget.fechaFin != null) {
            const fechaFinInicial = new Date(this.proyecto.proyecto.fechaFin)

            const fechaFinPresupuesto = this.moreBudget.fechaFin instanceof Date
              ? this.moreBudget.fechaFin
              : new Date(this.moreBudget.fechaFin)

            /****************************************************************************************
             * Modificación: al intentar modificar la fecha de fin cuando se añade presupuesto en   *
             * la pestaña de Seguimiento, se debe tener en cuenta si la fecha fin del presupuesto   *
             * es menor que alguna de las fechas de los empleados de Equipos de Trabajo, de ser     *
             * así, se cogerá como fecha fin para el proyecto la fecha del empleado más tardía.     *
             * Para la fecha de garantía del proyecto, se tiene en cuenta la diferencia de días     *
             * que hubiera en las fechas previas (fin y garantia del proyecto) antes de añadir      *
             * el presupuesto para conservar dicha diferencia.                                      *
             ****************************************************************************************/

            if(this.proyecto.proyecto.fechaGarantia != null)
            {
              const fechaGarantiaInicial = new Date(this.proyecto.proyecto.fechaGarantia);            

              const diferenciaDiasMs = fechaGarantiaInicial - fechaFinInicial;
              let fechaProyectoActualizada = '';

              for(let i=0; i<this.proyecto.empleadosEquipo.length; i++)
              {
                let partesFechaEquipo = this.proyecto.empleadosEquipo[i].fechaFin.split('/');
                let fechaEquipo = new Date(partesFechaEquipo[2]+'-'+partesFechaEquipo[1]+'-'+partesFechaEquipo[0]);

                if(fechaFinPresupuesto < fechaEquipo) //Comparación de la fecha del presupuesto con las del equipo de trabajo...
                {
                  fechaProyectoActualizada = fechaEquipo.toISOString().split('T')[0]
                }     
                else  //...en caso contrario se cogerá la del presupuesto.
                {
                  fechaProyectoActualizada = fechaFinPresupuesto.toISOString().split('T')[0]
                }     
              }

              if(fechaProyectoActualizada != '') //Si la fecha del presupuesto no es anterior a la fecha fin que tuviera algun empleado,
              {                                 //se coge la del presupuesto.
                this.proyecto.proyecto.fechaFin = fechaProyectoActualizada
              }
              else
              {
                this.proyecto.proyecto.fechaFin = fechaFinPresupuesto.toISOString().split('T')[0]
              }

              const fechaFinFinal = new Date(this.proyecto.proyecto.fechaFin);
              const fechaGarantiaActualizada = new Date(
                fechaFinFinal.getTime() + diferenciaDiasMs //Se suma la diferencia de días para la fecha de garantía.
              );

              let fechaGarantiaActualizadaProyecto = fechaGarantiaActualizada.toISOString();
              let fGAP = fechaGarantiaActualizadaProyecto.split('T'); //Se coge solo la parte de la cadena correspondiente a la fecha
                                                                    //para mostrarla en el combo.
              this.proyecto.proyecto.fechaGarantia = fGAP[0]
            }
            else //Si no tiene fecha de garantía, se hará lo mismo pero sin actualizar dicha fecha porque no existe.
            {
              let fechaProyectoActualizada = '';

              for(let i=0; i<this.proyecto.empleadosEquipo.length; i++)
              {
                let partesFechaEquipo = this.proyecto.empleadosEquipo[i].fechaFin.split('/');
                let fechaEquipo = new Date(partesFechaEquipo[2]+'-'+partesFechaEquipo[1]+'-'+partesFechaEquipo[0]);

                if(this.moreBudget.fechaFin < fechaEquipo) //Comparación de la fecha del presupuesto con las del equipo de trabajo...
                {
                  fechaProyectoActualizada = fechaEquipo;
                }     
                else if(this.moreBudget.fechaFin > fechaEquipo) //...en caso contrario se cogerá la propia fecha del presupuesto.
                {
                  fechaProyectoActualizada = this.moreBudget.fechaFin
                }     
              }

              if(fechaProyectoActualizada != '') //Si la fecha del presupuesto no es anterior a la fecha fin que tuviera algun empleado,
              {                                 //se coge la del presupuesto.
                this.proyecto.proyecto.fechaFin = fechaProyectoActualizada
              }
              else
              {
                this.proyecto.proyecto.fechaFin = this.moreBudget.fechaFin;
              } 
            }
          }

          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lBudgetOk"),
            false,
            false
          );
        }
      }
    },
    checkBudget() {
      if (typeof this.estadoRentabilidad.valorOferta != "undefined") {
        if (this.moreBudget.presupuesto != null) {
          // Si la nueva fecha fin es anterior a la fecha fin anterior, se lanza un warning
          if (
            this.moreBudget.fechaFin != null &&
            new Date(this.moreBudget.fechaFin) <
              new Date(this.proyecto.proyecto.fechaFin)
          ) {
            this.gestionAvisos(
              "warning",
              this.$t("tWarning"),
              this.$t("tWarningWarrantyDate") +
                this.moreBudget.fechaFin +
                this.$t("tWarningWarrantyDate2"),
              false,
              true
            );
            this.$refs.modalDialog.popUpPromise().then((result) => {
              if (result.isConfirmed) {
                this.saveMoreBudget();
              }
            });
          } else {
            this.saveMoreBudget();
          }
        } else {
          this.gestionAvisos(
            "warning",
            this.$t("tWarning"),
            this.$t("tWarningNoMoreOffer"),
            false,
            false
          );
        }
      } else {
        this.gestionAvisos(
          "warning",
          this.$t("tWarning"),
          this.$t("tWarningNoOffer"),
          false,
          false
        );
      }
    },

    getLoggedInRoles() {
      this.user = JSON.parse(this.$store.getters.user);
      if (
        this.$route.params.originView === "rrhh" ||
        this.$route.params.originView === "responsableComercial"
      ) {
        this.showMoreBudget = true;
      } else {
        this.showMoreBudget = false;
      }
      this.user.roles.forEach((element) => {
        this.userRoles.push(element.nombre);
      });
    },

    getUnidadesDirector(){
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      consultasRentabilidadService.getUnidadesDirector(userLogged).then((response) => {
        this.unidadesDirector = response.data;
      });
    },

    /************************************************************************************************
     * Modificación: en rentabilidad, solo se pueden editar las columnas del mes actual en adelante.*
     ************************************************************************************************/

    isMonthPast(month){
      const today = new Date();
      const currentDay = today.getDate();
      const currentMonth = today.getMonth();
      const currentYear = today.getFullYear();
      const currentDate = currentYear+'-'+currentMonth+'-'+currentDay;

      let partes = month.split('-');
      let dia = currentDay;
      let mes = parseInt(partes[1])+1;
      let numD = parseInt(dia);
      let numM = parseInt(mes);

      //Nota ---> se suma uno al dia para que permita editar la columna del mes actual,
      //ya que se estaria comparando el "dia actual" con el "dia actual mas uno",
      //por lo que se estaria por encima del umbral (dicho umbral es "today").
      if (numD<10){
        numD = numD + 1
      }
      else{
        numD = dia + 1 
      }

      if (numM<10){
        numM = '0' + mes
      }
      else{
        numM = mes
      }
      const dateCheck = parseInt(partes[0])+'-'+numM+'-'+numD
      const comparar = new Date(dateCheck);

      return comparar < today;
    },

    /*******************************************************
     * Modificación: este método devuelve el "idProyecto"  *
     * necesario para que guarde la tabla inicial          *
     * de la pestaña Seguimiento. El método                *
     * "transparentSave" realiza un guardado               *
     * previo para poder conseguir el "idProyecto"         *
     * necesario para las pestañas de Planning y           *
     * Seguimiento.                                        *
     *******************************************************/

    devuelveIdProyecto(){

      return this.idDelProyecto 
    },
    async transparentSave(){
        const response = await proyectoService.transparentSave(this.proyecto, false, false);
        this.idDelProyecto = response.data;
        this.proyecto.proyecto.idProyecto = response.data;
        return this.idDelProyecto;     
    },

    async cargarHistoricoRentabilidad(){
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;

      const responseHistorico = await consultasRentabilidadService.getHistoricoRentabilidad(
        this.proyecto.proyecto.idProyecto, 
        userLogged
      );
      this.rentabilidadItems = responseHistorico.data; 
      this.page = responseHistorico.data.number + 1; 
      this.pageCount = responseHistorico.data.totalPages; 
      this.itemsPerPage = responseHistorico.data.size;

      if(this.rentabilidadItems.length == 0){
        this.historicoVacio = true;
      } else {
        this.historicoVacio = false;
      }
    },

  },
  async mounted() {
    //this.loading = true;
    this.activarSpinner();
    this.getProjectInfo();
      
    if(this.idDelProyecto == null){
      await this.transparentSave();
    }
    
    this.getUnidadesDirector();
    if(this.unidadesDirector.includes(this.proyecto.proyecto.idUnidadEjecucion)){
      this.permisoRentDirector = true;
    }

    this.getLoggedInRoles();
    this.getTamSdmCliente();
    this.message = this.$t("lRentabilityProgress");
    this.progressValue = 10;

    if(this.proyecto.proyecto.idProyecto==null){
      this.proyecto.proyecto.idProyecto = this.idDelProyecto;
    }

    let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

    tipoRentabilidadService
      .getAllTiposRentabilidadProyecto(this.proyecto.proyecto.idProyecto)
      .then((response) => {
        this.tiposRentabilidad = response.data;

        this.progressValue = 60;

        consultasRentabilidadService
          .getEjecucionesByIdProyecto(this.proyecto.proyecto.idProyecto,userLogged)
          .then((response) => {
            // Se comprueba si la respuesta del servidor está vacía. En este caso, significa que el proyecto no tiene valor de oferta
            if (response.data === "") {
              return Promise.reject(
                new Error(this.$t("tErrorRentabiliad"))
              );
            }

            this.ejecuciones = response.data.ejecuciones;
            this.estadoRentabilidad = response.data.estadoRentabilidad;

            if (this.estadoRentabilidad !== null) {
              this.estadoRentabilidad.valorOferta = this.numberToString(
                this.roundDecimals(response.data.estadoRentabilidad.valorOferta)
              );
              this.estadoRentabilidad.rentabilidadInicial = this.roundDecimals(
                response.data.estadoRentabilidad.rentabilidadInicial
              );
              this.estadoRentabilidad.rentabilidadMinimaObjetivo =
                this.roundDecimals(
                  response.data.estadoRentabilidad.rentabilidadMinimaObjetivo
                );
              this.estadoRentabilidad.rentabilidadActualFinal =
                this.roundDecimals(
                  response.data.estadoRentabilidad.rentabilidadActualFinal
                );
              this.estadoRentabilidad.rentabilidadFechaFin = this.roundDecimals(
                response.data.estadoRentabilidad.rentabilidadFechaFin
              );

              this.estadosRentabilidadInit.valorOferta =
                this.estadoRentabilidad.valorOferta;
              this.estadosRentabilidadInit.rentabilidadInicial =
                this.estadoRentabilidad.rentabilidadInicial;
              this.estadosRentabilidadInit.rentabilidadMinimaObjetivo =
                this.estadoRentabilidad.rentabilidadMinimaObjetivo;
              this.estadosRentabilidadInit.rentabilidadActualFinal =
                this.estadoRentabilidad.rentabilidadActualFinal;
              this.estadosRentabilidadInit.rentabilidadFechaFin =
                this.estadoRentabilidad.rentabilidadActualFinal;
              this.estadosRentabilidadInit.rentabilidadFechaFinGarantia = 
                this.estadoRentabilidad.rentabilidadFechaFin

              this.progressValue = 90;

              // mapeamos headers e items desde data
              this.mapHeadersEjecucion();
              this.mapItemsEjecucion();

              this.progressValue = 100;
            }
            this.desactivarSpinner();
            this.updateTotals();
          })
          .catch((error) => {
            this.desactivarSpinner();
            if (typeof error.response == "undefined") {
              this.gestionAvisos(
                "warning",
                this.$t("tWarning"),
                error.toString().substring(7),
                false,
                false
              );
            } else if (error.response.data.errorKey === '1929'){
              this.permisoRentDirector = false;
              this.gestionAvisos(
                "warning",
                this.$t("tWarning"),
                  this.$t(error.response.data.message),
                false,
                false
              );
            }else{
              this.permisoRentDirector = false;
              this.gestionAvisos(
                "error",
                this.$t("tErrorAlert"),
                this.$t("eUnknownError"),
                false,
                false
              );
            }
            //this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
          })
          .finally(() => {
            this.desactivarSpinner();
            this.tablaEjecuciones++;
          });
      });

      tipoRentabilidadService
        .getAllTiposRentabilidadProyecto(this.proyecto.proyecto.idProyecto)
        .then((response) => {
          this.puestos = response.data;

        /*****************************************************************
         * Modificación: se añade una ordenación para los                *
         * puestos ordenados por su prioridad                            *
         * igual que aparecen en la tabla CT_TIPOS_CALCULO_RENTABILIDAD. *
         *****************************************************************/

        const puestosOrdenados = response.data
        .sort((e, f) => (e.prioridad > f.prioridad ? 1 : -1))
        .map((z) => z);
        this.puestos = puestosOrdenados;
        }).catch((error) => {
              this.desactivarSpinner();
              if (typeof error.response == "undefined") {
                this.gestionAvisos(
                  "warning",
                  this.$t("tWarning"),
                  error.toString().substring(7),
                  false,
                  false
                );
              } else {
                this.gestionAvisos(
                  "warning",
                  this.$t("tWarning"),
                  this.$t(this.$t("tErrorRentabiliad"),
                  false,
                  false
                ));
              }
      });

      this.cargarHistoricoRentabilidad();
  },
};
</script>
<style>
  .custom-width {
    width: 20% !important;
  }

  .v-date-picker-table .v-btn {
    padding: 4px 8px !important; /* Ajusta el padding para reducir el tamaño */
  }

  .v-date-picker-table .v-btn:hover {
    background-color: transparent !important; /* Elimina el fondo en hover */
    box-shadow: none !important; /* Evita que haya sombra en hover */
    padding: 4px 8px !important; /* Mantiene el padding reducido en hover */
  }
</style>
