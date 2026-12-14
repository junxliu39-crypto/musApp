<template>
  <div class="player-page">
    <div class="player-bg" :style="{ backgroundImage: song?.coverUrl ? `url(${song.coverUrl})` : 'none' }"></div>

    <div class="player-header">
      <van-icon name="arrow-down" size="24" color="#fff" @click="$router.back()" />
      <span>正在播放</span>
      <van-icon name="ellipsis" size="24" color="#fff" />
    </div>

    <div class="player-cover">
      <div class="cover-disc" :class="{ spinning: audioStore.isPlaying }">
        <img v-if="song?.coverUrl" :src="song.coverUrl" />
        <div v-else class="cover-placeholder">🎵</div>
      </div>
    </div>

    <div class="player-info">
      <h2>{{ song?.title || '未知歌曲' }}</h2>
      <p>{{ song?.artistName || '未知歌手' }}</p>
    </div>

    <div class="player-progress">
      <van-slider v-model="progressValue" :max="100" active-color="#6c63ff" @change="onSeek">
        <template #button>
          <div class="slider-btn"></div>
        </template>
      </van-slider>
      <div class="time-bar">
        <span>{{ audioStore.formattedTime }}</span>
        <span>{{ audioStore.formattedDuration }}</span>
      </div>
    </div>

    <div class="player-controls">
      <van-icon name="shuffle" size="22" color="#a0a0a0" />
      <van-icon name="arrow-left" size="32" color="#e4e4e4" @click="audioStore.playPrevious()" />
      <div class="play-btn" @click="audioStore.togglePlay()">
        <van-icon :name="audioStore.isPlaying ? 'pause' : 'play-arrow'" size="36" color="#fff" />
      </div>
      <van-icon name="arrow" size="32" color="#e4e4e4" @click="audioStore.playNext()" />
      <van-icon name="replay" size="22" color="#a0a0a0" />
    </div>

    <div class="player-actions">
      <van-icon name="like" size="22" color="#a0a0a0" />
      <van-icon name="down" size="22" color="#a0a0a0" />
      <van-icon name="share" size="22" color="#a0a0a0" />
      <van-icon name="comment" size="22" color="#a0a0a0" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useAudioStore } from '../stores/audio'

const audioStore = useAudioStore()
const song = computed(() => audioStore.currentSong)
const progressValue = ref(0)

watch(() => audioStore.progress, (val) => {
  progressValue.value = val
})

function onSeek(value: number) {
  audioStore.seekTo(value)
}
</script>

<style scoped>
.player-page {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.player-bg {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  filter: blur(60px) brightness(0.3);
  transform: scale(1.5);
}

.player-bg::after {
  content: '';
  position: absolute;
  inset: 0;
  background: rgba(26, 26, 46, 0.7);
}

.player-header {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
}

.player-header span {
  color: #fff;
  font-size: 15px;
}

.player-cover {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.cover-disc {
  width: 260px;
  height: 260px;
  border-radius: 50%;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  border: 8px solid rgba(255, 255, 255, 0.1);
}

.cover-disc.spinning {
  animation: spin 20s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.cover-disc img {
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
  font-size: 80px;
  background: #252540;
}

.player-info {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: 0 32px;
}

.player-info h2 {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 8px;
}

.player-info p {
  font-size: 15px;
  color: #a0a0a0;
}

.player-progress {
  position: relative;
  z-index: 1;
  padding: 32px 32px 0;
}

.slider-btn {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #6c63ff;
}

.time-bar {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  font-size: 12px;
  color: #a0a0a0;
}

.player-controls {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 32px;
  padding: 32px 0;
}

.play-btn {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6c63ff, #ff6b9d);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(108, 99, 255, 0.4);
}

.player-actions {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-around;
  padding: 0 48px;
}
</style>
