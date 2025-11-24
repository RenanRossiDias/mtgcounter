<template>
  <v-card>
    <v-card-title>{{ player.name }}</v-card-title>
    <v-card-text>
      <v-carousel v-model="currentCounter" show-arrows="hover" hide-delimiters>
        <v-carousel-item
          v-for="(counter, index) in player.counters"
          :key="index"
        >
          <v-sheet
            :color="counterColors[counter.type]"
            height="100%"
            class="d-flex flex-column justify-center align-center"
          >
            <div class="text-h2">{{ counter.value }}</div>
            <div class="text-subtitle-1">{{ counter.type }}</div>
          </v-sheet>
        </v-carousel-item>
      </v-carousel>
      <div class="d-flex justify-space-around">
        <v-btn @click="decrementCounter">-</v-btn>
        <v-btn @click="incrementCounter">+</v-btn>
      </div>
    </v-card-text>
  </v-card>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  player: {
    type: Object,
    required: true,
  },
})

const currentCounter = ref(0)

const counterColors = {
  life: 'red',
  poison: 'green',
  energy: 'blue',
}

const activeCounter = computed(() => {
  return props.player.counters[currentCounter.value]
})

const incrementCounter = () => {
  activeCounter.value.value++
}

const decrementCounter = () => {
  activeCounter.value.value--
}
</script>
