<template>
    <v-card elevation="1" tile color="background3" class="rounded-xl mr-4">
      <v-row class="mx-6 pt-6">
        <h2 class="mx-5"><span> {{ $t('tWorkSpace')}} </span></h2>
      </v-row>
      <v-row class="mx-6 pt-5">
        <p class="mx-5"> {{ $t('tAllToolsatOnlyClick')}} </p>
      </v-row>
      <v-row class="cardsStyle justify-space-around pl-5 pr-10" >
        <v-col cols="12" sm="6" md="4" lg="2">
          <v-card class="my-3 px-5 mx-6 py-1 logo-card" color="background1" elevation="0" >
            <v-tooltip bottom>
              <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">
              <v-img
                  class="social-network-icon justify-center mt-2" v-if="!isDarkTheme" min-width="100px"
                  v-on:click= "goTo('https://jenkins.futurespace.es', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/jenkins.png')">
                </v-img>
               <v-img
                   class="social-network-icon justify-center mt-2" v-else
                   v-on:click= "goTo('https://jenkins.futurespace.es', '_blank')"
                   :src="require('@/assets/future_space_tools_icons/jenkins_blanco.png')">
              </v-img>
              </span>
              </template>
              <span> {{ $t('lLinkJenkins')}} </span>
            </v-tooltip>
          </v-card>
        </v-col>
        <v-col cols="12" sm="6" md="4"  lg="2">
          <v-card class="my-3 px-5 mx-6 py-1 logo-card" color="background1" elevation="0" >
            <v-col cols="auto">
              <v-tooltip bottom>
                <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="social-network-icon mt-1" v-if="!isDarkTheme"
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
        </v-col>
        <v-col cols="12" sm="6" md="4"  lg="2">
          <v-card  class="my-3 px-5 mx-6 py-3 logo-card" color="background1" elevation="0" >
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
        </v-col>
        <v-col cols="12" sm="6" md="4"  lg="2">
          <v-card  class="my-3 mx-6 logo-card" color="background1" elevation="0" >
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
        </v-col>
        <v-col cols="12" sm="6" md="4"  lg="2">
          <v-card  class="my-3 py-2 px-5 mx-6 logo-card" color="background1" elevation="0" >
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
        </v-col>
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

.logo-card {
  width: 180px !important;
  height: 71px !important;
}

.social-network-icon :hover{
  cursor: pointer;
}
.cardsStyle{
  padding-bottom: 30px;
}

</style>
