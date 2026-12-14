<template>
  <div class="user-list">
    <div class="page-card">
      <div class="page-header">
        <h2>用户管理</h2>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户..."
          style="width: 200px;"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <el-table :data="users" stripe v-loading="loading">
        <el-table-column type="index" width="60" label="#" />
        <el-table-column label="头像" width="80">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatarUrl">
              {{ row.nickname?.charAt(0) || row.username?.charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="200" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="180">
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

interface UserItem {
  id: number
  username: string
  nickname: string
  email: string
  avatarUrl: string | null
  role: string
  status: number
  createdAt: string
}

const users = ref<UserItem[]>([])
const loading = ref(false)
const searchKeyword = ref('')

function formatDate(date: string): string {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// TODO: Implement user list API
onMounted(() => {
  // Placeholder - would call admin user list API
  loading.value = false
})
</script>
