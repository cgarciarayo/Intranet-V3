<template>
  <div>
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="pb-5">
        <div v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-row v-if="flagSearch">
        <v-text-field v-model="search" outlined class="text-field-class" append-icon="mdi-magnify" :label="$t('lFilter')"></v-text-field>
      </v-row>
      <v-row v-if="flagSelector">
        <v-text-field outlined class="text-field-class"
                      :value="list.join(', ')" :label="$t('tSelectManagers')" type="text"
                      readonly append-icon="mdi-magnify" @click="openDialogManager">
        </v-text-field>
      </v-row>
      <v-row class="pt-0" v-if="flagFilterActive">
        <v-checkbox v-model="filterActive" :label="$t('lSeeActive')"
                    @change="toggleFilterCheckbox" class="pt-0 mt-0 ml-0">
        </v-checkbox>
      </v-row>
      <v-row>
        <v-btn v-if="searchFunction" class="mb-4 mr-3" right color="primary" @click="find">{{$t('bSearch')}}</v-btn>
        <v-btn v-if="exportFunction" class="mb-4 ml-0" right append-icon="el-icon-document" color="primary" @click="exportExcel">{{$t('bExport')}}</v-btn>
        <v-btn v-if="addFunction" color="primary" @click="addItem">{{ $t('bAdd') }}</v-btn>
      </v-row>
    </v-card>
  </div>

</template>
<script>
export default {
  name: "ComponenteCabecera.vue",
  props:{
    pageTitle:{type: String, required: true},
    search:{type: String},
    filterActiveFunction:{type: Function},
    addFunction:{type: Function},
    searchFunction:{type:Function},
    exportFunction:{type:Function},
    flagSearch:{type:Boolean},
    flagFilterActive:{type:Boolean},
    flagSelector:{type:Boolean},
    list:{type:Object}
  },
  data(){
    return{
      filterActive:true,
    }
  },
  methods:{
    toggleFilterCheckbox(){
      this.filterActiveFunction(this.filterActive)
    },
    addItem(){
      this.addFunction()
    },
    /**
     * Busca los proyectos con esos managers
     */
    find(){
      this.searchFunction()
    },
    /**
     * Exporta a excel
     */
    exportExcel(){
      this.exportFunction()
    },

    /**
     * Abrir el diálogo de manager
     */
    openDialogManager(){
      this.$emit('dialogSelector')
    }
  }
}
</script>

<style scoped>
.cabeceraStyle{
  padding-left: 40px;
  padding-right: 40px;
  padding-bottom: 20px;
  padding-top: 20px;
  margin: 10px;
}
</style>