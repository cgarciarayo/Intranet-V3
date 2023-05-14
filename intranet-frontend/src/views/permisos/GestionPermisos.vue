<template>
  <div class="vista-mantenimiento">
    <!--Spinner-->
    <load-spinner
      :dialogLoadSpinner="dialogLoadSpinner"
      :message="message"
    ></load-spinner>
    <!--Dialogo de avisos-->
    <dialog-avisos
      ref="modalDialog"
      :string="stringAviso"
      :title="titleAviso"
      :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon"
    ></dialog-avisos>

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
    <!--TABLA DE PERMISOS-->
    <v-card
      elevation="0"
      class="rounded-xl mt-5 mr-3 ml-3 px-3"
      tile
      color="background3"
    >
      <!--Cabecera de la tabla-->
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
            >{{ pageOptions.totalItems }}
            {{ $t("lElementsFounded") }}</v-subheader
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
      <!--Tabla-->
      <v-data-table
        :headers="headers"
        :items="permissions"
        class="elevation-0 table mt-3 mb-3"
        :class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
        }"
        hide-default-footer
        fixed-header
        :no-data-text="this.$t('tNoDataAvailable')"
        :loading-text="$t('lLoading')"
        :options.sync="pageOptions"
        :server-items-length="pageOptions.totalItems"
      >
        <template v-slot:[`item.actions`]="{ item }">
          <v-menu offset-y transition="slide-y-transition">
            <template v-slot:activator="{ on }">
              <v-btn icon v-on="on">
                <v-icon>mdi-dots-vertical</v-icon>
              </v-btn>
            </template>
            <v-list>
              <v-list-item @click="editItem(item)">
                <v-list-item-content>
                  <v-list-item-title>{{ $t("ttEdit") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
              <v-list-item @click="deletePermission(item)">
                <v-list-item-content>
                  <v-list-item-title>{{ $t("ttDelete") }}</v-list-item-title>
                </v-list-item-content>
              </v-list-item>
            </v-list>
          </v-menu>
        </template>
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
              <v-text-field
                class="text-field-class"
                outlined
                :disabled="allowChangeName"
                append-icon="mdi-text"
                :label="$t('lPermissionName')"
                :rules="[rules.val.required, rules.val.notEmptyText]"
              >
                
              </v-text-field>
            </v-col>
            <!--Check permiso por horas-->
            <v-col cols="12" sm="3">
              <v-checkbox
                class="my-0"
                :label="$t('lPermissionHours')"
                @click="setPermissionsByHour()"
              >
              </v-checkbox>
            </v-col>
            <!--Numero de dias-->
            <v-col cols="12" sm="3">
              <v-text-field
                :value="numDays"
                :disabled="hourCondition"
                outlined
                class="text-field-class"
                type="number"
                append-icon="mdi-calendar-month"
                min="0"
                :label="$t('lDaysNumber')"
                :rules="[rules.val.required]"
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
            <v-col cols="12" sm="3">
              <v-checkbox
                class="my-0"
                :label="$t('lPermissionCondition')"
                @click="allowSpecialCondition()"
              >
              </v-checkbox>
            </v-col>
            <!--Numero de dias especial-->
            <v-col cols="12" sm="9">
              <v-text-field
                :disabled="specialCondition"
                outlined
                :rules="
                  specialCondition
                    ? []
                    : [rules.val.required, rules.val.notEmptyText]
                "
                class="text-field-class"
                type="number"
                append-icon="mdi-calendar-month"
                min="0"
                :label="$t('lDaysExtra')"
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
                :label="$t('lDescriptionSpecialCondition')"
                rows="1"
              ></v-textarea>
            </v-col>
          </v-row>
          <v-row class="justificacion-botonera mr-1">
            <v-btn class="mr-5 ml-3" color="primary" @click="saveData()">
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
import LoadSpinner from "../../components/LoadSpinner.vue";
import validations from "@/mixins/validations";
import DialogAvisos from "@/components/Avisos/Dialog";
export default {
  components: { LoadSpinner, DialogAvisos },
  name: "gestionPermisos",
  data() {
    return {
      dialog: false,
      dialogLoadSpinner: false,
      message: null,
      width: "70%",
      specialCondition: true,
      hourCondition: false,
      allowChangeName: false,
      numDays: 0,
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,

      //Opciones de la data table
      itemsPerPageList: [5, 10, 15, 20],
      pageOptions: {
        page: 1,
        itemsPerPage: 5,
        totalPages: 0,
        totalItems: 0,
        page: 0,
      },
      //Cambiar nombres a los de la bbdd
      headers: [
        {
          text: this.$t("lName"),
          value: "permissionName",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lDaysNumber"),
          value: "daysNumber",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lPermissionByHours"),
          value: "hoursPermission",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lDescription"),
          value: "description",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lPermissionCondition"),
          value: "specialCondition",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lDaysExtra"),
          value: "extraDays",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        {
          text: this.$t("lDescriptionSpecialCondition"),
          value: "specialConditionDescription",
          class: "headerTableColor",
          cellClass: "text-truncate truncate-config",
        },
        { value: "actions", align: "right", class: "headerTableColor" },
      ],

      permissions: [
        {
          permissionName: "Permiso de prueba",
          daysNumber: 2,
          hoursPermission:0,
          description: "Esto es un permiso de prueba",
          specialCondition: "No",
          extraDays: 0,
          specialConditionDescription: "-",
        },
      ],

      permissionSearched: "",

      rules: {
        val: validations,
      },
    };
  },
  methods: {
    activeSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactiveSpinner() {
      this.dialogLoadSpinner = false;
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },

    addItem(item) {
      this.dialog = true;
    },
    editItem() {
      this.dialog = true;
      this.allowChangeName = true;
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
    getAllPermissions() {},
    saveData() {
      if (this.validar()) {
        //HABRA UN SERVICE

        this.closeDialog();
      }
    },
    validar() {
      return this.$refs.form.validate();
    },
    getArrayNumPages(value) {
      let range = (start, stop, step) =>
        Array.from(
          { length: (stop - start) / step + 1 },
          (_, i) => start + i * step
        );
      return range(1, value, 1);
    },
    setPermissionsByHour() {
      if (this.hourCondition === true) {
        this.hourCondition = false;
        this.numDays = 0;
      } else {
        this.hourCondition = true;
        this.numDays = 1;
      }
    },
    deletePermission() {
      this.permissions.splice(this.editedIndex, 1);
    },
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
