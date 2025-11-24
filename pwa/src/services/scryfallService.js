import axios from 'axios'

const scryfall = axios.create({
  baseURL: 'https://api.scryfall.com',
})

export const searchCards = (query) => {
  return scryfall.get('/cards/search', {
    params: {
      q: query,
    },
  })
}
