<template>
  <div class="auth-page">
    <div class="auth-aside">
      <RouterLink to="/" class="brand">
        <span class="brand-mark">{{ locale.t('brand.mark') }}</span>
        <span>smart<span class="brand-accent">dine</span><small>{{ locale.t('brand.tagline') }}</small></span>
      </RouterLink>
      <div class="auth-aside-copy">
        <span class="eyebrow">{{ locale.t('auth.welcomeBack') }}</span>
        <h1>{{ locale.t('auth.asideLoginTitle') }}</h1>
        <p>{{ locale.t('auth.asideLoginText') }}</p>
        <div class="auth-art">🍜</div>
      </div>
      <span class="auth-copyright">{{ locale.t('footer.copy') }}</span>
    </div>
    <div class="auth-content">
      <div class="auth-card">
        <div class="auth-card-top">
          <RouterLink to="/" class="back-home">← {{ locale.t('nav.backHome') }}</RouterLink>
          <LanguageSwitch />
        </div>
        <span class="eyebrow">{{ isAdmin ? locale.t('auth.adminPortal') : locale.t('auth.memberLogin') }}</span>
        <h2>{{ isAdmin ? locale.t('auth.adminTitle') : locale.t('auth.memberTitle') }}</h2>
        <p class="muted">{{ isAdmin ? locale.t('auth.adminHint') : locale.t('auth.memberHint') }}</p>
        <el-form :model="form" label-position="top" @submit.prevent="submit">
          <el-form-item :label="isAdmin ? locale.t('auth.adminUser') : locale.t('auth.phone')">
            <el-input v-model="form.account" :placeholder="isAdmin ? locale.t('auth.adminUserPh') : locale.t('auth.phonePh')" size="large" />
          </el-form-item>
          <el-form-item :label="locale.t('auth.password')">
            <el-input v-model="form.password" type="password" show-password :placeholder="locale.t('auth.passwordPh')" size="large" @keyup.enter="submit" />
          </el-form-item>
          <el-button type="primary" size="large" class="auth-submit" :loading="loading" @click="submit">{{ locale.t('auth.signIn') }}</el-button>
        </el-form>
        <p v-if="!isAdmin" class="auth-switch">{{ locale.t('auth.noAccount') }} <RouterLink to="/register">{{ locale.t('auth.createNow') }}</RouterLink></p>
        <p v-else class="auth-switch"><RouterLink to="/login">{{ locale.t('auth.backToMember') }}</RouterLink></p>
        <p v-if="!isAdmin" class="admin-entry"><RouterLink to="/login?admin=1">{{ locale.t('auth.adminEntry') }}</RouterLink></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'
import { useLocaleStore } from '../stores/locale'
import LanguageSwitch from '../components/LanguageSwitch.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const cart = useCartStore()
const locale = useLocaleStore()
const isAdmin = computed(() => route.query.admin === '1')
const form = reactive({ account: '', password: '' })
const loading = ref(false)

async function submit() {
  if (!form.account || !form.password) {
    ElMessage.warning(locale.t('auth.fillAll'))
    return
  }
  loading.value = true
  try {
    if (isAdmin.value) {
      await auth.adminLogin({ username: form.account, password: form.password })
      ElMessage.success(locale.t('auth.adminOk'))
      router.push('/admin')
    } else {
      await auth.login({ phone: form.account, password: form.password })
      await cart.syncGuestToServer()
      ElMessage.success(locale.t('auth.memberOk'))
      router.push('/')
    }
  } catch {} finally {
    loading.value = false
  }
}
</script>
