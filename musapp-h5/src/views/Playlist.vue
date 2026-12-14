<template>
  <div class="playlist-page">
    <div class="page-header">
      <h2>我的歌单</h2>
      <van-icon name="add-o" size="24" color="#6c63ff" @click="showCreate = true" />
    </div>

    <div class="playlist-grid">
      <div class="playlist-card" v-for="pl in playlists" :key="pl.id" @click="goDetail(pl.id)">
        <div class="playlist-cover">
          <img v-if="pl.coverUrl" :src="pl.coverUrl" />
          <div v-else class="cover-placeholder">🎵</div>
        </div>
        <div class="playlist-info">
          <div class="playlist-name">{{ pl.title }}</div>
          <div class="playlist-count">{{ pl.songCount }}首</div>
        </div>
      </div>
    </div>

    <!-- Public Playlists -->
    <div class="section-header">
      <span class="section-title">推荐歌单</span>
    </div>
    <div class="playlist-list">
      <div class="playlist-item" v-for="pl in publicPlaylists" :key="pl.id" @click="goDetail(pl.id)">
        <div class="playlist-cover-sm">
          <img v-if="pl.coverUrl" :src="pl.coverUrl" />
          <div v-else class="cover-placeholder">🎵</div>
        </div>
        <div class="playlist-info">
          <div class="playlist-name">{{ pl.title }}</div>
          <div class="playlist-desc">{{ pl.description || `${pl.songCount}首歌曲` }}</div>
        </div>
      </div>
    </div>

    <!-- Create Dialog -->
    <van-dialog v-model:show="showCreate" title="创建歌单" show-cancel-button @confirm="handleCreate">
      <van-field v-model="newTitle" placeholder="歌单名称" />
      <van-field v-model="newDesc" placeholder="描述（可选）" />
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyPlaylists, getPublicPlaylists, createPlaylist } from '../api'
import { showToast } from 'vant'

const router = useRouter()
const playlists = ref<any[]>([])
const publicPlaylists = ref<any[]>([])
const showCreate = ref(false)
const newTitle = ref('')
const newDesc = ref('')

function goDetail(id: number) {
  router.push(`/playlist/${id}`)
}

async function handleCreate() {
  if (!newTitle.value.trim()) {
    showToast('请输入歌单名称')
    return
  }
  try {
    await createPlaylist({ title: newTitle.value, description: newDesc.value })
    showToast('创建成功')
    loadPlaylists()
  } catch (e) {
    showToast('创建失败')
  }
}

async function loadPlaylists() {
  try {
    const [myRes, pubRes] = await Promise.all([
      getMyPlaylists() as any,
      getPublicPlaylists() as any,
    ])
    playlists.value = myRes.data.content
    publicPlaylists.value = pubRes.data.content
  } catch (e) {
    console.error('加载失败', e)
  }
}

onMounted(loadPlaylists)
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 700;
}

.playlist-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  padding: 0 16px 24px;
}

.playlist-card {
  cursor: pointer;
}

.playlist-cover {
  width: 100%;
  aspect-ratio: 1;
  border-radius: 12px;
  background: #252540;
  overflow: hidden;
  margin-bottom: 8px;
}

.playlist-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
}

.playlist-name {
  font-size: 14px;
  color: #e4e4e4;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.playlist-count, .playlist-desc {
  font-size: 12px;
  color: #a0a0a0;
  margin-top: 4px;
}

.playlist-list {
  padding: 0 16px;
}

.playlist-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  cursor: pointer;
}

.playlist-cover-sm {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  background: #252540;
  overflow: hidden;
  flex-shrink: 0;
}

.playlist-cover-sm img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>
