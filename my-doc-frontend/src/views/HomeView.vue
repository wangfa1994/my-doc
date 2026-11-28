<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Button as ArcoButton } from '@arco-design/web-vue'
import { useAppStore } from '@/stores'
import { apiGet } from '@/api'

const appStore = useAppStore()
const backendStatus = ref<string>('检查中...')

onMounted(async () => {
  try {
    const data = await apiGet<{ service: string; status: string }>('/')
    backendStatus.value = `${data.service} ${data.status}`
  } catch {
    backendStatus.value = '后端未连接'
  }
})
</script>

<template>
  <main class="mx-auto max-w-3xl p-8">
    <h1 class="text-3xl font-bold text-gray-900">{{ appStore.title }}</h1>
    <p class="mt-4 text-gray-600">后端状态：{{ backendStatus }}</p>
    <div class="mt-6">
      <ArcoButton type="primary">开始使用</ArcoButton>
    </div>
  </main>
</template>
