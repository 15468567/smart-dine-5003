<template>
  <header class="site-header" ref="headerRef">
    <div class="header-inner container">
      <RouterLink to="/" class="brand">
        <span class="brand-mark">{{ locale.t('brand.mark') }}</span>
        <span>smart<span class="brand-accent">dine</span><small>{{ locale.t('brand.tagline') }}</small></span>
      </RouterLink>
      <nav class="main-nav">
        <RouterLink to="/">{{ locale.t('nav.home') }}</RouterLink>
        <RouterLink to="/menu">{{ locale.t('nav.menu') }}</RouterLink>
        <RouterLink to="/orders" v-if="auth.role === 'member'">{{ locale.t('nav.orders') }}</RouterLink>
      </nav>
      <div class="header-actions">
        <LanguageSwitch />
        <RouterLink to="/cart" class="cart-link">
          <span class="cart-icon" aria-hidden="true">🛒</span>
          <span class="cart-text">{{ locale.t('nav.cart') }}</span>
          <b v-if="cart.count" class="cart-count">{{ cart.count }}</b>
        </RouterLink>
        <template v-if="auth.isLoggedIn">
          <RouterLink v-if="auth.isAdmin" to="/admin" class="text-link">{{ locale.t('nav.admin') }}</RouterLink>
          <RouterLink v-else to="/profile" class="user-link">{{ auth.user?.nickname || locale.t('profile.guest') }}</RouterLink>
          <button class="ghost-button nav-signout" @click="logout">{{ locale.t('nav.logout') }}</button>
        </template>
        <template v-else>
          <RouterLink to="/login" class="text-link nav-signin">{{ locale.t('nav.login') }}</RouterLink>
          <RouterLink to="/register" class="button button-dark button-small nav-join">{{ locale.t('nav.register') }}</RouterLink>
        </template>
      </div>
      <button
        class="mobile-menu"
        type="button"
        :aria-expanded="menuOpen"
        :aria-label="locale.t('nav.menu')"
        @click.stop="toggleMenu"
      >☰</button>
    </div>
    <Transition name="mobile-nav">
      <nav v-if="menuOpen" class="mobile-nav" @click.stop>
        <RouterLink to="/" @click="closeMenu">{{ locale.t('nav.home') }}</RouterLink>
        <RouterLink to="/menu" @click="closeMenu">{{ locale.t('nav.menu') }}</RouterLink>
        <RouterLink to="/cart" @click="closeMenu">{{ locale.t('nav.cart') }}</RouterLink>
        <RouterLink to="/orders" @click="closeMenu" v-if="auth.role==='member'">{{ locale.t('nav.orders') }}</RouterLink>
        <RouterLink to="/profile" @click="closeMenu" v-if="auth.role==='member'">{{ locale.t('nav.profile') }}</RouterLink>
        <RouterLink to="/admin" @click="closeMenu" v-if="auth.isAdmin">{{ locale.t('nav.admin') }}</RouterLink>
        <template v-if="auth.isLoggedIn">
          <button class="ghost-button nav-signout" @click="logout">{{ locale.t('nav.logout') }}</button>
        </template>
        <template v-else>
          <RouterLink to="/login" @click="closeMenu">{{ locale.t('nav.login') }}</RouterLink>
          <RouterLink to="/register" @click="closeMenu">{{ locale.t('nav.register') }}</RouterLink>
        </template>
      </nav>
    </Transition>
  </header>
  <Teleport to="body">
    <Transition name="mobile-nav-scrim">
      <div
        v-if="menuOpen"
        class="mobile-nav-scrim"
        @click="closeMenu"
      />
    </Transition>
  </Teleport>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'
import { useLocaleStore } from '../stores/locale'
import LanguageSwitch from './LanguageSwitch.vue'

const auth = useAuthStore()
const cart = useCartStore()
const locale = useLocaleStore()
const router = useRouter()
const route = useRoute()
const menuOpen = ref(false)
const headerRef = ref(null)

function closeMenu() {
  menuOpen.value = false
}

function toggleMenu() {
  menuOpen.value = !menuOpen.value
}

function onDocumentClick(event) {
  if (!menuOpen.value) return
  const header = headerRef.value
  if (header && header.contains(event.target)) return
  menuOpen.value = false
}

onMounted(() => {
  document.addEventListener('click', onDocumentClick, true)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', onDocumentClick, true)
})

watch(() => route.fullPath, closeMenu)

function logout() {
  auth.logout()
  cart.items = []
  closeMenu()
  router.push('/')
}
</script>
