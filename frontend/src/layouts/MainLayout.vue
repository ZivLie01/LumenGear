<template>
  <div class="app paper">
    <a class="skip" href="#content">跳到主要内容</a>
    <header class="top">
      <div class="brand">
        <BrandMark />
        <div>
          <b>LumenGear</b>
          <small>拾光 · 扫码借还</small>
        </div>
      </div>
      <slot name="search" />
      <div class="sp" />
      <div class="today">
        <AppIcon name="calendar" sm />
        <b><DateText :value="today" /></b>
        <span>{{ weekday(today) }}</span>
      </div>
      <div class="role"><i>{{ roleMark[auth.role] || '用' }}</i>{{ roleLabel[auth.role] }} · {{ auth.user?.displayName }}</div>
      <button class="btn tonal sm mobile-logout" type="button" @click="logout">退出</button>
    </header>
    <nav class="rail" aria-label="主导航">
      <router-link v-for="item in menus" :key="item.to" :to="item.to">
        <span class="pill">
          <AppIcon :name="item.icon" />
          <em v-if="item.badge && openReminders" class="bd">{{ openReminders }}</em>
        </span>
        {{ item.label }}
      </router-link>
      <span class="grow" />
      <button class="rail-exit" type="button" @click="logout">
        <span class="pill"><AppIcon name="logout" /></span>
        退出
      </button>
    </nav>
    <main id="content" class="main">
      <slot />
    </main>
    <button v-if="moreOpen" class="nav-scrim" type="button" aria-label="关闭更多" @click="moreOpen = false" />
    <nav class="nav-bar" aria-label="主导航">
      <div v-if="moreOpen" class="nav-sheet" role="menu">
        <router-link v-for="item in phoneMore" :key="item.to" :to="item.to" role="menuitem" @click="moreOpen = false">
          <AppIcon :name="item.icon" sm />
          <span>{{ item.label }}</span>
          <em v-if="item.badge && openReminders" class="bd">{{ openReminders }}</em>
        </router-link>
      </div>
      <router-link v-for="item in phonePrimary" :key="item.to" :to="item.to">
        <AppIcon :name="item.icon" sm />
        <span>{{ item.label }}</span>
        <em v-if="item.badge && openReminders" class="bd">{{ openReminders }}</em>
      </router-link>
      <button
        v-if="phoneMore.length"
        class="more"
        :class="{ on: moreActive }"
        type="button"
        :aria-expanded="moreOpen"
        @click="moreOpen = !moreOpen"
      >
        <AppIcon name="more" sm />
        <span>更多</span>
      </button>
    </nav>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'
import AppIcon from '../components/ui/AppIcon.vue'
import BrandMark from '../components/ui/BrandMark.vue'
import DateText from '../components/ui/DateText.vue'
import { useAuthStore } from '../stores/auth'
import { weekday } from '../utils/date'
import { roleLabel } from '../utils/labels'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const openReminders = ref(0)
const moreOpen = ref(false)
const today = new Date()
const roleMark = { BORROWER: '借', STAFF: '员', ADMIN: '管' }

const menus = computed(() => {
  if (auth.role === 'ADMIN') {
    return [
      { to: '/admin/stats', label: '基础统计', icon: 'chart' },
      { to: '/admin/gear', label: '器材档案', icon: 'camera' },
      { to: '/admin/users', label: '用户与权限', icon: 'users' },
      { to: '/my-requests', label: '借用记录', icon: 'list' },
      { to: '/reminders', label: '逾期提醒', icon: 'bell', badge: true },
      { to: '/damages', label: '损坏记录', icon: 'alert' }
    ]
  }
  if (auth.role === 'STAFF') {
    return [
      { to: '/approvals', label: '待审核', icon: 'check' },
      { to: '/checkout', label: '扫码领用', icon: 'scan' },
      { to: '/return', label: '扫码归还', icon: 'scan' },
      { to: '/my-requests', label: '借用记录', icon: 'list' },
      { to: '/reminders', label: '逾期提醒', icon: 'bell', badge: true },
      { to: '/damages', label: '损坏登记', icon: 'alert' },
      { to: '/gear', label: '器材查询', icon: 'grid' }
    ]
  }
  return [
    { to: '/gear', label: '器材', icon: 'grid' },
    { to: '/my-requests', label: '我的借用', icon: 'list' },
    { to: '/reminders', label: '逾期提醒', icon: 'bell', badge: true }
  ]
})

const phonePrimary = computed(() => (menus.value.length > 4 ? menus.value.slice(0, 4) : menus.value))
const phoneMore = computed(() => (menus.value.length > 4 ? menus.value.slice(4) : []))
const moreActive = computed(() => phoneMore.value.some((item) => route.path === item.to))

watch(() => route.path, () => {
  moreOpen.value = false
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
