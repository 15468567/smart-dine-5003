<template>
  <footer class="site-footer">
    <div class="container footer-inner">
      <div class="brand footer-brand">
        <span class="brand-mark">{{ locale.t('brand.mark') }}</span>
        <span>smart<span class="brand-accent">dine</span><small>{{ locale.t('brand.tagline') }}</small></span>
      </div>
      <p class="footer-line">{{ locale.t('footer.line') }}</p>
      <span class="footer-copy">{{ locale.t('footer.copy') }}</span>
    </div>
  </footer>
</template>

<script setup>
import { useLocaleStore } from '../stores/locale'
const locale = useLocaleStore()
</script>
