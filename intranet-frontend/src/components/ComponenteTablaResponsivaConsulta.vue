<template>
  <div class="pt-3">
    <v-card
        elevation="0" class="rounded-xl  pb-3 mb-4" tile color="background3"
    >
      <v-row v-if="!flagConsultaEmpleado && !flagVacaciones" class="ml-5 px-sm-5 py-5">
        <div>
          <h3>
            {{ infoGeneral.idProyecto }} - {{ infoGeneral.nombreProyecto }} - Cliente:
            {{ infoGeneral.cliente }}
          </h3>
        </div>
      </v-row>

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
        <div class="pt-5">
          <span class="Diferencia_horas rounded pl-5 mr-2"></span>
          {{ $t("lDifferentCalculatedHours") }}
        </div>
      </v-row>

      <table id="tablaResumen" v-if="flagAbstract" class="ml-4 tablaResumen my-3 pt-8 pl-5 pr-3">
        <div class="class-table-abstract">
        <tr>
          <th scope="row" class="d-flex justify-start pl-2 border_top_left" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" style="width: 130px"><span class="d-flex justify-start">Estados</span> </th>
          <th :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" class=" pl-2 border_top_right "><span class="d-flex justify-start">Solicitudes</span></th>
        </tr>
        <tr>
          <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" ><v-icon dense class="mt-n1 mr-1">mdi-umbrella-beach-outline</v-icon><span>Disfrutada</span>  </th>
          <td style="width: 130px"><span class="d-flex justify-center">{{ Abstract.Disfrutada }}</span></td>
        </tr>
        <tr>
          <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" > <v-icon dense class="mt-n1 ml-n4 mr-1">mdi-account-check</v-icon><span>Validada</span> </th>
          <td style="width: 130px"><span class="d-flex justify-center">{{ Abstract.Validada }}</span></td>
        </tr>
        <tr>
          <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1">mdi-cancel</v-icon><span>Rechazada</span> </th>
          <td style="width: 130px"><span class="d-flex justify-center">{{ Abstract.Rechazada }}</span></td>
        </tr>
        <tr>
          <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"><v-icon dense class="mt-0 mr-1 ml-n1">mdi-close</v-icon><span>Cancelada</span> </th>
          <td style="width: 130px; "><span class="d-flex justify-center">{{ Abstract.Cancelada }}</span></td>
        </tr>
        <tr>
          <th scope="col" class=" border_bottom_left" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1 ml-n2">mdi-exclamation</v-icon><span>Pendiente</span></th>
          <td class=" border_bottom_right" style="width: 100px; "><span class="d-flex justify-center">{{ Abstract.Pendiente }}</span></td>

        </tr>
        </div>
        <div class="class-table-abstract-responsive pr-3">
          <tr >
            <th scope="row" class="d-flex justify-start pl-2 border_top_left border_bottom_left" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" style="width: 100px">Estados</th>
            <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" ><v-icon dense class="mt-n1 mr-1">mdi-umbrella-beach-outline</v-icon><span>Disfrutada</span>  </th>
            <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" > <v-icon dense class="mt-n1 mr-1">mdi-account-check</v-icon><span>Validada</span> </th>
            <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1">mdi-cancel</v-icon><span>Rechazada</span> </th>
            <th scope="col" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"><v-icon dense class="mt-0 mr-1">mdi-close</v-icon><span>Cancelada</span> </th>
            <th scope="col" class="border_top_right border_bottom_right" style="width: 130px" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}"> <v-icon dense class="mt-0 mr-1">mdi-exclamation</v-icon><span>Pendiente</span></th>
          </tr>
          <tr >
            <th scope="row" :class="{header_cell_abstract_dark: isDark, header_cell_abstract_light: !isDark}" class="d-flex justify-start pl-2 border_top_left border_bottom_left">Solicitudes</th>
            <td style="width: 130px"><span class="d-flex justify-center">{{ Abstract.Disfrutada }}</span></td>
            <td style="width: 130px"><span class="d-flex justify-center">{{ Abstract.Validada }}</span></td>
            <td style="width: 130px"><span class="d-flex justify-center">{{ Abstract.Rechazada }}</span></td>
            <td style="width: 130px; "><span class="d-flex justify-center">{{ Abstract.Cancelada }}</span></td>
            <td class="border_top_right border_bottom_right" style="width: 100px; "><span class="d-flex justify-center">{{ Abstract.Pendiente }}</span></td>
          </tr>
        </div>

      </table>


      <v-row class="d-flex flex-row justify-space-between px-sm-5">
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0">{{this.$t('lRowsPerPage')}}</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 selectSize"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-none d-md-flex">{{ dataTable.length -1 }} {{$t('lElementsFounded')}}</v-subheader>
          <p class="mb-0 mt-3 pr-0">{{$t('lGoToPage')}}</p>
          <v-select disabled v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mr-1 mt-2 py-0 selectSize" ></v-select>
        </v-row>
      </v-row>

      <v-container fluid>
        <v-data-table
            :headers="headers"
            :disable-sort="false"
            :items="dataTable"
            :expanded="expanded"
            :item-key="flagConsultaEmpleado || flagVacaciones ? 'codigo': 'key'"
            :class="{headerTablaDark: isDark, headerTablaLight: !isDark}"

            class="px-sm-5"
            show-expand
            mobile-breakpoint="830"
            @item-expanded="onExpand"
            hide-default-footer

            @page-count="pageCount = $event"
            :items-per-page="itemsPerPage"
            :page.sync="page"
        >

          <template v-slot:[`item.data-table-expand`]="{ item, expand, isExpanded }">
            <td v-if="item.actividad !==  'Hotas totales calculadas'" class="text-start">
              <v-btn icon
                     @click="expand(!isExpanded)"
                     class="v-data-table__expand-icon"
                     :class="{'v-data-table__expand-icon--active' : isExpanded}">
                <v-icon>mdi-chevron-down</v-icon>
              </v-btn>
            </td>
          </template>


          <template v-if="!flagConsultaEmpleado && !flagVacaciones" v-slot:expanded-item="{headers, item}" >
            <td :colspan="headers.length" style="max-width: 25px" class="pl-n6 pr-n6" >
              <v-simple-table class="mt-3 mb-3 class-table__inside" :class="{scrollBarHorizontal2_dark: isDark, scrollBarHorizontal2_light: !isDark}" >
                <v-data-table-header
                    class="header-size"
                    :class="{headerDark: isDark ,headerLight: !isDark}"
                    :headers="headersFinal.slice(5)"
                    disable-sort>
                </v-data-table-header>
                <td v-for="(i) in Object.values(item).slice(6)" :key="i.index" class="class-tables__cell"
                    :class="[estadoImputaciones[i.state]]">{{i.horas}}
                </td>
              </v-simple-table>
            </td>
          </template>

          <template v-else-if="flagConsultaEmpleado" v-slot:expanded-item="{headers, item}" >
            <td :colspan="headers.length" style="max-width: 25px" class="pl-n6 pr-n6" >
              <v-simple-table class="mt-3 mb-3 class-table__inside" :class="{scrollBarHorizontal2_dark: isDark, scrollBarHorizontal2_light: !isDark}" >
                <v-data-table-header
                    class="header-size"
                    :class="{headerDark: isDark ,headerLight: !isDark}"
                    :headers="headersFinal.slice(5)"
                    disable-sort>
                </v-data-table-header>
                <td  v-for="header in headersFinal.slice(5)" :key="header.codigo" class="class-tables__cell"
                     :class="item[header.value] !== undefined ? estadoImputaciones[getIndexColor(item[header.value].color)] : 'Ninguno'">
                  {{ item[header.value] ? item[header.value].value : 0 }}
                </td>
              </v-simple-table>
            </td>
          </template>

          <template v-else-if="flagVacaciones" v-slot:expanded-item="{headers, item}" >
            <td :colspan="headers.length" style="max-width: 25px" class="pl-n6 pr-n6" >
              <v-simple-table class="mt-3 mb-3 class-table__inside" :class="{scrollBarHorizontal2_dark: isDark, scrollBarHorizontal2_light: !isDark}" >
                <v-data-table-header
                    class="header-size"
                    :class="{headerDark: isDark ,headerLight: !isDark}"
                    :headers="headersFinal.slice(4)"
                    disable-sort>
                </v-data-table-header>
            <td  v-for="header in headersFinal.slice(4)" :key="header.codigo" class="class-tables__cell"
                 :class="item[header.value] !== undefined ? item[header.value].value : 'Ninguno'">
              {{ item[header.value] ? item[header.value].value : 0 }}
            </td>
            </v-simple-table>
            </td>
          </template>
        </v-data-table>
      </v-container>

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
  name: 'componenteTablaResponsivaConsulta',
  props: {
    dataTable:{Type:Array, required:true},
    infoGeneral:{Type: Object},
    headersFinal:{type:Array, required: true},
    flagConsultaEmpleado:{type:Boolean, default: false},
    flagVacaciones:{type:Boolean, default: false},
    Abstract: {type:Object},
    flagAbstract :{type: Boolean}
  },
  data() {
    return {
      // fixedHeader: [
      //   {text: this.$t("lCode"), align: 'left', sortable: false, value: 'idCiaEmpleado', class: "headerTableColor"},
      //   {text: this.$t("lEmployee"), value: 'empleados', sortable: false, class: "headerTableColor"},
      //   {text: this.$t("lEU"), value: 'unidadEjecucion', sortable: false, class: "headerTableColor"},
      //   {text: this.$t("lActivity"), value: 'actividad', sortable: false, class: "headerTableColor"},
      //   {text: this.$t("hTotal"), value: 'total', sortable: false, class: "headerTableColor"},
      //   {text: '', value: 'data-table-expand', sortable: false, filterable: false, class: "headerTableColor"}
      // ],
      // fixedHeaderEmpleado: [
      //   {text: this.$t("lCode"), align: 'left', sortable: false, value: 'codigo', class: "headerTableColor"},
      //   {text: this.$t("hProjectName"), value: 'nombre', sortable: false, class: "headerTableColor"},
      //   {text: this.$t("lEU"), value: 'unidadEjecucion', sortable: false, class: "headerTableColor"},
      //   {text: this.$t("lActivity"), value: 'actividad', sortable: false, class: "headerTableColor"},
      //   {text: this.$t("hTotal"), value: 'total', sortable: false, class: "headerTableColor"},
      //   {text: '', value: 'data-table-expand', sortable: false, filterable: false, class: "headerTableColor"}
      // ],
      estadoImputaciones: [
        "background2",
        "Cancelada",
        "Disfrutada",
        "Validada",
        "Rechazada",
        "yellow lighten-1",
        "white",
      ],
      expanded: [],

      page: 1,
      pageCount: 0,
      itemsPerPage: 5,
      itemsPerPageList: [5, 10, 15, 20],
    }
  },
  methods: {
    onExpand({item, value}) {
      // console.log(item, value);
    },
    clicked(value) {
      this.expanded.push(value)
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
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark
    },
    headers(){
      let headers = this.flagVacaciones ? this.headersFinal.slice(0,4) : this.headersFinal.slice(0,5)
      headers.push({text: '', value: 'data-table-expand', sortable: false, filterable: false, class: "headerTableColor"})
      return headers
    }
  }
}

</script>
<style>
.selectSize {
  max-width: 75px !important;
}
</style>