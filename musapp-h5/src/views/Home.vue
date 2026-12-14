<template>
  <div class="home-page">
    <!-- Header -->
    <div class="home-header">
      <div class="header-left">
        <h2>发现音乐</h2>
      </div>
      <div class="header-right">
        <van-icon name="bell" size="22" color="#a0a0a0" />
      </div>
    </div>

    <!-- Banner -->
    <div class="banner">
      <div class="banner-card">
        <div class="banner-content">
          <h3>每日推荐</h3>
          <p>根据你的喜好，为你精心推荐</p>
        </div>
        <div class="banner-icon">🎶</div>
      </div>
    </div>

    <!-- Quick Actions -->
    <div class="quick-actions">
      <div class="action-item" v-for="item in actions" :key="item.label">
        <div class="action-icon" :style="{ background: item.bg }">
          <van-icon :name="item.icon" size="24" :color="item.color" />
        </div>
        <span>{{ item.label }}</span>
      </div>
    </div>

    <!-- Hot Songs -->
    <div class="section-header">
      <span class="section-title">热门歌曲</span>
      <span class="section-more">查看更多</span>
    </div>
    <div class="hot-songs">
      <div class="hot-song-card" v-for="(song, index) in topSongs" :key="song.id" @click="playSong(song, index)">
        <div class="hot-song-cover">
          <img v-if="song.coverUrl" :src="song.coverUrl" />
          <div v-else class="cover-placeholder">🎵</div>
          <span class="hot-rank" :class="{ top3: index < 3 }">{{ index + 1 }}</span>
        </div>
        <div class="hot-song-info">
          <div class="hot-song-title">{{ song.title }}</div>
          <div class="hot-song-artist">{{ song.artistName }}</div>
        </div>
      </div>
    </div>

    <!-- New Songs -->
    <div class="section-header">
      <span class="section-title">新歌推荐</span>
    </div>
    <div class="new-songs">
      <div class="song-item" v-for="(song, index) in newSongs" :key="song.id" @click="playNewSong(song, index)">
        <div class="song-cover">
          <img v-if="song.coverUrl" :src="song.coverUrl" />
          <div v-else class="cover-placeholder">🎵</div>
        </div>
        <div class="song-info">
          <div class="song-title">{{ song.title }}</div>
          <div class="song-artist">{{ song.artistName }}</div>
        </div>
        <div class="song-duration">{{ formatDuration(song.duration) }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useAudioStore } from '../stores/audio'
import { getTopSongs, getNewSongs } from '../api'

const audioStore = useAudioStore()
const topSongs = ref<any[]>([])
const newSongs = ref<any[]>([])

const actions = [
  { icon: 'fire', label: '热歌榜', bg: 'rgba(255, 107, 107, 0.15)', color: '#ff6b6b' },
  { icon: 'new-arrival', label: '新歌榜', bg: 'rgba(108, 99, 255, 0.15)', color: '#6c63ff' },
  { icon: 'chart-trending', label: '飙升榜', bg: 'rgba(255, 167, 38, 0.15)', color: '#ffa726' },
  { icon: 'like', label: '收藏', bg: 'rgba(255, 107, 157, 0.15)', color: '#ff6b9d' },
]

function formatDuration(sec: number) {
  const m = Math.floor(sec / 60)
  const s = sec % 60
  return `${m}:${s.toString().padStart(2, '0')}`
}

function playSong(song: any, index: number) {
  audioStore.playQueue(topSongs.value, index)
}

function playNewSong(song: any, index: number) {
  audioStore.playQueue(newSongs.value, index)
}

onMounted(async () => {
  try {
    const [topRes, newRes] = await Promise.all([
      getTopSongs() as any,
      getNewSongs(0, 10) as any,
    ])
    topSongs.value = topRes.data
    newSongs.value = newRes.data.content
  } catch (e) {
    console.error('加载失败', e)
  }
})
</script>

<style scoped>
.home-page {
  padding-bottom: 20px;
}

.home-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  position: sticky;
  top: 0;
  background: #1a1a2e;
  z-index: 10;
}

.home-header h2 {
  font-size: 24px;
  font-weight: 700;
}

.banner {
  padding: 0 16px;
  margin-bottom: 24px;
}

.banner-card {
  background: linear-gradient(135deg, #6c63ff 0%, #ff6b9d 100%);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.banner-content h3 {
  color: #fff;
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 8px;
}

.banner-content p {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.banner-icon {
  font-size: 64px;
  opacity: 0.3;
}

.quick-actions {
  display: flex;
  justify-content: space-around;
  padding: 0 16px;
  margin-bottom: 24px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.action-icon {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-item span {
  font-size: 12px;
  color: #a0a0a0;
}

.hot-songs {
  display: flex;
  gap: 12px;
  padding: 0 16px;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none;
}

.hot-songs::-webkit-scrollbar { display: none; }

.hot-song-card {
  flex-shrink: 0;
  width: 130px;
  cursor: pointer;
}

.hot-song-cover {
  width: 130px;
  height: 130px;
  border-radius: 12px;
  background: #252540;
  overflow: hidden;
  position: relative;
  margin-bottom: 8px;
}

.hot-song-cover img {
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
  background: #252540;
}

.hot-rank {
  position: absolute;
  bottom: 6px;
  left: 6px;
  background: rgba(0, 0, 0, 0.6);
  color: #a0a0a0;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 700;
}

.hot-rank.top3 {
  color: #ff6b6b;
}

.hot-song-title {
  font-size: 14px;
  color: #e4e4e4;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.hot-song-artist {
  font-size: 12px;
  color: #a0a0a0;
  margin-top: 4px;
}

.new-songs {
  padding: 0 16px;
}
</style>
