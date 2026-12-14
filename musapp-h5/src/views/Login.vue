<template>
  <div class="login-page">
    <div class="login-bg"></div>
    <div class="login-content">
      <div class="login-logo">
        <div class="logo-icon">🎵</div>
        <h1>MusApp</h1>
        <p>发现你的音乐世界</p>
      </div>

      <div class="login-form">
        <div class="input-group">
          <input
            v-model="username"
            type="text"
            placeholder="请输入用户名"
            class="login-input"
          />
        </div>
        <div class="input-group">
          <input
            v-model="password"
            type="password"
            placeholder="请输入密码"
            class="login-input"
          />
        </div>
        <button class="btn-primary login-btn" @click="handleLogin" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
        <p class="register-link" @click="handleRegister">没有账号？立即注册</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const username = ref('')
const password = ref('')
const loading = ref(false)

async function handleLogin() {
  if (!username.value || !password.value) {
    alert('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await authStore.login(username.value, password.value)
    router.push('/home')
  } catch (e: any) {
    alert(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}

function handleRegister() {
  alert('注册功能开发中')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 55%;
  background: linear-gradient(135deg, #6c63ff 0%, #ff6b9d 100%);
  border-radius: 0 0 40px 40px;
}

.login-content {
  position: relative;
  z-index: 1;
  padding: 80px 32px 40px;
}

.login-logo {
  text-align: center;
  margin-bottom: 50px;
}

.logo-icon {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  margin: 0 auto 20px;
  backdrop-filter: blur(10px);
}

.login-logo h1 {
  color: #fff;
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
}

.login-logo p {
  color: rgba(255, 255, 255, 0.8);
  font-size: 15px;
}

.login-form {
  background: #252540;
  border-radius: 20px;
  padding: 32px 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.input-group {
  margin-bottom: 16px;
}

.login-input {
  width: 100%;
  padding: 14px 16px;
  background: #1a1a2e;
  border: 1px solid transparent;
  border-radius: 12px;
  color: #e4e4e4;
  font-size: 15px;
  outline: none;
  transition: border-color 0.2s;
}

.login-input::placeholder {
  color: #666;
}

.login-input:focus {
  border-color: #6c63ff;
}

.login-btn {
  width: 100%;
  margin-top: 24px;
  padding: 14px;
  font-size: 16px;
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.register-link {
  text-align: center;
  margin-top: 20px;
  color: #6c63ff;
  font-size: 14px;
  cursor: pointer;
}
</style>
