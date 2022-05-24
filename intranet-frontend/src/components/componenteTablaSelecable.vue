<template>
<div>
  <v-card elevation="0" class="rounded-xl mt-5 pa-5" tile color="background3">
    <!--<v-row>
      <v-breadcrumbs :items="information" divider="|"></v-breadcrumbs>
    </v-row>-->
    <!--<v-row class="px-5">
      <v-col cols="12" sm="8">
        <v-row>
          <v-col cols="6" sm="2">
            <v-autocomplete :items="codeOptions" outlined label="Código" prepend-inner-icon="mdi-layers-triple"  class="text-field-class">
            </v-autocomplete>
          </v-col>
          <v-col cols="6" sm="2">
            <v-autocomplete :items="statusOptions" outlined label="Estado" prepend-inner-icon="mdi-download-circle-outline" class="text-field-class">
            </v-autocomplete>
          </v-col>
          <v-col cols="6" sm="2">
            <v-autocomplete :items="dateOptions" outlined label="Fecha" prepend-inner-icon="mdi-calendar" class="text-field-class">
            </v-autocomplete>
          </v-col>
          <v-col cols="6" sm="1">
            <v-autocomplete :items="accionesLote" outlined class="text-field-class">
              <v-icon>mdi-plus</v-icon>
            </v-autocomplete>
          </v-col>
        </v-row>
      </v-col>
      <v-spacer></v-spacer>
      <v-col cols="12" sm="2" align="right">
        <v-btn>Filtrar
        </v-btn>
      </v-col>
    </v-row>-->
    <v-row>
      <v-col cols="12" sm="6">
        <v-row>
          <v-subheader>Filas por página</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
        </v-row>
      </v-col>
      <v-col cols="12" sm="6" align="right">
        <v-row justify="end">
          <v-subheader>{{elements.length}} Elementos encontrados</v-subheader>
          <p class="mb-0 mt-3 pr-3">Ir a la pagina</p>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize" ></v-select>
        </v-row>
      </v-col>
    </v-row>
    <v-data-table :headers="headers" :items="elements" :page.sync="page" v-model="selectedEmployees"
                  hide-default-footer  @page-count="pageCount = $event" :items-per-page="itemsPerPage"
                  :loading="this.elements.length === 0" class="elevation-0" show-select
                  :single-select=false
                  :loading-text="$t('lLoading')" :search="search" :no-reults="this.elements.length===0"
                  :no-data-text="this.$t('tNoDataAvailable')" @toggle-select-all="toggleSelectAllItemsInAssignTable">
    </v-data-table>
  </v-card>
  <v-card color="background1" elevation="0" class="px-5">
    <v-row>
      <v-col cols="12" sm="4">
        <v-row>
          <v-subheader>Filas por página</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
        </v-row>
      </v-col>
      <v-col cols="12" sm="4">
        <v-pagination v-model="page" :length="pageCount"></v-pagination>
      </v-col>
      <v-spacer></v-spacer>
      <v-col cols="12" sm="4" align="right">
        <v-row justify="end">
          <v-subheader>{{elements.length}} Elementos encontrados</v-subheader>
          <p class="mb-0 mt-3 pr-3">Ir a la pagina</p>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
        </v-row>
      </v-col>
    </v-row>
  </v-card>
</div>
</template>

<script>
export default {
  name: "componenteTablaSelecable.vue",
  props:{
    headers:{type:Object,required:true},
    elements:{type:Object,required:true},
    selected:{type:Function},
    search:{type:String},
    selectedEmployees:{type:Object, required:true}
  },
  data(){
    return{
      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
    }
  },
  methods:{
    toggleSelectAllItemsInAssignTable(event){
      this.selected(event,this.selectedEmployees)
    }
  }
}
</script>

<style scoped>

</style>