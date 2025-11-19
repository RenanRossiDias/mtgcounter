<template>
  <v-container>
    <v-row>
      <v-col>
        <v-text-field
          v-model="searchQuery"
          label="Search for cards"
          @keyup.enter="search"
        ></v-text-field>
      </v-col>
    </v-row>
    <v-row>
      <v-col v-for="card in cards" :key="card.id" cols="12" sm="6" md="4">
        <v-card>
          <v-img :src="card.image_uris.normal"></v-img>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script>
import { cardService } from '../services/CardService'

export default {
  name: 'CardSearchView',
  data() {
    return {
      searchQuery: '',
      cards: [],
    }
  },
  methods: {
    async search() {
      if (this.searchQuery) {
        const response = await cardService.searchCards(this.searchQuery)
        this.cards = response.data.data
      }
    },
  },
}
</script>
