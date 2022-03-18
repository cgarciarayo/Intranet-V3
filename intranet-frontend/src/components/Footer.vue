<template>
  <div>
    <v-footer padless>
      <v-row id="ftr-future">
        <v-col cols="12" sm="6" class="justify-center" >
          <v-row class="justify-center">
            <v-img class="logo-future"
                   :src="require('@/assets/logo_fs_sinfondo_blanco.png')"
                   :aspect-ratio="27/9" max-width="300px">
            </v-img>
          </v-row>
            <v-row class="justify-center">
              <h4 style="color: white">Suscribe to keep up with the lastest news</h4>
            </v-row>
          <v-row class="justify-center">
            <v-col cols="12" sm="4" class="justify-center">
              <v-text-field v-model="version"
                            solo
                            label="Solo"
                            width="55px"
                            hint="by submiting this form, yoy acknowledge you have the therms of our Privacy Statement"
                            dark
                            background-color="white"
              ></v-text-field>
            </v-col>
            <v-col cols="12" sm="1">
              <v-btn large color="primary">
                <v-icon style="color: white">mdi-arrow-right-bold</v-icon>
              </v-btn>
            </v-col>
          </v-row>
        </v-col>
        <v-col cols="12" sm="4" class="justify-center">
          <v-row>
            <v-col cols="12" sm="4" class="mx-5 my-8">
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">Solutions</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">MasterCard</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">Louis Vuitton</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">Gillette</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">Apple</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">General Electric</h5>
              </v-row>
            </v-col>
            <v-col cols="12" sm="4" class="mx-10 my-8">
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">Solutions</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">MasterCard</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">Louis Vuitton</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">Gillette</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">Apple</h5>
              </v-row>
              <v-row cols="12" sm="5" class="my-2">
                <h5 style="color: white">General Electric</h5>
              </v-row>
            </v-col>
          </v-row>
        </v-col>
      </v-row>
    </v-footer>
    <v-footer padless dark>
      <v-row id="ftr-intranet-version">
        <v-col
            id="copyright"
          class="text-center ml-3 mr-3"
          cols="auto">
          Copyright © {{ new Date().getFullYear() }} — <strong>{{ $t('tIntranet') }}</strong>
          {{this.version}}
        </v-col>
        <v-divider
            id="divider"
            vertical class="my-3"></v-divider>
        <v-col
            id="support"
            class="text-center pl-6"
            cols="auto">
          Si tienes alguna incidencia, no dudes en
          <a id="support-link" href="https://reporte.futurespace.es" target="_blank"><strong>reportárnosla</strong></a>
        </v-col>
        <v-spacer></v-spacer>
        <div>
          <v-row>
            <v-col cols="auto" class="text-center pl-9 pr-1">
              <h5>Síguenos en nuestras <strong>Redes Sociales</strong></h5>
            </v-col>
            <v-col cols="auto" class="pa-0 pt-1">
              <v-img
                  class="social-network-icon"
                  v-on:click= "goTo('https://twitter.com/FutureSpaceES', '_blank')"
                  :src="require('@/assets/social_networks_icons/Twitter.png')">
              </v-img>
            </v-col>

            <v-col cols="auto" class="pa-0 pt-1">
              <v-img
                  class="social-network-icon"
                  v-on:click= "goTo('https://www.linkedin.com/company/future-space-s.a.', '_blank')"
                  :src="require('@/assets/social_networks_icons/Linkedin.png')">
              </v-img>
            </v-col>

            <v-col cols="auto" class="pa-0 pt-1">
              <v-img
                  class="social-network-icon"
                  v-on:click= "goTo('https://www.instagram.com/futurespace_es/', '_blank')"
                  :src="require('@/assets/social_networks_icons/Instagram.png')">
              </v-img>
            </v-col>

            <v-col cols="auto" class="pa-0 pt-1">
              <v-img
                  class="social-network-icon"
                  v-on:click= "goTo('https://www.youtube.com/channel/UCE5B4NVXjFSgmbzEH93gdxw/', '_blank')"
                  :src="require('@/assets/social_networks_icons/Youtube.png')">
              </v-img>
            </v-col>
          </v-row>
        </div>
        <v-spacer></v-spacer>

        <v-col
          class="text-center"
          cols="auto"
        >
          <v-btn
            class="mb-1 mr-2"
            v-scroll="onScroll" small
            v-show="fab"
            fab
            dark
            fixed
            bottom
            right
            color="primary"
            @click="toTop">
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
  methods: {
    goTo (link) {
      window.open(link)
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
/*#social-networks{*/
/*  background: url("../assets/solcial-networks-background.jpg");*/
/*}*/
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
}
#ftr-future {
  background-color: #001021;
  min-height: 130px;
}
#ftr-intranet-version {
  background-color: #00030F;
}
#copyright {
  font-size: small;
}
#support {
  font-size: small;
}
#support-link {
  color: #FFFFFF;
}
#support-link:hover {
  color: #18a0ff;
}
#divider {
  background-color: #FFFFFF;
}

</style>
