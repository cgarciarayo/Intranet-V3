<template>
  <v-list>
    <v-list-item>
      <v-list-item-content>
        <v-list-item-title>
          <span>
            <v-img
              :src="require('../assets/logo_fs_01.jpg')"
              alt="Left image"
              max-width="256"
              @click="toHome()">
            </v-img>
          </span>
        </v-list-item-title>
      </v-list-item-content>
    </v-list-item>
    <v-divider></v-divider>
    <template v-for="(menu, index) in this.menu">
      <v-list-group :key="index">
        <template v-slot:activator>
          <v-list-item>
            <v-list-item-content>
              <v-list-item-title>{{ menu.title }}</v-list-item-title>
            </v-list-item-content>
          </v-list-item>
        </template>
        <div v-if="!menu.multiMenu">
          <v-list
            v-for="subMenu in menu.subMenu"
            :key="subMenu.id"
          >
            <v-list-item dense style="background: white;" v-if="subMenu.subOpcion.length == 0" :to="{ name: subMenu.id }">
              <v-list-item-content>
                <v-list-item-title>{{ subMenu.title }}</v-list-item-title>
              </v-list-item-content>
            </v-list-item>
            <v-menu
              open-on-hover
              top
              offset-x v-else>
              <template v-slot:activator="{ on }">
                <v-btn dense style="background: white; margin-left: -90px" small block
                       v-on="on"
                       depressed>
                  {{subMenu.title}}
                </v-btn>
              </template>
              <v-list-item dense style="background: white;"
                           v-for="subOpcion in subMenu.subOpcion"
                           :key="subOpcion.id" :to="{ name: subOpcion.id }">
                <v-list-item-content>
                  <v-list-item-title>{{ subOpcion.title }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-menu>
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
      </v-list-group>
    </template>
  </v-list>
</template>

<script>

import { menuService } from '@/services/menu.service'

export default {
  data () {
    return {
      drawer: true,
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
  },
  methods: {
    toHome () {
      this.$router.push('/intranet/inicio')
    }
  }
}
</script>