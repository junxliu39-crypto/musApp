<template>
  <div class="music-list">
    <div class="page-card">
      <div class="page-header">
        <h2>音乐管理</h2>
        <div>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索歌曲..."
            style="width: 200px; margin-right: 12px;"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="$router.push('/music/upload')">
            <el-icon><Upload /></el-icon>
            上传音乐
          </el-button>
        </div>
      </div>

      <el-table :data="songs" stripe v-loading="loading">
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
                  <el-icon :size="20"><Headset /></el-icon>
                </div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="歌曲名称" min-width="200" />
        <el-table-column prop="artistName" label="歌手" width="120" />
        <el-table-column prop="albumTitle" label="专辑" width="150">
          <template #default="{ row }">
            {{ row.albumTitle || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="时长" width="100">
          <template #default="{ row }">
            {{ formatDuration(row.duration) }}
          </template>
        </el-table-column>
        <el-table-column prop="playCount" label="播放次数" width="100">
          <template #default="{ row }">
            {{ formatCount(row.playCount) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 20px; display: flex; justify-content: flex-end;">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadSongs"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { songApi, type Song } from '@/api/song'

const songs = ref<Song[]>([])
const loading = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

function formatDuration(seconds: number): string {
  const min = Math.floor(seconds / 60)
  const sec = seconds % 60
  return `${min}:${sec.toString().padStart(2, '0')}`
}

function formatCount(count: number): string {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

async function loadSongs() {
  loading.value = true
  try {
    const res = searchKeyword.value
      ? await songApi.search(searchKeyword.value, currentPage.value - 1, pageSize.value)
      : await songApi.list(currentPage.value - 1, pageSize.value)
    songs.value = res.data.content
    total.value = res.data.totalElements
  } catch (error) {
    console.error('Failed to load songs', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  currentPage.value = 1
  loadSongs()
}

function handleEdit(song: Song) {
  // TODO: Open edit dialog
  ElMessage.info('编辑功能开发中')
}

async function handleDelete(song: Song) {
  try {
    await ElMessageBox.confirm(`确定要删除歌曲「${song.title}」吗？`, '确认删除', {
      type: 'warning',
    })
    await songApi.delete(song.id)
    ElMessage.success('删除成功')
    loadSongs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadSongs()
})
</script>
