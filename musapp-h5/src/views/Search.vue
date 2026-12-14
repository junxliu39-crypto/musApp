<template>
  <div class="search-page">
    <van-search v-model="keyword" placeholder="搜索歌曲、歌手..." @search="onSearch" show-action>
      <template #action>
        <span @click="onSearch">搜索</span>
      </template>
    </van-search>

    <div v-if="results.length > 0" class="search-results">
      <div class="song-item" v-for="(song, index) in results" :key="song.id" @click="playSong(song, index)">
        <div class="song-cover">
          <img v-if="song.coverUrl" :src="song.coverUrl" />
          <div v-else class="cover-placeholder">🎵</div>
        </div>
        <div class="song-info">
          <div class="song-title" v-html="highlight(song.title)"></div>
          <div class="song-artist">{{ song.artistName }}</div>
        </div>
        <div class="song-duration">{{ formatDuration(song.duration) }}</div>
      </div>
    </div>

    <div v-else-if="searched" class="empty-state">
      <van-icon name="search" size="48" color="#666" />
      <p>未找到相关歌曲</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useAudioStore } from '../stores/audio'
import { searchSongs } from '../api'

const audioStore = useAudioStore()
const keyword = ref('')
const results = ref<any[]>([])
const searched = ref(false)

function formatDuration(sec: number) {
  const m = Math.floor(sec / 60)
  const s = sec % 60
  return `${m}:${s.toString().padStart(2, '0')}`
}

function highlight(text: string) {
  if (!keyword.value) return text
  const regex = new RegExp(`(${keyword.value})`, 'gi')
  return text.replace(regex, '<span style="color:#6c63ff">$1</span>')
}

async function onSearch() {
  if (!keyword.value.trim()) return
  try {
    const { data } = await searchSongs(keyword.value) as any
    results.value = data.content
    searched.value = true
  } catch (e) {
    console.error('搜索失败', e)
  }
}

function playSong(song: any, index: number) {
  audioStore.playQueue(results.value, index)
}
</script>

<style scoped>
.search-results {
  padding: 0 16px;
}
</style>
