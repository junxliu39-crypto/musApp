<template>
  <router-view v-slot="{ Component }">
    <keep-alive include="Home,Search,Playlist,Profile">
      <component :is="Component" />
    </keep-alive>
  </router-view>

  <!-- Mini Player -->
  <MiniPlayer v-if="audioStore.currentSong" />

  <!-- Tab Bar -->
  <van-tabbar v-model="activeTab" route active-color="#6c63ff" inactive-color="#a0a0a0" v-show="showTabbar">
    <van-tabbar-item to="/home" icon="music-o">首页</van-tabbar-item>
    <van-tabbar-item to="/search" icon="search">发现</van-tabbar-item>
    <van-tabbar-item to="/playlist" icon="orders-o">歌单</van-tabbar-item>
    <van-tabbar-item to="/profile" icon="user-o">我的</van-tabbar-item>
  </van-tabbar>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAudioStore } from './stores/audio'
import MiniPlayer from './components/MiniPlayer.vue'

const route = useRoute()
const audioStore = useAudioStore()
const activeTab = ref(0)

const showTabbar = computed(() => {
  return ['/', '/home', '/search', '/playlist', '/profile'].includes(route.path)
})
</script>
