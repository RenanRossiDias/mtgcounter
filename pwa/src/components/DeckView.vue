<template>
  <v-card>
    <v-card-title class="d-flex justify-space-between">
      <span>{{ deck.name }}</span>
      <v-btn icon @click="deleteConfirmation = true">
        <v-icon>mdi-delete</v-icon>
      </v-btn>
    </v-card-title>

    <v-card-text>
      <v-tabs v-model="tab" grow>
        <v-tab value="cards">Cards ({{ deck.cards.length }})</v-tab>
        <v-tab value="add">Add Cards</v-tab>
        <v-tab value="analysis">Analysis</v-tab>
        <v-tab value="playtest">Playtest</v-tab>
      </v-tabs>

      <v-window v-model="tab">
        <v-window-item value="cards">
          <v-list dense>
            <v-list-item v-for="(card, index) in deck.cards" :key="index">
               <v-list-item-title>{{ card.name }}</v-list-item-title>
              <template v-slot:append>
                <v-btn size="small" icon="mdi-minus" @click="removeCard(index)" />
              </template>
            </v-list-item>
          </v-list>
        </v-window-item>

        <v-window-item value="add">
           <CardSearchView @card-selected="addCard" />
        </v-window-item>

        <v-window-item value="analysis">
            <Bar v-if="chartData" :data="chartData" :options="chartOptions" />
        </v-window-item>

        <v-window-item value="playtest">
          <v-btn @click="drawSampleHand">Draw Sample Hand</v-btn>
           <v-row>
            <v-col v-for="(card, index) in sampleHand" :key="index" cols="4" sm="3" md="2">
              <v-img :src="card.image_uris ? card.image_uris.normal : ''" />
            </v-col>
          </v-row>
        </v-window-item>
      </v-window>
    </v-card-text>

    <v-dialog v-model="deleteConfirmation" max-width="500px">
      <v-card>
        <v-card-title>Are you sure?</v-card-title>
        <v-card-actions>
          <v-btn @click="deleteConfirmation = false">Cancel</v-btn>
          <v-btn color="red" @click="confirmDelete">Delete</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </v-card>
</template>

<script setup>
import { ref, computed } from 'vue'
import { updateDeck, deleteDeck } from '@/services/deckService.js'
import CardSearchView from '@/views/CardSearchView.vue'
import { Bar } from 'vue-chartjs'
import { Chart as ChartJS, Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale } from 'chart.js'

ChartJS.register(Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale)


const props = defineProps({
  deck: {
    type: Object,
    required: true,
  },
})

const tab = ref('cards')
const deleteConfirmation = ref(false)
const sampleHand = ref([])

const addCard = (card) => {
  const newCards = [...props.deck.cards, card];
  updateDeck({ ...props.deck, cards: newCards });
}

const removeCard = (index) => {
  const newCards = [...props.deck.cards];
  newCards.splice(index, 1);
  updateDeck({ ...props.deck, cards: newCards });
}

const confirmDelete = () => {
  deleteDeck(props.deck.id);
}

// Analysis
const manaCurve = computed(() => {
  const curve = {};
  props.deck.cards.forEach(card => {
    const cmc = Math.floor(card.cmc || 0);
    curve[cmc] = (curve[cmc] || 0) + 1;
  });
  return curve;
});

const chartData = computed(() => {
    const labels = Object.keys(manaCurve.value).sort((a,b) => a-b);
    return {
        labels,
        datasets: [{
            label: 'Mana Curve',
            backgroundColor: '#f87979',
            data: labels.map(label => manaCurve.value[label])
        }]
    }
});

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false
}


// Playtest
const drawSampleHand = () => {
  const shuffled = [...props.deck.cards].sort(() => 0.5 - Math.random());
  sampleHand.value = shuffled.slice(0, 7);
}

</script>
