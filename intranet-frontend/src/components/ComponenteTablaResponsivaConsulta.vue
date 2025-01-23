<template>
  <div class="pt-3">
    <v-card
        elevation="0" class="rounded-xl  pb-3 mb-4" tile color="background3"
    >
      <v-row v-if="!flagConsultaEmpleado && !flagVacaciones" class="ml-3 px-sm-5 py-5">
        <div>
          <h3>
            {{ infoGeneral.idProyecto }} - {{ infoGeneral.nombreProyecto }} - Cliente:
            {{ infoGeneral.cliente }}
          </h3>
        </div>
      </v-row>

      <v-card-title v-if="flagSearch">
            <v-text-field class="text-field-class"
                          outlined v-model="dataSearched"
                          append-icon="mdi-magnify"
                          :label="$t('ttSearchByNameOrCode')"
                          single-line
                          hide-details
                          >
            </v-text-field>

        </v-card-title>

      <!-- Leyendas de tipos de estado de imputaciones -->
      <v-row v-if="!flagVacaciones" class="mx-8 pt-5 pb-5 justify-start" no-gutters>
        <div class="mr-15 pt-5">
          <span class="Disfrutada rounded pl-5 mr-2"></span>
          {{ $t("lCompletada") }}
        </div>
        <div class="mr-15 pt-5">
          <span class="Validada rounded pl-5 mr-2"></span>
          {{ $t("lValidated") }}
        </div>
        <div class="mr-15 pt-5">
          <span class="Rechazada rounded pl-5 mr-2" ></span>
          {{ $t("lRejected") }}
        </div>
        <div class="mr-15 pt-5">
          <span class="Cancelada rounded pl-5 mr-2" ></span>
          {{ $t("lModificada") }}
        </div>
        <div class="pt-5" v-if="flagConsultaEmpleado">
          <span class="Diferencia_horas rounded pl-5 mr-2"></span>
          {{ $t("lDifferentCalculatedHours") }}
        </div>
      </v-row>

      <v-row class="d-flex flex-row justify-center  mx-5">
      <table id="tablaResumen" v-if="flagAbstract" class="mt-8 mb-5 class-table-abstract" style="width: 100%">
        <tr>
          <th scope="row" class="d-flex justify-center pl-2 border_top_left" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" ><span class="d-flex justify-start">Estados</span> </th>
          <th :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" class=" pl-2 border_top_right "><span class="d-flex justify-center">Solicitudes</span></th>
        </tr>
          <tr>
            <th scope="col"   :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1 ml-n2">mdi-exclamation</v-icon><span>Pendiente</span></th>
            <td><span class="d-flex justify-center">{{ abstract.Pendiente }}</span></td>
          </tr>
          <tr>
            <th scope="col" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" > <v-icon dense class="mt-n1 ml-n4 mr-1">mdi-account-check</v-icon><span>Validada</span> </th>
            <td><span class="d-flex justify-center">{{ abstract.Validada }}</span></td>
          </tr>
        <tr>
          <th  scope="col"  :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" ><v-icon dense class="mt-n1 mr-1">mdi-umbrella-beach-outline</v-icon><span>Disfrutada</span>  </th>
          <td><span class="d-flex justify-center">{{ abstract.Disfrutada }}</span></td>
        </tr>

        <tr>
          <th scope="col"  :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1">mdi-cancel</v-icon><span>Rechazada</span> </th>
          <td ><span class="d-flex justify-center">{{ abstract.Rechazada }}</span></td>
        </tr>
        <tr>
          <th class=" border_bottom_left" scope="col"  :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"><v-icon dense class="mt-0 mr-1 ml-n1">mdi-close</v-icon><span>Cancelada</span> </th>
          <td class=" border_bottom_right" ><span class="d-flex justify-center">{{ abstract.Cancelada }}</span></td>
        </tr>
      </table>
      </v-row>

      <v-row class=" d-flex flex-row justify-center mx-5">
        <table id="tablaResumenResponsive" v-if="flagAbstract" style="width: 100%" class="class-table-abstract-responsive mt-8">
          <tr >
            <th scope="row" class="d-flex justify-start pl-2 border_top_left border_bottom_left " :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}">Estados</th>
            <th scope="col"  :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1">mdi-exclamation</v-icon><span>Pendiente</span></th>
            <th scope="col"  :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" > <v-icon dense class="mt-n1 mr-1">mdi-account-check</v-icon><span>Validada</span> </th>
            <th scope="col"  :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" ><v-icon dense class="mt-n1 mr-1">mdi-umbrella-beach-outline</v-icon><span>Disfrutada</span>  </th>
            <th scope="col"  :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1">mdi-cancel</v-icon><span>Rechazada</span> </th>
            <th scope="col" class="border_top_right border_bottom_right"  :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"><v-icon dense class="mt-0 mr-1 ">mdi-close</v-icon><span>Cancelada</span> </th>
          </tr>
          <tr >
            <th scope="row" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" class="d-flex justify-start pl-2 border_top_left border_bottom_left">Solicitudes</th>
            <td ><span class="d-flex justify-center">{{ abstract.Pendiente }}</span></td>
            <td ><span class="d-flex justify-center">{{ abstract.Validada }}</span></td>
            <td ><span class="d-flex justify-center">{{ abstract.Disfrutada }}</span></td>
            <td ><span class="d-flex justify-center">{{ abstract.Rechazada }}</span></td>
            <td class="border_top_right border_bottom_right"><span class="d-flex justify-center ">{{ abstract.Cancelada }}</span></td>
          </tr>
        </table>
      </v-row>


      <v-row class="d-flex flex-row justify-space-between px-sm-5">
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0 hide_element1000px">{{this.$t('lRowsPerPage')}}</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 " style="max-width: 90px"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-none d-md-flex">{{ dataTable.length }} {{$t('lElementsFounded')}}</v-subheader>
          <p class="mb-0 mt-3 pr-0 hide_element1000px">{{$t('lGoToPage')}}</p>
          <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0 " style="max-width: 90px" ></v-select>
        </v-row>
      </v-row>

      <v-container fluid>
        <v-data-table
            :headers="headers"
            :disable-sort="false"
            :items="filteredItems"    
            :expanded="expanded"
            :item-key="flagVacaciones || flagConsultaEmpleado ? 'codigo': 'key'"
            :class="{headerTablaDark: isDark, headerTablaLight: !isDark}"
            :header-props="{ sortIcon: null }"

            :search="dataSearched"
            class="px-sm-5"
            show-expand
            mobile-breakpoint="1100"
            @item-expanded="onExpand"
            hide-default-footer

            @page-count="pageCount = $event"
            :items-per-page="itemsPerPage"
            :page.sync="page"
            :no-data-text="$t('tNoDataAvailable')"
        >
          <template v-slot:[`item.actividad`]="{item}">
            {{ getValue(item.actividad) }}
          </template>
          <template v-slot:[`item.total`]="{item}">
            {{ getValue(item.total) }}
          </template>

          <template v-slot:[`item.codigo`]="{item}">
            <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              {{item.codigo}}
            </span>
          </template>

          <template v-slot:[`item.idCiaEmpleado`]="{item}">
            <span style="font-weight: bold" :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              {{item.idCiaEmpleado}}
            </span>
          </template>

          <!-- puesto -->
          <template v-slot:[`item.puesto`]="{item}">
            <span :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
              {{item.puesto}}
            </span>
          </template>

          <template v-slot:[`item.data-table-expand`]="{ item, expand, isExpanded }">
            <td v-if="item.actividad !==  'Total horas calculadas'" class="text-start">
              <v-btn icon
                     @click="expand(!isExpanded)"
                     class="v-data-table__expand-icon"
                     :class="{'v-data-table__expand-icon--active' : isExpanded}">
                <v-icon>mdi-chevron-down</v-icon>
              </v-btn>
            </td>
          </template>


          <template v-if="!flagConsultaEmpleado && !flagVacaciones" v-slot:expanded-item="{headers, item}" >
            <td :colspan="headers.length" class="setMaxWidth-tableInside">
              <v-simple-table class="mt-3 mb-3" :class="{scrollBarHorizontal2_dark: isDark, scrollBarHorizontal2_light: !isDark}" >
                <v-data-table-header
                    class="header-size"
                    :class="{headerDark: isDark ,headerLight: !isDark}"
                    :headers="headersFinal.slice(5)"
                    disable-sort>
                </v-data-table-header>
                <td v-for="(i) in Object.values(item).slice(6)" :key="i.index" class="class-tables__cell class_border"
                    :class="[estadoImputaciones[i.state]]"
                      style="border-top: thin solid rgba(0,0,0,.12) !important;
                          border-bottom: thin solid rgba(0,0,0,.12) !important;">
                        {{i.horas}}
                </td>
              </v-simple-table>
            </td>
          </template>

          <template v-else-if="flagConsultaEmpleado" v-slot:expanded-item="{headers, item}" >
            <td :colspan="headers.length" class="setMaxWidth-tableInside" >
              <v-simple-table class="mt-3 mb-3 class-table__inside" :class="{scrollBarHorizontal2_dark: isDark, scrollBarHorizontal2_light: !isDark}" >
                <v-data-table-header
                    class="header-size"
                    :class="{headerDark: isDark ,headerLight: !isDark}"
                    :headers="headersFinal.slice(4)"
                    disable-sort>
                </v-data-table-header>
                <td  v-for="header in headersFinal.slice(4)" :key="header.codigo" class="class-tables__cell "
                    :class="getColor(item, header)"
                     style=" border-top: thin solid rgba(0,0,0,.12) !important;
                          border-bottom: thin solid rgba(0,0,0,.12) !important;">
                  <div v-if="item.actividad === 'Total horas esperadas' ">
                    <div v-if="new Date(header.value).getDay() !== 0 && new Date(header.value).getDay() !== 6">
                        {{ item[header.value] ? item[header.value] : 8 }}
                    </div>
                    <div v-else>
                        {{ item[header.value] ? item[header.value] : 0 }}
                    </div>
                  </div>
                  <div v-else >
                    {{ item[header.value] ? item[header.value].value : 0 }}
                  </div>
                </td>
              </v-simple-table>
            </td>
          </template>

          <template v-else-if="flagVacaciones" v-slot:expanded-item="{headers, item}" >
            <td :colspan="headers.length" class="setMaxWidth-tableInside">
              <v-simple-table class="mt-3 mb-3 class-table__inside" :class="{scrollBarHorizontal2_dark: isDark, scrollBarHorizontal2_light: !isDark}" >
                <v-data-table-header
                    class="header-size"
                    :class="{headerDark: isDark ,headerLight: !isDark}"
                    :headers="headersFinal.slice(4)"
                    disable-sort>
                </v-data-table-header>
            <td  v-for="header in headersFinal.slice(4)" :key="header.codigo" class="class-tables__cell "
                 style=" border-top: thin solid rgba(0,0,0,.12) !important;
                          border-bottom: thin solid rgba(0,0,0,.12) !important;"
                 :class="item[header.value] !== 0 ? item[header.value] : 'white'">
              {{ item[header.value] }}
            </td>
            </v-simple-table>
            </td>
          </template>
        </v-data-table>
      </v-container>

    </v-card>
    <v-card color="background1" elevation="0" class="px-5">
      <v-row class="mt-3 d-flex flex-row justify-space-between">
        <v-col cols="auto">
          <v-row>
            <p class="mb-0 mt-3 pr-0 hide_element1000px">{{this.$t('lRowsPerPage')}}</p>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 hide_element1000px" style="max-width: 90px"></v-select>
          </v-row>
        </v-col>
        <v-col cols="auto" class="custom-pagination" >
          <v-pagination v-if="deshabilitarPaginacion(pageCount)"  v-model="page" :length="pageCount" :total-visible="5" class="mt-n2"></v-pagination>
        </v-col>
        <v-col cols="auto" md="auto" v-if="deshabilitarPaginacion(pageCount)" class="mr-0">
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0 hide_element1000px">{{this.$t('lGoToPage')}}</p>
            <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0 hide_element1000px" style="max-width: 90px" ></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>

  </div>
</template>
<script>
export default {
  name: 'componenteTablaResponsivaConsulta',
  props: {
    dataTable:{Type:Array, required:true},
    infoGeneral:{Type: Object},
    headersFinal:{type:Array, required: true},
    flagConsultaEmpleado:{type:Boolean, default: false},
    flagVacaciones:{type:Boolean, default: false},
    abstract: {type:Object},
    flagAbstract :{type: Boolean},
    flagSearch: {type: Boolean},
    flagFiltro:{type: Boolean, default: false}
  },
  data() {
    return {
      estadoImputaciones: [
        "background3",
        "Cancelada",
        "Disfrutada",
        "Validada",
        "Rechazada",
        "Modificada",
        "white",
      ],
      expanded: [],

      page: 1,
      pageCount: 0,
      itemsPerPage: 5,
      itemsPerPageList: [5, 10, 15, 20],
      dataSearched: ''
    }
  },
  methods: {
    getColor(item, header){
      if(item.actividad !== 'Total horas imputadas'){
          return this.estadoImputaciones[this.getIndexColor(item[header.value])]
      }else if(item[header.value].value !== 0){

          return this.diferencia(header.value)
      }
    },
    getValue(item){
       return typeof(item)==="object" 
                  ? item.value
                   : item
    },
    onExpand({item, value}) {

    },
    clicked(value) {
      this.expanded.push(value)
    },
    deshabilitarPaginacion(pageCount){
      return pageCount != 1;
    },
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    getIndexColor(data){
      let estado = data !== undefined ? data.color : ''
      switch (estado){
        case "Completada":
          return 2
        case "Modificada":
          return 1
        case "Rechazada":
          return 4
        case "Validada":
          return 3
        default:
          return 0
      }
    },
    diferencia(index){
      let horasJornada = this.dataTable[this.dataTable.length-1]
      let totalImputadoEmpleado = this.dataTable[this.dataTable.length-2]
      if(horasJornada[index])
        return horasJornada[index] != totalImputadoEmpleado[index] ? 'Diferencia_horas' : 'white'
      else
        return totalImputadoEmpleado[index] != 0 ? 'Diferencia_horas' : 'white'
    }
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark
    },
    headers(){
      let headers 
      if(this.flagConsultaEmpleado){
        headers = this.headersFinal.slice(0,4)
        headers.push({text: '', value: 'data-table-expand', sortable: false, filterable: false, class: "headerTableColor"})
        return headers
      }else 
        headers = this.headersFinal.slice(0,5)
        headers.push({text: '', value: 'data-table-expand', sortable: false, filterable: false, class: "headerTableColor"})
        return headers
    },
    filteredItems(){
      return !this.flagFiltro 
        ? this.dataTable
        : this.dataTable.filter((e,i) => i !== this.dataTable.length - 1)
    }
  }
}

</script>
<style>

</style>