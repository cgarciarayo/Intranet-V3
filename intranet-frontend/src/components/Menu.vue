<template>
  <div>
    <v-menu :close-on-content-click="false" open-on-hover bottom offset-y
            v-for="menu in this.menu" :key="menu.id">
      <template v-slot:activator="{ on }">
        <v-btn
          color="blue darken-4" dark
          v-on="on"
          depressed>
          {{menu.title}}
        </v-btn>
      </template>
      <div v-if="!menu.multiMenu">
        <v-list v-for="subMenu in menu.subMenu"
                :key="subMenu.id">
          <v-list-group v-if="subMenu.subOpcion.length > 0" style="margin-left: -15px;">
            <template v-slot:activator>
              <v-list-item dense>
                <v-list-item-content>
                  <v-list-item-title>{{ subMenu.title }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </template>
            <v-list-item v-for="subOption in subMenu.subOpcion"
                         :key="subOption.id" :to="{ name: subOption.id }" dense style="background: white;">
              <v-list-item-content>
                <v-list-item-title style="margin-left: 30px;">{{ subOption.title }}</v-list-item-title>
              </v-list-item-content>
            </v-list-item>
          </v-list-group>
          <v-list-item v-else :to="{ name: subMenu.id }"
                       dense style="background: white;">
            <v-list-item-content>
              <v-list-item-title>{{ subMenu.title }}</v-list-item-title>
            </v-list-item-content>
          </v-list-item>
        </v-list>
      </div>
      <v-card v-if="menu.multiMenu">
        <v-row>
          <v-col>
            <div v-for="(subMenu, key) in menu.subMenu" :key="subMenu.id">
              <v-list-item :to="{ name: subMenu.id }"
                           v-if="key%2 == 0 && subMenu.title != null"
                           dense style="background: white;">
                <v-list-item-content>
                  <v-list-item-title>{{ subMenu.title }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </div>
          </v-col>
          <v-col>
            <div v-for="(subMenu, key) in menu.subMenu" :key="subMenu.id">
              <v-list-item :to="{ name: subMenu.id }"
                           v-if="key%2 == 1 && subMenu.title != null"
                           dense style="background: white;">
                <v-list-item-content>
                  <v-list-item-title>{{ subMenu.title }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </div>
          </v-col>
        </v-row>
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
  mounted () {
    menuService.navBar()
      .then((response) => {
        this.menu = response.data
      })
      .catch(() => {
      })
  }
}
</script>

<style lang="scss">

</style>
