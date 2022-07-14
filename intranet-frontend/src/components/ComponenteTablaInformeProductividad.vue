<template>
  <div id="componente-tabla-informe-productividad" v-if="this.elements.length > 0">
    <v-card
        elevation="0" color="background3"
        v-for="(report, nReport) in elements"
        :key="report.empleado.idCiaEmpleado"
        class="rounded-xl mt-5 mx-3 card-consultas">
        <span xlass="card-consultas">
          <h3 class="pl-3 pt-3">
          {{ report.empleado.idCiaEmpleado }} - {{ report.empleado.nombre }}
          {{ getSurnames(report.empleado) }} </h3>
        </span>
      <v-card-subtitle>
        <v-card-subtitle class="pa-0 ma-0">
          <v-row>
            <v-col cols="auto">
              <span class="Completada-fondo"></span>
              <label>{{$t('lCompletado')}}</label>
            </v-col>
            <v-col cols="auto">
              <span class="Validada-fondo"></span>
              <label>{{$t('lValidado')}}</label>
            </v-col>
            <v-col cols="auto">
              <span class="Rechazada-fondo"></span>
              <label>{{$t('lRechazado')}}</label>
            </v-col>
            <v-col cols="auto">
              <span class="Modificada-fondo"></span>
              <label>{{$t('lModificado')}}</label>
            </v-col>
            <v-col cols="auto">
              <span class="Pendiente-fondo"></span>
              <label>{{$t('lPending')}}</label>
            </v-col>
          </v-row>
        </v-card-subtitle>
      </v-card-subtitle>
      <v-card-text width="100" class="ma-0 pa-0">
        <v-container fluid
                     class="ma-0 pa-0"
                     :id="nReport.toString()"
                     :ref="nReport.toString()"
        >
          <v-simple-table width="100" :class="isDark? 'ma-0 pa-0 scrollBarHorizontal1_dark' : 'ma-0 pa-0 scrollBarHorizontal1_light'">
            <thead>
            <tr>
              <th style="min-width: 95px;position: sticky;left: 0;z-index: 2;" scope="col" rowspan="2" :class="isDark? 'texto-total-dark-left headerTableColor' : 'texto-light headerTableColor'">{{ $t("hFatherProjectCode") }}</th>
              <th style="min-width: 85px;position: sticky;left: 95px;z-index: 2;" scope="col" rowspan="2" :class="isDark? 'texto-total-dark-left headerTableColor' : 'texto-light headerTableColor'">{{ $t("hCode") }}</th>
              <th style="min-width: 140px;position: sticky;left: 180px;z-index: 2;" scope="col" rowspan="2" :class="isDark? 'texto-total-dark-left headerTableColor' : 'texto-light headerTableColor'">{{ $t("lProject") }}</th>
              <th style="min-width: 150px;position: sticky;left: 320px;z-index: 2;" scope="col" rowspan="2" :class="isDark? 'texto-total-dark-left headerTableColor' : 'texto-light headerTableColor'">{{ $t("lType") }}</th>
              <th style="min-width: 125px;position: sticky;left: 470px;z-index: 2;" scope="col" rowspan="2" :class="isDark? 'texto-total-dark-left headerTableColor' : 'texto-light headerTableColor'">{{ $t("lEU") }}</th>
              <th style="min-width: 105px;position: sticky;left: 595px;z-index: 2;" scope="col" rowspan="2" :class="isDark? 'texto-total-dark-left headerTableColor' : 'texto-light headerTableColor'">{{ $t("lClient") }}</th>
              <th style="min-width: 185px;position: sticky;left: 700px;z-index: 2;" scope="col" rowspan="2" :class="isDark? 'texto-total-dark-left headerTableColor' : 'texto-light headerTableColor'" v-show="withActivity">
                {{ $t("lActivity") }}
              </th>
              <th
                  :class="isDark? 'texto-total-dark headerTableColor' : 'texto-light text-center headerTableColor'"
                  :colspan="mes.imputaciones.length + 1"
                  v-for="mes in report.imputacionesSemanales[0]
                      .imputacionesMes"
                  :key="mes.month + mes.year"
              >
                {{ mes.month }} {{ mes.year }}
              </th>
              <th
                  v-for="mes in report.imputacionesSemanales[0]
                      .imputacionesMes"
                  :key="mes + Math.random()"
              ></th>
            </tr>
            <tr>
              <template v-for="(estadosMes, keyMes) in report.estados">
                <th
                    v-for="(imputacion, indexHE) in estadosMes.estados"
                    :class="isDark? imputacion + ' font-weight-bold text-center headerTableColor' : imputacion + ' font-weight-bold text-center headerTableColor'"
                    :key="report.empleado.idCiaEmpleado + estadosMes.month + indexHE"
                    style="z-index: 1; width: 60px"
                >
                  {{ indexHE + 1 }}ª sem
                </th>
                <th :key="keyMes + estadosMes.month"
                    :class="isDark? 'font-weight-bold texto-total-dark headerTableColor' : 'font-weight-bold texto-light text-center headerTableColor'"
                    style="z-index: 1"
                >
                  {{ $t("hTotal") }}
                </th>
              </template>
            </tr>
            </thead>
            <tbody>
            <tr
                v-for="(imputacion, index) in report.imputacionesSemanales"
                :key="index + imputacion.idProyecto + imputacion.actividad"
            >
              <td style="position: sticky;left: 0;z-index: 2;" :class="isDark? 'fondo-dark text-center font-weight-bold' : 'fondo-light text-center font-weight-bold'">{{ imputacion.idProyectoPadre }}</td>
              <td style="position: sticky;left: 95px;z-index: 2;" :class="isDark? 'fondo-dark texto-total-light font-weight-bold' : 'fondo-light texto-total-light font-weight-bold'">{{ imputacion.idProyecto }}</td>
              <td style="position: sticky;left: 180px;z-index: 2;" :class="isDark? 'fondo-dark' : 'fondo-light'">
                <template  v-if="imputacion.proyecto !== null && imputacion.proyecto.length > 20">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.proyecto.substring(0,20) + "..." }}</span>
                    </template>
                    <span>{{imputacion.proyecto}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.proyecto}}</template>
              </td>
              <td style="position: sticky;left: 320px;z-index: 2;" :class="isDark? 'fondo-dark' : 'fondo-light'">{{ imputacion.tipoProyecto }}</td>
              <td style="position: sticky;left: 470px;z-index: 2;" :class="isDark? 'fondo-dark' : 'fondo-light'" >
                <template  v-if="imputacion.unidadEjecucion !== null && imputacion.unidadEjecucion.length > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.unidadEjecucion.substring(0,35) + "..." }}</span>
                    </template>
                    <span>{{imputacion.unidadEjecucion}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.unidadEjecucion}}</template>
              </td>
              <td style="position: sticky;left: 595px;z-index: 2;" :class="isDark? 'fondo-dark' : 'fondo-light'">
                <template  v-if="imputacion.cliente !== null && imputacion.cliente.length > 25">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.cliente.substring(0,25) + "..." }}</span>
                    </template>
                    <span>{{imputacion.cliente}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.cliente}}</template>
              </td>
              <td style="position: sticky;left: 700px;z-index: 2;" :class="isDark? 'fondo-dark' : 'fondo-light'" v-show="withActivity">{{ imputacion.actividad }}</td>
              <template
                  v-for="(imputacionMes,
                    indexMes) in imputacion.imputacionesMes"
              >
                <td
                    class="text-center"
                    v-for="(totalHoras,
                      indexH) in imputacionMes.imputaciones"
                    :key="indexH + Math.random() + totalHoras.totalHoras"
                >
                  {{ totalHoras.totalHoras }}
                </td>
                <td :class="isDark? 'texto-total-dark font-weight-bold headerTableColor' : 'texto-total-light font-weight-bold headerTableColor'" :key="'total-' + indexMes">
                  {{
                      sumaFilaMes(imputacionMes.imputaciones)
                  }}
                </td>
              </template>
            </tr>
            <tr>
              <td style="position: sticky;left: 0;z-index: 2;" :class="isDark? 'fondo-dark text-right font-weight-bold' : 'fondo-light text-right font-weight-bold'" :colspan="colspanTotal">
                {{ $t("lTotalHours") }}
              </td>
              <template v-for="(total, keyMes) in totalRow(report)">
                <td
                  v-if="(keyMes+1)%6 !== 0"
                  :key="keyMes"
                  class="text-center font-weight-black"
                  style="z-index: 1"
                >
                  {{
                    total
                  }}
                </td>
                <td
                    v-else
                    :key="keyMes"
                    class="headerTableColor texto-total-light font-weight-black"
                    style="z-index: 1"
                >
                  {{
                    total
                  }}
                </td>
              </template>
            </tr>
            </tbody>
          </v-simple-table>
        </v-container>
      </v-card-text>
    </v-card>
  </div>
</template>

<script>
import validations from "@/mixins/validations";
export default {
  name: "ComponenteTablaInformeProductividad",
  props:{
    elements:{type:Array, required: true},
    withActivity:{type:Boolean, required: true}
  },
  data() {
    return {
      dialogLoadSpinner: false,
      message: '',
      activitiesIdsSelected: [],
      employeesIdsCiaSelected: [],
      executionUnitsIdsSelected: [],
      projectsIdsSelected: [],
      productivityReports: [],
      fechaInicioAux: "",
      fechaFinAux: "",
      rules: validations,
      totalColumna: Array.from(Array(99), _ => Array(99).fill(0)),
      colspanTotal: 6,
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: -1 },
        ],
      },
      productivityReportsHeaders: [
        { text: this.$t("lCode"), value: "idProyecto", align: "start", width:'10%'},
        { text: this.$t("lProject"), value: "proyecto.nombre", align: "start", width:'25%' },
        { text: this.$t("lCode"), value: "idProyecto", align: "start", width:'35%' },
        { text: this.$t("lCode"), value: "idProyecto", align: "start" , width:'20%'},
      ],
      headerTableDark: "headerTableColor text--white",
      headerTableLight: "headerTableColor text--black"
    }
  },
  methods:{
    getSurnames(empleado) {
      let apellidos = empleado.primerApellido;
      if (
          empleado.segundoApellido !== null &&
          empleado.segundoApellido !== ""
      ) {
        apellidos = empleado.primerApellido + " " + empleado.segundoApellido;
      }
      return apellidos;
    },
    getEstadoClass(estado) {
      let color;
      switch (estado) {
        case "Validada":
          color = "green--text";
          break;
        case "Modificada":
          color = "green--text";
          break;
        case "Pendiente":
          color = "green--text";
          break;
        case "Rechazada":
          color = "red--text";
          break;
        case "Completada":
          color = "blue--text";
          break;
        default:
          color = "";
      }
      return "text-center " + color;
    },
    sumaFilaMes(listaHoras) {
      let total = 0;
      listaHoras.forEach((horas) => {
        total += horas.totalHoras;
      });
      return total;
    },
    sumaColumna(col) {

      console.log(this.$refs)
      if (this.elements.length === 0) {
        return;
      }
      let div = this.$refs[0][0];
      let tab = div.getElementsByTagName("TABLE")[0];
      let n = tab.rows.length;
      let i,
          s = null,
          tr,
          td;

      if (col < 0) {
        return null;
      }

      s = 0;
      for (i = 2; i < n - 1; i++) {
        tr = tab.rows[i];
        if (tr.cells.length > col + 7) {
          td = tr.cells[col + 7];
          s += parseFloat(td.innerText);
        }
      }
      return s;
    },
    getColor (estado) {
      if (estado === 'Baja') return 'red'
      else if (estado === 'Media') return 'yellow'
      else return 'green'
    },

    formatterEuro(value) {
     let result = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR'})

     return result.format(value)
    },

    colorStates(item){
      switch (item.estadoImputacion.idEstadoImputacion) {
        case 1:
          return "#F5B7B1"
        case 2:
          return  "#2874A6"
        case 3:
          return  "#7DCEA0"
        case 4:
          return "#F5B7B1"
        case 5:
          return "#AED6F1"
        case 6:
          return "#F5B7B1"
      }
    },
    totalRow(report) {
      if (this.elements.length === 0) {
        return;
      }
      let totalColumnaAux = [];
      let nSemana
      let nMes
      let primera = true
      let totalMes
      let nTotales
      for (let imputacionSemanal of report.imputacionesSemanales) {
        nMes = 0
        nTotales = 0
        for (let imputacionMes of imputacionSemanal.imputacionesMes) {
          nSemana = 0
          totalMes = 0
          for (let imputacion of imputacionMes.imputaciones) {
            if (primera) {
              totalColumnaAux.push(0)
            }
            totalColumnaAux[(nMes * 5) + nSemana + nTotales] += imputacionSemanal.imputacionesMes[nMes].imputaciones[nSemana].totalHoras
            totalMes += totalColumnaAux[(nMes * 5) + nSemana + nTotales]
            nSemana++
          }
          if (primera) {
            totalColumnaAux.push(0)
          }
          totalColumnaAux[(nMes * 5) + nSemana + nTotales] += totalMes
          nTotales++
          nMes++;
        }
        primera = false
      }
      return totalColumnaAux
    }
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
  },
  watch: {
    withActivity: function() {
      if (this.withActivity === false) {
        this.activitiesIdsSelected = [];
        this.colspanTotal = 6;
      } else {
        this.colspanTotal = 7;
      }
    }
  }
}
</script>

<style scoped>
.v-data-table  .v-data-table__wrapper table thead tr th{
  font-size: 14px!important;
}

</style>