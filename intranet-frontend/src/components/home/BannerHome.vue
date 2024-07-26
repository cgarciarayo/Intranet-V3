<template>
  <!-- Componente v-carousel para mostrar los banners en un carrusel -->
  <v-carousel
    height="160px"
    hide-delimiters
    show-arrows-on-hover
    class="mb-6 mr-4 ma-auto carousel"
    :show-arrows="banners.length > 1" 
  ><!-- "":show-arrows" Muestra las flechas solo si hay más de un banner -->

    <!-- Itera sobre los banners y crea un v-carousel-item para cada uno -->
    <v-carousel-item v-for="(banner, index) in banners" :key="index">
      <!-- Tarjeta que contiene el contenido del banner -->
      <v-card
        elevation="1"
        tile
        flat
        color="white"
        class="rounded-xl ma-auto mr-4 d-flex align-center"
        height="155px"
      >
        <img
          :src="getImageByCategoryId(banner.categoria.id)"
          alt="left icon"
          class="banner-icon left-icon"
        />
        <div class="text-container flex-grow-1">
          <!-- Título del banner, que muestra la categoría -->
          <v-card-title class="title_corporate justify-center pt-10">
            {{ banner.categoria.nombre }}
          </v-card-title>
          <!-- Subtítulo del banner, que muestra la descripción -->
          <v-card-subtitle class="subtitle_corporate" align="center">
            {{ banner.descripcion }}
          </v-card-subtitle>
        </div>
        <img
        :src="getImageByCategoryId(banner.categoria.id)"
          alt="right icon"
          class="banner-icon right-icon"
        />
      </v-card>
    </v-carousel-item>
  </v-carousel>
</template>

<script>
import { comunicacionService } from "../../services/comunicacion/comunicacion.service";

export default {
  name: "bannerHome",
  data() {
    return {
      banners: [], // Array para almacenar los banners obtenidos del servidor
    };
  },
  created() {
    this.fetchTodayBanner(); 
    //this.fetchNotificationsActive();
  },
  methods: {
    /**Obtiene la frase del día */
    async fetchTodayBanner() {
      try {
        const response = await comunicacionService.getTodayNotification(); 
        this.banners.push(response.data);
      } catch (error) {
        console.error("Error fetching banner:", error); 
      }
    },
    /**Obtiene los registros que están activos */
    async fetchNotificationsActive() {
      try {
        const response = await comunicacionService.getNotificationsActive(); 
        this.banners=response.data; 
      } catch (error) {
        console.error("Error fetching banners:", error); 
      }
    },
    nextBanner() {
      this.$refs.carousel.next(); // Mueve el carrusel al siguiente banner
    },
    prevBanner() {
      this.$refs.carousel.prev(); // Mueve el carrusel al banner anterior
    },
  },
  computed: {
    /**Cambia la imagen según la categoría del registro */
    getImageByCategoryId() {
      return (id) => require(`@/assets/banner_icons/${id}.png`);
    }
  }
};
</script>

<style scoped>
/* Estilos para los íconos del banner */
.banner-icon {
  width: 60px; 
  height: 60px; 
}

.left-icon {
  margin-right: 5px;
  margin-left: 50px;
}

.right-icon {
  margin-left: 5px;
  margin-right: 50px;
}

/* Contenedor para el texto */
.text-container {
  text-align: center;
}

/* Estilos para el título del banner */
.title_corporate {
  background-color: transparent !important; 
  margin-bottom: 10px !important; 
  color: #026fc1 !important; 
  font-size: 35px !important; 
  font-weight: bold !important; 
}

/* Estilos para el subtítulo del banner */
.subtitle_corporate {
  background-color: white !important; 
  color: black !important; 
  font-size: 20px !important; 
  font-weight: bold !important; 
  z-index: 3 !important;
}

/* Estilos para pantallas más pequeñas */
@media (max-width: 990px) {
  .title_corporate {
    font-size: 25px !important; 
    margin-bottom: -8px !important; 
    margin-top: -5px !important; 
  }

  .subtitle_corporate {
    font-size: 13px !important; 
    margin-bottom: -7px !important; 
    padding-bottom: -5px !important; 
  }
  .banner-icon {
    display: none; /* Oculta los íconos en pantallas más estrechas */
  }
  .carousel{
    height: 200px;
  }
}
</style>