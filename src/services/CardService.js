// src/services/CardService.js
import axios from 'axios'

const apiClient = axios.create({
  baseURL: 'https://api.scryfall.com',
  headers: {
    'Content-Type': 'application/json',
  },
})

export const cardService = {
  searchCards(query) {
    return apiClient.get(`/cards/search?q=${query}`)
  },
}
