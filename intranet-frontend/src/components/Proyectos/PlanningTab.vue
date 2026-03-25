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
      <v-row id="rentabilidad-estados" class="px-12">
      </v-row>
      <v-row class="mx-3 my-3"><h3 class="mt-6">{{ $t('tEPlanningData') }}</h3></v-row>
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
                <td v-for="(header, key) in headers" :key="key">
                  <div class="d-flex align-center" >
                    <v-tooltip content-class="custom-tooltip" bottom v-if="((idx>=2 && idx<=18)) && key===0">
                      <template v-slot:activator="{ on }">
                        <v-btn tile fab small elevation="0" v-on="on" style="display: flex; background-color: transparent; align-items: center;">
                          <v-icon small style="vertical-align: middle; margin-right: 4px;">mdi-help-circle</v-icon>
                        </v-btn>
                      </template>
                      <span v-if="idx >= 2">{{ costeHora(idx) }}</span>
                    </v-tooltip>
                  </div>
                  <v-text-field
                    :rules="[
                      (v) => ruleCell(item, v),
                      (v) => {
                        // Validación para Grado de avance (única condición)
                        if (item.name && item.name.cellValue === 'Grado de avance') {
                          const valor = stringToNumber(v);
                          const suma = stringToNumber(itemsEjecucion[0].total.cellValue);
                          if (valor > 100) {
                            return $t('El grado de avance no puede superar el 100% en una celda');
                          }
                          if (suma > 100) {
                            return $t('La suma total de Grado de avance no puede superar el 100%');
                          }
                        }
                        return true;
                      }
                    ]"
                    :readonly="itemFijo(item[header.value].cellValue)"
                    v-model="item[header.value].cellValue"
                    :outlined="isOutlined(header)"
                    :class="{ boldCell: !isOutlined(header)}"
                    :solo="!isOutlined(header)"
                    :error="
                      (item.name && item.name.cellValue === 'Grado de avance' && stringToNumber(itemsEjecucion[0].total && itemsEjecucion[0].total.cellValue) > 100)
                      ||
                      (item.name && item.name.cellValue === 'Distribución de ingresos' &&
                        stringToNumber(itemsEjecucion[1].total && itemsEjecucion[1].total.cellValue) > stringToNumber(estadosRentabilidadInit.valorOferta))
                    "
                    :disabled="
                      (
                        isMonthPast(header.value) &&
                        (
                          (!roles.includes('ROLE_ADMIN') &&
                            !roles.includes('ROLE_JEFE_PROYECTO')) ||
                          ((roles.includes('ROLE_ADMIN') || roles.includes('ROLE_JEFE_PROYECTO')) &&
                            ((item.idRow != 1 && item.idRow != 21) ||
                              (item.name && item.name.cellValue === 'Grado de avance')))
                        )
                      ) || (isTam && !roles.includes('ROLE_ADMIN'))
                    "
                    flat
                    dense
                    :suffix="getSuffix(item, header)"
                    :value="item[header.value].cellValue"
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
import { rolesService } from "@/services/mantenimiento/roles.service";


export default {
  name: 'RentabilidadTab',
  components: {
    LoadSpinner,
    dialogAvisos
  },
  mixins: [numberHandlers, dateFormatting],
  props: {
    proyecto: Object
  },
  data() {
    return {
      //Avisos
      idDelProyecto: 0,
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
      fechaFinRetrieve: null,

      roles: [],
      userLoggedInRoles: [],
      tiposRentabilidad: [],
      costesHora: [],
      estadoRentabilidad: {},
      ejecuciones: null,
      showRentFechaFin: false,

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
        'Otros costes'
        /*'Coste total',
        'Margen bruto',
        '%Rentabilidad',*/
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
      },

      tablaEjecuciones: 0,
    };
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark;
    },

    hasCellValidationError() {
      for (let i = 0; i < this.itemsEjecucion.length; i++) {
        const item = this.itemsEjecucion[i];
        for (const key in item) {
          if (key !== 'name' && key !== 'idRow' && key !== 'total' && item[key] && typeof item[key].cellValue !== 'undefined') {
            const cellValue = item[key].cellValue;
            const rule = this.ruleCell(item, cellValue);
            if (rule !== true) return true;
            if (item.name && item.name.cellValue === 'Grado de avance') {
              const valor = this.stringToNumber(cellValue);
              if (valor > 100) return true;
            }
          }
        }
      }
      if (this.itemsEjecucion[0] && this.stringToNumber(this.itemsEjecucion[0].total.cellValue) > 100) return true;
      return false;
    },

    isAvanceOver100() {
      return this.itemsEjecucion[0].total.cellValue > 100;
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
    'itemsEjecucion[0].total.cellValue': {
      handler(newVal) {
        this.$emit('avance-over-100', this.isAvanceOver100);
        // Forzar re-render de la tabla para refrescar el estado visual de error
        this.tablaEjecuciones += 1;
      },
      immediate: true
    },
    estadosRentabilidadInit: {
      handler(val) {
        Object.assign(this.estadoRentabilidad, val);
      },
      deep: true,
    },
  },
  methods: {
    forceRerender() {
      this.tablaEjecuciones += 1;  
    },
	  moreBudgetBtn(){
		  this.showMoreBudgetOptions = !this.showMoreBudgetOptions
		  if(this.showMoreBudgetOptions===true){
			  this.gestionAvisos('warning',this.$t("tInfoAlert"), this.$t("Si añade presupuesto al proyecto, tendrá que añadir los nuevos documentos de Oferta y Pedido"), false, false)
		  }
		  this.$emit('showMoreBudget', this.showMoreBudgetOptions)
	  },
    ruleCell(item, cellValue) {
      // Si la fila es 'Distribución de ingresos', nunca marcar error
      if (item && item.name && item.name.cellValue === 'Distribución de ingresos') {
        return true;
      }
      if(this.itemsRentabilidad.includes(cellValue) ){
        return true
      }
      // Permitir varios números separados por coma, punto y coma o espacio
      let multiNumberRule = /^\s*\d+(?:[\.,]\d{1,2})?(?:\s*[,;\s]\s*\d+(?:[\.,]\d{1,2})?)*\s*$/;
      if (multiNumberRule.test(cellValue)) {
        return true;
      } else {
        return this.$t('lNumeric');
      }
    },
    itemFijo(cellValue){
      if(this.itemsRentabilidad.includes(cellValue) && cellValue !== 'Distribución de ingresos'){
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
        if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 8)) {
            $event.preventDefault();
            }
    },

    /*****************************************************************************************
     * Modificación: se actualizó el método del KeyPress para que no se escriba el punto si  *
     * el usuario intenta utilizarlo como separador de decimales.                            *
     *****************************************************************************************/

    /*onlyForCurrencyMenos($event, item) {
      //Se verifica si el valor ya contiene una coma o un punto, y si la longitud es mayor a 4.
      if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 4)) {
        $event.preventDefault();
      }

      //Se verifica si se introduce el punto...
      if ($event.key === '.') {
        $event.preventDefault();  //...y si es así, se bloquea la entrada.
      }
    },*/
    onlyForCurrencyMenos($event, item) {
      //Se verifica si el valor ya contiene una coma o un punto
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
      // Si es confirmación (sí/no), usar popUpPromise, si no, popUp normal
      if (this.buttonYesOrNo && this.$refs.modalDialog && this.$refs.modalDialog.popUpPromise) {
        return this.$refs.modalDialog.popUpPromise();
      } else if (this.$refs.modalDialog && this.$refs.modalDialog.popUp) {
        this.$refs.modalDialog.popUp();
      }
    },
    getSuffix(item, header) {
      if (
        header.value !== "name" &&
        item[header.value].cellValue !== "" &&
        (item.name.cellValue === "Distribución de ingresos" /*||
          item.name.cellValue === "Otros costes" ||
          item.name.cellValue === "Coste total" ||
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

        /************************************************
         * Modificación: para que se se muestre hasta   *
         * la fecha de fin del proyecto, se compara     *
         * con la fecha que tenga puesta dicho          *
         * proyecto. Se convierten a formato Date       *
         * para evitar errores en la comparación, ya    *
         * que había proyectos que no mostraban todos   *
         * los meses.                                   *                          
         ************************************************/

         
        let month = header.value.split('-')[1];  // Se obtiene el mes.
        let headerDate;

        if(month == 0) //Para el caso concreto de enero, en el que trae un cero en el mes, se pone un uno...
        {
          month = 1
          headerDate = new Date(header.value + "1");
        }
        else //...para el resto de casos, se concatena el primer día del mes para poder realizar la comparación posterior...
        {
          let mes = parseInt(month) + 1; //...se le suma uno porque empieza a contar desde cero (enero) para que cuadre con...
          let fecha = header.value.split('-')[0] + '-' + mes.toString(); //...la cabecera, y se crea la nueva fecha "AA-MM".

          headerDate = new Date(/*header.value*/fecha + "-01"); //Día uno de cada mes para que sea menor hasta el último mes incluido.
        }
        
        let fechaFinDate = new Date(this.fechaFinRetrieve);

        if(headerDate <= fechaFinDate)
        {
          this.headersEjecucion.push(header);
        }
      }
      this.headersEjecucion.push(headerTotales);
    },

    /*******************************************************
     * Modificación: se han incluido los "if" que          *
     * comprueban si el tipo de cálculo es "Coste total",  *
     * "Margen bruto" y "% Rentabilidad" para que no       *
     * se muestren en Planning.                            *
     *******************************************************/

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
        if(tipo != "Coste total" && tipo != "Margen bruto" && tipo != "% Rentabilidad"){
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
              if(cell.descripcion != "Coste total" && cell.descripcion != "Margen bruto" && cell.descripcion != "% Rentabilidad"){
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
            if(tipo != "Coste total" && tipo != "Margen bruto" &&  tipo != "% Rentabilidad"){
              items[items.indexOf(row)].total = {
                cellValue: this.roundDecimals(+row.cellValue),
                id: +row.idEjecucion,
                isEditable: false,
              };
            }
          }
        }
      }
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
     * 
     * Modificación: se comprueba con el número convertido a cadena si va con punto o coma,
     * una vez comprobado esto, se vuelve a pasar a número si es necesario.
     */
    updateTable(item, header) {
      let cadena = item[header.value].cellValue;
      if (
        item.name &&
        (item.name.cellValue === 'Grado de avance' || item.name.cellValue === 'Distribución de ingresos')
      ) {
        let num = this.stringToNumber(cadena);
        if (!isNaN(num)) {
          num = parseFloat(Number(num).toFixed(2));
          item[header.value].cellValue = this.numberToString(num);
          cadena = item[header.value].cellValue;
        }
      }
      for (let month in this.ejecuciones) {
        const date = new Date(month);
        const key = date.getFullYear() + "-" + date.getMonth();
        if (item[header.value] && key === header.value) {
          for (let cell of this.ejecuciones[month]) {
            if (cell.idEjecucion === item[header.value].id) {
              cell.valor = this.stringToNumber(cadena);
            }
          }
        }
      }
      if (item.name && item.name.cellValue === 'Grado de avance') {
        this.updateDistribucion();
      } else if (item.name && item.name.cellValue === 'Distribución de ingresos') {
        this.updateGradoAvanceDesdeDistribucion(header.value);
      }
      this.updateHoras(header);
      this.updateTotals();
    },

    updateGradoAvanceDesdeDistribucion(header) {
      for (let month in this.ejecuciones) {
        if (month !== "Total Proyecto") {
          const date = new Date(month);
          const key = date.getFullYear() + "-" + date.getMonth();
      if (
        this.estadosRentabilidadInit.valorOferta &&
        this.itemsEjecucion[1][key] &&
        this.itemsEjecucion[1][key].cellValue !== ""
      ) {
        let distribucion = this.stringToNumber(this.itemsEjecucion[1][key].cellValue);
        let valorOferta = this.stringToNumber(this.estadosRentabilidadInit.valorOferta);
        if (isNaN(distribucion) || distribucion < 0) distribucion = 0;
        if (isNaN(valorOferta) || valorOferta <= 0) {
          this.itemsEjecucion[0][key].cellValue = "0";
          this.itemsEjecucion[1][key].cellValue = "0";
        } else {
          let sumaOtrosMeses = 0;
          for (let k in this.itemsEjecucion[1]) {
            if (k !== "name" && k !== "idRow" && k !== "total" && k !== key) {
              let v = this.stringToNumber(this.itemsEjecucion[1][k]?.cellValue);
              if (!isNaN(v)) sumaOtrosMeses += v;
            }
          }
          let maxDistribucion = valorOferta - sumaOtrosMeses;
          if (distribucion > maxDistribucion) {
            distribucion = maxDistribucion;
            this.gestionAvisos(
              "warning",
              this.$t("tWarning"),
              this.$t("La suma de la distribución de ingresos no puede superar el valor de la oferta. El valor del mes editado ha sido ajustado automáticamente."),
              false,
              false
            );
          }
          // Grado de avance = (Distribución de ingresos * 100) / valorOferta
          let avance = (distribucion * 100) / valorOferta;
              this.itemsEjecucion[0][key].cellValue = this.numberToString(this.roundDecimals(avance));
            }
          }
        }
      }
    },
    /*updatePorcentajeRentabilidad(header) {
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
    },*/
    updateDistribucion() {
      for (let month in this.ejecuciones) {
        if (month !== "Total Proyecto") {
          const date = new Date(month);
          if (
            this.itemsEjecucion[1][date.getFullYear() + "-" + date.getMonth()]
              .cellValue !== ""
          ) {

            //1- Grado de Avance con Coma:
            if(this.itemsEjecucion[0][date.getFullYear() + "-" + date.getMonth()].cellValue.toString().includes(','))
            {
                this.itemsEjecucion[1][
                date.getFullYear() + "-" + date.getMonth()
                ].cellValue = this.numberToString((
                (this.stringToNumber(this.estadosRentabilidadInit.valorOferta) *
                  this.stringToNumber(this.itemsEjecucion[0][
                    date.getFullYear() + "-" + date.getMonth()
                  ].cellValue)) /
                  100).toFixed(2)
                );
            }
            //2- Grado de Avance con Punto:
            else if(this.itemsEjecucion[0][date.getFullYear() + "-" + date.getMonth()].cellValue.toString().includes('.'))
            {
                //Nota: Primero se convierte a número, y a su vez, a string, solo así se puede conservar la parte decimal como tal.
                let cadena = this.stringToNumber(this.numberToString(this.itemsEjecucion[0][date.getFullYear() + "-" + date.getMonth()].cellValue));
                
                this.itemsEjecucion[1][
                  date.getFullYear() + "-" + date.getMonth()
                  ].cellValue = this.numberToString((
                  (this.stringToNumber(this.estadosRentabilidadInit.valorOferta) *
                    cadena) /
                    100).toFixed(2)
                  );
            }
            //3- Grado de Avance es un número entero:
            else{
              this.itemsEjecucion[1][
                date.getFullYear() + "-" + date.getMonth()
              ].cellValue = this.numberToString((
                (this.stringToNumber(this.estadosRentabilidadInit.valorOferta) *
                  this.stringToNumber(this.itemsEjecucion[0][
                    date.getFullYear() + "-" + date.getMonth()
                  ].cellValue)) /
                  100).toFixed(2)
              );
            }
          }
        }
      }
    },
    updateGradoAvance() {
      for (let month in this.ejecuciones) {
        if (month !== "Total Proyecto") {
          const date = new Date(month);
          this.itemsEjecucion[1][
            date.getFullYear() + "-" + date.getMonth()
          ].cellValue = this.stringToNumber(this.itemsEjecucion[0].cellValue);
          this.ejecuciones[month][0].valor = this.stringToNumber(
            this.itemsEjecucion[0][date.getFullYear() + "-" + date.getMonth()]
              .cellValue
          );
          this.ejecuciones[month][0].editable = true;
        }
      }
    },

    /***********************************************************
     * Modificación: al incluir más tipos de horas,            *
     * se han actualizado que celdas deben ser consideradas    *
     * para la suma que se va haciendo (de la fila 3 a la 19), *
     * y que celda debe mostrar el resultado de horas totales, *
     * que es la fila 20.                                      *
     ***********************************************************/

    updateHoras(header) {
      if (this.itemsEjecucion.length > 0) {
        let totalSum = 0;
        for (let item of this.itemsEjecucion) {
          if (item.idRow >= 3 && item.idRow <= 19) {
            let value = null;
            if (!isNaN(this.stringToNumber(item[header.value].cellValue))) {
              value = this.stringToNumber(item[header.value].cellValue);
            }
            totalSum += +value;
          }
        }
        if (totalSum !== 0) {
          this.itemsEjecucion[19][header.value].cellValue = this.roundDecimals(
            +totalSum
          );
          this.itemsEjecucion[19][header.value].cellValue = this.numberToString(
            this.itemsEjecucion[19][header.value].cellValue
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

 /**
  * Updates Totals
  *
  */
    updateTotals() {
      if (this.itemsEjecucion.length > 0) {
        for (let item of this.itemsEjecucion) {
          let totalSum = 0;
          for (let prop in item) {
            if (prop !== "name" && prop !== "idRow" && prop !== "total") {
              let value = this.stringToNumber(item[prop].cellValue);
              totalSum += +value;
            }
          }
          if (isNaN(totalSum)) {
            totalSum = 0;
          }
          this.itemsEjecucion[this.itemsEjecucion.indexOf(item)].total.cellValue = this.numberToString(this.roundDecimals(totalSum));
        }
        // Emitir el evento cada vez que se actualizan los totales
        this.$emit('avance-over-100', this.isAvanceOver100);
        // Emitir evento para el padre con el estado de error
        this.$emit('planning-error', this.anyCellError);
      }
    },
    actualizarRentabilidadMinimaObjetivo(val) {
      this.estadosRentabilidadInit.rentabilidadMinimaObjetivo = val * 0.75;
    },

    async saveEjecuciones() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;

      // Prueba para verificar los valores que se envian al back
      console.log('Valores de itemsEjecucion (solo filas 1 y 2):');
      [0, 1].forEach(idx => {
        const row = this.itemsEjecucion[idx];
        if (row && row.name && row.name.cellValue) {
          let valores = {};
          Object.keys(row).forEach(key => {
            if (key !== 'name' && key !== 'idRow' && key !== 'total') {
              valores[key] = row[key]?.cellValue;
            }
          });
          console.log(`Fila ${idx + 1} (${row.name.cellValue}):`, valores);
        }
      });

      for (let month in this.ejecuciones) {
        for (let cell of this.ejecuciones[month]) {
          let row = this.itemsEjecucion.find(r => r.name && r.name.cellValue === cell.descripcion);
          if (row) {
            const date = new Date(month);
            const key = date.getFullYear() + "-" + date.getMonth();
            if (row[key] && typeof row[key].cellValue !== 'undefined') {
              cell.valor = this.stringToNumber(row[key].cellValue);
            }
          }
        }
      }

      let rentabilidadProyectoDTO = {
        estadoRentabilidad: this.estadoRentabilidad ?? this.estadosRentabilidadInit,
        ejecuciones: this.estadoRentabilidad !== null ? this.ejecuciones : null
      };

      // Lógica de negocio específica
      if (this.itemsEjecucion[1] === 0.0) {
        this.itemsEjecucion[2] = 0.0;
      }

      // Conversión de string a número para valorOferta
      rentabilidadProyectoDTO.estadoRentabilidad.valorOferta = this.stringToNumber(
        rentabilidadProyectoDTO.estadoRentabilidad.valorOferta
      );

      const claveMes = Object.keys(rentabilidadProyectoDTO.ejecuciones)[0];
      rentabilidadProyectoDTO.ejecuciones[claveMes][0].valor = this.stringToNumber(
        rentabilidadProyectoDTO.ejecuciones[claveMes][0].valor
      );

      try {
        console.log('Ejecuciones que se envían:', rentabilidadProyectoDTO.ejecuciones);
        console.log('rentabilidadProyectoDTO completo:', rentabilidadProyectoDTO);
        const result = await consultasRentabilidadService.saveEjecucionesPlanning(
          this.proyecto.proyecto.idProyecto,
          rentabilidadProyectoDTO,
          userLogged
        );
        return result;
      } catch (error) {
        this.gestionAvisos(
          "error",
          this.$t("tErrorAlert"),
          this.$t("e" + (error.response?.headers["errorKey"] || "UnknownError")),
          false,
          false
        );
        throw error; // Lanza el error para que el componente padre lo maneje si lo necesita
      } finally {
        this.$forceUpdate();
      }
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
          this.fechaFinRetrieve=response.data.proyecto.fechaFin;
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
          this.gestionAvisos(
            "warning",
            this.$t("tWarning"),
            this.$t("e" + error.response.headers["errorKey"]) + " " +
              this.$t("tErrorPlanning"),
            false,
            false
            );
        });
    },
    saveMoreBudget() {
      this.showMoreBudgetOptions=false
      this.masPresupuesto=true
      this.$emit('actualizarMasPresupuesto', this.masPresupuesto);
      if (typeof this.estadoRentabilidad.valorOferta != "undefined") {
        if (this.moreBudget.presupuesto != null) {
          //Se guarda el presupuesto
          this.estadoRentabilidad.valorOferta = this.numberToString(
            parseFloat(
              this.stringToNumber(this.estadosRentabilidadInit.valorOferta)
            ) + parseFloat(this.stringToNumber(this.moreBudget.presupuesto))
          );
          this.estadosRentabilidadInit.valorOferta = this.numberToString(
            parseFloat(
              this.stringToNumber(this.estadosRentabilidadInit.valorOferta)
            ) + parseFloat(this.stringToNumber(this.moreBudget.presupuesto))
          );

          //Se guarda la fecha inicio y la fecha de garantía
          if (this.moreBudget.fechaFin != null) {
            const fechaFinInicial = new Date(this.proyecto.proyecto.fechaFin);
            const fechaGarantiaInicial = new Date(
              this.proyecto.proyecto.fechaGarantia
            );

            const diferenciaDiasMs = fechaGarantiaInicial - fechaFinInicial;

            this.proyecto.proyecto.fechaFin = this.moreBudget.fechaFin;

            const fechaFinFinal = new Date(this.proyecto.proyecto.fechaFin);
            const fechaGarantiaFinal = new Date(
              fechaFinFinal.getTime() + diferenciaDiasMs
            );

            this.proyecto.proyecto.fechaGarantia = fechaGarantiaFinal
              .toISOString()
              .toString(0, 10);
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

    /***************************************************
     * Modificación: se añade la comprobación de roles *
     * para poder modificar el Grado de Avance de      *
     * meses anteriores al actual para Admin y PL.     *
     ***************************************************/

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

    getUserRoles() {
      this.userLoggedInRoles.forEach((rol, index) => {
        this.roles[index] = this.userLoggedInRoles[index].nombre;
      });
    },

    /*************************************************************************************************
     * Modificación: en planning, solo se pueden editar las columnas del mes actual en adelante.     *
     *************************************************************************************************/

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
        numD = numD + 1;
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
     * de la pestaña Planning.                             *
     *******************************************************/

    devuelveIdProyecto(){

      return this.idDelProyecto 
    },
    transparentSave(){
    proyectoService.transparentSave(this.proyecto, false, false)
                    .then((response) => {
                      this.idDelProyecto = response.data;
                    })
    },

    async obtenerEjecucionesPlanning(){

    /*******************************************************************************************
     * Modificación: para poder realizar el cálculo de Distribución de Ingresos es necesario   *
     * el Valor de Oferta de Seguimiento, como aquí no está la caja, se realiza la consulta    *
     * al back para poder tenerlo también en Planning.                                         *
     *******************************************************************************************/

     /***********************************************************************
      * Modificación: se ha realizado este método para hacer las llamadas   *
      * con async-await, así se consigue que al recargar la página tras     *
      * hacer cambios, se muestren correctamente.                           *
      ***********************************************************************/

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

      try{
        const response = await consultasRentabilidadService.getEjecucionesByIdProyectoPlanning(this.proyecto.proyecto.idProyecto,userLogged)
      
        this.ejecuciones = response.data.ejecuciones;

        const response2 = await consultasRentabilidadService.getEjecucionesByIdProyecto(this.proyecto.proyecto.idProyecto,userLogged)

        if (response2.data === "") {

          this.estadoRentabilidad = response2.data.estadoRentabilidad;

          this.estadosRentabilidadInit.valorOferta = this.estadoRentabilidad.valorOferta;
        }
        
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
            this.estadoRentabilidad.rentabilidadFechaFin;

          this.progressValue = 90;

          // mapeamos headers e items desde data
          this.mapHeadersEjecucion();
          this.mapItemsEjecucion();

          this.progressValue = 100;
        }

      tipoRentabilidadService
      .getAllTiposRentabilidadProyectoPlanning(this.proyecto.proyecto.idProyecto)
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
              /*this.gestionAvisos(
                "error",
                this.$t("tErrorAlert"),
                this.$t("e" + error.response.headers["errorKey"]) +
                  this.$t("tErrorRentabiliad"),
                false,
                false
              );*/
            }});

        this.desactivarSpinner();
        this.updateTotals();
        this.forceRerender(); //Se refresca la tabla.
      }catch(error) {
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
          this.permisoRentabilidad = false;
          this.gestionAvisos(
            "warning",
            this.$t("tWarning"),
              this.$t(error.response.data.message),
            false,
            false
          );
        }
      }
      
    },
  },
  mounted() {
    //this.loading = true;
    this.activarSpinner();
    this.getProjectInfo();
    this.getLoggedInRoles();
    this.getTamSdmCliente();
    const user = JSON.parse(this.$store.getters.user);
    this.userLoggedInRoles = user.roles;
    this.getUserRoles();
    this.message = this.$t("lPlanningProgress");
    this.progressValue = 10;

    if(this.idDelProyecto == 0)
    {
      this.transparentSave();
    }

    tipoRentabilidadService
      .getAllTiposRentabilidadProyectoPlanning(this.proyecto.proyecto.idProyecto)
      .then((response) => {
        this.tiposRentabilidad = response.data;

        this.progressValue = 60;

        this.obtenerEjecucionesPlanning();
      });
      this.$forceUpdate();
  },
};
</script>
<style>
.v-date-picker-table .v-btn {
  padding: 4px 8px !important; /* Ajusta el padding para reducir el tamaño */
}

.v-date-picker-table .v-btn:hover {
  background-color: transparent !important; /* Elimina el fondo en hover */
  box-shadow: none !important; /* Evita que haya sombra en hover */
  padding: 4px 8px !important; /* Mantiene el padding reducido en hover */
}
</style>