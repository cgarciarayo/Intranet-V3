<template>
  <div>
    <v-footer padless color="barTool">
        <v-col cols="12" sm="5" class="my-8" style="padding-left: 60px">
          <v-row>
            <v-img v-if="!isDarkTheme" class="logo-future" :src="require('@/assets/logo_fs_sinfondo.png')"
                   :aspect-ratio="27/9" max-width="250px">
            </v-img>
            <v-img v-else class="logo-future" :src="require('@/assets/logo_fs_sinfondo_blanco.png')"
                   :aspect-ratio="27/9" max-width="250px">
            </v-img>
          </v-row>
            <v-row class=" my-3 mx-2">
              <h5 class="text-cuida" v-if="!isDarkTheme" style="color: #026FC1">Cuidamos de ti, caminamos contigo</h5>
              <h5 class="text-cuida" v-else style="color: white">Cuidamos de ti, caminamos contigo</h5>
            </v-row>
          <v-row class="mx-2">
                <v-col cols="auto" class="pa-3 pt-1">
                  <v-img
                      class="social-network-icon"
                      v-on:click= "goTo('https://twitter.com/FutureSpaceES', '_blank')"
                      :src="require('@/assets/social_networks_icons/Twitter.png')">
                  </v-img>
                </v-col>

                <v-col cols="auto" class="pa-3 pt-1">
                  <v-img
                      class="social-network-icon"
                      v-on:click= "goTo('https://www.linkedin.com/company/future-space-s.a.', '_blank')"
                      :src="require('@/assets/social_networks_icons/Linkedin.png')">
                  </v-img>
                </v-col>

                <v-col cols="auto" class="pa-3 pt-1">
                  <v-img
                      class="social-network-icon"
                      v-on:click= "goTo('https://www.instagram.com/futurespace_es/', '_blank')"
                      :src="require('@/assets/social_networks_icons/Instagram.png')">
                  </v-img>
                </v-col>

                <v-col cols="auto" class="pa-3 pt-1">
                  <v-img
                      class="social-network-icon"
                      v-on:click= "goTo('https://www.youtube.com/channel/UCE5B4NVXjFSgmbzEH93gdxw/', '_blank')"
                      :src="require('@/assets/social_networks_icons/Youtube.png')">
                  </v-img>
                </v-col>
          </v-row>
        </v-col>
        <v-col cols="12" sm="2" class="my-4">
          <v-row cols="12" sm="5" class="my-2">
            <v-icon color="iconColor">mdi-domain</v-icon>
            <h4 class="px-3">Madrid</h4>
          </v-row>
          <v-row cols="12" sm="5" class="mt-5">
            <p class="address">Av de Tenerife 2, edificio 2, plata 1ª.</p>
          </v-row>
          <v-row cols="12" sm="5" class="my-0">
            <p class="address">San Sebastián de los Reyes - Madrid.</p>
          </v-row>
          <v-row cols="12" sm="5" class="my-0">
            <p class="address">28703</p>
          </v-row>
          <v-row cols="12" sm="5" class="my-2">
            <p class="address">+34 91 658 66 09</p>
          </v-row>
        </v-col>
        <v-col cols="12" sm="2" offset-sm="1" class=" my-4">
          <v-row cols="12" sm="5" class="my-2">
            <v-icon color="iconColor">mdi-domain</v-icon>
            <h4 class="px-3">Cuenca</h4>
          </v-row>
          <v-row cols="12" sm="5" class="mt-5">
            <p class="address">C/ Hurtado de Mendoza, 1-4ºB.</p>
          </v-row>
          <v-row cols="12" sm="5" class="my-0">
            <p class="address">Cuenca.</p>
          </v-row>
          <v-row cols="12" sm="5" class="my-0">
            <p class="address">16004</p>
          </v-row>
          <v-row cols="12" sm="5" class="my-2">
            <p class="address">+34 91 658 66 09</p>
          </v-row>
        </v-col>
    </v-footer>
    <v-footer padless  color="barTool">
      <v-row justify="right" class="justify-end pr-10">
        <v-col cols="auto" align="right" >
          <v-img class="iso-csq-icon mt-2"
                 :src="require('@/assets/iso_&_csq_icons/SGS-ISO-9001.png')">
          </v-img>
        </v-col>
        <v-col cols="auto" align="right">
          <v-img class="iso-csq-icon mt-2"
                 :src="require('@/assets/iso_&_csq_icons/SGS-ISO-14001.png')">
          </v-img>
        </v-col>
        <v-col cols="auto" align="right">
          <v-img class="iso-csq-icon mt-2"
                 :src="require('@/assets/iso_&_csq_icons/CSQ-ITMS.jpg')">
          </v-img>
        </v-col>
        <v-col cols="auto" align="right">
          <v-img class="ens-icon"
                 :src="require('@/assets/iso_&_csq_icons/ens.png')">
          </v-img>
        </v-col>
        <v-col cols="auto" align="right">
          <v-img class="sello-pyme-icon"
                 :src="require('@/assets/iso_&_csq_icons/Sello-Applus-27001.png')">
          </v-img>
        </v-col>
        <v-col cols="auto" align="right">
          <v-img class="ens-icon"
                 :src="require('@/assets/iso_&_csq_icons/Sello-Pyme.jpg')">
          </v-img>
        </v-col>
      </v-row>
      </v-footer>
    <v-footer padless  color="barTool">
      <v-row class="mx-2">
        <v-col cols="12" sm="4">
          <v-text class="incidencias" @click="goTo('https://reporte.futurespace.es')">Reporta aquí tus incidencias sobre la intranet</v-text>
        </v-col>
        <v-col cols="12" sm="3" align="center">
          <p class="incidencias" style="font-weight: bold" @click="goTo('https://www.futurespace.es/')">www.futurespace.es</p>
        </v-col>
        <v-col cols="12" sm="4" align="right">
            <v-text class="address">{{ new Date().getFullYear() }}{{ $t('tIntranet') }}-{{this.version}}</v-text>
        </v-col>
        <v-col cols="12" sm="1"  align="right">
          <v-btn
              v-scroll="onScroll" x-small v-show="fab" fab bottom color="primary" @click="toTop">
            <v-icon>keyboard_arrow_up</v-icon>
          </v-btn>
        </v-col>
      </v-row>
    </v-footer>
  </div>
</template>

<script>
import { menuService } from '@/services/menu.service'

export default {
  name: 'footer',
  data () {
    return {
      version: String,
      fab: false
    }
  },
  created () {
    menuService.versionIntranet()
      .then((response) => {
        this.version = response.data
      })
      .catch(() => {
      })
  },
  computed:{
    isDarkTheme(){
      return this.$vuetify.theme.dark
    }
  },
  methods: {
    goTo (link) {
      window.open(link,'_blank')
    },
    onScroll (e) {
      if (typeof window === 'undefined') return
      const top = window.pageYOffset || e.target.scrollTop || 0
      this.fab = top > 20
    },
    toTop () {
      this.$vuetify.goTo(0)
    }
  }
}
</script>
<style scoped>
.social-network-icon :hover{
  cursor: pointer;
}
.social-network-icon {
  width: 33px;
  height: 33px;
}
.iso-csq-icon {
  width: 44px;
  height: 44px;
  display: inline-block;
}
.sello-pyme-icon {
  width: 44px;
  height: 63px;
  display: inline-block;
}
.ens-icon {
  width: 44px;
  height: 61px;
  display: inline-block;
}
.logo-future {
  align-items: center;
  padding-left: 5px;
  margin-left: 5px;
}
.text-cuida{
  font-weight: bold;
  font-style: italic;
}
.address{
  font-size: 12px !important;
  margin-bottom: 1px !important;
}
.incidencias{
  font-size: 12px !important;
}

</style>
