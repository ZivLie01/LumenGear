<template>
  <div class="login paper">
    <section class="hero">
      <div class="row" style="gap: 10px; z-index: 3; color: var(--lg-ink)">
        <BrandMark />
        <div>
          <b class="num" style="font-size: 18px; letter-spacing: .05em; color: #09363A">LumenGear</b>
          <div style="font-size: 11px; letter-spacing: .1em; opacity: .7">拾光 · 影像器材借还</div>
        </div>
      </div>
      <div style="position: relative; z-index: 3">
        <h1>拾光影像器材<br><span>扫码借还系统</span></h1>
        <div class="flow">
          <b v-for="step in steps" :key="step">{{ step }}</b>
        </div>
      </div>
      <div class="sun" />
      <div class="ring" />
      <div class="star" style="left: 68%; top: 120px; width: 46px; height: 46px" />
      <div class="star" style="left: 78%; top: 200px; width: 20px; height: 20px" />
      <div class="star" style="left: 8%; top: 62%; width: 26px; height: 26px; opacity: .6" />
      <div class="ground">
        <i style="left: 8%; width: 90px; height: 62px; border-radius: 45px 45px 0 0" />
        <i style="left: 22%; width: 26px; height: 96px" />
        <i style="left: 28%; width: 26px; height: 70px" />
        <i style="left: 62%; width: 150px; height: 44px; border-radius: 30px 30px 0 0" />
      </div>
      <div class="info hero-today">
        <div>
          <small>今日 // TODAY</small>
          <b><DateText :value="today" /> {{ weekday(today) }}</b>
        </div>
      </div>
    </section>
    <section class="login-form">
      <form class="box" @submit.prevent="submit">
        <LabelStrip>// 登录 SIGN IN</LabelStrip>
        <h1 class="h1" style="font-size: 28px"><span class="bk">「</span>欢迎回来<span class="bk">」</span></h1>
        <p class="sub">同一套系统，按角色进入不同功能。</p>
        <MdField v-model="form.username" label="用户名" autocomplete="username" />
        <MdField v-model="form.password" label="密码" type="password" autocomplete="current-password" />
        <button class="btn filled lg block" type="submit" :disabled="loading">
          {{ loading ? '正在登录' : '登录' }}
        </button>
        <template v-if="showDemo">
          <div class="xs muted" style="font-family: var(--f-mono)">// 演示账号</div>
          <div class="demo">
            <button v-for="item in demos" :key="item.username" type="button" @click="fill(item)">
              <strong>{{ item.title }}</strong>
              <span class="mono">{{ item.username }}</span>
            </button>
          </div>
        </template>
      </form>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api/http'
import BrandMark from '../components/ui/BrandMark.vue'
import DateText from '../components/ui/DateText.vue'
import LabelStrip from '../components/ui/LabelStrip.vue'
import MdField from '../components/ui/MdField.vue'
import { homePath, useAuthStore } from '../stores/auth'
import { weekday } from '../utils/date'

const showDemo = import.meta.env.VITE_SHOW_DEMO !== 'false'
const steps = ['申请', '审批', '扫码领用', '扫码归还', '逾期提醒', '损坏登记']
const demos = [
  { title: '借用人', username: 'borrower', password: 'borrower123' },
  { title: '员工', username: 'staff', password: 'staff123' },
  { title: '管理员', username: 'admin', password: 'admin123' }
]
const today = new Date()

const form = reactive({
  username: showDemo ? 'borrower' : '',
  password: showDemo ? 'borrower123' : ''
})
const loading = ref(false)
const router = useRouter()
const auth = useAuthStore()

function fill(item) {
  form.username = item.username
  form.password = item.password
}

async function submit() {
  loading.value = true
  try {
    const { data } = await http.post('/auth/login', form)
    auth.setSession(data.token, data.user)
    router.push(homePath(data.user.role))
  } catch {
    /* message shown by interceptor */
  } finally {
    loading.value = false
  }
}
</script>
