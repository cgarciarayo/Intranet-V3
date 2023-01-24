<template>
    <v-card  v-if="open" tile>
    <v-card-text class="pa-0">
      <v-list dense color="barTool">
        <!-- Aquí puedes escribir tu comentario
        <v-list-item link>
          <v-list-item-icon class="icono_tema"><v-icon color="iconColor">mdi-note-edit-outline</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.activity") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link>
          <v-list-item-icon class="icono_tema"><v-icon color="iconColor" >mdi-bell</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.notifications") }}</v-list-item-title>
          <v-list-item-icon style="margin-top: 20px">
            <v-avatar color="red" size="15">
              <span class="white--text">2
              </span>
            </v-avatar>
          </v-list-item-icon>
        </v-list-item>
        <v-list-item link>
          <v-list-item-icon class="icono_tema"><v-icon color="iconColor">mdi-view-dashboard</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.dashboard") }}</v-list-item-title>
        </v-list-item>
        <v-divider class="my-2"></v-divider>
        <v-list-item link>
          <v-list-item-icon class="icono_tema"><v-icon color="iconColor">mdi-note-edit-outline</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.settings") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link>
          <v-list-item-icon class="icono_tema"><v-icon color="iconColor">mdi-bell</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.profile") }}</v-list-item-title>
        </v-list-item>
        <v-divider class="my-2"></v-divider>
        -->
        <v-list-item>
          <v-list-item-icon class="icono_tema_dark"><v-icon color="iconColor">mdi-moon-waning-crescent</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.theme") }}</v-list-item-title>
          <v-switch
              color="primary"
              v-model="themeSwitch"
              input-value="false"
              @change="darkThemeOn"
              inset
              dense
              class="pa-0 mx-2"
          >
          </v-switch>
        </v-list-item>
      </v-list>
    </v-card-text>
    </v-card>
</template>

<script>
export default {
  name: "Perfil",
  props: {
    open:{type:Boolean}
  },
  data(){
    return{
      themeSwitch: this.$vuetify.theme.dark, //false
      notifications:[]
    }
  },
  methods:{
    darkThemeOn(){
      !this.$vuetify.theme.dark ? this.$vuetify.theme.dark = true : this.$vuetify.theme.dark = false
      if(this.$vuetify.theme.dark){
        localStorage.setItem('theme', 'true')
      }else{
        localStorage.setItem('theme', 'false')
      }
    },
    closeProfile(){
      this.$emit('closeMyAccount')
    }
  },
}
</script>

<style lang="scss">
.icono_tema{
  margin: 10px 10px 5px 5px !important;
}
.icono_tema_dark{
  margin: 15px 5px 5px 5px !important;
}
</style>