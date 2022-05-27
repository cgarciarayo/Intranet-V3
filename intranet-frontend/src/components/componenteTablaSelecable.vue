<template>
<div>
  <v-card elevation="0" class="rounded-xl mt-5 pa-5" tile color="background3">
    <v-row>
      <v-col cols="12" sm="4">
        <v-row>
          <v-subheader>Filas por página</v-subheader>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
        </v-row>
      </v-col>
      <v-spacer></v-spacer>
      <v-spacer></v-spacer>
      <v-spacer></v-spacer>
      <v-col cols="12" sm="4" align-self="right">
        <v-row justify="end">
          <v-subheader>{{elements.length}} Elementos encontrados</v-subheader>
          <p class="mb-0 mt-3 pr-3">Ir a la pagina</p>
          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize" ></v-select>
        </v-row>
      </v-col>
    </v-row>
    <v-data-table :headers="headers"
                  :items="elements"
                  :page.sync="page"
                  :item-key="itemKey"
                  v-model="selectedObject"
                  hide-default-footer
                  @page-count="pageCount = $event"
                  :items-per-page="itemsPerPage"
                  :loading="this.elements.length === 0"
                  class="elevation-0"
                  show-select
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
      <v-col cols="12" sm="4" align-self= "right">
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
    itemKey:{type:String, required:true},
    selection:{type:Boolean, required:true},
    options:{type:Object},
  },
  data(){
    return{
      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
      objectsList: [],
      selectedObject: []
    }
  },
  methods:{
    toggleSelectAllItemsInAssignTable(event){
      this.selected(event,this.selectedObject)
    },
    /**Envía al padre los objetos seleccionados en la tabla */
    saveObjects(){
      this.objectsList = this.selectedObject
      this.$emit('saveObjects', this.objectsList)
    }
  }, 
}
</script>

<style scoped>

</style>