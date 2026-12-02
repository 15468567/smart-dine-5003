<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <RouterLink to="/" class="admin-brand">
        <span class="brand-mark">{{ locale.t('brand.mark') }}</span>
        <span>smartdine<small>{{ locale.t('admin.management') }}</small></span>
      </RouterLink>
      <div class="sidebar-label">{{ locale.t('admin.workbench') }}</div>
      <RouterLink to="/admin" class="side-link">▦ <span>{{ locale.t('admin.overview') }}</span></RouterLink>
      <RouterLink to="/admin/dishes" class="side-link">◈ <span>{{ locale.t('admin.dishes') }}</span></RouterLink>
      <RouterLink to="/admin/categories" class="side-link">▣ <span>{{ locale.t('admin.categories') }}</span></RouterLink>
      <RouterLink to="/admin/orders" class="side-link">▤ <span>{{ locale.t('admin.orders') }}</span></RouterLink>
      <div class="sidebar-bottom">
        <RouterLink to="/" class="side-link">← <span>{{ locale.t('admin.backToSite') }}</span></RouterLink>
      </div>
    </aside>
    <main class="admin-main">
      <header class="admin-topbar">
        <div>
          <span class="eyebrow">{{ locale.t('admin.badge') }}</span>
          <h1>{{ title }}</h1>
        </div>
        <div class="admin-top-meta">
          <LanguageSwitch />
          <div class="admin-top-user">{{ locale.t('admin.signedIn', { name: auth.user?.username || 'Admin' }) }}</div>
        </div>
      </header>
      <div class="admin-content"><slot /></div>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useLocaleStore } from '../stores/locale'
import LanguageSwitch from './LanguageSwitch.vue'

const route = useRoute()
const auth = useAuthStore()
const locale = useLocaleStore()
const title = computed(() => (route.meta.titleKey ? locale.t(route.meta.titleKey) : locale.t('admin.overview')))
</script>
