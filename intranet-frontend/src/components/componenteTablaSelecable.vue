<template>
<div>
  <v-card elevation="0" class="rounded-xl" tile color="background3">
    <v-row class="d-flex flex-row justify-space-between px-sm-5 mb-2">
      <v-row class="mt-3">
        <v-subheader class="pr-0 hide_element1300px">{{this.$t('lRowsPerPage')}}</v-subheader>
        <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 " style="max-width: 90px"></v-select>
      </v-row>
      <v-row class="mr-0 d-flex flex-row justify-end mt-3">
        <v-subheader class="pr-5 d-none d-md-flex">{{ elements.length -1 }} {{$t('lElementsFounded')}}</v-subheader>
        <p class="mb-0 mt-3 pr-0 hide_element1300px">{{$t('lGoToPage')}}</p>
        <v-select disabled v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mr-1 mt-2 py-0 " style="max-width: 90px" ></v-select>
      </v-row>
    </v-row>
    <v-data-table
        id="tableSelecableLight"
        v-if="!isDark"
        :headers="headers"
        :items="elements"
        :page.sync="page"
        :class="{scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark,
        headerTablaDark: isDark, headerTablaLight: !isDark}"
        :header-props="{ sortIcon: null }"
        :item-key="itemKey"
        v-model="selectedObject"
        hide-default-footer
        :header-props="{ sortIcon: null }"
        @page-count="pageCount = $event"
        :items-per-page="itemsPerPage"
        :loading="this.elements.length === 0"
        class="elevation-0"
        show-select
        checkbox-color="future"
        return-object
        :single-select= "selection"
        :loading-text="$t('lLoading')"
        :search="search"
        :no-reults="this.elements.length===0"
        :no-data-text="this.$t('tNoDataAvailable')"
        :options="options"
        style="margin: 5px"
        @input="saveObjects"
        @toggle-select-all="toggleSelectAllItemsInAssignTable">

          
          <template v-slot:[`item.fechaInicio`]="{ item }">
              {{ setSeparatorToDatePickerDays(item.fechaInicio) }}
          </template>

          <template v-slot:[`item.fechaFin`]="{ item }">
              {{ setSeparatorToDatePickerDays(item.fechaFin) }}
          </template>

          <template v-slot:[`item.idCiaEmpleado`]="{ item }">
            <span class="text_light font-weight-bold">{{item.idCiaEmpleado}}</span>
          </template>

          <template v-slot:[`item.idProyecto`]="{ item }">
            <span class="text_light font-weight-bold">{{item.idProyecto}}</span>
          </template>

          <template v-slot:[`item.idUnidadEjecucion`]="{ item }">
            <span class="text_light font-weight-bold">{{item.idUnidadEjecucion}}</span>
          </template>

          <template v-slot:[`item.idCliente`]="{ item }">
            <span class="text_light font-weight-bold">{{item.idCliente}}</span>
          </template>

          <template v-slot:[`item.fullName`]="{ item }">
            {{item.nombre}} {{item.primerApellido}} {{item.segundoApellido}}
          </template>


    </v-data-table>
    <v-data-table
        id="tableSelecableDark"
        v-if="isDark"
        :headers="headers"
        :items="elements"
        :header-props="{ sortIcon: null }"
        :page.sync="page"
        :class="{scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark,
                 headerTablaDark: isDark, headerTablaLight: !isDark}"
        :item-key="itemKey"
        v-model="selectedObject"
        hide-default-footer
        :header-props="{ sortIcon: null }"
        @page-count="pageCount = $event"
        :items-per-page="itemsPerPage"
        :loading="this.elements.length === 0"
        class="elevation-0"
        checkbox-color="future"
        show-select
        :sort-by="itemKey"
        return-object
        :single-select= "selection"
        :loading-text="$t('lLoading')"
        :search="search"
        :no-reults="this.elements.length===0"
        :no-data-text="this.$t('tNoDataAvailable')"
        :options="options"
        style="margin: 5px"
        @input="saveObjects"
        @toggle-select-all="toggleSelectAllItemsInAssignTable">


      <template v-slot:[`item.fechaInicio`]="{ item }">
        {{ setSeparatorToDatePickerDays(item.fechaInicio) }}
      </template>

      <template v-slot:[`item.fechaFin`]="{ item }">
        {{ setSeparatorToDatePickerDays(item.fechaFin) }}
      </template>

      <template v-slot:[`item.idCiaEmpleado`]="{ item }">
        <span class="text_light font-weight-bold">{{item.idCiaEmpleado}}</span>
      </template>
      <template v-slot:[`item.idProyecto`]="{ item }">
        <span class="text_light font-weight-bold">{{item.idProyecto}}</span>
      </template>

      <template v-slot:[`item.idUnidadEjecucion`]="{ item }">
        <span class="text_light font-weight-bold">{{item.idUnidadEjecucion}}</span>
      </template>

      <template v-slot:[`item.idCliente`]="{ item }">
        <span class="text_light font-weight-bold">{{item.idCliente}}</span>
      </template>

      <template v-slot:[`item.fullName`]="{ item }">
        {{item.nombre}} {{item.primerApellido}} {{item.segundoApellido}}
      </template>

    </v-data-table>
  </v-card>
  <v-card color="background1" elevation="0" class="px-5">
    <v-row class="mt-3 d-flex flex-row justify-space-between">
      <v-col cols="auto">
        <v-row>
          <p class="mb-0 mt-3 pr-0 hide_element1300px">{{this.$t('lRowsPerPage')}}</p>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 hide_element1300px" style="max-width: 90px"></v-select>
        </v-row>
      </v-col>
      <v-col cols="auto" class="custom-pagination" >
        <v-pagination v-if="deshabilitarPaginacion(pageCount)"  v-model="page" :length="pageCount" :total-visible="5" class="mt-n2"></v-pagination>
      </v-col>
      <v-col cols="auto" md="auto" v-if="deshabilitarPaginacion(pageCount)" class="mr-0">
        <v-row justify="end">
          <p class="mb-0 mt-3 pr-0 hide_element1300px">{{this.$t('lGoToPage')}}</p>
          <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0 hide_element1300px" style="max-width: 90px" ></v-select>
        </v-row>
      </v-col>
    </v-row>
  </v-card>
</div>
</template>

<script>
import dateFormatting from "../mixins/dateFormatting";

export default {
  name: "componenteTablaSelecable.vue",
  mixins:[dateFormatting],
  props:{
    headers:{type:Array,required:true},
    elements:{type:Array,required:true},
    selectedElements:{type:Array},
    search:{type:String},
    itemKey:{type:String, required:true},
    selection:{type:Boolean, required:true},
    options:{type:Object},
  },
  data(){
    return{
      page:1,
      pageCount:0,
      itemsPerPage:5,
      itemsPerPageList:[5,10,15,20],
      objectsList: [],
      selectedObject: []
    }
  },
  methods:{
    toggleSelectAllItemsInAssignTable(event){
      if(event){this.saveObjects()}
      else{this.selectedObject = []}
    },
    /**Envía al padre los objetos seleccionados en la tabla */
    saveObjects(){
      this.objectsList = this.selectedObject
      this.$emit('saveObjects', this.objectsList)
    },
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    deshabilitarPaginacion(pageCount){
      if(pageCount==1){
        return false
      } else
      return true
    },
    getNombreCompleto(item){
      return item.nombre + ' ' + item.primerApellido + ' ' + item.segundoApellido
    }
  },
  watch:{
    selectedElements(newVal, oldVal){
      if(newVal.length === 0 && newVal!==oldVal) {
        this.selectedObject = []
        this.objectsList=[]
      }
    },
    // en esta vista se limita al 10 el numero de empleados que se pueden seleccionar 
    selectedObject(val, oldVal) { 
      if(this.$route.name === 'desgloseMensual'){
        if (val.length > 10) {
        this.$nextTick(() => {
          this.selectedObject = oldVal  
        })
      }
      }
    },
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  },
  mounted(){
    this.selectedObject = this.selectedElements
  }
}
</script>

<style scoped>

</style>