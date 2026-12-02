<template>
  <el-config-provider :locale="elementLocale">
    <router-view />
  </el-config-provider>
</template>

<script setup>
import { computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import en from 'element-plus/es/locale/lang/en'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { useLocaleStore } from './stores/locale'

const route = useRoute()
const locale = useLocaleStore()
const elementLocale = computed(() => (locale.locale === 'zh' ? zhCn : en))

watch(
  () => [locale.locale, route.path, route.meta.titleKey],
  () => {
    const title = route.meta.titleKey ? locale.t(route.meta.titleKey) : 'Smart Dine'
    document.title = `${title} · Smart Dine`
    locale.applyDocumentLang()
  },
  { immediate: true }
)
</script>
