<template>
  <div>
    <v-card elevation="0" class="rounded-xl mt-5 pa-5" tile color="background3">
      <v-row class="d-flex flex-row justify-space-between px-sm-5 mb-2">
        <v-row class="mt-3">
          <v-subheader class="pr-0 hide_element1300px">{{ this.$t('lRowsPerPage') }}</v-subheader>
          <v-select v-model="pageOptions.itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0"
                    style="max-width: 90px" @update:items-per-page="updateData(false)"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-none d-md-flex hide_element1300px">{{ totalItems }} {{ $t('lElementsFounded') }}
          </v-subheader>
          <p class="mb-0 mt-3 pr-0 hide_element1300px">{{ $t('lGoToPage') }}</p>
          <v-select v-model="pageOptions.page" :items="getArrayNumPages(totalPages)"
                    class="px-3 mr-1 mt-2 py-0 hide_element1300px" style="max-width: 90px"
                    @change="updateData(false)"></v-select>
        </v-row>
      </v-row>
      <v-data-table
          :id="!isDark ? 'tableSelecableLight' : 'tableSelecableDark'"
          :headers="headers"
          :items="elements"
          :page.sync="pageOptions.page"
          :class="{scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark,
                  headerTablaDark: isDark, headerTablaLight: !isDark, 'elevation-0': true, 'ma-1': true}"
          :item-key="itemKey"
          :header-props="{ sortIcon: null }"
          v-model="selectedObject"
          hide-default-footer
          @page-count="pageCount = $event"
          :items-per-page="pageOptions.itemsPerPage"
          :loading="loadingData"
          :checkbox-color="'iconColor'"
          show-select
          return-object
          :sort-by="itemKey"
          :single-select="selection"
          :server-items-length="totalItems"
          :option.sync="pageOptions"
          :loading-text="$t('lNotAvailable')"
          :search="search"
          :no-reults="this.elements.length===0"
          :no-data-text="this.$t('tNoDataAvailable')"
          :options="options"
          @input="saveObjects"
          @toggle-select-all="toggleSelectAllItemsInAssignTable"
          @update:items-per-page="updateData"
      >

        <template v-slot:[`item.nombreCompletoEmpleado`]="{ item }">
          {{ item.nombre + " " + item.primerApellido + " " + item.segundoApellido }}
        </template>

        <template v-slot:[`item.nombreCompletoManager`]="{ item }">
          {{ item.manNombre + ' ' + item.manPrimerApellido }}
        </template>

        <template v-slot:[`item.fechaInicio`]="{ item }">
          {{ setSeparatorToDatePickerDays(item.fechaInicio) }}
        </template>

        <template v-slot:[`item.fechaFin`]="{ item }">
          {{ setSeparatorToDatePickerDays(item.fechaFin) }}
        </template>

        <template v-slot:[`item.idCiaEmpleado`]="{ item }">
          <span class="text_light font-weight-bold">{{ item.idCiaEmpleado }}</span>
        </template>

        <template v-slot:[`item.idProyecto`]="{ item }">
          <span class="text_light font-weight-bold">{{ item.idProyecto }}</span>
        </template>

        <template v-slot:[`item.idUnidadEjecucion`]="{ item }">
          <span class="text_light font-weight-bold">{{ item.idUnidadEjecucion }}</span>
        </template>

        <template v-slot:[`item.idCliente`]="{ item }">
          <span class="text_light font-weight-bold">{{ item.idCliente }}</span>
        </template>


      </v-data-table>
    </v-card>
    <v-card color="transparent" elevation="0" class="px-5">
      <v-row class="mt-3 d-flex flex-row justify-space-between">
        <v-col cols="auto">
          <v-row>
            <p class="mb-0 mt-3 pr-0 hide_element1300px">{{ this.$t('lRowsPerPage') }}</p>
            <v-select v-model="pageOptions.itemsPerPage" :items="itemsPerPageList"
                      class="px-3 mx-3 mt-2 py-0" style="max-width: 90px" 
                      @update:items-per-page="updateData(false)"></v-select>
          </v-row>
        </v-col>
        <v-col cols="auto" class="custom-pagination">
          <v-pagination v-model="pageOptions.page" :length="totalPages" :total-visible="5" :key="paginationkey" class="mt-n2" 
                        @input="updateData(true)"></v-pagination>
        </v-col>
        <v-col cols="auto" class="mr-0">
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0 hide_element1300px">{{ this.$t('lGoToPage') }}</p>
            <v-select v-model="pageOptions.page" :items="getArrayNumPages(totalPages)"
                      class="px-3 mr-1 mt-2 py-0 hide_element1300px" style="max-width: 90px"
                      @change="updateData(false)"></v-select>
          </v-row>
        </v-col>
      </v-row>
    </v-card>
  </div>
</template>

<script>
import dateFormatting from "../mixins/dateFormatting";

export default {
  name: "componenteTablaSelecable.vue",
  mixins: [dateFormatting],
  props: {
    headers: {type: Array, required: true},
    elements: {type: Array, required: true},
    selectedElements: {type: Array},
    search: {type: String},
    totalPages: {type: Number, required: true},
    totalItems: {type: Number, required: true},
    itemKey: {type: String, required: true},
    selection: {type: Boolean, required: true},
    options: {type: Object},
    loadingData:{type:Boolean},
  },
  data() {
    return {
      itemsPerPageList: [5, 10, 15, 20],
      pageOptions: {
        page: 1,
        itemsPerPage: 5,
        numPag: false, // Nueva variable utilizada para los casos de "retrieveEmpleados" (línea 292 de "EmpleadoSelector").
      },
      objectsList: [],
      selectedObject: [],
      allElementsSelected: false,
      paginationkey:0
    }
  },
  methods: {
    toggleSelectAllItemsInAssignTable(event) {
      if (event.value) {
        this.allElementsSelected = true
        this.getAllElements()
      } else {
        this.allElementsSelected = false
        this.selectedObject = []
      }
    },

    /****************************************************************************************************
     * Modificación: se recoge true o false del template según el caso del desplegable del nº de items  *
     * por página o del cambio de página.                                                               *
     ****************************************************************************************************/

    updateData(val) {
      this.pageOptions.numPag = val
      this.$emit('updateData', this.pageOptions)
    },
    getAllElements() {
      this.$emit('getAllElements')
    },
    /**Envía al padre los objetos seleccionados en la tabla */
    saveObjects() {
      this.objectsList = this.selectedObject
      this.$emit('saveObjects', this.objectsList)
    },
    getArrayNumPages(value) {
      let range = (start, stop, step) => Array.from({length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
     //Metodo que fuerza que se refresque la paginación
     updatePagination() {
      this.paginationKey++;
    },
  },
  watch: {
    selectedElements(newVal, oldVal) {
      if (newVal.length === 0 && newVal !== oldVal) {
        this.selectedObject = []
        this.objectsList = []
      }
    },
    //En el caso en el que cambie la ruta, se resetean los parámetros
    '$route.params.originView': {
      handler: function (search) {
        if (this.vistaSelector !== search) {
          this.vistaSelector = search
          if (this.selectedObject !== undefined) {
            this.selectedObject = []
          }
        }
      },
      deep: true,
      immediate: true
    },

    //Ordena la actualización cuando ve un cambio en items por pagina
    'pageOptions.itemsPerPage': function (newVal, oldVal) {
      console.log("itemsPerPage");
      if (newVal !== oldVal) {
        this.updatePagination();
        this.updateData();
      }
    },
      //Ordena la actualización cuando ve un cambio en total de paginas, si el numero total de paginas es menor que el anterior se queda en la primera pagina
      'totalPages':function (newVal, oldVal) {
        console.log("totalpages");
      if (newVal !== oldVal) {
        if(newVal < oldVal){
          this.pageOptions.page=1;
        }
        this.updatePagination();
        this.updateData();
      }
    },
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark
    }
  },
  mounted() {
    this.selectedObject = this.selectedElements
  }
}
</script>

