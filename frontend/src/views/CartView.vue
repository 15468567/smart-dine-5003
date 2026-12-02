<template>
  <div>
    <AppHeader />
    <main class="container page-main">
      <div v-if="!cart.items.length" class="empty-state cart-empty">
        <span>🛒</span>
        <h3>{{ locale.t('cart.emptyTitle') }}</h3>
        <p>{{ locale.t('cart.emptyText') }}</p>
        <RouterLink to="/menu" class="button button-dark">{{ locale.t('cart.browse') }}</RouterLink>
      </div>
      <div v-else class="cart-layout">
        <section class="cart-list">
          <div class="cart-list-head">
            <span>{{ locale.t('cart.product') }}</span>
            <span>{{ locale.t('cart.price') }}</span>
            <span>{{ locale.t('cart.quantity') }}</span>
            <span>{{ locale.t('cart.subtotal') }}</span>
          </div>
          <div v-for="item in cart.items" :key="item.id" class="cart-row">
            <div class="cart-product">
              <div class="cart-thumb">
                <img :src="photoFor(item)" :alt="nameFor(item)" @error="failed[item.id] = true">
              </div>
              <div class="cart-product-copy">
                <strong>{{ nameFor(item) }}</strong>
                <small>{{ specFor(item) || locale.t('cart.fresh') }}</small>
              </div>
            </div>
            <div class="cart-price-qty">
              <strong class="cart-unit-price">¥{{ Number(item.price).toFixed(2) }}</strong>
              <div class="quantity-control">
                <button @click="change(item, -1)">−</button>
                <span>{{ item.quantity }}</span>
                <button @click="change(item, 1)">+</button>
              </div>
            </div>
            <div class="cart-line-end">
              <span class="cart-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
              <button class="remove-button" @click="remove(item)">{{ locale.t('cart.remove') }}</button>
            </div>
          </div>
          <button class="clear-cart" @click="clear">{{ locale.t('cart.clear') }}</button>
        </section>
        <aside class="order-summary">
          <div class="order-summary-heading">
            <span class="eyebrow">{{ locale.t('cart.checkout') }}</span>
            <h3>{{ locale.t('cart.summary') }}</h3>
          </div>
          <div class="order-summary-body">
            <div class="summary-line"><span>{{ locale.t('cart.items') }}</span><strong>{{ locale.t('cart.itemsCount', { count: cart.count }) }}</strong></div>
            <div class="summary-line"><span>{{ locale.t('cart.subtotalLabel') }}</span><strong>¥{{ cart.total.toFixed(2) }}</strong></div>
            <div class="summary-line"><span>{{ locale.t('cart.delivery') }}</span><strong class="free-text">{{ locale.t('cart.deliveryValue') }}</strong></div>
            <div class="summary-total"><span>{{ locale.t('cart.total') }}</span><strong>¥{{ cart.total.toFixed(2) }}</strong></div>
            <p class="summary-hint">{{ locale.t('cart.hint') }}</p>
            <button class="button button-dark full-button" @click="checkout">{{ locale.t('cart.checkout') }}</button>
            <RouterLink to="/menu" class="continue-link">{{ locale.t('cart.continue') }}</RouterLink>
          </div>
        </aside>
      </div>
    </main>
    <SiteFooter />
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import SiteFooter from '../components/SiteFooter.vue'
import { useCartStore } from '../stores/cart'
import { useAuthStore } from '../stores/auth'
import { useLocaleStore } from '../stores/locale'
import { orderApi } from '../api'
import { formatSpec, localizedDishName } from '../i18n/catalog'
import { dishPhoto, PLACEHOLDER_PHOTO } from '../data/dishPhotos'

const cart = useCartStore()
const auth = useAuthStore()
const locale = useLocaleStore()
const router = useRouter()
const failed = reactive({})

onMounted(() => cart.refresh())

function nameFor(item) {
  return localizedDishName({ id: item.dishId, name: item.dishName }, locale.locale)
}
function photoFor(item) {
  if (failed[item.id]) return PLACEHOLDER_PHOTO
  return dishPhoto({ id: item.dishId })
}
function specFor(item) {
  return formatSpec(item.specInfo, locale.locale)
}

async function change(item, delta) {
  try { await cart.setQuantity(item, Number(item.quantity) + delta) } catch {}
}
async function remove(item) {
  try {
    await cart.remove(item)
    ElMessage.success(locale.t('cart.removed'))
  } catch {}
}
async function clear() {
  try {
    await ElMessageBox.confirm(locale.t('cart.clearConfirm'), locale.t('cart.clearTitle'))
    await cart.clear()
  } catch {}
}
async function checkout() {
  if (!auth.isLoggedIn || auth.role !== 'member') {
    ElMessage.info(locale.t('cart.loginFirst'))
    router.push('/login')
    return
  }
  try {
    await orderApi.create({ remark: '' })
    await cart.refresh()
    ElMessage.success(locale.t('cart.created'))
    router.push('/orders')
  } catch {}
}
</script>
