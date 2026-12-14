<template>
  <div class="dashboard">
    <!-- Stats Row -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon purple">
          <el-icon :size="24"><Headset /></el-icon>
        </div>
        <div class="stat-value">{{ stats.totalSongs }}</div>
        <div class="stat-label">音乐总数</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon red">
          <el-icon :size="24"><User /></el-icon>
        </div>
        <div class="stat-value">{{ stats.totalArtists }}</div>
        <div class="stat-label">歌手数量</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green">
          <el-icon :size="24"><UserFilled /></el-icon>
        </div>
        <div class="stat-value">{{ stats.totalUsers }}</div>
        <div class="stat-label">注册用户</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon orange">
          <el-icon :size="24"><List /></el-icon>
        </div>
        <div class="stat-value">{{ stats.totalPlaylists }}</div>
        <div class="stat-label">歌单数量</div>
      </div>
    </div>

    <!-- Content Row -->
    <el-row :gutter="20">
      <el-col :span="16">
        <div class="page-card">
          <h3 style="margin-bottom: 16px;">热门音乐</h3>
          <el-table :data="topSongs" stripe>
            <el-table-column type="index" width="60" label="#" />
            <el-table-column prop="title" label="歌曲名称" />
            <el-table-column prop="artistName" label="歌手" width="120" />
            <el-table-column prop="playCount" label="播放次数" width="120">
              <template #default="{ row }">
                {{ formatCount(row.playCount) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="page-card">
          <h3 style="margin-bottom: 16px;">最新上传</h3>
          <div v-for="song in newSongs" :key="song.id" class="recent-item">
            <div class="song-info">
              <div class="song-title">{{ song.title }}</div>
              <div class="song-artist">{{ song.artistName }}</div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { songApi, type Song } from '@/api/song'

const stats = ref({
  totalSongs: 0,
  totalArtists: 0,
  totalUsers: 0,
  totalPlaylists: 0,
})

const topSongs = ref<Song[]>([])
const newSongs = ref<Song[]>([])

function formatCount(count: number): string {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

onMounted(async () => {
  try {
    const [topRes, newRes] = await Promise.all([
      songApi.getTop(),
      songApi.getNew(0, 5),
    ])
    topSongs.value = topRes.data
    newSongs.value = newRes.data.content
  } catch (error) {
    console.error('Failed to load dashboard data', error)
  }
})
</script>

<style scoped>
.recent-item {
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.recent-item:last-child {
  border-bottom: none;
}

.song-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.song-title {
  font-size: 14px;
  color: #303133;
}

.song-artist {
  font-size: 12px;
  color: #909399;
}
</style>
