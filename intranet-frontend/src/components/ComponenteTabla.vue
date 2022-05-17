<template>
  <div>
    <v-card elevation="0" class="rounded-xl my-5 pa-5" tile color="background3">
      <!--<v-row>
        <v-breadcrumbs :items="information" divider="|"></v-breadcrumbs>
      </v-row>-->
      <!--<v-row class="px-5">
        <v-col cols="12" sm="8">
          <v-row>
            <v-col cols="6" sm="2">
              <v-autocomplete :items="codeOptions" outlined label="Código" prepend-inner-icon="mdi-layers-triple"  class="text-field-class">
              </v-autocomplete>
            </v-col>
            <v-col cols="6" sm="2">
              <v-autocomplete :items="statusOptions" outlined label="Estado" prepend-inner-icon="mdi-download-circle-outline" class="text-field-class">
              </v-autocomplete>
            </v-col>
            <v-col cols="6" sm="2">
              <v-autocomplete :items="dateOptions" outlined label="Fecha" prepend-inner-icon="mdi-calendar" class="text-field-class">
              </v-autocomplete>
            </v-col>
            <v-col cols="6" sm="1">
              <v-autocomplete :items="accionesLote" outlined class="text-field-class">
                <v-icon>mdi-plus</v-icon>
              </v-autocomplete>
            </v-col>
          </v-row>
        </v-col>
        <v-spacer></v-spacer>
        <v-col cols="12" sm="2" align="right">
          <v-btn>Filtrar
          </v-btn>
        </v-col>
      </v-row>-->
      <v-row>
        <v-col cols="12" sm="6">
          <v-row>
            <v-subheader>Filas por página</v-subheader>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
          </v-row>
        </v-col>
        <v-col cols="12" sm="6" align="right">
          <v-row justify="end">
            <v-subheader>{{elements.length}} Elementos encontrados</v-subheader>
            <p class="mb-0 mt-3 pr-3">Ir a la pagina</p>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize" ></v-select>
          </v-row>
        </v-col>
      </v-row>
      <v-data-table :headers="headers" :items="elements" :page.sync="page"
                    hide-default-footer  @page-count="pageCount = $event" :items-per-page="itemsPerPage"
                    :loading="this.elements.length === 0" class="elevation-0"
                    :loading-text="$t('lLoading')" :search="search">
        <template v-slot:[`item.idCiaDirector`]="{ item }">
          <template v-if="item.empleadoDirector">
            {{item.empleadoDirector.idCiaEmpleado}} - {{item.empleadoDirector.nombre}} {{item.empleadoDirector.primerApellido}} {{item.empleadoDirector.segundoApellido}}
          </template>
          <template v-else>
            -
          </template>
        </template>

        <template v-slot:[`item.idCiaPM`]="{ item }">
          <template v-if="item.empleadoPM">
            {{item.empleadoPM.idCiaEmpleado}} - {{item.empleadoPM.nombre}} {{item.empleadoPM.primerApellido}} {{item.empleadoPM.segundoApellido}}
          </template>
          <template v-else>
            -
          </template>
        </template>
        <!-- acciones de menu -->
        <template slot="item.actions" slot-scope="{item}">
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="editItem(item)">
                  <v-list-item-content>
                    <v-list-item-title>{{ $t('ttEdit') }}</v-list-item-title>
                  </v-list-item-content>
              </v-list-item>
              <v-list-item  @click="deleteItem(item)">
                <v-list-item-content>
                  <v-list-item-title>{{ $t('ttDelete') }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>
      </v-data-table>
    </v-card>
    <v-card color="background1" elevation="0" class="px-5">
      <v-row>
        <v-col cols="12" sm="4">
          <v-row>
            <v-subheader>Filas por página</v-subheader>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
          </v-row>
        </v-col>
        <v-col cols="12" sm="4">
          <v-pagination v-model="page" :length="pageCount"></v-pagination>
        </v-col>
        <v-spacer></v-spacer>
        <v-col cols="12" sm="4" align="right">
          <v-row justify="end">
            <v-subheader>{{elements.length}} Elementos encontrados</v-subheader>
            <p class="mb-0 mt-3 pr-3">Ir a la pagina</p>
            <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>
  </div>
</template>

<script>
export default {
  name: "ComponenteTabla",
  props:{
    headers:{type:Object, required:true},
    elements:{type:Object, required: true},
    callEdit:{type:Function},
    callDelete:{type:Function},
    search:{type:String},
  },
  data() {
    return {
      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
      information:[
        {text: 'Todos los elementos', disabled: false,},
        {text: 'Proyectos Activos', disabled: false,},
        {text: 'Proyectos en proceso', disabled: false,},
        {text: 'Proyectos Cancelados', disabled: false,},
        {text: 'Papelera', disabled: false,}
      ],
      codeOptions:[
          'Orden ascendente',
          'Orden descendente'
      ],
      statusOptions:[
          'Activo',
          'Aprobado',
          'En proceso',
          'Cancelado',
          'Rechazados'
      ],
      dateOptions:[
          'Más recientes',
          'Más antiguos',
          'Año en curso',
          'Años anteriores'
      ]
    }
  },
  methods:{
    editItem(item){
      this.callEdit(item)
    },
    deleteItem(item){
      this.callDelete(item)
    }
  }
}
</script>

<style scoped>
.selectSize {
  max-width: 75px;
}

</style>