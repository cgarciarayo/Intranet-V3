<template>
  <div class="pt-3">
      <v-card class="rounded-xl"  color="background3" elevation="0">
      <v-row class="d-flex flex-row justify-space-between px-sm-5 mb-1">
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0">{{this.$t('lRowsPerPage')}}</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0" style="max-width: 90px"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">          
          <v-subheader class="pr-5 d-none d-md-flex">{{ dataTable.length }} {{$t('lElementsFounded')}}</v-subheader>
          <p class="mb-0 mt-3 pr-0">{{$t('lGoToPage')}}</p>
          <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0" style="max-width: 90px"></v-select>
        </v-row>
      </v-row>
  
      <v-data-table
          :headers="headersFinal"
          :disable-sort="true"
          :items="filteredItems"
          class="px-sm-7 pb-5"
          :header-props="{ sortIcon: null }"
          hide-default-footer
          :class="{fluid_table_dark: isDark, fluid_table_light: !isDark, scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark, headerTablaDark: isDark, headerTablaLight: !isDark}"
          :items-per-page="itemsPerPage"
          :page.sync="page"
          @page-count="pageCount = $event"
          :key="componenteKey"
          :no-data-text="$t('tNoDataAvailable')"
      >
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
          <v-pagination v-model="page" :length="pageCount" :total-visible="5" class="mt-n2"></v-pagination>
        </v-col>
        <v-col cols="auto" md="auto" class="mr-0">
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

  export default {
    name: "ComponenteTablaConsultaVacaciones",

    props:{
      dataTable: {Type: Array},
      headersFinal:{Type:Array, required:true},
      injectedItems:{Type: Array, required:true}
    },

    data(){
      return{  
        page:1,
        pageCount:0,
        itemsPerPage:10,
        itemsPerPageList:[5,10,15,20],
        componenteKey: 0
      }
    },
    methods:{
      deshabilitarPaginacion(pageCount){
        return pageCount !== 1;
      },
      getValue(item){
         return typeof(item)==="number" 
                    ? item
                     : item['value']
      },

      /****************************************************************************************************************************
       * Apunte: se ha realizado la función "refrescarTabla" debido a problemas a la hora de que la tabla mostrara los empleados, *
       * cada vez que se carga la página, se llama a esta función que tiene un contador, que hará que la tabla se refresque con   *
       * cada incremento de este ---> :key="componenteKey" en línea 26.                                                           *
       ****************************************************************************************************************************/

      getArrayNumPages(value){
        this.refrescarTabla();
        let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
        return range(1, value, 1);
      },

      refrescarTabla(){
        this.timer = setTimeout(() => {
            this.forceRerender();
        }, 100)
      },

      forceRerender() {
        this.componenteKey += 1;
      },

    },
    computed:{
      isDark(){
        return this.$vuetify.theme.dark
      },
      filteredItems(){          
          return this.injectedItems 
      },
    },
  }
  
  </script>