<template>
  <div>
    <v-footer id="social-networks" padless dark>
      <v-row>
        <div class="col">
          <v-row>
            <v-spacer></v-spacer>
            <h1>Síguenos en nuestras <strong>Redes Sociales</strong></h1>
            <v-spacer></v-spacer>
          </v-row>
          <v-row>
            <v-spacer></v-spacer>
            <v-col cols="auto">
              <v-img
                class="icon"
                v-on:click= "goTo('https://twitter.com/FutureSpaceES', '_blank')"
                :src="require('@/assets/Twitter.png')"
                style="width: 40px; height: 40px">
              </v-img>
            </v-col>

            <v-col cols="auto">
              <v-img
                  class="icon"
                  v-on:click= "goTo('https://www.linkedin.com/company/future-space-s.a.', '_blank')"
                  :src="require('@/assets/Linkedin.png')"
                  style="width: 40px; height: 40px">
              </v-img>
            </v-col>

            <v-col cols="auto">
              <v-img
                  class="icon"
                  v-on:click= "goTo('https://www.instagram.com/futurespace_es/', '_blank')"
                  :src="require('@/assets/Instagram.png')"
                  style="width: 40px; height: 40px">
              </v-img>
            </v-col>

            <v-col cols="auto">
              <v-img
                  class="icon"
                  v-on:click= "goTo('https://www.youtube.com/channel/UCE5B4NVXjFSgmbzEH93gdxw/', '_blank')"
                  :src="require('@/assets/Youtube.png')"
                  style="width: 40px; height: 40px">
              </v-img>
            </v-col>
            <v-spacer></v-spacer>
          </v-row>
        </div>
      </v-row>
    </v-footer>
    <v-footer padless>
      <v-row id="footer-future">
        <div class="col pa-0">
          <v-img
              :src="require('@/assets/Footer_bombilla_FS.png')"
              style="width: 230px; height: 130px">
          </v-img>
        </div>
        <div class="col pt-5" align="center">
          <v-img class="logo-future"
                 :src="require('@/assets/logo_fs_sinfondo_blanco.png')"
                 style="width: 250px; height: 70px">
          </v-img>
        </div>
        <div class="col mt-5 mr-3">
          <div class="row">
            <v-spacer></v-spacer>
            <v-col cols="auto">
              <v-img class="sgs-iso-9001"
                     :src="require('@/assets/SGS-ISO-9001.png')"
                     style="width: 40px; height: 40px">
              </v-img>
            </v-col>

            <v-col cols="auto">
              <v-img class="sgs-iso-14001"
                     :src="require('@/assets/SGS-ISO-14001.png')"
                     style="width: 40px; height: 40px">
              </v-img>
            </v-col>

            <v-col cols="auto">
              <v-img class="csq-itms"
                     :src="require('@/assets/CSQ-ITMS.jpg')"
                     style="width: 40px; height: 40px">
              </v-img>
            </v-col>
          </div>
        </div>
      </v-row>
    </v-footer>
    <v-footer padless dark>
      <v-row id="footer-future-version">
        <v-col
            id="copyright"
          class="text-center ml-3"
          cols="auto">
          Copyright © {{ new Date().getFullYear() }} — <strong>{{ $t('tIntranet') }}</strong>
          {{this.version}}
        </v-col>
        <v-divider
            id="divider"
            vertical class="my-3"></v-divider>
        <v-col
            id="support"
            class="text-center"
            cols="auto">
          Si tienes alguna incidencia, no dudes en
          <a id="support-link" href="https://reporte.futurespace.es" target="_blank"><strong>reportárnosla</strong></a>
        </v-col>

        <v-col
          class="text-center"
          cols="auto"
        >
          <v-btn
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
#social-networks{
  background: url("../assets/solcial-networks-background.jpg");
}
.icon :hover{
  cursor: pointer;
}
#footer-future {
  background-color: #001021;
}
#footer-future-version {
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
