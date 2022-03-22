<template>
    <v-card width="400px" class="py-0">
      <v-card-text>
        <v-list dense>
          <v-list-item>
            <v-list-item-title>{{ $t('menu.signingMenu.status') }}</v-list-item-title>
            <v-switch color="#51b44e" input-value="false" inset>
            </v-switch>
          </v-list-item>
          <v-divider class="py-2"></v-divider>
          <v-list-item>
            <v-list-item-icon><v-icon color="primary">mdi-history</v-icon></v-list-item-icon>
            <v-list-item-title class="font-weight-bold">{{ $t('menu.signingMenu.title') }}</v-list-item-title>
          </v-list-item>
          <v-list-item>
            <v-list-item-title>{{ $t('menu.signingMenu.connectionHour') }}</v-list-item-title>
          </v-list-item>
          <v-list-item>
            <v-list-item-title>{{ $t('menu.signingMenu.connectionTime') }}</v-list-item-title>
          </v-list-item>
          <v-divider  class="py-2"></v-divider>
          <v-list-item>
            <v-row>
              <v-col>
                <v-list-item-title>{{ $t('menu.signingMenu.personalStatus') }}</v-list-item-title>
              </v-col>
              <v-col>
                <v-btn-toggle
                    v-model="toggle_exclusive"
                    rounded
                    dense
                >
                  <v-btn small><v-text>ON</v-text></v-btn>
                  <v-btn small><v-icon>mdi-pause</v-icon></v-btn>
                  <v-btn small><v-text>OFF</v-text></v-btn>
                </v-btn-toggle>
              </v-col>
            </v-row>
          </v-list-item>
        </v-list>
      </v-card-text>
    </v-card>
</template>

<script>


export default {
  name: "FichajeMenu.vue",
  props: {
    user:{type:Object, required: true}
  },
  data(){
    return{
      toggle_exclusive: undefined
    }
  }

}
</script>

<style scoped>

</style>