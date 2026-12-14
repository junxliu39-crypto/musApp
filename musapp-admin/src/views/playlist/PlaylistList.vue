<template>
  <div class="playlist-list">
    <div class="page-card">
      <div class="page-header">
        <h2>歌单管理</h2>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索歌单..."
          style="width: 200px;"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <el-table :data="playlists" stripe v-loading="loading">
        <el-table-column type="index" width="60" label="#" />
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <el-image
              :src="row.coverUrl"
              style="width: 48px; height: 48px; border-radius: 4px;"
              fit="cover"
            >
              <template #error>
                <div style="width: 48px; height: 48px; background: #f0f0f0; display: flex; align-items: center; justify-content: center; border-radius: 4px;">
                  <el-icon :size="20"><List /></el-icon>
                </div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="歌单名称" min-width="200" />
        <el-table-column prop="description" label="描述" min-width="200">
          <template #default="{ row }">
            {{ row.description || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="songCount" label="歌曲数" width="100" />
        <el-table-column prop="isPublic" label="可见性" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isPublic ? 'success' : 'info'" size="small">
              {{ row.isPublic ? '公开' : '私密' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import dayjs from 'dayjs'

interface PlaylistItem {
  id: number
  title: string
  description: string | null
  coverUrl: string | null
  songCount: number
  isPublic: boolean
  createdAt: string
}

const playlists = ref<PlaylistItem[]>([])
const loading = ref(false)
const searchKeyword = ref('')

function formatDate(date: string): string {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// TODO: Implement playlist list API for admin
onMounted(() => {
  loading.value = false
})
</script>
