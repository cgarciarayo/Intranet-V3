<template>
    <v-footer padless color="barTool" >

      <v-col cols="12" sm="12" class="mb-n3">
        <v-row>
          <!-- Columna logo future -->
          <v-col cols="12" md="4" class="my-3 class-justify-center__data">
            <v-row class="mx-5 imagen-logo__flex" >
              <v-img v-if="!isDarkTheme" class="logo-future-footer img-logo" :src="require('@/assets/logo_fs_sinfondo.png')"
                     :aspect-ratio="27/9" max-width="250px" >
              </v-img>
              <v-img v-else class="logo-future-footer img-logo" :src="require('@/assets/logo_fs_sinfondo_blanco.png')"
                     :aspect-ratio="27/9" max-width="250px">
              </v-img>
            </v-row>
            <v-row class=" my-3 mx-7">
              <h5 class="text-cuida" v-if="!isDarkTheme" style="color: #026FC1">Cuidamos de ti, caminamos contigo</h5>
              <h5 class="text-cuida" v-else style="color: white">Cuidamos de ti, caminamos contigo</h5>
            </v-row>
            <v-row class="mx-7">
              <v-col cols="auto" class="pa-3 pt-1">
                <v-icon class="icon-color" color="socialMediaIconColor" @click="goTo('https://es.linkedin.com/company/future-space-s.a.')">mdi-linkedin</v-icon>
              </v-col>

              <v-col cols="auto" class="pa-3 pt-1">
                <v-icon class="icon-color-local" :style="{ filter: `invert(${isDarkTheme ? 1 : 0})` }" @click="goTo('https://twitter.com/FutureSpaceES?ref_src=twsrc%5Egoogle%7Ctwcamp%5Eserp%7Ctwgr%5Eauthor')">$customX</v-icon>
              </v-col>

              <v-col cols="auto" class="pa-3 pt-1">
                <v-icon class="icon-color-local" :style="{ filter: `invert(${isDarkTheme ? 1 : 0})` }" @click="goTo('https://x.com/FutureSpaceINT')">$customXInteligencia</v-icon>
              </v-col>

              <v-col cols="auto" class="pa-3 pt-1">
                <v-icon class="icon-color-local" :style="{ filter: `invert(${isDarkTheme ? 1 : 0})` }" @click="goTo('https://x.com/c1b3rtr4cks')">$customC1b3rt4cks</v-icon>
              </v-col>
            </v-row>
          </v-col>

          <!-- Columna info Madrid -->
          <v-col cols="12" md="3" class="my-4  class-justify-center__data">
            <v-row>
              <v-icon color="iconColor">mdi-domain</v-icon>
              <h4 class="px-3 mt-1 address-title">Madrid</h4>
            </v-row>
            <v-row class="mt-5">
              <p class="address">Av de Tenerife 2, edificio 2, planta 1ª.</p>
            </v-row>
            <v-row >
              <p class="address">San Sebastián de los Reyes - Madrid.</p>
            </v-row>
            <v-row >
              <p class="address">28703</p>
            </v-row>
            <v-row cols="12" sm="5" >
              <p class="address">+34 91 658 66 09</p>
            </v-row>
          </v-col>

          <!-- Columna info Cuenca -->
          <v-col cols="12" md="5" class=" my-4  class-justify-center__data">
            <v-row>
              <v-icon color="iconColor">mdi-domain</v-icon>
              <h4 class="px-3 mt-1 address-title">Cuenca</h4>
            </v-row>
            <v-row cols="12" sm="5" class="mt-5">
              <p class="address">C/ Hurtado de Mendoza, 1-4ºB.</p>
            </v-row>
            <v-row cols="12" sm="5">
              <p class="address">Cuenca.</p>
            </v-row>
            <v-row cols="12" sm="5">
              <p class="address">16004</p>
            </v-row>
            <v-row cols="12" sm="5" class="my-2">
              <p class="address">+34 91 658 66 09</p>
            </v-row>
          </v-col>


        </v-row>
      </v-col>

      <v-col cols="12" class="mt-n14">
        <v-row>
            <v-col cols="12"   class=" class-justify-center__certifications" style="display: flex; flex-direction: row; justify-content: flex-end">
              <div >

                <v-img class="iso-csq-icon ml-2"
                       :src="require('@/assets/iso_&_csq_icons/CSQ-ITMS.jpg')">
                </v-img>

                <v-img class="ens-icon ml-2"
                       :src="require('@/assets/iso_&_csq_icons/ens.png')">
                </v-img>

                <v-img class="ens-icon ml-2"
                       :src="require('@/assets/iso_&_csq_icons/Sello-Pyme.jpg')">
                </v-img>
                <v-img class="sello-pyme-icon-other ml-2"
                       :src="require('@/assets/iso_&_csq_icons/ISO_9001 SN_RGB.png')">
                </v-img>

                <v-img class="sello-pyme-icon ml-1"
                       :src="require('@/assets/iso_&_csq_icons/SGS-ISO-14001.png')">
                </v-img>

                <v-img class="sello-pyme-icon"
                       :src="require('@/assets/iso_&_csq_icons/Sello-Applus-27001.png')">
                </v-img>
              </div>
          </v-col>
        </v-row>
      </v-col>

      <v-col cols="12" sm="12" class="mt-5">
        <v-row style="display: flex; flex-direction: row; justify-content: space-between" class="pl-7">
          <v-col cols="12" class="class-justify-center__footer" md="4" style="display: flex; flex-direction: row; justify-content: left ">
            <p class="incidencias">Reporta <span @click="goTo('https://reporte.futurespace.es')" class="incidencias-enf">aquí</span> tus incidencias sobre la intranet</p>
          </v-col>
          <v-col cols="12" class="class-justify-center__footer" md="4" style="display: flex; flex-direction: row; justify-content: center ">
            <p class="incidencias" style="font-weight: bold" @click="goTo('https://www.futurespace.es/')">www.futurespace.es</p>
          </v-col>
          <v-col cols="12" md="4" class="class-justify-center__footer" style="display: flex; flex-direction: row; justify-content: right ">
            <p class="incidencias">
              {{ new Date().getFullYear() }} - 
              {{ $t('tIntranet') }}  
              <!-- TODO: Carga dinámica de la versión de la aplicación -->
            </p>
          </v-col>
        </v-row>
      </v-col>
    </v-footer>
</template>

<script>
import { menuService } from '@/services/menu.service'

export default {
  name: 'AppFooter',
  data () {
    return {
      version: String,
    }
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
  }
}
</script>
<style scoped>
.icon-color-local {
  filter: brightness(0) invert(0);
}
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
.sello-pyme-icon-other {
  width: 36px;
  height: 63px;
  display: inline-block;
}
.ens-icon {
  width: 44px;
  height: 61px;
  display: inline-block;
}
.logo-future-footer {
  align-items: center;
  padding-left: 5px;
  margin-left: 5px;
}
.text-cuida{
  font-weight: bold;
  font-style: italic;
  font-size: 15px;
}
.address{
  font-size: 14px !important;
  margin-bottom: 1px !important;
}
.address-title{
  font-size: 15px !important;
}
.incidencias{
  font-size: 14px !important;
}
.incidencias:hover{
  cursor: pointer;
}
.incidencias-enf{
  color: #026FC1 !important;
  text-decoration: underline;
}
.icon-color:hover{
  color: #026FC1 !important;
  cursor: pointer;
}
</style>
