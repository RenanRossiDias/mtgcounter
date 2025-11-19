// src/router.js
import { createRouter, createWebHistory } from 'vue-router'
import CounterView from './views/CounterView.vue'
import CardSearchView from './views/CardSearchView.vue'

const routes = [
  {
    path: '/',
    name: 'Counter',
    component: CounterView,
  },
  {
    path: '/card-search',
    name: 'CardSearch',
    component: CardSearchView,
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
