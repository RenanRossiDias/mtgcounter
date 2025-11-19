<template>
  <v-container>
    <v-app-bar app>
      <v-toolbar-title>MTG Counter</v-toolbar-title>
      <v-spacer></v-spacer>
      <v-toolbar-items>
        <v-chip>
          <v-icon left>mdi-clock</v-icon>
          {{ formattedTime }}
        </v-chip>
      </v-toolbar-items>
      <v-menu offset-y>
        <template v-slot:activator="{ props }">
          <v-btn icon v-bind="props">
            <v-icon>mdi-dots-vertical</v-icon>
          </v-btn>
        </template>
        <v-list>
          <v-list-item @click="addPlayer">
            <v-list-item-title>Add Player</v-list-item-title>
          </v-list-item>
          <v-list-item @click="newGameDialog = true">
            <v-list-item-title>New Game</v-list-item-title>
          </v-list-item>
          <v-list-item @click="diceRollDialog = true">
            <v-list-item-title>Roll Dice</v-list-item-title>
          </v-list-item>
        </v-list>
      </v-menu>
    </v-app-bar>
    <v-row>
      <v-col v-for="(player, index) in players" :key="index">
        <PlayerCounter :player="player" />
      </v-col>
    </v-row>
    <NewGameDialog v-model="newGameDialog" @start="startNewGame" />
    <DiceRollDialog v-model="diceRollDialog" />
  </v-container>
</template>

<script>
import PlayerCounter from '../components/PlayerCounter.vue'
import NewGameDialog from '../components/NewGameDialog.vue'
import DiceRollDialog from '../components/DiceRollDialog.vue'
import { gameState, gameService } from '../services/GameService'

export default {
  name: 'CounterView',
  components: {
    PlayerCounter,
    NewGameDialog,
    DiceRollDialog,
  },
  data() {
    return {
      newGameDialog: false,
      diceRollDialog: false,
      elapsedTime: 0,
      timer: null,
    }
  },
  computed: {
    players() {
      return gameState.players
    },
    formattedTime() {
      const seconds = this.elapsedTime % 60
      const minutes = Math.floor(this.elapsedTime / 60)
      return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
    },
  },
  methods: {
    addPlayer() {
      gameService.addPlayer()
    },
    startNewGame(settings) {
      gameService.startNewGame(settings)
      this.elapsedTime = 0
      this.startTimer()
    },
    startTimer() {
      if (this.timer) {
        clearInterval(this.timer)
      }
      this.timer = setInterval(() => {
        this.elapsedTime++
      }, 1000)
    },
  },
  mounted() {
    this.startTimer()
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
}
</script>
