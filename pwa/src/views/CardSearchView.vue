<template>
  <v-container>
    <v-card class="mb-4">
      <v-card-text>
        <v-row>
          <v-col cols="12">
            <v-text-field
              v-model="filters.name"
              label="Card Name"
              dense
              hide-details
            />
          </v-col>
          <v-col cols="6">
            <v-text-field
              v-model="filters.type"
              label="Type"
              dense
              hide-details
            />
          </v-col>
          <v-col cols="6">
            <v-text-field
              v-model="filters.subtype"
              label="Subtype"
              dense
              hide-details
            />
          </v-col>
          <v-col cols="12">
            <v-textarea
              v-model="filters.text"
              label="Card Text"
              dense
              hide-details
              rows="2"
            />
          </v-col>
        </v-row>
        <v-row>
          <v-col v-for="stat in ['cmc', 'power', 'toughness']" :key="stat" cols="4">
            <v-row align="center">
              <v-col cols="6">
                <v-text-field
                  v-model="filters[stat].value"
                  :label="stat.toUpperCase()"
                  type="number"
                  dense
                  hide-details
                />
              </v-col>
              <v-col cols="6">
                <v-select
                  v-model="filters[stat].operator"
                  :items="['=', '>', '<', '>=', '<=']"
                  dense
                  hide-details
                />
              </v-col>
            </v-row>
          </v-col>
        </v-row>
        <v-row>
          <v-col>
            <div>Rarity</div>
            <v-checkbox
              v-for="rarity in ['Common', 'Uncommon', 'Rare', 'Mythic', 'Special']"
              :key="rarity"
              v-model="filters.rarity[rarity.toLowerCase()]"
              :label="rarity"
              dense
              hide-details
              class="d-inline-block"
            />
          </v-col>
        </v-row>
        <v-row align="center">
          <v-col cols="auto">
            <v-btn-toggle v-model="filters.colors.selected" multiple>
              <v-btn v-for="color in ['W', 'U', 'B', 'R', 'G']" :key="color" :value="color">
                {{ color }}
              </v-btn>
            </v-btn-toggle>
          </v-col>
          <v-col>
            <v-select
              v-model="filters.colors.match"
              :items="['Exact', 'Including', 'At most']"
              label="Color Match"
              dense
              hide-details
            />
          </v-col>
        </v-row>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn @click="resetFilters">Clear</v-btn>
        <v-btn color="primary" @click="performSearch">Search</v-btn>
      </v-card-actions>
    </v-card>

    <v-row>
      <v-col v-for="card in searchResults" :key="card.id" cols="4" sm="3" md="2">
         <v-card>
          <v-img :src="card.image_uris ? card.image_uris.normal : ''" />
          <v-btn @click="$emit('card-selected', card)">Add</v-btn>
        </v-card>
      </v-col>
    </v-row>
     <v-alert v-if="error" type="error" dense>{{ error }}</v-alert>
  </v-container>
</template>

<script setup>
import { ref } from 'vue'
import { searchCards } from '@/services/scryfallService.js'

const initialFilters = () => ({
  name: '',
  type: '',
  subtype: '',
  text: '',
  cmc: { operator: '=', value: '' },
  power: { operator: '=', value: '' },
  toughness: { operator: '=', value: '' },
  rarity: {
    common: true,
    uncommon: true,
    rare: true,
    mythic: true,
    special: true,
  },
  colors: {
    selected: [],
    match: 'Including',
  },
});

const filters = ref(initialFilters());
const searchResults = ref([]);
const error = ref(null);

defineEmits(['card-selected']);

const buildQuery = () => {
  let query = [];
  if (filters.value.name) query.push(`"${filters.value.name}"`);
  if (filters.value.type) query.push(`t:${filters.value.type}`);
  if (filters.value.subtype) query.push(`t:${filters.value.subtype}`);
  if (filters.value.text) query.push(`o:"${filters.value.text}"`);

  ['cmc', 'power', 'toughness'].forEach(stat => {
    if (filters.value[stat].value !== '') {
      query.push(`${stat}${filters.value[stat].operator}${filters.value[stat].value}`);
    }
  });

  const selectedRarities = Object.entries(filters.value.rarity)
    .filter(([, isSelected]) => isSelected)
    .map(([rarity]) => `r:${rarity}`);
  if (selectedRarities.length > 0 && selectedRarities.length < 5) {
    query.push(`(${selectedRarities.join(' or ')})`);
  }

  if (filters.value.colors.selected.length > 0) {
    const colorString = filters.value.colors.selected.join('').toLowerCase();
    const matchOperator = {
      'Exact': '=',
      'Including': '>=',
      'At most': '<=',
    }[filters.value.colors.match];
    query.push(`c${matchOperator}${colorString}`);
  }

  return query.join(' ');
};

const performSearch = async () => {
  error.value = null;
  const query = buildQuery();
  if (!query) return;

  try {
    const response = await searchCards(query);
    searchResults.value = response.data.data;
  } catch (err) {
    searchResults.value = [];
    error.value = "No cards found, or your search was too broad. Try being more specific.";
    console.error(err);
  }
};

const resetFilters = () => {
  filters.value = initialFilters();
  searchResults.value = [];
  error.value = null;
};
</script>
