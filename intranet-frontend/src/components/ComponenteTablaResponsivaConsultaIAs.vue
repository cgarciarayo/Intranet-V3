<template>
  <div class="pt-3">
    <v-card
        elevation="0" class="rounded-xl  pb-3 mb-4" tile color="background3"
    >
      <v-row class="ml-5 px-sm-5 py-5">
        <div>
          <h3>
            {{ infoGeneral.idProyecto }} - {{ infoGeneral.nombreProyecto }} - Cliente:
            {{ infoGeneral.cliente }}
          </h3>
        </div>
      </v-row>

      <v-card-subtitle>
        <!-- Leyendas de tipos de estado de imputaciones -->
        <v-row class="px-sm-5">
          <v-col a>
            {{ $t("lDifferentCalculatedHours") }}
            <span
                style="background-color:#C44437; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col >
            {{ $t("lModificada") }}
            <span
                style="background-color:#AED6F1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col>
            {{ $t("lCompletada") }}
            <span
                style="background-color:#2874A6; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col>
            {{ $t("lRejected") }}
            <span
                style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col>
            {{ $t("lValidated") }}
            <span
                style="background-color:#7DCEA0;  padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
        </v-row>
      </v-card-subtitle>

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
            :headers="fixedHeader"
            :disable-sort="false"
            :items="dataTable"
            :expanded="expanded"
            item-key="key"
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


          <template v-slot:expanded-item="{headers, item}" >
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
  name: 'componenteTablaResponsivaConsultaIAs',
  props: {
    dataTable:{Type:Array, required:true},
    infoGeneral:{Type: Object, required:true},
    headersFinal:{type:Array, required: true},


  },
  data() {
    return {
      fixedHeader: [
        {
          text: 'Código',
          align: 'left',
          sortable: false,
          value: 'idProyecto',
        },
        {text: 'Empleado', value: 'empleados', sortable: false},
        {text: 'Unidad de ejecución', value: 'unidadEjecucion', sortable: false},
        {text: 'Actividad', value: 'actividad', sortable: false},
        {text: 'Total', value: 'total', sortable: false},
        {text: '', value: 'data-table-expand', sortable: false, filterable: false}
      ],
      estadoImputaciones: [
        "background2",
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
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
      console.log(item, value);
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
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark
    }
  }
}

</script>
<style>
.selectSize {
  max-width: 75px !important;
}
</style>