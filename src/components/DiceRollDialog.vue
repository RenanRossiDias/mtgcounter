<template>
  <v-dialog v-model="dialog" persistent max-width="290px">
    <v-card>
      <v-card-title class="headline">Roll a Dice</v-card-title>
      <v-card-text>
        <v-select :items="diceTypes" v-model="selectedDice" label="Dice Type"></v-select>
        <p v-if="rollResult">Result: {{ rollResult }}</p>
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn color="green darken-1" text @click="roll">Roll</v-btn>
        <v-btn color="green darken-1" text @click="close">Close</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script>
export default {
  name: 'DiceRollDialog',
  props: {
    value: {
      type: Boolean,
      required: true,
    },
  },
  data() {
    return {
      diceTypes: [
        { text: 'D4', value: 4 },
        { text: 'D6', value: 6 },
        { text: 'D8', value: 8 },
        { text: 'D10', value: 10 },
        { text: 'D12', value: 12 },
        { text: 'D20', value: 20 },
      ],
      selectedDice: 20,
      rollResult: null,
    }
  },
  computed: {
    dialog: {
      get() {
        return this.value
      },
      set(value) {
        this.$emit('input', value)
      },
    },
  },
  methods: {
    roll() {
      this.rollResult = Math.floor(Math.random() * this.selectedDice) + 1
    },
    close() {
      this.dialog = false
    },
  },
}
</script>
