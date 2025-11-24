<template>
  <v-container>
    <v-row>
      <v-col>
        <h2>Turn: {{ turnState.turn }}</h2>
      </v-col>
      <v-col>
        <h2>
          Time: {{ Math.floor(turnState.timer / 60) }}:{{
            String(turnState.timer % 60).padStart(2, "0")
          }}
        </h2>
      </v-col>
      <v-col>
        <v-btn @click="addPlayer">Add Player</v-btn>
      </v-col>
      <v-col>
        <v-btn @click="passTurn">Pass Turn</v-btn>
      </v-col>
    </v-row>

    <v-row>
      <v-col
        v-for="(player, index) in matchState.players"
        :key="index"
        :class="{ 'current-player': index === turnState.currentPlayer }"
      >
        <PlayerCard :player="player" />
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import PlayerCard from "@/components/PlayerCard.vue";
import { matchState } from "@/services/matchService.js";
import { turnState } from "@/services/turnService.js";
import { watch } from "vue";

let playerId = 0;
const addPlayer = () => {
  matchState.players.push({
    id: playerId++,
    name: `Player ${matchState.players.length + 1}`,
    counters: [
      { type: "life", value: 20 },
      { type: "poison", value: 0 },
      { type: "energy", value: 0 },
    ],
  });
};

const passTurn = () => {
  turnState.currentPlayer++;
  if (turnState.currentPlayer >= matchState.players.length) {
    turnState.currentPlayer = 0;
    turnState.turn++;
  }
};

watch(
  () => matchState.players.length,
  () => {
    if (turnState.currentPlayer >= matchState.players.length) {
      turnState.currentPlayer = 0;
    }
  }
);
</script>

<style scoped>
.current-player {
  border: 2px solid yellow;
}
</style>
