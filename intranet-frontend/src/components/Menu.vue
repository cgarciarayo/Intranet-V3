<template>
  <div>
    <v-menu :close-on-content-click="true" open-on-click bottom offset-y
            v-for="menu in this.menu" :key="menu.id">
      <template v-slot:activator="{ on }">
        <v-btn
            class="menu-items"
            dark
            v-on="on"
            text
            depressed>
          {{menu.title}}
        </v-btn>
      </template>
      <v-card min-width="100%">
        <v-menu :close-on-content-click="true" open-on-hover offset-y
                v-for="(subMenu) in menu.subMenu" :key="subMenu.id">
          <template v-slot:activator="{ on }">
            <v-btn
                v-if="subMenu.desplegable === true"
                v-on="on"
                text
                @click.stop=""
                light
                style="cursor: default; text-transform: none">
              {{ subMenu.title }}
              <v-icon>mdi-chevron-down</v-icon>
            </v-btn>
            <v-btn active-class="pa-0"
                   v-if="subMenu.desplegable === false"
                   v-on="on"
                   text light
                   style="text-transform: none"
                   :to="{ name: subMenu.id }">
              {{ subMenu.title }}
            </v-btn>
          </template>
          <div v-if="subMenu.sref ==='#'" style="background-color:#026fc1; height: 4px;" class="ml-6"></div>
          <v-menu :close-on-content-click="true" open-on-hover
                  v-for="(subOpcion) in subMenu.subOpcion" :key="subOpcion.id">
            <template v-slot:activator="{ on }">
              <v-list-item
                    style="background-color: white"
                    v-on="on"
                    :to="{ name: subOpcion.id }"
                    v-if="subMenu.title != null"
                    dense>
                  <v-list-item-content>
                    <v-list-item-title><h4>{{ subOpcion.title }}</h4></v-list-item-title>
                  </v-list-item-content>
                </v-list-item>
            </template>
          </v-menu>
        </v-menu>
      </v-card>
    </v-menu>
  </div>
</template>

<script>
import { menuService } from '@/services/menu.service'

export default {
  name: 'Menu',
  data () {
    return {
      menu: []
    }
  },
  methods: {
    getMenu () {
      menuService.navBar()
          .then((response) => {
            console.log(response)
            this.menu = response.data
          })
          .catch(() => {
          })
    },
  },
  mounted () {
    this.getMenu()
  }
}
</script>

<style scoped>

</style>
