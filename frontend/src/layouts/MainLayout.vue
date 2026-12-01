<template>
  <div class="scaffold">
    <a class="skip" href="#content">跳到主要内容</a>
    <aside class="nav-rail">
      <div class="brand">
        <div class="word">LumenGear</div>
        <div class="cn">拾光影像器材扫码借还</div>
      </div>
      <nav aria-label="主导航">
        <ul class="nav-list">
          <li v-for="item in menus" :key="item.to">
            <router-link :to="item.to">
              <span>{{ item.label }}</span>
              <em v-if="item.badge && openReminders" class="badge">{{ openReminders }}</em>
            </router-link>
          </li>
        </ul>
      </nav>
      <div class="rail-foot">
        <div class="who">
          {{ auth.user?.displayName }}
          <span>{{ roleLabel[auth.role] }} · {{ auth.user?.username }}</span>
        </div>
        <button class="md-btn md-btn--outlined" type="button" @click="logout">退出登录</button>
      </div>
    </aside>
    <div class="pane">
      <header class="compact-bar">
        <div class="brand">
          <div class="word">LumenGear</div>
          <div class="cn">{{ auth.user?.displayName }} · {{ roleLabel[auth.role] }}</div>
        </div>
        <button class="md-btn md-btn--outlined" type="button" @click="logout">退出登录</button>
      </header>
      <div id="content">
        <slot />
      </div>
    </div>
    <nav class="nav-bar" aria-label="主导航">
      <router-link v-for="item in menus" :key="item.to" :to="item.to">{{ item.label }}</router-link>
    </nav>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'
import { roleLabel } from '../utils/labels'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const openReminders = ref(0)

function revealNav() {
  document.querySelector('.nav-bar a.router-link-active')?.scrollIntoView({ inline: 'center', block: 'nearest' })
}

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

watch(() => route.path, () => nextTick(revealNav))

onMounted(async () => {
  revealNav()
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
