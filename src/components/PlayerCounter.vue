<template>
  <v-card>
    <v-card-title>
      <v-text-field label="Player Name" v-model="player.name"></v-text-field>
    </v-card-title>
    <v-card-text>
      <v-row align="center">
        <v-col>
          <v-btn @click="decrementLife">-</v-btn>
        </v-col>
        <v-col>
          <v-text-field v-model="player.life" readonly></v-text-field>
        </v-col>
        <v-col>
          <v-btn @click="incrementLife">+</v-btn>
        </v-col>
      </v-row>
    </v-card-text>
  </v-card>
</template>

<script>
import { gameService } from '../services/GameService'

export default {
  name: 'PlayerCounter',
  props: {
    player: {
      type: Object,
      required: true,
    },
  },
  methods: {
    incrementLife() {
      gameService.incrementLife(this.player)
    },
    decrementLife() {
      gameService.decrementLife(this.player)
    },
  },
}
</script>
