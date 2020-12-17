<template>
  <div>
    <v-menu :close-on-content-click="false" open-on-hover bottom offset-y
            v-for="menu in this.menu" :key="menu.id">
      <template v-slot:activator="{ on }">
        <v-btn
          color="#001021" dark
          v-on="on"
          depressed>
          {{menu.title}}
        </v-btn>
      </template>
      <v-card>
        <v-row>
          <v-col v-for="(subMenu, key) in menu.subMenu" :key="subMenu.id" v-show="key<5">
              <v-list-item style="text-decoration-line: initial;background: white;" :to="{ name: subMenu.id }"
                           v-if="subMenu.title != null && subMenu.sref!=='#'"
                           dense>
                <v-list-item-content>
                  <v-list-item-title class="pa-2 text-center"><h3>{{ subMenu.title }}</h3></v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            <v-list-item
                           v-if="subMenu.title != null && subMenu.sref==='#'"
                           dense style="background: white;">
                <v-list-item-content>
                  <v-list-item-title class="pa-2 text-center"><h3>{{ subMenu.title }}</h3></v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            <div v-if="subMenu.sref ==='#'" style="background-color:#026fc1; height: 3.5px; width:90%;" class="ml-6"></div>
            <v-row>
                  <v-col v-for="(subOpcion) in subMenu.subOpcion" :key="subOpcion.id">
                    <v-list-item :to="{ name: subOpcion.id }"
                                 v-if="subMenu.title != null"
                                 dense style="background: white;">
                      <v-list-item-content>
                        <v-list-item-title><h4>{{ subOpcion.title }}</h4></v-list-item-title>
                      </v-list-item-content>
                    </v-list-item>
                  </v-col>
                </v-row>
          </v-col>
        </v-row>
        <v-row>
          <v-col v-for="(subMenu, key) in menu.subMenu" :key="subMenu.id" v-show="key>=5 && key<10">
              <v-list-item :to="{ name: subMenu.id }"
                           v-if="subMenu.title != null && subMenu.sref!=='#'"
                           dense style="background: white;">
                <v-list-item-content>
                  <v-list-item-title class="pa-2 text-center"><h3>{{ subMenu.title }}</h3></v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item
                v-if="subMenu.title != null && subMenu.sref==='#'"
                dense style="background: white;">
                <v-list-item-content>
                  <v-list-item-title class="pa-2 text-center"><h3>{{ subMenu.title }}</h3></v-list-item-title>
                </v-list-item-content>
              </v-list-item>
          </v-col>
        </v-row>
        <v-row>
          <v-col v-for="(subMenu, key) in menu.subMenu" :key="subMenu.id" v-show="key>=10&&key<15">
            <div>
              <v-list-item :to="{ name: subMenu.id }"
                           v-if="subMenu.title != null && subMenu.sref!=='#'"
                           dense style="background: white;">
                <v-list-item-content>
                  <v-list-item-title class="pa-2 text-center"><h3>{{ subMenu.title }}</h3></v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item
                v-if="subMenu.title != null && subMenu.sref==='#'"
                dense style="background: white;">
                <v-list-item-content>
                  <v-list-item-title class="pa-2 text-center"><h3>{{ subMenu.title }}</h3></v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </div>
          </v-col>
        </v-row>
        <v-row>
          <v-col v-for="(subMenu, key) in menu.subMenu" :key="subMenu.id" v-show="key>=15&&key<20">
            <div>
              <v-list-item :to="{ name: subMenu.id }"
                           v-if="subMenu.title != null && subMenu.sref!=='#'"
                           dense style="background: white;">
                <v-list-item-content>
                  <v-list-item-title class="pa-2 text-center"><h3>{{ subMenu.title }}</h3></v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item
                v-if="subMenu.title != null && subMenu.sref==='#'"
                dense style="background: white;">
                <v-list-item-content>
                  <v-list-item-title class="pa-2 text-center"><h3>{{ subMenu.title }}</h3></v-list-item-title>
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
