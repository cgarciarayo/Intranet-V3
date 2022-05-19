<template>
  <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
    <v-row class="pb-5">
      <div v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
    </v-row>
    <v-row>
      <v-text-field v-model="search" outlined
                    class="text-field-class" append-icon="mdi-magnify"
                    :label="$t('lFilter')">
      </v-text-field>
    </v-row>
    <v-row class="pt-0">
      <v-checkbox v-if="filterActive" v-model="filterActive" :label="$t('lSeeActive')" @change="toggleFilterCheckbox"
      class="pt-0 mt-0">
      </v-checkbox>
    </v-row>
    <v-row>
      <v-btn v-if="addFunction" color="primary" @click="addItem">{{ $t('bAdd') }}</v-btn>
    </v-row>
  </v-card>
</template>

<script>
export default {
  name: "ComponenteCabecera.vue",
  props:{
    pageTitle:{type: String, required: true},
    search:{type: String},
    filterActive:{type: Boolean},
    filterActiveFunction:{type: Function},
    addFunction:{type: Function}
  },
  methods:{
    toggleFilterCheckbox(){
      this.filterActiveFunction()
    },
    addItem(){
      this.addFunction()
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