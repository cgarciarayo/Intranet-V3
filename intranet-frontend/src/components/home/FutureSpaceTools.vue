<template>
  <v-card elevation="1" tile color="background3" class="rounded-xl">
    <v-card-title class="pt-8 px-8">
      <h2><span> {{ $t('tWorkSpace')}} </span></h2>
    </v-card-title>
    <v-card-subtitle class="pt-3 px-8">
      <p> {{ $t('tAllToolsatOnlyClick')}} </p>
    </v-card-subtitle>
    <v-card-text class="px-8 pb-8">
      <v-row class="justify-lg-space-between">
        <v-col cols="12" sm="6" md="4" lg="2">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on">
                <v-card class="pt-1 logo-card rounded-lg" color="background1" elevation="0" v-if="!isDarkTheme">
                  <v-img class="social-network-icon" contain max-height="55"
                         v-on:click= "goTo('https://jenkins.futurespace.es', '_blank')"
                         :src="require('@/assets/future_space_tools_icons/jenkins.png')">
                  </v-img>
                </v-card>
                <v-card class="pt-1 pr-1 logo-card rounded-lg" color="background1" elevation="0" v-else>
                  <v-img class="social-network-icon" contain max-height="50"
                         v-on:click= "goTo('https://jenkins.futurespace.es', '_blank')"
                         :src="require('@/assets/future_space_tools_icons/jenkins_blanco.png')">
                  </v-img>
                </v-card>
              </span>
            </template>
            <span> {{ $t('lLinkJenkins')}} </span>
          </v-tooltip>
        </v-col>
        <v-col cols="12" sm="6" md="4" lg="2">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on">
                <v-card class="pt-2 logo-card rounded-lg" color="background1" elevation="0" v-if="!isDarkTheme">
                <v-img class="social-network-icon" contain max-height="45"
                       v-on:click= "goTo('https://wekan.futurespace.es/', '_blank')"
                       :src="require('@/assets/future_space_tools_icons/wekan.png')">
                </v-img>
                </v-card>
                <v-card class="pt-2 pr-6 logo-card rounded-lg" color="background1" elevation="0" v-else>
                  <v-img class="social-network-icon" contain max-height="45"
                         v-on:click= "goTo('https://wekan.futurespace.es/', '_blank')"
                         :src="require('@/assets/future_space_tools_icons/wekan_blanco.png')">
                  </v-img>
                </v-card>
              </span>
            </template>
            <span>{{ $t('lLinkWekan')}}</span>
          </v-tooltip>
        </v-col>
        <v-col cols="12" sm="6" md="4" lg="2">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on">
                <v-card class="pl-2 pt-2 logo-card  rounded-lg" color="background1" elevation="0" v-if="!isDarkTheme">
                  <v-img class="social-network-icon" contain max-height="45"
                         v-on:click= "goTo('https://nexus.futurespace.es', '_blank')"
                         :src="require('@/assets/future_space_tools_icons/nexus.png')">
                  </v-img>
                </v-card>
                <v-card class="pl-2 pt-1 logo-card  rounded-lg" color="background1" elevation="0" v-else>
                  <v-img class="social-network-icon" contain max-height="50"
                         v-on:click= "goTo('https://nexus.futurespace.es', '_blank')"
                         :src="require('@/assets/future_space_tools_icons/nexus_blanco.png')">
                  </v-img>
                </v-card>
              </span>
            </template>
            <span>{{ $t('lLinkNexus')}}</span>
          </v-tooltip>
        </v-col>
        <v-col cols="12" sm="6" md="4" lg="2">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on">
                <v-card class="pt-1 logo-card rounded-lg" color="background1" elevation="0" v-if="!isDarkTheme">
                  <v-img class="social-network-icon" contain max-height="50"
                         v-on:click= "goTo('https://sonar.futurespace.es', '_blank')"
                         :src="require('@/assets/future_space_tools_icons/sonarqube.png')">
                  </v-img>
                </v-card>
                <v-card class="logo-card rounded-lg" color="background1" elevation="0" v-else>
                  <v-img class="social-network-icon" contain max-height="60"
                         v-on:click= "goTo('https://sonar.futurespace.es', '_blank')"
                         :src="require('@/assets/future_space_tools_icons/sonarqube_blanco.png')">
                  </v-img>
                </v-card>
              </span>
            </template>
            <span>{{ $t('lLinkSonarQube')}}</span>
          </v-tooltip>
        </v-col>
        <v-col cols="12" sm="6" md="4" lg="2">
          <v-tooltip content-class="custom-tooltip" bottom>
            <template v-slot:activator="{ on, attrs }">
              <span v-bind="attrs" v-on="on">
                <v-card class="pt-2 logo-card rounded-lg" color="background1" elevation="0" v-if="!isDarkTheme" >
                  <v-img contain max-height="45"
                         v-on:click= "goTo('https://gitlab.futurespace.es', '_blank')"
                         :src="require('@/assets/future_space_tools_icons/gitlab.png')">
                  </v-img>
                </v-card>
                <v-card class="pt-2 logo-card  rounded-lg" color="background1" elevation="0" v-else >
                  <v-img contain max-height="45"
                         v-on:click= "goTo('https://gitlab.futurespace.es', '_blank')"
                         :src="require('@/assets/future_space_tools_icons/gitlab_blanco.png')">
                  </v-img>
                </v-card>
              </span>
            </template>
            <span> {{ $t('lLinkGitLab')}} </span>
          </v-tooltip>
        </v-col>
      </v-row>
    </v-card-text>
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
  /*width: 200px !important;*/
  height: 60px !important;
}

.social-network-icon :hover{
  cursor: pointer;
}

</style>
