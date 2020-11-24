<template>
  <div id="fst" class="mt-3">
    <v-row>
      <div align="center">
        <v-col>
          <v-container
              class="px-0"
              fluid
          >
            <v-switch
                v-model="switch1"
                @change="sinTT = !sinTT"
            ></v-switch>
          </v-container>
        </v-col>
      </div>
      <v-spacer></v-spacer>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="sinTT">
          <v-img
              class="icon"
              v-on:click= "goTo('https://jenkins.futurespace.es', '_blank')"
              :src="require('@/assets/jenkins.png')"
              style="width: 32px; height: 50px">
          </v-img>
          <a style="text-decoration-line: initial;"
             href="https://jenkins.futurespace.es"
             target="_blank"> Jenkins</a>
        </v-col>
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="icon"
                  v-on:click= "goTo('https://jenkins.futurespace.es', '_blank')"
                  :src="require('@/assets/jenkins.png')"
                  style="width: 38px; height: 60px">
                </v-img>
              </span>
            </template>
            <span>Ir a Jenkins</span>
          </v-tooltip>
        </v-col>
      </div>

      <v-spacer></v-spacer>

      <div align="center">
        <v-col cols="auto"  v-show="sinTT">
          <v-img
              class="icon"
              v-on:click= "goTo('https://reporte.futurespace.es', '_blank')"
              :src="require('@/assets/mantis-bt2.png')"
              style="width: 50px; height: 50px">
          </v-img>
          <a style="text-decoration-line: initial;text-decoration-color: #337ab7;"
             href="https://reporte.futurespace.es"
             target="_blank"> Reporte</a>
        </v-col>
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
              <span
                  v-bind="attrs"
                  v-on="on"
              >
                <v-img
                    class="icon"
                    v-on:click= "goTo('https://reporte.futurespace.es', '_blank')"
                    :src="require('@/assets/mantis-bt2.png')"
                    style="width: 60px; height: 60px">
                </v-img>
              </span>
            </template>
            <span>Ir a Mantis</span>
          </v-tooltip>
        </v-col>
      </div>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="sinTT">
          <v-img
              class="icon"
              v-on:click= "goTo('https://wekan.futurespace.es/', '_blank')"
              :src="require('@/assets/wekan-icon.png')"
              style="width: 50px; height: 50px">
          </v-img>
          <a style="text-decoration-line: initial;text-decoration-color: #337ab7;"
             href="https://wekan.futurespace.es/"
             target="_blank"> Wekan</a>
        </v-col>
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="icon"
                  v-on:click= "goTo('https://wekan.futurespace.es/', '_blank')"
                  :src="require('@/assets/wekan-icon.png')"
                  style="width: 60px; height: 60px">
              </v-img>
              </span>
            </template>
            <span>Ir a Wekan</span>
          </v-tooltip>
        </v-col>
      </div>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="sinTT">
          <v-img
              class="icon"
              v-on:click= "goTo('https://nexus.futurespace.es', '_blank')"
              :src="require('@/assets/nexus.png')"
              style="width: 50px; height: 50px">
          </v-img>
          <a style="text-decoration-line: initial;text-decoration-color: #337ab7;"
             href="https://nexus.futurespace.es"
             target="_blank"> Nexus</a>
        </v-col>
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
            <v-img
                class="icon"
                v-on:click= "goTo('https://nexus.futurespace.es', '_blank')"
                :src="require('@/assets/nexus.png')"
                style="width: 60px; height: 60px">
            </v-img>
             </span>
            </template>
            <span>Ir a Nexus</span>
          </v-tooltip>
        </v-col>
      </div>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="sinTT">
          <v-img
              class="icon"
              v-on:click= "goTo('https://sonar.futurespace.es', '_blank')"
              :src="require('@/assets/sonarqube.svg')"
              style="width: 50px; height: 50px">
          </v-img>
          <a style="text-decoration-line: initial;text-decoration-color: #337ab7;"
             href="https://sonar.futurespace.es"
             target="_blank"> Sonar</a>
        </v-col>
        <v-col cols="auto" v-show="!sinTT">
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
                      <span
                          v-bind="attrs"
                          v-on="on"
                      >
              <v-img
                  class="icon"
                  v-on:click= "goTo('https://sonar.futurespace.es', '_blank')"
                  :src="require('@/assets/sonarqube.svg')"
                  style="width: 60px; height: 60px">
              </v-img>              </span>
            </template>
            <span>Ir a SonarQube</span>
          </v-tooltip>
        </v-col>
      </div>
      <v-spacer></v-spacer>
      <div align="center">
        <v-col cols="auto" v-show="sinTT">
          <v-img
              class="icon"
              v-on:click= "goTo('https://gitlab.futurespace.es', '_blank')"
              :src="require('@/assets/gitlab.png')"
              style="width: 50px; height: 50px">
          </v-img>
          <a style="text-decoration-line: initial;text-decoration-color: #337ab7;"
             href="https://gitlab.futurespace.es"
             target="_blank"> Gitlab</a>
        </v-col>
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
                  :src="require('@/assets/gitlab.png')"
                  style="width: 60px; height: 60px">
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
      switch1: false,
      sinTT: true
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
.icon :hover{
  cursor: pointer;
}

</style>
