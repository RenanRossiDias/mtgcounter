import { reactive } from 'vue'
import { db } from '@/db/db.js'

export const deckState = reactive({
  decks: [],
})

export const loadDecks = async () => {
  deckState.decks = await db.decks.toArray()
}

export const addDeck = async (deck) => {
  const id = await db.decks.add(deck)
  deckState.decks.push({ id, ...deck })
}

export const updateDeck = async (deck) => {
  await db.decks.update(deck.id, deck)
  const index = deckState.decks.findIndex((d) => d.id === deck.id)
  deckState.decks[index] = deck
}

export const deleteDeck = async (id) => {
  await db.decks.delete(id)
  deckState.decks = deckState.decks.filter((d) => d.id !== id)
}
