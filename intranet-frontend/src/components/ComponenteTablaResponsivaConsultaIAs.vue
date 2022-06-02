<template>
  <div class="class_tables_responsive pt-3">
    <v-col cols="12" class="ml-n1 mt-3" v-for="(value, key, index) in injectedItems"
           :key="value.index">
  <v-card
      elevation="0" class="rounded-xl  pb-3 mb-4" tile color="background3"
      >
    <v-row class="ml-5 px-sm-5 py-5">
      <div>
        <h3>
          {{ key }} - {{ value[0].nombreProyecto }} - Cliente:
          {{ value[0].cliente }}
        </h3>
      </div>
    </v-row>
    <v-card-subtitle>
      <!-- Leyendas de tipos de estado de imputaciones -->
      <v-row class="px-sm-5">
        <v-col align="end">
          {{ $t("lDifferentCalculatedHours") }}
          <span
              style="background-color:#C44437; padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
        <v-col align="end">
          {{ $t("lModificada") }}
          <span
              style="background-color:#AED6F1; padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
        <v-col align="end">
          {{ $t("lCompletada") }}
          <span
              style="background-color:#2874A6; padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
        <v-col align="end">
          {{ $t("lRejected") }}
          <span
              style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
        <v-col align="end">
          {{ $t("lValidated") }}
          <span
              style="background-color:#7DCEA0;  padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
      </v-row>
    </v-card-subtitle>

    <v-row class="d-flex flex-row justify-space-between px-sm-5">
      <v-row class="ml-3 mt-3">
        <v-subheader class="pr-0">Filas por página</v-subheader>
        <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 selectSize"></v-select>
      </v-row>
      <v-row class="mr-0 d-flex flex-row justify-end mt-3">
        <v-subheader class="pr-5 d-none d-md-flex">{{value.length}} Elementos encontrados</v-subheader>
        <p class="mb-0 mt-3 pr-0">Ir a la página</p>
        <v-select disabled v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mr-1 mt-2 py-0 selectSize" ></v-select>
      </v-row>
    </v-row>
    <v-container fluid>
      <v-data-table
          :headers="fixedHeader"
          :disable-sort="false"
          :items="itemsMapped[index]"
          :expanded="expanded"
          item-key="empleados"
          :class="{headerTablaDark: isDark, headerTablaLight: !isDark}"
          class="px-sm-5"
          show-expand
          mobile-breakpoint="830"
          @item-expanded="onExpand"
          hide-default-footer
          :items-per-page="itemsPerPage"
          :page.sync="page"
      >

        <template #item.data-table-expand="{ item, expand, isExpanded }">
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

          <td v-for="(i) in Object.values(item).slice(5)" :key="i.index" class="class-tables__cell"
              :class="[estadoImputaciones[i.state]]">{{i.horas}}
          </td>
          </v-simple-table>

          </td>

        </template>
      </v-data-table>
      <!--       <ComponenteTablaResponsivaConsultaIAs :headers="headersFinal.slice(5)" :itemsTable="itemsTable"></ComponenteTablaResponsivaConsultaIAs> -->
    </v-container>

  </v-card>

    <v-card color="background1" elevation="0" class="px-sm-5" >
      <v-row class="d-flex flex-row justify-space-between">
        <v-row class="ml-3">
          <v-subheader class="pr-0">Filas por página</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 selectSize"></v-select>
        </v-row>
        <v-pagination v-model="page" :length="pageCount"></v-pagination>
        <v-row class="mr-0 d-flex flex-row justify-end">
          <v-subheader class="pr-5 d-none d-md-flex">{{injectedItems.length}} Elementos encontrados</v-subheader>
          <p class="mb-0 mt-3 pr-0">Ir a la página</p>
          <v-select disabled v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mr-1 mt-2 py-0 selectSize" ></v-select>
        </v-row>
      </v-row>
    </v-card>
    </v-col>

  </div>
</template>
<script>
export default {
  name: 'TablaResponsivaConsultaIAs',
  props:{
    injectedItems:{type:Object, required: true},
    headersFinal:{type:Array, required: true},
    itemsMapped:{type:Array, required: true},
    horasImputadas:{Type:Array, required:true}
  },
  data(){
    return{
      fixedHeader: [
        {
          text: 'Código',
          align: 'left',
          sortable: false,
          value: 'idProyecto',
        },
        { text: 'Empleado', value: 'empleados' , sortable: false},
        { text: 'Unidad de ejecución', value: 'unidadEjecucion', sortable: false },
        { text: 'Actividad', value: 'actividad', sortable: false },
        { text: 'Total', value: 'total',sortable: false },
        { text: '', value: 'data-table-expand', sortable: false, filterable: false }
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

      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
    }
  },
  methods:{
    onExpand({ item, value }) {
      console.log(item, value);
    },
    clicked (value) {
      this.expanded.push(value)
    },
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
    elementsFinded(){
      return this.itemsMapped.length
    }
  },
}

</script>
<style>
.selectSize {
  max-width: 75px !important;
}
</style>