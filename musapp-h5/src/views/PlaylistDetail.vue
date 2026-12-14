<template>
  <div class="detail-page">
    <van-nav-bar title="歌单详情" left-arrow @click-left="$router.back()" />

    <div v-if="playlist" class="playlist-header">
      <div class="playlist-cover">
        <img v-if="playlist.coverUrl" :src="playlist.coverUrl" />
        <div v-else class="cover-placeholder">🎵</div>
      </div>
      <div class="playlist-info">
        <h3>{{ playlist.title }}</h3>
        <p>{{ playlist.description || '暂无描述' }}</p>
        <span>{{ playlist.songCount }}首歌曲</span>
      </div>
    </div>

    <div class="song-list">
      <div class="song-item" v-for="(song, index) in songs" :key="song.id" @click="playSong(song, index)">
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
import { useRoute } from 'vue-router'
import { useAudioStore } from '../stores/audio'
import { getPlaylist } from '../api'

const route = useRoute()
const audioStore = useAudioStore()
const playlist = ref<any>(null)
const songs = ref<any[]>([])

function formatDuration(sec: number) {
  const m = Math.floor(sec / 60)
  const s = sec % 60
  return `${m}:${s.toString().padStart(2, '0')}`
}

function playSong(song: any, index: number) {
  audioStore.playQueue(songs.value, index)
}

onMounted(async () => {
  try {
    const id = Number(route.params.id)
    const { data } = await getPlaylist(id) as any
    playlist.value = data
    songs.value = data.songs || []
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.playlist-header {
  display: flex;
  gap: 16px;
  padding: 20px 16px;
}

.playlist-cover {
  width: 120px;
  height: 120px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
  background: #252540;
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

.playlist-info {
  flex: 1;
}

.playlist-info h3 {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 8px;
}

.playlist-info p {
  font-size: 13px;
  color: #a0a0a0;
  margin-bottom: 8px;
}

.playlist-info span {
  font-size: 12px;
  color: #6c63ff;
}

.song-list {
  padding: 0 16px;
}
</style>
