<template>
  <div class="artist-list">
    <div class="page-card">
      <div class="page-header">
        <h2>歌手管理</h2>
        <el-button type="primary" @click="showAddDialog">
          <el-icon><Plus /></el-icon>
          添加歌手
        </el-button>
      </div>

      <el-table :data="artists" stripe v-loading="loading">
        <el-table-column type="index" width="60" label="#" />
        <el-table-column label="头像" width="80">
          <template #default="{ row }">
            <el-avatar :size="48" :src="row.avatarUrl">
              {{ row.name?.charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="歌手名称" min-width="150" />
        <el-table-column prop="bio" label="简介" min-width="200">
          <template #default="{ row }">
            {{ row.bio || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="songCount" label="歌曲数" width="100" />
        <el-table-column prop="albumCount" label="专辑数" width="100" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑歌手' : '添加歌手'"
      width="500px"
    >
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="dialogForm.name" placeholder="请输入歌手名称" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="dialogForm.bio" type="textarea" :rows="4" placeholder="请输入歌手简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { artistApi, type Artist } from '@/api/artist'

const artists = ref<Artist[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const dialogFormRef = ref<FormInstance>()

const dialogForm = reactive({
  name: '',
  bio: '',
})

const dialogRules = {
  name: [{ required: true, message: '请输入歌手名称', trigger: 'blur' }],
}

async function loadArtists() {
  loading.value = true
  try {
    const res = await artistApi.list(0, 100)
    artists.value = res.data.content
  } catch (error) {
    console.error('Failed to load artists', error)
  } finally {
    loading.value = false
  }
}

function showAddDialog() {
  isEditing.value = false
  editingId.value = null
  dialogForm.name = ''
  dialogForm.bio = ''
  dialogVisible.value = true
}

function showEditDialog(artist: Artist) {
  isEditing.value = true
  editingId.value = artist.id
  dialogForm.name = artist.name
  dialogForm.bio = artist.bio || ''
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEditing.value && editingId.value) {
      await artistApi.update(editingId.value, {
        name: dialogForm.name,
        bio: dialogForm.bio,
      })
      ElMessage.success('更新成功')
    } else {
      await artistApi.create({
        name: dialogForm.name,
        bio: dialogForm.bio,
      })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadArtists()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(artist: Artist) {
  try {
    await ElMessageBox.confirm(`确定要删除歌手「${artist.name}」吗？`, '确认删除', {
      type: 'warning',
    })
    await artistApi.delete(artist.id)
    ElMessage.success('删除成功')
    loadArtists()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadArtists()
})
</script>
