<template>
<div class="pt-3">

    <v-card class="rounded-xl"  color="background3" elevation="0">
    <v-row v-if="!flagConsultaEmpleado" class="ml-5 px-sm-5 pt-5">
      <div>
        <h3>
          {{ injectedItems[0].idProyecto }} - {{ injectedItems[0].nombreProyecto }} - Cliente:
          {{ injectedItems[0].cliente }}
        </h3>
      </div>
    </v-row>
    <!-- Leyendas de tipos de estado de imputaciones -->
    <v-row class="mx-8 pt-10 pb-5 justify-start" no-gutters>
      <div class="mr-15">
        <span class="disfrutada rounded pl-5 mr-2"></span>
        {{ $t("lCompletada") }}
      </div>
      <div class="mr-15">
        <span class="validada rounded pl-5 mr-2"></span>
        {{ $t("lValidated") }}
      </div>
      <div class="mr-15">
        <span class="rechazada rounded pl-5 mr-2" ></span>
        {{ $t("lRejected") }}
      </div>
      <div class="mr-15">
        <span class="cancelada rounded pl-5 mr-2" ></span>
        {{ $t("lModificada") }}
      </div>
      <div class="mr-15">
        <span class="diferencia_horas rounded pl-5 mr-2"></span>
        {{ $t("lDifferentCalculatedHours") }}
      </div>
    </v-row>

    <v-row class="d-flex flex-row justify-space-between px-sm-5">
      <v-row class="ml-3 mt-3">
        <v-subheader class="pr-0">{{this.$t('lRowsPerPage')}}</v-subheader>
        <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 selectSize"></v-select>
      </v-row>
      <v-row class="mr-0 d-flex flex-row justify-end mt-3">
        <v-subheader class="pr-5 d-none d-md-flex">{{ injectedItems.length }} {{$t('lElementsFounded')}}</v-subheader>
        <p class="mb-0 mt-3 pr-0">{{$t('lGoToPage')}}</p>
        <v-select disabled v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mr-1 mt-2 py-0 selectSize" ></v-select>
      </v-row>
    </v-row>

    <v-data-table
        :headers="headersFinal"
        :disable-sort="true"
        :items="injectedItems"
        class="fluid-table px-sm-5 pb-5"
        hide-default-footer
        :class="{fluid_table_dark: isDark, fluid_table_light: !isDark, scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark, headerTablaDark: isDark, headerTablaLight: !isDark}"
        :items-per-page="itemsPerPage"
        :page.sync="page"
        @page-count="pageCount = $event"
    >
      <template v-if="!flagConsultaEmpleado" v-slot:body="{ items }">
        <tr v-for="item in items" :key="item.index">
          <td
              v-for="header in headersFinal"
              class=" headcol centrar_texto pt-3 pb-3"
              :key="header.index"
          >
            <div v-if="header.value === 'idCiaEmpleado'" class="px-4">
              {{ item.empleados.idCiaEmpleado }}
            </div>
            <div v-else-if="header.value === 'empleados'" class="px-4">
              {{item.empleados.nombre + " " + item.empleados.primerApellido + " " + item.empleados.segundoApellido}}
            </div>
            <div v-else-if="header.value === 'unidadEjecucion'" class="px-4">
              {{ item.unidadEjecucion }}
            </div>
            <div v-else-if="header.value === 'actividad'" class="px-4">
              {{ item.empleados.actividad }}
            </div>
            <div v-else-if="header.value === 'total'" class="text-center px-4">
              {{ item.empleados.horasTotales }}
            </div>
            <div style="text-align: center" v-else-if="item.empleados.fechaImputacion.includes(header.value)"
                 :class="estadoImputaciones[item.empleados.horasImputadas[item.empleados.fechaImputacion.indexOf(header.value)].value]"
            >
              {{item.empleados.horasImputadas[item.empleados.fechaImputacion.indexOf(header.value)].key}}
            </div>
            <div style="text-align: center" v-else>
              0
            </div>
          </td>
        </tr>
        <tr class=" header totalcol">
          <td colspan="4" class="text-center">
            <b class="px-4">{{ $t("lTotalHoursCalculated") }}</b>
          </td>
          <td v-for="(header, i) in headersFinal.slice(4,headersFinal.length)" :key="i" class="pt-3 pb-3 text-center">
            <div v-if="header.value === 'total'" class="px-4 pt-3 pb-3">
              {{ total.total }}
            </div>
          </td>
        </tr>
      </template>

      <template v-else-if="flagConsultaEmpleado" v-slot:body="{ items }">
        <tr v-for="(item, i) in items" :key="i">
          <td
              v-for="header in headersFinal"
              class="text-left headcol pt-3 pb-3"
              :key="header.codigo"
          >
            <div v-if="header.value === 'codigo'" class="px-4">
              {{ item.codigo }}
            </div>
            <div v-else-if="header.value === 'nombre'" class="px-4">
              {{ item.nombre }}
            </div>
            <div v-else-if="header.value === 'unidadEjecucion'" class="px-4">
              {{ item.unidadEjecucion }}
            </div>
            <div v-else-if="header.value === 'actividad'" class="px-4">
              {{ item.actividad }}
            </div>
            <div v-else-if="header.value === 'total'" class="text-center px-4">
              {{ item.total }}
            </div>
            <div v-else class="text-center"
                 :class="item[header.value] !== undefined ? estadoImputaciones[getIndexColor(item[header.value].color)] : 'Ninguno'">
              {{ item[header.value] ? item[header.value].value : 0 }}
            </div>
          </td>
        </tr>
        <tr class="text-center totalcol">
          <td colspan="4" >
            <b>{{ $t("lTotalHoursCharged") }}</b>
          </td>
          <td v-for="(header, i) in headersFinal.slice(4,headersFinal.length)" :key="i" class="pt-3 pb-3">
            <div v-if="header.value === 'total'" class="px-4">
              {{ totalImputadoEmpleado[header.value] }}
            </div>
            <div v-else :class="diferencia(header.value)">
              {{ totalImputadoEmpleado[header.value] }}
            </div>
          </td>
        </tr>
        <!-- Para horas calculadas-->
        <tr class="text-center header totalcol pb-3">
          <td colspan="4">
            <b>{{ $t("lTotalexpectedHours") }}</b>
          </td>
          <td v-for="(header, i) in headersFinal.slice(4,headersFinal.length)" :key="i" class="Diferencia pt-3 pb-3">
            <div v-if="header.value === 'total'" class="px-4">
              {{horasJornada[header.value]}}
            </div>
            <div v-else>
              {{ horasJornada[header.value] ? horasJornada[header.value] : 0 }}
            </div>
          </td>
        </tr>
      </template>
    </v-data-table>
  </v-card>

  <v-card color="background1" elevation="0" class="px-5">
    <v-row class="mt-3">
      <v-col cols="12" md="3" >
        <v-row>
          <p class="mb-0 mt-3 pr-0">{{this.$t('lRowsPerPage')}}</p>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 selectSize"></v-select>
        </v-row>
      </v-col>
      <v-col cols="12" md="6" class="custom-pagination" >
        <v-pagination v-if="deshabilitarPaginacion(pageCount)"  v-model="page" :length="pageCount" :total-visible="5" class="mt-n2"></v-pagination>
      </v-col>
      <v-col cols="12" md="3" v-if="deshabilitarPaginacion(pageCount)" class="mr-0">
        <v-row justify="end">
          <p class="mb-0 mt-3 pr-0">{{this.$t('lGoToPage')}}</p>
          <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0 selectSize" ></v-select>
        </v-row>
      </v-col>
    </v-row>
  </v-card>

</div>
</template>

<script>


export default {
  props:{
    headersFinal:{type:Array, required:true},
    injectedItems:{type: Array, required:true},
    total:{type:Object, required:true},
    flagConsultaEmpleado:{type: Boolean, default: false},
    totalImputadoEmpleado:{type: Object},
    horasJornada:{type: Object},
  },
  data(){
    return{

      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],

      estadoImputaciones: [
        "background2",
        "Cancelada",
        "Disfrutada",
        "Validada",
        "Rechazada",
        "yellow lighten-1",
        "white",
      ],


    }
  },
  methods:{
    horasTotales() {
      let pro = {};
      let header = this.headersFinal;
      header = header.slice(5, header.length);
      Object.values(this.injectedItems).forEach(function(emp, index) {
        if (emp.length !== 0) {
          let suma = [];
          emp.forEach(function(imp) {
            imp.empleados.fechaImputacion.forEach(function(fecha, indexFecha) {
              suma[fecha] = isNaN(suma[fecha])
                  ? imp.empleados.horasImputadas[indexFecha].key
                  : suma[fecha] + imp.empleados.horasImputadas[indexFecha].key;
            });
            suma["total"] = isNaN(suma["total"])
                ? imp.empleados.horasTotales
                : suma["total"] + imp.empleados.horasTotales;
          });
          console.log(suma.total)
          pro[index] = suma;

        }
      });
      this.total = pro;

    },
    deshabilitarPaginacion(pageCount){
      if(pageCount==1){
        return false
      } else
        return true
    },
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    getIndexColor(estado){
      switch (estado){
        case "Completada":
          return 2
        break
        case "Modificada":
          return 1
        break
        case "Rechazada":
          return 4
        break
        case "Validada":
          return 3
        break
        default:
          return 6
        break
      }
    },
    diferencia(index){
      if(this.horasJornada[index])
        return this.horasJornada[index] != this.totalImputadoEmpleado[index] ? 'diferencia_horas' : ''
      else
        return this.totalImputadoEmpleado[index] != 0 ? 'diferencia_horas' : ''
    }
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  }
}

</script>

