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
      <button
        class="theme-btn"
        type="button"
        :aria-label="isDarkTheme ? '切换到浅色模式' : '切换到深色模式'"
        :title="isDarkTheme ? '切换到浅色模式' : '切换到深色模式'"
        @click="toggleTheme"
      >
        <AppIcon :name="isDarkTheme ? 'sun' : 'moon'" sm />
        <span class="theme-btn__label">{{ isDarkTheme ? '浅色' : '深色' }}</span>
      </button>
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
    <div v-if="moreOpen" class="dock-scrim" aria-hidden="true" @click="moreOpen = false" />
    <div
      v-if="overflowMenus.length && moreOpen"
      id="mobile-more-sheet"
      class="dock-sheet"
      role="dialog"
      aria-label="更多导航"
    >
      <div class="dock-sheet__head">
        <span class="mono xs muted">// 更多功能</span>
        <button class="btn text sm" type="button" aria-label="关闭更多导航" @click="moreOpen = false">关闭</button>
      </div>
      <div class="dock-sheet__list">
        <router-link
          v-for="item in overflowMenus"
          :key="item.to"
          :to="item.to"
          class="dock-sheet__item"
          @click="moreOpen = false"
        >
          <span class="dock-sheet__icon">
            <AppIcon :name="item.icon" />
          </span>
          <span class="dock-sheet__label">{{ item.label }}</span>
          <em v-if="item.badge && openReminders" class="dock-sheet__bd">{{ openReminders }}</em>
        </router-link>
      </div>
    </div>
    <nav class="nav-bar" aria-label="主导航">
      <router-link
        v-for="item in primaryMobileMenus"
        :key="item.to"
        :to="item.to"
        class="dock-tab"
        @click="moreOpen = false"
      >
        <span class="dock-tab__icon">
          <AppIcon :name="item.icon" />
          <em v-if="item.badge && openReminders" class="dock-bd">{{ openReminders }}</em>
        </span>
        <span class="dock-tab__label">{{ item.mobileLabel || item.label }}</span>
        <span class="dock-tab__bar" aria-hidden="true" />
      </router-link>
      <button
        v-if="overflowMenus.length"
        type="button"
        class="dock-tab"
        :class="{ 'is-active': moreOpen || isOverflowActive }"
        :aria-expanded="moreOpen ? 'true' : 'false'"
        aria-controls="mobile-more-sheet"
        @click="moreOpen = !moreOpen"
      >
        <span class="dock-tab__icon">
          <AppIcon name="more" />
          <em v-if="overflowHasReminders" class="dock-bd">{{ openReminders }}</em>
        </span>
        <span class="dock-tab__label">更多</span>
        <span class="dock-tab__bar" aria-hidden="true" />
      </button>
    </nav>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'
import AppIcon from '../components/ui/AppIcon.vue'
import BrandMark from '../components/ui/BrandMark.vue'
import DateText from '../components/ui/DateText.vue'
import { useAuthStore } from '../stores/auth'
import { weekday } from '../utils/date'
import { roleLabel } from '../utils/labels'
import { isDarkTheme, toggleTheme } from '../utils/theme'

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
      { to: '/admin/users', label: '用户与权限', mobileLabel: '用户权限', icon: 'users' },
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

const primaryMobileMenus = computed(() => {
  if (menus.value.length <= 4) return menus.value
  return menus.value.slice(0, 4)
})

const overflowMenus = computed(() => {
  if (menus.value.length <= 4) return []
  return menus.value.slice(4)
})

const isOverflowActive = computed(() =>
  overflowMenus.value.some((item) => route.path === item.to || route.path.startsWith(`${item.to}/`))
)

const overflowHasReminders = computed(() =>
  openReminders.value > 0 && overflowMenus.value.some((item) => item.badge)
)

watch(() => route.fullPath, () => {
  moreOpen.value = false
})

function onKeydown(event) {
  if (event.key === 'Escape' && moreOpen.value) {
    moreOpen.value = false
  }
}

onMounted(async () => {
  window.addEventListener('keydown', onKeydown)
  try {
    const { data } = await http.get('/overdue-reminders')
    openReminders.value = data.filter((item) => item.status === 'OPEN').length
  } catch {
    openReminders.value = 0
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
})

function logout() {
  moreOpen.value = false
  auth.clear()
  router.push('/login')
}
</script>
