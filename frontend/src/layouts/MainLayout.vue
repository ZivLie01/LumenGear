<template>
  <div class="shell">
    <aside class="side">
      <div class="brand">
        <div class="mark">LumenGear</div>
        <div class="cn">拾光影像器材扫码借还</div>
      </div>
      <nav class="nav">
        <router-link v-for="item in menus" :key="item.to" :to="item.to">
          <span>{{ item.label }}</span>
          <em v-if="item.badge && openReminders" class="badge">{{ openReminders }}</em>
        </router-link>
      </nav>
      <div class="side-foot">
        <div class="who">
          {{ auth.user?.displayName }}
          <span>{{ roleLabel[auth.role] }} · {{ auth.user?.username }}</span>
        </div>
        <el-button plain @click="logout">退出登录</el-button>
      </div>
    </aside>
    <main class="main">
      <slot />
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'
import { roleLabel } from '../utils/labels'

const auth = useAuthStore()
const router = useRouter()
const openReminders = ref(0)

const menus = computed(() => {
  if (auth.role === 'ADMIN') {
    return [
      { to: '/admin/stats', label: '基础统计' },
      { to: '/admin/gear', label: '器材档案' },
      { to: '/admin/users', label: '用户与权限' },
      { to: '/my-requests', label: '借用记录' },
      { to: '/reminders', label: '逾期提醒', badge: true },
      { to: '/damages', label: '损坏记录' }
    ]
  }
  if (auth.role === 'STAFF') {
    return [
      { to: '/approvals', label: '待审核' },
      { to: '/checkout', label: '扫码领用' },
      { to: '/return', label: '扫码归还' },
      { to: '/my-requests', label: '借用记录' },
      { to: '/reminders', label: '逾期提醒', badge: true },
      { to: '/damages', label: '损坏登记' },
      { to: '/gear', label: '器材查询' }
    ]
  }
  return [
    { to: '/gear', label: '器材' },
    { to: '/my-requests', label: '我的借用' },
    { to: '/reminders', label: '逾期提醒', badge: true }
  ]
})

onMounted(async () => {
  try {
    const { data } = await http.get('/overdue-reminders')
    openReminders.value = data.filter((item) => item.status === 'OPEN').length
  } catch {
    openReminders.value = 0
  }
})

function logout() {
  auth.clear()
  router.push('/login')
}
</script>
