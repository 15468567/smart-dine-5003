<template>
  <div class="lang-switch" role="group" :aria-label="locale.t('nav.language')">
    <button type="button" :class="{ active: locale.locale === 'en' }" @click="locale.setLocale('en')">
      {{ locale.t('nav.en') }}
    </button>
    <span aria-hidden="true">|</span>
    <button type="button" :class="{ active: locale.locale === 'zh' }" @click="locale.setLocale('zh')">
      {{ locale.t('nav.zh') }}
    </button>
  </div>
</template>

<script setup>
import { useLocaleStore } from '../stores/locale'

const locale = useLocaleStore()
</script>
