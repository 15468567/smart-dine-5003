<template>
  <div class="auth-page">
    <div class="auth-aside">
      <RouterLink to="/" class="brand">
        <span class="brand-mark">{{ locale.t('brand.mark') }}</span>
        <span>smart<span class="brand-accent">dine</span><small>{{ locale.t('brand.tagline') }}</small></span>
      </RouterLink>
      <div class="auth-aside-copy">
        <span class="eyebrow">{{ locale.t('auth.joinTable') }}</span>
        <h1>{{ locale.t('auth.asideRegisterTitle') }}</h1>
        <p>{{ locale.t('auth.asideRegisterText') }}</p>
        <div class="auth-art">🥢</div>
      </div>
      <span class="auth-copyright">{{ locale.t('footer.copy') }}</span>
    </div>
    <div class="auth-content">
      <div class="auth-card">
        <div class="auth-card-top">
          <RouterLink to="/" class="back-home">← {{ locale.t('nav.backHome') }}</RouterLink>
          <LanguageSwitch />
        </div>
        <span class="eyebrow">{{ locale.t('auth.createAccount') }}</span>
        <h2>{{ locale.t('auth.joinTitle') }}</h2>
        <p class="muted">{{ locale.t('auth.joinHint') }}</p>
        <el-form :model="form" label-position="top">
          <el-form-item :label="locale.t('auth.phone')"><el-input v-model="form.phone" maxlength="11" :placeholder="locale.t('auth.phonePh')" /></el-form-item>
          <el-form-item :label="locale.t('auth.nickname')"><el-input v-model="form.nickname" maxlength="20" :placeholder="locale.t('auth.nicknamePh')" /></el-form-item>
          <el-form-item :label="locale.t('auth.password')"><el-input v-model="form.password" type="password" show-password :placeholder="locale.t('auth.passwordRule')" /></el-form-item>
          <el-form-item :label="locale.t('auth.confirm')"><el-input v-model="confirmPassword" type="password" show-password :placeholder="locale.t('auth.confirmPh')" @keyup.enter="submit" /></el-form-item>
          <el-button type="primary" size="large" class="auth-submit" :loading="loading" @click="submit">{{ locale.t('auth.create') }}</el-button>
        </el-form>
        <p class="auth-switch">{{ locale.t('auth.hasAccount') }} <RouterLink to="/login">{{ locale.t('auth.signInNow') }}</RouterLink></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { useLocaleStore } from '../stores/locale'
import LanguageSwitch from '../components/LanguageSwitch.vue'

const router = useRouter()
const locale = useLocaleStore()
const form = reactive({ phone: '', nickname: '', password: '' })
const confirmPassword = ref('')
const loading = ref(false)

async function submit() {
  if (!/^1\d{10}$/.test(form.phone)) {
    ElMessage.warning(locale.t('auth.phoneInvalid'))
    return
  }
  if (form.password.length < 6 || form.password.length > 20) {
    ElMessage.warning(locale.t('auth.passwordLen'))
    return
  }
  if (form.password !== confirmPassword.value) {
    ElMessage.warning(locale.t('auth.passwordMismatch'))
    return
  }
  loading.value = true
  try {
    await authApi.register(form)
    ElMessage.success(locale.t('auth.registerOk'))
    router.push('/login')
  } catch {} finally {
    loading.value = false
  }
}
</script>
