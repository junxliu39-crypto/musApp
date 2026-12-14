import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getStreamUrl, recordPlay } from '../api'

export const useAudioStore = defineStore('audio', () => {
  const audio = ref<HTMLAudioElement | null>(null)
  const currentSong = ref<any>(null)
  const isPlaying = ref(false)
  const currentTime = ref(0)
  const duration = ref(0)
  const queue = ref<any[]>([])
  const currentIndex = ref(-1)

  const progress = computed(() =>
    duration.value > 0 ? (currentTime.value / duration.value) * 100 : 0
  )

  const formattedTime = computed(() => {
    const min = Math.floor(currentTime.value / 60)
    const sec = Math.floor(currentTime.value % 60)
    return `${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}`
  })

  const formattedDuration = computed(() => {
    const min = Math.floor(duration.value / 60)
    const sec = Math.floor(duration.value % 60)
    return `${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}`
  })

  function initAudio() {
    if (!audio.value) {
      audio.value = new Audio()
      audio.value.addEventListener('timeupdate', () => {
        currentTime.value = audio.value!.currentTime
      })
      audio.value.addEventListener('loadedmetadata', () => {
        duration.value = audio.value!.duration
      })
      audio.value.addEventListener('ended', () => {
        playNext()
      })
      audio.value.addEventListener('play', () => {
        isPlaying.value = true
      })
      audio.value.addEventListener('pause', () => {
        isPlaying.value = false
      })
    }
  }

  async function playSong(song: any) {
    initAudio()
    currentSong.value = song
    try {
      // Use backend proxy to avoid CORS issues
      audio.value!.src = `/api/songs/${song.id}/play`
      await audio.value!.play()
      recordPlay(song.id).catch(() => {})
    } catch (e) {
      console.error('播放失败', e)
    }
  }

  function playQueue(songs: any[], startIndex = 0) {
    queue.value = songs
    currentIndex.value = startIndex
    playSong(songs[startIndex])
  }

  function togglePlay() {
    if (!audio.value || !currentSong.value) return
    if (isPlaying.value) {
      audio.value.pause()
    } else {
      audio.value.play()
    }
  }

  function seekTo(percent: number) {
    if (!audio.value) return
    audio.value.currentTime = (percent / 100) * duration.value
  }

  function playNext() {
    if (queue.value.length === 0) return
    currentIndex.value = (currentIndex.value + 1) % queue.value.length
    playSong(queue.value[currentIndex.value])
  }

  function playPrevious() {
    if (queue.value.length === 0) return
    currentIndex.value = currentIndex.value > 0 ? currentIndex.value - 1 : queue.value.length - 1
    playSong(queue.value[currentIndex.value])
  }

  return {
    currentSong, isPlaying, currentTime, duration, progress,
    formattedTime, formattedDuration, queue, currentIndex,
    playSong, playQueue, togglePlay, seekTo, playNext, playPrevious
  }
})
