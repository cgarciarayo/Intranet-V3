<template>
  <div class="vista-mantenimiento">
    <!--Cabecera-->
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="mt-5 mb-5 ml-0">
        <div>
          <h2>{{ this.pageTitle }}</h2>
        </div>
      </v-row>
      <v-row>
        <v-text-field
          outlined
          v-model="permissionSearched"
          class="text-field-class ml-3"
          append-icon="mdi-form-select"
          :label="$t('lFilerPermisos')"
        />
      </v-row>
      <v-row class="justificacion-botonera pr-3">
        <v-btn @click="addItem" color="primary" class="ml-3 mb-4">{{
          $t("bAdd")
        }}</v-btn>
      </v-row>
    </v-card>
    <!--TABLA-->
    <v-card
      elevation="0"
      class="rounded-xl mt-5 mr-3 ml-3 px-3"
      tile
      color="background3"
    >
      <v-data-table
      :items="permissions"
      :headers="headers"
        class="elevation-0 table mt-3 mb-3"
        :class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
        }"
        hide-default-footer
      >
      </v-data-table>
    </v-card>

    <!--DIALOGO para dar de alta permiso-->
    <v-dialog
      :max-width="width"
      @click:outside="closeDialog"
      v-model="dialog"
      persistent
    >
      <v-form ref="form">
        <v-card tile color="background3" class="pa-8">
          <!--Título-->
          <v-row class="pb-4">
            <h3 class="ml-3">{{ this.$t("tNewPermission") }}</h3>
          </v-row>
          <v-row>
            <!--Nombre del permiso-->
            <v-col cols="12" sm="6">
              <v-autocomplete
                class="text-field-class"
                outlined
                append-icon="mdi-text"
                :label="$t('lPermissionName')"
              >
              </v-autocomplete>
            </v-col>
            <!--Numero de dias-->
            <v-col cols="12" sm="6">
              <v-text-field
                outlined
                class="text-field-class"
                type="number"
                append-icon="mdi-calendar-clock"
                min="0"
                :label="$t('lDaysNumber')"
              ></v-text-field>
            </v-col>
          </v-row>
          <v-row>
            <!--Descripcion-->
            <v-col cols="12" sm="12">
              <v-textarea
                outlined
                class="text-field-class"
                :label="$t('lDescription')"
                rows="1"
              ></v-textarea>
            </v-col>
          </v-row>
          <v-row>
            <!--Condicion especial-->
            <v-col cols="12" sm="6">
              <v-checkbox
                class="my-0"
                :label="$t('lPermissionCondition')"
                @click="allowSpecialCondition()"
              >
              </v-checkbox>
            </v-col>
          </v-row>
          <v-row>
            <!--Numero de dias especial-->
            <v-col cols="12" sm="6">
              <v-text-field
                :disabled="specialCondition"
                outlined
                class="text-field-class"
                type="number"
                append-icon="mdi-calendar-clock"
                min="0"
                :label="$t('lDaysNumber')"
              ></v-text-field>
            </v-col>
          </v-row>
          <v-row>
            <!--Descripción dias especiales-->
            <v-col cols="12">
              <v-textarea
                :disabled="specialCondition"
                outlined
                class="text-field-class"
                :label="$t('lDescription')"
                rows="1"
              ></v-textarea>
            </v-col>
          </v-row>
          <v-row class="justificacion-botonera mr-1">
            <v-btn class="mr-5 ml-3" color="primary">
              {{ $t("bSave") }}
            </v-btn>
            <v-btn
              :class="{
                btn_selector_light: !isDark,
                btn_selector_dark: isDark,
              }"
              @click="closeDialog()"
              >{{ $t("bCancel") }}</v-btn
            >
          </v-row>
        </v-card>
      </v-form>
    </v-dialog>
  </div>
</template>
<script>
export default {
  name: "gestionPermisos",
  data() {
    return {
      dialog: false,
      width: "70%",
      specialCondition: true,
      headers:[
        {text:this.$t('lName'),class: "headerTableColor",cellClass: 'text-truncate truncate-config'},
        {text:this.$t('lDaysNumber'),class: "headerTableColor",cellClass: 'text-truncate truncate-config'},
        {text:this.$t('lDescription'),class: "headerTableColor"},
        {text:"actions",value:'actions',class: "headerTableColor"}
      ],
      permissions:[],
      permissionSearched:""
    };
  },
  methods: {
    addItem() {
      this.dialog = true;
    },
    closeDialog() {
      this.dialog = false;
    },
    allowSpecialCondition() {
      if (this.specialCondition === true) {
        this.specialCondition = false;
      } else {
        this.specialCondition = true;
      }
    },
    getAllPermissions(){

    }
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
};
</script>
