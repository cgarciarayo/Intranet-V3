<template>
  <v-card class="mt-6 pt-2 pb-0 mr-4 rounded-xl"  elevation="1" color="background2">
      <v-row>
          <h2 class="pl-12 py-3 mx-5" ><span> {{ $t('tWorkSpace')}} </span></h2></v-row>
        <v-row>
          <p class="pl-12 mx-5"> {{ $t('tAllToolsatOnlyClick')}} </p>
        </v-row>
      <v-row class="cardsStyle" justify="center">
        <v-card class="my-3 px-5 mx-6 py-1" color="background1">
          <v-col cols="auto" v-show="!sinTT">
            <v-tooltip bottom>
              <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="social-network-icon" v-if="!isDarkTheme"
                  v-on:click= "goTo('https://jenkins.futurespace.es', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/jenkins.png')">
                </v-img>
               <v-img
                   class="social-network-icon" v-else
                   v-on:click= "goTo('https://jenkins.futurespace.es', '_blank')"
                   :src="require('@/assets/future_space_tools_icons/jenkins_blanco.png')">
              </v-img>
              </span>
              </template>
              <span> {{ $t('lLinkJenkins')}} </span>
            </v-tooltip>
          </v-col>
        </v-card>

<!--
        <v-card class="my-3 px-15 mx-6">
          <v-col cols="auto" v-show="!sinTT">
            <v-tooltip bottom>
              <template v-slot:activator="{ on, attrs }">
              <span
                  v-bind="attrs"
                  v-on="on"
              >
                <v-img
                    class="social-network-icon"
                    v-on:click= "goTo('https://reporte.futurespace.es', '_blank')"
                    :src="require('@/assets/future_space_tools_icons/mantis-bt2.png')"
                    style="width: 50px; height: 50px">
                </v-img>
              </span>
              </template>
              <span>Ir a Mantis</span>
            </v-tooltip>
          </v-col>
        </v-card>
-->
        <v-card class="my-3 px-5 mx-6 py-1" color="background1">
          <v-col cols="auto" v-show="!sinTT">
            <v-tooltip bottom>
              <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="social-network-icon" v-if="!isDarkTheme"
                  v-on:click= "goTo('https://wekan.futurespace.es/', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/wekan.png')">
              </v-img>
              <v-img
                  class="social-network-icon" v-else
                  v-on:click= "goTo('https://wekan.futurespace.es/', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/wekan_blanco.png')">
              </v-img>
              </span>
              </template>
              <span>{{ $t('lLinkWekan')}}</span>
            </v-tooltip>
          </v-col>
        </v-card>
        <v-card class="my-3 px-5 mx-6 py-3" color="background1">
          <v-col cols="auto" v-show="!sinTT">
            <v-tooltip bottom>
              <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
            <v-img
                class="social-network-icon" v-if="!isDarkTheme"
                v-on:click= "goTo('https://nexus.futurespace.es', '_blank')"
                :src="require('@/assets/future_space_tools_icons/nexus.png')">
            </v-img>
            <v-img
                class="social-network-icon" v-else
                v-on:click= "goTo('https://nexus.futurespace.es', '_blank')"
                :src="require('@/assets/future_space_tools_icons/nexus_blanco.png')">
            </v-img>
             </span>
              </template>
              <span>I{{ $t('lLinkNexus')}}</span>
            </v-tooltip>
          </v-col>
        </v-card>
        <v-card class="my-3 mx-6 " color="background1">
          <v-col cols="auto" v-show="!sinTT">
            <v-tooltip bottom>
              <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="social-network-icon" v-if="!isDarkTheme"
                  v-on:click= "goTo('https://sonar.futurespace.es', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/sonarqube.png')">
              </v-img>
              <v-img
                  class="social-network-icon" v-else
                  v-on:click= "goTo('https://sonar.futurespace.es', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/sonarqube_blanco.png')">
              </v-img>
                      </span>
              </template>
              <span>{{ $t('lLinkSonarQube')}}</span>
            </v-tooltip>
          </v-col>
        </v-card>
        <v-card class="my-3 py-2 px-5 mx-6" color="background1">
          <v-col cols="auto" v-show="!sinTT">
            <v-tooltip bottom>
              <template v-slot:activator="{ on, attrs }">
                <span v-bind="attrs" v-on="on">
                  <v-img v-if="!isDarkTheme"
                      v-on:click= "goTo('https://gitlab.futurespace.es', '_blank')"
                      :src="require('@/assets/future_space_tools_icons/gitlab.png')">
                  </v-img>

                  <v-img v-else
                      v-on:click= "goTo('https://gitlab.futurespace.es', '_blank')"
                     :src="require('@/assets/future_space_tools_icons/gitlab_blanco.png')">
                  </v-img>
              </span>
              </template>
              <span> {{ $t('lLinkGitLab')}} </span>
            </v-tooltip>
          </v-col>
        </v-card>
      </v-row>
    </v-card>
</template>

<script>
export default {
  name: 'futureSpaceTools',
  data () {
    return {
      switch1: true,
      sinTT: false
    }
  },
  computed:{
    isDarkTheme(){
      return this.$vuetify.theme.dark
    }
  },
  methods: {
    goTo (link) {
      window.open(link)
    }
  }
}
</script>
<style scoped>
#fst a:hover{
  color: #002844;
}
#fst a{
  font-size: 17px;
}
.social-network-icon :hover{
  cursor: pointer;
}
.cardsStyle{
  padding-bottom: 30px;
}

</style>
