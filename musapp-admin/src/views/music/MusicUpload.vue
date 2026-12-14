<template>
  <div class="music-upload">
    <div class="page-card">
      <div class="page-header">
        <h2>上传音乐</h2>
        <el-button @click="$router.back()">返回</el-button>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px;"
      >
        <el-form-item label="歌曲名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入歌曲名称" />
        </el-form-item>

        <el-form-item label="歌手" prop="artistId">
          <el-select
            v-model="form.artistId"
            filterable
            remote
            :remote-method="searchArtists"
            placeholder="请选择歌手"
            style="width: 100%;"
          >
            <el-option
              v-for="artist in artists"
              :key="artist.id"
              :label="artist.name"
              :value="artist.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="歌词">
          <el-input
            v-model="form.lyrics"
            type="textarea"
            :rows="6"
            placeholder="请输入歌词（可选）"
          />
        </el-form-item>

        <el-form-item label="音频文件" prop="audioFile">
          <el-upload
            ref="audioUploadRef"
            :auto-upload="false"
            :limit="1"
            accept=".mp3,.flac,.wav,.aac"
            :on-change="handleAudioChange"
          >
            <el-button type="primary">选择音频文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 mp3, flac, wav, aac 格式</div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="封面图片">
          <el-upload
            ref="coverUploadRef"
            :auto-upload="false"
            :limit="1"
            accept="image/*"
            :on-change="handleCoverChange"
          >
            <el-button>选择封面图片</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 jpg, png 格式（可选）</div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="uploading" @click="handleUpload">
            上传
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type UploadFile } from 'element-plus'
import { songApi } from '@/api/song'
import { artistApi, type Artist } from '@/api/artist'

const router = useRouter()
const formRef = ref<FormInstance>()
const uploading = ref(false)
const artists = ref<Artist[]>([])

const form = reactive({
  title: '',
  artistId: null as number | null,
  lyrics: '',
  audioFile: null as File | null,
  coverFile: null as File | null,
})

const rules = {
  title: [{ required: true, message: '请输入歌曲名称', trigger: 'blur' }],
  artistId: [{ required: true, message: '请选择歌手', trigger: 'change' }],
  audioFile: [{ required: true, message: '请选择音频文件', trigger: 'change' }],
}

async function searchArtists(keyword: string) {
  if (!keyword) return
  try {
    const res = await artistApi.search(keyword)
    artists.value = res.data.content
  } catch (error) {
    console.error('Failed to search artists', error)
  }
}

function handleAudioChange(file: UploadFile) {
  form.audioFile = file.raw || null
}

function handleCoverChange(file: UploadFile) {
  form.coverFile = file.raw || null
}

async function handleUpload() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid || !form.audioFile || !form.artistId) return

  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('title', form.title)
    formData.append('artistId', form.artistId.toString())
    formData.append('audioFile', form.audioFile)
    if (form.lyrics) formData.append('lyrics', form.lyrics)
    if (form.coverFile) formData.append('coverFile', form.coverFile)

    await songApi.upload(formData)
    ElMessage.success('上传成功')
    router.push('/music')
  } catch (error) {
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

onMounted(async () => {
  try {
    const res = await artistApi.list(0, 100)
    artists.value = res.data.content
  } catch (error) {
    console.error('Failed to load artists', error)
  }
})
</script>
