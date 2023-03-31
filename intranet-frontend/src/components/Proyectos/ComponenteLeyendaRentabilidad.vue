<template>
  <v-card elevation="0" class="rounded-xl mt-5 mr-3 ml-3 px-3" tile color="background3">
    <v-card-subtitle>
            <v-row>
              <v-col class="text-center">
                {{  this.rent.baja }}
                <span style="background-color:#F44336; padding-left:19px; margin-left:5px; border-radius: 4px"></span>
              </v-col>
              <v-col class="text-center">
                {{  this.rent.media }}
                <span style="background-color:#e8e40c; padding-left:19px; margin-left:5px; border-radius: 4px"></span>
              </v-col>
              <v-col class="text-center">
                {{ this.rent.buena }}
                <span style="background-color:#4CAF50; padding-left:19px; margin-left:5px; border-radius: 4px"></span>
              </v-col>
              <v-icon @click="dialogInfoLeyendaEstado=true">
                mdi-help
              </v-icon>
            </v-row>
    </v-card-subtitle>
    <!-- DIALOGO INFORMACION LEYENDA ESTADO RENTABILIDAD-->
    <v-dialog
        class="rounded-xl"
        v-model="dialogInfoLeyendaEstado"
        max-width="1000px"
        overlay-opacity="0"
        transition="dialog-bottom-transition">
      <div>
        <v-card>
          <v-card-title>
          <div class="mt-5 pl-5">
            <h2>{{ $t('tLegendProfitabilityProject') }}</h2>
          </div>
          </v-card-title>
          <v-card-text>
            <v-data-table
                  :headers="headersLeyenda"
                  :items="itemsLeyenda"
                  disable-pagination
                  disable-filtering
                  disable-sort
                  hide-default-footer
                  class="elevation-1"
                  style="margin: 5px"
              >
                <template v-slot:[`item.estado`]="{ item }">
                  <v-chip :color="getColor(item.estado)" dark>
                    {{ item.estado }}
                  </v-chip>
                </template>
            </v-data-table>
          </v-card-text>
        </v-card>
      </div>
    </v-dialog>

  </v-card> 
</template>

<script>
export default {
  name: 'ComponenteLeyendaRentabilidad',

  data(){
    return {
      //Dialogs
      dialogInfoLeyendaEstado: false,
      // Leyenda estado rentabilidad
      rent: {
        baja: "R.A.F <= %R.I - %R.I*20%",
        media: "R.A.F < %R.I - %R.I*10%",
        buena: "R.A.F >= %R.I - %R.I*10%"
      },
      // Info tabla leyenda estado
      headersLeyenda:[
        { text: this.$t('lColour'), value: 'estado', align: 'left', width: '10%'  },
        { text: this.$t('lMeaning'), value: 'significado', align: 'left', width: '40%' },
      ],
      itemsLeyenda:[
        {estado: this.$t('lGood'), significado: this.$t('lGoodRent')},
        {estado: this.$t('lMedium'), significado: this.$t('lMediumRent')},
        {estado: this.$t('lLow'), significado: this.$t('lLowRent')}
      ],
    }
  },

  methods: {

    getColor (estado) {
      if (estado === 'Baja') return 'red'
      else if (estado === 'Media') return 'yellow'
      else return 'green'
    },
  }
  
}
</script>

<style>

</style>