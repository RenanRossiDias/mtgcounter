<template>
  <div>
    <v-btn @click="newDeckDialog = true">New Deck</v-btn>
    <v-dialog v-model="newDeckDialog" max-width="500px">
      <v-card>
        <v-card-title>New Deck</v-card-title>
        <v-card-text>
          <v-text-field v-model="newDeckName" label="Deck Name" />
        </v-card-text>
        <v-card-actions>
          <v-btn @click="createDeck">Create</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <v-list>
      <v-list-item
        v-for="deck in deckState.decks"
        :key="deck.id"
        @click="$emit('select-deck', deck)"
      >
        <v-list-item-title>{{ deck.name }}</v-list-item-title>
      </v-list-item>
    </v-list>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { deckState, loadDecks, addDeck } from '@/services/deckService.js'

const newDeckDialog = ref(false)
const newDeckName = ref('')

const emit = defineEmits(['select-deck'])

onMounted(loadDecks)

const createDeck = () => {
  addDeck({
    name: newDeckName.value,
    cards: [],
  })
  newDeckName.value = ''
  newDeckDialog.value = false
}
</script>
