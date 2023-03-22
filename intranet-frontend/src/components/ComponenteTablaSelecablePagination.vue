<template>
  <div>
    <v-card elevation="0" class="rounded-xl mt-5 pa-5" tile color="background3">
      <v-row class="d-flex flex-row justify-space-between px-sm-5 mb-2">
        <v-row class="mt-3">
          <v-subheader class="pr-0 hide_element1300px">{{ this.$t('lRowsPerPage') }}</v-subheader>
          <v-select v-model="pageOptions.itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0"
                    style="max-width: 90px" @update:items-per-page="updateData"></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-none d-md-flex hide_element1300px">{{ totalItems }} {{ $t('lElementsFounded') }}
          </v-subheader>
          <p class="mb-0 mt-3 pr-0 hide_element1300px">{{ $t('lGoToPage') }}</p>
          <v-select disabled v-model="pageOptions.page" :items="getArrayNumPages(totalPages)"
                    class="px-3 mr-1 mt-2 py-0 hide_element1300px" style="max-width: 90px"
                    @update:items-per-page="updateData"></v-select>
        </v-row>
      </v-row>
      <v-data-table
          id="tableSelecableLight"
          v-if="!isDark"
          :headers="headers"
          :items="elements"
          :page.sync="pageOptions.page"
          :class="{scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark,
        headerTablaDark: isDark, headerTablaLight: !isDark}"
          :item-key="itemKey"
          :header-props="{ sortIcon: null }"
          v-model="selectedObject"
          hide-default-footer
          @page-count="pageCount = $event"
          :items-per-page="pageOptions.itemsPerPage"
          :loading="loadingData"
          :checkbox-color="'iconColor'"
          class="elevation-0"
          show-select
          return-object
          :single-select="selection"

          :server-items-length="totalItems"
          :option.sync="pageOptions"


          :loading-text="$t('lNotAvailable')"
          :search="search"
          :no-reults="this.elements.length===0"
          :no-data-text="this.$t('tNoDataAvailable')"
          :options="options"
          style="margin: 5px"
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
      <v-data-table
          id="tableSelecableDark"
          v-if="isDark"
          :headers="headers"
          :items="elements"
          :page.sync="pageOptions.page"
          :class="{scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark,
                 headerTablaDark: isDark, headerTablaLight: !isDark}"
          :item-key="itemKey"
          v-model="selectedObject"
          hide-default-footer
          @page-count="pageCount = $event"
          :items-per-page="pageOptions.itemsPerPage"
          :loading="loadingData"
          class="elevation-0"
          show-select
          :sort-by="itemKey"
          :checkbox-color="'iconColor'"
          return-object

          :server-items-length="totalItems"
          :option.sync="pageOptions"

          :single-select="selection"
          :loading-text="$t('lNotAvailable')"
          :search="search"
          :no-reults="this.elements.length===0"
          :no-data-text="this.$t('tNoDataAvailable')"
          :options="options"
          style="margin: 5px"
          @input="saveObjects"
          @toggle-select-all="toggleSelectAllItemsInAssignTable"
          @update:items-per-page="updateData">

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
                      class="px-3 mx-3 mt-2 py-0 hide_element1300px" style="max-width: 90px"></v-select>
          </v-row>
        </v-col>
        <v-col cols="auto" class="custom-pagination">
          <v-pagination v-model="pageOptions.page" :length="totalPages" :total-visible="5" class="mt-n2"
                        @input="updateData"></v-pagination>
        </v-col>
        <v-col cols="auto" class="mr-0">
          <v-row justify="end">
            <p class="mb-0 mt-3 pr-0 hide_element1300px">{{ this.$t('lGoToPage') }}</p>
            <v-select v-model="pageOptions.page" :items="getArrayNumPages(totalPages)"
                      class="px-3 mr-1 mt-2 py-0 hide_element1300px" style="max-width: 90px"
                      @change="updateData"></v-select>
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
        page: 0,
        itemsPerPage: 5,
      },
      objectsList: [],
      selectedObject: [],
      allElementsSelected: false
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
    updateData() {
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
  },
  watch: {
    selectedElements(newVal, oldVal) {
      if (newVal.length === 0 && newVal !== oldVal) {
        this.selectedObject = []
        this.objectsList = []
      }
    },
    // en esta vista se limita al 10 el numero de empleados que se pueden seleccionar
    // selectedObject(val, oldVal) {
    //   if (this.$route.name === 'desgloseMensual' && val != undefined) {
    //     if (val.length > 10) {
    //       this.$nextTick(() => {
    //         this.selectedObject = oldVal
    //       })
    //     }
    //   }
    // },

    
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
    }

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

<style scoped>

</style>
