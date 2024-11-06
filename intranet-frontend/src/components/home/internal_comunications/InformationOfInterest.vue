<template>
  <v-card
    class="my-6 rounded-xl mr-4"
    max-width="auto"
    max-height="auto"
    elevation="4"
    color="background3"
    tile>
    <h2 class="px-6 py-3">
      <span> {{ $t('tInformation')}} </span>
    </h2>
    <div id="divider" style="background-color: #026fc1; height: 4px; width:30%;" class="ml-6"></div>
    <v-list-item-group color="primary" class="">
      <v-list-item
          :href="item.url"
          target="_blank"
          v-for="(item, i) in documents" :key="i">
        <v-list-item-icon>
          <v-icon v-if="item.closed" color="iconColor">mdi-folder-outline</v-icon>
          <v-icon v-else>mdi-folder-open-outline</v-icon>
        </v-list-item-icon>
        <v-list-item-content>
          <div @mouseover="onOver(i)" @mouseleave="onOver(i)">
            <v-list-item-title v-text="item.nombre"></v-list-item-title>
          </div>
        </v-list-item-content>
      </v-list-item>
    </v-list-item-group>
  </v-card>
</template>

<script>
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js'

export default {
  name: 'informationOfInterest',
  data () {
    return {
      documents: []
    }
  },
  methods: {
    onOver (i) {
      this.documents[i].closed = !this.documents[i].closed
      this.documents[i].opened = !this.documents[i].opened
      this.$forceUpdate()
    }
  },
  mounted () {
    const originView = 'home'
    let idCiaEmpleadoLogged=JSON.parse(this.$store.getters.user).idCiaEmpleado;

    comunicacionService.getDocuments(originView,idCiaEmpleadoLogged)
        .then((response) => {
          this.documents = response.data
          for (var i = 0; i < this.documents.length; i++) {
            this.documents[i].opened = false
            this.documents[i].closed = true
          }
        })
        .catch((error) => {
          console.log(error)
        })
  }
}
</script>

<style scoped>
#t1 {
  color: black;
}
#t2 {
  color: #026fc1;
}

</style>
