import { reactive } from 'vue'

export const turnState = reactive({
  turn: 1,
  currentPlayer: 0,
  timer: 0,
})

setInterval(() => {
  turnState.timer++
}, 1000)
