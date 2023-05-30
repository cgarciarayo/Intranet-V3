<template>
     <div class="vista-validacionManager">
        <v-card
      elevation="0"
      class="rounded-xl mt-5 mr-3 ml-3 px-3"
      tile
      color="background3"
    >
    <v-row  class="pt-5 ml-3 pb-5">
        <h2 class="font-weight-bold mt-1">{{ this.pageTitle }}</h2>
    </v-row>
    <v-row class="d-flex flex-row justify-space-between mb-8">
        <v-row class="ml-3 mt-3">
          <v-subheader class="pr-0 hide_element1000px">{{
            this.$t("lRowsPerPage")
          }}</v-subheader>
          <v-select
            v-model="pageOptions.itemsPerPage"
            :items="itemsPerPageList"
            class="px-3 mx-3 mt-2 py-0 "
            style="max-width: 90px"
          ></v-select>
        </v-row>
        <v-row class="mr-0 d-flex flex-row justify-end mt-3">
          <v-subheader class="pr-5 d-md-flex"
            >{{  }} {{ $t("lElementsFounded") }}</v-subheader
          >
          <p class="mb-0 mt-3 pr-0 hide_element1000px">{{ $t("lGoToPage") }}</p>
          <v-select
            v-model="pageOptions.page"
            :items="getArrayNumPages(pageOptions.totalPages)"
            class="px-3 mr-1 mt-2 py-0"
            style="max-width: 90px"
          ></v-select>
        </v-row>
      </v-row>
    <v-data-table
    :headers="headers"
    hide-default-footer
    fixed-header
    class="elevation-0 table mt-3 mb-3"
    :loading-text="$t('lLoading')"
    :no-data-text="this.$t('tNoDataAvailable')"
    :items-per-page="pageOptions.itemsPerPage"
    @page-count="pageOptions.pageCount = $event"
    :header-props="{ sortIcon: null }"
    :disable-sort="true"
    :options.sync="pageOptions"
    :class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
        }"
    >
     <template #[`item.validar`]="{ item }">
        <v-tooltip bottom>
            <template #activator="{ on, attrs }">
        <v-btn
                icon
                small
                color="green"
                @click="confirmarValidate(item)"
                v-bind="attrs"
                v-on="on"
              >
                <v-icon>mdi-check-circle-outline</v-icon>
              </v-btn>
            </template>
             <span>{{ $t("tValidate") }}</span>
        </v-tooltip>
        <v-tooltip bottom>
            <template #activator="{ on, attrs }">
              <v-btn
                icon
                small
                color="red"
                @click="confirmarRechazo(item)"
                v-bind="attrs"
                v-on="on"
              >
                <v-icon>mdi-close-circle-outline</v-icon>
              </v-btn>
            </template>
            <span>{{ $t("bReject") }}</span>
          </v-tooltip>
     </template>

    </v-data-table>
        </v-card>
<v-card color="transparent" elevation="0" class="px-5">
    <v-row class="mt-3 d-flex flex-row justify-space-between">
      <v-col cols="auto">
        <v-row class="ml-2">
          <p class="mb-0 mt-3 pr-0">{{this.$t('lRowsPerPage')}}</p>
          <v-select v-model="pageOptions.itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0" style="max-width: 90px"></v-select>
        </v-row>
      </v-col>
      <v-col cols="auto" class="custom-pagination" >
        <v-pagination   v-model="pageOptions.page" :length="pageOptions.pageCount" :total-visible="5" class="mt-n2"></v-pagination>
      </v-col>
      <v-col cols="auto" md="auto" class="mr-0">
        <v-row justify="end">
          <p class="mb-0 mt-3 pr-0">{{this.$t('lGoToPage')}}</p>
          <v-select v-model="pageOptions.page" :items="getArrayNumPages(pageOptions.pageCount)" class="px-3 mr-1 mt-2 py-0" style="max-width: 90px" ></v-select>
        </v-row>
      </v-col>
    </v-row>
  </v-card>
     </div>
</template>
<script>


export default ({
   name:"validacionPermisosManager",
   data(){
    return{
      itemsPerPageList: [5, 10, 15, 20],
      pageOptions: {
        page: 1,
        itemsPerPage: 5,
        totalPages: 0,
        pageCount: 0,
      },
      headers:[
        
        {text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', sortable: true, class: 'headerTableColor'},
        {text: this.$t('lEmployee'), value: 'empleado', align: 'left', sortable: true, class: 'headerTableColor'},
        {
          text: this.$t("lStartDate"),
          value: "fechaInicio",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lEndDate"),
          value: "fechaFin",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t('lState'),
          value: 'estado',
          class: 'headerTableColor'
        },
        {
          text: this.$t('tValidate'),
          value: 'validarPermisoManager',
          class: 'headerTableColor'
        }
        
      ]

    }

   },
  methods:{
    getArrayNumPages(value) {
      let range = (start, stop, step) =>
        Array.from(
          { length: (stop - start) / step + 1 },
          (_, i) => start + i * step
        );
      return range(1, value, 1);
    },

  },
   computed:{
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
   }
})
</script>
