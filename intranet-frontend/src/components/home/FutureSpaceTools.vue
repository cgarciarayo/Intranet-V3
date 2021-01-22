<template>
  <div id="fst" class="mt-1">
    <v-row>
      <v-spacer></v-spacer>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="social-network-icon"
                  v-on:click= "goTo('https://jenkins.futurespace.es', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/jenkins.png')"
                  style="width: 50px; height: 50px">
                </v-img>
              </span>
            </template>
            <span>Ir a Jenkins</span>
          </v-tooltip>
        </v-col>
      </div>

      <v-spacer></v-spacer>

      <div align="center">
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
      </div>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="social-network-icon"
                  v-on:click= "goTo('https://wekan.futurespace.es/', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/wekan-icon.png')"
                  style="width: 50px; height: 50px">
              </v-img>
              </span>
            </template>
            <span>Ir a Wekan</span>
          </v-tooltip>
        </v-col>
      </div>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
            <v-img
                class="social-network-icon"
                v-on:click= "goTo('https://nexus.futurespace.es', '_blank')"
                :src="require('@/assets/future_space_tools_icons/nexus.png')"
                style="width: 50px; height: 50px">
            </v-img>
             </span>
            </template>
            <span>Ir a Nexus</span>
          </v-tooltip>
        </v-col>
      </div>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="social-network-icon"
                  v-on:click= "goTo('https://sonar.futurespace.es', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/sonarqube.svg')"
                  style="width: 50px; height: 50px">
              </v-img>              </span>
            </template>
            <span>Ir a SonarQube</span>
          </v-tooltip>
        </v-col>
      </div>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  id="icon"
                  v-on:click= "goTo('https://gitlab.futurespace.es', '_blank')"
                  :src="require('@/assets/future_space_tools_icons/gitlab.png')"
                  style="width: 50px; height: 50px">
              </v-img>
              </span>
            </template>
            <span>Ir a Gitlab</span>
          </v-tooltip>
        </v-col>
      </div>
      <v-spacer></v-spacer>
      <v-spacer></v-spacer>
    </v-row>
  </div>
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

</style>
