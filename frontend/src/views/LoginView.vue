<template>
  <div class="login">
    <section class="login-story">
      <h1>LumenGear</h1>
      <p>拾光影像器材扫码借还</p>
      <ol>
        <li v-for="(step, index) in steps" :key="step"><i>{{ index + 1 }}</i>{{ step }}</li>
      </ol>
    </section>
    <section class="login-panel">
      <form class="login-card" @submit.prevent="submit">
        <h2>登录</h2>
        <p class="muted">同一套系统，按角色进入不同功能。</p>
        <MdField v-model="form.username" label="用户名" autocomplete="username" />
        <MdField v-model="form.password" label="密码" type="password" autocomplete="current-password" />
        <button class="md-btn md-btn--filled md-btn--block" type="submit" :disabled="loading">
          {{ loading ? '正在登录' : '登录' }}
        </button>
        <div class="demo">
          <button v-for="item in demos" :key="item.username" type="button" @click="fill(item)">
            <strong>{{ item.title }}</strong>
            <span>{{ item.username }} / {{ item.password }}</span>
          </button>
        </div>
      </form>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api/http'
import MdField from '../components/ui/MdField.vue'
import { homePath, useAuthStore } from '../stores/auth'

const steps = ['提交借用申请', '管理员审核', '扫码领用并核对配件', '扫码归还并核对配件', '逾期提醒', '损坏登记']
const demos = [
  { title: '借用人 · 林晓', username: 'borrower', password: 'borrower123' },
  { title: '器材管理员 · 周衡', username: 'staff', password: 'staff123' },
  { title: '管理员 · 陈予', username: 'admin', password: 'admin123' }
]

const form = reactive({ username: 'borrower', password: 'borrower123' })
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
