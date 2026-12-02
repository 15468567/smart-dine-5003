import { defineStore } from 'pinia'
import { cartApi } from '../api'
import { useAuthStore } from './auth'

const readGuestCart = () => {
  try { return JSON.parse(localStorage.getItem('smartdine_guest_cart') || '[]') } catch { return [] }
}

export const useCartStore = defineStore('cart', {
  state: () => ({ items: readGuestCart(), loading: false }),
  getters: {
    count: (state) => state.items.reduce((sum, item) => sum + Number(item.quantity || 0), 0),
    total: (state) => state.items.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 0), 0)
  },
  actions: {
    persistGuest() {
      localStorage.setItem('smartdine_guest_cart', JSON.stringify(this.items))
    },
    async refresh() {
      const auth = useAuthStore()
      if (!auth.isLoggedIn || auth.role !== 'member') return
      this.loading = true
      try { this.items = await cartApi.list() || [] } finally { this.loading = false }
    },
    async add(dish, quantity = 1) {
      const auth = useAuthStore()
      if (auth.isLoggedIn && auth.role === 'member') {
        await cartApi.add({ dishId: dish.id, quantity, specInfo: '' })
        await this.refresh()
        return
      }
      const existing = this.items.find((item) => Number(item.dishId) === Number(dish.id))
      if (existing) existing.quantity += quantity
      else this.items.push({
        id: `guest-${dish.id}`, dishId: dish.id, dishName: dish.name,
        price: Number(dish.price), imageUrl: dish.imageUrl || '', quantity,
        specInfo: '', onSale: true, stock: dish.stock ?? 99, emoji: dish.emoji || '🍽️'
      })
      this.persistGuest()
    },
    async setQuantity(item, quantity) {
      const auth = useAuthStore()
      if (quantity < 1) return this.remove(item)
      if (auth.isLoggedIn && auth.role === 'member') {
        await cartApi.update(item.id, { quantity })
        await this.refresh()
      } else {
        const found = this.items.find((x) => String(x.id) === String(item.id))
        if (found) found.quantity = quantity
        this.persistGuest()
      }
    },
    async remove(item) {
      const auth = useAuthStore()
      if (auth.isLoggedIn && auth.role === 'member') {
        await cartApi.remove(item.id)
        await this.refresh()
      } else {
        this.items = this.items.filter((x) => String(x.id) !== String(item.id))
        this.persistGuest()
      }
    },
    async clear() {
      const auth = useAuthStore()
      if (auth.isLoggedIn && auth.role === 'member') await cartApi.clear()
      this.items = []
      this.persistGuest()
    },
    async syncGuestToServer() {
      const auth = useAuthStore()
      if (!auth.isLoggedIn || auth.role !== 'member' || !this.items.length) return
      const guestItems = [...this.items]
      for (const item of guestItems) {
        await cartApi.add({ dishId: item.dishId, quantity: item.quantity, specInfo: item.specInfo || '' })
      }
      this.items = await cartApi.list() || []
      this.persistGuest()
    }
  }
})
