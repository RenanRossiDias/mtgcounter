<template>
  <v-app>
    <v-app-bar app>
      <v-toolbar-title>MTG Counter</v-toolbar-title>
      <v-spacer></v-spacer>
      <v-btn to="/">Match</v-btn>
      <v-btn to="/search">Search</v-btn>
      <v-btn to="/decks">Decks</v-btn>
    </v-app-bar>
    <v-main>
      <router-view />
    </v-main>
  </v-app>
</template>

<script setup>
</script>
