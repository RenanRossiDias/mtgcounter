<template>
  <v-container>
    <v-row>
      <v-col cols="4">
        <DeckList @select-deck="selectedDeck = $event" />
      </v-col>
      <v-col cols="8">
        <DeckView v-if="selectedDeck" :deck="selectedDeck" />
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import { ref } from 'vue'
import DeckList from '@/components/DeckList.vue'
import DeckView from '@/components/DeckView.vue'

const selectedDeck = ref(null)
</script>
