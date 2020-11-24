<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-row>
        <v-col cols="12" md="9">
          <v-card tile elevation="4">
            <v-row>
              <v-col>
                <v-card-title>
                  <v-card-text>
                    Listado de solicitudes
                  </v-card-text>
                </v-card-title>
                <v-divider inset></v-divider>
                <v-data-table
                  :headers="headers"
                  :items="elements">
                </v-data-table>
              </v-col>
            </v-row>
          </v-card>
        </v-col>
        <v-col cols="12" md="3">
          <v-card tile elevation="4">
            <v-card-title>
              <v-card-text align="center">
                Dias consumidos
              </v-card-text>
            </v-card-title>
          </v-card>
        </v-col>
      </v-row>

      <v-card>
        <!-- Personalización de footer de tabla para locale -->
        <template v-slot:[`footer.page-text`]="props">
          {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
        </template>
      </v-card>
    </div>
  </div>
</template>

<script>

export default {
  data () {
    return {
      headers: [
        { text: this.$t('lStartDate'), value: 'fechaInicio'},
        { text: this.$t('lEndDate'), value: 'fechaFin'},
        { text: this.$t('lDescription'), value: 'descripción'},
        { text: this.$t('lState'), value: 'estado'},
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ]
    }
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    }
  }
}
</script>
