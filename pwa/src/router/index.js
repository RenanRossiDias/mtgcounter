import { createRouter, createWebHistory } from 'vue-router'
import MatchView from '@/views/MatchView.vue'
import CardSearchView from '@/views/CardSearchView.vue'
import DeckBuilderView from '@/views/DeckBuilderView.vue'

const routes = [
  {
    path: '/',
    name: 'Match',
    component: MatchView,
  },
  {
    path: '/search',
    name: 'Search',
    component: CardSearchView,
  },
  {
    path: '/decks',
    name: 'Decks',
    component: DeckBuilderView,
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
