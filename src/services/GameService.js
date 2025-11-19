// src/services/GameService.js
import { reactive } from 'vue'

export const gameState = reactive({
  players: [
    { name: 'Player 1', life: 20 },
    { name: 'Player 2', life: 20 },
  ],
})

export const gameService = {
  addPlayer() {
    gameState.players.push({ name: `Player ${gameState.players.length + 1}`, life: 20 })
  },
  
  startNewGame(settings) {
    gameState.players = gameState.players.map((player, index) => ({
      ...player,
      life: settings.initialLife,
    }))
  },

  incrementLife(player) {
    player.life++
  },

  decrementLife(player) {
    player.life--
  },
}
