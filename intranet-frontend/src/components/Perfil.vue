<template>
    <v-card width="300px">
      <!-- Title -->
          <v-list-item>
            <v-list-item-avatar>
                <v-icon large>mdi-account</v-icon>
            </v-list-item-avatar>
            <v-list-item-content>
              <v-list-item-title>{{ user.email }}</v-list-item-title>
              <v-list-item-subtitle>
                <v-icon style="color: #4CAF50" x-small>mdi-circle</v-icon>
                <v-text class="ma-3">Conectado</v-text>
              </v-list-item-subtitle>
            </v-list-item-content>
          </v-list-item>
    <v-card-text class="pa-0">
      <v-list dense>
        <v-list-item>
          <v-list-item-title>Conectado</v-list-item-title>
          <v-switch
              color="primary"
              input-value="false"
              inset
          >
          </v-switch>
        </v-list-item>
      <v-divider></v-divider>
        <v-list-item link>
          <v-list-item-icon><v-icon color="primary">mdi-note-edit-outline</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.activity") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link>
          <v-list-item-icon><v-icon color="primary" >mdi-bell</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.notifications") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link>
          <v-list-item-icon><v-icon color="primary">mdi-view-dashboard</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.dashboard") }}</v-list-item-title>
        </v-list-item>
        <v-divider></v-divider>
        <v-list-item link>
          <v-list-item-icon><v-icon color="primary">mdi-note-edit-outline</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.settings") }}</v-list-item-title>
        </v-list-item>
        <v-list-item link>
          <v-list-item-icon><v-icon color="primary">mdi-bell</v-icon></v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.profile") }}</v-list-item-title>
        </v-list-item>
        <v-divider></v-divider>
        <v-list-item>
          <v-list-item-icon class="icono_tema">
            <v-icon color="primary" v-if="!themeSwitch">mdi-white-balance-sunny</v-icon>
            <v-icon v-else color="primary">mdi-moon-waning-crescent</v-icon>
          </v-list-item-icon>
          <v-list-item-title>{{ $t("menu.profile.theme") }}</v-list-item-title>
          <v-switch
              color="primary"
              v-model="themeSwitch"
              input-value="false"
              @change="darkThemeOn"
              inset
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
    user:{type:Object, required: true}
  },
  data(){
    return{
      themeSwitch: false,
    }
  },
  methods:{
    darkThemeOn(){
      !this.$vuetify.theme.dark ? this.$vuetify.theme.dark = true : this.$vuetify.theme.dark = false
    },
    closeProfile(){
      this.$emit('closeMyAccount')
    }
  }
}
</script>

<style lang="scss">
.icono_tema{
  margin: 20px 30px 20px 5px !important;
}
</style>