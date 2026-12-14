<template>
  <div class="mini-player" @click="$router.push('/player')">
    <div class="mini-progress">
      <div class="progress-bar" :style="{ width: audioStore.progress + '%' }"></div>
    </div>
    <div class="mini-content">
      <div class="mini-cover">
        <img v-if="song?.coverUrl" :src="song.coverUrl" />
        <div v-else class="cover-placeholder">🎵</div>
      </div>
      <div class="mini-info">
        <div class="mini-title">{{ song?.title || '' }}</div>
        <div class="mini-artist">{{ song?.artistName || '' }}</div>
      </div>
      <div class="mini-controls">
        <van-icon
          :name="audioStore.isPlaying ? 'pause' : 'play-arrow'"
          size="28"
          color="#6c63ff"
          @click.stop="audioStore.togglePlay()"
        />
        <van-icon name="arrow" size="24" color="#a0a0a0" @click.stop="audioStore.playNext()" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useAudioStore } from '../stores/audio'

const audioStore = useAudioStore()
const song = computed(() => audioStore.currentSong)
</script>

<style scoped>
.mini-player {
  position: fixed;
  bottom: 50px;
  left: 0;
  right: 0;
  z-index: 100;
  background: #252540;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.mini-progress {
  height: 2px;
  background: rgba(255, 255, 255, 0.05);
}

.progress-bar {
  height: 100%;
  background: #6c63ff;
  transition: width 0.3s;
}

.mini-content {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  gap: 12px;
}

.mini-cover {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  background: #1a1a2e;
}

.mini-cover img {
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
  font-size: 20px;
}

.mini-info {
  flex: 1;
  min-width: 0;
}

.mini-title {
  font-size: 14px;
  color: #e4e4e4;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.mini-artist {
  font-size: 12px;
  color: #a0a0a0;
  margin-top: 2px;
}

.mini-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
