<template>
  <div class="profile-page">
    <div class="profile-header">
      <div class="avatar">
        {{ user?.nickname?.charAt(0) || '🎵' }}
      </div>
      <div class="user-info">
        <h3>{{ user?.nickname || user?.username || '未登录' }}</h3>
        <p>{{ user?.email || '' }}</p>
      </div>
    </div>

    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-value">{{ favCount }}</span>
        <span class="stat-label">收藏</span>
      </div>
      <div class="stat-item">
        <span class="stat-value">{{ playlistCount }}</span>
        <span class="stat-label">歌单</span>
      </div>
      <div class="stat-item">
        <span class="stat-value">{{ historyCount }}</span>
        <span class="stat-label">播放</span>
      </div>
    </div>

    <div class="menu-list">
      <div class="menu-item" @click="$router.push('/playlist')">
        <van-icon name="like" color="#ff6b9d" size="20" />
        <span>我的收藏</span>
        <van-icon name="arrow" color="#666" />
      </div>
      <div class="menu-item">
        <van-icon name="clock" color="#6c63ff" size="20" />
        <span>播放历史</span>
        <van-icon name="arrow" color="#666" />
      </div>
      <div class="menu-item">
        <van-icon name="down" color="#ffa726" size="20" />
        <span>本地下载</span>
        <van-icon name="arrow" color="#666" />
      </div>
      <div class="menu-item">
        <van-icon name="orders-o" color="#67c23a" size="20" />
        <span>我的歌单</span>
        <van-icon name="arrow" color="#666" />
      </div>
    </div>

    <button class="logout-btn" @click="handleLogout">退出登录</button>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { getFavorites, getPlayHistory, getMyPlaylists } from '../api'

const router = useRouter()
const authStore = useAuthStore()
const user = ref(authStore.user)
const favCount = ref(0)
const playlistCount = ref(0)
const historyCount = ref(0)

function handleLogout() {
  authStore.logout()
  router.push('/login')
}

onMounted(async () => {
  try {
    const [favRes, histRes, plRes] = await Promise.all([
      getFavorites(0, 1) as any,
      getPlayHistory(0, 1) as any,
      getMyPlaylists(0, 1) as any,
    ])
    favCount.value = favRes.data.totalElements
    historyCount.value = histRes.data.totalElements
    playlistCount.value = plRes.data.totalElements
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.profile-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 32px 20px 24px;
  background: linear-gradient(135deg, rgba(108, 99, 255, 0.3), rgba(255, 107, 157, 0.3));
  margin: 0 16px 24px;
  border-radius: 16px;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6c63ff, #ff6b9d);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
  flex-shrink: 0;
}

.user-info h3 {
  font-size: 20px;
  font-weight: 700;
}

.user-info p {
  font-size: 13px;
  color: #a0a0a0;
  margin-top: 4px;
}

.stats-bar {
  display: flex;
  justify-content: space-around;
  padding: 0 16px 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #e4e4e4;
}

.stat-label {
  font-size: 12px;
  color: #a0a0a0;
}

.menu-list {
  padding: 0 16px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #252540;
  border-radius: 12px;
  margin-bottom: 8px;
  cursor: pointer;
}

.menu-item span {
  flex: 1;
  font-size: 15px;
  color: #e4e4e4;
}

.logout-btn {
  display: block;
  width: calc(100% - 32px);
  margin: 32px 16px;
  padding: 14px;
  background: transparent;
  border: 1px solid #ff6b6b;
  border-radius: 12px;
  color: #ff6b6b;
  font-size: 15px;
  cursor: pointer;
}
</style>
