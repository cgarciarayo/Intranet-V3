<template>
<div class="pt-3">
    <v-card class="rounded-xl"  color="background3" elevation="0">
    <v-row v-if="!flagConsultaEmpleado" class="ml-7 pt-7">
      <div>
        <h3>
          {{ infoGeneral.idProyecto }}       {{ infoGeneral.nombreProyecto }}             {{ infoGeneral.cliente }}
        </h3>
      </div>
    </v-row>
    <!-- Leyendas de tipos de estado de imputaciones -->
    <v-row class="mx-7 pt-10 pb-5 justify-start" no-gutters>
      <div class="mr-15">
        <span class="Disfrutada rounded pl-5 mr-2"></span>
        {{ $t("lCompletada") }}
      </div>
      <div class="mr-15">
        <span class="Validada rounded pl-5 mr-2"></span>
        {{ $t("lValidated") }}
      </div>
      <div class="mr-15">
        <span class="Rechazada rounded pl-5 mr-2" ></span>
        {{ $t("lRejected") }}
      </div>
      <div class="mr-15" >
        <span class="Cancelada rounded pl-5 mr-2" ></span>
        {{ $t("lModificada") }}
      </div>
      <div class="mr-15" >
        <span class="Horas_Totales rounded pl-5 mr-2" ></span>
        {{ $t("lTotalHours") }}
      </div>
      <div class="mr-15" v-if="flagConsultaEmpleado">
        <span class="Diferencia_horas rounded pl-5 mr-2"></span>
        {{ $t("lDifferentCalculatedHours") }}
      </div>
    </v-row>

    <v-row class="d-flex flex-row justify-space-between px-sm-5 mb-1">
      <v-row class="ml-3 mt-3">
        <v-subheader class="pr-0">{{this.$t('lRowsPerPage')}}</v-subheader>
        <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0" style="max-width: 90px"></v-select>
      </v-row>
      <v-row class="mr-0 d-flex flex-row justify-end mt-3">
        <v-subheader class="pr-5 d-none d-md-flex">{{ injectedItems.length -1 }} {{$t('lElementsFounded')}}</v-subheader>
        <p v-if="deshabilitarPaginacion(pageCount)" class="mb-0 mt-3 pr-0">{{$t('lGoToPage')}}</p>
        <v-select v-if="deshabilitarPaginacion(pageCount)"  v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0" style="max-width: 90px"></v-select>
      </v-row>
    </v-row>

    <v-data-table
        :headers="headersFinal"
        :disable-sort="true"
        :items="filteredItems"
        class="fluid-table px-sm-7 pb-5"
        :header-props="{ sortIcon: null }"
        hide-default-footer
        :class="{fluid_table_dark: isDark, fluid_table_light: !isDark, scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark, headerTablaDark: isDark, headerTablaLight: !isDark}"
        :items-per-page="itemsPerPage"
        :page.sync="page"
        @page-count="pageCount = $event"
    >
      <template v-if="!flagConsultaEmpleado" v-slot:body="{items}">
        <tr v-for="(item, i) in items" :key=i>
          <td
              v-for="header in headersFinal"
              class=" headcol centrar_texto pt-3 pb-3"
              :key="header.index"
              :class="item[header.value] ? estadoImputaciones[item[header.value].state !==0 ? item[header.value].state : ''] : ''"
          >
            <div v-if="header.value === 'idCiaEmpleado' " class="px-4" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              <span style="font-weight: bold;">{{ item.idCiaEmpleado }}</span>
            </div>
            <div v-else-if="header.value === 'empleados'" class="px-4" style="width: 260px !important;">
              <tooltip-tabla
                :tooltipText= "item.empleados"
                textMaxLength="17"
              ></tooltip-tabla>

            <!-- Puesto -->
            </div>
            <div v-else-if="header.value === 'puesto'" class="px-4" style="width: 260px !important;">
              <tooltip-tabla
                :tooltipText= "item.puesto"
                textMaxLength="17">
              </tooltip-tabla>
            </div>

            <div v-else-if="header.value === 'unidadEjecucion'" class="px-4" style="width: 260px !important;">
              <tooltip-tabla
                :tooltipText= "item.unidadEjecucion"
                textMaxLength="17"
              ></tooltip-tabla>

            </div>
            <div v-else-if="header.value === 'actividad' && item.actividad !== $t('lTotalHoursCalculated')" class="px-4"
                 style="width: 350px !important;">
              <tooltip-tabla
                :tooltipText= "item.actividad"
                textMaxLength="17"
              ></tooltip-tabla>

            </div>
            <div v-else-if="header.value === 'actividad' && item.actividad === $t('lTotalHoursCalculated')" class="px-4"
                 style="font-weight: bold; width: 300px !important">
              {{ item.actividad }}
            </div>
            <div v-else-if="header.value === 'total'" class="text-center px-4" style="width: 100px !important;">
              {{ item.total }}
            </div>
            <div v-else style="text-align: center"

            >
              {{item[header.value] ? item[header.value].horas : ''}}
            </div>
          </td>
        </tr>
      </template>

      <template v-else-if="flagConsultaEmpleado" v-slot:body="{ items }">
        <tr v-for="(item,i ) in items" :key=i>
          <td
              v-for="header in headersFinal"
              class="text-left headcol pt-3 pb-3"
              :key="header.codigo"
              :class="item[header.value] !== undefined ? estadoImputaciones[getIndexColor(item[header.value].color)] : 'Ninguno'"
          >
            <div v-if="header.value === 'codigo'" class="px-4" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              <span style="font-weight: bold;">{{ item.codigo }}</span>
            </div>
            <div v-else-if="header.value === 'nombre'" class="px-4" style="width: 260px !important;">
              <tooltip-tabla
                :tooltipText= "item.nombre"
                textMaxLength= "17"
              ></tooltip-tabla>
            </div>

            <!-- Puesto -->
            <div v-else-if="header.value === 'puesto'" class="px-4" style="width: 260px !important;">
              <tooltip-tabla
                :tooltipText= "item.puesto"
                textMaxLength= "17"
              ></tooltip-tabla>
            </div>

            <div v-else-if="header.value === 'unidadEjecucion'" class="px-4" style="width: 260px !important;">
              <tooltip-tabla
                :tooltipText= "item.unidadEjecucion"
                textMaxLength= "17"
              ></tooltip-tabla>
            </div>

            <div v-else-if="header.value === 'actividad' && item.actividad.value === 'Total horas imputadas'" class="px-4" style="width: 350px !important;">
              <tooltip-tabla
                  :tooltipText= "item.actividad.value"
                  textMaxLength= "17"
              ></tooltip-tabla>
            </div>
            <div v-else-if="header.value === 'actividad' && item.actividad !== 'Total horas imputadas' && item.actividad !== 'Total horas esperadas'" class="px-4" style="width: 350px !important;">
              <tooltip-tabla
                  :tooltipText= "item.actividad"
                  textMaxLength= "17"
              ></tooltip-tabla>
            </div>
            <div v-else-if="header.value === 'actividad' && item.actividad === 'Total horas imputadas'" class="px-4" style="font-weight: bold; width: 350px !important;">
              {{ item.actividad.value }}
            </div>
            <div v-else-if="header.value === 'actividad' && item.actividad === 'Total horas esperadas'"  class="px-4" style="font-weight: bold; width: 350px !important;">
              {{ item.actividad }}
            </div>
            <div v-else-if="header.value === 'total' && item.actividad === 'Total horas imputadas'" class="text-center px-4" style="width: 100px !important;">
              {{ item.value}}
            </div>
            <div v-else-if="header.value === 'total'" class="text-center px-4" style="width: 100px !important;">
              {{ getValue(item.total)}}
            </div>
            <div v-else class="text-center">
              <div v-if="item.actividad === 'Total horas esperadas' ">
                <div v-if="new Date(header.value).getDay() !== 0 && new Date(header.value).getDay() !== 6">
                    {{ item[header.value] ? item[header.value] : 8 }}
                </div>
                <div v-else>
                    {{ item[header.value] ? item[header.value] : 0 }}
                </div>
              </div>
              <div v-else-if="item.actividad === 'Total horas imputadas'">
                {{ item[header.value].value }}
              </div>
              <div v-else >
                {{ item[header.value] ? item[header.value].value : 0 }}
              </div>
            </div>
          </td>
        </tr>
      </template>
    </v-data-table>
  </v-card>

  <v-card color="background1" elevation="0" class="px-5">
    <v-row class="mt-3 d-flex flex-row justify-space-between">
      <v-col cols="auto">
        <v-row>
          <p class="mb-0 mt-3 pr-0">{{this.$t('lRowsPerPage')}}</p>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0" style="max-width: 90px"></v-select>
        </v-row>
      </v-col>
      <v-col cols="auto" class="custom-pagination" >
        <v-pagination v-if="deshabilitarPaginacion(pageCount)"  v-model="page" :length="pageCount" :total-visible="5" class="mt-n2"></v-pagination>
      </v-col>
      <v-col cols="auto" md="auto" v-if="deshabilitarPaginacion(pageCount)" class="mr-0">
        <v-row justify="end">
          <p class="mb-0 mt-3 pr-0">{{this.$t('lGoToPage')}}</p>
          <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0" style="max-width: 90px" ></v-select>
        </v-row>
      </v-col>
    </v-row>
  </v-card>

</div>
</template>

<script>
import TooltipTabla from '@/components/ui/TooltipTabla.vue'

export default {
  components: {
    TooltipTabla
  },
  props:{
    headersFinal:{type:Array, required:true},
    injectedItems:{type: Array, required:true},
    total:{type:Object, required:true},
    flagConsultaEmpleado:{type: Boolean, default: false},
    totalImputadoEmpleado:{type: Object},
    horasJornada:{type: Object},
    infoGeneral:{Type: Object},
    flagFiltro:{type: Boolean, default: false}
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
        "Modificada",
        "Diferencia_horas",        
        "Horas_Totales",
      ],


    }
  },
  methods:{
    horasTotales() {
      let pro = {};
      let header = this.headersFinal;
      header = header.slice(6, header.length);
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

          pro[index] = suma;

        }
      });
      this.total = pro;

    },
    deshabilitarPaginacion(pageCount){
      return pageCount !== 1;
    },
    getValue(item){
       return typeof(item)==="number" 
                  ? item
                   : item['value']
    },
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    getIndexColor(estado){
      switch (estado){
        case "Completada":
          return 2
        case "Modificada":
          return 1
        case "Rechazada":
          return 4 
        case "Validada":
          return 3
        case "Diferencia_horas":
          return 6
        case "Horas_Totales":
          return 2
      }
    },
    diferencia(index){
      let horasJornada = this.injectedItems[this.injectedItems.length-1]
      let totalImputadoEmpleado = this.injectedItems[this.injectedItems.length-2]
      if(horasJornada[index])
        return horasJornada[index] !== totalImputadoEmpleado[index] ? 'Diferencia_horas' : ''
      else
        return totalImputadoEmpleado[index] !== 0 ? 'Diferencia_horas' : ''
    }
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
    filteredItems(){
      return !this.flagFiltro 
        ? this.injectedItems
        : this.injectedItems.filter((e,i) => i !== this.injectedItems.length - 1)
    }
  }
}

</script>

