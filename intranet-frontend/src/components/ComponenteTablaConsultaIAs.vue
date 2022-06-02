<template>
<div>
  <v-col  class=" ml-n1 mt-3 class_tables_consultaIAs"
          v-for="(value, key, index) in injectedItems"
          :key="value.index"
  >
    <v-card class="rounded-xl"  color="background3" elevation="0">
    <v-row class="ml-5 px-sm-5 py-5">
      <div>
        <h3>
          {{ key }} - {{ value[0].nombreProyecto }} - Cliente:
          {{ value[0].cliente }}
        </h3>
      </div>
    </v-row>
    <v-row>
      <!-- Leyendas de tipos de estado de imputaciones -->
      <v-row class="px-sm-5 ml-4">
        <v-col align="end">
          {{ $t("lDifferentCalculatedHours") }}
          <span
              style="background-color:#C44437; padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
        <v-col align="end">
          {{ $t("lModificada") }}
          <span
              style="background-color:#AED6F1; padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
        <v-col align="end">
          {{ $t("lCompletada") }}
          <span
              style="background-color:#2874A6; padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
        <v-col align="end">
          {{ $t("lRejected") }}
          <span
              style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
        <v-col align="end">
          {{ $t("lValidated") }}
          <span
              style="background-color:#7DCEA0;  padding-left:19px; margin-left:5px"
          ></span>
        </v-col>
      </v-row>
    </v-row>

    <v-row class="d-flex flex-row justify-space-between px-sm-5">
      <v-row class="ml-3 mt-3">
        <v-subheader class="pr-0">Filas por página</v-subheader>
        <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 selectSize"></v-select>
      </v-row>
      <v-row class="mr-0 d-flex flex-row justify-end mt-3">
        <v-subheader class="pr-5 d-none d-md-flex">{{value.length}} Elementos encontrados</v-subheader>
        <p class="mb-0 mt-3 pr-0">Ir a la página</p>
        <v-select disabled v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mr-1 mt-2 py-0 selectSize" ></v-select>
      </v-row>
    </v-row>

    <v-data-table
        :headers="headersFinal"
        :disable-sort="true"
        :items="value"
        class="fluid-table px-sm-5 pb-5"
        hide-default-footer
        :items-per-page="itemsPerPage"
        :page.sync="page"
        :class="{fluid_table_dark: isDark, fluid_table_light: !isDark, scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark, headerTablaDark: isDark, headerTablaLight: !isDark}"
    >
      <template v-slot:body="{ items }">
        <tr v-for="item in items" :key="item.index">
          <td
              v-for="header in headersFinal"
              class=" headcol centrar_texto pt-3 pb-3"
              :key="header.index"
          >
            <div v-if="header.value === 'idCiaEmpleado'" class="pl-4">
              {{ item.empleados.idCiaEmpleado }}
            </div>
            <div v-else-if="header.value === 'empleados'" class="pl-4">
              {{
                item.empleados.nombre +
                " " +
                item.empleados.primerApellido +
                " " +
                item.empleados.segundoApellido
              }}
            </div>
            <div v-else-if="header.value === 'unidadEjecucion'" class="pl-4">
              {{ item.unidadEjecucion }}
            </div>
            <div v-else-if="header.value === 'actividad'" class="pl-4">
              {{ item.empleados.actividad }}
            </div>
            <div v-else-if="header.value === 'total'" class="pl-4">
              {{ item.empleados.horasTotales }}
            </div>
            <div style="text-align: center"
                 v-else-if="
                    item.empleados.fechaImputacion.includes(header.value)
                  "
                 :class="
                    estadoImputaciones[
                      item.empleados.horasImputadas[
                        item.empleados.fechaImputacion.indexOf(header.value)
                      ].value
                    ]
                  "
            >
              {{
                item.empleados.horasImputadas[
                    item.empleados.fechaImputacion.indexOf(header.value)
                    ].key
              }}
            </div>
            <div style="text-align: center" v-else>
              0
            </div>
          </td>
        </tr>
        <tr class="text-center header totalcol">
          <td colspan="4">
            <b class="pl-4">{{ $t("lTotalHoursCalculated") }}</b>
          </td>
          <td
              v-for="(header, i) in headersFinal.slice(
                  4,
                  headersFinal.length
                )"
              :key="i"
              class="Diferencia pt-3 pb-3"
          >
            <div v-if="header.value === 'total'" class="pl-4 pt-3 pb-3">
              {{ total[index]["total"] }}
            </div>
            <div style="text-align: center"
                 v-else-if="Object.keys(total[index]).includes(header.value)"
            >
              {{ total[index][header.value] }}
            </div>
            <div style="text-align: center" v-else>
              0
            </div>
          </td>
        </tr>
      </template>
    </v-data-table>
  </v-card>

  <v-card color="background1" elevation="0" class="px-sm-5 mt-5" >
    <v-row class="d-flex flex-row justify-space-between">
      <v-row class="ml-3">
        <v-subheader class="pr-0">Filas por página</v-subheader>
        <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0 selectSize"></v-select>
      </v-row>
      <v-pagination v-model="page" :length="pageCount"></v-pagination>
      <v-row class="mr-0 d-flex flex-row justify-end">
        <v-subheader class="pr-5 d-none d-md-flex">{{injectedItems.length}} Elementos encontrados</v-subheader>
        <p class="mb-0 mt-3 pr-0">Ir a la página</p>
        <v-select disabled v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mr-1 mt-2 py-0 selectSize" ></v-select>
      </v-row>
    </v-row>
  </v-card>

  </v-col>
</div>
</template>

<script>


export default {
  props:{
    headersFinal:{type:Array, required:true},
    injectedItems:{type: Object, required:true},
    total:{type:Object, required:true}
  },
  data(){
    return{

      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],



      estadoImputaciones: [
        "background2",
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],


    }
  },
  methods:{
    horasTotales() {
      let pro = {};
      let header = this.headersFinal;
      header = header.slice(5, header.length);
      Object.values(this.injectedItems).forEach(function(emp, index) {
        if (emp.length !== 0) {
          let suma = [];
          emp.forEach(function(imp) {
            imp.empleados.fechaImputacion.forEach(function(fecha, indexFecha) {
              suma[fecha] = isNaN(suma[fecha])
                  ? imp.empleados.horasImputadas[indexFecha].key
                  : suma[fecha] + imp.empleados.horasImputadas[indexFecha].key;
            });
            suma["total"] = isNaN(suma["total"])
                ? imp.empleados.horasTotales
                : suma["total"] + imp.empleados.horasTotales;
          });
          console.log(suma.total)
          pro[index] = suma;

        }
      });
      this.total = pro;

    }
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
    elementsFinded(value){
      return value.length
    }
  }
}

</script>

<style>


.fluid-table table  thead tr th:nth-of-type(1) {
  position: sticky !important;
  left: 0;
}
.fluid-table table thead tr th:nth-of-type(2) {
  position: sticky !important;
  left: 100px;
}
.fluid-table table thead tr th:nth-of-type(3) {
  position: sticky !important;
  left: 320px;
}
.fluid-table table thead tr th:nth-of-type(4) {
  position: sticky !important;
  left: 540px;
}
.fluid-table table thead tr th:nth-of-type(5) {
  position: sticky !important;
  left: 760px;
}


.centrar_texto td.headcol{
  text-align: center !important;
}


.fluid_table_dark td.headcol:nth-of-type(1) {

  background-color: #204051;
  position: sticky;
  left: 0;
}

.fluid_table_dark td.headcol:nth-of-type(2) {
  background-color: #204051;
  position: sticky;
  left: 100px;
}

.fluid_table_dark td.headcol:nth-of-type(3) {
  background-color: #204051;
  position: sticky;
  left: 320px;

}

.fluid_table_dark td.headcol:nth-of-type(4) {
  background-color: #204051;
  position: sticky;
  left: 540px;
}

.fluid_table_dark td.headcol:nth-of-type(5) {
  background-color: #204051;
  position: sticky;
  left: 760px;
}

.fluid_table_dark tr:nth-of-type(odd) td {
  background-color: rgba(0, 0, 0, .03) ;
}
.fluid_table_light tr:nth-of-type(odd) td{
  background-color: rgba(0, 0, 0, .03) ;
}

.fluid_table_dark tr.totalcol td:nth-of-type(1) {
  background-color: #204051;
  position: sticky;
  left: 0px;
}

.fluid_table_dark tr.totalcol td:nth-of-type(2) {
  background-color: #204051;
  position: sticky;
  left: 760px;
}




.fluid_table_light td.headcol:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0;
}
.fluid_table_light td.headcol:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 100px;
}
.fluid_table_light td.headcol:nth-of-type(3) {
  background-color: white;
  position: sticky;
  left: 320px;
}
.fluid_table_light td.headcol:nth-of-type(4) {
  background-color: white;
  position: sticky;
  left: 540px;
}
.fluid_table_light td.headcol:nth-of-type(5) {
  background-color: white;
  position: sticky;
  left: 760px;
}
.fluid_table_light tr.totalcol td:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0px;
}
.fluid_table_light tr.totalcol td:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 760px;
}





.set-scrollbar .v-data-table__wrapper{
  overflow-x: auto !important;
}

</style>