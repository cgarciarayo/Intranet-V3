<template>
  <div>
    <div class="mt-5 ml-5">
      <h2>{{ this.selectedUser.pageTitle }}</h2>
    </div>
    <v-card
      v-if="this.pageTitle === $t('tIAsPasadas')"
      class="ma-5"
      title
      elevation="4"
    >
      <v-card-title class="pb-0">
        {{ selectedUser.idCiaEmpleado }} - {{ selectedUser.nombre }}
      </v-card-title>
      <ImputacionesActividad
        :selectedIA="this.selectedIA"
      ></ImputacionesActividad>
    </v-card>
  </div>
</template>
<script>
import ImputacionesActividad from "@/components/ImputacionesActividad";
export default {
  components: {
    ImputacionesActividad,
  },
  data() {
    return {
      name: "IAsPasadasEditar",
      iaDialog: false,
    };
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    selectedUser() {
      return this.$route.params;
    },
  },
  props: ["selectedIA"],
};
</script>
