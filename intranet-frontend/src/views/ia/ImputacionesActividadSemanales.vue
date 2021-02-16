<template>
  <div>
    <div class="mt-5 ml-5" v-if=this.pageTitle>
      <h1>{{ this.pageTitle }}</h1>
    </div>
    <v-card class="ma-5" elevation="4">
      <v-card-title class="pb-0" v-for="(user,i) in user" :key="i">
        {{ user.idCiaEmpleado }} - {{ user.nombreCompleto }}
      </v-card-title>
      <div class="ml-4 mt-5">
        <v-row>
          <v-col cols="auto"><h3>Imputación Actividad</h3></v-col>
        </v-row>
        <v-row>
          <v-col cols="auto"><h3>Período: </h3></v-col>
          <v-col cols="auto" class="pl-0"><label>{{ period }}</label></v-col>
          <div class="row">
            <v-col cols="auto" class="ml-4"><h3>Estado: </h3></v-col>
            <v-col cols="auto" class="pl-0 pr-5"><label width="87">{{ estadoIA }}</label></v-col>
          </div>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <div class="row myDiv">
            <v-col cols="auto" class="ml-4">
              <label>Días Future</label>
              <v-icon color="blue">mdi-palette-swatch</v-icon>
            </v-col>
            <v-col cols="auto">
              <label>Días Festivos</label>
              <v-icon color="red">mdi-palette-swatch</v-icon>
            </v-col>
          </div>
          <div class="row myDiv">
            <v-col cols="auto" class="ml-4">
              <label>Jornada reducida</label>
              <v-icon color="yellow">mdi-palette-swatch</v-icon>
            </v-col>
            <v-col cols="auto">
              <label>Jornada Intensiva</label>
              <v-icon color="green">mdi-palette-swatch</v-icon>
            </v-col>
          </div>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-row>
      </div>
      <template>
        <v-data-table class="form"
                      :headers="headers"
                      :items="item"
                      hide-default-footer
        >
          <template v-slot:[`item.idProyecto`]="{ item }">
            <v-text-field v-model="item.idProyecto" class="input-number" hide-details dense value="0" align="center">
              <template v-slot:append-outer>
                <v-icon color="primary" @click="prueba()">
                  mdi-magnify
                </v-icon>
              </template>
            </v-text-field>
          </template>

          <template v-slot:[`item.actividad`]="{ item }">
            <v-select dense hide-details
                      v-model="item.actividad"
                      :items="activity"
                      label="Selecciona la Actividad"
                      autowidth
            ></v-select>
          </template>

          <template v-slot:[`item.L`]="{ item }">
            <v-text-field v-model="item.L" class="input-number" type="number" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.M`]="{ item }">
            <v-text-field v-model="item.M" class="input-number"  type="number" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.X`]="{ item }">
            <v-text-field v-model="item.X" class="input-number" type="number" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.J`]="{ item }">
            <v-text-field v-model="item.J" class="input-number" type="number" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.V`]="{ item }">
            <v-text-field v-model="item.V" class="input-number" type="number" min="0" hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.S`]="{ item }">
            <v-text-field v-model="item.S" class="input-number" type="number" min="0"  disabled hide-details dense value="0" align="center">
            </v-text-field>
          </template>
          <template v-slot:[`item.D`]="{ item }">
            <v-text-field v-model="item.D" class="input-number" type="decimals" min="0"  disabled hide-details dense value="0" align="center">
            </v-text-field>
          </template>

          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon color="primary" v-bind="attrs" v-on="on" @click="editItem(item)">mdi-plus</v-icon>
              </template>
              <span>Añadir Fila</span>
            </v-tooltip>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon color="error" v-bind="attrs" v-on="on" @click="prueba(item)">mdi-delete-outline</v-icon>
              </template>
              <span>Eliminar Fila</span>
            </v-tooltip>
          </template>

          <template v-slot:[`item.total`]="{ item }">
            <v-chip id="sumTotal"  color="primary" dark>{{ sumaFila(item) }}</v-chip>
          </template>
        </v-data-table>
      </template>
      <v-card-title>
        <v-spacer></v-spacer>
        <v-btn
          right
          color="primary"
          @click="prueba(item)">Guardar</v-btn>
      </v-card-title>
    </v-card>
  </div>
</template>

<script>
export default {
  name: 'imputacionActividadSemanal',
  data () {
    return {
      activity: ['', 'Actividad 1', 'Actividad 2', 'Actividad 3'],
      days: ['L', 'M', 'X', 'J', 'V', 'S', 'D'],
      estadoIA: '',
      headers: [
        { text: 'Cod. Proyecto', value: 'idProyecto', sortable: false, align: 'Left', width: '10%' },
        { text: '', value: 'nombre', sortable: false, filterable: false, width: '25%' },
        { text: 'Actividad', value: 'actividad', align: 'left', sortable: false, width: '20%' },
        { text: 'L', value: 'L', sortable: false, width: '%', align: 'center' },
        { text: 'M', value: 'M', sortable: false, width: '%', align: 'center' },
        { text: 'X', value: 'X', sortable: false, width: '%', align: 'center' },
        { text: 'J', value: 'J', sortable: false, width: '%', align: 'center' },
        { text: 'V', value: 'V', sortable: false, width: '%', align: 'center' },
        { text: 'S', value: 'S', sortable: false, width: '%', align: 'center' },
        { text: 'D', value: 'D', sortable: false, width: '%', align: 'center' },
        { text: 'Total', value: 'total', sortable: false, width: '2%', align: 'center' },
        { text: '', value: 'actions', sortable: false, width: '6%', align: 'center' }
      ],
      item: [{ idProyecto: 0, nombre: 'Future Space', estado: '', horasSemanales: 40, actividad: 'Actividad 1', L: 8, M: 7, X: 0, J: 3, V: 0, S: 0, D: 0 }],
      period: 'del 10 al 15 de noviembre',
      rows: ['row'],
      user: [{ idCiaEmpleado: 9999, nombreCompleto: 'Usuario Apellido1 Apellido2' }]

    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
    isDisabled () {
      if (this.rows.length < 1) {
        return true
      } else {
        return false
      }
    }
  },
  methods: {
    prueba (item) {
      return console.log('item')
    },
    addRow (index) {
      this.rows.push('row')
      return console.log(this.rows)
    },
    removeRow (index) {
      this.rows.splice(index, 1)
    },
    sumaFila (item) {
      const total = parseFloat(item.L) + parseFloat(item.M) + parseFloat(item.X) + parseFloat(item.J) + parseFloat(item.V) + parseFloat(item.S) + parseFloat(item.D)
      this.isCompleted(total, item.horasSemanales)
      return total
    },
    isCompleted (total, horasSemanales) {
      if (horasSemanales <= total) {
        this.estadoIA = 'Completado'
      } else {
        this.estadoIA = 'Pendiente'
      }
    }
  }
}
</script>

<style scoped>
.input-number >>> input {
  text-align: center;
}
.myDiv {
  flex: 0 0 auto;
}

</style>
